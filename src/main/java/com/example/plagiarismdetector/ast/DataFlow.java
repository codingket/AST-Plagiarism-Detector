package com.example.plagiarismdetector.ast;

public class DataFlow {
    private String from;
    private String operation;
    private String to;

    public DataFlow(String from, String operation, String to) {
        this.from = from;
        this.operation = operation;
        this.to = to;
    }

    public String getFrom() {
        return from;
    }

    public String getOperation() {
        return operation;
    }

    public String getTo() {
        return to;
    }

    @Override
    public String toString() {
        return from + " --" + operation + "--> " + to;
    }
}