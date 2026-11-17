package com.example.campuschowk;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.campuschowk.data.FirebaseAuthRepository;
import com.example.campuschowk.data.FirebaseListingRepository;
import com.example.campuschowk.data.ListingRepository;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;

@AndroidEntryPoint
public class CreateFragment extends Fragment {
    private String listingType = "RESALE";
    private String condition = "Good";
    private Uri selectedPhoto;
    private TextView photoButton;
    @Inject FirebaseAuthRepository auth;
    @Inject FirebaseListingRepository listings;
    private final ActivityResultLauncher<androidx.activity.result.PickVisualMediaRequest> photoPicker = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    selectedPhoto = uri;
                    if (photoButton != null) photoButton.setText("Photo Selected.");
                }
            });

    public CreateFragment() { super(R.layout.fragment_create); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TextView type = view.findViewById(R.id.listingTypeChoice);
        type.setOnClickListener(v -> new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Choose how to pass it on")
                .setItems(new String[]{"For sale", "Free / donation"}, (dialog, which) -> {
                    listingType = which == 0 ? "RESALE" : "DONATION";
                    type.setText(which == 0 ? "For sale  ▾" : "Free / donation  ▾");
                    view.findViewById(R.id.itemPrice).setVisibility(which == 0 ? View.VISIBLE : View.GONE);
                }).show());

        TextView conditionChoice = view.findViewById(R.id.itemConditionChoice);
        conditionChoice.setOnClickListener(v -> new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Item condition")
                .setItems(new String[]{"Like new", "Good", "Fair", "Used"}, (dialog, which) -> {
                    String[] values = {"Like new", "Good", "Fair", "Used"};
                    condition = values[which];
                    conditionChoice.setText(condition + "  ▾");
                }).show());

        TextView category = view.findViewById(R.id.itemCategory);
        String[] categories = {"Books", "Electronics", "Clothing", "Furniture", "Stationery", "Sports", "Accessories", "Others"};
        category.setOnClickListener(v -> new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Category")
                .setItems(categories, (dialog, which) -> category.setText(categories[which]))
                .show());

        photoButton = view.findViewById(R.id.addPhoto);
        photoButton.setOnClickListener(v -> photoPicker.launch(
                new androidx.activity.result.PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        view.findViewById(R.id.publishListing).setOnClickListener(v -> publish(view, category));
    }

    private void publish(View view, TextView category) {
        String title = ((EditText) view.findViewById(R.id.itemTitle)).getText().toString().trim();
        String description = ((EditText) view.findViewById(R.id.itemDescription)).getText().toString().trim();
        String categoryValue = category.getText().toString().trim();
        String priceValue = ((EditText) view.findViewById(R.id.itemPrice)).getText().toString().trim();
        String validation = ListingFormValidator.validate(title, description, categoryValue,
                condition, listingType, priceValue);
        if (!validation.isEmpty()) {
            Toast.makeText(requireContext(), validation, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!auth.isVerifiedUser()) {
            Toast.makeText(requireContext(), "Verify your email before publishing.", Toast.LENGTH_LONG).show();
            ((MainActivity) requireActivity()).showLogin();
            return;
        }
        int price = listingType.equals("RESALE") ? Integer.parseInt(priceValue) : 0;
        View button = view.findViewById(R.id.publishListing);
        button.setEnabled(false);
        listings.createListing(auth.currentUser(), title, description, categoryValue, condition,
                listingType, price, selectedPhoto, new ListingRepository.Callback<String>() {
                    @Override public void onSuccess(String id) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Your listing is live.", Toast.LENGTH_SHORT).show();
                        ((MainActivity) requireActivity()).showBrowse();
                    }
                    @Override public void onFailure(Exception error) {
                        if (!isAdded()) return;
                        button.setEnabled(true);
                        Toast.makeText(requireContext(), error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
