package com.example.plagiarismdetector.similarity;

import java.util.ArrayList;
import java.util.List;

public class ControlFlowGraph {

    private List<CFGNode> nodes;
    private List<CFGEdge> edges;

    public ControlFlowGraph() {
        nodes = new ArrayList<>();
        edges = new ArrayList<>();
    }

    public void addNode(CFGNode node) {
        nodes.add(node);
    }

    public void addEdge(CFGNode from, String relation, CFGNode to) {
        edges.add(new CFGEdge(from, relation, to));
    }

    public List<CFGNode> getNodes() {
        return nodes;
    }

    public List<CFGEdge> getEdges() {
        return edges;
    }
}
