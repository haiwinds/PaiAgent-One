package com.paiagent.engine.dag;

import com.paiagent.engine.node.NodeDefinition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Runtime wrapper for a node in the DAG, with graph traversal pointers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DAGNode {

    private String id;
    private NodeDefinition definition;

    @Builder.Default
    private List<String> predecessors = new ArrayList<>();

    @Builder.Default
    private List<String> successors = new ArrayList<>();

    private int inDegree;
}
