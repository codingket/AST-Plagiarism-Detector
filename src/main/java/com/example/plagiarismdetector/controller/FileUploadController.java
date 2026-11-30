
package com.example.plagiarismdetector.controller;

import com.example.plagiarismdetector.model.Submission;
import com.example.plagiarismdetector.model.Student;
import com.example.plagiarismdetector.repository.StudentRepository;
import com.example.plagiarismdetector.repository.SubmissionRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/uploads")
public class FileUploadController {

    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;

    public FileUploadController(
            StudentRepository studentRepository,
            SubmissionRepository submissionRepository) {
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
    }

    @PostMapping("/student")
    public Submission uploadStudentFile(
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        Object studentIdObject = session.getAttribute("studentId");

        if (!(studentIdObject instanceof UUID)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in before uploading files");
        }

        UUID studentId = (UUID) studentIdObject;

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

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));

        try {
            Submission submission = new Submission();
            submission.setFileName(file.getOriginalFilename());
            submission.setSourceCode(
                    new String(file.getBytes(), StandardCharsets.UTF_8));
            submission.setStudent(student);

            return submissionRepository.save(submission);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Could not read uploaded file");
        }
    }
}
