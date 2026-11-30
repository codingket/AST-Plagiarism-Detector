package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.DataFlow;
import com.example.plagiarismdetector.ast.LogicRepresentation;

import java.util.HashSet;
import java.util.Set;

public class DataFlowSimilarity implements SimilarityStrategy {

    @Override
    public double calculate(
            LogicRepresentation a,
            LogicRepresentation b) {

        Set<String> dataflowsA = new HashSet<>();
        Set<String> dataflowsB = new HashSet<>();

        for (DataFlow d : a.getDataflows()) {
            dataflowsA.add(
                    d.getFrom() + "|" +
                            d.getOperation() + "|" +
                            d.getTo()
            );
        }

        for (DataFlow d : b.getDataflows()) {
            dataflowsB.add(
                    d.getFrom() + "|" +
                            d.getOperation() + "|" +
                            d.getTo()
            );
        }

        Set<String> intersection = new HashSet<>(dataflowsA);
        intersection.retainAll(dataflowsB);

        Set<String> union = new HashSet<>(dataflowsA);
        union.addAll(dataflowsB);

        if (union.isEmpty()) {
            return 1.0;
        }

        return (double) intersection.size() / union.size();
    }
}
