package com.expensetracker.model;

/**
 * Model class for financial transactions.
 * Supports both Income and Expense types.
 */
public class Transaction {
    private int id;
    private int userId;
    private String description;
    private double amount;
    private String type; // "INCOME" or "EXPENSE"
    private int categoryId;
    private String categoryName;
    private String paymentMethod;
    private String transactionDate;
    private String createdAt;

    public Transaction() {}

    public Transaction(int id, int userId, String description, double amount, 
                       String type, int categoryId, String categoryName, 
                       String paymentMethod, String transactionDate) {
        this.id = id;
        this.userId = userId;
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.paymentMethod = paymentMethod;
        this.transactionDate = transactionDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionDate() { return transactionDate; }
    public void setTransactionDate(String transactionDate) { this.transactionDate = transactionDate; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
