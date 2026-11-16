package com.example.campuschowk.data;

import android.content.Context;
import android.os.CancellationSignal;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import java.util.concurrent.Executor;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public final class FirebaseAuthRepository {
    private final FirebaseAuth auth;

    @Inject
    public FirebaseAuthRepository(FirebaseAuth auth) {
        this.auth = auth;
    }

    public FirebaseUser currentUser() { return auth.getCurrentUser(); }

    public boolean isVerifiedUser() {
        FirebaseUser user = currentUser();
        return user != null && user.isEmailVerified();
    }

    public void signIn(String email, String password, ResultCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> callback.onComplete(task.isSuccessful(), task.getException()));
    }

    public void createAccount(String email, String password, ResultCallback callback) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                callback.onComplete(false, task.getException());
                return;
            }
            FirebaseUser user = auth.getCurrentUser();
            if (user == null) {
                callback.onComplete(false, new IllegalStateException("Could not create the account."));
                return;
            }
            user.sendEmailVerification()
                    .addOnCompleteListener(verification -> callback.onComplete(true, verification.getException()));
        });
    }

    public void resendVerification(ResultCallback callback) {
        FirebaseUser user = currentUser();
        if (user == null) {
            callback.onComplete(false, new IllegalStateException("Sign in again to continue."));
            return;
        }
        user.sendEmailVerification()
                .addOnCompleteListener(task -> callback.onComplete(task.isSuccessful(), task.getException()));
    }

    public void sendPasswordReset(String email, ResultCallback callback) {
        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> callback.onComplete(task.isSuccessful(), task.getException()));
    }

    public void signInWithGoogle(String idToken, ResultCallback callback) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
                .addOnCompleteListener(task -> callback.onComplete(task.isSuccessful(), task.getException()));
    }

    public void signOut(Context context) {
        auth.signOut();
        CredentialManager manager = CredentialManager.create(context.getApplicationContext());
        ClearCredentialStateRequest request = new ClearCredentialStateRequest();
        Executor executor = context.getMainExecutor();
        manager.clearCredentialStateAsync(request, new CancellationSignal(), executor,
                new CredentialManagerCallback<Void, ClearCredentialException>() {
                    @Override public void onResult(Void result) {}
                    @Override public void onError(ClearCredentialException error) {}
                });
    }

    public interface ResultCallback {
        void onComplete(boolean success, Exception error);
    }
}
