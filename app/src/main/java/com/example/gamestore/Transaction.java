package com.example.gamestore;

public class Transaction {
    private int transactionId;
    private int userId;
    private int gameId;
    private String transactionCode;
    private double amount;
    private String status;
    private String transactionDate;
    private String gameTitle;

    public Transaction(int transactionId, int userId, int gameId, String transactionCode,
                       double amount, String status, String transactionDate, String gameTitle) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.gameId = gameId;
        this.transactionCode = transactionCode;
        this.amount = amount;
        this.status = status;
        this.transactionDate = transactionDate;
        this.gameTitle = gameTitle;
    }

    // Getters
    public int getTransactionId() { return transactionId; }
    public int getUserId() { return userId; }
    public int getGameId() { return gameId; }
    public String getTransactionCode() { return transactionCode; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getTransactionDate() { return transactionDate; }
    public String getGameTitle() { return gameTitle; }
}