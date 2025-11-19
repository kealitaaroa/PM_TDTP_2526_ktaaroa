package com.example.tp_1;

import java.io.Serializable;

public class Contact implements Serializable {

    private int id;              // numéro auto-incrémenté
    private String nom;
    private String prenom;
    private String telephone;
    private String adresse;
    private String cp;
    private String email;
    private String metier;
    private String situation;
    private int avatarResId;     // R.drawable.clientX

    public Contact(int id) {
        this.id = id;
    }

    public Contact(int id, String nom, String prenom, String telephone, String adresse,
                   String cp, String email, String metier, String situation, int avatarResId) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.adresse = adresse;
        this.cp = cp;
        this.email = email;
        this.metier = metier;
        this.situation = situation;
        this.avatarResId = avatarResId;
    }

    // getters / setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getCp() { return cp; }
    public void setCp(String cp) { this.cp = cp; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMetier() { return metier; }
    public void setMetier(String metier) { this.metier = metier; }

    public String getSituation() { return situation; }
    public void setSituation(String situation) { this.situation = situation; }

    public int getAvatarResId() { return avatarResId; }
    public void setAvatarResId(int avatarResId) { this.avatarResId = avatarResId; }

    // --- sérialisation texte (format CSV très simple séparé par ;) ---
    public String toLine() {
        return id + ";" +
                safe(nom) + ";" +
                safe(prenom) + ";" +
                safe(telephone) + ";" +
                safe(adresse) + ";" +
                safe(cp) + ";" +
                safe(email) + ";" +
                safe(metier) + ";" +
                safe(situation) + ";" +
                avatarResId;
    }

    public static Contact fromLine(String line) {
        String[] p = line.split(";", -1);
        if (p.length < 10) return null;
        int id = Integer.parseInt(p[0]);
        int avatar = Integer.parseInt(p[9]);
        return new Contact(id, p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], avatar);
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}
