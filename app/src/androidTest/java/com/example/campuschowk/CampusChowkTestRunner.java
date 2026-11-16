package com.example.campuschowk;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import androidx.test.runner.AndroidJUnitRunner;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import dagger.hilt.android.testing.HiltTestApplication;

public final class CampusChowkTestRunner extends AndroidJUnitRunner {
    @Override
    public Application newApplication(ClassLoader classLoader, String className, Context context)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        return super.newApplication(classLoader, HiltTestApplication.class.getName(), context);
    }

    @Override
    public void onStart() {
        String emulatorHost = isAndroidEmulator() ? "10.0.2.2" : "127.0.0.1";
        FirebaseAuth.getInstance().useEmulator(emulatorHost, 9198);
        FirebaseFirestore.getInstance(BuildConfig.FIRESTORE_DATABASE_ID).useEmulator(emulatorHost, 8180);
        FirebaseStorage.getInstance().useEmulator(emulatorHost, 9299);
        super.onStart();
    }

    private boolean isAndroidEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for");
    }
}
