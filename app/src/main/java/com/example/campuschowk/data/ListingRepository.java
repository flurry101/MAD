package com.example.campuschowk.data;

import android.net.Uri;
import com.example.campuschowk.Listing;
import com.google.firebase.auth.FirebaseUser;
import java.util.List;

public interface ListingRepository {
    Subscription observePublicListings(Callback<List<Listing>> callback);

    Subscription observeMyListings(String ownerUid, Callback<List<Listing>> callback);

    void markListingPassedOn(String listingId, String ownerUid, Callback<Void> callback);

    void createListing(FirebaseUser user, String title, String description, String category,
                       String condition, String type, int price, Uri photo, Callback<String> callback);

    void getSellerEmail(String listingId, Callback<String> callback);

    void requestDonation(Listing listing, FirebaseUser buyer, Callback<Void> callback);

    interface Subscription {
        void cancel();
    }

    interface Callback<T> {
        void onSuccess(T value);
        void onFailure(Exception error);
    }
}
