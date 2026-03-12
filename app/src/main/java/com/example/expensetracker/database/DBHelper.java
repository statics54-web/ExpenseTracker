package com.example.expensetracker.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ExpenseTracker.db";
    private static final int DATABASE_VERSION = 1;

    private static DBHelper instance;

    // ========== USER TABLE ==========
    public static final String TABLE_USERS = "users";
    public static final String USER_ID = "id";
    public static final String USERNAME = "username";
    public static final String PASSWORD = "password";

    // ========== EXPENSE TABLE ==========
    public static final String TABLE_EXPENSES = "expenses";
    public static final String EXPENSE_ID = "id";
    public static final String TITLE = "title";
    public static final String AMOUNT = "amount";
    public static final String CATEGORY = "category";
    public static final String DATE = "date";
    public static final String EXP_USER_ID = "user_id";

    // ================= SINGLETON =================
    public static synchronized DBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DBHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createUserTable = "CREATE TABLE " + TABLE_USERS + "("
                + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + USERNAME + " TEXT UNIQUE,"
                + PASSWORD + " TEXT"
                + ")";

        String createExpenseTable = "CREATE TABLE " + TABLE_EXPENSES + "("
                + EXPENSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + TITLE + " TEXT,"
                + AMOUNT + " REAL,"
                + CATEGORY + " TEXT,"
                + DATE + " TEXT,"
                + EXP_USER_ID + " INTEGER,"
                + "FOREIGN KEY(" + EXP_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE"
                + ")";

        db.execSQL(createUserTable);
        db.execSQL(createExpenseTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ================= USER METHODS =================

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(USERNAME, username);
        values.put(PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + USERNAME + "=? AND " + PASSWORD + "=?",
                new String[]{username, password}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public int getUserId(String username) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + USER_ID + " FROM " + TABLE_USERS +
                        " WHERE " + USERNAME + "=?",
                new String[]{username}
        );

        int id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }

        cursor.close();
        return id;
    }

    // ================= EXPENSE METHODS =================

    public boolean addExpense(String title,
                              double amount,
                              String category,
                              String date,
                              int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TITLE, title);
        values.put(AMOUNT, amount);
        values.put(CATEGORY, category);
        values.put(DATE, date);
        values.put(EXP_USER_ID, userId);

        long result = db.insert(TABLE_EXPENSES, null, values);
        return result != -1;
    }

    public Cursor getAllExpenses(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_EXPENSES +
                        " WHERE " + EXP_USER_ID + "=? ORDER BY "
                        + EXPENSE_ID + " DESC",
                new String[]{String.valueOf(userId)}
        );
    }
    public Cursor getExpensesByMonth(int userId, String monthYear) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_EXPENSES +
                        " WHERE " + EXP_USER_ID + "=? AND " +
                        DATE + " LIKE ? ORDER BY " +
                        EXPENSE_ID + " DESC",
                new String[]{String.valueOf(userId), "% " + monthYear}
        );
    }
    public boolean deleteExpense(int expenseId) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_EXPENSES,
                EXPENSE_ID + "=?",
                new String[]{String.valueOf(expenseId)}
        );

        return result > 0;
    }

    public boolean updateExpense(int expenseId,
                                 String title,
                                 double amount,
                                 String category,
                                 String date) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TITLE, title);
        values.put(AMOUNT, amount);
        values.put(CATEGORY, category);
        values.put(DATE, date);

        int result = db.update(
                TABLE_EXPENSES,
                values,
                EXPENSE_ID + "=?",
                new String[]{String.valueOf(expenseId)}
        );

        return result > 0;
    }

    // ================= TOTAL CALCULATIONS =================

    public double getAllTimeTotal(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + AMOUNT + ") FROM " + TABLE_EXPENSES +
                        " WHERE " + EXP_USER_ID + "=?",
                new String[]{String.valueOf(userId)}
        );

        double total = 0;
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0);
        }

        cursor.close();
        return total;
    }

    public double getTotalForMonth(int userId, String monthYear) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + AMOUNT + ") FROM " + TABLE_EXPENSES +
                        " WHERE " + EXP_USER_ID + "=? AND "
                        + DATE + " LIKE ?",
                new String[]{String.valueOf(userId), "% " + monthYear}
        );

        double total = 0;
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0);
        }

        cursor.close();
        return total;
    }

    // ================= CATEGORY SUMMARY =================

    public Cursor getCategorySummary(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT " + CATEGORY + ", SUM(" + AMOUNT + ") as total " +
                        "FROM " + TABLE_EXPENSES +
                        " WHERE " + EXP_USER_ID + "=? " +
                        "GROUP BY " + CATEGORY,
                new String[]{String.valueOf(userId)}
        );
    }
}