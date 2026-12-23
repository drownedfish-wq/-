# 步履不停 Agent 化实施方案
## —— Function Calling 最小闭环

> 核心思路只有一句：**让 DeepSeek 通过 function calling 自己决定要不要调你已有的那堆 Controller 接口。**
>
> 不换框架、不换模型、不加 Java 17 依赖、不动数据库主结构。
> 后端新增 3 个文件 + 改 2 个文件，前端改 1 个页面，即可跑通完整 Agent 闭环。

---

## 实施进度总览

> 最近更新：2026-07-13

| 阶段 | 状态 | 完成时间 | 备注 |
|------|------|---------|------|
| 里程碑 1：后端 Agent 闭环 | ✅ 已完成 | 2026-07-02 | 7 个文件全部落地；2026-07-13 修复 400 + DeepSeekService import |
| 里程碑 2：前端接入 + 灰度 | ✅ 代码完成 | 2026-07-02 | aiChat.vue + aiService.js 已接入 useAgent 开关，待实际灰度验证 |
| 里程碑 3：下线旧正则 + 工具调优 | ⏳ 待开始 | — | 需先跑通里程碑 2 的灰度验证，确认工具调用准确率 |

**当前阻塞项**：无。后端 400 已修复（根因：assistant 消息 content=null 被 `@JsonInclude(NON_NULL)` 跳过，导致 DeepSeek 报 400）。

**下一步行动**：重启后端 → Postman 测 `/api/agent/chat` → 跑验收用例 1-10 → 确认无 400 后开前端灰度。

---

## 一、改造目标与边界

### 1.1 目标
把现有的「前端正则识别意图 → 后端拼 systemPrompt → DeepSeek 生成一段话」管道模式，替换为「DeepSeek function calling 自主决策 → 调已有接口 → 回灌结果 → 生成最终回复」的 Agent 模式。

### 1.2 不做什么（明确边界）
| 不做 | 原因 |
|------|------|
| 不上 Spring AI / LangChain4j | 它们要 Java 17+，本项目 Java 8，强上等于重写项目 |
| 不引入向量数据库 | 现有 MySQL `LIKE` 检索够用，向量库是另一个量级的工程 |
| 不做多 Agent 协作 | deepseek-chat 不是 thinking 模型，超过 3 步工具链会丢失推理，多 Agent 是过度工程 |
| 不做长期记忆向量库 | 把用户画像作为 systemPrompt 注入即可，无需独立记忆模块 |
| 不换 deepseek-reasoner | reasoner 不支持 function calling，与本次目标冲突 |

### 1.3 技术栈约束（已核实）
- Java 8 + SpringBoot 2.6.13
- DeepSeek `deepseek-chat` 模型（**支持 OpenAI 兼容的 function calling**）
- 无 AI 框架，纯 `RestTemplate` 手撸 HTTP
- 单体部署（Redis + MySQL + RabbitMQ）

---

## 二、总体架构对比

### 2.1 现状（管道式）
```
用户消息
  │
  ▼
前端 aiChat.vue
  ├─ 正则识别意图（_detectPhotographyIntent / extractKeywordsFromMessage）
  ├─ 根据意图选接口：/budget/estimate 或 /rag-chat 或 /generate-itinerary
  └─ 把检索结果拼进 systemPrompt
  │
  ▼
后端 AIController.{simpleChat|chat|ragChat|generateItinerary}
  └─ DeepSeekService.chat(systemPrompt, userMessage)  ← 单次调用
  │
  ▼
DeepSeek 返回一段字符串 → 存 chat_record → 前端展示
```

**问题**：意图识别在前端硬编码，准确率 ~60%；多方案无法组合；无反思能力。

### 2.2 目标（Agent 式）
```
用户消息
  │
  ▼
后端 AgentController.agentChat  ← 唯一入口
  │
  ▼
[循环最多 3 次]
  ├─ 把 {历史消息 + 工具列表} 发给 DeepSeek
  ├─ DeepSeek 返回：
  │    ├─ 普通回复 → 结束循环，返回给用户
  │    └─ tool_calls → 进入下一步
  ├─ ToolRegistry.execute(toolName, args) → 调对应 Service
  └─ 工具结果作为 role=tool 消息回灌进消息列表
  │
  ▼
DeepSeek 综合工具结果生成最终回复 → 存 chat_record → 前端展示
```

**收益**：意图识别准确率 90%+；一个用户消息可触发多工具组合调用；前端那堆正则全部下线。

---

## 三、改动清单总览

| 状态 | 类型 | 文件 | 改动 | 完成时间 |
|------|------|------|------|---------|
| ✅ | — | （ToolDefinition.java 已并入 ToolRegistry，未单独建文件） | — | — |
| ✅ | **新建** | `agent/ToolRegistry.java` | 工具注册表 + 执行器（核心） | 2026-07-02 |
| ✅ | **新建** | `controller/AgentController.java` | Agent 聊天端点 `/api/agent/chat` | 2026-07-02 |
| ✅ | **改** | `dto/ChatRequest.java` | 加 `tools` / `tool_choice` 字段 + Tool/Function/ToolCall/FunctionCall 内部类 | 2026-07-02 |
| ✅ | **改** | `dto/ChatResponse.java` | Message 加 `tool_calls` 字段 | 2026-07-02 |
| ✅ | **改** | `service/DeepSeekService.java` + `Impl` | 新增 `chatWithTools()` 方法 | 2026-07-02（import 修复 2026-07-13） |
| ✅ | **改** | `controller/AIController.java` | `@RequestMapping` 去掉 `/api/agent` 别名（避免与 AgentController 冲突） | 2026-07-02 |
| ✅ | **改** | `application.properties` | API Key 改环境变量 `${DEEPSEEK_API_KEY:默认}` + `agent.max-tool-rounds=4` | 2026-07-02 |
| ✅ | **改**（前端） | `homePages/services/aiService.js` | 加 `agentChat()` 方法调 `/api/agent/chat` | 2026-07-02 |
| ✅ | **改**（前端） | `homePages/aiChat/aiChat.vue` | `useAgent:true` 开关 + `_sendToAgent`/`_toolLabel` 方法 + sendMsg 分支 | 2026-07-02 |
| ⏳ | **新建**（可选） | `sql/agent_tool_log.sql` | 工具调用日志表（第一版不做，日志里打印即可） | — |

**不动**：所有现有 Controller、Service、Mapper、数据库主表。Agent 是在现有接口之上加的一层编排，旧接口照常工作。

---

## 四、详细改动

### 4.1 DTO 扩展：ChatRequest 加 tools 字段

文件：`src/main/java/com/cxx/dto/ChatRequest.java`

在现有类基础上新增 `tools` 字段和 `tool_choice` 字段，以及 tool 相关的内部类。

```java
package com.cxx.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatRequest {
    private String model;
    private List<Message> messages;
    private boolean stream = false;

    @JsonProperty("max_tokens")
    private Integer maxTokens = 2048;

    private Double temperature = 0.7;

    @JsonProperty("top_p")
    private Double topP = 1.0;

    @JsonProperty("frequency_penalty")
    private Double frequencyPenalty = 0.0;

    @JsonProperty("presence_penalty")
    private Double presencePenalty = 0.0;

    // ===== 新增：function calling 支持 =====
    /** 工具列表，传给 DeepSeek 让它自主选择调用 */
    private List<Tool> tools;

    /** "auto" = 模型自主决定；"none" = 不调用；指定工具名 = 强制调用 */
    @JsonProperty("tool_choice")
    private String toolChoice;
    // ========================================

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Message {
        private String role;            // system / user / assistant / tool
        private Object content;         // String 或 List<ContentPart>；tool 消息时为工具结果字符串

        @JsonProperty("tool_calls")
        private List<ToolCall> toolCalls;   // assistant 消息携带的函数调用

        @JsonProperty("tool_call_id")
        private String toolCallId;          // role=tool 时必填，对应 tool_calls 的 id

        public Message() {}

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public Message(String role, List<ContentPart> contentParts) {
            this.role = role;
            this.content = contentParts;
        }
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ContentPart {
        private String type = "text";
        private String text;
        public ContentPart() {}
        public ContentPart(String text) { this.text = text; }
    }

    // ===== 新增内部类 =====

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Tool {
        private String type = "function";
        private Function function;
        public Tool() {}
        public Tool(Function function) { this.function = function; }
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Function {
        private String name;
        private String description;
        private Object parameters;   // JSON Schema 对象，直接用 Map 即可
        public Function() {}
        public Function(String name, String description, Object parameters) {
            this.name = name;
            this.description = description;
            this.parameters = parameters;
        }
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ToolCall {
        private String id;           // 模型生成的调用 ID，如 "call_abc123"
        private String type = "function";
        private FunctionCall function;
        public ToolCall() {}
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FunctionCall {
        private String name;         // 工具名
        private String arguments;    // JSON 字符串形式的参数
        public FunctionCall() {}
    }
}
```

> **注意**：`@JsonInclude(NON_NULL)` 是关键——`tool_calls` 为 null 时不序列化，避免 DeepSeek 报参数错误。现有调用（不带 tools）完全不受影响。

---

### 4.2 新建 ToolRegistry：工具注册与执行（核心）

文件：`src/main/java/com/cxx/agent/ToolRegistry.java`

这是整个 Agent 化的心脏。它做两件事：
1. `getToolDefinitions()` —— 返回工具 schema 列表，传给 DeepSeek
2. `execute(toolName, arguments)` —— 根据工具名路由到对应 Service，返回 JSON 字符串

```java
package com.cxx.agent;

import com.cxx.dto.ChatRequest;
import com.cxx.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Agent 工具注册表
 * - getToolDefinitions(): 返回工具 schema，传给 DeepSeek function calling
 * - execute(name, args):  路由到对应 Service 执行，返回 JSON 字符串
 *
 * 工具数量控制在 7 个以内，避免 deepseek-chat 选择困难。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolRegistry {

    private final BudgetService budgetService;
    private final LocalSpotService localSpotService;
    private final TripContextService tripContextService;
    private final RecommendService recommendService;
    private final UserPreferenceService userPreferenceService;
    private final BlogService blogService;
    private final AttractionsService attractionsService;   // 若无此 Service，直接注入 AttractionsMapper

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ======================== 1. 工具 Schema 定义 ========================

    public List<ChatRequest.Tool> getToolDefinitions() {
        List<ChatRequest.Tool> tools = new ArrayList<>();

        // 1) 预算估算
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "estimate_budget",
            "估算旅行预算。当用户提到预算、花费、多少钱、费用、性价比时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":     {\"type\": \"string\", \"description\": \"目的地城市，如 杭州或 成都\"},\n" +
                "    \"days\":     {\"type\": \"integer\", \"description\": \"旅行天数，默认 3\"},\n" +
                "    \"persons\":  {\"type\": \"integer\", \"description\": \"出行人数，默认 2\"},\n" +
                "    \"theme\":    {\"type\": \"string\", \"description\": \"出行主题：couple/family/photography/backpacking，默认 couple\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\"]\n" +
                "}")
        )));

        // 2) 景点查询
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_attractions",
            "查询某个省份或城市的景点列表。当用户问哪里好玩、有什么景点、推荐景点时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"keyword\": {\"type\": \"string\", \"description\": \"省份名或景点关键词，如 浙江、西湖、成都\"}\n" +
                "  },\n" +
                "  \"required\": [\"keyword\"]\n" +
                "}")
        )));

        // 3) 小众地点检索
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_local_spot",
            "搜索小众、冷门、本地人才知道的旅行地点。当用户提到小众、冷门、人少、避开人流、本地人推荐时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":         {\"type\": \"string\", \"description\": \"城市名\"},\n" +
                "    \"keyword\":      {\"type\": \"string\", \"description\": \"关键词，如 隐秘、拍照、文艺\"},\n" +
                "    \"category\":     {\"type\": \"string\", \"description\": \"分类：景点/美食/店铺/街区\"},\n" +
                "    \"limit\":        {\"type\": \"integer\", \"description\": \"返回数量，默认 5\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\"]\n" +
                "}")
        )));

        // 4) 行程上下文（天气+节假日）
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "get_trip_context",
            "获取某城市某日期的天气、节假日、出行提示。当用户提到具体出行日期、问天气、问节假日安排、问适不适合出行时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":      {\"type\": \"string\", \"description\": \"城市名\"},\n" +
                "    \"startDate\": {\"type\": \"string\", \"description\": \"出行日期 yyyy-MM-dd\"},\n" +
                "    \"days\":      {\"type\": \"integer\", \"description\": \"天数，默认 3\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\", \"startDate\"]\n" +
                "}")
        )));

        // 5) 周边服务（摄影师/酒店/租车等）
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "get_nearby_services",
            "查询目的地的周边服务：摄影师/跟拍、酒店、租车、美食等。当用户提到拍写真、跟拍、住宿、租车、找美食时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"city\":  {\"type\": \"string\", \"description\": \"城市名\"},\n" +
                "    \"types\": {\"type\": \"string\", \"description\": \"服务类型，逗号分隔：photographer,hotel,rental,food\"},\n" +
                "    \"limit\": {\"type\": \"integer\", \"description\": \"每类返回数量，默认 3\"}\n" +
                "  },\n" +
                "  \"required\": [\"city\", \"types\"]\n" +
                "}")
        )));

        // 6) 用户画像
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "get_user_preference",
            "获取当前用户的旅行偏好画像（基于历史行为生成）。当需要个性化推荐、或用户问 根据我的喜好/适合我 时调用。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"userId\": {\"type\": \"integer\", \"description\": \"用户ID\"}\n" +
                "  },\n" +
                "  \"required\": [\"userId\"]\n" +
                "}")
        )));

        // 7) 游记 RAG 检索
        tools.add(new ChatRequest.Tool(new ChatRequest.Function(
            "search_blog_rag",
            "检索本平台真实用户的游记经验。当用户问攻略、经验、真实体验、避坑、别人怎么玩时调用，用于增强回答可信度。",
            schema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"keywords\": {\"type\": \"array\", \"items\": {\"type\": \"string\"}, \"description\": \"检索关键词列表，如 [\\\"杭州\\\", \\\"亲子\\\"]\"},\n" +
                "    \"limit\":    {\"type\": \"integer\", \"description\": \"返回游记数量，默认 3\"}\n" +
                "  },\n" +
                "  \"required\": [\"keywords\"]\n" +
                "}")
        )));

        return tools;
    }

    // ======================== 2. 工具执行路由 ========================

    /**
     * 执行工具调用，返回 JSON 字符串（作为 role=tool 消息回灌给模型）
     */
    public String execute(String toolName, Map<String, Object> args) {
        try {
            Object result;
            switch (toolName) {
                case "estimate_budget":
                    result = budgetService.estimate(
                        str(args, "city", ""),
                        toInt(args.get("days"), 3),
                        toInt(args.get("persons"), 2),
                        str(args, "theme", "couple"));
                    break;

                case "search_attractions": {
                    String kw = str(args, "keyword", "");
                    // 复用 AttractionsController 已有逻辑：先按名称模糊查
                    result = attractionsService.searchByName(kw);
                    break;
                }

                case "search_local_spot":
                    result = localSpotService.search(
                        str(args, "city", null),
                        str(args, "keyword", null),
                        str(args, "category", null),
                        toInt(args.get("limit"), 5),
                        false);
                    break;

                case "get_trip_context":
                    result = tripContextService.getTripContext(
                        str(args, "city", ""),
                        str(args, "startDate", ""),
                        toInt(args.get("days"), 3));
                    break;

                case "get_nearby_services":
                    result = recommendService.getNearbyServices(
                        str(args, "city", null),
                        str(args, "types", ""),
                        toInt(args.get("limit"), 3));
                    break;

                case "get_user_preference":
                    result = userPreferenceService.getPreference(
                        toLong(args.get("userId")), false);
                    break;

                case "search_blog_rag": {
                    @SuppressWarnings("unchecked")
                    List<String> kws = (List<String>) args.getOrDefault("keywords", Collections.emptyList());
                    result = blogService.searchForRag(kws, 3, toInt(args.get("limit"), 5));
                    break;
                }

                default:
                    return "{\"error\": \"未知工具: " + toolName + "\"}";
            }

            // 截断过长结果，防止 token 爆炸
            String json = objectMapper.writeValueAsString(result);
            if (json.length() > 2000) {
                json = json.substring(0, 2000) + "...(已截断)";
            }
            log.info("[ToolExec] {} → 结果长度 {}", toolName, json.length());
            return json;

        } catch (Exception e) {
            log.error("[ToolExec] {} 执行失败", toolName, e);
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }

    // ======================== 辅助方法 ========================

    /** 把 JSON Schema 字符串解析成 Map（DeepSeek 需要 JSONObject 形式的 parameters） */
    private Object schema(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("schema 解析失败", e);
        }
    }

    private String str(Map<String, Object> m, String k, String def) {
        Object v = m.get(k);
        return v == null ? def : v.toString();
    }

    private int toInt(Object v, int def) {
        if (v == null) return def;
        try { return ((Number) v).intValue(); }
        catch (Exception e) { try { return Integer.parseInt(v.toString()); }
        catch (Exception ex) { return def; } }
    }

    private long toLong(Object v) {
        if (v == null) return 0L;
        try { return ((Number) v).longValue(); }
        catch (Exception e) { try { return Long.parseLong(v.toString()); }
        catch (Exception ex) { return 0L; } }
    }
}
```

> **关于依赖注入**：`ToolRegistry` 直接注入 Service 层（而非 Controller），这是正确的——Controller 只是 HTTP 入口，业务逻辑在 Service。如果某个能力只有 Controller 没有 Service（如 Attractions），需要把查询逻辑下沉到 Service 或直接注入 Mapper。上面代码里 `attractionsService.searchByName(kw)` 需要你在 `AttractionsService` 里补一个方法（其实就是把 `AttractionsController.getAttractionByName` 里的查询逻辑搬过去）。

---

### 4.3 扩展 DeepSeekService：chatWithTools()

#### 4.3.1 接口新增方法

文件：`src/main/java/com/cxx/service/DeepSeekService.java`

```java
/**
 * 带 function calling 的聊天（Agent 核心方法）
 * @param messages 完整消息列表（含 system / user / assistant / tool）
 * @param tools    工具列表，null 表示不启用工具
 * @return DeepSeek 原始响应（含可能的 tool_calls）
 */
ChatResponse chatWithTools(List<ChatRequest.Message> messages, List<ChatRequest.Tool> tools);
```

#### 4.3.2 实现类

文件：`src/main/java/com/cxx/service/impl/DeepSeekServiceImpl.java`

在现有类里新增方法（不动原有方法）：

```java
/**
 * 带 function calling 的聊天 —— Agent 核心
 * 与 chat() 的区别：直接返回 ChatResponse 对象（含 tool_calls），不抽取 content 字符串
 */
@Override
public ChatResponse chatWithTools(List<ChatRequest.Message> messages, List<ChatRequest.Tool> tools) {
    String url = baseUrl + "/chat/completions";
    try {
        HttpHeaders headers = createHeaders();

        ChatRequest request = new ChatRequest();
        request.setModel(model);
        request.setMessages(messages);
        request.setTemperature(0.3);          // 工具调用时降低随机性，决策更稳定
        request.setMaxTokens(maxTokens);
        if (tools != null && !tools.isEmpty()) {
            request.setTools(tools);
            request.setToolChoice("auto");    // 让模型自主决定
        }

        HttpEntity<ChatRequest> entity = new HttpEntity<>(request, headers);
        ResponseEntity<String> response = restTemplate.exchange(
            url, HttpMethod.POST, entity, String.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            return objectMapper.readValue(response.getBody(), ChatResponse.class);
        }
        log.error("chatWithTools API失败，状态码：{}", response.getStatusCode());
        return null;

    } catch (org.springframework.web.client.HttpClientErrorException e) {
        log.error("chatWithTools HTTP错误：{}，响应：{}", e.getStatusCode(), e.getResponseBodyAsString());
        return null;
    } catch (Exception e) {
        log.error("chatWithTools 异常", e);
        return null;
    }
}
```

> **关键点**：`temperature` 设为 0.3（比普通聊天 0.7 低），让工具选择决策更稳定。这是 function calling 的最佳实践。

---

### 4.4 改 ChatResponse：Message 支持 tool_calls

文件：`src/main/java/com/cxx/dto/ChatResponse.java`

需确认现有结构，在其 `Message` 内部类加上 `tool_calls` 字段：

```java
@Data
public static class Message {
    private String role;
    private String content;
    private String reasoning_content;

    // ===== 新增 =====
    @JsonProperty("tool_calls")
    private List<ChatRequest.ToolCall> toolCalls;
    // ================
}
```

> 加一个 nullable 字段，不影响现有反序列化。

---

### 4.5 新建 AgentController：Agent 聊天端点

文件：`src/main/java/com/cxx/controller/AgentController.java`

这是 Agent 的编排器，实现「调用 → 检测 tool_calls → 执行工具 → 回灌 → 再调用」的循环。

```java
package com.cxx.controller;

import com.cxx.agent.ToolRegistry;
import com.cxx.dto.ChatRequest;
import com.cxx.dto.ChatResponse;
import com.cxx.entity.R;
import com.cxx.service.ChatRecordService;
import com.cxx.service.DeepSeekService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Agent 聊天控制器
 * 入口：POST /api/agent/chat
 *
 * 执行流程：
 *   1. 组装 system + 历史 + user 消息 + 工具列表，调 DeepSeek
 *   2. 若返回 tool_calls → 执行工具 → 结果作为 tool 消息回灌 → 回到步骤 1
 *   3. 若返回普通文本 → 存记录 → 返回给前端
 *   4. 最多循环 4 次（防止死循环）
 */
@Slf4j
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final DeepSeekService deepSeekService;
    private final ToolRegistry toolRegistry;
    private final ChatRecordService chatRecordService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 单次会话最大工具调用轮数，防止死循环 */
    private static final int MAX_TOOL_ROUNDS = 4;

    private static final String AGENT_SYSTEM_PROMPT =
        "你是「步履不停」旅行小程序的智能旅行助手。你可以调用工具获取真实数据来回答用户问题。\n" +
        "使用工具的原则：\n" +
        "1. 用户提到预算、景点、天气、小众地点、周边服务、攻略经验时，主动调用对应工具获取真实数据\n" +
        "2. 不要编造数据，工具返回什么就用什么\n" +
        "3. 一次可以调用多个工具（并行），也可以串行调用（用前一个工具的结果决定下一个调用）\n" +
        "4. 拿到工具结果后，用自然、像真人聊天的中文总结给用户，别像模板\n" +
        "5. 如果用户的问题不需要工具就能回答（比如闲聊、常识），直接回答，不要为了调用而调用";

    @PostMapping("/chat")
    public R agentChat(@RequestBody Map<String, Object> req) {
        try {
            String userId = strVal(req, "userId");
            String sessionIdStr = strVal(req, "sessionId");
            String message = strVal(req, "message");
            if (userId == null || userId.trim().isEmpty()) {
                return R.error("缺少 userId");
            }
            if (message == null || message.trim().isEmpty()) {
                return R.error("消息不能为空");
            }

            // 1. 处理 sessionId（复用现有会话机制）
            Long sessionId;
            if (sessionIdStr == null || sessionIdStr.trim().isEmpty()) {
                String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;
                sessionId = chatRecordService.createSession(userId, title);
            } else {
                try { sessionId = Long.parseLong(sessionIdStr); }
                catch (NumberFormatException e) { return R.error("sessionId 格式错误"); }
            }

            // 2. 保存用户消息
            chatRecordService.saveRecord(sessionId, userId, message, "user");

            // 3. 组装消息列表
            List<ChatRequest.Message> messages = new ArrayList<>();
            messages.add(new ChatRequest.Message("system", AGENT_SYSTEM_PROMPT));
            messages.add(new ChatRequest.Message("user", message));

            // 4. 获取工具列表
            List<ChatRequest.Tool> tools = toolRegistry.getToolDefinitions();

            // 5. Agent 循环
            String finalReply = null;
            List<Map<String, Object>> toolCallLog = new ArrayList<>();  // 记录工具调用过程（可选回传前端展示）

            for (int round = 0; round < MAX_TOOL_ROUNDS; round++) {
                ChatResponse resp = deepSeekService.chatWithTools(messages, tools);
                if (resp == null || resp.getChoices() == null || resp.getChoices().isEmpty()) {
                    finalReply = "AI 服务暂时不可用，请稍后重试";
                    break;
                }

                ChatResponse.Choice choice = resp.getChoices().get(0);
                ChatResponse.Message aiMsg = choice.getMessage();

                // 情况 A：模型返回普通文本回复 → 结束
                if (aiMsg.getToolCalls() == null || aiMsg.getToolCalls().isEmpty()) {
                    finalReply = aiMsg.getContent();
                    break;
                }

                // 情况 B：模型返回 tool_calls → 执行工具
                // 先把 assistant 消息（含 tool_calls）加入消息列表
                ChatRequest.Message assistantMsg = new ChatRequest.Message();
                assistantMsg.setRole("assistant");
                assistantMsg.setContent(aiMsg.getContent());   // 可能为 null
                assistantMsg.setToolCalls(aiMsg.getToolCalls());
                messages.add(assistantMsg);

                // 逐个执行工具调用，结果作为 tool 消息回灌
                for (ChatRequest.ToolCall tc : aiMsg.getToolCalls()) {
                    String toolName = tc.getFunction().getName();
                    String argsJson = tc.getFunction().getArguments();

                    log.info("[Agent] round={} 调用工具 {} args={}", round, toolName, argsJson);

                    Map<String, Object> args;
                    try {
                        args = objectMapper.readValue(argsJson, Map.class);
                    } catch (Exception e) {
                        args = new HashMap<>();
                    }

                    String toolResult = toolRegistry.execute(toolName, args);

                    // 记录日志（可回传前端展示"AI 正在查询..."）
                    Map<String, Object> logEntry = new HashMap<>();
                    logEntry.put("round", round);
                    logEntry.put("tool", toolName);
                    logEntry.put("args", args);
                    toolCallLog.add(logEntry);

                    // 作为 role=tool 消息回灌
                    ChatRequest.Message toolMsg = new ChatRequest.Message();
                    toolMsg.setRole("tool");
                    toolMsg.setContent(toolResult);
                    toolMsg.setToolCallId(tc.getId());
                    messages.add(toolMsg);
                }
                // 循环回到顶部，带工具结果再调一次 DeepSeek
            }

            if (finalReply == null) {
                finalReply = "抱歉，处理这个问题需要太多步骤了，能换个方式问一下吗？";
            }

            // 6. 保存 AI 回复
            chatRecordService.saveRecord(sessionId, userId, finalReply, "ai");

            // 7. 返回（含工具调用过程，前端可展示"AI 查询了预算、景点..."）
            Map<String, Object> data = new HashMap<>();
            data.put("response", finalReply);
            data.put("sessionId", sessionId);
            data.put("toolCalls", toolCallLog);   // 可选：前端展示思考过程
            return R.success(data);

        } catch (Exception e) {
            log.error("Agent 聊天失败", e);
            return R.error("Agent 服务异常：" + e.getMessage());
        }
    }

    private String strVal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }
}
```

---

### 4.6 数据库（可选日志表）

文件：`sql/agent_tool_log.sql`

```sql
-- Agent 工具调用日志表（观测与调优用，不影响主流程）
CREATE TABLE IF NOT EXISTS `agent_tool_log` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `session_id`   BIGINT       COMMENT '聊天会话ID',
  `user_id`      VARCHAR(64)  COMMENT '用户ID',
  `round`        INT          COMMENT '第几轮工具调用',
  `tool_name`    VARCHAR(50)  COMMENT '工具名',
  `args_json`    TEXT         COMMENT '调用参数',
  `result_json`  TEXT         COMMENT '返回结果（已截断）',
  `cost_ms`      INT          COMMENT '耗时毫秒',
  `success`      TINYINT(1)   DEFAULT 1 COMMENT '是否成功',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session` (`session_id`),
  KEY `idx_tool` (`tool_name`)
) COMMENT='Agent 工具调用日志';
```

> 这张表是可选的。第一版可以不做持久化，只在日志里打印。上线跑一周看日志，确认工具调用稳定后再落表。

---

### 4.7 配置安全改动

文件：`src/main/resources/application.properties`

```properties
# ===== 修改前（明文，危险）=====
# deepseek.api.key=YOUR_DEEPSEEK_API_KEY

# ===== 修改后（环境变量注入）=====
deepseek.api.key=${DEEPSEEK_API_KEY:}
deepseek.api.base-url=${DEEPSEEK_BASE_URL:https://api.deepseek.com}
deepseek.api.model=${DEEPSEEK_MODEL:deepseek-chat}

# ===== 新增：Agent 相关配置 =====
# Agent 单次会话最大工具调用轮数
agent.max-tool-rounds=4
# RestTemplate 超时（Agent 会多轮调用，必须设超时防止挂死）
spring.rest-template.connect-timeout=10000
spring.rest-template.read-timeout=60000
```

> 保留冒号后的默认值是为了本地开发方便，**生产环境务必通过环境变量注入**，并在部署脚本里 `export DEEPSEEK_API_KEY=xxx`。

---

## 五、前端改动（最小化）

文件：`uniapp-travel-social/.../aiChat.vue`

前端只需新增一条调用路径，**不改现有逻辑**（灰度共存）。

### 5.1 新增 Agent 调用方法

```javascript
// 新增：Agent 聊天（function calling 路径）
async sendToAgent(message) {
  const res = await uni.request({
    url: `${this.baseUrl}/api/agent/chat`,
    method: 'POST',
    data: {
      userId: this.userId,
      sessionId: this.sessionId,
      message: message
    }
  })
  if (res.data.code === 1) {
    const { response, toolCalls } = res.data.data
    // 可选：展示 AI 调用了哪些工具
    if (toolCalls && toolCalls.length > 0) {
      const toolsText = toolCalls.map(t => `🔍 查询了 ${this.toolLabel(t.tool)}`).join('\n')
      this.messages.push({ role: 'system', content: toolsText })
    }
    return response
  }
  throw new Error(res.data.msg || 'Agent 调用失败')
},

toolLabel(name) {
  const map = {
    estimate_budget: '预算',
    search_attractions: '景点',
    search_local_spot: '小众地点',
    get_trip_context: '天气节假日',
    get_nearby_services: '周边服务',
    get_user_preference: '你的偏好',
    search_blog_rag: '真实游记'
  }
  return map[name] || name
}
```

### 5.2 发送消息时走 Agent 路径

在现有 `sendMsg` 方法里，增加一个开关：

```javascript
async sendMsg() {
  // ... 现有校验 ...
  try {
    let reply
    if (this.useAgent) {          // 新增开关，默认 true 走 Agent
      reply = await this.sendToAgent(this.inputMsg)
    } else {
      reply = await this.sendToRagChat(this.inputMsg)  // 保留旧路径做回退
    }
    this.messages.push({ role: 'ai', content: reply })
  } catch (e) {
    this.messages.push({ role: 'ai', content: '出错了，稍后重试' })
  }
}
```

> 用 `useAgent` 开关做灰度：出问题可秒切回旧的 `/api/ai/rag-chat`。

---

## 六、完整执行流程示例

用户输入：**「杭州 3 天 2 人预算 5000，想拍写真，下周去」**

```
Round 0:
  messages = [system, user("杭州3天2人预算5000想拍写真下周去")]
  → DeepSeek 返回 tool_calls:
      - estimate_budget({city:"杭州", days:3, persons:2, theme:"photography"})
      - get_nearby_services({city:"杭州", types:"photographer"})
      - get_trip_context({city:"杭州", startDate:"2026-07-09", days:3})

  ToolRegistry.execute() 并行调三个 Service:
      → BudgetService.estimate("杭州",3,2,"photography") → {total: 4800, ...}
      → RecommendService.getNearbyServices("杭州","photographer",3) → [3个摄影师]
      → TripContextService.getTripContext("杭州","2026-07-09",3) → {weather:..., holiday:...}

  三条 tool 消息回灌

Round 1:
  messages = [system, user, assistant(tool_calls), tool(budget), tool(nearby), tool(context)]
  → DeepSeek 综合三个工具结果，返回自然语言:
      "帮你看了下，杭州3天2人摄影主题大概4800元，在你5000预算内。
       下周三到周五天气不错，不下雨。给你找了3个杭州本地摄影师...
       要不要我帮你排一下具体行程？"

  无 tool_calls → 循环结束，返回前端
```

**前端展示**：
```
🔍 查询了预算
🔍 查询了周边服务
🔍 查询了天气节假日

AI：帮你看了下，杭州3天2人摄影主题大概4800元……
```

---

## 七、实施步骤（3 个里程碑）

### 里程碑 1：后端 Agent 闭环（2-3 天）✅ 已完成 2026-07-02
- [x] 改 `ChatRequest.java` 加 tools 字段 ✅ 2026-07-02
- [x] 改 `ChatResponse.java` 加 tool_calls 字段 ✅ 2026-07-02
- [x] 新建 `ToolRegistry.java` ✅ 2026-07-02
- [x] `DeepSeekService` 加 `chatWithTools()` ✅ 2026-07-02（2026-07-13 修复 import 漏 ChatResponse + 增强 400 错误日志）
- [x] 新建 `AgentController.java` ✅ 2026-07-02（2026-07-13 修复 assistant content=null 导致的 400）
- [x] `application.properties` 改环境变量 ✅ 2026-07-02
- [x] `AIController.java` 去掉 `/api/agent` 别名（避免路径冲突）✅ 2026-07-02
- [ ] Postman 测 `/api/agent/chat` 跑通 7 个工具 ⏳ 待执行（400 已修复，待重启验证）

**验收**：用 Postman 发 `{"userId":"1","message":"杭州3天预算5000"}`，确认返回里含 `toolCalls` 数组且 `response` 是综合回复。

**修复记录**：
1. `DeepSeekService.java` 漏 import `ChatResponse` → 已补 `import com.cxx.dto.ChatResponse;`
2. HTTP 400 根因：Agent 第二轮回灌 assistant 消息时 `content=null` 被 `@JsonInclude(NON_NULL)` 跳过 → DeepSeek 因 assistant 消息缺 content 字段报 400 → 已改为 `content == null ? "" : content`
3. `chatWithTools()` 增加请求体和响应体日志，后续 400 可直接看日志定位

### 里程碑 2：前端接入 + 灰度（1-2 天）✅ 代码完成 2026-07-02，⏳ 待灰度验证
- [x] `aiChat.vue` 加 `sendToAgent` 方法 + `useAgent` 开关 ✅ 2026-07-02
- [x] `aiService.js` 加 `agentChat()` 方法 ✅ 2026-07-02
- [x] 工具调用过程展示（"已查询：调用了 预算、周边服务..."）✅ 2026-07-02
- [ ] 灰度：先对 10% 用户开启 `useAgent=true` ⏳ 待执行
- [ ] 观察日志，确认工具调用准确率 ⏳ 待执行

### 里程碑 3：下线旧正则 + 工具调优（3-5 天）⏳ 待开始
- [ ] `useAgent` 全量开启
- [ ] 下线 `aiChat.vue` 里的 `_detectPhotographyIntent` / `extractKeywordsFromMessage` 等正则
- [ ] 下线 `AIController` 的 `/rag-chat`（被 `search_blog_rag` 工具替代）
- [ ] 根据日志调优工具 `description`（DeepSeek 选错工具时优化描述措辞）
- [ ] 加 `agent_tool_log` 表做持久化观测

---

## 八、验证场景（验收用例）

> 测试方式：重启后端后，用 Postman 发 `POST http://127.0.0.1:8082/api/agent/chat`，请求体 `{"userId":"1","message":"..."}`。

| # | 测试状态 | 用户输入 | 期望工具调用 | 期望行为 |
|---|---------|---------|-------------|---------|
| 1 | ⏳ 待测 | "杭州3天2人预算5000" | estimate_budget | 返回预算明细 |
| 2 | ⏳ 待测 | "杭州有什么好玩的" | search_attractions | 返回景点列表 |
| 3 | ⏳ 待测 | "杭州有没有人少的地方" | search_local_spot | 返回小众地点 |
| 4 | ⏳ 待测 | "下周去成都天气怎么样" | get_trip_context | 返回天气+节假日 |
| 5 | ⏳ 待测 | "想在三亚拍写真" | get_nearby_services(photographer) | 返回摄影师 |
| 6 | ⏳ 待测 | "根据我的喜好推荐" | get_user_preference | 返回个性化推荐 |
| 7 | ⏳ 待测 | "杭州亲子游别人怎么玩的" | search_blog_rag | 返回真实游记 |
| 8 | ⏳ 待测 | "杭州3天2人预算5000想拍写真下周去" | estimate_budget + get_nearby_services + get_trip_context | **多工具组合** |
| 9 | ⏳ 待测 | "你好" | 无工具调用 | 直接闲聊回复 |
| 10 | ⏳ 待测 | "帮我写首诗" | 无工具调用 | 直接回复，不乱调工具 |

**用例 8 是关键**：验证多工具组合能力，这是旧架构做不到的。
**用例 9、10 是反向验证**：确保模型不会"为了调用而调用"。

> 测试通过后把对应行的 ⏳ 改成 ✅ 并写上测试日期。

---

## 九、风险与回滚

| 风险 | 应对 |
|------|------|
| DeepSeek function calling 不稳定 | `useAgent` 开关秒切回 `/api/ai/rag-chat` 旧路径 |
| 工具调用死循环 | `MAX_TOOL_ROUNDS=4` 硬上限，超限返回兜底话术 |
| 工具返回结果过长撑爆 token | `ToolRegistry.execute()` 内截断到 2000 字符 |
| DeepSeek 选错工具 | 优化 `description` 措辞；日志观察后迭代 |
| API 延迟增加（多轮调用） | 前端加"AI 正在查询预算/景点..."进度提示 |
| API Key 泄露 | 第一件事就改成环境变量注入 |

**回滚方案**：保留所有旧接口和旧前端逻辑，`useAgent=false` 即完全回退到改造前状态，零风险。

---

## 十、为什么这个方案适合本项目

1. **零框架依赖**：不用 Spring AI（要 Java 17）、不用 LangChain4j，纯 RestTemplate + Jackson，跟现有代码风格一致
2. **零数据库迁移**：不动任何主表，Agent 是接口编排层，在现有 Service 之上
3. **渐进式**：新旧路径共存，灰度切换，可秒回滚
4. **工具数量克制**：7 个工具，符合 deepseek-chat 的决策能力上限
5. **覆盖 7 份方案的核心能力**：预算(⑥)、景点、小众(⑦)、天气节假日(③)、周边服务(⑤)、用户画像(①)、RAG(②)——一个 Agent 入口统吃

这就是「真正适合的 Agent 化」——不是造一个会反思的智能体，而是让模型拿到调用你已有接口的能力。
