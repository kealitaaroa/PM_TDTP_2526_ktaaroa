package com.example.tp_1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText numField, nomField, prenomField, telephoneField,
            adresseField, cpField, emailField, metierField, situationField;
    private ImageView imageAvatar;

    private AddressBook addressBook = new AddressBook();
    private int currentAvatarResId;
    private int avatarIndex = 0;   // position dans le tableau avatars[]

    // tes 7 images dans res/drawable (noms en minuscules !)
    private int[] avatars = {
            R.drawable.client1,
            R.drawable.client2,
            R.drawable.client3,
            R.drawable.client4,
            R.drawable.client5,
            R.drawable.client6,
            R.drawable.client7
    };

    private static final String STATE_CONTACTS = "STATE_CONTACTS";
    private static final String STATE_INDEX = "STATE_INDEX";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();

        if (savedInstanceState != null) {
            ArrayList<Contact> saved = (ArrayList<Contact>) savedInstanceState.getSerializable(STATE_CONTACTS);
            int index = savedInstanceState.getInt(STATE_INDEX, -1);
            addressBook.setContacts(saved);
            addressBook.setCurrentIndex(index);
        } else {
            addressBook.load(this);
        }

        if (addressBook.getCurrent() == null) {
            Contact c = addressBook.createEmptyContact();
            c.setAvatarResId(avatars[0]);
        }

        showCurrentContact();
        setupListeners();
    }

    private void bindViews() {
        numField = findViewById(R.id.numField);
        nomField = findViewById(R.id.nomField);
        prenomField = findViewById(R.id.prenomField);
        telephoneField = findViewById(R.id.telephoneField);
        adresseField = findViewById(R.id.adresseField);
        cpField = findViewById(R.id.cpField);
        emailField = findViewById(R.id.emailField);
        metierField = findViewById(R.id.metierField);
        situationField = findViewById(R.id.situationField);
        imageAvatar = findViewById(R.id.imageAvatar);
    }

    private void setupListeners() {

        Button btnAvatarPrev = findViewById(R.id.btnAvatarPrev);
        Button btnAvatarNext = findViewById(R.id.btnAvatarNext);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        // --- flèches à côté de l'image : changer de miniature ---
        btnAvatarPrev.setOnClickListener(v -> {
            avatarIndex = (avatarIndex - 1 + avatars.length) % avatars.length;
            currentAvatarResId = avatars[avatarIndex];
            imageAvatar.setImageResource(currentAvatarResId);

            Contact c = addressBook.getCurrent();
            if (c != null) c.setAvatarResId(currentAvatarResId);
        });

        btnAvatarNext.setOnClickListener(v -> {
            avatarIndex = (avatarIndex + 1) % avatars.length;
            currentAvatarResId = avatars[avatarIndex];
            imageAvatar.setImageResource(currentAvatarResId);

            Contact c = addressBook.getCurrent();
            if (c != null) c.setAvatarResId(currentAvatarResId);
        });

        // --- flèches du bas : changer de contact ---
        btnPrev.setOnClickListener(v -> {
            updateCurrentFromFields();
            addressBook.previous();
            showCurrentContact();
        });

        btnNext.setOnClickListener(v -> {
            updateCurrentFromFields();
            addressBook.next();
            showCurrentContact();
        });

        // Ajouter une nouvelle fiche vide
        btnAdd.setOnClickListener(v -> {
            updateCurrentFromFields();
            Contact c = addressBook.createEmptyContact();
            c.setAvatarResId(avatars[0]);
            showCurrentContact();
        });

        // Modifier (on a déjà mis à jour les champs dans updateCurrentFromFields)
        btnUpdate.setOnClickListener(v -> {
            updateCurrentFromFields();
            Toast.makeText(this, "Fiche modifiée (changements sauvegardés en quittant)", Toast.LENGTH_SHORT).show();
        });

        // Supprimer
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer")
                    .setMessage("Supprimer ce contact ?")
                    .setPositiveButton("Oui", (d, which) -> {
                        addressBook.deleteCurrent();
                        if (addressBook.getCurrent() == null) {
                            Contact c = addressBook.createEmptyContact();
                            c.setAvatarResId(avatars[0]);
                        }
                        showCurrentContact();
                    })
                    .setNegativeButton("Non", null)
                    .show();
        });

        // (On peut garder aussi le clic sur l'image pour ouvrir un dialog de choix si tu veux,
        // mais ce n'est plus obligatoire puisque tu as les flèches.)
    }

    private void showCurrentContact() {
        Contact c = addressBook.getCurrent();
        if (c == null) return;

        numField.setText(String.valueOf(c.getId()));
        nomField.setText(c.getNom());
        prenomField.setText(c.getPrenom());
        telephoneField.setText(c.getTelephone());
        adresseField.setText(c.getAdresse());
        cpField.setText(c.getCp());
        emailField.setText(c.getEmail());
        metierField.setText(c.getMetier());
        situationField.setText(c.getSituation());

        currentAvatarResId = (c.getAvatarResId() == 0) ? avatars[0] : c.getAvatarResId();

        // recalcul de l'index dans le tableau avatars[]
        avatarIndex = 0;
        for (int i = 0; i < avatars.length; i++) {
            if (avatars[i] == currentAvatarResId) {
                avatarIndex = i;
                break;
            }
        }

        imageAvatar.setImageResource(currentAvatarResId);
    }

    private void updateCurrentFromFields() {
        Contact c = addressBook.getCurrent();
        if (c == null) return;

        c.setNom(nomField.getText().toString());
        c.setPrenom(prenomField.getText().toString());
        c.setTelephone(telephoneField.getText().toString());
        c.setAdresse(adresseField.getText().toString());
        c.setCp(cpField.getText().toString());
        c.setEmail(emailField.getText().toString());
        c.setMetier(metierField.getText().toString());
        c.setSituation(situationField.getText().toString());
        c.setAvatarResId(currentAvatarResId);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        updateCurrentFromFields();
        outState.putSerializable(STATE_CONTACTS, addressBook.getContacts());
        outState.putInt(STATE_INDEX, addressBook.getCurrentIndex());
    }

    @Override
    protected void onPause() {
        super.onPause();
        updateCurrentFromFields();
        addressBook.save(this);   // sauvegarde automatique sans bouton
    }
}
