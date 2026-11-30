package com.example.plagiarismdetector.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class AnalysisHistoryDto {

    private UUID id;
    private String submissionFileName;
    private String referenceName;

    private Double structuralSimilarity;
    private Double logicSimilarity;
    private Double operationSimilarity;
    private Double dataFlowSimilarity;
    private Double controlFlowSimilarity;
    private Double astTreeSimilarity;
    private Double overallSimilarity;

    private String analysisType;
    private String status;
    private LocalDateTime createdAt;

    public AnalysisHistoryDto(
            UUID id,
            String submissionFileName,
            String referenceName,
            Double structuralSimilarity,
            Double logicSimilarity,
            Double operationSimilarity,
            Double dataFlowSimilarity,
            Double controlFlowSimilarity,
            Double astTreeSimilarity,
            Double overallSimilarity,
            String analysisType,
            String status,
            LocalDateTime createdAt) {

        this.id = id;
        this.submissionFileName = submissionFileName;
        this.referenceName = referenceName;
        this.structuralSimilarity = structuralSimilarity;
        this.logicSimilarity = logicSimilarity;
        this.operationSimilarity = operationSimilarity;
        this.dataFlowSimilarity = dataFlowSimilarity;
        this.controlFlowSimilarity = controlFlowSimilarity;
        this.astTreeSimilarity = astTreeSimilarity;
        this.overallSimilarity = overallSimilarity;
        this.analysisType = analysisType;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getSubmissionFileName() {
        return submissionFileName;
    }

    public String getReferenceName() {
        return referenceName;
    }

    public Double getStructuralSimilarity() {
        return structuralSimilarity;
    }

    public Double getLogicSimilarity() {
        return logicSimilarity;
    }

    public Double getOperationSimilarity() {
        return operationSimilarity;
    }

    public Double getDataFlowSimilarity() {
        return dataFlowSimilarity;
    }

    public Double getControlFlowSimilarity() {
        return controlFlowSimilarity;
    }

    public Double getAstTreeSimilarity() {
        return astTreeSimilarity;
    }

    public Double getOverallSimilarity() {
        return overallSimilarity;
    }

    public String getAnalysisType() {
        return analysisType;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
