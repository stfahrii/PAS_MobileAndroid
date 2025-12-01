package com.example.gamestore;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AdminTransactionsActivity extends AppCompatActivity {
    private RecyclerView rvTransactions;
    private TransactionAdapter transactionAdapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_transactions);

        dbHelper = new DatabaseHelper(this);

        initializeViews();
        loadAllTransactions();
    }

    private void initializeViews() {
        rvTransactions = findViewById(R.id.rvTransactions);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadAllTransactions() {
        // Get all users and their transactions
        List<Transaction> allTransactions = new ArrayList<>();
        List<User> users = dbHelper.getAllUsers();

        for (User user : users) {
            List<Transaction> userTransactions = dbHelper.getUserTransactions(user.getUserId());
            allTransactions.addAll(userTransactions);
        }

        if (allTransactions.isEmpty()) {
            tvEmpty.setVisibility(android.view.View.VISIBLE);
            rvTransactions.setVisibility(android.view.View.GONE);
        } else {
            tvEmpty.setVisibility(android.view.View.GONE);
            rvTransactions.setVisibility(android.view.View.VISIBLE);
            transactionAdapter = new TransactionAdapter(allTransactions, this);
            rvTransactions.setAdapter(transactionAdapter);
        }
    }
}