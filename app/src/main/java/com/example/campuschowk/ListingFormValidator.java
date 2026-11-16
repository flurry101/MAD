package com.example.campuschowk;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class ListingFormValidator {
    private static final Set<String> CATEGORIES = new HashSet<>(Arrays.asList(
            "Books", "Electronics", "Clothing", "Furniture", "Stationery",
            "Sports", "Accessories", "Others"));
    private static final Set<String> CONDITIONS = new HashSet<>(Arrays.asList(
            "Like new", "Good", "Fair", "Used"));

    private ListingFormValidator() {}

    public static String validate(String title, String description, String category,
                                  String condition, String type, String rawPrice) {
        if (title == null || title.trim().isEmpty() || title.trim().length() > 100) {
            return "Enter an item title (up to 100 characters).";
        }
        if (description == null || description.trim().isEmpty() || description.trim().length() > 1200) {
            return "Enter a description (up to 1200 characters).";
        }
        if (!CATEGORIES.contains(category)) return "Choose a valid category.";
        if (!CONDITIONS.contains(condition)) return "Choose a valid condition.";
        if ("DONATION".equals(type)) return "";
        if (!"RESALE".equals(type)) return "Choose sale or donation.";
        try {
            int price = Integer.parseInt(rawPrice == null ? "" : rawPrice.trim());
            if (price < 1 || price > 10_000_000) return "Enter a price from ₹1 to ₹10,000,000.";
        } catch (NumberFormatException error) {
            return "Enter a valid price.";
        }
        return "";
    }
}
