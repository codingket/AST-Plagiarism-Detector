package com.example.plagiarismdetector.ast;

public class ControlFlowRelation {
    private String from;
    private String relation;
    private String to;

    public ControlFlowRelation(String from, String relation, String to) {
        this.from = from;
        this.relation = relation;
        this.to = to;
    }

    public String getFrom() {
        return from;
    }

    public String getRelation() {
        return relation;
    }

    public String getTo() {
        return to;
    }

    @Override
    public String toString() {
        return from + " --" + relation + "--> " + to;
    }
}
