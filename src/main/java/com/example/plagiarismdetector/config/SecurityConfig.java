
package com.example.plagiarismdetector.config;

import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .securityContext(context -> context
                        .securityContextRepository(
                                new HttpSessionSecurityContextRepository()
                        )
                )
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login.html",
                                "/register.html",
                                "/style.css",
                                "/login.js",
                                "/register.js",
                                "/api/auth/login",
                                "/api/auth/register",
                                "/api/auth/me",
                                "/api/auth/logout",
                                "/api/auth/csrf",
                                "/test"
                        ).permitAll()

                        .requestMatchers(
                                "/api/uploads/reference",
                                "/api/reference-solutions"
                        ).hasAnyRole("INSTRUCTOR", "ADMIN")

                        .requestMatchers(
                                "/api/uploads/student",
                                "/api/analyze"
                        ).hasAnyRole("STUDENT", "INSTRUCTOR", "ADMIN")

                        .requestMatchers(
                                "/api/analysis-results"
                        ).hasAnyRole("STUDENT", "INSTRUCTOR", "ADMIN")

                        .requestMatchers(
                                "/api/submissions"
                        ).hasRole("STUDENT")

                        .requestMatchers(
                                "/index.html",
                                "/",
                                "/script.js"
                        ).hasAnyRole("STUDENT", "INSTRUCTOR", "ADMIN")

                        .anyRequest().denyAll()
                );

        return http.build();
    }
}
