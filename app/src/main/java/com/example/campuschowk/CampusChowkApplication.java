package com.example.campuschowk;

import android.app.Application;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public final class CampusChowkApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseAppCheck appCheck = FirebaseAppCheck.getInstance();
        if (BuildConfig.DEBUG) {
            appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance());
        } else {
            appCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance());
        }
        if (BuildConfig.USE_FIREBASE_EMULATORS) {
            FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9198);
            FirebaseFirestore.getInstance(BuildConfig.FIRESTORE_DATABASE_ID)
                    .useEmulator("10.0.2.2", 8180);
            FirebaseStorage.getInstance().useEmulator("10.0.2.2", 9299);
        }
    }
}
