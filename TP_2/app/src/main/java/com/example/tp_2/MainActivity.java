package com.example.tp_2;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText numField, nomField, prenomField, telephoneField,
            adresseField, cpField, emailField, metierField, situationField;
    private ImageView imageAvatar;
    private LinearLayout rootLayout;
    private ScrollView scrollView;

    private AddressBook addressBook = new AddressBook();
    private int currentAvatarResId;
    private int avatarIndex = 0;

    // images dans res/drawable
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

    // thresholds pour détecter un swipe (plus sensibles)
    private static final int SWIPE_THRESHOLD = 40;
    private static final int SWIPE_VELOCITY_THRESHOLD = 40;

    private GestureDetector contactGestureDetector;
    private GestureDetector avatarGestureDetector;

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

        setupGestureDetectors();
        setupListeners();
        showCurrentContact();
    }

    private void bindViews() {
        rootLayout = findViewById(R.id.rootLayout);
        scrollView = findViewById(R.id.scrollView);
        imageAvatar = findViewById(R.id.imageAvatar);

        numField = findViewById(R.id.numField);
        nomField = findViewById(R.id.nomField);
        prenomField = findViewById(R.id.prenomField);
        telephoneField = findViewById(R.id.telephoneField);
        adresseField = findViewById(R.id.adresseField);
        cpField = findViewById(R.id.cpField);
        emailField = findViewById(R.id.emailField);
        metierField = findViewById(R.id.metierField);
        situationField = findViewById(R.id.situationField);
    }

    private void setupGestureDetectors() {
        // Swipe sur la zone générale (ScrollView) : changement de contact
        contactGestureDetector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (e1 == null || e2 == null) return false;
                        float diffX = e2.getX() - e1.getX();
                        float diffY = e2.getY() - e1.getY();

                        if (Math.abs(diffX) > Math.abs(diffY)
                                && Math.abs(diffX) > SWIPE_THRESHOLD
                                && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {

                            if (diffX < 0) {
                                // swipe gauche -> contact suivant
                                nextContact();
                            } else {
                                // swipe droite -> contact précédent
                                previousContact();
                            }
                            return true;
                        }
                        return false;
                    }
                });

        // Swipe sur l'avatar : changement d'image
        avatarGestureDetector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (e1 == null || e2 == null) return false;
                        float diffX = e2.getX() - e1.getX();
                        float diffY = e2.getY() - e1.getY();

                        if (Math.abs(diffX) > Math.abs(diffY)
                                && Math.abs(diffX) > SWIPE_THRESHOLD
                                && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {

                            if (diffX < 0) {
                                // swipe gauche -> avatar suivant
                                nextAvatar();
                            } else {
                                // swipe droite -> avatar précédent
                                previousAvatar();
                            }
                            return true;
                        }
                        return false;
                    }
                });

        // IMPORTANT : on met le listener sur le ScrollView
        scrollView.setOnTouchListener((v, event) -> {
            contactGestureDetector.onTouchEvent(event);
            // on retourne false pour laisser le ScrollView gérer le scroll vertical
            return false;
        });

        // et un listener séparé sur l'avatar
        imageAvatar.setOnTouchListener((v, event) -> {
            avatarGestureDetector.onTouchEvent(event);
            // ici on consomme l'événement pour ne pas le propager
            return true;
        });
    }

    private void setupListeners() {

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnAdd.setOnClickListener(v -> {
            updateCurrentFromFields();
            Contact c = addressBook.createEmptyContact();
            c.setAvatarResId(avatars[0]);
            showCurrentContact();
        });

        btnUpdate.setOnClickListener(v -> {
            updateCurrentFromFields();
            Toast.makeText(this, "Fiche modifiée (sauvegardée à la fermeture)", Toast.LENGTH_SHORT).show();
        });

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
    }

    // ----- Navigation contacts par swipe -----
    private void nextContact() {
        updateCurrentFromFields();
        addressBook.next();
        showCurrentContact();
    }

    private void previousContact() {
        updateCurrentFromFields();
        addressBook.previous();
        showCurrentContact();
    }

    // ----- Navigation avatars par swipe -----
    private void nextAvatar() {
        avatarIndex = (avatarIndex + 1) % avatars.length;
        currentAvatarResId = avatars[avatarIndex];
        imageAvatar.setImageResource(currentAvatarResId);

        Contact c = addressBook.getCurrent();
        if (c != null) c.setAvatarResId(currentAvatarResId);
    }

    private void previousAvatar() {
        avatarIndex = (avatarIndex - 1 + avatars.length) % avatars.length;
        currentAvatarResId = avatars[avatarIndex];
        imageAvatar.setImageResource(currentAvatarResId);

        Contact c = addressBook.getCurrent();
        if (c != null) c.setAvatarResId(currentAvatarResId);
    }

    // ----- Affichage / mise à jour -----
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

    // rotation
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
        addressBook.save(this);   // sauvegarde auto
    }
}
