
package com.example.plagiarismdetector.service;

import com.example.plagiarismdetector.model.Student;
import com.example.plagiarismdetector.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Student register(String name, String rollNo,
                            String email, String password) {

        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new RuntimeException("Email is already registered");
        }

        Student student = new Student(name, rollNo);
        student.setEmail(email);
        student.setPasswordHash(passwordEncoder.encode(password));
        student.setRole("STUDENT");

        return studentRepository.save(student);
    }

    public Student login(String email, String password) {

        Student student = studentRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(
                password, student.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        return student;
    }
}
