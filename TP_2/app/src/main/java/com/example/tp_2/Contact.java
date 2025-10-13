package com.example.tp_2;

public class Contact {
    private int id;
    private String nom, prenom, telephone, adresse, codePostal, email, metier, situation;
    private int imageId;

    public Contact(int id, String nom, String prenom, String telephone, String adresse,
                   String codePostal, String email, String metier, String situation, int imageId){
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.adresse = adresse;
        this.codePostal = codePostal;
        this.email = email;
        this.metier = metier;
        this.situation = situation;
        this.imageId = imageId;
    }

    public int getId() {return id;}
    public String getNom() {return nom;}
    public String getPrenom() {return prenom;}
    public String getTelephone() {return telephone;}
    public String getAdresse() {return adresse;}
    public String getCodePostal() {return codePostal;}
    public String getEmail() {return email;}
    public String getMetier() {return metier;}
    public String getSituation() {return situation;}
    public int getImage() {return imageId;}

    public void setNom(String nom) {this.nom = nom;}
    public void setPrenom(String prenom) {this.prenom = prenom;}
    public void setAdresse(String adresse) {this.adresse = adresse;}
    public void setCodePostal(String codePostal) {this.codePostal = codePostal;}
    public void setEmail(String email) {this.email = email;}
    public void setMetier(String metier) {this.metier = metier;}
    public void setSituation(String situation) {this.situation = situation;}
    public void setImage(int image) {this.imageId = image;}

    @Override
    public String toString(){
        return id + ";" + nom + ";" + prenom + ";" + telephone + ";" + adresse + ";" + codePostal +
                ";" + email + ";" + metier + ";" + situation + ";" + imageId;
    }

}
