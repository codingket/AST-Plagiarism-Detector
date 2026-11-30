package com.example.plagiarismdetector.asttree;

public class AstTreeIntegrationTest {

    public static void main(String[] args) {

        String sumCode = """
                class SumProgram {
                    int sum(int n) {
                        int total = 0;
                        for (int i = 0; i < n; i++) {
                            total += i;
                        }
                        return total;
                    }
                }
                """;

        String squareCode = """
                class SquareProgram {
                    int square(int value) {
                        return value * value;
                    }
                }
                """;

        CodeAnalyzer analyzer = new CodeAnalyzer();
        AstNormalizer normalizer = new AstNormalizer();
        AstSimilarityChecker checker = new AstSimilarityChecker();

        NodeInfo sumTree = normalizer.normalize(
                analyzer.analyze(sumCode));

        NodeInfo squareTree = normalizer.normalize(
                analyzer.analyze(squareCode));

        double score =
                checker.calculateSimilarity(sumTree, squareTree);

        System.out.printf(
                "P1 AST Structural Similarity: %.2f%%%n", score);
    }
}
