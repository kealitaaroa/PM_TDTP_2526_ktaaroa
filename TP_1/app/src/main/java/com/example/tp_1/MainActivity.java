package com.example.tp_1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private Carnet carnet;
    private ImageView imageContact;
    private EditText nomField, prenomField, telephoneField, adresseField, cpField, emailField, metierField, situationField;
    private LinearLayout layoutChampsSup;
    private Button btnPrevImage, btnNextImage;

    // Images disponibles (en ressources)
    private final int[] imagesDisponibles = {
            R.drawable.client1,
            R.drawable.client2,
            R.drawable.client3,
            R.drawable.client4,
            R.drawable.client5,
            R.drawable.client6,
            R.drawable.client7
    };

    private int currentImageIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- Initialisation du carnet ---
        String chemin = getFilesDir() + "/contacts.txt";
        carnet = new Carnet(chemin);
        if (carnet.courant() == null) carnet.nouveauxContact();

        imageContact = findViewById(R.id.image);
        nomField = findViewById(R.id.nomField);
        prenomField = findViewById(R.id.prenomField);
        telephoneField = findViewById(R.id.telephoneField);
        adresseField = findViewById(R.id.adresseField);
        cpField = findViewById(R.id.cpField);
        emailField = findViewById(R.id.emailField);
        metierField = findViewById(R.id.metierField);
        situationField = findViewById(R.id.situationField);
        layoutChampsSup = findViewById(R.id.layoutChampsSup);

        btnPrevImage = findViewById(R.id.btnPrevImage);
        btnNextImage = findViewById(R.id.btnNextImage);

        afficherContact();

        btnPrevImage.setOnClickListener(v -> imagePrecedente());
        btnNextImage.setOnClickListener(v -> imageSuivante());

        Button btnAjouter = findViewById(R.id.btnAjouter);
        Button btnModifier = findViewById(R.id.btnModifier);
        Button btnSupprimer = findViewById(R.id.btnSupprimer);

        btnAjouter.setOnClickListener(v -> {
            carnet.nouveauxContact();
            afficherContact();
        });

        btnModifier.setOnClickListener(v -> {
            Contact c = carnet.courant();
            if (c != null) {
                // Met à jour le contact courant avec les valeurs des champs
                c.setNom(nomField.getText().toString());
                c.setPrenom(prenomField.getText().toString());
                c.setTelephone(telephoneField.getText().toString());
                c.setAdresse(adresseField.getText().toString());
                c.setCodePostal(cpField.getText().toString());
                c.setEmail(emailField.getText().toString());
                c.setMetier(metierField.getText().toString());
                c.setSituation(situationField.getText().toString());
                c.setImage(imagesDisponibles[currentImageIndex]);

                carnet.modifier(c);
                afficherContact();
            }
        });

        btnSupprimer.setOnClickListener(v -> {
            carnet.supprimerContact();
            afficherContact();
        });
    }


    // --- Affichage du contact courant ---
    private void afficherContact() {
        Contact c = carnet.courant();
        if (c == null) return;

        nomField.setText(c.getNom());
        prenomField.setText(c.getPrenom());
        telephoneField.setText(c.getTelephone());
        adresseField.setText(c.getAdresse());
        cpField.setText(c.getCodePostal());
        emailField.setText(c.getEmail());
        metierField.setText(c.getMetier());
        situationField.setText(c.getSituation());

        for (int i = 0; i < imagesDisponibles.length; i++) {
            if (imagesDisponibles[i] == c.getImage()) {
                currentImageIndex = i;
                break;
            }
        }

        afficherImage(c.getImage());
    }

    // --- Gestion des images ---
    private void afficherImage(int resId) {
        if (resId != 0) {
            imageContact.setImageResource(resId);
        }
    }

    private void imagePrecedente() {
        currentImageIndex = (currentImageIndex - 1 + imagesDisponibles.length) % imagesDisponibles.length;
        Contact c = carnet.courant();
        if (c != null) {
            c.setImage(imagesDisponibles[currentImageIndex]);
            afficherImage(c.getImage());
        }
    }

    private void imageSuivante() {
        currentImageIndex = (currentImageIndex + 1) % imagesDisponibles.length;
        Contact c = carnet.courant();
        if (c != null) {
            c.setImage(imagesDisponibles[currentImageIndex]);
            afficherImage(c.getImage());
        }
    }

    private void ajouterChamp(String label, String valeur) {
        EditText champ = new EditText(this);
        champ.setText(label + " : " + valeur);
        champ.setEnabled(false);
        layoutChampsSup.addView(champ);
    }
}
