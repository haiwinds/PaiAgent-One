package com.paiagent.adapter.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * Base adapter with shared HTTP logic for OpenAI-compatible APIs.
 * Subclasses can override base URL and field mapping if needed.
 */
@Slf4j
public abstract class AbstractLLMAdapter implements LLMProvider {

    protected static final ObjectMapper MAPPER = new ObjectMapper();

    private String apiKey;
    private String baseUrl;
    private final WebClient webClient;
    private final Duration timeout;

    protected AbstractLLMAdapter(WebClient.Builder webClientBuilder, Duration timeout) {
        this.webClient = webClientBuilder.build();
        this.timeout = timeout;
        this.baseUrl = defaultBaseUrl();
    }

    protected abstract String defaultBaseUrl();

    @Override
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public void setBaseUrl(String baseUrl) {
        if (baseUrl != null && !baseUrl.isEmpty()) {
            this.baseUrl = baseUrl;
        }
    }

    @Override
    public LLMResponse chat(LLMRequest request) {
        ObjectNode body = buildRequestBody(request);
        String url = baseUrl + "/chat/completions";

        log.debug("LLM request to {}: model={}", url, request.getModel());

        String responseBody = webClient.post()
                .uri(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(body.toString())
                .retrieve()
                .bodyToMono(String.class)
                .timeout(timeout)
                .block();

        if (responseBody == null) {
            throw new RuntimeException("LLM response is null (timeout or empty response)");
        }

        return parseResponseBody(responseBody);
    }

    protected ObjectNode buildRequestBody(LLMRequest request) {
        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", request.getModel());

        ArrayNode messagesNode = body.putArray("messages");
        for (LLMRequest.ChatMessage msg : request.getMessages()) {
            ObjectNode msgNode = messagesNode.addObject();
            msgNode.put("role", msg.getRole());
            msgNode.put("content", msg.getContent());
        }

        if (request.getTemperature() != null) {
            body.put("temperature", request.getTemperature());
        }
        if (request.getMaxTokens() != null) {
            body.put("max_tokens", request.getMaxTokens());
        }

        return body;
    }

    protected LLMResponse parseResponseBody(String responseBody) {
        try {
            JsonNode root = MAPPER.readTree(responseBody);

            // Extract content from choices[0].message.content
            String content = root.path("choices").path(0)
                    .path("message").path("content").asText("");

            String model = root.path("model").asText("unknown");

            // Extract token usage
            JsonNode usageNode = root.path("usage");
            LLMResponse.TokenUsage usage = LLMResponse.TokenUsage.builder()
                    .promptTokens(usageNode.path("prompt_tokens").asInt(0))
                    .completionTokens(usageNode.path("completion_tokens").asInt(0))
                    .totalTokens(usageNode.path("total_tokens").asInt(0))
                    .build();

            return LLMResponse.builder()
                    .content(content)
                    .model(model)
                    .tokenUsage(usage)
                    .rawResponse(responseBody)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse LLM response: " + e.getMessage(), e);
        }
    }
}
