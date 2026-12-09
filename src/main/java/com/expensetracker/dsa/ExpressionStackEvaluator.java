package com.expensetracker.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Stack-based Arithmetic Expression Evaluator.
 * Evaluates financial arithmetic expressions like:
 * (Expenses / Income) * 100 or (500 + 200) * 2
 * 
 * Provides detailed step-by-step trace of operand & operator stacks for the DSA Visualizer.
 */
public class ExpressionStackEvaluator {

    public static class Step {
        public String action;
        public String token;
        public List<Double> valuesStack;
        public List<Character> opsStack;

        public Step(String action, String token, List<Double> values, List<Character> ops) {
            this.action = action;
            this.token = token;
            this.valuesStack = new ArrayList<>(values);
            this.opsStack = new ArrayList<>(ops);
        }
    }

    public static class EvaluationResult {
        public double result;
        public String expression;
        public List<Step> steps;

        public EvaluationResult(String expression, double result, List<Step> steps) {
            this.expression = expression;
            this.result = result;
            this.steps = steps;
        }
    }

    private static int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private static double applyOp(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new ArithmeticException("Division by zero in expression.");
                return a / b;
        }
        return 0.0;
    }

    public static EvaluationResult evaluateWithTrace(String expression) {
        List<Double> values = new ArrayList<>();
        List<Character> ops = new ArrayList<>();
        List<Step> steps = new ArrayList<>();

        int n = expression.length();
        int i = 0;

        steps.add(new Step("Start Evaluation", "", values, ops));

        while (i < n) {
            char ch = expression.charAt(i);

            if (Character.isWhitespace(ch)) {
                i++;
                continue;
            }

            if (Character.isDigit(ch) || ch == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < n && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    sb.append(expression.charAt(i));
                    i++;
                }
                double num = Double.parseDouble(sb.toString());
                values.add(num);
                steps.add(new Step("Push Operand: " + num, String.valueOf(num), values, ops));
                continue;
            }

            if (ch == '(') {
                ops.add(ch);
                steps.add(new Step("Push '(' to Operator Stack", "(", values, ops));
            } else if (ch == ')') {
                while (!ops.isEmpty() && ops.get(ops.size() - 1) != '(') {
                    if (values.size() < 2) throw new IllegalArgumentException("Invalid expression syntax");
                    char op = ops.remove(ops.size() - 1);
                    double val2 = values.remove(values.size() - 1);
                    double val1 = values.remove(values.size() - 1);
                    double res = applyOp(op, val2, val1);
                    values.add(res);
                    steps.add(new Step(String.format("Evaluate (bracket): %.2f %c %.2f = %.2f", val1, op, val2, res), 
                            String.valueOf(op), values, ops));
                }
                if (!ops.isEmpty()) {
                    ops.remove(ops.size() - 1); // pop '('
                    steps.add(new Step("Pop matching '(' from Operator Stack", ")", values, ops));
                }
            } else if (ch == '+' || ch == '-' || ch == '*' || ch == '/') {
                while (!ops.isEmpty() && ops.get(ops.size() - 1) != '(' && 
                       precedence(ops.get(ops.size() - 1)) >= precedence(ch)) {
                    if (values.size() < 2) throw new IllegalArgumentException("Invalid expression syntax");
                    char op = ops.remove(ops.size() - 1);
                    double val2 = values.remove(values.size() - 1);
                    double val1 = values.remove(values.size() - 1);
                    double res = applyOp(op, val2, val1);
                    values.add(res);
                    steps.add(new Step(String.format("Evaluate by precedence: %.2f %c %.2f = %.2f", val1, op, val2, res), 
                            String.valueOf(op), values, ops));
                }
                ops.add(ch);
                steps.add(new Step("Push Operator: " + ch, String.valueOf(ch), values, ops));
            }
            i++;
        }

        while (!ops.isEmpty()) {
            char op = ops.remove(ops.size() - 1);
            if (op == '(' || values.size() < 2) {
                throw new IllegalArgumentException("Invalid or unbalanced expression");
            }
            double val2 = values.remove(values.size() - 1);
            double val1 = values.remove(values.size() - 1);
            double res = applyOp(op, val2, val1);
            values.add(res);
            steps.add(new Step(String.format("Final reduction: %.2f %c %.2f = %.2f", val1, op, val2, res), 
                    String.valueOf(op), values, ops));
        }

        double finalRes = values.isEmpty() ? 0.0 : values.get(0);
        steps.add(new Step("Evaluation Complete: Result = " + finalRes, "=", values, ops));

        return new EvaluationResult(expression, finalRes, steps);
    }
}
