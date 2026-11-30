package com.example.plagiarismdetector.asttree;

import com.github.javaparser.ast.Node;

public class AstTreeBuilder {

    public NodeInfo build(Node node) {

        NodeInfo result = new NodeInfo(
                node.getClass().getSimpleName(),
                node.toString()
        );

        for (Node child : node.getChildNodes()) {
            result.addChild(build(child));
        }

        return result;
    }
}
