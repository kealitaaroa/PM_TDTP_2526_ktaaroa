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

