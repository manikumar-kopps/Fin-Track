package com.expensetracker.model;

/**
 * Model class for Category Budgets.
 */
public class Budget {
    private int id;
    private int userId;
    private int categoryId;
    private String categoryName;
    private double amount;
    private double spent;
    private int month;
    private int year;

    public Budget() {}

    public Budget(int id, int userId, int categoryId, String categoryName, double amount, int month, int year) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.month = month;
        this.year = year;
        this.spent = 0.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getSpent() { return spent; }
    public void setSpent(double spent) { this.spent = spent; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getRemaining() {
        return Math.max(0.0, amount - spent);
    }

    public double getPercentageUsed() {
        if (amount <= 0) return 0.0;
        return Math.min(100.0, (spent / amount) * 100.0);
    }
}
