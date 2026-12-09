package com.expensetracker.model;

/**
 * Model class for Income & Expense Categories.
 */
public class Category {
    private int id;
    private String name;
    private String type; // "INCOME" or "EXPENSE"
    private String colorCode;
    private String icon;

    public Category() {}

    public Category(int id, String name, String type, String colorCode, String icon) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.colorCode = colorCode;
        this.icon = icon;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getColorCode() { return colorCode; }
    public void setColorCode(String colorCode) { this.colorCode = colorCode; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
