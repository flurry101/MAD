package com.example.campuschowk.data;

import com.example.campuschowk.BuildConfig;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import javax.inject.Singleton;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import dagger.Binds;

@Module
@InstallIn(SingletonComponent.class)
public abstract class FirebaseModules {
    @Binds
    @Singleton
    public abstract ListingRepository bindListingRepository(FirebaseListingRepository implementation);

    @Provides
    @Singleton
    public static FirebaseAuth provideFirebaseAuth() {
        return FirebaseAuth.getInstance();
    }

    @Provides
    @Singleton
    public static FirebaseFirestore provideFirebaseFirestore() {
        return FirebaseFirestore.getInstance(BuildConfig.FIRESTORE_DATABASE_ID);
    }

    @Provides
    @Singleton
    public static FirebaseStorage provideFirebaseStorage() {
        return FirebaseStorage.getInstance();
    }
}
