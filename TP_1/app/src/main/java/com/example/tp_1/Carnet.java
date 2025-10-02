package com.example.tp_1;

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

    public void sauvegarder(){
        try (PrintWriter pw = new PrintWriter(new FileWriter(fichier))) {
            for (Contact c : contacts) {
                pw.println(c);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void charger(){
        if (!fichier.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] t = line.split(";");
                if (t.length == 10) {
                    contacts.add(new Contact(
                            Integer.parseInt(t[0]), t[1], t[2], t[3], t[4],
                            t[5], t[6], t[7], t[8], t[9]
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getIndex(){
        return index + 1;
    }

    public int getTotal(){
        return contacts.size();
    }
}
