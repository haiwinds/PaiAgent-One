package com.paiagent.adapter.llm.impl;

import com.paiagent.adapter.llm.LLMProvider;
import com.paiagent.adapter.llm.LLMRequest;
import com.paiagent.adapter.llm.LLMResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Mock LLM provider for development and testing.
 * Returns simulated podcast-style responses without calling any external API.
 */
@Slf4j
@Component
public class MockLLMProvider implements LLMProvider {

    @Override
    public LLMResponse chat(LLMRequest request) {
        log.info("[MockLLM] Simulating LLM call with model: {}", request.getModel());

        // Extract user prompt for context-aware mock response
        String userMessage = request.getMessages().stream()
                .filter(m -> "user".equals(m.getRole()))
                .map(LLMRequest.ChatMessage::getContent)
                .reduce((a, b) -> b)
                .orElse("the topic");

        // Simulate network delay
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        String mockContent = generateMockPodcastScript(userMessage);

        return LLMResponse.builder()
                .content(mockContent)
                .model("mock-llm")
                .tokenUsage(LLMResponse.TokenUsage.builder()
                        .promptTokens(50)
                        .completionTokens(150)
                        .totalTokens(200)
                        .build())
                .build();
    }

    private String generateMockPodcastScript(String topic) {
        return "Welcome to AI Podcast! Today we're diving into " + topic + ". "
                + "You know, it's fascinating how far we've come. "
                + "Back in the 1950s, Alan Turing asked the simple question: 'Can machines think?' "
                + "Fast forward to today, and we have AI systems that can write code, compose music, "
                + "and even host podcasts! The journey from rule-based systems to deep learning "
                + "has been nothing short of remarkable. "
                + "What excites me most is that we're still just getting started. "
                + "The next decade promises even more breakthroughs. "
                + "Thanks for listening, and see you in the next episode!";
    }

    @Override
    public String providerName() {
        return "mock";
    }

    @Override
    public void setApiKey(String apiKey) {
        // No-op for mock
    }

    @Override
    public void setBaseUrl(String baseUrl) {
        // No-op for mock
    }
}
