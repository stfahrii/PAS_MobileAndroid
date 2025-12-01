package com.example.gamestore;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserTransactionsActivity extends AppCompatActivity {
    private RecyclerView rvTransactions;
    private TransactionAdapter transactionAdapter;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_transactions);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        initializeViews();
        loadTransactions();
    }

    private void initializeViews() {
        rvTransactions = findViewById(R.id.rvTransactions);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadTransactions() {
        User user = session.getCurrentUser();
        if (user != null) {
            List<Transaction> transactions = dbHelper.getUserTransactions(user.getUserId());

            if (transactions.isEmpty()) {
                tvEmpty.setVisibility(android.view.View.VISIBLE);
                rvTransactions.setVisibility(android.view.View.GONE);
            } else {
                tvEmpty.setVisibility(android.view.View.GONE);
                rvTransactions.setVisibility(android.view.View.VISIBLE);
                transactionAdapter = new TransactionAdapter(transactions, this);
                rvTransactions.setAdapter(transactionAdapter);
            }
        }
    }
}