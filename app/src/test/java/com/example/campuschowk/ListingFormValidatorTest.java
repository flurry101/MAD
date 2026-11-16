package com.example.campuschowk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ListingFormValidatorTest {
    private String validate(String type, String price) {
        return ListingFormValidator.validate("Desk lamp", "Works well", "Electronics",
                "Good", type, price);
    }

    @Test public void validResalePasses() {
        assertTrue(validate("RESALE", "450").isEmpty());
    }

    @Test public void donationDoesNotRequirePrice() {
        assertTrue(validate("DONATION", "").isEmpty());
    }

    @Test public void invalidCategoryIsRejected() {
        assertEquals("Choose a valid category.",
                ListingFormValidator.validate("Desk lamp", "Works well", "Unknown",
                        "Good", "RESALE", "450"));
    }

    @Test public void resalePriceMustBeWithinSupportedRange() {
        assertEquals("Enter a price from ₹1 to ₹10,000,000.", validate("RESALE", "0"));
        assertEquals("Enter a price from ₹1 to ₹10,000,000.", validate("RESALE", "10000001"));
    }

    @Test public void titleAndDescriptionLengthsAreBounded() {
        assertEquals("Enter an item title (up to 100 characters).",
                ListingFormValidator.validate(" ", "Description", "Books", "Good", "DONATION", ""));
        assertEquals("Enter a description (up to 1200 characters).",
                ListingFormValidator.validate("Book", "x".repeat(1201), "Books", "Good", "DONATION", ""));
    }
}
