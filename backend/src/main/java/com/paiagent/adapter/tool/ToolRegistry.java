package com.paiagent.adapter.tool;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ToolRegistry {

    private final Map<String, ToolProvider> tools;

    public ToolRegistry(List<ToolProvider> providers) {
        this.tools = providers.stream()
                .collect(Collectors.toMap(
                        p -> p.toolName().toLowerCase(),
                        Function.identity()
                ));
    }

    public ToolProvider getTool(String toolName) {
        ToolProvider tool = tools.get(toolName.toLowerCase());
        if (tool == null) {
            throw new IllegalArgumentException(
                    "Unknown tool: " + toolName + ". Available: " + tools.keySet());
        }
        return tool;
    }

    public List<ToolProvider> listTools() {
        return List.copyOf(tools.values());
    }
}
