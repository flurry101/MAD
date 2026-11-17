package com.example.campuschowk;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.campuschowk.data.ListingRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.inject.Inject;

@HiltViewModel
public final class ListingFeedViewModel extends ViewModel {
    private static final int MAX_RESULTS = 50;
    private final ListingRepository repository;
    private final MutableLiveData<ListingFeedState> state =
            new MutableLiveData<>(ListingFeedState.loading());
    private final ListingRepository.Subscription subscription;
    private List<Listing> allListings = new ArrayList<>();
    private String query = "";
    private String type = "All Items";
    private String category = "All";
    private String sort = "Newest";

    @Inject
    public ListingFeedViewModel(ListingRepository repository) {
        this.repository = repository;
        this.subscription = repository.observePublicListings(new ListingRepository.Callback<List<Listing>>() {
            @Override public void onSuccess(List<Listing> listings) {
                allListings = new ArrayList<>(listings);
                publishFiltered();
            }

            @Override public void onFailure(Exception error) {
                state.postValue(ListingFeedState.error("Campus listings could not load. Check your connection and try again."));
            }
        });
    }

    public LiveData<ListingFeedState> state() { return state; }

    public void setQuery(String value) {
        query = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        publishFiltered();
    }

    public void setType(String value) {
        type = value == null ? "All Items" : value;
        publishFiltered();
    }

    public void setCategory(String value) {
        category = value == null ? "All" : value;
        publishFiltered();
    }

    public void setSort(String value) {
        if ("Newest".equals(value) || "Price ↑".equals(value) || "Price ↓".equals(value)) {
            sort = value;
            publishFiltered();
        }
    }

    public String sortLabel() { return sort; }

    public boolean isTypeSelected(int index) {
        String[] values = {"All Items", "For Sale", "Free / Donate"};
        return index >= 0 && index < values.length && values[index].equals(type);
    }

    public boolean isCategorySelected(String value) {
        return category.equals(value);
    }

    private void publishFiltered() {
        List<Listing> filtered = new ArrayList<>();
        for (Listing item : allListings) {
            boolean textMatch = query.isEmpty() ||
                    (safe(item.title) + " " + safe(item.description) + " " + safe(item.category))
                            .toLowerCase(Locale.ROOT).contains(query);
            boolean typeMatch = type.equals("All Items") ||
                    (type.equals("For Sale") && "RESALE".equals(item.type)) ||
                    (type.equals("Free / Donate") && "DONATION".equals(item.type));
            boolean categoryMatch = category.equals("All") || category.equals(item.category);
            if (textMatch && typeMatch && categoryMatch) {
                filtered.add(item);
                if (filtered.size() == MAX_RESULTS) break;
            }
        }
        if ("Price ↑".equals(sort)) {
            filtered.sort((left, right) -> Integer.compare(left.price, right.price));
        } else if ("Price ↓".equals(sort)) {
            filtered.sort((left, right) -> Integer.compare(right.price, left.price));
        }
        state.setValue(ListingFeedState.content(filtered));
    }

    private String safe(String value) { return value == null ? "" : value; }

    void cancelFeedSubscription() {
        subscription.cancel();
    }

    @Override
    protected void onCleared() {
        cancelFeedSubscription();
    }
}
