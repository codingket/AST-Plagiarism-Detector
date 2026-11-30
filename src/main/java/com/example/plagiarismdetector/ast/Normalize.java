package com.example.plagiarismdetector.ast;
import com.github.javaparser.ast.expr.Expression;
import java.util.HashMap;
import java.util.Map;

public class Normalize {
    private final Map<String, String> variable_map = new HashMap<>();
    private int counter = 1;

    private final Map<String, String> method_map = new HashMap<>();
    private int method_counter = 1;

    public void reset() {
        variable_map.clear();
        counter = 1;
        method_map.clear();
        method_counter = 1;
    }

    //to normalize variables whose first letter is uppercase (as might coincide with inbuilt names which always start with uppercase)
    public boolean is_class_name(String name) {
        if (name == null || name.isEmpty()) return false;
        return Character.isUpperCase(name.charAt(0)) && !variable_map.containsKey(name);
    }

    public String name_normalize(String name) {
        if (is_class_name(name)) return name;
        return var_normalize(name);
    }


    public String method_normalize(String name) {
        if (method_map.containsKey(name)) {
            return method_map.get(name);
        }
        String normalized = "METHOD_" + method_counter;
        method_counter++;
        method_map.put(name, normalized);
        return normalized;
    }


    public boolean is_user_method(String name) {
        return method_map.containsKey(name);
    }

    public String var_normalize(String s) {
        if (variable_map.containsKey(s)) {
            return variable_map.get(s);
        }
        String normalized = "VAR_" + counter;
        counter++;
        variable_map.put(s, normalized);
        return normalized;
    }

    public String literal_normalize(String type) {
        String lower = type.toLowerCase();
        if (lower.equals("integer") || lower.equals("int")) return "INT_LITERAL";
        else if (lower.equals("string")) return "STRING_LITERAL";
        else if (lower.equals("boolean") || lower.equals("bool")) return "BOOL_LITERAL";
        else if (lower.equals("double")) return "DOUBLE_LITERAL";
        else if (lower.equals("float")) return "FLOAT_LITERAL";
        else return "LITERAL";
    }

    public String infer_literal_normalize(Expression expr) {
        if (expr.isIntegerLiteralExpr()) return literal_normalize("integer");
        if (expr.isStringLiteralExpr()) return literal_normalize("string");
        if (expr.isBooleanLiteralExpr()) return literal_normalize("boolean");
        if (expr.isDoubleLiteralExpr()) return literal_normalize("double");
        if (expr.isCharLiteralExpr()) return literal_normalize("string");
        if (expr.isLongLiteralExpr()) return literal_normalize("integer");
        return expr.toString();
    }


    public String operator_normalize(String op) {
        if (op.equals("++") || op.equals("+=")) return "ADD_ASSIGN";
        else if (op.equals("--") || op.equals("-=")) return "SUB_ASSIGN";
        else if (op.equals("*="))return "MUL_ASSIGN";
        else if(op.equals("/=")) return "DIV_ASSIGN";
        else if (op.equals("%=")) return "MOD_ASSIGN";
        else if (op.equals("&&")) return "AND";
        else if (op.equals("||")) return "OR";
        else if (op.equals("=")) return "ASSIGN";
        else if (op.equals("+")) return "ADD";
        else if (op.equals("-")) return "SUB";
        else if (op.equals("*")) return "MUL";
        else if (op.equals("/")) return "DIV";
        else if (op.equals("%")) return "MOD";
        else if (op.equals("==")) return "EQUAL";
        else if (op.equals("!=")) return "NOT_EQUAL";
        else if (op.equals(">")) return "GREATER";
        else if (op.equals("<")) return "LESS";
        else if (op.equals(">=")) return "GREATER_EQUAL";
        else if (op.equals("<=")) return "LESS_EQUAL";
        else return op;
    }
}
