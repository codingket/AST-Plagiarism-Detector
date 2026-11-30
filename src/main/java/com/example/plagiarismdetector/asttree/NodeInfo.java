package com.example.plagiarismdetector.asttree;

import java.util.ArrayList;
import java.util.List;

public class NodeInfo {

    private String type;
    private String code;
    private List<NodeInfo> children = new ArrayList<>();

    public NodeInfo(String type, String code) {
        this.type = type;
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public String getCode() {
        return code;
    }

    public List<NodeInfo> getChildren() {
        return children;
    }

    public void addChild(NodeInfo child) {
        children.add(child);
    }
}
