package com.example.plagiarismdetector.similarity;

import com.example.plagiarismdetector.ast.LogicRepresentation;

public interface SimilarityStrategy {
    double calculate(LogicRepresentation a, LogicRepresentation b);
}
