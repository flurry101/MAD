package com.example.campuschowk.data;

import android.net.Uri;
import com.google.firebase.storage.FirebaseStorage;
import javax.inject.Inject;

public final class ListingPhotoStorage {
    private final FirebaseStorage storage;

    @Inject
    public ListingPhotoStorage(FirebaseStorage storage) {
        this.storage = storage;
    }

    public void upload(String path, Uri photo, Callback<Void> callback) {
        storage.getReference().child(path).putFile(photo)
                .addOnSuccessListener(ignored -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    public void getDownloadUrl(String path, Callback<String> callback) {
        storage.getReference().child(path).getDownloadUrl()
                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                .addOnFailureListener(callback::onFailure);
    }

    public void delete(String path, Callback<Void> callback) {
        storage.getReference().child(path).delete()
                .addOnSuccessListener(ignored -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    public interface Callback<T> {
        void onSuccess(T value);
        void onFailure(Exception error);
    }
}
