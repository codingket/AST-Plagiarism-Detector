package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.LogicRepresentation;
import org.springframework.stereotype.Component;

@Component
public class SimilarityEngine {

    private final SimilarityStrategy operationStrategy;
    private final SimilarityStrategy dataFlowStrategy;
    private final SimilarityStrategy controlFlowStrategy;
    private final SimilarityStrategy structuralStrategy;
    private final SimilarityStrategy logicStrategy;

    public SimilarityEngine() {
        operationStrategy = new OperationSimilarity();
        dataFlowStrategy = new DataFlowSimilarity();
        controlFlowStrategy = new ControlFlowSimilarity();
        structuralStrategy = new StructuralSimilarity();
        logicStrategy = new LogicSimilarity();
    }

    public SimilarityMetrics analyze(
            LogicRepresentation a,
            LogicRepresentation b) {

        double operationScore =
                operationStrategy.calculate(a, b);

        double dataFlowScore =
                dataFlowStrategy.calculate(a, b);

        double controlFlowScore =
                controlFlowStrategy.calculate(a, b);

        double structuralScore =
                structuralStrategy.calculate(a, b);

        double logicScore =
                logicStrategy.calculate(a, b);

        double overallScore =
                0.25 * operationScore
                        + 0.20 * dataFlowScore
                        + 0.20 * controlFlowScore
                        + 0.20 * structuralScore
                        + 0.15 * logicScore;

        return new SimilarityMetrics(
                structuralScore,
                controlFlowScore,
                dataFlowScore,
                operationScore,
                logicScore,
                overallScore
        );
    }

    public double calculateSimilarity(
            LogicRepresentation a,
            LogicRepresentation b) {

        return analyze(a, b).getOverallSimilarity();
    }
}
