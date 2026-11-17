package com.example.campuschowk.data;

import android.net.Uri;
import com.example.campuschowk.Listing;
import com.example.campuschowk.ListingFormValidator;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public final class FirebaseListingRepository implements ListingRepository {
    private static final int MAX_FEED_RESULTS = 50;
    private final FirebaseFirestore db;
    private final ListingPhotoStorage photos;

    @Inject
    public FirebaseListingRepository(FirebaseFirestore db, ListingPhotoStorage photos) {
        this.db = db;
        this.photos = photos;
    }

    @Override
    public Subscription observePublicListings(Callback<List<Listing>> callback) {
        ListenerRegistration registration = db.collection("listings")
                .whereEqualTo("visibility", "PUBLIC")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(MAX_FEED_RESULTS)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onFailure(error);
                        return;
                    }
                    List<Listing> rows = new ArrayList<>();
                    if (snapshot != null) {
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            Listing row = fromDocument(doc);
                            if (row != null) rows.add(row);
                        }
                    }
                    callback.onSuccess(rows);
                });
        return registration::remove;
    }

    @Override
    public Subscription observeMyListings(String ownerUid, Callback<List<Listing>> callback) {
        ListenerRegistration registration = db.collection("listings")
                .whereEqualTo("ownerUid", ownerUid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(MAX_FEED_RESULTS)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onFailure(error);
                        return;
                    }
                    List<Listing> rows = new ArrayList<>();
                    if (snapshot != null) {
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            Listing row = fromDocument(doc);
                            if (row != null) rows.add(row);
                        }
                    }
                    callback.onSuccess(rows);
                });
        return registration::remove;
    }

    @Override
    public void markListingPassedOn(String listingId, String ownerUid, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("available", false);
        updates.put("visibility", "REMOVED");
        updates.put("updatedAt", FieldValue.serverTimestamp());
        db.collection("listings").document(listingId)
                .update(updates)
                .addOnSuccessListener(ignored -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void createListing(FirebaseUser user, String title, String description, String category,
                              String condition, String type, int price, Uri photo,
                              Callback<String> callback) {
        if (user == null || !user.isEmailVerified()) {
            callback.onFailure(new IllegalStateException("Verify your email before publishing a listing."));
            return;
        }
        String validation = ListingFormValidator.validate(title, description, category, condition,
                type, type != null && type.equals("DONATION") ? "0" : String.valueOf(price));
        if (!validation.isEmpty()) {
            callback.onFailure(new IllegalArgumentException(validation));
            return;
        }

        String id = db.collection("listings").document().getId();
        String photoPath = photo == null ? "" : "listings/" + user.getUid() + "/" + id + "/cover";
        if (photo == null) {
            saveListing(user, id, photoPath, title, description, category, condition, type, price, callback);
            return;
        }
        user.getIdToken(true)
                .addOnSuccessListener(ignored -> photos.upload(photoPath, photo,
                        new ListingPhotoStorage.Callback<Void>() {
                            @Override public void onSuccess(Void ignored) {
                                saveListing(user, id, photoPath, title, description, category,
                                        condition, type, price, callback);
                            }

                            @Override public void onFailure(Exception error) {
                                String detail = error.getLocalizedMessage();
                                callback.onFailure(new IllegalStateException(
                                        detail == null || detail.trim().isEmpty()
                                                ? "Photo upload failed. Please try again."
                                                : "Photo upload failed: " + detail, error));
                            }
                        }))
                .addOnFailureListener(callback::onFailure);
    }

    private void saveListing(FirebaseUser user, String id, String photoPath, String title, String description,
                            String category, String condition, String type, int price, Callback<String> callback) {
        String sellerName = normalizeSellerName(user.getDisplayName(), user.getEmail());
        String email = user.getEmail() == null ? "" : user.getEmail().trim();
        Map<String, Object> listing = new HashMap<>();
        listing.put("title", title.trim());
        listing.put("description", description.trim());
        listing.put("category", category);
        listing.put("condition", condition);
        listing.put("listingType", type);
        listing.put("price", price);
        listing.put("photoPath", photoPath);
        listing.put("ownerUid", user.getUid());
        listing.put("sellerName", sellerName);
        listing.put("available", true);
        listing.put("visibility", "PUBLIC");
        listing.put("createdAt", FieldValue.serverTimestamp());
        listing.put("updatedAt", FieldValue.serverTimestamp());

        Map<String, Object> contact = new HashMap<>();
        contact.put("listingId", id);
        contact.put("ownerUid", user.getUid());
        contact.put("email", email);

        com.google.firebase.firestore.DocumentReference listingRef = db.collection("listings").document(id);
        com.google.firebase.firestore.DocumentReference contactRef = db.collection("listingContacts").document(id);
        db.batch().set(listingRef, listing).set(contactRef, contact).commit()
                .addOnSuccessListener(ignored -> callback.onSuccess(id))
                .addOnFailureListener(error -> {
                    if (photoPath.isEmpty()) {
                        callback.onFailure(error);
                    } else {
                        photos.delete(photoPath, new ListingPhotoStorage.Callback<Void>() {
                            @Override public void onSuccess(Void ignored) { callback.onFailure(error); }
                            @Override public void onFailure(Exception cleanupError) { callback.onFailure(error); }
                        });
                    }
                });
    }

    @Override
    public void getSellerEmail(String listingId, Callback<String> callback) {
        db.collection("listingContacts").document(listingId).get()
                .addOnSuccessListener(snapshot -> {
                    String email = snapshot.getString("email");
                    if (snapshot.exists() && email != null && !email.trim().isEmpty()) callback.onSuccess(email);
                    else callback.onFailure(new IllegalStateException("Contact details are unavailable."));
                }).addOnFailureListener(callback::onFailure);
    }

    @Override
    public void requestDonation(Listing listing, FirebaseUser buyer, Callback<Void> callback) {
        if (buyer == null || !buyer.isEmailVerified()) {
            callback.onFailure(new IllegalStateException("Verify your email before requesting an item."));
            return;
        }
        if (buyer.getUid().equals(listing.ownerUid)) {
            callback.onFailure(new IllegalStateException("You cannot request your own listing."));
            return;
        }
        Map<String, Object> donationRequest = new HashMap<>();
        donationRequest.put("listingId", listing.id);
        donationRequest.put("buyerUid", buyer.getUid());
        donationRequest.put("ownerUid", listing.ownerUid);
        donationRequest.put("status", "PENDING");
        donationRequest.put("createdAt", FieldValue.serverTimestamp());
        String requestId = listing.id + "_" + buyer.getUid();
        db.collection("donationRequests").document(requestId).set(donationRequest)
                .addOnSuccessListener(ignored -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    private Listing fromDocument(DocumentSnapshot doc) {
        try {
            Long price = doc.getLong("price");
            String title = doc.getString("title");
            String description = doc.getString("description");
            String category = doc.getString("category");
            String condition = doc.getString("condition");
            String type = doc.getString("listingType");
            String photoPath = doc.getString("photoPath");
            String sellerName = doc.getString("sellerName");
            String ownerUid = doc.getString("ownerUid");
            if (price == null || title == null || description == null || category == null ||
                    condition == null || type == null || photoPath == null ||
                    sellerName == null || ownerUid == null) return null;
            return new Listing(doc.getId(), title, description, category, condition, type,
                    price.intValue(), photoPath, sellerName, ownerUid,
                    Boolean.TRUE.equals(doc.getBoolean("available")));
        } catch (RuntimeException error) {
            return null;
        }
    }

    private String normalizeSellerName(String displayName, String email) {
        String value = displayName == null ? "" : displayName.trim();
        if (value.isEmpty()) value = email == null ? "Campus member" : email.split("@", 2)[0];
        value = value.replaceAll("[\\r\\n\\t]", " ").trim();
        return value.length() > 80 ? value.substring(0, 80).trim() : value;
    }
}
