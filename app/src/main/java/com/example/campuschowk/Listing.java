package com.example.campuschowk;

public class Listing {
    public final String id;
    public final String title;
    public final String description;
    public final String category;
    public final String condition;
    public final String type;
    public final String photoPath;
    public final String sellerName;
    public final String ownerUid;
    public final int price;
    public final boolean available;

    public Listing(String id, String title, String description, String category, String condition,
                   String type, int price, String photoPath, String sellerName, String ownerUid,
                   boolean available) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.condition = condition;
        this.type = type;
        this.price = price;
        this.photoPath = photoPath;
        this.sellerName = sellerName;
        this.ownerUid = ownerUid;
        this.available = available;
    }
}
