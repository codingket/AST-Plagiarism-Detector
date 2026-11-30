package com.example.plagiarismdetector.service;

import com.example.plagiarismdetector.ast.LogicExtractor;
import com.example.plagiarismdetector.ast.LogicRepresentation;
import com.example.plagiarismdetector.asttree.AstNormalizer;
import com.example.plagiarismdetector.asttree.AstSimilarityChecker;
import com.example.plagiarismdetector.asttree.CodeAnalyzer;
import com.example.plagiarismdetector.asttree.NodeInfo;
import com.example.plagiarismdetector.model.AnalysisResult;
import com.example.plagiarismdetector.model.ReferenceSolution;
import com.example.plagiarismdetector.model.Submission;
import com.example.plagiarismdetector.repository.AnalysisResultRepository;
import com.example.plagiarismdetector.repository.ReferenceSolutionRepository;
import com.example.plagiarismdetector.repository.SubmissionRepository;
import com.example.plagiarismdetector.similarity.SimilarityEngine;
import com.example.plagiarismdetector.similarity.SimilarityMetrics;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AnalysisService {

    private final SubmissionRepository submissionRepository;
    private final ReferenceSolutionRepository referenceSolutionRepository;
    private final AnalysisResultRepository analysisResultRepository;
    private final LogicExtractor logicExtractor;
    private final SimilarityEngine similarityEngine;
    private final CodeAnalyzer codeAnalyzer;

    private final AstNormalizer astNormalizer = new AstNormalizer();
    private final AstSimilarityChecker astSimilarityChecker =
            new AstSimilarityChecker();

    public AnalysisService(
            SubmissionRepository submissionRepository,
            ReferenceSolutionRepository referenceSolutionRepository,
            AnalysisResultRepository analysisResultRepository,
            LogicExtractor logicExtractor,
            SimilarityEngine similarityEngine,
            CodeAnalyzer codeAnalyzer) {

        this.submissionRepository = submissionRepository;
        this.referenceSolutionRepository = referenceSolutionRepository;
        this.analysisResultRepository = analysisResultRepository;
        this.logicExtractor = logicExtractor;
        this.similarityEngine = similarityEngine;
        this.codeAnalyzer = codeAnalyzer;
    }

    public AnalysisResult analyze(
            UUID submissionId,
            UUID referenceSolutionId) {

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() ->
                        new RuntimeException("Submission not found"));

        ReferenceSolution referenceSolution =
                referenceSolutionRepository.findById(referenceSolutionId)
                        .orElseThrow(() ->
                                new RuntimeException("Reference solution not found"));

        // P2: Extract logic representations.
        LogicRepresentation studentLogic =
                logicExtractor.extract(submission.getSourceCode());

        LogicRepresentation referenceLogic =
                logicExtractor.extract(referenceSolution.getSourceCode());

        // P3: Calculate the five similarity metrics and overall score.
        SimilarityMetrics scores =
                similarityEngine.analyze(studentLogic, referenceLogic);

        // P1: Build and normalize AST trees.
        NodeInfo studentTree = astNormalizer.normalize(
                codeAnalyzer.analyze(submission.getSourceCode()));

        NodeInfo referenceTree = astNormalizer.normalize(
                codeAnalyzer.analyze(referenceSolution.getSourceCode()));

        // P1: Calculate the additional AST-tree score.
        double astTreeScore = astSimilarityChecker.calculateSimilarity(
                studentTree, referenceTree);

        // Prepare the database result.
        AnalysisResult result = new AnalysisResult();
        result.setSubmission(submission);
        result.setReferenceSolution(referenceSolution);

        // P3 scores are fractions, so convert them to percentages.
        result.setStructuralSimilarity(
                scores.getStructuralSimilarity() * 100.0);

        result.setDataFlowSimilarity(
                scores.getDataFlowSimilarity() * 100.0);

        result.setControlFlowSimilarity(
                scores.getControlFlowSimilarity() * 100.0);

        result.setLogicSimilarity(
                scores.getLogicSimilarity() * 100.0);

        result.setOperationSimilarity(
                scores.getOperationSimilarity() * 100.0);

        result.setOverallSimilarity(
                scores.getOverallSimilarity() * 100.0);

        // P1 already returns a percentage, so don't multiply by 100.
        result.setAstTreeSimilarity(astTreeScore);

        result.setAnalysisType("AST");
        result.setStatus("COMPLETED");

        return analysisResultRepository.save(result);
    }
}
