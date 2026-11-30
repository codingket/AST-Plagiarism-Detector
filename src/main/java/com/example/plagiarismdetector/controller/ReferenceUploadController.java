
package com.example.plagiarismdetector.controller;

import com.example.plagiarismdetector.model.ReferenceSolution;
import com.example.plagiarismdetector.repository.ReferenceSolutionRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;



@RestController
@RequestMapping("/api/uploads")
public class ReferenceUploadController {

    private final ReferenceSolutionRepository referenceSolutionRepository;

    public ReferenceUploadController(
            ReferenceSolutionRepository referenceSolutionRepository) {
        this.referenceSolutionRepository = referenceSolutionRepository;
    }

    @PostMapping("/reference")
    public ReferenceSolution uploadReferenceFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("problemName") String problemName,
            @RequestParam("sourceType") String sourceType,
            HttpSession session) {

        String role = (String) session.getAttribute("userRole");

        if (!"INSTRUCTOR".equals(role) && !"ADMIN".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only instructors and admins can upload reference solutions"
            );
        }

        if (file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select a file");
        }

        if (file.getSize() > 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Java file must be smaller than 1 MB");
        }

        if (file.getOriginalFilename() == null
                || !file.getOriginalFilename().endsWith(".java")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only .java files are allowed");
        }

        try {
            ReferenceSolution reference = new ReferenceSolution();
            reference.setProblemName(problemName);
            reference.setSourceCode(
                    new String(file.getBytes(), StandardCharsets.UTF_8));
            reference.setSourceType(sourceType);

            return referenceSolutionRepository.save(reference);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Could not read uploaded file");
        }
    }
}
