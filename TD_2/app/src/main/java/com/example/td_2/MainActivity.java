package com.example.td_2;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private CalculatorViewModel vm;
    private HistoryAdapter historyAdapter;
    private TextView textView; 

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        
        vm = new ViewModelProvider(this).get(CalculatorViewModel.class);

        
        textView = findViewById(R.id.textView);
        RecyclerView rvHistory = findViewById(R.id.rvHistory); 

        
        historyAdapter = new HistoryAdapter();
        if (rvHistory != null) { 
            rvHistory.setLayoutManager(new LinearLayoutManager(this));
            rvHistory.setAdapter(historyAdapter);
        }

        
        vm.getState().observe(this, st -> {
            
            if (st.display.isEmpty() && !st.result.isEmpty()) {
                textView.setText(st.result);
            } else {
                textView.setText(st.display);
            }

            if (rvHistory != null) {
                historyAdapter.submitList(st.history);
                if (!st.history.isEmpty()) {
                    rvHistory.scrollToPosition(st.history.size() - 1);
                }
            }
        });

        findViewById(R.id.zero).setOnClickListener(v -> vm.onDigit('0'));
        findViewById(R.id.un).setOnClickListener(v -> vm.onDigit('1'));
        findViewById(R.id.deux).setOnClickListener(v -> vm.onDigit('2'));
        findViewById(R.id.trois).setOnClickListener(v -> vm.onDigit('3'));
        findViewById(R.id.quatre).setOnClickListener(v -> vm.onDigit('4'));
        findViewById(R.id.cinq).setOnClickListener(v -> vm.onDigit('5'));
        findViewById(R.id.six).setOnClickListener(v -> vm.onDigit('6'));
        findViewById(R.id.sept).setOnClickListener(v -> vm.onDigit('7'));
        findViewById(R.id.huit).setOnClickListener(v -> vm.onDigit('8'));
        findViewById(R.id.neuf).setOnClickListener(v -> vm.onDigit('9'));
        findViewById(R.id.virgule).setOnClickListener(v -> vm.onDot());
        findViewById(R.id.addition).setOnClickListener(v -> vm.onPlus());
        findViewById(R.id.soustraction).setOnClickListener(v -> vm.onMinus());
        findViewById(R.id.multip).setOnClickListener(v -> vm.onTimes());
        findViewById(R.id.div).setOnClickListener(v -> vm.onDivide());
        findViewById(R.id.pow).setOnClickListener(v -> vm.onPower());
        findViewById(R.id.sqrt).setOnClickListener(v -> vm.onSqrt());
        findViewById(R.id.parenL).setOnClickListener(v -> vm.onLeftParen());
        findViewById(R.id.parenR).setOnClickListener(v -> vm.onRightParen());
        findViewById(R.id.plusMinus).setOnClickListener(v -> vm.onPlusMinus());
        findViewById(R.id.back).setOnClickListener(v -> vm.onBackspace());
        findViewById(R.id.AC).setOnClickListener(v -> vm.onClearAll());
        findViewById(R.id.egale).setOnClickListener(v -> vm.onEquals());
    }
}
