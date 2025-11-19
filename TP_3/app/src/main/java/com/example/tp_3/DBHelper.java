package com.example.tp_3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "carnet_contacts.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_CONTACTS = "contacts";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_CONTACTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nom TEXT," +
                "prenom TEXT," +
                "telephone TEXT," +
                "adresse TEXT," +
                "cp TEXT," +
                "email TEXT," +
                "metier TEXT," +
                "situation TEXT," +
                "photoPath TEXT" +
                ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    public long insertContact(Contact c) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nom", c.getNom());
        values.put("prenom", c.getPrenom());
        values.put("telephone", c.getTelephone());
        values.put("adresse", c.getAdresse());
        values.put("cp", c.getCp());
        values.put("email", c.getEmail());
        values.put("metier", c.getMetier());
        values.put("situation", c.getSituation());
        values.put("photoPath", c.getPhotoPath());
        long id = db.insert(TABLE_CONTACTS, null, values);
        c.setId((int) id);
        return id;
    }

    public void updateContact(Contact c) {
        if (c.getId() <= 0) return;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nom", c.getNom());
        values.put("prenom", c.getPrenom());
        values.put("telephone", c.getTelephone());
        values.put("adresse", c.getAdresse());
        values.put("cp", c.getCp());
        values.put("email", c.getEmail());
        values.put("metier", c.getMetier());
        values.put("situation", c.getSituation());
        values.put("photoPath", c.getPhotoPath());
        db.update(TABLE_CONTACTS, values, "id = ?", new String[]{String.valueOf(c.getId())});
    }

    public void deleteContact(Contact c) {
        if (c.getId() <= 0) return;
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CONTACTS, "id = ?", new String[]{String.valueOf(c.getId())});
    }

    public ArrayList<Contact> getAllContacts() {
        ArrayList<Contact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CONTACTS + " ORDER BY id", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
                String prenom = cursor.getString(cursor.getColumnIndexOrThrow("prenom"));
                String telephone = cursor.getString(cursor.getColumnIndexOrThrow("telephone"));
                String adresse = cursor.getString(cursor.getColumnIndexOrThrow("adresse"));
                String cp = cursor.getString(cursor.getColumnIndexOrThrow("cp"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String metier = cursor.getString(cursor.getColumnIndexOrThrow("metier"));
                String situation = cursor.getString(cursor.getColumnIndexOrThrow("situation"));
                String photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photoPath"));

                Contact c = new Contact(id, nom, prenom, telephone, adresse, cp, email, metier, situation, photoPath);
                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void insertSampleContacts() {
        if (!getAllContacts().isEmpty()) return;

        insertContact(new Contact(0, "Durand", "Paul", "0600000001",
                "10 rue des Fleurs", "75001", "paul.durand@example.com",
                "Ingénieur", "Célibataire", null));

        insertContact(new Contact(0, "Martin", "Julie", "0600000002",
                "5 avenue de la Plage", "64000", "julie.martin@example.com",
                "Professeure", "Mariée", null));

        insertContact(new Contact(0, "Tahiti", "Mana", "870000000",
                "Papeete", "98714", "mana.tahiti@example.com",
                "Étudiant", "En couple", null));
    }
}
