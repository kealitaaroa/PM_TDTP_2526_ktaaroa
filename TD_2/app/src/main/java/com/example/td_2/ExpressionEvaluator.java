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
        return val;
    }

    private static final class Parser{
        private final String s;
        private int i;

        Parser(String s){this.s = s; this.i = 0;}

        boolean end() {return i >= s.length();}
        char cur() {return s.charAt(i);}
        boolean has(char c) {return !end() && cur() == c;}
        boolean maybe(char c){ if (has(c)) { i++; return true; } return false; }
        int posInfo(){return i;}

        double parseExpression(){
            double v = parseTerm();
            while(!end()){
                if(maybe('+')) v += parseTerm();
                else if (maybe('-')) v -= parseTerm();
                else break;
            }
            return v;
        }

        double parseTerm(){
            double v = parsePower();
            while(!end()){
                if(maybe('*')) v *= parsePower();
                else if (maybe('/')) v /= parsePower();
                else break;
            }
            return v;
        }

        double parsePower(){
            double base = parseUnary();
            if(maybe('^')){
                double expo = parsePower();
                base = pow(base,expo);
            }
            return base;
        }

        double parseUnary() {
            if (maybe('+')) return parseUnary();
            if (maybe('-')) return -parseUnary();

            if (startsWithIgnoreCase("sqrt")) {
                i += 4;
                expect('(');
                double v = parseExpression();
                expect(')');
                return sqrt(v);
            }
            if (maybe('√')) {
                expect('(');
                double v = parseExpression();
                expect(')');
                return sqrt(v);
            }

            return parsePrimary();
        }

        double parsePrimary() {
            if (maybe('(')) {
                double v = parseExpression();
                expect(')');
                return v;
            }
            return parseNumber();
        }
        
        double parseNumber() {
            int start = i;
            boolean sawDigit = false;

            while (!end() && Character.isDigit(cur())) { i++; sawDigit = true; }
            if (!end() && cur()=='.') {
                i++;
                while (!end() && Character.isDigit(cur())) { i++; sawDigit = true; }
            }
            if (!sawDigit) {
                throw new IllegalArgumentException("Nombre attendu à la position " + posInfo());
            }

            String num = s.substring(start, i);
            if (num.startsWith(".")) num = "0" + num;
            if (num.endsWith("."))   num = num + "0";
            return Double.parseDouble(num);
        }

        boolean startsWithIgnoreCase(String kw) {
            int n = kw.length();
            if (i + n > s.length()) return false;
            for (int k=0; k<n; k++) {
                char a = Character.toLowerCase(s.charAt(i+k));
                char b = Character.toLowerCase(kw.charAt(k));
                if (a != b) return false;
            }
            return true;
        }

        void expect(char c) {
            if (end() || cur()!=c) {
                throw new IllegalArgumentException("Caractère '"+c+"' attendu à la position " + posInfo());
            }
            i++;
        }
    }
}
