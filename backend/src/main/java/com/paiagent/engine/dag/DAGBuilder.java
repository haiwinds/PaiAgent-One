package com.paiagent.engine.dag;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paiagent.engine.node.NodeDefinition;
import com.paiagent.engine.node.NodeType;

import java.util.*;

/**
 * Builds a DAG from a JSON workflow definition.
 */
public class DAGBuilder {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static DAG build(String jsonDefinition) {
        try {
            JsonNode root = OBJECT_MAPPER.readTree(jsonDefinition);
            return build(root);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid workflow definition JSON: " + e.getMessage(), e);
        }
    }

    public static DAG build(JsonNode root) {
        DAG dag = new DAG();

        JsonNode nodesArray = root.get("nodes");
        if (nodesArray == null || !nodesArray.isArray()) {
            throw new IllegalArgumentException("Workflow definition must contain a 'nodes' array.");
        }

        // Parse nodes
        for (JsonNode nodeJson : nodesArray) {
            NodeDefinition def = parseNodeDefinition(nodeJson);
            DAGNode dagNode = DAGNode.builder()
                    .id(def.getId())
                    .definition(def)
                    .build();
            dag.addNode(dagNode);
        }

        // Parse edges
        JsonNode edgesArray = root.get("edges");
        if (edgesArray != null && edgesArray.isArray()) {
            for (JsonNode edgeJson : edgesArray) {
                String source = edgeJson.get("source").asText();
                String target = edgeJson.get("target").asText();
                dag.addEdge(source, target);
            }
        }

        return dag;
    }

    private static NodeDefinition parseNodeDefinition(JsonNode nodeJson) {
        String id = nodeJson.get("id").asText();
        String name = nodeJson.has("name") ? nodeJson.get("name").asText() : id;
        String typeStr = nodeJson.get("type").asText().toUpperCase();
        NodeType type = NodeType.valueOf(typeStr);

        // Parse config
        Map<String, Object> config = new HashMap<>();
        if (nodeJson.has("config")) {
            config = OBJECT_MAPPER.convertValue(nodeJson.get("config"), Map.class);
        }

        // Parse input mappings
        Map<String, String> inputMappings = new HashMap<>();
        if (nodeJson.has("inputMappings")) {
            JsonNode mappingsNode = nodeJson.get("inputMappings");
            Iterator<Map.Entry<String, JsonNode>> fields = mappingsNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                inputMappings.put(field.getKey(), field.getValue().asText());
            }
        }

        return NodeDefinition.builder()
                .id(id)
                .name(name)
                .type(type)
                .config(config)
                .inputMappings(inputMappings)
                .build();
    }
}
