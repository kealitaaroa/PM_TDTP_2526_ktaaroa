package com.example.tp_2;

import android.content.Context;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;

public class AddressBook {

    private static final String FILE_NAME = "contacts.txt";

    private ArrayList<Contact> contacts = new ArrayList<>();
    private int currentIndex = -1;
    private int nextId = 1;

    // --- navigation ---
    public Contact getCurrent() {
        if (currentIndex < 0 || currentIndex >= contacts.size()) return null;
        return contacts.get(currentIndex);
    }

    public Contact first() {
        if (contacts.isEmpty()) return null;
        currentIndex = 0;
        return getCurrent();
    }

    public Contact last() {
        if (contacts.isEmpty()) return null;
        currentIndex = contacts.size() - 1;
        return getCurrent();
    }

    public Contact next() {
        if (contacts.isEmpty()) return null;
        if (currentIndex < contacts.size() - 1) currentIndex++;
        return getCurrent();
    }

    public Contact previous() {
        if (contacts.isEmpty()) return null;
        if (currentIndex > 0) currentIndex--;
        return getCurrent();
    }

    // --- CRUD ---
    public Contact createEmptyContact() {
        Contact c = new Contact(nextId++);
        contacts.add(c);
        currentIndex = contacts.size() - 1;
        return c;
    }

    public void addContact(Contact c) {
        contacts.add(c);
        currentIndex = contacts.size() - 1;
        if (c.getId() >= nextId) nextId = c.getId() + 1;
    }

    public void deleteCurrent() {
        if (currentIndex < 0 || currentIndex >= contacts.size()) return;
        contacts.remove(currentIndex);
        if (contacts.isEmpty()) {
            currentIndex = -1;
        } else if (currentIndex >= contacts.size()) {
            currentIndex = contacts.size() - 1;
        }
    }

    public ArrayList<Contact> getContacts() {
        return contacts;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public void setContacts(ArrayList<Contact> list) {
        contacts.clear();
        if (list != null) {
            contacts.addAll(list);
        }
        // recalcul du prochain id
        nextId = 1;
        for (Contact c : contacts) {
            if (c.getId() >= nextId) nextId = c.getId() + 1;
        }
        // index par défaut
        if (contacts.isEmpty()) {
            currentIndex = -1;
        } else if (currentIndex < 0 || currentIndex >= contacts.size()) {
            currentIndex = 0;
        }
    }

    public void setCurrentIndex(int index) {
        if (contacts.isEmpty()) {
            currentIndex = -1;
        } else if (index < 0 || index >= contacts.size()) {
            currentIndex = 0;
        } else {
            currentIndex = index;
        }
    }

    // --- fichier texte interne ---
    public void load(Context ctx) {
        contacts.clear();
        currentIndex = -1;
        nextId = 1;

        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(ctx.openFileInput(FILE_NAME))
            );
            String line;
            while ((line = br.readLine()) != null) {
                Contact c = Contact.fromLine(line);
                if (c != null) {
                    contacts.add(c);
                    if (c.getId() >= nextId) nextId = c.getId() + 1;
                }
            }
            br.close();
            if (!contacts.isEmpty()) currentIndex = 0;
        } catch (Exception e) {
            // pas grave si le fichier n'existe pas au premier lancement
        }
    }

    public void save(Context ctx) {
        try {
            BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(ctx.openFileOutput(FILE_NAME, Context.MODE_PRIVATE))
            );
            for (Contact c : contacts) {
                bw.write(c.toLine());
                bw.newLine();
            }
            bw.flush();
            bw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
