package com.example.campuschowk;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.campuschowk.data.FirebaseAuthRepository;
import com.example.campuschowk.data.FirebaseListingRepository;
import com.example.campuschowk.data.ListingPhotoStorage;
import com.example.campuschowk.data.ListingRepository;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;

@AndroidEntryPoint
public class ListingDetailFragment extends Fragment {
    private static final String ARG_ID = "id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESCRIPTION = "description";
    private static final String ARG_CATEGORY = "category";
    private static final String ARG_CONDITION = "condition";
    private static final String ARG_TYPE = "type";
    private static final String ARG_PRICE = "price";
    private static final String ARG_SELLER = "seller";
    private static final String ARG_OWNER = "owner";
    private static final String ARG_PHOTO = "photo";
    @Inject FirebaseAuthRepository auth;
    @Inject FirebaseListingRepository repository;
    @Inject ListingPhotoStorage photos;

    public static ListingDetailFragment newInstance(Listing listing) {
        ListingDetailFragment fragment = new ListingDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ID, listing.id);
        args.putString(ARG_TITLE, listing.title);
        args.putString(ARG_DESCRIPTION, listing.description);
        args.putString(ARG_CATEGORY, listing.category);
        args.putString(ARG_CONDITION, listing.condition);
        args.putString(ARG_TYPE, listing.type);
        args.putInt(ARG_PRICE, listing.price);
        args.putString(ARG_SELLER, listing.sellerName);
        args.putString(ARG_OWNER, listing.ownerUid);
        args.putString(ARG_PHOTO, listing.photoPath);
        fragment.setArguments(args);
        return fragment;
    }

    public ListingDetailFragment() { super(R.layout.fragment_detail); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        String type = args.getString(ARG_TYPE, "RESALE");
        ((TextView) view.findViewById(R.id.detailCategory)).setText(args.getString(ARG_CATEGORY) + " · " + args.getString(ARG_CONDITION));
        ((TextView) view.findViewById(R.id.detailTitle)).setText(args.getString(ARG_TITLE));
        int price = args.getInt(ARG_PRICE);
        ((TextView) view.findViewById(R.id.detailPrice)).setText(price == 0 ? "FREE" : "₹" + price);
        ((TextView) view.findViewById(R.id.detailDescription)).setText(args.getString(ARG_DESCRIPTION));
        ((TextView) view.findViewById(R.id.detailSeller)).setText("Listed by  " + args.getString(ARG_SELLER));
        TextView action = view.findViewById(R.id.detailAction);
        action.setText(type.equals("DONATION") ? "Request this item" : "Contact the seller");
        view.findViewById(R.id.detailBack).setOnClickListener(v -> ((MainActivity) requireActivity()).showBrowse());

        String photoPath = args.getString(ARG_PHOTO);
        ImageView image = view.findViewById(R.id.detailImage);
        TextView photoStatus = view.findViewById(R.id.detailPhotoStatus);
        if (photoPath != null && !photoPath.isEmpty()) {
            photoStatus.setText(getString(R.string.photo_loading));
            photos.getDownloadUrl(photoPath, new ListingPhotoStorage.Callback<String>() {
                @Override public void onSuccess(String url) { ListingImageLoader.load(image, photoStatus, url); }
                @Override public void onFailure(Exception ignored) { photoStatus.setText(getString(R.string.photo_unavailable)); }
            });
        }

        action.setOnClickListener(v -> {
            if (!auth.isVerifiedUser()) {
                ((MainActivity) requireActivity()).showLogin();
            } else if (type.equals("DONATION")) {
                Listing listing = new Listing(args.getString(ARG_ID), args.getString(ARG_TITLE),
                        args.getString(ARG_DESCRIPTION), args.getString(ARG_CATEGORY),
                        args.getString(ARG_CONDITION), type, price, photoPath, args.getString(ARG_SELLER),
                        args.getString(ARG_OWNER), true);
                repository.requestDonation(listing, auth.currentUser(), new ListingRepository.Callback<Void>() {
                    @Override public void onSuccess(Void ignored) {
                        if (isAdded()) Toast.makeText(requireContext(), "Request sent to the owner.", Toast.LENGTH_SHORT).show();
                    }
                    @Override public void onFailure(Exception error) {
                        if (isAdded()) Toast.makeText(requireContext(), "Could not send request. Please try again.", Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                repository.getSellerEmail(args.getString(ARG_ID), new ListingRepository.Callback<String>() {
                    @Override public void onSuccess(String email) {
                        if (!isAdded()) return;
                        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Uri.encode(email)));
                        intent.putExtra(Intent.EXTRA_SUBJECT, "CampusChowk: " + args.getString(ARG_TITLE));
                        startActivity(Intent.createChooser(intent, "Contact seller"));
                    }
                    @Override public void onFailure(Exception error) {
                        if (isAdded()) Toast.makeText(requireContext(), "Contact details are unavailable.", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}
