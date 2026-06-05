package com.paiagent.adapter.llm.impl;

import com.paiagent.adapter.llm.AbstractLLMAdapter;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component
public class OpenAIAdapter extends AbstractLLMAdapter {

    public OpenAIAdapter(WebClient.Builder webClientBuilder) {
        super(webClientBuilder, Duration.ofSeconds(60));
    }

    @Override
    protected String defaultBaseUrl() {
        return "https://api.openai.com/v1";
    }

    @Override
    public String providerName() {
        return "openai";
    }
}
