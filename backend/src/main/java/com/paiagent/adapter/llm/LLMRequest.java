package com.paiagent.adapter.llm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LLMRequest {

    private String model;
    private List<ChatMessage> messages;
    private Double temperature;
    private Integer maxTokens;
    @Builder.Default
    private Map<String, Object> extraParams = Map.of();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessage {
        private String role; // "system" | "user" | "assistant"
        private String content;
    }
}
