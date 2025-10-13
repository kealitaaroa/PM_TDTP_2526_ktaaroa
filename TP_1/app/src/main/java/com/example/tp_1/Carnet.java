package com.example.tp_1;

import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Carnet {

    private List<Contact> contacts = new ArrayList<>();
    private int index = 0;
    private int nextId = 1;
    private File fichier;

    public Carnet(String chemin) {
        fichier = new File(chemin);
        charger();
    }

    // --- Ajouter un contact ---
    public void ajouter(Contact c) {
        contacts.add(c);
        nextId = Math.max(nextId, c.getId() + 1);
        sauvegarder();
    }

    // --- Créer un nouveau contact vide ---
    public void nouveauxContact() {
        Contact c = new Contact(
                nextId++,
                "", "", "", "", "", "", "", "",
                R.drawable.client1
        );
        contacts.add(c);
        index = contacts.size() - 1;
        sauvegarder();
    }

    // --- Supprimer le contact courant ---
    public void supprimerContact() {
        if (!contacts.isEmpty()) {
            contacts.remove(index);
            if (index >= contacts.size()) {
                index = contacts.size() - 1;
            }
            sauvegarder();
        }
    }

    // --- Récupérer le contact courant ---
    public Contact courant() {
        if (contacts.isEmpty()) {
            return null;
        }
        return contacts.get(index);
    }

    // --- Modifier le contact courant ---
    public void modifier(Contact nouveau) {
        if (!contacts.isEmpty()) {
            contacts.set(index, nouveau);
            sauvegarder();
        }
    }

    // --- Aller au contact suivant ---
    public void suivant() {
        if (index < contacts.size() - 1) {
            index++;
        }
    }

    // --- Aller au contact précédent ---
    public void precedent() {
        if (index > 0) {
            index--;
        }
    }

    // --- Sauvegarder les contacts dans le fichier ---
    public void sauvegarder() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fichier))) {
            for (Contact c : contacts) {
                pw.println(c.getId() + ";" +
                        c.getNom() + ";" +
                        c.getPrenom() + ";" +
                        c.getTelephone() + ";" +
                        c.getAdresse() + ";" +
                        c.getCodePostal() + ";" +
                        c.getEmail() + ";" +
                        c.getMetier() + ";" +
                        c.getSituation() + ";" +
                        c.getImage());
            }
        } catch (IOException e) {
            Log.e("Carnet", "Erreur de sauvegarde : " + e.getMessage());
        }
    }

    // --- Charger les contacts depuis le fichier ---
    public void charger() {
        contacts.clear();
        if (!fichier.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] t = line.split(";");
                if (t.length == 10) {
                    int imageResId;

                    try {
                        // Nouvelle version (image stockée en int)
                        imageResId = Integer.parseInt(t[9]);
                    } catch (NumberFormatException e) {
                        // Ancienne version (image sous forme de texte)
                        String nomImage = t[9].replace(".png", "").toLowerCase();
                        imageResId = getImageResourceId(nomImage);
                    }

                    contacts.add(new Contact(
                            Integer.parseInt(t[0]),
                            t[1], t[2], t[3], t[4],
                            t[5], t[6], t[7], t[8],
                            imageResId
                    ));
                }
            }

            if (!contacts.isEmpty()) {
                // Calcul du prochain ID libre
                nextId = contacts.get(contacts.size() - 1).getId() + 1;
            }

        } catch (IOException e) {
            Log.e("Carnet", "Erreur de chargement : " + e.getMessage());
        }
    }

    // --- Convertir un nom d'image texte vers un R.drawable ---
    private int getImageResourceId(String nomImage) {
        switch (nomImage) {
            case "client2": return R.drawable.client2;
            case "client3": return R.drawable.client3;
            case "client4": return R.drawable.client4;
            case "client5": return R.drawable.client5;
            case "client6": return R.drawable.client6;
            case "client7": return R.drawable.client7;
            default: return R.drawable.client1;
        }
    }

    // --- Infos de navigation ---
    public int getIndex() {
        return index + 1;
    }

    public int getTotal() {
        return contacts.size();
    }
}
