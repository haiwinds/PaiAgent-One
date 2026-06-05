package com.paiagent.engine.node;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * Node definition in configuration state.
 * Describes what a node is and how it's configured.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeDefinition {

    private String id;
    private String name;
    private NodeType type;

    @Builder.Default
    private Map<String, Object> config = new HashMap<>();

    @Builder.Default
    private Map<String, String> inputMappings = new HashMap<>();
}
