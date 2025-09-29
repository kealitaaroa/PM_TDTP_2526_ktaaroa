package com.example.tp_1;

public class Contact {
    private int id;
    private String nom, prenom, telephone, adresse, codePostal, email, metier, situation, image;

    public Contact(int id, String nom, String prenom, String telephone, String adresse,
                   String codePostal, String email, String metier, String situation, String image){
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.adresse = adresse;
        this.codePostal = codePostal;
        this.email = email;
        this.metier = metier;
        this.situation = situation;
        this.image = image;
    }

    }
}
