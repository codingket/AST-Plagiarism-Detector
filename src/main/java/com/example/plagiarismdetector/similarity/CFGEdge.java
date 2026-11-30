package com.example.plagiarismdetector.similarity;

public class CFGEdge {

    private CFGNode from;
    private CFGNode to;
    private String relation;

    public CFGEdge(CFGNode from, String relation, CFGNode to) {
        this.from = from;
        this.relation = relation;
        this.to = to;
    }

    public CFGNode getFrom() {
        return from;
    }

    public CFGNode getTo() {
        return to;
    }

    public String getRelation() {
        return relation;
    }
}
