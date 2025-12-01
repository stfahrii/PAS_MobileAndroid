package com.example.gamestore;

public class Game {
    private int gameId;
    private String title;
    private String description;
    private double price;
    private String developer;
    private String genre;
    private String image;

    public Game(int gameId, String title, String description, double price, String developer, String genre, String image) {
        this.gameId = gameId;
        this.title = title;
        this.description = description;
        this.price = price;
        this.developer = developer;
        this.genre = genre;
        this.image = image;
    }

    // Getters
    public int getGameId() { return gameId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getDeveloper() { return developer; }
    public String getGenre() { return genre; }
    public String getImage() { return image; }

    // Setters
    public void setGameId(int gameId) { this.gameId = gameId; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(double price) { this.price = price; }
    public void setDeveloper(String developer) { this.developer = developer; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setImage(String image) { this.image = image; }
}
