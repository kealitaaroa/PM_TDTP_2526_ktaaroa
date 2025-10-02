package com.example.tp_1;

import java.io.File;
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

    public void ajouter(Contact c) {
        contacts.add(c);
        nextId = Math.max(nextId, c.getId() + 1);
    }

    public void nouveauxContact(){
        Contact c = new Contact(nextId++,"","","","","","","","","Client1.png");
        contacts.add(c);
        index = contacts.size() - 1;
    }

    public void supprimerContact(){
        if(!contacts.isEmpty()){
            contacts.remove(index);
            if(index >= contacts.size()){
                index = contacts.size() - 1;
            }
        }
    }

    public Contact courant(){
        if(contacts.isEmpty()) {
            return null;
        }
        return contacts.get(index);
    }

    public void modifier(Contact nouveau){
        if(!contacts.isEmpty()){
            contacts.set(index,nouveau);
        }
    }

    public void suivant(){
        if(index < contacts.size()-1){
            index++;
        }
    }

    public void precedent(){
        if(index > 0){
            index--;
        }
    }
}
