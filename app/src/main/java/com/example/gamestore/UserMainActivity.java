package com.example.gamestore;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserMainActivity extends AppCompatActivity {
    private RecyclerView rvGames;
    private GameAdapter gameAdapter;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private TextView tvWelcome, tvBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_main);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        initializeViews();
        loadUserData();
        loadGames();
    }

    private void initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvBalance = findViewById(R.id.tvBalance);
        rvGames = findViewById(R.id.rvGames);

        rvGames.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadUserData() {
        User user = session.getCurrentUser();
        if (user != null) {
            tvWelcome.setText("Welcome, " + user.getUsername());
            double balance = dbHelper.getUserBalance(user.getUserId());
            tvBalance.setText("Balance: Rp " + String.format("%,.0f", balance));
            session.updateBalance(balance);
        }
    }

    private void loadGames() {
        List<Game> gameList = dbHelper.getAllGames();
        gameAdapter = new GameAdapter(gameList, this, true);
        rvGames.setAdapter(gameAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.user_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_library) {
            Intent intent = new Intent(this, UserLibraryActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_transactions) {
            Intent intent = new Intent(this, UserTransactionsActivity.class);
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
        loadUserData();
        if (gameAdapter != null) {
            List<Game> gameList = dbHelper.getAllGames();
            gameAdapter.updateData(gameList);
        }
    }
}