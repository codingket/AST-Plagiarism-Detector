package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.DataFlow;
import com.example.plagiarismdetector.ast.LogicRepresentation;

import java.util.HashSet;
import java.util.Set;

public class LogicSimilarity implements SimilarityStrategy {

    @Override
    public double calculate(
            LogicRepresentation a,
            LogicRepresentation b) {

        double conditionScore = jaccard(
                new HashSet<>(a.getConditions()),
                new HashSet<>(b.getConditions())
        );

        Set<String> flowA = new HashSet<>();
        for (DataFlow d : a.getDataflows()) {
            flowA.add(
                    d.getFrom() + "|" +
                            d.getOperation() + "|" +
                            d.getTo()
            );
        }

        Set<String> flowB = new HashSet<>();
        for (DataFlow d : b.getDataflows()) {
            flowB.add(
                    d.getFrom() + "|" +
                            d.getOperation() + "|" +
                            d.getTo()
            );
        }

        double dataFlowScore = jaccard(flowA, flowB);

        return 0.5 * conditionScore + 0.5 * dataFlowScore;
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
