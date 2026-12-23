# 方案① 个性化AI推荐 技术方案

## 一、功能概述

### 做什么
系统在用户进入 AI 聊天页时，后台静默拉取该用户的历史行为数据（历史订单、酒店预订、收藏景点/博客、发布游记），从中提炼出用户的旅行偏好标签（如"偏好海边"、"亲子游"、"高消费"等），将用户画像注入 AI 系统提示词，使 AI 能主动结合个人喜好给出针对性推荐，而不是千人一面的通用回复。

### 为什么做
豆包/DeepSeek 不了解用户的历史，每次对话都从零开始。本平台积累了用户真实的订单、收藏、发布内容，通过挖掘这些数据可以构建个人旅行画像，让 AI 说出"你上次去了三亚，这次要不要试试云南？"这类具有记忆感的推荐。

---

## 二、数据流图

```
[用户进入 aiChat.vue onLoad]
        │
        ├──► GET /user/preference/{userId}
        │         │
        │         ├── 查 checkout_order WHERE user_id={id} → 分析消费品类/金额
        │         ├── 查 hotel_order WHERE user_id={id} → 分析住宿偏好（星级/城市）
        │         ├── 查 blog WHERE user_id={id} → 分析游记地点/标签
        │         ├── 查 user_like_blog → 分析点赞内容的标签/地点
        │         └── 汇总 → 生成 UserPreference 对象（含标签列表+历史城市）
        │
        ▼
[前端] 存入 chatContext.userProfile
  {
    tags: ["海边", "亲子", "美食"],
    visitedCities: ["三亚", "厦门"],
    spendingLevel: "中高",
    lastTripCity: "三亚"
  }
        │
        ▼
[用户发送消息] "推荐一个地方"
        │
        ▼
[前端 sendMsg] 将 userProfile 拼入 systemPrompt
  "用户偏好：喜欢海边、亲子游、美食探索；消费水平：中高档；
   曾去过三亚、厦门；最近一次出行：三亚（2024-10）"
        │
        ▼
[AI 回复] "基于您的偏好，推荐云南大理——同样有美景，
   适合亲子，有丰富的特色美食，与三亚风格互补..."
```

---

## 三、数据库层

### 3.1 现有表（只读查询）

| 表名 | 关键字段 | 用于分析 |
|------|----------|---------|
| `checkout_order` | `user_id`, `total_price`, `create_time` + 关联 `order_item` | 消费品类、消费频率、消费金额段 |
| `hotel_order` | `user_id`, `hotel_id`, `checkin_date`, `checkout_date`, `total_price` | 住宿城市、星级偏好、出行季节 |
| `blog` | `user_id`, `location`, `tag`, `create_time` | 游历地点、兴趣标签 |
| `user_like_blog` | `user_id`, `blog_id` | 间接反映用户对目的地/主题的兴趣 |
| `user_save_video` | `user_id`, `video_id` | 收藏内容折射兴趣点 |

### 3.2 新增表：`user_preference`（用户偏好快照）

> 说明：每次拉取原始数据计算画像代价较高，建议将计算结果持久化，设置有效期，定期或用户行为发生变化时刷新。

```sql
CREATE TABLE `user_preference` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT       NOT NULL COMMENT '用户ID',
  `tags`           VARCHAR(500) COMMENT '偏好标签，JSON数组，如["海边","亲子","美食"]',
  `visited_cities` VARCHAR(500) COMMENT '去过的城市，JSON数组，如["三亚","厦门"]',
  `last_trip_city` VARCHAR(50)  COMMENT '最近一次出行城市',
  `last_trip_date` DATE         COMMENT '最近一次出行日期',
  `spending_level` VARCHAR(20)  COMMENT '消费水平: low/mid/high/luxury',
  `travel_style`   VARCHAR(200) COMMENT '旅行风格摘要，自然语言描述',
  `ai_summary`     VARCHAR(500) COMMENT '供注入AI的用户画像摘要文本',
  `data_version`   INT          NOT NULL DEFAULT 1 COMMENT '数据版本号，行为变化时+1',
  `expire_at`      DATETIME     NOT NULL COMMENT '快照过期时间，过期后重新计算',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) COMMENT='用户旅行偏好快照表';
```

---

## 四、后端接口层

### 4.1 新增接口：获取用户偏好

**路径：** `GET /user/preference/{userId}`

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 当前登录用户ID（路径参数） |
| refresh | Boolean | 否 | 是否强制刷新，默认false（使用快照） |

**返回示例：**
```json
{
  "code": 1,
  "data": {
    "userId": 1001,
    "tags": ["海边", "亲子", "美食", "历史文化"],
    "visitedCities": ["三亚", "厦门", "成都"],
    "lastTripCity": "三亚",
    "lastTripDate": "2024-10-05",
    "spendingLevel": "high",
    "travelStyle": "偏好海边度假，喜欢带孩子出行，注重餐饮体验，消费能力较强",
    "aiSummary": "用户旅行偏好：喜欢海边沙滩和亲子游，热衷美食探索和历史文化，消费档次偏高档。曾去过三亚、厦门、成都，最近一次出行是三亚（2024年10月）。"
  }
}
```

**新增偏好标签计算逻辑（UserPreferenceServiceImpl）：**

```
标签推导规则：
├── 查 hotel_order 关联 hotel：
│   ├── 多次预订海边城市（三亚/厦门/青岛）→ 标签"海边"
│   ├── 酒店 star>=4 频率>50% → 标签"高端住宿"
│   └── 同行人数>2（guest_num） → 标签"亲子/团队"
├── 查 blog.tag 字段：
│   └── 高频标签直接采用（博主自己贴的标签最准确）
├── 查 blog.location 去重：
│   └── 构成 visitedCities 列表
├── 查 checkout_order 关联 order_item 商品分类：
│   ├── 购买美食类商品 → 标签"美食"
│   ├── totalPrice 均值 > 500 → spendingLevel=high
│   └── totalPrice 均值 < 100 → spendingLevel=low
└── 查 user_like_blog 关联 blog.tag：
    └── 点赞博客的标签高频词 → 补充偏好标签
```

**实现文件：**
- `UserPreferenceController.java`（新建）
- `UserPreferenceService.java` / `UserPreferenceServiceImpl.java`（新建）
- `UserPreferenceMapper.java`（新建）

---

### 4.2 新增接口：触发偏好刷新（Webhook 式）

**路径：** `POST /user/preference/refresh/{userId}`

> 用户完成新订单、发布新游记后由对应业务接口内部调用，使偏好快照在下次进入 AI 页时自动重算。

无需前端直接调用，由后端各业务 Service 在保存数据后异步触发（`@Async`）。

---

## 五、前端页面/组件层

### 5.1 涉及文件

| 文件 | 改动点 |
|------|--------|
| `homePages/aiChat/aiChat.vue` | onLoad 拉取用户画像，sendMsg 注入 systemPrompt |

### 5.2 改动点详细说明

**① `onLoad` 阶段拉取用户画像**

```javascript
async onLoad(options) {
  // ... 已有逻辑（初始化会话、加载历史等）
  this._loadUserProfile();
  // ...
},
async _loadUserProfile() {
  const userId = uni.getStorageSync('userId');
  if (!userId) return;
  try {
    const res = await uni.request({
      url: `${BASE_URL}/user/preference/${userId}`,
      method: 'GET'
    });
    if (res[1].data?.code === 1) {
      this.chatContext.userProfile = res[1].data.data;
    }
  } catch (e) {
    // 静默失败，不影响正常聊天
  }
},
```

**② `sendMsg` 注入用户画像到 systemPrompt**

```javascript
// 构建 systemPrompt 时
let systemContext = '你是专业旅行助手，请用中文回复。';
if (this.chatContext.userProfile?.aiSummary) {
  systemContext += '\n\n【用户画像】\n' + this.chatContext.userProfile.aiSummary;
}
```

**③ 首次进入 AI 页面时显示个性化欢迎语（可选增强）**

- 若 `userProfile.lastTripCity` 存在，AI 的第一条欢迎消息改为：
  `"欢迎回来！您上次去了{lastTripCity}，这次想去哪里探索？"`
- 否则显示默认欢迎语

---

## 六、关键实现思路

### 6.1 快照有效期策略

| 触发条件 | 操作 |
|----------|------|
| 新增/完成订单 | 异步标记用户偏好快照为"待刷新" |
| 发布新游记 | 异步标记用户偏好快照为"待刷新" |
| 用户进入 AI 页 | 若快照已过期（7天）或待刷新，重新计算 |
| 否则 | 直接返回快照，响应时间 < 10ms |

### 6.2 冷启动用户（无历史数据）

- 若用户无任何历史行为，返回空 `userProfile`
- 前端不拼入画像上下文，AI 使用通用旅行助手角色
- 待用户完成第一次预订/发布博客后自动激活画像功能

### 6.3 隐私合规说明

- 用户画像数据仅用于 AI 提示词注入，不对外暴露原始订单数据
- `aiSummary` 字段仅含泛化描述（"消费较高"而非"消费了X元"）
- 提供用户关闭个性化推荐的开关（`/minePages/set.vue` 中新增开关项）
