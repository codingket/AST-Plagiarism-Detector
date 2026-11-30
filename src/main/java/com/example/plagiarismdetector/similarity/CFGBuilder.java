package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.ControlFlowRelation;
import com.example.plagiarismdetector.ast.LogicRepresentation;

import java.util.HashMap;
import java.util.Map;

public class CFGBuilder {

    public ControlFlowGraph build(LogicRepresentation rep) {

        ControlFlowGraph graph = new ControlFlowGraph();

        Map<String, CFGNode> nodeMap = new HashMap<>();
        int id = 0;

        for (ControlFlowRelation relation : rep.getControlflows()) {

            String fromLabel = relation.getFrom();
            String toLabel = relation.getTo();

            CFGNode from = nodeMap.get(fromLabel);

            if (from == null) {
                from = new CFGNode(id++, fromLabel);
                nodeMap.put(fromLabel, from);
                graph.addNode(from);
            }

            CFGNode to = nodeMap.get(toLabel);

            if (to == null) {
                to = new CFGNode(id++, toLabel);
                nodeMap.put(toLabel, to);
                graph.addNode(to);
            }

            graph.addEdge(from, relation.getRelation(), to);
        }

        return graph;
    }
}
