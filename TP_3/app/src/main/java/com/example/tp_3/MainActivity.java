package com.example.tp_3;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import com.example.tp_3.Contact;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText numField, nomField, prenomField, telephoneField,
            adresseField, cpField, emailField, metierField, situationField;
    private ImageView imageAvatar;
    private LinearLayout rootLayout;
    private ScrollView scrollView;

    private AddressBook addressBook = new AddressBook();
    private DBHelper dbHelper;

    private static final String STATE_INDEX = "STATE_INDEX";

    private static final int SWIPE_THRESHOLD = 40;
    private static final int SWIPE_VELOCITY_THRESHOLD = 40;

    private static final int REQ_IMAGE_CAPTURE = 1;
    private static final int REQ_CAMERA_PERMISSION = 2;

    private GestureDetector contactGestureDetector;

        private int[] iconRes = {
            R.drawable.client1,
            R.drawable.client2,
            R.drawable.client3,
            R.drawable.client4,
            R.drawable.client5,
            R.drawable.client6,
            R.drawable.client7
    };

        private String[] iconNames = {
            "client1",
            "client2",
            "client3",
            "client4",
            "client5",
            "client6",
            "client7"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        bindViews();

        ArrayList<Contact> contacts = dbHelper.getAllContacts();
        addressBook.setContacts(contacts);

        if (savedInstanceState != null) {
            int index = savedInstanceState.getInt(STATE_INDEX, 0);
            addressBook.setCurrentIndex(index);
        }

        if (addressBook.getCurrent() == null) {
            Contact c = addressBook.createEmptyContact();
            dbHelper.insertContact(c);
        }

        setupGestureDetector();
        setupListeners();
        showCurrentContact();
    }
    private void showAvatarOptionsDialog() {
        String[] options = {"Prendre une photo", "Choisir une icône"};

        new AlertDialog.Builder(this)
                .setTitle("Image du contact")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openCamera();
                    } else if (which == 1) {
                        showIconChooser();
                    }
                })
                .show();
    }

    private void showIconChooser() {
        String[] labels = {
                "Icône 1",
                "Icône 2",
                "Icône 3",
                "Icône 4",
                "Icône 5",
                "Icône 6",
                "Icône 7"
        };

        new AlertDialog.Builder(this)
                .setTitle("Choisir une icône")
                .setItems(labels, (dialog, which) -> {
                    if (which < 0 || which >= iconRes.length) return;

                    Contact c = addressBook.getCurrent();
                    if (c == null) return;

                                        String tag = "icon:" + iconNames[which];
                    c.setPhotoPath(tag);
                    dbHelper.updateContact(c);

                    imageAvatar.setImageResource(iconRes[which]);
                })
                .show();
    }

        String path = c.getPhotoPath();

        if (path != null && path.startsWith("icon:")) {
            String iconName = path.substring("icon:".length());
            int resId = getResources().getIdentifier(iconName, "drawable", getPackageName());
            if (resId != 0) {
                imageAvatar.setImageResource(resId);
            } else {
                imageAvatar.setImageResource(R.mipmap.ic_launcher_round);
            }
        } else {
            Bitmap photo = loadPhoto(path);
            if (photo != null) {
                imageAvatar.setImageBitmap(photo);
            } else {
                imageAvatar.setImageResource(R.mipmap.ic_launcher_round);
            }
        }
    }

    private void updateCurrentFromFields() {
        Contact c = addressBook.getCurrent();
        if (c == null) return;

        c.setNom(nomField.getText().toString());
        c.setPrenom(prenomField.getText().toString());
        c.setTelephone(telephoneField.getText().toString());
        c.setAdresse(adresseField.getText().toString());
        c.setCp(cpField.getText().toString());
        c.setEmail(emailField.getText().toString());
        c.setMetier(metierField.getText().toString());
        c.setSituation(situationField.getText().toString());

        if (c.getId() <= 0) {
            dbHelper.insertContact(c);
        } else {
            dbHelper.updateContact(c);
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_prefill) {
            dbHelper.insertSampleContacts();
            ArrayList<Contact> contacts = dbHelper.getAllContacts();
            addressBook.setContacts(contacts);
            showCurrentContact();
            Toast.makeText(this, "Base préremplie", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
