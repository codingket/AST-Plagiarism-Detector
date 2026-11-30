package com.example.plagiarismdetector.ast;
import java.util.ArrayList;
import java.util.List;

public class LogicRepresentation {
    private List<String> variables;
    private List<String> operations;
    private List<String> patterns;
    private List<String> conditions;
    private List<String> outputs;

    private List<DataFlow> dataflows;
    private List<ControlFlowRelation> controlflows;


    public LogicRepresentation() {
        this.variables = new ArrayList<>();
        this.operations = new ArrayList<>();
        this.patterns = new ArrayList<>();
        this.conditions = new ArrayList<>();
        this.outputs = new ArrayList<>();
        this.dataflows = new ArrayList<>();
        this.controlflows = new ArrayList<>();
    }


    public void reset() {
        variables.clear();
        operations.clear();
        patterns.clear();
        conditions.clear();
        outputs.clear();
        dataflows.clear();
        controlflows.clear();
    }


    public void addVariables(String s) {
        variables.add(s);
    }

    public void addOperations(String s) {
        operations.add(s);
    }

    public void addPatterns(String s) {
        patterns.add(s);
    }

    public void addConditions(String s) {
        conditions.add(s);
    }

    public void addOutputs(String s) {
        outputs.add(s);
    }

    public void addDataflow(DataFlow d) {
        dataflows.add(d);
    }

    public void addControlflow(ControlFlowRelation c) {
        controlflows.add(c);
    }


    public List<String> getVariables() { return variables; }
    public List<String> getOperations() { return operations; }
    public List<String> getPatterns() { return patterns; }
    public List<String> getConditions() { return conditions; }
    public List<String> getOutputs() { return outputs; }
    public List<DataFlow> getDataflows() { return dataflows; }
    public List<ControlFlowRelation> getControlflows() { return controlflows; }
}