package com.example.gamestore;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class UserLibraryActivity extends AppCompatActivity {
    private RecyclerView rvLibrary;
    private LibraryAdapter libraryAdapter;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_library);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        initializeViews();
        loadLibrary();
    }

    private void initializeViews() {
        rvLibrary = findViewById(R.id.rvLibrary);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvLibrary.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadLibrary() {
        User user = session.getCurrentUser();
        if (user != null) {
            List<Transaction> transactions = dbHelper.getUserTransactions(user.getUserId());
            List<Game> libraryGames = new ArrayList<>();

            for (Transaction transaction : transactions) {
                Game game = dbHelper.getGameById(transaction.getGameId());
                if (game != null) {
                    libraryGames.add(game);
                }
            }

            if (libraryGames.isEmpty()) {
                tvEmpty.setVisibility(android.view.View.VISIBLE);
                rvLibrary.setVisibility(android.view.View.GONE);
            } else {
                tvEmpty.setVisibility(android.view.View.GONE);
                rvLibrary.setVisibility(android.view.View.VISIBLE);
                libraryAdapter = new LibraryAdapter(libraryGames, this);
                rvLibrary.setAdapter(libraryAdapter);
            }
        }
    }
}