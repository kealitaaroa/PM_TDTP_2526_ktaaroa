package com.example.td_2;

import static java.lang.Math.*;

public class ExpressionEvaluator {

    private ExpressionEvaluator() {}

    public static double evaluate(String raw) {
        if (raw == null) throw new IllegalArgumentException("expr null");

        String s = raw.replace("×", "*").replace("÷", "/").replaceAll("\\s+", "");
        Parser p = new Parser(s);
        double val = p.parseExpression();

        if (!p.end()) {
            throw new IllegalArgumentException("Entrée inattendue à la position" + p.posInfo());
}
