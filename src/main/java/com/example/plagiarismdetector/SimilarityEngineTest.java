package com.example.plagiarismdetector;

import com.example.plagiarismdetector.ast.LogicExtractor;
import com.example.plagiarismdetector.ast.LogicRepresentation;
import com.example.plagiarismdetector.similarity.SimilarityEngine;
import com.example.plagiarismdetector.similarity.SimilarityMetrics;

public class SimilarityEngineTest {

    public static void main(String[] args) {

        String codeA = """
                class ProgramA {
                    public int sum(int n) {
                        int total = 0;
                        for (int i = 0; i < n; i++) {
                            total += i;
                        }
                        return total;
                    }
                }
                """;


        String codeB = """
        class ProgramB {
            public int square(int value) {
                return value * value;
            }
        }
        """;


        LogicExtractor extractor = new LogicExtractor();

        LogicRepresentation a = extractor.extract(codeA);
        LogicRepresentation b = extractor.extract(codeB);

        SimilarityEngine engine = new SimilarityEngine();
        SimilarityMetrics scores = engine.analyze(a, b);

        System.out.println("===== SIMILARITY RESULTS =====");
        System.out.printf("Operation Similarity: %.2f%%%n",
                scores.getOperationSimilarity() * 100);
        System.out.printf("Data Flow Similarity: %.2f%%%n",
                scores.getDataFlowSimilarity() * 100);
        System.out.printf("Control Flow Similarity: %.2f%%%n",
                scores.getControlFlowSimilarity() * 100);
        System.out.printf("Structural Similarity: %.2f%%%n",
                scores.getStructuralSimilarity() * 100);
        System.out.printf("Logic Similarity: %.2f%%%n",
                scores.getLogicSimilarity() * 100);
        System.out.printf("Overall Similarity: %.2f%%%n",
                scores.getOverallSimilarity() * 100);
    }
}
