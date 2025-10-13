package com.example.tp_2;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.GestureDetector;
import android.view.MotionEvent;


public class ContactFragment extends Fragment {

    private Contact contact;
    private ImageView imgContact;
    private int currentImageIndex = 0;

    // Liste des images disponibles dans drawable
    private final int[] imagesDisponibles = {
            R.drawable.client1,
            R.drawable.client2,
            R.drawable.client3,
            R.drawable.client4
    };

    public ContactFragment(Contact contact) {
        this.contact = contact;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contact, container, false);
        imgContact = view.findViewById(R.id.imageContact);


        imgContact = view.findViewById(R.id.imageContact);
        Button btnPrev = view.findViewById(R.id.btnPrevImage);
        Button btnNext = view.findViewById(R.id.btnNextImage);

        // Trouve la position initiale de l’image
        for (int i = 0; i < imagesDisponibles.length; i++) {
            if (imagesDisponibles[i] == contact.getImage()) {
                currentImageIndex = i;
                break;
            }
        }

        imgContact.setImageResource(imagesDisponibles[currentImageIndex]);

        btnPrev.setOnClickListener(v -> {
            currentImageIndex = (currentImageIndex - 1 + imagesDisponibles.length) % imagesDisponibles.length;
            imgContact.setImageResource(imagesDisponibles[currentImageIndex]);
            contact.setImage(imagesDisponibles[currentImageIndex]);
        });

        btnNext.setOnClickListener(v -> {
            currentImageIndex = (currentImageIndex + 1) % imagesDisponibles.length;
            imgContact.setImageResource(imagesDisponibles[currentImageIndex]);
            contact.setImage(imagesDisponibles[currentImageIndex]);
        });

        // Remplir les champs
        ((EditText) view.findViewById(R.id.nomField)).setText(contact.getNom());
        ((EditText) view.findViewById(R.id.prenomField)).setText(contact.getPrenom());
        ((EditText) view.findViewById(R.id.telephoneField)).setText(contact.getTelephone());
        ((EditText) view.findViewById(R.id.adresseField)).setText(contact.getAdresse());
        ((EditText) view.findViewById(R.id.cpField)).setText(contact.getCodePostal());
        ((EditText) view.findViewById(R.id.emailField)).setText(contact.getEmail());
        ((EditText) view.findViewById(R.id.metierField)).setText(contact.getMetier());
        ((EditText) view.findViewById(R.id.situationField)).setText(contact.getSituation());

        return view;
    }

    private void ajouterChamp(LinearLayout parent, String label, String valeur) {
        EditText champ = new EditText(getContext());
        champ.setText(label + " : " + valeur);
        champ.setEnabled(false);
        parent.addView(champ);
    }
}
