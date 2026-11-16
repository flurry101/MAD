package com.example.campuschowk;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;
import com.google.firebase.storage.FirebaseStorage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import dagger.hilt.android.testing.HiltAndroidRule;
import dagger.hilt.android.testing.HiltAndroidTest;

@HiltAndroidTest
@RunWith(AndroidJUnit4.class)
public class FirebaseEmulatorIntegrationTest {
    @Rule public final HiltAndroidRule hilt = new HiltAndroidRule(this);

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Before public void setUp() {
        hilt.inject();
        auth = FirebaseAuth.getInstance();
        auth.signOut();
        db = FirebaseFirestore.getInstance(BuildConfig.FIRESTORE_DATABASE_ID);
    }

    @Test public void emailAccountCanRegisterSignInAndFetchFirebaseToken() throws Exception {
        String email = "campuschowk-" + UUID.randomUUID() + "@example.test";
        String password = "A-long-passphrase-123";

        FirebaseUser created = Tasks.await(
                auth.createUserWithEmailAndPassword(email, password), 20, TimeUnit.SECONDS).getUser();
        assertNotNull(created);
        assertNotNull(Tasks.await(created.getIdToken(false), 20, TimeUnit.SECONDS).getToken());

        auth.signOut();
        FirebaseUser signedIn = Tasks.await(
                auth.signInWithEmailAndPassword(email, password), 20, TimeUnit.SECONDS).getUser();
        assertNotNull(signedIn);
        assertNotNull(Tasks.await(signedIn.getIdToken(false), 20, TimeUnit.SECONDS).getToken());
    }

    @Test public void unverifiedUserCannotWriteListing() throws Exception {
        String email = "unverified-" + UUID.randomUUID() + "@example.test";
        FirebaseUser user = Tasks.await(
                auth.createUserWithEmailAndPassword(email, "A-long-passphrase-123"),
                20, TimeUnit.SECONDS).getUser();
        assertNotNull(user);

        Map<String, Object> listing = new HashMap<>();
        listing.put("title", "Test book");
        listing.put("description", "Integration test document");
        listing.put("category", "Books");
        listing.put("condition", "Good");
        listing.put("listingType", "RESALE");
        listing.put("price", 1);
        listing.put("photoPath", "");
        listing.put("ownerUid", user.getUid());
        listing.put("sellerName", "Test account");
        listing.put("available", true);
        listing.put("visibility", "PUBLIC");
        listing.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        listing.put("updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        try {
            Tasks.await(db.collection("listings").document(UUID.randomUUID().toString()).set(listing),
                    20, TimeUnit.SECONDS);
            fail("Rules should deny listing creation by an unverified account.");
        } catch (Exception expected) {
            assertTrue(expected.getMessage() != null);
        }
    }

    @Test public void unauthenticatedUserCannotUploadListingPhoto() throws Exception {
        auth.signOut();
        try {
            Tasks.await(FirebaseStorage.getInstance().getReference()
                    .child("listings/other-user/listing-1/cover")
                    .putBytes(new byte[]{1, 2, 3}), 20, TimeUnit.SECONDS);
            fail("Storage rules should deny an unauthenticated upload.");
        } catch (Exception expected) {
            assertTrue(expected.getMessage() != null);
        }
    }

    @Test public void publicFeedCannotBeReadWithMoreThanFiftyDocuments() throws Exception {
        try {
            Tasks.await(db.collection("listings")
                    .whereEqualTo("visibility", "PUBLIC")
                    .limit(51)
                    .get(), 20, TimeUnit.SECONDS);
            fail("Rules should reject feed queries above the 50-document cap.");
        } catch (Exception expected) {
            assertTrue(expected.getMessage() != null);
        }
    }

    @Test public void feedCanReadAnEmptyCachedSnapshotWhileOffline() throws Exception {
        Tasks.await(db.disableNetwork(), 20, TimeUnit.SECONDS);
        try {
            assertTrue(Tasks.await(db.collection("listings")
                    .whereEqualTo("visibility", "PUBLIC")
                    .get(Source.CACHE), 20, TimeUnit.SECONDS).isEmpty());
        } finally {
            Tasks.await(db.enableNetwork(), 20, TimeUnit.SECONDS);
        }
    }
}
