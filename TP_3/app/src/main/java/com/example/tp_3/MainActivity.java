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

    private void bindViews() {
        rootLayout = findViewById(R.id.rootLayout);
        scrollView = findViewById(R.id.scrollView);
        imageAvatar = findViewById(R.id.imageAvatar);

        numField = findViewById(R.id.numField);
        nomField = findViewById(R.id.nomField);
        prenomField = findViewById(R.id.prenomField);
        telephoneField = findViewById(R.id.telephoneField);
        adresseField = findViewById(R.id.adresseField);
        cpField = findViewById(R.id.cpField);
        emailField = findViewById(R.id.emailField);
        metierField = findViewById(R.id.metierField);
        situationField = findViewById(R.id.situationField);
    }

    private void setupGestureDetector() {
        contactGestureDetector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (e1 == null || e2 == null) return false;
                        float diffX = e2.getX() - e1.getX();
                        float diffY = e2.getY() - e1.getY();

                        if (Math.abs(diffX) > Math.abs(diffY)
                                && Math.abs(diffX) > SWIPE_THRESHOLD
                                && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {

                            if (diffX < 0) {
                                nextContact();
                            } else {
                                previousContact();
                            }
                            return true;
                        }
                        return false;
                    }
                });

        scrollView.setOnTouchListener((v, event) -> {
            contactGestureDetector.onTouchEvent(event);
            return false;
        });
    }

    private void setupListeners() {

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnAdd.setOnClickListener(v -> {
            updateCurrentFromFields();
            Contact c = addressBook.createEmptyContact();
            dbHelper.insertContact(c);
            showCurrentContact();
        });

        btnUpdate.setOnClickListener(v -> {
            updateCurrentFromFields();
            Toast.makeText(this, "Fiche mise à jour", Toast.LENGTH_SHORT).show();
        });

        btnDelete.setOnClickListener(v -> {
            Contact current = addressBook.getCurrent();
            if (current == null) return;

            new AlertDialog.Builder(this)
                    .setTitle("Supprimer")
                    .setMessage("Supprimer ce contact ?")
                    .setPositiveButton("Oui", (d, which) -> {
                        dbHelper.deleteContact(current);
                        addressBook.deleteCurrent();
                        if (addressBook.getCurrent() == null) {
                            Contact c2 = addressBook.createEmptyContact();
                            dbHelper.insertContact(c2);
                        }
                        showCurrentContact();
                    })
                    .setNegativeButton("Non", null)
                    .show();
        });

                imageAvatar.setOnClickListener(v -> showAvatarOptionsDialog());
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

    
    private void openCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA_PERMISSION);
            return;
        }

        Intent takePictureIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQ_IMAGE_CAPTURE);
        } else {
            Toast.makeText(this, "Aucune application caméra trouvée", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) (extras != null ? extras.get("data") : null);
            if (imageBitmap != null) {
                savePhotoForCurrentContact(imageBitmap);
            }
        }
    }

    private void savePhotoForCurrentContact(Bitmap bitmap) {
        Contact c = addressBook.getCurrent();
        if (c == null) return;

        String fileName = "contact_" + c.getId() + ".png";

        try {
            FileOutputStream fos = openFileOutput(fileName, MODE_PRIVATE);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();

                        c.setPhotoPath(fileName);
            dbHelper.updateContact(c);

            imageAvatar.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur en sauvegardant la photo", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap loadPhoto(String fileName) {
        if (fileName == null || fileName.isEmpty()) return null;
        try {
            FileInputStream fis = openFileInput(fileName);
            Bitmap b = BitmapFactory.decodeStream(fis);
            fis.close();
            return b;
        } catch (Exception e) {
            return null;
        }
    }

    
    private void nextContact() {
        updateCurrentFromFields();
        addressBook.next();
        showCurrentContact();
    }

    private void previousContact() {
        updateCurrentFromFields();
        addressBook.previous();
        showCurrentContact();
    }

    
    private void showCurrentContact() {
        Contact c = addressBook.getCurrent();
        if (c == null) return;

        numField.setText(String.valueOf(c.getId()));
        nomField.setText(c.getNom());
        prenomField.setText(c.getPrenom());
        telephoneField.setText(c.getTelephone());
        adresseField.setText(c.getAdresse());
        cpField.setText(c.getCp());
        emailField.setText(c.getEmail());
        metierField.setText(c.getMetier());
        situationField.setText(c.getSituation());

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
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        updateCurrentFromFields();
        outState.putInt(STATE_INDEX, addressBook.getCurrentIndex());
    }

    @Override
    protected void onPause() {
        super.onPause();
        updateCurrentFromFields();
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
