package com.example.plagiarismdetector.ast;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.ArrayAccessExpr;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import com.github.javaparser.ast.stmt.BreakStmt;
import com.github.javaparser.ast.stmt.ContinueStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.github.javaparser.ast.stmt.SwitchEntry;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

class ASTvisitor extends VoidVisitorAdapter<Void> {

    // true  then, literals become INT_LITERAL 
    // false then, literals are kept as written
    private static final boolean NORMALIZE_LITERALS = true;

    private final LogicRepresentation rep;
    private final Normalize normalizer;

    // to keep track of nested loops,if statements ...
    private final Deque<String> loop_stack = new ArrayDeque<>();
    private int loopCounter = 1;

    private String currentMethodName = null;

    ASTvisitor(LogicRepresentation rep, Normalize normalizer) {
        this.rep = rep;
        this.normalizer = normalizer;
    }

    //to normalize var
    private String registerVariable(String originalName) {
        String norm = normalizer.var_normalize(originalName);
        if (!rep.getVariables().contains(norm)) {
            rep.addVariables(norm);
        }
        return norm;
    }

    //to check if the method is not inbuilt/reserved by compiler and actually user defined
    private boolean isUserMethodCall(MethodCallExpr m) {
        if (!normalizer.is_user_method(m.getNameAsString())) return false;
        return !m.getScope().isPresent() || m.getScope().get().isThisExpr();
    }


    //register every method at start only ,so if call appears before method declration it will be noticed
    @Override
    public void visit(CompilationUnit n, Void arg) {
        for (MethodDeclaration m : n.findAll(MethodDeclaration.class)) {
            normalizer.method_normalize(m.getNameAsString());
        }
        super.visit(n, arg);
    }

    //to normalize a whole expression
    private String norm(Expression e) {
        Expression copy = e.clone();

        // collect all var names
        List<NameExpr> names = copy.findAll(NameExpr.class);
        if (copy instanceof NameExpr && !names.contains(copy)) {
            names.add((NameExpr) copy);
        }
        for (NameExpr ne : names) {
            String id = ne.getNameAsString();
            if (!id.isEmpty()) {
                ne.setName(normalizer.name_normalize(id));
            }
        }


        List<MethodCallExpr> calls = copy.findAll(MethodCallExpr.class);
        if (copy instanceof MethodCallExpr && !calls.contains(copy)) {
            calls.add((MethodCallExpr) copy);
        }
        for (MethodCallExpr mc : calls) {
            if (isUserMethodCall(mc)) {
                mc.setName(normalizer.method_normalize(mc.getNameAsString()));
                mc.removeScope();                 //removes this in this.
            }
        }

        // to normalize literals if needed to
        if (NORMALIZE_LITERALS) {
            if (copy.isLiteralExpr()) {
                return normalizer.infer_literal_normalize(copy);
            }
            for (Expression lit : copy.findAll(Expression.class, x -> x.isLiteralExpr())) {
                lit.replace(new NameExpr(normalizer.infer_literal_normalize(lit)));
            }
        }
        return copy.toString();
    }

    @Override
    public void visit(MethodDeclaration n, Void arg) {
        String methodName = n.getNameAsString();
        String methodScope = normalizer.method_normalize(methodName);   // METHOD_1, METHOD_2 ...

        // for checking if recursion takes place
        String prevMethod = currentMethodName;
        currentMethodName = methodName;

        //to register all variables initially only
        for (Parameter p : n.getParameters()) {
            registerVariable(p.getNameAsString());
        }

        String parent_scope = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        rep.addControlflow(new ControlFlowRelation(parent_scope, "CONTAINS", methodScope));

        loop_stack.push(methodScope);
        super.visit(n, arg);
        loop_stack.pop();
        currentMethodName = prevMethod;
    }

    @Override
    public void visit(ConstructorDeclaration n, Void arg) {
        String ctorScope = "CONSTRUCTOR_" + loopCounter++;

        String prevMethod = currentMethodName;
        currentMethodName = null;

        for (Parameter p : n.getParameters()) {
            registerVariable(p.getNameAsString());
        }

        String parent_scope = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        rep.addControlflow(new ControlFlowRelation(parent_scope, "CONTAINS", ctorScope));

        loop_stack.push(ctorScope);
        super.visit(n, arg);
        loop_stack.pop();
        currentMethodName = prevMethod;
    }

    @Override
    public void visit(VariableDeclarator n, Void arg) {
        String normalise_var = registerVariable(n.getNameAsString());

        if (n.getInitializer().isPresent()) {
            Expression init = n.getInitializer().get();
            rep.addDataflow(new DataFlow(norm(init), "INIT", normalise_var));
        }

        super.visit(n, arg);
    }

    @Override
    public void visit(AssignExpr n, Void arg) {
        String normalized_op = normalizer.operator_normalize(n.getOperator().asString());

        String target = norm(n.getTarget());
        String source = norm(n.getValue());

        rep.addOperations(normalized_op);
        rep.addDataflow(new DataFlow(source, normalized_op, target));

        super.visit(n, arg);
    }

    @Override
    public void visit(BinaryExpr n, Void arg) {
        rep.addOperations(normalizer.operator_normalize(n.getOperator().asString()));
        super.visit(n, arg);
    }

    @Override
    public void visit(UnaryExpr n, Void arg) {
        String op = n.getOperator().asString();

        if (op.equals("++") || op.equals("--")) {
            // i++ / --i  real data flow into the variable itself
            String normalized_op = normalizer.operator_normalize(op);
            String target = norm(n.getExpression());
            rep.addOperations(normalized_op);
            rep.addDataflow(new DataFlow(target, normalized_op, target));
        } else if (op.equals("!")) {
            rep.addOperations("NOT");
        } else if (op.equals("-")) {
            rep.addOperations("NEGATE");
        } else {
            rep.addOperations(normalizer.operator_normalize(op));
        }

        super.visit(n, arg);
    }

    @Override
    public void visit(MethodCallExpr n, Void arg) {
        rep.addPatterns("METHOD_INVOCATION");
        String methodName = n.getNameAsString();
        boolean ours = isUserMethodCall(n);
        rep.addOperations("METHOD_CALL: " + (ours ? normalizer.method_normalize(methodName) : methodName));

        // check for recursion
        if (ours && currentMethodName != null && methodName.equals(currentMethodName)) {
            rep.addPatterns("RECURSIVE_CALL");
            rep.addControlflow(new ControlFlowRelation(
                    normalizer.method_normalize(currentMethodName), "CALLS", "SELF_RECURSION"));
        }

        // console output
        if (methodName.equals("println") || methodName.equals("print") || methodName.equals("printf")) {
            String str = "";
            for (Expression argument : n.getArguments()) {
                str += norm(argument) + " ";
            }
            rep.addOutputs("PRINT(" + str.trim() + ")");
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(ArrayAccessExpr n, Void arg) {
        rep.addPatterns("ARRAY_ACCESS");
        super.visit(n, arg);
    }

    @Override
    public void visit(IfStmt n, Void arg) {
        String parent_scope = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();

        String current_if = "IF_BRANCH_" + loopCounter++;
        rep.addPatterns("CONDITIONAL_BRANCH");
        rep.addConditions("IF(" + norm(n.getCondition()) + ")");

        rep.addControlflow(new ControlFlowRelation(parent_scope, "CONTAINS", current_if));
        rep.addControlflow(new ControlFlowRelation(current_if, "THEN", "THEN_BLOCK"));
        if (n.getElseStmt().isPresent()) {
            rep.addControlflow(new ControlFlowRelation(current_if, "ELSE", "ELSE_BLOCK"));
        }

        //manually traversing through ast, as sometimes it doesnt go in chronological order on its own
        n.getCondition().accept(this, arg);
        loop_stack.push(current_if);

        n.getThenStmt().accept(this, arg);
        if (n.getElseStmt().isPresent()) {
            n.getElseStmt().get().accept(this, arg);
        }
        loop_stack.pop();
    }

    @Override
    public void visit(ConditionalExpr n, Void arg) {
        String parent_scope = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        String current_ternary = "TERNARY_" + loopCounter++;

        rep.addPatterns("TERNARY");
        rep.addOperations("TERNARY");
        rep.addConditions("TERNARY_COND(" + norm(n.getCondition()) + ")");

        rep.addControlflow(new ControlFlowRelation(parent_scope, "CONTAINS", current_ternary));
        rep.addControlflow(new ControlFlowRelation(current_ternary, "THEN", "TERNARY_THEN"));
        rep.addControlflow(new ControlFlowRelation(current_ternary, "ELSE", "TERNARY_ELSE"));

        n.getCondition().accept(this, arg);

        loop_stack.push(current_ternary);
        n.getThenExpr().accept(this, arg);
        n.getElseExpr().accept(this, arg);
        loop_stack.pop();
    }

    @Override
    public void visit(SwitchStmt n, Void arg) {
        String parent_scope = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        String current_switch = "SWITCH_" + loopCounter++;

        rep.addPatterns("SWITCH_BRANCH");
        rep.addConditions("SWITCH(" + norm(n.getSelector()) + ")");

        rep.addControlflow(new ControlFlowRelation(parent_scope, "CONTAINS", current_switch));

        n.getSelector().accept(this, arg);

        loop_stack.push(current_switch);
        for (SwitchEntry entry : n.getEntries()) {
            entry.accept(this, arg);
        }
        loop_stack.pop();
    }

    @Override
    public void visit(SwitchEntry n, Void arg) {
        String parent_scope = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        String current_case = "SWITCH_CASE_" + loopCounter++;

        rep.addControlflow(new ControlFlowRelation(parent_scope, "CONTAINS", current_case));

        // if not default
        if (!n.getLabels().isEmpty()) {
            for (Expression label : n.getLabels()) {
                rep.addConditions("CASE(" + norm(label) + ")");
                label.accept(this, arg);
            }
        } else {
            rep.addConditions("DEFAULT_CASE");
        }

        loop_stack.push(current_case);
        for (com.github.javaparser.ast.stmt.Statement stmt : n.getStatements()) {
            stmt.accept(this, arg);
        }
        loop_stack.pop();
    }

    @Override
    public void visit(ForStmt n, Void arg) {
        String parent_loop = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        String current_loop = "LOOP_" + loopCounter++;

        rep.addControlflow(new ControlFlowRelation(parent_loop, "CONTAINS", current_loop));
        rep.addPatterns("LOOP_ITERATION");


        n.getInitialization().forEach(e -> e.accept(this, arg));

        if (n.getCompare().isPresent()) {
            Expression cond = n.getCompare().get();
            rep.addConditions("LOOP_COND(" + norm(cond) + ")");
            cond.accept(this, arg);
        }

        loop_stack.push(current_loop);
        n.getUpdate().forEach(e -> e.accept(this, arg));
        n.getBody().accept(this, arg);
        loop_stack.pop();
    }

    @Override
    public void visit(WhileStmt n, Void arg) {
        String parent_loop = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        String current_loop = "LOOP_" + loopCounter++;

        rep.addControlflow(new ControlFlowRelation(parent_loop, "CONTAINS", current_loop));
        rep.addPatterns("LOOP_ITERATION");

        rep.addConditions("LOOP_COND(" + norm(n.getCondition()) + ")");
        n.getCondition().accept(this, arg);

        loop_stack.push(current_loop);
        n.getBody().accept(this, arg);
        loop_stack.pop();
    }

    @Override
    public void visit(DoStmt n, Void arg) {
        String parent_loop = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        String current_loop = "LOOP_" + loopCounter++;

        rep.addControlflow(new ControlFlowRelation(parent_loop, "CONTAINS", current_loop));
        rep.addPatterns("LOOP_ITERATION");

        loop_stack.push(current_loop);
        n.getBody().accept(this, arg);
        loop_stack.pop();

        rep.addConditions("LOOP_COND(" + norm(n.getCondition()) + ")");
        n.getCondition().accept(this, arg);
    }

    @Override
    public void visit(ForEachStmt n, Void arg) {
        String parent_loop = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();
        String current_loop = "LOOP_" + loopCounter++;

        rep.addControlflow(new ControlFlowRelation(parent_loop, "CONTAINS", current_loop));
        rep.addPatterns("LOOP_ITERATION");

        String iterationVar = registerVariable(n.getVariable().getVariable(0).getNameAsString());
        String iterableExpr = norm(n.getIterable());

        rep.addDataflow(new DataFlow(iterableExpr, "FOREACH", iterationVar));

        n.getIterable().accept(this, arg);
        loop_stack.push(current_loop);
        n.getBody().accept(this, arg);
        loop_stack.pop();
    }

    @Override
    public void visit(BreakStmt n, Void arg) {
        String enclosing_loop = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();

        rep.addOperations("BREAK");
        rep.addControlflow(new ControlFlowRelation(enclosing_loop, "INTERRUPT", "BREAK"));
        super.visit(n, arg);
    }

    @Override
    public void visit(ContinueStmt n, Void arg) {
        String enclosing_loop = loop_stack.isEmpty() ? "GLOBAL_SCOPE" : loop_stack.peek();

        rep.addOperations("CONTINUE");
        rep.addControlflow(new ControlFlowRelation(enclosing_loop, "SKIP", "CONTINUE"));
        super.visit(n, arg);
    }

    @Override
    public void visit(ReturnStmt n, Void arg) {
        rep.addOperations("RETURN");
        if (n.getExpression().isPresent()) {
            rep.addOutputs("RETURN(" + norm(n.getExpression().get()) + ")");
        }
        super.visit(n, arg);
    }
}