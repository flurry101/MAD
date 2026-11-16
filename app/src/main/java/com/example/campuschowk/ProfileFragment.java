package com.example.campuschowk;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;
import com.example.campuschowk.data.FirebaseAuthRepository;
import com.google.firebase.auth.FirebaseUser;

@AndroidEntryPoint
public class ProfileFragment extends Fragment {
    @Inject FirebaseAuthRepository auth;

    public ProfileFragment() { super(R.layout.fragment_profile); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FirebaseUser user = auth.currentUser();
        TextView name = view.findViewById(R.id.profileName);
        TextView email = view.findViewById(R.id.profileEmail);
        TextView action = view.findViewById(R.id.profileAuthAction);
        if (user == null) {
            name.setText("Welcome");
            email.setText("Sign in to manage your campus listings.");
            action.setText("Sign in");
            action.setOnClickListener(v -> ((MainActivity) requireActivity()).showLogin());
        } else {
            String displayName = user.getDisplayName();
            if (displayName == null || displayName.trim().isEmpty()) displayName = "Campus member";
            name.setText(displayName);
            email.setText(user.getEmail() == null ? "Signed in" : user.getEmail());
            action.setText("Sign out");
            action.setOnClickListener(v -> {
                auth.signOut(requireContext());
                ((MainActivity) requireActivity()).showProfile();
            });
        }
    }
}
