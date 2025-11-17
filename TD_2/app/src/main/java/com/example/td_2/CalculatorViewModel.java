package com.example.td_2;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class CalculatorViewModel extends AndroidViewModel {

    private final MutableLiveData<CalculatorState> state =
            new MutableLiveData<>(CalculatorState.empty());

    public LiveData<CalculatorState> getState() {
        return state;
    }

    private final File historyFile;

    
    private boolean lastWasEquals = false;

    public CalculatorViewModel(@NonNull Application app) {
        super(app);
        historyFile = new File(app.getFilesDir(), "history.txt");
        loadHistoryFromFile();
    }

    private CalculatorState current() {
        CalculatorState st = state.getValue();
        return st != null ? st : CalculatorState.empty();
    }

    private void set(CalculatorState st) {
        state.setValue(st);
    }
    
    public void onDigit(char d) {
        CalculatorState st = current();
        String display = st.display;
        if (lastWasEquals) {
            display = "";
            lastWasEquals = false;
        }

        display = display + d;
        set(new CalculatorState(display, st.result, st.history));
    }

    public void onDot() {
        CalculatorState st = current();
        String display = st.display;
        if (lastWasEquals) {
            display = "";
            lastWasEquals = false;
        }
        if (hasDotInCurrentNumber(display)) {
            return;
        }
        display = display + ".";
        set(new CalculatorState(display, st.result, st.history));
    }

    public void onPlus()     { appendOperator("+"); }
    public void onMinus()    { appendOperator("-"); }
    public void onTimes()    { appendOperator("*"); }
    public void onDivide()   { appendOperator("/"); }
    public void onPower()    { appendOperator("^"); }

    private void appendOperator(String op) {
        CalculatorState st = current();
        String display = st.display;

        if (display.isEmpty()) {
            return;
        }
        if (lastWasEquals) {
            lastWasEquals = false;
        }
        if (!display.isEmpty() && isOperator(display.charAt(display.length() - 1))) {
            display = display.substring(0, display.length() - 1);
        }
        display = display + op;
        set(new CalculatorState(display, st.result, st.history));
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '^';
    }

    public void onLeftParen() {
        CalculatorState st = current();
        String display = st.display;
        if (lastWasEquals) {
            display = "";
            lastWasEquals = false;
        }
        display = display + "(";
        set(new CalculatorState(display, st.result, st.history));
    }

    public void onRightParen() {
        CalculatorState st = current();
        String display = st.display;
        if (display.isEmpty()) return;
        display = display + ")";
        set(new CalculatorState(display, st.result, st.history));
    }

    public void onSqrt() {
        CalculatorState st = current();
        String display = st.display;
        if (lastWasEquals) {
            display = "";
            lastWasEquals = false;
        }
        display = display + "sqrt(";
        set(new CalculatorState(display, st.result, st.history));
    }
    
    public void onPlusMinus() {
        CalculatorState st = current();
        String display = st.display;
        if (display.isEmpty()) {
            display = "-";
            set(new CalculatorState(display, st.result, st.history));
            return;
        }
        int start = lastNumberStart(display);
        String before = display.substring(0, start);
        String number = display.substring(start);
        if (number.startsWith("-")) {
            number = number.substring(1);
        } else {
            number = "-" + number;
        }
        display = before + number;
        set(new CalculatorState(display, st.result, st.history));
    }

    private int lastNumberStart(String s) {
        int i = s.length() - 1;
        while (i >= 0) {
            char c = s.charAt(i);
            boolean isSign = (c == '-') &&
                    (i == 0 || isOperator(s.charAt(i - 1)) || s.charAt(i - 1) == '(');
            if (!(Character.isDigit(c) || c == '.' || isSign)) {
                break;
            }
            i--;
        }
        return i + 1;
    }

    public void onBackspace() {
        CalculatorState st = current();
        String display = st.display;
        if (!display.isEmpty()) {
            display = display.substring(0, display.length() - 1);
            set(new CalculatorState(display, st.result, st.history));
        }
    }

    public void onClearAll() {
        
        if (historyFile.exists()) {
            historyFile.delete();
        }
        lastWasEquals = false;
        set(CalculatorState.empty());
    }
    
    public void onEquals() {
        CalculatorState st = current();
        String expr = st.display;
        if (expr.isEmpty()) return;
        expr = trimEndingOperators(expr);
        if (expr.isEmpty()) return;
        try {
            double value = ExpressionEvaluator.evaluate(expr);
            String resultStr = formatResult(value);
            List<HistoryItem> newHistory = new ArrayList<>(st.history);
            HistoryItem item = new HistoryItem(expr + " =", resultStr);
            newHistory.add(item);
            saveToFile(item);
            CalculatorState newState = new CalculatorState(resultStr, resultStr, newHistory);
            set(newState);
            lastWasEquals = true;
        } catch (Exception e) {
            CalculatorState newState = new CalculatorState("Erreur", "Erreur", st.history);
            set(newState);
            lastWasEquals = false;
        }
    }

    private String trimEndingOperators(String s) {
        while (!s.isEmpty()) {
            char c = s.charAt(s.length() - 1);
            if (isOperator(c)) {
                s = s.substring(0, s.length() - 1);
            } else {
                break;
            }
        }
        return s;
    }

    private String formatResult(double v) {
        long asLong = (long) v;
        if (Math.abs(v - asLong) < 1e-12) {
            return Long.toString(asLong);
        }
        return Double.toString(v);
    }

    private boolean hasDotInCurrentNumber(String s) {
        int start = lastNumberStart(s);
        String lastNumber = s.substring(start);
        return lastNumber.contains(".");
    }

    private void saveToFile(HistoryItem it) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(historyFile, true))) {
            bw.write(it.expression + " " + it.result);
            bw.newLine();
        } catch (Exception ignored) {
        }
    }

    private void loadHistoryFromFile() {
        if (!historyFile.exists()) {
            return;
        }
        List<HistoryItem> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(historyFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                int idx = line.lastIndexOf(' ');
                if (idx > 0) {
                    String expr = line.substring(0, idx);
                    String res = line.substring(idx + 1);
                    list.add(new HistoryItem(expr, res));
                }
            }
        } catch (Exception ignored) {
        }

        CalculatorState st = current();
        set(new CalculatorState(st.display, st.result, list));
    }
}
