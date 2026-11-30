package com.example.plagiarismdetector.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "analysis_results")
public class AnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "submission_id")
    private Submission submission;

    @ManyToOne
    @JoinColumn(name = "reference_solution_id")
    private ReferenceSolution referenceSolution;

    @Column(name = "structural_similarity")
    private Double structuralSimilarity;

    @Column(name = "logic_similarity")
    private Double logicSimilarity;

    @Column(name = "operation_similarity")
    private Double operationSimilarity;

    @Column(name = "overall_similarity")
    private Double overallSimilarity;

    private Double dataFlowSimilarity;
    private Double controlFlowSimilarity;
    private Double astTreeSimilarity;

    @Column(name = "analysis_type")
    private String analysisType;

    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public AnalysisResult() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Submission getSubmission() {
        return submission;
    }

    public void setSubmission(Submission submission) {
        this.submission = submission;
    }

    public ReferenceSolution getReferenceSolution() {
        return referenceSolution;
    }

    public void setReferenceSolution(ReferenceSolution referenceSolution) {
        this.referenceSolution = referenceSolution;
    }

    public Double getStructuralSimilarity() {
        return structuralSimilarity;
    }

    public void setStructuralSimilarity(Double structuralSimilarity) {
        this.structuralSimilarity = structuralSimilarity;
    }

    public Double getLogicSimilarity() {
        return logicSimilarity;
    }

    public void setLogicSimilarity(Double logicSimilarity) {
        this.logicSimilarity = logicSimilarity;
    }

    public Double getOperationSimilarity() {
        return operationSimilarity;
    }

    public void setOperationSimilarity(Double operationSimilarity) {
        this.operationSimilarity = operationSimilarity;
    }

    public Double getOverallSimilarity() {
        return overallSimilarity;
    }

    public void setOverallSimilarity(Double overallSimilarity) {
        this.overallSimilarity = overallSimilarity;
    }

    public String getAnalysisType() {
        return analysisType;
    }

    public void setAnalysisType(String analysisType) {
        this.analysisType = analysisType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Double getDataFlowSimilarity() {
        return dataFlowSimilarity;
    }

    public void setDataFlowSimilarity(Double dataFlowSimilarity) {
        this.dataFlowSimilarity = dataFlowSimilarity;
    }

    public Double getControlFlowSimilarity() {
        return controlFlowSimilarity;
    }

    public void setControlFlowSimilarity(Double controlFlowSimilarity) {
        this.controlFlowSimilarity = controlFlowSimilarity;
    }

    public Double getAstTreeSimilarity() {
        return astTreeSimilarity;
    }

    public void setAstTreeSimilarity(Double astTreeSimilarity) {
        this.astTreeSimilarity = astTreeSimilarity;
    }
}