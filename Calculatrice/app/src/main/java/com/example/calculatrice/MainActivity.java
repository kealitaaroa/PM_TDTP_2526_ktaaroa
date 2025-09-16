package com.example.calculatrice;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView textView;
    private String saisie = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textView = findViewById(R.id.textView);

        // --- Boutons chiffres ---
        int[] chiffres = {
                R.id.un,   // 1
                R.id.deux,  // 2
                R.id.trois,  // 3
                R.id.quatre,   // 4
                R.id.cinq,   // 5
                R.id.six,   // 6
                R.id.sept,   // 7
                R.id.huit,   // 8
                R.id.neuf,   // 9
                R.id.zero   // 0
        };

        for (int id : chiffres) {
            Button b = findViewById(id);
            b.setOnClickListener(v -> ajouterTexte(b.getText().toString()));
        }

        // --- Opérateurs ---
        findViewById(R.id.additon).setOnClickListener(v -> ajouterTexte("+"));
        findViewById(R.id.soustraction).setOnClickListener(v -> ajouterTexte("-"));
        findViewById(R.id.multip).setOnClickListener(v -> ajouterTexte("*"));
        findViewById(R.id.div).setOnClickListener(v -> ajouterTexte("/"));

        // --- Virgule (affichée , mais transformée en . pour calcul) ---
        findViewById(R.id.virgule).setOnClickListener(v -> ajouterTexte(","));

        // --- Clear ---
        findViewById(R.id.AC).setOnClickListener(v -> {
            saisie = "";
            textView.setText("");
        });

        // --- Egal ---
        findViewById(R.id.egale).setOnClickListener(v -> calculer());
    }

    private void ajouterTexte(String txt) {
        saisie += txt;
        textView.setText(saisie);
    }

    private void calculer() {
        try {
            // Remplacer les virgules par des points
            String expr = saisie.replace(",", ".");
            double result = evaluer(expr);

            // Affiche sans ".0" si c’est un entier
            if (result == (long) result) {
                textView.setText(String.valueOf((long) result));
                saisie = String.valueOf((long) result);
            } else {
                textView.setText(String.valueOf(result));
                saisie = String.valueOf(result);
            }
        } catch (Exception e) {
            textView.setText("Erreur");
            saisie = "";
        }
    }

    // ------------------------------
    // ÉVALUATEUR D’EXPRESSION SIMPLE
    // ------------------------------
    private double evaluer(String expr) {
        List<String> tokens = tokenizer(expr);

        // 1 : gérer * et /
        for (int i = 0; i < tokens.size(); i++) {
            String t = tokens.get(i);
            if (t.equals("*") || t.equals("/")) {
                double gauche = Double.parseDouble(tokens.get(i - 1));
                double droite = Double.parseDouble(tokens.get(i + 1));
                double res = t.equals("*") ? gauche * droite : gauche / droite;

                // remplacer [gauche op droite] par res
                tokens.set(i - 1, String.valueOf(res));
                tokens.remove(i);   // supprime op
                tokens.remove(i);   // supprime droite
                i--; // revenir en arrière
            }
        }

        // 2 : gérer + et -
        double result = Double.parseDouble(tokens.get(0));
        for (int i = 1; i < tokens.size(); i += 2) {
            String op = tokens.get(i);
            double val = Double.parseDouble(tokens.get(i + 1));
            if (op.equals("+")) result += val;
            else if (op.equals("-")) result -= val;
        }

        return result;
    }

    private List<String> tokenizer(String expr) {
        List<String> tokens = new ArrayList<>();
        StringBuilder nombre = new StringBuilder();

        for (char c : expr.toCharArray()) {
            if (Character.isDigit(c) || c == '.') {
                nombre.append(c);
            } else if ("+-*/".indexOf(c) != -1) {
                tokens.add(nombre.toString());
                nombre.setLength(0);
                tokens.add(String.valueOf(c));
            }
        }
        if (nombre.length() > 0) tokens.add(nombre.toString());

        return tokens;
    }
}
