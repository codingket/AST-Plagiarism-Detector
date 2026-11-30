package com.example.plagiarismdetector.ast;

import org.springframework.stereotype.Component;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

@Component
public class LogicExtractor {
    public LogicRepresentation extract(String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Java source code cannot be empty"
            );
        }

        CompilationUnit compilationUnit =
                StaticJavaParser.parse(sourceCode);

        LogicRepresentation representation = new LogicRepresentation();

        Normalize normalizer = new Normalize();

        ASTvisitor visitor = new ASTvisitor(representation, normalizer);

        visitor.visit(compilationUnit, null);

        return representation;
    }
}
