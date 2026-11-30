
package com.example.plagiarismdetector.repository;

import com.example.plagiarismdetector.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisResultRepository
        extends JpaRepository<AnalysisResult, UUID> {

    List<AnalysisResult> findBySubmission_Student_Id(UUID studentId);
}
