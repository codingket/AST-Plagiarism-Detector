
package com.example.plagiarismdetector.asttree;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.expr.Expression;

import java.util.ArrayList;
import java.util.List;

public class AstSimilarityChecker {

    public double calculateSimilarity(NodeInfo tree1, NodeInfo tree2) {

        List<String> features1 = new ArrayList<>();
        List<String> features2 = new ArrayList<>();

        collectFeatures(tree1, features1);
        collectFeatures(tree2, features2);

        if (features1.isEmpty() && features2.isEmpty()) {
            return 100.0;
        }

        int common = 0;
        List<String> remaining = new ArrayList<>(features2);

        for (String feature : features1) {
            if (remaining.remove(feature)) {
                common++;
            }
        }

        int total = features1.size() + features2.size();

        if (total == 0) {
            return 100.0;
        }

        return (2.0 * common / total) * 100.0;
    }

    private void collectFeatures(NodeInfo node, List<String> features) {

        // Preserve the AST node type as a structural feature.
        features.add(node.getType());

        // Add an operator feature for expressions that use operators.
        String operator = extractOperator(node);

        if (operator != null) {
            features.add(
                    "OPERATOR|" + node.getType() + "|" + operator
            );
        }

        for (NodeInfo child : node.getChildren()) {
            collectFeatures(child, features);
        }
    }

    private String extractOperator(NodeInfo node) {

        String type = node.getType();

        if (!type.equals("BinaryExpr")
                && !type.equals("AssignExpr")
                && !type.equals("UnaryExpr")) {
            return null;
        }

        String code = node.getCode();

        if (code == null || code.isBlank()) {
            return null;
        }

        try {
            Expression expression =
                    StaticJavaParser.parseExpression(code);

            if (type.equals("BinaryExpr") && expression.isBinaryExpr()) {
                return expression.asBinaryExpr()
                        .getOperator()
                        .asString();
            }

            if (type.equals("AssignExpr") && expression.isAssignExpr()) {
                return expression.asAssignExpr()
                        .getOperator()
                        .asString();
            }

            if (type.equals("UnaryExpr") && expression.isUnaryExpr()) {
                return expression.asUnaryExpr()
                        .getOperator()
                        .asString();
            }

        } catch (RuntimeException ignored) {
            // Keep the normal AST node feature if operator extraction fails.
        }

        return null;
    }
}
