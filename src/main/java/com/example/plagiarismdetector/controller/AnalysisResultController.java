
package com.example.plagiarismdetector.controller;

import com.example.plagiarismdetector.dto.AnalysisHistoryDto;
import com.example.plagiarismdetector.model.AnalysisResult;
import com.example.plagiarismdetector.repository.AnalysisResultRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analysis-results")
public class AnalysisResultController {

    private final AnalysisResultRepository analysisResultRepository;

    public AnalysisResultController(
            AnalysisResultRepository analysisResultRepository) {
        this.analysisResultRepository = analysisResultRepository;
    }

    @GetMapping
    public List<AnalysisHistoryDto> getAllAnalysisResults(
            HttpSession session) {

        Object studentIdObject = session.getAttribute("studentId");

        if (!(studentIdObject instanceof UUID)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in to view analysis history");
        }

        UUID studentId = (UUID) studentIdObject;

        return analysisResultRepository
                .findBySubmission_Student_Id(studentId)
                .stream()
                .map(result -> new AnalysisHistoryDto(
                        result.getId(),
                        result.getSubmission() != null
                                ? result.getSubmission().getFileName()
                                : null,
                        result.getReferenceSolution() != null
                                ? result.getReferenceSolution().getProblemName()
                                : null,
                        result.getStructuralSimilarity(),
                        result.getLogicSimilarity(),
                        result.getOperationSimilarity(),
                        result.getDataFlowSimilarity(),
                        result.getControlFlowSimilarity(),
                        result.getAstTreeSimilarity(),
                        result.getOverallSimilarity(),
                        result.getAnalysisType(),
                        result.getStatus(),
                        result.getCreatedAt()
                ))
                .toList();
    }
}
