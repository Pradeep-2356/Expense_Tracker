package com.example.expense_tracker;

import java.io.Serializable;

public class Expense implements Serializable {
    String name, category, date;
    double amount;

    public Expense(String name, String category, String date, double amount) {
        this.name = name;
        this.category = category;
        this.date = date;
        this.amount = amount;
    }
}