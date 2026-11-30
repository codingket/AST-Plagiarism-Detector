package com.example.plagiarismdetector.asttree;

import com.github.javaparser.ParseProblemException;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.stereotype.Component;

@Component
public class CodeAnalyzer {

    private final AstTreeBuilder treeBuilder = new AstTreeBuilder();

    public NodeInfo analyze(String sourceCode) {

        if (sourceCode == null || sourceCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Java source code must not be empty."
            );
        }

        try {
            CompilationUnit compilationUnit =
                    StaticJavaParser.parse(sourceCode);

            return treeBuilder.build(compilationUnit);

        } catch (ParseProblemException e) {
            throw new IllegalArgumentException(
                    "Invalid Java source code.", e
            );
        }
    }
}
