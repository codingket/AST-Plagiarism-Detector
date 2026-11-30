package com.example.plagiarismdetector.controller;

import com.example.plagiarismdetector.model.Student;
import com.example.plagiarismdetector.repository.StudentRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

}