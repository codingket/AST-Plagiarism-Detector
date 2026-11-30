package com.example.plagiarismdetector.repository;

import com.example.plagiarismdetector.model.ReferenceSolution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReferenceSolutionRepository extends JpaRepository<ReferenceSolution, UUID> {
}