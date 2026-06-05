package com.paiagent.adapter.llm;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class LLMAdapterFactory {

    private final Map<String, LLMProvider> adapters;

    public LLMAdapterFactory(List<LLMProvider> providers) {
        this.adapters = providers.stream()
                .collect(Collectors.toMap(
                        p -> p.providerName().toLowerCase(),
                        Function.identity()
                ));
    }

    public LLMProvider getAdapter(String providerName) {
        LLMProvider provider = adapters.get(providerName.toLowerCase());
        if (provider == null) {
            throw new IllegalArgumentException(
                    "Unsupported LLM provider: " + providerName +
                    ". Available: " + adapters.keySet());
        }
        return provider;
    }
}
