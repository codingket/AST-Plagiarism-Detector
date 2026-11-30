package com.example.plagiarismdetector.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.plagiarismdetector.model.ReferenceSolution;
import com.example.plagiarismdetector.repository.ReferenceSolutionRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reference-solutions")
public class ReferenceSolutionController {

    private final ReferenceSolutionRepository referenceSolutionRepository;

    public ReferenceSolutionController(ReferenceSolutionRepository referenceSolutionRepository) {
        this.referenceSolutionRepository = referenceSolutionRepository;
    }

    @PostMapping
    public ReferenceSolution createReferenceSolution(
            @RequestBody ReferenceSolution referenceSolution,
            HttpSession session) {
        String role = (String) session.getAttribute("userRole");

        if (!"INSTRUCTOR".equals(role) && !"ADMIN".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only instructors and admins can create reference solutions"
            );
        }

        return referenceSolutionRepository.save(referenceSolution);
    }
}