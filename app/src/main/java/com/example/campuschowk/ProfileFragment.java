package com.example.campuschowk;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.example.campuschowk.data.FirebaseAuthRepository;
import com.example.campuschowk.data.FirebaseListingRepository;
import com.example.campuschowk.data.ListingPhotoStorage;
import com.example.campuschowk.data.ListingRepository;
import com.google.firebase.auth.FirebaseUser;
import java.util.List;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;

@AndroidEntryPoint
public class ProfileFragment extends Fragment {
    @Inject FirebaseAuthRepository auth;
    @Inject FirebaseListingRepository listings;
    @Inject ListingPhotoStorage photos;

    private LinearLayout myListings;
    private TextView listingsState;
    private ListingRepository.Subscription listingsSubscription;

    public ProfileFragment() { super(R.layout.fragment_profile); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FirebaseUser user = auth.currentUser();
        TextView name = view.findViewById(R.id.profileName);
        TextView email = view.findViewById(R.id.profileEmail);
        TextView action = view.findViewById(R.id.profileAuthAction);
        myListings = view.findViewById(R.id.myListings);
        listingsState = view.findViewById(R.id.myListingsState);

        if (user == null) {
            name.setText("Welcome");
            email.setText("Sign in to manage your campus listings.");
            action.setText("Sign in");
            action.setOnClickListener(v -> ((MainActivity) requireActivity()).showLogin());
            listingsState.setText("Sign in to see your listings.");
            return;
        }

        String displayName = user.getDisplayName();
        if (displayName == null || displayName.trim().isEmpty()) displayName = "Campus member";
        name.setText(displayName);
        email.setText(user.getEmail() == null ? "Signed in" : user.getEmail());
        action.setText("Sign out");
        action.setOnClickListener(v -> {
            auth.signOut(requireContext());
            ((MainActivity) requireActivity()).showProfile();
        });

        if (!user.isEmailVerified()) {
            listingsState.setText("Verify your email to manage listings.");
            return;
        }

        listingsState.setText("Loading your listings…");
        listingsSubscription = listings.observeMyListings(user.getUid(),
                new ListingRepository.Callback<List<Listing>>() {
                    @Override public void onSuccess(List<Listing> values) {
                        if (isAdded()) renderMyListings(values);
                    }

                    @Override public void onFailure(Exception error) {
                        if (!isAdded()) return;
                        listingsState.setText("Your listings could not load. Check your connection and try again.");
                    }
                });
    }

    private void renderMyListings(List<Listing> values) {
        myListings.removeAllViews();
        if (values.isEmpty()) {
            listingsState.setText("You haven’t posted any listings yet.");
            return;
        }
        listingsState.setText("");
        for (Listing listing : values) addMyListingCard(listing);
    }

    private void addMyListingCard(Listing listing) {
        View card = LayoutInflater.from(requireContext()).inflate(R.layout.item_listing, myListings, false);
        card.setClickable(false);
        card.setFocusable(false);
        ((TextView) card.findViewById(R.id.listingType))
                .setText(listing.type.equals("RESALE") ? "FOR SALE" : "FREE / DONATE");
        ((TextView) card.findViewById(R.id.listingTitle)).setText(listing.title);
        ((TextView) card.findViewById(R.id.listingMeta))
                .setText(listing.category + " · " + listing.condition);
        ((TextView) card.findViewById(R.id.listingPrice))
                .setText(listing.price == 0 ? "FREE" : "₹" + listing.price);
        ((TextView) card.findViewById(R.id.listingSeller))
                .setText(listing.available ? "Status · Available" : "Status · Passed on");

        TextView photoStatus = card.findViewById(R.id.listingPhotoStatus);
        if (listing.photoPath != null && !listing.photoPath.isEmpty()) {
            photoStatus.setText(getString(R.string.photo_loading));
            ImageView image = card.findViewById(R.id.listingImage);
            photos.getDownloadUrl(listing.photoPath, new ListingPhotoStorage.Callback<String>() {
                @Override public void onSuccess(String url) {
                    ListingImageLoader.load(image, photoStatus, url);
                }
                @Override public void onFailure(Exception ignored) {
                    photoStatus.setText(getString(R.string.photo_unavailable));
                }
            });
        }

        if (listing.available) {
            Button passedOn = new Button(requireContext());
            passedOn.setText("Mark as passed on");
            passedOn.setAllCaps(false);
            passedOn.setTextSize(14);
            passedOn.setBackgroundResource(R.drawable.bg_button_forest);
            passedOn.setBackgroundTintList(null);
            passedOn.setTextColor(0xFFFFFFFF);
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
            buttonParams.setMargins(dp(4), dp(8), dp(4), dp(6));
            passedOn.setLayoutParams(buttonParams);
            passedOn.setOnClickListener(v -> confirmPassedOn(listing, passedOn));
            ((LinearLayout) card).addView(passedOn);
        }

        myListings.addView(card);
    }

    private void confirmPassedOn(Listing listing, Button button) {
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Mark as passed on?")
                .setMessage("This listing will be removed from Browse and marked as passed on in your profile.")
                .setNegativeButton("Keep listed", null)
                .setPositiveButton("Mark as passed on", (dialogInterface, which) -> {
                    button.setEnabled(false);
                    listings.markListingPassedOn(listing.id, listing.ownerUid,
                            new ListingRepository.Callback<Void>() {
                                @Override public void onSuccess(Void ignored) {
                                    if (isAdded()) {
                                        Toast.makeText(requireContext(), "Marked as passed on.", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override public void onFailure(Exception error) {
                                    if (!isAdded()) return;
                                    button.setEnabled(true);
                                    Toast.makeText(requireContext(), "Could not update listing. Please try again.",
                                            Toast.LENGTH_LONG).show();
                                }
                            });
                })
                .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(0xFFFFFFFF);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFFFFFFFF);
        });
        dialog.show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        if (listingsSubscription != null) {
            listingsSubscription.cancel();
            listingsSubscription = null;
        }
        myListings = null;
        listingsState = null;
        super.onDestroyView();
    }
}
