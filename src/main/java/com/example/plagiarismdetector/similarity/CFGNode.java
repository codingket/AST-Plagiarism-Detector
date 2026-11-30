package com.example.plagiarismdetector.similarity;

public class CFGNode {

    private int id;
    private String type;

    public CFGNode(int id, String type) {
        this.id = id;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }
}
