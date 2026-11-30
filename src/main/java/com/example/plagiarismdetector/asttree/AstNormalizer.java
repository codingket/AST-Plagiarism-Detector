package com.example.plagiarismdetector.asttree;

public class AstNormalizer {

    public NodeInfo normalize(NodeInfo node) {

        String normalizedCode = node.getCode();

        if (node.getType().equals("NameExpr")) {
            normalizedCode = "VARIABLE";
        }

        if (node.getType().equals("SimpleName")) {
            normalizedCode = "IDENTIFIER";
        }

        NodeInfo normalizedNode =
                new NodeInfo(node.getType(), normalizedCode);

        for (NodeInfo child : node.getChildren()) {
            normalizedNode.addChild(normalize(child));
        }

        return normalizedNode;
    }
}
