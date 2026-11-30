
package com.example.plagiarismdetector.controller;

import com.example.plagiarismdetector.repository.SubmissionRepository;
import jakarta.servlet.http.HttpSession;
import com.example.plagiarismdetector.model.AnalysisResult;
import com.example.plagiarismdetector.service.AnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final AnalysisService analysisService;
    private final SubmissionRepository submissionRepository;

    public AnalysisController(
            AnalysisService analysisService,
            SubmissionRepository submissionRepository) {
        this.analysisService = analysisService;
        this.submissionRepository = submissionRepository;
    }

    @PostMapping("/analyze")
    public AnalysisResult analyze(
            @RequestParam UUID submissionId,
            @RequestParam UUID referenceSolutionId,
            HttpSession session) {

        Object studentIdObject = session.getAttribute("studentId");

        if (!(studentIdObject instanceof UUID)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first"
            );
        }

        UUID studentId = (UUID) studentIdObject;

        boolean ownsSubmission = submissionRepository
                .findById(submissionId)
                .map(submission ->
                        submission.getStudent() != null
                                && submission.getStudent().getId().equals(studentId))
                .orElse(false);

        if (!ownsSubmission) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot analyze another student's submission"
            );
        }

        try {
            return analysisService.analyze(
                    submissionId,
                    referenceSolutionId
            );
        } catch (RuntimeException ex) {
            if ("Submission not found".equals(ex.getMessage())
                    || "Reference solution not found".equals(ex.getMessage())) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage()
                );
            }

            throw ex;
        }
    }
}
