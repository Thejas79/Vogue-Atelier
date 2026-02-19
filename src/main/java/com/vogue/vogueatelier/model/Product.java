package com.vogue.vogueatelier.model;

public class Product {

    private int id;
    private String title;
    private double price;
    private String category;
    private String thumbnail;
    private String description; // ← ADD THIS

    // getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public String getDescription() { return description; } // ← ADD THIS
    public void setDescription(String description) { this.description = description; } // ← ADD THIS
}