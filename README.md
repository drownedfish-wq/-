# 毕业设计 · 项目事实卡

> **本文件的唯一用途**：作为论文写作与代码修改两个对话之间的**权威口径来源**。
> 论文中任何技术描述与本文件冲突时，以本文件为准（本文件内容全部经代码/数据库实测验证）。
> 最后核验时间：2026-11-06　核验方式：源码检索 + MySQL 实际查询 + 论文正文比对
> 论文正文：`C:\Users\zjx\Desktop\2371209060347-张钜翔-基于SpringBoot+uniapp的步履不停旅游设计小程序的设计与实现-目录已修正.docx`（495 段 / 46261 字）

---

## 一、课题基本信息

| 项目 | 内容 |
|---|---|
| 课题名称 | 基于 SpringBoot + uniapp 的步履不停旅游设计小程序的设计与实现 |
| 学号 | 2371209060347 |
| 校内指导教师 | 尹德华 |
| 实习单位组长 | 唐洪镜（仅工作周报相关，与论文无关） |
| 代码基准目录 | `C:\Users\zjx\Desktop\备份\旅游攻略社交小程序 - 副本\` |
| 实际运行目录 | `D:\travel\旅游攻略社交小程序\`（改动需用户自行同步） |
| 数据库 | MySQL 8.0.21，库名 `travel_1`，账号 root/root，端口 3306 |

---

## 二、技术栈实况（含证据）

| 层次 | 技术 | 版本 | 代码证据 |
|---|---|---|---|
| 后端框架 | Spring Boot | 2.6.13 | `pom.xml` |
| ORM | MyBatis-Plus | 3.5.1 | `pom.xml:80` |
| 数据库 | MySQL Connector/J | 8.0.33 | `pom.xml:46-48` |
| 缓存 | Redis + Redisson | Redisson 3.6.5 | `pom.xml:71-76` |
| 消息队列 | Spring AMQP（RabbitMQ） | starter | `pom.xml:62` |
| 对象存储 | aliyun-sdk-oss | 3.15.1 | `pom.xml:94-95` |
| 即时通信 | GoEasy SDK | 0.4.2 | `pom.xml:29-30` + `uni_modules/GOEASY-IM` |
| WebSocket | Netty + Java-WebSocket | Netty 4.1.115 | `pom.xml:57-58` |
| 接口文档 | Knife4j | 2.0.9 / 4.3.0 | `pom.xml:24,85` |
| 鉴权 | jjwt | 0.9.1 | `pom.xml:114` |
| 前端 | uniapp（Vue 2）→ mp-weixin | — | `uniapp-travel-social/` |
| UI | tuniao + uView | — | `uni_modules/`、`uni.scss` |
| 地图 | 腾讯位置服务 qqmap | key `Y4UBZ-...JCFAK` | `manifest.json:25,114,119` |
| 服务端口 | 8082 | — | `application.properties:19` |

**关键修正**：数据库里存在若依（RuoYi）后台的 `sys_*` 系列表（`sys_user`、`sys_menu`、`sys_oper_log` 等），说明后台管理端基于 RuoYi 脚手架二次开发。论文 5.8「后台管理功能实现」应说明这一点，避免被质疑来源。

---

## 三、AI 模块实况（论文最大风险区）

### 3.1 真实实现路径

```
小程序 aiChat.vue
  → POST http://127.0.0.1:8082/api/agent/chat   (AgentController:56)
  → DeepSeek Chat API (deepseek-chat)
  → Function Calling，最多 4 轮工具循环 (agent.max-tool-rounds=4)
  → ToolRegistry 7 个工具 (ToolRegistry:157-214)
  → 结果同步返回（HTTP 请求-响应，非流式）
```

### 3.2 Agent 工具集（真实存在，可直接写入论文）

> 2026-11-26 起工具总数由 7 个扩展为 10 个，并引入按问题动态裁剪机制。

| 工具名 | 功能 | 数据来源 |
|---|---|---|
| `estimate_budget` | 预算估算 | BudgetService |
| `search_attractions` | 景点检索 | `attractions` 表 |
| `search_local_spot` | 小众点位检索 | `local_spot` 表 |
| `get_trip_context` | 行程上下文获取 | `itinerary` 表 |
| `get_nearby_services` | 周边服务查询 | `nearby_services` |
| `get_user_preference` | 用户偏好读取 | `user_info` |
| `search_blog_rag` | 攻略知识检索 | `blog` 表（加权相关性打分） |
| `search_hotels` | 酒店检索 | `hotel` 表 |
| `search_food` | 美食检索（地道美食 + 周边美食双路合并） | `delicacy` / `food` 表 |
| `search_routes` | 精品路线检索 | `route` 表 |

**动态工具裁剪**：`ToolRegistry.pruneByQuestion()` 依据问题中的意图关键词，只向模型下发相关工具子集（游记检索始终兜底）。无明确意图或命中超过 7 类时退回全量，避免漏召回。开关 `agent.dynamic-tools`，默认 `true`。

**多轮记忆**：`AgentController.appendHistoryContext()` 读取本会话历史，回灌最近 `agent.history-turns`（默认 6）轮对话，单条截断 400 字符。改造前只带 system + 当前消息，模型无上下文。

**用户身份注入**：`buildSystemPrompt()` 把当前 userId 写入 system 提示词，解决 `get_user_preference` 拿不到用户的缺陷。

**RAG 相关性打分**：`BlogServiceImpl.searchForRag()` 按命中字段分级加权（标题 3.0 / 标签 2.5 / 地点 2.0 / 正文 1.0），多关键词累加，点赞仅作 ≤2 分的微弱热度修正，最终按相关性排序。返回结果新增 `relevance` 与 `matchedFields` 字段。

### 3.3 其他 AI 接口（真实存在）

| 控制器 | 能力 | 依赖 |
|---|---|---|
| `AgentController` | 对话 + 会话管理（7 个接口） | DeepSeek |
| `AgentVisionController` | 图像理解 / 多模态问答 | 智谱 GLM-4.6V（`application.properties:54-56`） |
| `AgentVoiceController` | 语音识别 + 语音合成 | 讯飞星火（`XingHuoConfig`，appid `d28c77d4`） |
| `AgentRagController` | 攻略知识库导出 / 检索 | **本地关键词检索**，非向量库 |
| `AgentRouteController` / `AgentFareController` / `AgentBlogController` / `AgentShopController` | 路线 / 车费 / 博客 / 商城场景能力 | 各自 Service |

### 3.4 多人协作行程（真实存在，可在论文中展开）

`ItineraryCollabController` 共 8 个接口：`create`、`join/{code}`、`room/{roomId}`、`members/{roomId}`、`{roomId}/message`、`{roomId}/ask`、`{roomId}/generate`、`{roomId}/messages`。
实现要点：邀请码加入房间 → 消息落库 `itinerary_collab_message` → `broadcastToRoom()` 通过 WebSocket 房间广播 → AI 生成的行程方案也走同一广播通道（`ItineraryCollabServiceImpl:120,164,174,191,255`）。

---

## 四、数据库实况

| 指标 | 数值 |
|---|---|
| `travel_1` 总表数 | **93** 张 |
| 业务表（排除 `sys_*`） | **74** 张 |
| 图片类字段 | **33** 个 |

主要业务数据量：`attractions` 91、`blog` 87、`delicacy` 273、`user` 26、`comments` 60、`food` 18、`video` 27、`vr` 12、`local_spot` 10、`activity` 11。

**图片存储方案（论文 4.2 / 5.x 需准确表述）**：
- 文件本体存阿里云 OSS（bucket `wangzhenghai-oss`），数据库**只存 URL 字符串**
- 多图字段用**逗号分隔**（`attractions.image`、`blog.images`）
- 上传入口唯一：`POST /upload` → `AliOSSUtils.upload()`

---

## 五、论文 vs 代码 差异清单（必须修正）

> 判定依据：论文正文逐段扫描 + 全仓库源码检索（0 命中即判定代码中不存在）

| # | 论文原表述 | 代码实况 | 判定 | 处理建议 |
|---|---|---|---|---|
| **1** | 2.4.3「Ollama 本地视觉模型」：部署 Qwen2.5-7B-Instruct 用于图像分析，保证隐私安全 | 全仓库 `ollama` **0 命中**；图像能力实际由智谱 GLM-4.6V 提供 | **❌ 不存在** | 删除整节，改写为「智谱 GLM-4.6V 多模态视觉模型」 |
| **2** | 2.4.5「AnythingLLM RAG 知识库」：文档入库、检索增强 | `AgentRagController:157` 原文注明「当前 RAG 为本地关键词检索，无需外部同步；此接口为 AnythingLLM 对接预留」 | **⚠️ 仅为预留** | 改为「基于 MySQL 关键词检索的轻量 RAG」；AnythingLLM 移入 7.2.2 展望 |
| **3** | 2.4.6「Python FastAPI + LangGraph AI 运行时」，独立服务 uvicorn 启 8000 端口 | 无任何 `.py` 文件；无 8000 端口引用 | **❌ 不存在** | 删除整节，替换为「SpringBoot 内嵌 Agent + Function Calling」 |
| **4** | 摘要/4.1/5.x 多处「多 Agent 协同行程规划」「LangGraph 框架」 | 实为**单 Agent**：`AgentController` + `ToolRegistry` 7 工具 + 最多 4 轮工具循环 | **❌ 措辞不符** | 统一改为「单 Agent + 7 工具 Function Calling，最大 4 轮工具循环」 |
| **5** | 4.1.1 分层架构：「行程规划层（RabbitMQ 异步任务 + LangGraph 多 Agent）」 | RabbitMQ 仅 3 个队列：`remove.queue`/`agree.queue`/`refuse.queue`，用于**活动报名审核**（`PublishService`/`ConsumeListener`） | **⚠️ 用途不符** | 架构图中 RabbitMQ 标注为「活动报名审核异步解耦」 |
| **6** | 5.4「AI 智能助手」：WebSocket 流式问答 | `/api/agent/chat` 为 HTTP 同步 POST，无 SSE / 流式输出 | **⚠️ 不符** | 改为「HTTP 请求-响应」；若前端有打字机效果，说明为前端渲染效果 |
| **7** | 参考文献 [13] LangGraph、[14] AnythingLLM | 代码未使用 | **⚠️ 无效引用** | 删除该两条，补充 DeepSeek API、Spring Boot、uniapp 官方文档 |
| **8** | 数据库表数量（4.2 若写了具体数字） | 实际 93 张（含 RuoYi 的 `sys_*`），业务表 74 张 | 待核对 | 建议写「共 93 张表，其中业务表 74 张」 |

**已核验为「成立」的技术声明（可放心保留）**：

- 2.2.6 阿里云 OSS 文件存储 ✅（`aliyun-sdk-oss 3.15.1` + `AliOSSUtils`）
- 2.2.5 RabbitMQ ✅（技术栈成立，仅用途需按 #5 修正）
- 2.2.4 Redis ✅、2.2.3 MySQL ✅
- 2.3.3 腾讯地图 SDK ✅（`manifest.json` qqmap key 三处配置）
- 2.3.4 GoEasy 即时通信 ✅（SDK 0.4.2 + `GOEASY-IM` 模块）
- 2.4.1 DeepSeek 大语言模型 ✅（`deepseek.api.*`）
- 2.4.2 智谱 GLM-4V ✅（实际型号 GLM-4.6V，`zhipu.api.model=glm-4.6v`）
- 2.4.4 讯飞语音合成 ✅；语音识别（ASR）代码中有调用，具体服务商需二次确认
- 5.5 多人协作行程规划 ✅（8 个接口 + WebSocket 房间广播）

---

## 六、可直接替换的论文表述（改写稿）

**替换 2.4.3 原「Ollama 本地视觉模型」：**

> **智谱 GLM-4.6V 多模态模型**
> 系统的图像理解能力由智谱 AI 的 GLM-4.6V 多模态大模型提供。用户在旅游过程中拍摄的景点照片、菜单、路牌等图像，经后端 `AgentVisionController` 统一封装后提交至 GLM-4.6V，模型返回对图像内容的语义描述与结构化识别结果，再由主对话 Agent 融合为自然语言回答。该方案避免了在本地部署视觉模型所需的 GPU 资源开销，同时通过后端集中管理 API 凭证，降低了密钥外泄风险。

**替换 2.4.5 原「AnythingLLM RAG 知识库」：**

> **轻量级 RAG 知识检索**
> 系统未引入独立向量数据库，而是基于 MySQL 全文匹配实现轻量级检索增强生成（RAG）。旅游攻略、景点介绍等文本存于 `blog`、`attractions` 等业务表，用户提问时由 Agent 的 `search_blog_rag` 工具执行关键词检索，将命中的攻略片段作为上下文注入提示词，再交由 DeepSeek 生成回答。该设计以较低的系统复杂度换取了可接受的检索精度，适合本项目单机部署的规模。后续若知识库规模扩大，可平滑迁移至 AnythingLLM 或向量数据库方案。

**替换 2.4.6 原「Python FastAPI + LangGraph AI 运行时」：**

> **基于 Function Calling 的 Agent 运行时**
> 系统的智能体能力并非依赖独立的 Python 服务，而是内嵌于 SpringBoot 主服务中实现。核心为 `AgentController` 与 `ToolRegistry` 两个组件：前者暴露 `/api/agent/chat` 接口并维护多轮会话上下文，后者以 JSON Schema 形式向 DeepSeek 声明 7 个可调用工具（预算估算、景点检索、小众点位检索、行程上下文获取、周边服务查询、用户偏好读取、攻略知识检索）。模型在推理过程中自主决定是否调用工具，服务端执行后将结果回灌模型，形成「思考—调用—观察」闭环，单次对话最多允许 4 轮工具调用（`agent.max-tool-rounds=4`），以防止无限循环与超时。

**替换 4.1.1 架构图中 RabbitMQ 的职责标注：**

> 消息队列层：RabbitMQ 承担活动报名的异步解耦，设置 `remove.queue`、`agree.queue`、`refuse.queue` 三个队列，分别处理活动取消、审核通过与审核拒绝的消息投递，避免审核业务与主流程阻塞。WebSocket（Netty）层独立承担协作行程房间的实时消息广播。

**第 6 章部署流程删除以下内容：**

> ~~Python AI 服务安装 FastAPI、LangGraph 依赖，uvicorn 启动 8000 端口~~

改为：仅需部署 SpringBoot 单体服务（8082）+ MySQL + Redis + RabbitMQ，AI 能力通过外网调用 DeepSeek / 智谱 / 讯飞 API，无需额外运行时。

---

## 七、维护约定

1. **代码侧改动后**，在本文件「五、差异清单」与「三、AI 模块实况」同步更新，并追加一行变更记录。
2. **论文侧写作时**，凡涉及技术选型、模块数量、接口数量、表数量，一律引用本文件，不凭记忆书写。
3. 本文件**不记录**论文的行文措辞与章节结构，那部分由论文写作对话自行管理。

### 变更记录

| 日期 | 变更 | 来源 |
|---|---|---|
| 2026-11-06 | 建立事实卡；核验 8 项差异；记录图片存储方案与 33 个图片字段 | 代码检索 + `travel_1` 实测 + 论文正文比对 |
| 2026-11-26 | AI 能力增强：工具 7→10；新增多轮记忆、动态工具裁剪、用户身份注入、RAG 相关性加权打分；前端 aiChat/home 配色迁移至 Meridian Warm | `ToolRegistry` / `AgentController` / `BlogServiceImpl` / `aiChat.vue` / `home.vue` |
| 2026-11-26 | 前端现代化：攻略列表改卡片式；轮播节奏与 Ken Burns 微动效；H5 桌面端居中「手机画布」（manifest `rpxCalcMaxDeviceWidth=750` + `#app` max-width/transform）；悬浮球按画布边界定位 | `home.vue` / `App.vue` / `manifest.json` / `ai-sprite.vue` |
| 2026-12-23 | 源码 6 处硬编码密钥改为 `@Value` 从配置读取（AliOSS、微信登录、和风天气、讯飞 LTP、百度地图、高德地图）；新增 `application.properties.example`，真实配置加入 `.gitignore` 不提交；`.qoder` 文档与方案 md 中明文密钥替换为占位符 | `AliOSSUtils` / `WxLoginServiceImpl` / `WeatherServiceImpl` / `XfAPIUtils` / `MapApiUtils` / `RoutePlanningUtils` |

### 五之补：H5 部署观感说明（论文/答辩可引用）

桌面浏览器打开 H5 时，项目通过两层处理避免手机端布局被拉成整屏：

1. `manifest.json → h5.rpxCalcMaxDeviceWidth = 750`：把 rpx 换算的设备宽度上限锁定在 750，宽屏下 750rpx 恒等于 750px，卡片与字号不再随窗口放大。
2. `App.vue → #app`：`max-width: 750px; margin: 0 auto` 居中成「手机画布」，并加 `transform: translateZ(0)` 使其成为 fixed 元素的包含块，令页内悬浮按钮、底部操作栏、遮罩等以画布为参照，不会飞到浏览器最右缘。

手机浏览器宽度 < 750px，以上规则不触发，行为与原生小程序端一致。
