package com.example.plagiarismdetector.repository;

import com.example.plagiarismdetector.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    List<Submission> findByStudent_Id(UUID studentId);

}