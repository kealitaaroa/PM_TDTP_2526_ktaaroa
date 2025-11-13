package com.example.td_2;

import java.util.ArrayList;
import java.util.List;

public class CalculatorState {
    public final String display;
    public final String result;
    public final List<HistoryItem> history;

    public CalculatorState(String display, String result, List<HistoryItem> history){
        this.display = display;
        this.result = result;
        this.history = history;
    }

    public static CalculatorState empty(){
        return new CalculatorState("","",new ArrayList<>());
    }

    public CalculatorState withDisplay(String d){
        return new CalculatorState(d, this.result, this.history);
    }

    public CalculatorState withResult(String r){
        return new CalculatorState(this.display, r, this.history);
    }

    public CalculatorState withHistory(List<HistoryItem> h){
        return new CalculatorState(this.display, this.result, h);
    }
}
