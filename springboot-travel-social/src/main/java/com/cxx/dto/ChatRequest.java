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

        public ContentPart(String text) {
            this.text = text;
        }
    }

    // ===== 新增内部类：function calling =====

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Tool {
        private String type = "function";
        private Function function;

        public Tool() {}

        public Tool(Function function) {
            this.function = function;
        }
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
