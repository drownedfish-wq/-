# 方案② 社区攻略喂给AI（RAG）技术方案

## 一、功能概述

### 做什么
将平台上用户发布的高质量游记（`blog` 表）作为知识库，在用户向 AI 提问旅行相关问题时，先检索与问题最相关的游记片段，将其作为参考资料拼入 AI 的系统提示词（RAG：检索增强生成），使 AI 回复能引用真实用户的亲历经验，而非仅依赖大模型的通用训练数据。

### 为什么做
通用大模型的旅游信息可能过时、缺乏本地细节，而平台用户写的游记包含"停车要注意"、"某景点排队2小时"、"某家餐厅必点"等宝贵的第一手经验。RAG 机制让 AI 能引用这些真实内容，回复可信度和实用性大幅提升，同时也激励用户创作高质量游记（有被 AI 引用的荣誉感）。

---

## 二、数据流图

```
用户输入: "西湖有什么好玩的，有什么注意事项？"
        │
        ▼
[前端 aiChat.vue] sendMsg()
  提取关键词: ["西湖", "注意事项"]
        │
        ▼
POST /api/ai/rag-chat
  {
    userId, sessionId, message,
    keyword: "西湖 注意事项"   // 前端提取的检索关键词
  }
        │
        ▼
[后端 AIController.ragChat()]
        │
        ├── Step1: GET /blog/search?keyword=西湖 注意事项&limit=5
        │         ├── 全文检索 blog.content + blog.title + blog.tag
        │         ├── 过滤：status=true AND liked >= 阈值(如5)
        │         └── 返回最相关的5篇游记摘要（截取前300字）
        │
        ├── Step2: 构建增强 systemPrompt
        │         "以下是本平台真实用户的西湖旅行经验，请参考这些内容回答：
        │          【用户@旅行家xx的游记】西湖最佳游览顺序是...断桥停车非常难...
        │          【用户@小红的游记】灵隐寺建议早上8点前到，排队少..."
        │
        └── Step3: 调用 DeepSeekService.chat(增强后的 messages)
                  返回引用了真实用户经验的 AI 回复
        │
        ▼
[前端] 流式打字展示 AI 回复
  可选：在回复末尾追加"参考游记"来源卡片（rag-source-card）
```

---

## 三、数据库层

### 3.1 现有表（扩展查询能力）

**`blog` 表现有关键字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT | 主键 |
| `title` | VARCHAR | 标题（用于关键词匹配） |
| `content` | TEXT | 正文（核心检索内容） |
| `location` | VARCHAR | 拍摄地点（城市/景区匹配） |
| `tag` | VARCHAR | 标签，多个逗号分隔（分类检索） |
| `liked` | INT | 点赞数（质量过滤阈值） |
| `status` | BOOLEAN | 是否已发布（=true 才进知识库） |
| `user_id` | BIGINT | 作者ID（展示来源） |

**需新增索引：**
```sql
-- 全文索引（MySQL 5.6+ 支持中文全文检索需配置 ngram 分词器）
ALTER TABLE `blog`
  ADD FULLTEXT INDEX `ft_blog_content` (`title`, `content`, `location`, `tag`)
  WITH PARSER ngram;
```

### 3.2 新增表：`blog_rag_cache`（RAG 检索缓存，可选）

> 说明：相同关键词在短时间内被多人查询时，缓存检索结果可大幅减少数据库压力。

```sql
CREATE TABLE `blog_rag_cache` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `keyword_hash` VARCHAR(64) NOT NULL COMMENT '关键词的MD5哈希，用于快速查找',
  `keyword`     VARCHAR(200) NOT NULL COMMENT '原始关键词',
  `result_json` TEXT         NOT NULL COMMENT '检索结果JSON',
  `hit_count`   INT          NOT NULL DEFAULT 0 COMMENT '缓存命中次数',
  `expire_at`   DATETIME     NOT NULL COMMENT '过期时间，默认24小时',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_keyword_hash` (`keyword_hash`)
) COMMENT='RAG检索结果缓存表';
```

### 3.3 新增表：`blog_rag_quality`（游记质量评分，可选增强）

> 说明：除点赞数外，综合更多维度评估游记质量，提升 RAG 检索准确性。

```sql
CREATE TABLE `blog_rag_quality` (
  `blog_id`         BIGINT      NOT NULL COMMENT '关联blog.id',
  `quality_score`   DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '综合质量分(0-100)',
  `word_count`      INT         COMMENT '字数',
  `has_image`       TINYINT(1)  COMMENT '是否含图片',
  `location_precise` TINYINT(1) COMMENT '地点信息是否精准',
  `is_in_rag`       TINYINT(1)  NOT NULL DEFAULT 0 COMMENT '是否已纳入RAG知识库',
  `last_calc_time`  DATETIME    COMMENT '最近一次质量计算时间',
  PRIMARY KEY (`blog_id`)
) COMMENT='游记RAG质量评分表';
```

---

## 四、后端接口层

### 4.1 新增接口：游记关键词检索

**路径：** `GET /blog/search`

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | String | 是 | 检索关键词，多个词空格分隔 |
| limit | Integer | 否 | 返回数量，默认5，最大10 |
| minLiked | Integer | 否 | 最低点赞数过滤，默认3 |

**返回示例：**
```json
{
  "code": 1,
  "data": {
    "total": 12,
    "items": [
      {
        "blogId": 101,
        "title": "西湖三日游完整攻略，细节拉满！",
        "authorName": "旅行家小明",
        "location": "杭州·西湖",
        "liked": 89,
        "excerpt": "西湖游览建议从断桥出发，顺时针方向走苏堤...停车推荐涌金广场地下停车场，节假日建议早上8点前到...",
        "tag": "杭州,西湖,攻略,亲子",
        "createTime": "2024-09-15"
      }
    ]
  }
}
```

**SQL 检索策略（按优先级降序）：**
```sql
-- 使用全文索引 + 点赞数权重排序
SELECT id, title, content, location, tag, liked, user_id, create_time
FROM blog
WHERE status = true
  AND deleted = 0
  AND liked >= {minLiked}
  AND MATCH(title, content, location, tag) AGAINST ({keyword} IN BOOLEAN MODE)
ORDER BY (liked * 0.3 + MATCH(title, content, location, tag) AGAINST ({keyword}) * 0.7) DESC
LIMIT {limit};
```

**实现文件：**
- `BlogController.java`（已有，新增 `/search` 端点）
- `BlogService.java` / `BlogServiceImpl.java`（新增 `searchForRag` 方法）
- `BlogMapper.java`（新增全文检索查询方法）

---

### 4.2 新增接口：RAG 增强聊天

**路径：** `POST /api/ai/rag-chat`

**请求体：**
```json
{
  "userId": "1001",
  "sessionId": "sess_abc123",
  "message": "西湖有什么好玩的，有什么注意事项？",
  "keyword": "西湖 注意事项 攻略"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | String | 是 | 用户ID |
| sessionId | String | 否 | 会话ID |
| message | String | 是 | 用户问题 |
| keyword | String | 否 | 检索关键词（前端提取，为空时后端自行提取） |

**实现逻辑（AIController.ragChat）：**
```
1. 若 keyword 为空，用简单正则从 message 提取地点词和主题词作为 keyword
2. 调用 BlogService.searchForRag(keyword, limit=5, minLiked=3)
3. 将检索结果拼接为 ragContext 字符串：
   "以下是本平台真实用户的旅行经验（仅供参考）：\n
    【{title}】{excerpt}\n
    【{title2}】{excerpt2}\n..."
4. 在 systemPrompt 末尾追加 ragContext
5. 调用 DeepSeekService.chat(messages, systemPrompt)
6. 返回响应，并在 response 中附带 sources（引用的博客ID列表）
```

**返回示例（在已有 simple-chat 返回结构基础上增加 sources 字段）：**
```json
{
  "success": true,
  "reply": "根据平台用户的真实经验，西湖游览建议：1. 从断桥出发顺时针方向...",
  "sources": [
    { "blogId": 101, "title": "西湖三日游完整攻略", "authorName": "旅行家小明" },
    { "blogId": 87, "title": "西湖亲子游踩坑记录", "authorName": "奶茶妈妈" }
  ],
  "sessionId": "sess_abc123"
}
```

**实现文件：**
- `AIController.java`（已有，新增 `ragChat` 端点）
- `DeepSeekService.java`（已有，复用 chat 方法）

---

## 五、前端页面/组件层

### 5.1 涉及文件

| 文件 | 改动点 |
|------|--------|
| `homePages/aiChat/aiChat.vue` | sendMsg 中判断是否使用 rag-chat、新增 rag-source-card 消息类型 |

### 5.2 改动点详细说明

**① 判断何时使用 `/rag-chat` 接口**

触发条件（满足任意一条）：
- 消息中包含明确的地名（城市/景区）
- 消息中包含"攻略"、"注意事项"、"推荐"、"怎么玩"、"避坑"等词

```javascript
_shouldUseRag(text) {
  const RAG_KEYWORDS = ['攻略', '注意事项', '推荐', '怎么玩', '好玩', '避坑', '经验', '游记'];
  return RAG_KEYWORDS.some(kw => text.includes(kw));
}
```

**② 关键词提取方法 `_extractKeyword(text)`**

```javascript
_extractKeyword(text) {
  // 简单策略：去停用词后取前4个有意义的词
  const stopWords = ['我', '想', '去', '的', '了', '在', '有', '什么', '哪些', '怎么'];
  const words = text.replace(/[，。？！,?!]/g, ' ').split(' ');
  return words.filter(w => w.length >= 2 && !stopWords.includes(w)).slice(0, 4).join(' ');
}
```

**③ `sendMsg` 中的接口选择逻辑**

```javascript
const useRag = this._shouldUseRag(text);
const apiPath = useRag ? '/api/ai/rag-chat' : '/api/ai/simple-chat';
const body = { userId, sessionId, message: text };
if (useRag) body.keyword = this._extractKeyword(text);
// 发送请求 ...
```

**④ 新增消息类型 `rag-source-card`（可选）**

打字机结束后，若 response.sources 不为空，追加一条来源卡片：

```
┌──────────────────────────────────────┐
│ 📖 参考了以下平台用户的真实经验         │
│                                      │
│ · 《西湖三日游完整攻略》 - 旅行家小明  │
│   [查看原文 →]                        │
│ · 《西湖亲子游踩坑记录》 - 奶茶妈妈   │
│   [查看原文 →]                        │
└──────────────────────────────────────┘
```

点击"查看原文"跳转到对应博客详情页：`/circlePages/blogger?blogId={id}`

---

## 六、关键实现思路

### 6.1 全文检索配置（MySQL InnoDB + ngram）

```sql
-- my.cnf 中需配置（或在 RDS 控制台设置）
[mysqld]
ft_min_word_len = 2      -- 最短索引词长度设为2（支持2字短语）
ngram_token_size = 2     -- ngram 分词粒度（2个字为一组）
```

若数据库不支持全文索引，降级方案：
```sql
-- LIKE 模糊查询（性能较低，适合早期数据量小时）
WHERE (title LIKE '%{kw}%' OR content LIKE '%{kw}%' OR location LIKE '%{kw}%')
  AND status = true AND deleted = 0 AND liked >= 3
ORDER BY liked DESC LIMIT 5
```

### 6.2 RAG 内容安全过滤

- 只检索 `status=true`（已审核发布）的游记，未过审内容不进入知识库
- `excerpt` 截取规则：从 `content` 中取前300个字符，不截断句子（截至最后一个句号）
- 避免将用户的个人联系方式、营销推广内容注入 AI 上下文（可用正则过滤手机号/微信号）

### 6.3 RAG 效果评估（后续迭代）

- 在 `chat_record` 表中记录该条回复是否使用了 RAG（新增 `use_rag` / `rag_source_ids` 字段）
- 统计 RAG 开启时用户的点赞/追问率，与普通回复对比，验证效果

### 6.4 分阶段上线策略

| 阶段 | 方案 | 适用时机 |
|------|------|---------|
| 第一阶段 | LIKE 模糊查询，无缓存 | 数据量 < 1000篇博客 |
| 第二阶段 | MySQL 全文索引，Redis 缓存热词 | 数据量 1000-10000篇 |
| 第三阶段 | 向量数据库（如 Milvus/PgVector）+ Embedding 语义检索 | 数据量 > 10000篇 |
