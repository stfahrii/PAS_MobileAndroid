package com.example.gamestore;

public class User {
    private int userId;
    private String username;
    private String email;
    private String role;
    private double balance;

    public User(int userId, String username, String email, String role, double balance) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
        this.balance = balance;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
}