package com.example.campuschowk;

import java.util.Collections;
import java.util.List;

public final class ListingFeedState {
    public enum Status { LOADING, CONTENT, EMPTY, ERROR }

    public final Status status;
    public final List<Listing> listings;
    public final String message;

    private ListingFeedState(Status status, List<Listing> listings, String message) {
        this.status = status;
        this.listings = Collections.unmodifiableList(listings);
        this.message = message;
    }

    public static ListingFeedState loading() {
        return new ListingFeedState(Status.LOADING, Collections.emptyList(), "");
    }

    public static ListingFeedState content(List<Listing> listings) {
        Status status = listings.isEmpty() ? Status.EMPTY : Status.CONTENT;
        return new ListingFeedState(status, listings, "");
    }

    public static ListingFeedState error(String message) {
        return new ListingFeedState(Status.ERROR, Collections.emptyList(), message);
    }
}
