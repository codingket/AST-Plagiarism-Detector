package com.example.plagiarismdetector.controller;

import com.example.plagiarismdetector.model.Student;
import com.example.plagiarismdetector.model.Submission;
import com.example.plagiarismdetector.repository.StudentRepository;
import com.example.plagiarismdetector.repository.SubmissionRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionRepository submissionRepository;
    private final StudentRepository studentRepository;

    public SubmissionController(
            SubmissionRepository submissionRepository,
            StudentRepository studentRepository) {
        this.submissionRepository = submissionRepository;
        this.studentRepository = studentRepository;
    }

    @PostMapping
    public Submission createSubmission(
            @RequestBody Submission submission,
            HttpSession session) {

        Object studentIdObject = session.getAttribute("studentId");

        if (!(studentIdObject instanceof UUID)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please log in first");
        }

        UUID studentId = (UUID) studentIdObject;

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student account not found"));

        submission.setStudent(student);
        submission.setId(null);

        return submissionRepository.save(submission);
    }

    @GetMapping
    public List<Submission> getAllSubmissions(HttpSession session) {

        Object studentIdObject = session.getAttribute("studentId");

        if (!(studentIdObject instanceof UUID)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please log in first");
        }

        UUID studentId = (UUID) studentIdObject;

        return submissionRepository.findByStudent_Id(studentId);
    }
}