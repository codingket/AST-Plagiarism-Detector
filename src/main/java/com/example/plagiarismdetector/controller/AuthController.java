package com.example.plagiarismdetector.controller;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import com.example.plagiarismdetector.dto.AuthResponse;
import com.example.plagiarismdetector.dto.LoginRequest;
import com.example.plagiarismdetector.dto.RegisterRequest;
import com.example.plagiarismdetector.model.Student;
import com.example.plagiarismdetector.service.AuthService;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/csrf")
    public CsrfToken getCsrfToken(CsrfToken csrfToken) {
        return csrfToken;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request) {

        try {
            if (request.getName() == null ||
                    request.getName().isBlank() ||
                    request.getRollNo() == null ||
                    request.getRollNo().isBlank() ||
                    request.getEmail() == null ||
                    request.getEmail().isBlank() ||
                    request.getPassword() == null ||
                    request.getPassword().length() < 8) {

                return ResponseEntity.badRequest()
                        .body("Enter all details and a password of at least 8 characters.");
            }

            Student student = authService.register(
                    request.getName(),
                    request.getRollNo(),
                    request.getEmail().trim(),
                    request.getPassword()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    new AuthResponse(
                            student.getId(),
                            student.getName(),
                            student.getEmail(),
                            student.getRole(),
                            "Registration successful"
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpSession session) {

        try {
            if (request.getEmail() == null ||
                    request.getEmail().isBlank() ||
                    request.getPassword() == null ||
                    request.getPassword().isBlank()) {

                return ResponseEntity.badRequest()
                        .body("Email and password are required.");
            }

            Student student = authService.login(
                    request.getEmail().trim(),
                    request.getPassword()
            );

            httpRequest.changeSessionId();

            session.setAttribute("studentId", student.getId());
            session.setAttribute("userRole", student.getRole());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            student.getEmail(),
                            null,
                            java.util.List.of(
                                    new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                            "ROLE_" + student.getRole()
                                    )
                            )
                    );

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);

            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    securityContext
            );

            return ResponseEntity.ok(
                    new AuthResponse(
                            student.getId(),
                            student.getName(),
                            student.getEmail(),
                            student.getRole(),
                            "Login successful"
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {

        Object studentId = session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Not logged in");
        }

        return ResponseEntity.ok("Logged in");
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();

        return ResponseEntity.ok("Logged out successfully");
    }
}
