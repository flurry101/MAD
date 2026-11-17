package com.example.campuschowk;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.widget.PopupMenu;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.campuschowk.data.ListingPhotoStorage;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;
import java.util.Locale;

@AndroidEntryPoint
public class BrowseFragment extends Fragment {
    @Inject ListingPhotoStorage photos;
    private ListingFeedViewModel viewModel;
    private LinearLayout results;
    private TextView count;
    private TextView empty;
    private View root;

    public BrowseFragment() { super(R.layout.fragment_browse); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        root = view;
        results = view.findViewById(R.id.listingResults);
        count = view.findViewById(R.id.resultCount);
        empty = view.findViewById(R.id.emptyState);
        viewModel = new ViewModelProvider(this).get(ListingFeedViewModel.class);
        viewModel.state().observe(getViewLifecycleOwner(), this::renderState);

        TextView sortListings = view.findViewById(R.id.sortListings);
        updateSortLabel(sortListings);
        sortListings.setOnClickListener(v -> showSortMenu(sortListings));

        view.findViewById(R.id.profileShortcut).setOnClickListener(v -> ((MainActivity) requireActivity()).showProfile());
        view.findViewById(R.id.filterAll).setOnClickListener(v -> setTypeFilter("All Items"));
        view.findViewById(R.id.filterSale).setOnClickListener(v -> setTypeFilter("For Sale"));
        view.findViewById(R.id.filterFree).setOnClickListener(v -> setTypeFilter("Free / Donate"));

        String[] categories = {"All", "Books", "Electronics", "Clothing", "Furniture", "Stationery", "Sports", "Accessories", "Others"};
        int[] categoryIds = {R.id.categoryAll, R.id.categoryBooks, R.id.categoryElectronics, R.id.categoryClothing,
                R.id.categoryFurniture, R.id.categoryStationery, R.id.categorySports, R.id.categoryAccessories, R.id.categoryOthers};
        for (int i = 0; i < categoryIds.length; i++) {
            final String category = categories[i];
            view.findViewById(categoryIds[i]).setOnClickListener(v -> {
                viewModel.setCategory(category);
                updateFilterStyles();
            });
        }

        ((EditText) view.findViewById(R.id.searchListings)).addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int length, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setQuery(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        updateFilterStyles();
    }

    private void showSortMenu(TextView anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add("Newest");
        menu.getMenu().add("Price ↑");
        menu.getMenu().add("Price ↓");
        menu.setOnMenuItemClickListener(item -> {
            viewModel.setSort(String.valueOf(item.getTitle()));
            updateSortLabel(anchor);
            return true;
        });
        menu.show();
    }

    private void updateSortLabel(TextView anchor) {
        anchor.setText(viewModel.sortLabel().toUpperCase(Locale.ROOT) + "  ⌄");
    }

    private void setTypeFilter(String value) {
        viewModel.setType(value);
        updateFilterStyles();
    }

    private void renderState(ListingFeedState state) {
        if (root == null || !isAdded()) return;
        results.removeAllViews();
        count.setText(state.status == ListingFeedState.Status.ERROR
                ? "Campus exchange"
                : state.listings.size() + (state.listings.size() == 1 ? " find · campus" : " finds · campus"));
        if (state.status == ListingFeedState.Status.LOADING) {
            empty.setText("Loading campus listings…");
            empty.setVisibility(View.VISIBLE);
            return;
        }
        if (state.status == ListingFeedState.Status.ERROR) {
            empty.setText(state.message);
            empty.setVisibility(View.VISIBLE);
            return;
        }
        empty.setText("The chowk is quiet. New campus finds will appear here.");
        empty.setVisibility(state.status == ListingFeedState.Status.EMPTY ? View.VISIBLE : View.GONE);
        for (Listing listing : state.listings) addListingCard(listing);
    }

    private void addListingCard(Listing item) {
        View card = LayoutInflater.from(requireContext()).inflate(R.layout.item_listing, results, false);
        ((TextView) card.findViewById(R.id.listingType)).setText(item.type.equals("RESALE") ? "FOR SALE" : "FREE / DONATE");
        ((TextView) card.findViewById(R.id.listingTitle)).setText(item.title);
        ((TextView) card.findViewById(R.id.listingMeta)).setText(item.category + " · " + item.condition);
        ((TextView) card.findViewById(R.id.listingPrice)).setText(item.price == 0 ? "FREE" : "₹" + item.price);
        ((TextView) card.findViewById(R.id.listingSeller)).setText("Listed by " + item.sellerName);
        card.setOnClickListener(v -> ((MainActivity) requireActivity()).showListing(item));
        results.addView(card);

        TextView photoStatus = card.findViewById(R.id.listingPhotoStatus);
        if (item.photoPath != null && !item.photoPath.isEmpty()) {
            photoStatus.setText(getString(R.string.photo_loading));
            ImageView image = card.findViewById(R.id.listingImage);
            photos.getDownloadUrl(item.photoPath, new ListingPhotoStorage.Callback<String>() {
                @Override public void onSuccess(String url) { ListingImageLoader.load(image, photoStatus, url); }
                @Override public void onFailure(Exception ignored) { photoStatus.setText(getString(R.string.photo_unavailable)); }
            });
        }
        card.setAlpha(0f);
        card.setTranslationY(12f);
        card.animate().alpha(1f).translationY(0f).setDuration(260).start();
    }

    private void updateFilterStyles() {
        if (root == null) return;
        int[] ids = {R.id.filterAll, R.id.filterSale, R.id.filterFree};
        for (int i = 0; i < ids.length; i++) {
            TextView chip = root.findViewById(ids[i]);
            boolean selected = getTypeFilterId(i);
            chip.setBackgroundResource(selected ? R.drawable.bg_filter_chip_selected : R.drawable.bg_filter_chip);
            chip.setTextColor(selected ? 0xFFFFFFFF : 0xFF493B2F);
        }
        int[] categoryIds = {R.id.categoryAll, R.id.categoryBooks, R.id.categoryElectronics, R.id.categoryClothing,
                R.id.categoryFurniture, R.id.categoryStationery, R.id.categorySports, R.id.categoryAccessories, R.id.categoryOthers};
        String[] categories = {"All", "Books", "Electronics", "Clothing", "Furniture", "Stationery", "Sports", "Accessories", "Others"};
        for (int i = 0; i < categoryIds.length; i++) {
            TextView chip = root.findViewById(categoryIds[i]);
            boolean selected = viewModel != null && viewModel.isCategorySelected(categories[i]);
            chip.setBackgroundResource(selected ? R.drawable.bg_category_chip_selected : R.drawable.bg_category_chip);
            chip.setTextColor(selected ? 0xFFFFFFFF : 0xFF4F483F);
        }
    }

    private boolean getTypeFilterId(int index) {
        return viewModel != null && viewModel.isTypeSelected(index);
    }

    @Override
    public void onDestroyView() {
        root = null;
        results = null;
        count = null;
        empty = null;
        super.onDestroyView();
    }
}
