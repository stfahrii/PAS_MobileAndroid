package com.example.gamestore;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class EditGameActivity extends AppCompatActivity {
    private EditText etTitle, etDescription, etPrice, etDeveloper, etGenre;
    private Button btnUpdateGame, btnSelectImage;
    private ImageView ivGameImage;
    private DatabaseHelper dbHelper;
    private int gameId;
    private byte[] imageBytes;
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_game);

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        loadGameData();   // ← STEP 13 bekerja di sini
    }

    private void initializeViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etDeveloper = findViewById(R.id.etDeveloper);
        etGenre = findViewById(R.id.etGenre);
        btnUpdateGame = findViewById(R.id.btnUpdateGame);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        ivGameImage = findViewById(R.id.ivGameImage);

        btnUpdateGame.setOnClickListener(v -> updateGame());
        btnSelectImage.setOnClickListener(v -> selectImage());
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                ivGameImage.setImageBitmap(bitmap);

                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                imageBytes = stream.toByteArray();

            } catch (FileNotFoundException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ---------------------------------------------------------
    //              🔵 STEP 13 — UPDATE LOAD DATA
    // ---------------------------------------------------------
    private void loadGameData() {
        gameId = getIntent().getIntExtra("game_id", 0);
        etTitle.setText(getIntent().getStringExtra("title"));
        etDescription.setText(getIntent().getStringExtra("description"));
        etPrice.setText(String.valueOf(getIntent().getDoubleExtra("price", 0)));
        etDeveloper.setText(getIntent().getStringExtra("developer"));
        etGenre.setText(getIntent().getStringExtra("genre"));

        // Load game image (string from Game model)
        String imageName = getIntent().getStringExtra("image");
        int imageResource = getImageResource(imageName);
        ivGameImage.setImageResource(imageResource);
    }

    // ---------------------------------------------------------
    //        Helper untuk mencocokkan nama ke drawable
    // ---------------------------------------------------------
    private int getImageResource(String imageName) {
        if (imageName == null || imageName.isEmpty()) {
            return R.drawable.game_default;
        }

        switch (imageName) {
            case "cyberpunk":
                return R.drawable.game_cyberpunk;
            case "witcher":
                return R.drawable.game_witcher;
            case "cs2":
                return R.drawable.game_cs2;
            case "dota2":
                return R.drawable.game_dota2;
            case "gta5":
                return R.drawable.game_gta5;
            default:
                return R.drawable.game_default;
        }
    }

    private void updateGame() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String developer = etDeveloper.getText().toString().trim();
        String genre = etGenre.getText().toString().trim();

        // Generate name baru untuk gambar hasil upload
        String imageName = "game_updated_" + System.currentTimeMillis();

        if (title.isEmpty() || description.isEmpty() || priceStr.isEmpty() || developer.isEmpty() || genre.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);

            if (dbHelper.updateGame(gameId, title, description, price, developer, genre, imageName)) {
                Toast.makeText(this, "Game updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update game!", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid price", Toast.LENGTH_SHORT).show();
        }
    }
}
