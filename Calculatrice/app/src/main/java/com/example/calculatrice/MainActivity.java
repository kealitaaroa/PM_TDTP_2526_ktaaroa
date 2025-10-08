package com.example.calculatrice;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity{
    private TextView textView;
    private String textCourant = "";
    private double nb =  0;
    private String operation ="";
    private boolean newOp = true;

    @Override
    public void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textView = findViewById(R.id.textView);

        //bouton chiffre
        int[] chiffreIDs = {
                R.id.zero, R.id.un, R.id.deux, R.id.trois,
                R.id.quatre, R.id.cinq, R.id.six,
                R.id.sept, R.id.huit, R.id.neuf
        };

        View.OnClickListener chiffreListener = v -> {
            Button b = (Button) v;
            if (newOp) {
                textCourant = "";
                newOp = false;
            }
            textCourant += b.getText().toString();
            textView.setText(textCourant);
        };

        for (int id : chiffreIDs) {
            findViewById(id).setOnClickListener(chiffreListener);
        }

        findViewById(R.id.virgule).setOnClickListener(v -> {
            if (!textCourant.contains(".")) {
                if (textCourant.isEmpty()) textCourant = "0";
                textCourant += ".";
                textView.setText(textCourant);
            }
        });

        findViewById(R.id.addition).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.soustraction).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.multip).setOnClickListener(v -> setOperator("*"));
        findViewById(R.id.div).setOnClickListener(v -> setOperator("/"));

    }

    private void setOperator(String op) {
        if (!textCourant.isEmpty()) {
            nb = Double.parseDouble(textCourant);
            operation = op;
            newOp = true;
        }
    }
}