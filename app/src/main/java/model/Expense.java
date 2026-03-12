package com.example.expensetracker.model;

public class Expense {

    private int id;
    private String title;
    private String amount;
    private String category;
    private String date;

    public Expense(int id, String title, String amount, String category, String date) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }
}
