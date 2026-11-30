package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.ControlFlowRelation;
import com.example.plagiarismdetector.ast.LogicRepresentation;

import java.util.HashSet;
import java.util.Set;

public class StructuralSimilarity implements SimilarityStrategy {

    @Override
    public double calculate(
            LogicRepresentation a,
            LogicRepresentation b) {

        double patternScore = jaccard(
                new HashSet<>(a.getPatterns()),
                new HashSet<>(b.getPatterns())
        );

        Set<String> controlA = new HashSet<>();
        for (ControlFlowRelation c : a.getControlflows()) {
            controlA.add(
                    c.getFrom() + "|" +
                            c.getRelation() + "|" +
                            c.getTo()
            );
        }

        Set<String> controlB = new HashSet<>();
        for (ControlFlowRelation c : b.getControlflows()) {
            controlB.add(
                    c.getFrom() + "|" +
                            c.getRelation() + "|" +
                            c.getTo()
            );
        }

        double controlScore = jaccard(controlA, controlB);

        return 0.4 * patternScore + 0.6 * controlScore;
    }

    private double jaccard(Set<String> a, Set<String> b) {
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
