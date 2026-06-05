package com.paiagent.adapter.llm;

/**
 * Unified interface for LLM providers.
 * All vendor-specific adapters (DeepSeek, OpenAI, Qwen) implement this.
 */
public interface LLMProvider {

    LLMResponse chat(LLMRequest request);

    String providerName();

    void setApiKey(String apiKey);

    void setBaseUrl(String baseUrl);
}
