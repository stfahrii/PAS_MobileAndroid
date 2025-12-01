package com.example.gamestore;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    private TextView tvUsername, tvEmail, tvRole, tvBalance;
    private EditText etTopUpAmount;
    private Button btnTopUp;
    private SessionManager session;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        initializeViews();
        loadUserData();
    }

    private void initializeViews() {
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvRole = findViewById(R.id.tvRole);
        tvBalance = findViewById(R.id.tvBalance);
        etTopUpAmount = findViewById(R.id.etTopUpAmount);
        btnTopUp = findViewById(R.id.btnTopUp);

        btnTopUp.setOnClickListener(v -> topUpBalance());
    }

    private void loadUserData() {
        User user = session.getCurrentUser();
        if (user != null) {
            tvUsername.setText("Username: " + user.getUsername());
            tvEmail.setText("Email: " + user.getEmail());
            tvRole.setText("Role: " + user.getRole());

            double balance = dbHelper.getUserBalance(user.getUserId());
            tvBalance.setText("Balance: Rp " + String.format("%,.0f", balance));
            session.updateBalance(balance);
        }
    }

    private void topUpBalance() {
        String amountStr = etTopUpAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(this, "Amount must be positive", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = session.getCurrentUser();
            if (user != null) {
                dbHelper.updateUserBalance(user.getUserId(), amount);
                Toast.makeText(this, "Top up successful!", Toast.LENGTH_SHORT).show();
                etTopUpAmount.setText("");
                loadUserData();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid amount", Toast.LENGTH_SHORT).show();
        }
    }
}