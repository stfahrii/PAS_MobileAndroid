package com.example.gamestore;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "GameStore.db";
    private static final int DATABASE_VERSION = 1;

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_ROLE = "role";
    private static final String COLUMN_BALANCE = "balance";

    // Table Games
    private static final String TABLE_GAMES = "games";
    private static final String COLUMN_GAME_ID = "game_id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_DEVELOPER = "developer";
    private static final String COLUMN_GENRE = "genre";
    private static final String COLUMN_IMAGE = "image";
    private static final String COLUMN_IS_ACTIVE = "is_active";

    // Table Transactions
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String COLUMN_TRANSACTION_ID = "transaction_id";
    private static final String COLUMN_TRANSACTION_USER_ID = "user_id";
    private static final String COLUMN_TRANSACTION_GAME_ID = "game_id";
    private static final String COLUMN_TRANSACTION_CODE = "transaction_code";
    private static final String COLUMN_AMOUNT = "amount";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_TRANSACTION_DATE = "transaction_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT,"
                + COLUMN_EMAIL + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_ROLE + " TEXT,"
                + COLUMN_BALANCE + " REAL DEFAULT 0"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create games table
        String CREATE_GAMES_TABLE = "CREATE TABLE " + TABLE_GAMES + "("
                + COLUMN_GAME_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT,"
                + COLUMN_DESCRIPTION + " TEXT,"
                + COLUMN_PRICE + " REAL,"
                + COLUMN_DEVELOPER + " TEXT,"
                + COLUMN_GENRE + " TEXT,"
                + COLUMN_IMAGE + " TEXT,"
                + COLUMN_IS_ACTIVE + " INTEGER DEFAULT 1"
                + ")";
        db.execSQL(CREATE_GAMES_TABLE);

        // Create transactions table
        String CREATE_TRANSACTIONS_TABLE = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
                + COLUMN_TRANSACTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TRANSACTION_USER_ID + " INTEGER,"
                + COLUMN_TRANSACTION_GAME_ID + " INTEGER,"
                + COLUMN_TRANSACTION_CODE + " TEXT,"
                + COLUMN_AMOUNT + " REAL,"
                + COLUMN_STATUS + " TEXT,"
                + COLUMN_TRANSACTION_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + "FOREIGN KEY(" + COLUMN_TRANSACTION_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "),"
                + "FOREIGN KEY(" + COLUMN_TRANSACTION_GAME_ID + ") REFERENCES " + TABLE_GAMES + "(" + COLUMN_GAME_ID + ")"
                + ")";
        db.execSQL(CREATE_TRANSACTIONS_TABLE);

        // Insert default admin and user
        insertDefaultUsers(db);
        insertDefaultGames(db);
    }

    private void insertDefaultUsers(SQLiteDatabase db) {
        // Insert admin user
        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_USERNAME, "Admin");
        adminValues.put(COLUMN_EMAIL, "admin@gamestore.com");
        adminValues.put(COLUMN_PASSWORD, "admin123");
        adminValues.put(COLUMN_ROLE, "admin");
        adminValues.put(COLUMN_BALANCE, 1000000);
        db.insert(TABLE_USERS, null, adminValues);

        // Insert regular user
        ContentValues userValues = new ContentValues();
        userValues.put(COLUMN_USERNAME, "User Test");
        userValues.put(COLUMN_EMAIL, "user@gamestore.com");
        userValues.put(COLUMN_PASSWORD, "user123");
        userValues.put(COLUMN_ROLE, "user");
        userValues.put(COLUMN_BALANCE, 500000);
        db.insert(TABLE_USERS, null, userValues);
    }

    private void insertDefaultGames(SQLiteDatabase db) {
        String[] games = {
                "INSERT INTO " + TABLE_GAMES + " VALUES(1, 'Cyberpunk 2077', 'Open-world RPG set in Night City', 299000, 'CD Projekt Red', 'RPG', 'cyberpunk', 1)",
                "INSERT INTO " + TABLE_GAMES + " VALUES(2, 'The Witcher 3', 'Fantasy RPG with rich storytelling', 199000, 'CD Projekt Red', 'RPG', 'witcher', 1)",
                "INSERT INTO " + TABLE_GAMES + " VALUES(3, 'Counter-Strike 2', 'Competitive FPS game', 0, 'Valve', 'FPS', 'cs2', 1)",
                "INSERT INTO " + TABLE_GAMES + " VALUES(4, 'Dota 2', 'Multiplayer online battle arena', 0, 'Valve', 'MOBA', 'dota2', 1)",
                "INSERT INTO " + TABLE_GAMES + " VALUES(5, 'Grand Theft Auto V', 'Action-adventure in Los Santos', 249000, 'Rockstar Games', 'Action', 'gta5', 1)"
        };

        for (String game : games) {
            db.execSQL(game);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GAMES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    // User methods
    public boolean addUser(String username, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ROLE, role);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_EMAIL + " = ?" + " AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public User getUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID, COLUMN_USERNAME, COLUMN_EMAIL, COLUMN_ROLE, COLUMN_BALANCE};
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getDouble(4)
            );
        }
        cursor.close();
        return user;
    }

    // Game methods
    public List<Game> getAllGames() {
        List<Game> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_GAMES + " WHERE " + COLUMN_IS_ACTIVE + " = 1";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Game game = new Game(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                gameList.add(game);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return gameList;
    }

    public boolean addGame(String title, String description, double price, String developer, String genre, String image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_DEVELOPER, developer);
        values.put(COLUMN_GENRE, genre);
        values.put(COLUMN_IMAGE, image);

        long result = db.insert(TABLE_GAMES, null, values);
        return result != -1;
    }

    public boolean updateGame(int gameId, String title, String description, double price, String developer, String genre, String image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_DEVELOPER, developer);
        values.put(COLUMN_GENRE, genre);
        if (image != null && !image.isEmpty()) {
            values.put(COLUMN_IMAGE, image);
        }

        int result = db.update(TABLE_GAMES, values, COLUMN_GAME_ID + " = ?", new String[]{String.valueOf(gameId)});
        return result > 0;
    }

    public boolean deleteGame(int gameId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_GAMES, COLUMN_GAME_ID + " = ?", new String[]{String.valueOf(gameId)});
        return result > 0;
    }

    public Game getGameById(int gameId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_GAMES + " WHERE " + COLUMN_GAME_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(gameId)});

        Game game = null;
        if (cursor.moveToFirst()) {
            game = new Game(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
            );
        }
        cursor.close();
        return game;
    }

    // Transaction methods
    public boolean addTransaction(int userId, int gameId, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        String transactionCode = "TRX" + System.currentTimeMillis();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANSACTION_USER_ID, userId);
        values.put(COLUMN_TRANSACTION_GAME_ID, gameId);
        values.put(COLUMN_TRANSACTION_CODE, transactionCode);
        values.put(COLUMN_AMOUNT, amount);
        values.put(COLUMN_STATUS, "success");

        long result = db.insert(TABLE_TRANSACTIONS, null, values);

        // Update user balance
        if (result != -1) {
            updateUserBalance(userId, -amount);
            return true;
        }
        return false;
    }

    public List<Transaction> getUserTransactions(int userId) {
        List<Transaction> transactionList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT t.*, g." + COLUMN_TITLE + " as game_title FROM " + TABLE_TRANSACTIONS + " t " +
                "JOIN " + TABLE_GAMES + " g ON t." + COLUMN_TRANSACTION_GAME_ID + " = g." + COLUMN_GAME_ID + " " +
                "WHERE t." + COLUMN_TRANSACTION_USER_ID + " = ? ORDER BY t." + COLUMN_TRANSACTION_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Transaction transaction = new Transaction(
                        cursor.getInt(0), // transaction_id
                        cursor.getInt(1), // user_id
                        cursor.getInt(2), // game_id
                        cursor.getString(3), // transaction_code
                        cursor.getDouble(4), // amount
                        cursor.getString(5), // status
                        cursor.getString(6), // transaction_date
                        cursor.getString(7) // game_title
                );
                transactionList.add(transaction);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return transactionList;
    }

    public boolean updateUserBalance(int userId, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "UPDATE " + TABLE_USERS + " SET " + COLUMN_BALANCE + " = " + COLUMN_BALANCE + " + ? WHERE " + COLUMN_USER_ID + " = ?";
        db.execSQL(query, new Object[]{amount, userId});
        return true;
    }

    public double getUserBalance(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_BALANCE + " FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        double balance = 0;
        if (cursor.moveToFirst()) {
            balance = cursor.getDouble(0);
        }
        cursor.close();
        return balance;
    }

    // Get all users for admin
    public List<User> getAllUsers() {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS;
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                User user = new User(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(4),
                        cursor.getDouble(5)
                );
                userList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return userList;
    }

    // Helper method for default image
    public String getDefaultImage() {
        return "game_default";
    }
}