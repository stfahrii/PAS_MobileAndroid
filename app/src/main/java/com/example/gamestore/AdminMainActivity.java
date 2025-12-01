package com.example.gamestore;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminMainActivity extends AppCompatActivity {
    private RecyclerView rvGames;
    private GameAdapter gameAdapter;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private Button btnAddGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        initializeViews();
        loadGames();
    }

    private void initializeViews() {
        rvGames = findViewById(R.id.rvGames);
        btnAddGame = findViewById(R.id.btnAddGame);

        rvGames.setLayoutManager(new LinearLayoutManager(this));

        btnAddGame.setOnClickListener(v -> {
            Intent intent = new Intent(AdminMainActivity.this, AddGameActivity.class);
            startActivity(intent);
        });
    }

    private void loadGames() {
        List<Game> gameList = dbHelper.getAllGames();
        gameAdapter = new GameAdapter(gameList, this, false);
        rvGames.setAdapter(gameAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_transactions) {
            Intent intent = new Intent(this, AdminTransactionsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_logout) {
            session.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGames();
    }
}