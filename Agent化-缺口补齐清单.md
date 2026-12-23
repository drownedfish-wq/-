# 步履不停 Agent 化 —— 缺口补齐清单

> 用途：本文档用于后续改造阅读，梳理「已落地的最小闭环」与「前端已预留但后端未实现的进阶能力」之间的差距，给出补齐路线。
>
> 生成时间：2026-08-18　｜　最近更新：2026-08-31（补齐 7 个能力域的后端 Controller）

---

## 一、现状盘点（结论先行）

### 1.1 已落地（可运行的 Agent 最小闭环）

| 层 | 文件 | 状态 |
|----|------|------|
| 大脑（外部 API） | `DeepSeekServiceImpl.chatWithTools()` | ✅ 已实现，function calling 完整 |
| 工具注册表 | `agent/ToolRegistry.java` | ✅ 7 个工具，全部映射到本地 Service/Mapper |
| 编排器 | `controller/AgentController.java` | ✅ 仅 `/api/agent/chat` 一个端点 |
| 协议 DTO | `dto/ChatRequest.java` / `ChatResponse.java` | ✅ `tools`/`tool_choice`/`tool_calls` 齐全 |
| 前端入口 | `homePages/aiChat/aiChat.vue` → `aiService.agentChat()` | ✅ `useAgent=true` 开关，已接线 |

**结论**：7 个工具的 Function Calling 闭环已经跑通，这是整个 Agent 项目的「心脏」，无需再动。

### 1.2 前端「已预留但未接线」的进阶层

前端存在两个**独立、未被任何页面 import** 的 service 文件，它们是「提前写好、等后端补齐」的高级 Agent 调用层：

| 文件 | 内容 | 被页面引用？ |
|------|------|-------------|
| `services/agentService.js` | 30+ 个 Agent 端点调用（vision/rag/runtime/route/shop/fare/blog/voice/sessions） | ❌ 无任何 `.vue` import |
| `services/agentActionService.js` | Agent 动作执行器（下单/支付/取消/退款/导航跳转） | ❌ 无任何 `.vue` import |

**这两个文件引用的后端端点，绝大多数尚未实现**（后端搜索不到对应 `@RequestMapping`）。

---

## 二、核心断层：前端已调用、后端未实现的端点清单

> 以下按 `agentService.js` 中出现的路径逐一核对后端。**前端有、后端无**的即「缺口」。

| # | 前端调用路径 | 后端现状 | 缺口说明 |
|---|-------------|---------|---------|
| 1 | `/api/agent/chat` | ✅ `AgentController` | 已实现（最小闭环） |
| 2 | `/api/agent/sessions` (POST/GET/DELETE/PUT) | ✅ 已补齐 | 2026-08-31 加到 `AgentController` |
| 3 | `/api/agent/records` (GET/DELETE) | ✅ 已补齐 | 2026-08-31 加到 `AgentController` |
| 4 | `/api/agent/route/recommend` | ✅ 已补齐 | `AgentRouteController` |
| 5 | `/api/agent/route/generate-draft` | ✅ 已补齐 | `AgentRouteController` |
| 6 | `/api/agent/shop/assistant` | ✅ 已补齐 | `AgentShopController` |
| 7 | `/api/agent/shop/recommend` | ✅ 已补齐 | `AgentShopController` |
| 8 | `/api/agent/tools/order/prepare-action` | ✅ 已补齐 | `AgentFareController` |
| 9 | `/api/agent/tools/fare/search` | ✅ 已补齐 | `AgentFareController` |
| 10 | `/api/agent/tools/fare/create-pending-order` | ✅ 已补齐 | `AgentFareController` |
| 11 | `/api/agent/vision/product` | ✅ 已补齐 | `AgentVisionController`（复用智谱 glm-4.6v） |
| 12 | `/api/agent/vision/blog-material` | ✅ 已补齐 | `AgentVisionController` |
| 13 | `/api/agent/vision/scenic` | ✅ 已补齐 | `AgentVisionController` |
| 14 | `/api/agent/vision/ocr` | ✅ 已补齐 | `AgentVisionController` |
| 15 | `/api/agent/rag/query` | ✅ 已补齐 | `AgentRagController` |
| 16 | `/api/agent/rag/status` | ✅ 已补齐 | `AgentRagController` |
| 17 | `/api/agent/rag/export` | ✅ 已补齐 | `AgentRagController` |
| 18 | `/api/agent/rag/sync` | ✅ 已补齐 | `AgentRagController` |
| 19 | `/api/agent/runtime/status` | ⏳ 暂缓 | 运行时能力（P3，重工程，见 3.4） |
| 20 | `/api/agent/runtime/run` | ⏳ 暂缓 | 运行时能力（P3） |
| 21 | `/api/agent/runtime/browser-research` | ⏳ 暂缓 | 运行时能力（P3） |
| 22 | `/api/agent/blog/generate` | ✅ 已补齐 | `AgentBlogController` |
| 23 | `/api/agent/voice/text` | ✅ 已补齐（占位） | `AgentVoiceController`（演示模式，需接讯飞 ASR） |

> 补充：`agentActionService.js` 里引用的业务下单接口（`/fareOrder/createOrder`、`/hotelOrder/createOrder`、`/foodOrder/createOrder` 等）**后端已有**（对应 FareOrderController / HotelOrderController / FoodOrderController），这部分不是缺口，缺的是「Agent 端生成 action 决策」的那一环。

---

## 三、按能力域拆解的补齐清单

### 3.1 会话与记录管理（低优先级，可复用现有）

**现状**：`AIController` 已有 `/api/ai/sessions`、`/api/ai/records`、`/api/ai/create-session` 等完整 CRUD，`ChatRecordService` 也支持 `createSession/saveRecord/getSessionsByUserId/getRecordsBySessionId/deleteSession/clearSessionRecords`。

**缺口**：前端 `agentService` 期望的是 `/api/agent/sessions`、`/api/agent/records` 路径。

**补齐建议（二选一）**：
- **方案 A（推荐，省事）**：前端 `agentService.js` 把 sessions/records 相关调用路径改成 `/api/ai/...`（复用现有），不改后端。
- **方案 B**：在 `AgentController` 里加转发方法（`/api/agent/sessions` → 调 `ChatRecordService`），保持前端不变。

### 3.2 RAG 能力（中优先级，核心增值）

**现状**：只有 `AIController./rag-chat` 的「拼 prompt」式 RAG（`BlogService.searchForRag` 关键词检索 + 拼进 systemPrompt）。

**缺口**：前端期望的是 `AnythingLLM` 式知识库能力（query/status/export/sync），这是把 RAG 从「关键词 LIKE」升级到「知识库」的完整方案。

**补齐建议**：
1. 建 `AgentRagController`（`/api/agent/rag`），实现 `query`（检索增强问答）、`status`、`export`（导出 markdown 知识）、`sync`（同步到 AnythingLLM）。
2. 检索内核复用 `BlogService.searchForRag`，若要上向量检索再单独评估（当前 MySQL LIKE 够用，见方案文档边界）。

### 3.3 视觉能力（中优先级）

**现状**：`aiService.multimodalChat()` 实际只是「发一句"[用户上传了 N 张图片]"」到 `/api/ai/chat`，**没有真正的图片理解**。

**缺口**：`/api/agent/vision/*`（product/blog-material/scenic/ocr）四个端点缺失，前端已写死调用参数。

**补齐建议**：
1. 建 `AgentVisionController`（`/api/agent/vision`）。
2. 视觉模型需接入外部多模态 API（如 DeepSeek-VL 或 Qwen-VL、通义千问 VL），当前 DeepSeek `deepseek-chat` 是纯文本，**不支持图像输入**——这是本域补齐的关键依赖，需先确认要用哪家多模态模型。

### 3.4 运行时 / 任务执行器（低优先级，重工程）

**现状**：`/api/agent/runtime/run`、`/browser-research` 完全缺失。

**缺口**：这是一个「旅行执行器」（travel_executor）概念，含浏览器研究（browser-research），属于重工程，参考方案文档里「多 Agent 是过度工程」的边界判断，**建议暂缓**。

### 3.5 路线 / 商城 / 车票 / 订单（高优先级，业务闭环）

**现状**：
- 后端已有 `RouteController`、`GoodsController`、`FareController`、`FareOrderController`、`OrderController` 等业务接口。
- 前端 `agentActionService.js` 已写好「确认下单→调业务接口」的执行器映射。

**缺口**：缺的是「Agent 决策层」——即让 DeepSeek 通过 function calling 产出 `action`（含 `type` + `payload` + `requiresUserConfirmation`），再交 `agentActionService.execute()` 执行。

**补齐建议**：
1. 在 `ToolRegistry` 里**扩展工具集**（当前 7 个），新增下单/支付/退款/导航类工具定义，并让 `execute()` 路由到对应 Service。
2. 建 `AgentShopController`、`AgentRouteController`、`AgentFareController` 或统一收口到 `AgentController`，实现 `shop/assistant`、`shop/recommend`、`route/recommend`、`route/generate-draft`、`tools/fare/*`、`tools/order/*`。
3. 关键设计：**高风险操作（支付/下单/退款）必须 `requiresUserConfirmation=true`**，前端 `agentActionService` 已实现确认弹窗，后端要保证 action 里带上这个标记。

### 3.6 语音能力（低优先级）

**现状**：`AIController./voice2text` 是**演示占位**（返回固定文本「您好，请问有什么旅行问题需要帮助？」），TODO 注明需接讯飞 SDK。

**缺口**：真正的语音转文字未实现（需讯飞 SDK 或改用云厂商 ASR）。

**补齐建议**：接入讯飞 ASR 或改用 OpenAI/通义的 `whisper` 兼容接口，替换占位逻辑。

---

## 四、补齐优先级排序（建议改造顺序）

| 优先级 | 能力域 | 理由 | 工作量 |
|--------|--------|------|--------|
| P0 | 业务闭环（路线/商城/车票/订单工具） | 最能体现 Agent 价值，且后端业务接口已齐，只需加编排 | 中 |
| P1 | RAG 知识库（query/export/sync） | 提升回答可信度，复用已有检索 | 中 |
| P1 | 视觉能力（vision/ocr） | 依赖外部多模态模型，需先定模型 | 中（有外部依赖） |
| P2 | 会话记录路径对齐 | 纯路径调整，几乎零成本 | 低 |
| P2 | 语音转文字 | 需外部 ASR | 低 |
| P3 | 运行时/浏览器研究 | 重工程，符合「不过度工程」判断，暂缓 | 高 |

---

## 五、改造时的关键注意事项

1. **Java 8 约束**：不能用 Spring AI / LangChain4j，继续用 `RestTemplate` + Jackson 手撸，与现有 `DeepSeekServiceImpl` 风格一致。

2. **多模态模型依赖**：视觉能力需要额外接一个支持图像输入的模型，`deepseek-chat` 不支持。这是唯一需要「新增外部依赖」的点，其余均可复用 DeepSeek。

3. **工具数量克制**：`ToolRegistry` 注释已强调「7 个以内避免选择困难」。扩展工具集时，建议按「场景」拆分工具集（如闲聊场景只挂 7 个核心工具，下单场景挂下单工具），而不是一次性塞 20 个。

4. **高风险操作必须二次确认**：支付/下单/退款类 tool 的结果应返回 `requiresUserConfirmation=true` 的 action，由前端 `agentActionService` 弹窗确认后再调业务接口，**不能让模型直接触发真实支付**。

5. **`@JsonInclude(NON_NULL)` 陷阱**：所有回灌消息的 `content` 不能为 null（历史上导致过 400），`AgentController` 已用 `content==null?"":content` 规避，新端点照此处理。

6. **前端两个 service 文件待接线**：`agentService.js` / `agentActionService.js` 目前是「孤儿文件」，补齐后端后，需要在具体页面（商城、车票、订单、路线等页面）import 并接入，才算真正闭环。

---

## 六、一句话总结

> **后端已跑通「7 工具 Function Calling 最小闭环」，但前端已预置的「视觉 / RAG 知识库 / 运行时 / 业务下单动作」四类进阶 Agent 端点，后端几乎全部未实现。补齐的优先级应为：业务闭环（P0）> RAG + 视觉（P1）> 会话对齐 + 语音（P2）> 运行时研究（P3，建议暂缓）。**

---

## 七、本次补齐记录（2026-08-31）

### 7.1 新增文件清单

| 文件 | 端点 | 复用能力 |
|------|------|---------|
| `controller/AgentRagController.java` | `/api/agent/rag/query·status·export·sync` | `BlogService.searchForRag` + `DeepSeekService` |
| `controller/AgentVisionController.java` | `/api/agent/vision/product·blog-material·scenic·ocr` | `ZhipuUtils`（glm-4.6v 多模态） |
| `controller/AgentRouteController.java` | `/api/agent/route/recommend·generate-draft` | `RouteAiService.generateRoutes` |
| `controller/AgentShopController.java` | `/api/agent/shop/assistant·recommend` | `GoodsService` + `DeepSeekService` |
| `controller/AgentFareController.java` | `/api/agent/tools/fare/*·order/*` | `FareService` + `FareOrderService` |
| `controller/AgentBlogController.java` | `/api/agent/blog/generate` | `DeepSeekService` + `BlogService` |
| `controller/AgentVoiceController.java` | `/api/agent/voice/text` | 占位（需接讯飞 ASR） |

### 7.2 修改文件清单

| 文件 | 改动 |
|------|------|
| `controller/AgentController.java` | 补充 sessions/records 的 CRUD 端点（复用 `ChatRecordService`） |

### 7.3 关键设计决策

1. **视觉能力零新增依赖**：复用项目已接入的智谱 `glm-4.6v`（`ZhipuUtils.sendVisionMessage`），无需另接 DeepSeek-VL 等外部模型。
2. **路线能力零重复实现**：`RouteAiService.generateRoutes` 已完整实现「AI 生成 + 本地数据回退」，Controller 只做参数包装。
3. **高风险操作二次确认**：车票下单/支付/取消/退款返回的 `action` 统一带 `requiresUserConfirmation=true` + `autoExecute=false`，由前端 `agentActionService` 弹窗确认后执行，模型不会直接触发真实支付。
4. **语音/运行时暂缓**：语音转文字是演示占位（真实需接讯飞 ASR SDK）；运行时（run/browser-research）属 P3 重工程，维持「暂缓」判断。

### 7.4 遗留事项

- **待编译**：系统无 Maven，本批 7 个新 Controller + 1 个修改的 Java 代码尚未编译进 jar，需在 IDEA 里重新 build。
- **待接线**：前端 `agentService.js` / `agentActionService.js` 仍是「孤儿文件」，补齐后端后需在商城/车票/订单/路线等页面 import 接入，才算端到端闭环。
- **rename 占位**：`AgentController.renameSession` 目前仅返回成功，未真正更新会话标题（`ChatRecordService` 无 rename 方法，需下沉实现）。
