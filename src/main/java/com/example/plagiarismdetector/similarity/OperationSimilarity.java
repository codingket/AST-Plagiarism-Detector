package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.LogicRepresentation;

import java.util.Arrays;
import java.util.List;

public class OperationSimilarity implements SimilarityStrategy {

    @Override
    public double calculate(
            LogicRepresentation a,
            LogicRepresentation b) {

        List<String> s1 = a.getOperations();
        List<String> s2 = b.getOperations();

        int[][] dp1 = new int[s1.size()][s2.size()];
        int[][] dp2 = new int[s1.size()][s2.size()];

        for (int[] row : dp1) {
            Arrays.fill(row, -1);
        }

        for (int[] row : dp2) {
            Arrays.fill(row, -1);
        }

        int distance = levenshtein(s1, s2, 0, 0, dp1);

        int maxLength = Math.max(s1.size(), s2.size());

        double similarity;
        if (maxLength == 0) {
            similarity = 1.0;
        } else {
            similarity = 1.0 - ((double) distance / maxLength);
        }

        int lcsLength = lcs(s1, s2, 0, 0, dp2);

        double similarity1;
        if (s1.size() + s2.size() == 0) {
            similarity1 = 1.0;
        } else {
            similarity1 = (2.0 * lcsLength) / (s1.size() + s2.size());
        }

        return 0.6 * similarity + 0.4 * similarity1;
    }

    private int levenshtein(
            List<String> s1,
            List<String> s2,
            int i,
            int j,
            int[][] dp) {

        if (i >= s1.size()) {
            return s2.size() - j;
        }

        if (j >= s2.size()) {
            return s1.size() - i;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        if (s1.get(i).equals(s2.get(j))) {
            dp[i][j] = levenshtein(s1, s2, i + 1, j + 1, dp);
            return dp[i][j];
        }

        int insert = 1 + levenshtein(s1, s2, i, j + 1, dp);
        int replace = 1 + levenshtein(s1, s2, i + 1, j + 1, dp);
        int delete = 1 + levenshtein(s1, s2, i + 1, j, dp);

        dp[i][j] = Math.min(insert, Math.min(replace, delete));
        return dp[i][j];
    }

    private int lcs(
            List<String> s1,
            List<String> s2,
            int i,
            int j,
            int[][] dp) {

        if (i >= s1.size() || j >= s2.size()) {
            return 0;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        if (s1.get(i).equals(s2.get(j))) {
            dp[i][j] = 1 + lcs(s1, s2, i + 1, j + 1, dp);
            return dp[i][j];
        }

        int skip1 = lcs(s1, s2, i + 1, j, dp);
        int skip2 = lcs(s1, s2, i, j + 1, dp);

        dp[i][j] = Math.max(skip1, skip2);
        return dp[i][j];
    }
}
