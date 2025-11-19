package com.example.tp_3;

import java.util.ArrayList;

public class AddressBook {

    private ArrayList<Contact> contacts = new ArrayList<>();
    private int currentIndex = -1;
    private int nextId = 1;

    public Contact getCurrent() {
        if (currentIndex < 0 || currentIndex >= contacts.size()) return null;
        return contacts.get(currentIndex);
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

    public Contact createEmptyContact() {
        Contact c = new Contact(0);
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
        if (list != null) contacts.addAll(list);

        nextId = 1;
        for (Contact c : contacts) {
            if (c.getId() >= nextId) nextId = c.getId() + 1;
        }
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
}
