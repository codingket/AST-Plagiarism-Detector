package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.LogicRepresentation;

import java.util.HashSet;
import java.util.Set;

public class ControlFlowSimilarity implements SimilarityStrategy {

    @Override
    public double calculate(
            LogicRepresentation a,
            LogicRepresentation b) {

        CFGBuilder builder = new CFGBuilder();

        ControlFlowGraph graphA = builder.build(a);
        ControlFlowGraph graphB = builder.build(b);

        // Compare node labels.
        Set<String> nodesA = new HashSet<>();
        for (CFGNode node : graphA.getNodes()) {
            nodesA.add(normalizeNode(node.getType()));
        }

        Set<String> nodesB = new HashSet<>();
        for (CFGNode node : graphB.getNodes()) {
            nodesB.add(normalizeNode(node.getType()));
        }

        double nodeSimilarity = jaccardSimilarity(nodesA, nodesB);

        // Compare directed, labelled edges.
        Set<String> edgesA = new HashSet<>();
        for (CFGEdge edge : graphA.getEdges()) {
            edgesA.add(
                    normalizeNode(edge.getFrom().getType()) + "|" +
                            edge.getRelation() + "|" +
                            normalizeNode(edge.getTo().getType())
            );
        }

        Set<String> edgesB = new HashSet<>();
        for (CFGEdge edge : graphB.getEdges()) {
            edgesB.add(
                    normalizeNode(edge.getFrom().getType()) + "|" +
                            edge.getRelation() + "|" +
                            normalizeNode(edge.getTo().getType())
            );
        }

        double edgeSimilarity = jaccardSimilarity(edgesA, edgesB);

        return 0.5 * nodeSimilarity + 0.5 * edgeSimilarity;
    }

    private String normalizeNode(String type) {
        // Ignore generated numeric suffixes, e.g. IF_BRANCH_1 -> IF_BRANCH.
        return type.replaceAll("_\\d+$", "");
    }

    private double jaccardSimilarity(Set<String> a, Set<String> b) {
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);

        Set<String> union = new HashSet<>(a);
        union.addAll(b);

        if (union.isEmpty()) {
            return 1.0;
        }

        return (double) intersection.size() / union.size();
    }
}
