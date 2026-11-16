package com.example.campuschowk;

import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.fragment.app.Fragment;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;
import com.example.campuschowk.data.FirebaseAuthRepository;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import java.util.concurrent.Executor;

@AndroidEntryPoint
public class LoginFragment extends Fragment {
    private boolean creatingAccount;
    @Inject FirebaseAuthRepository auth;

    public LoginFragment() { super(R.layout.fragment_login); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EditText email = view.findViewById(R.id.authEmail);
        EditText password = view.findViewById(R.id.authPassword);
        TextView action = view.findViewById(R.id.authSubmit);
        TextView switchMode = view.findViewById(R.id.authSwitch);
        TextView reset = view.findViewById(R.id.authReset);
        TextView verify = view.findViewById(R.id.authVerify);
        TextView resend = view.findViewById(R.id.authResendVerification);
        View google = view.findViewById(R.id.authGoogle);

        action.setOnClickListener(v -> {
            String emailValue = email.getText().toString().trim();
            String passwordValue = password.getText().toString();
            if (!Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
                Toast.makeText(requireContext(), "Enter a valid email address.", Toast.LENGTH_LONG).show();
                return;
            }
            if (creatingAccount && (passwordValue.length() < 15 || passwordValue.length() > 128)) {
                Toast.makeText(requireContext(), "Use a passphrase between 15 and 128 characters.", Toast.LENGTH_LONG).show();
                return;
            }
            if (!creatingAccount && passwordValue.isEmpty()) {
                Toast.makeText(requireContext(), "Enter your password.", Toast.LENGTH_SHORT).show();
                return;
            }
            action.setEnabled(false);
            FirebaseAuthRepository.ResultCallback callback = (success, error) -> {
                if (!isAdded()) return;
                action.setEnabled(true);
                if (!success) {
                    showPasswordSignInError(error);
                    return;
                }
                if (creatingAccount) {
                    verify.setText(error == null
                            ? "Check your inbox and verify your email before posting."
                            : "Your account was created. Sign in again to request a new verification email.");
                    verify.setVisibility(View.VISIBLE);
                    resend.setVisibility(error == null ? View.GONE : View.VISIBLE);
                } else {
                    handlePasswordSignIn(verify, resend);
                }
            };
            if (creatingAccount) auth.createAccount(emailValue, passwordValue, callback);
            else auth.signIn(emailValue, passwordValue, callback);
        });

        switchMode.setOnClickListener(v -> {
            creatingAccount = !creatingAccount;
            action.setText(creatingAccount ? "Create account" : "Sign in");
            password.setHint(creatingAccount ? "Passphrase" : "Password");
            switchMode.setText(creatingAccount ? "Already have an account? Sign in" : "New here? Create account");
            reset.setVisibility(creatingAccount ? View.GONE : View.VISIBLE);
            verify.setVisibility(View.GONE);
            resend.setVisibility(View.GONE);
        });

        reset.setOnClickListener(v -> {
            String value = email.getText().toString().trim();
            if (!Patterns.EMAIL_ADDRESS.matcher(value).matches()) {
                Toast.makeText(requireContext(), "Enter your email address first.", Toast.LENGTH_SHORT).show();
                return;
            }
            auth.sendPasswordReset(value, (success, error) -> {
                if (!isAdded()) return;
                Toast.makeText(requireContext(),
                        "If an account can receive a reset email, we’ll send instructions shortly.",
                        Toast.LENGTH_LONG).show();
            });
        });

        resend.setOnClickListener(v -> auth.resendVerification((success, error) -> {
            if (!isAdded()) return;
            Toast.makeText(requireContext(), success
                    ? "Verification email sent. Check your inbox."
                    : "We couldn't send that email. Please try again.", Toast.LENGTH_LONG).show();
        }));

        google.setOnClickListener(v -> beginGoogleSignIn(google, verify, resend));
    }

    private void handlePasswordSignIn(TextView verify, TextView resend) {
        if (auth.isVerifiedUser()) {
            ((MainActivity) requireActivity()).showBrowse();
        } else {
            auth.resendVerification((sent, error) -> {});
            verify.setText("Verify your email before posting. Check your inbox for the verification link.");
            verify.setVisibility(View.VISIBLE);
            resend.setVisibility(View.VISIBLE);
        }
    }

    private void beginGoogleSignIn(View button, TextView verify, TextView resend) {
        button.setEnabled(false);
        try {
            GetGoogleIdOption option = new GetGoogleIdOption.Builder()
                    .setServerClientId(getString(R.string.default_web_client_id))
                    .setFilterByAuthorizedAccounts(false)
                    .build();
            GetCredentialRequest request = new GetCredentialRequest.Builder()
                    .addCredentialOption(option)
                    .build();
            CredentialManager manager = CredentialManager.create(requireContext());
            Executor executor = requireActivity().getMainExecutor();
            manager.getCredentialAsync(requireActivity(), request, null, executor,
                    new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                        @Override public void onResult(GetCredentialResponse result) {
                            Credential credential = result.getCredential();
                            if (!(credential instanceof CustomCredential)
                                    || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
                                button.setEnabled(true);
                                showGoogleError();
                                return;
                            }
                            try {
                                GoogleIdTokenCredential googleCredential =
                                        GoogleIdTokenCredential.createFrom(credential.getData());
                                auth.signInWithGoogle(googleCredential.getIdToken(), (success, error) -> {
                                    if (!isAdded()) return;
                                    button.setEnabled(true);
                                    if (!success) {
                                        showGoogleError(error);
                                    } else if (auth.isVerifiedUser()) {
                                        ((MainActivity) requireActivity()).showBrowse();
                                    } else {
                                        verify.setText("Verify your email before posting. Check your inbox for the verification link.");
                                        verify.setVisibility(View.VISIBLE);
                                        resend.setVisibility(View.VISIBLE);
                                    }
                                });
                            } catch (Exception error) {
                                button.setEnabled(true);
                                showGoogleError();
                            }
                        }

                        @Override public void onError(GetCredentialException error) {
                            if (!isAdded()) return;
                            button.setEnabled(true);
                            showGoogleError();
                        }
                    });
        } catch (Exception error) {
            button.setEnabled(true);
            showGoogleError();
        }
    }

    private void showPasswordSignInError(Exception error) {
        String code = authErrorCode(error);
        Log.w("CampusChowkAuth", "Email sign-in failed (" + code + "): " + safeErrorDetails(error));
        String message;
        if ("ERROR_OPERATION_NOT_ALLOWED".equals(code)) {
            message = "Email/password sign-in is disabled in Firebase Authentication settings.";
        } else if ("ERROR_INVALID_LOGIN_CREDENTIALS".equals(code)
                || "ERROR_WRONG_PASSWORD".equals(code)
                || "ERROR_USER_NOT_FOUND".equals(code)) {
            message = "Email or password is incorrect.";
        } else if ("ERROR_NETWORK_REQUEST_FAILED".equals(code)) {
            message = "Couldn't reach Firebase. Check your connection and try again.";
        } else {
            message = "We couldn't complete sign-in (" + code + ").";
        }
        if (isAdded()) Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }

    private void showGoogleError(Exception error) {
        String code = authErrorCode(error);
        Log.w("CampusChowkAuth", "Google sign-in failed (" + code + "): " + safeErrorDetails(error));
        String message;
        if ("ERROR_OPERATION_NOT_ALLOWED".equals(code)) {
            message = "Google sign-in is disabled in Firebase Authentication settings.";
        } else if ("ERROR_INVALID_CREDENTIAL".equals(code)) {
            message = "Firebase rejected the Google credential. Check the Google provider and Web client ID.";
        } else {
            message = "Google sign-in didn't finish (" + code + ").";
        }
        if (isAdded()) Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }

    private String authErrorCode(Exception error) {
        if (error instanceof FirebaseAuthException) {
            return ((FirebaseAuthException) error).getErrorCode();
        }
        return error == null ? "UNKNOWN" : error.getClass().getSimpleName();
    }

    private String safeErrorDetails(Exception error) {
        if (error == null || error.getMessage() == null) return "no details";
        String details = error.getMessage()
                .replaceAll("(?i)Bearer\\s+[^\\s,;]+", "Bearer [redacted]")
                .replaceAll("(?i)(api[_-]?key|access[_-]?token|id[_-]?token|refresh[_-]?token)\\s*[:=]\\s*[^\\s,;]+", "$1=[redacted]")
                .replaceAll("\\beyJ[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\b", "[redacted JWT]")
                .replaceAll("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "[redacted email]");
        return details.length() > 240 ? details.substring(0, 240) : details;
    }

    private void showGoogleError() {
        if (isAdded()) Toast.makeText(requireContext(), "Google sign-in didn't finish. Try again.", Toast.LENGTH_LONG).show();
    }
}
