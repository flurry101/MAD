package com.example.campuschowk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.net.Uri;
import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.example.campuschowk.data.ListingRepository;
import com.google.firebase.auth.FirebaseUser;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ListingFeedViewModelTest {
    @Rule public final InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private FakeRepository repository;
    private ListingFeedViewModel viewModel;

    @Before public void setUp() {
        repository = new FakeRepository();
        viewModel = new ListingFeedViewModel(repository);
    }

    @Test public void filtersSearchTypeAndCategoryTogether() {
        Listing book = listing("book-1", "Algorithms", "Books", "RESALE");
        Listing lamp = listing("lamp-1", "Desk lamp", "Electronics", "DONATION");
        repository.callback.onSuccess(Arrays.asList(book, lamp));

        viewModel.setQuery("ALGO");
        viewModel.setType("For Sale");
        viewModel.setCategory("Books");

        ListingFeedState state = viewModel.state().getValue();
        assertEquals(ListingFeedState.Status.CONTENT, state.status);
        assertEquals(1, state.listings.size());
        assertEquals("book-1", state.listings.get(0).id);
    }

    @Test public void noMatchesProduceEmptyState() {
        repository.callback.onSuccess(Collections.singletonList(
                listing("book-1", "Algorithms", "Books", "RESALE")));
        viewModel.setQuery("no match");

        assertEquals(ListingFeedState.Status.EMPTY, viewModel.state().getValue().status);
    }

    @Test public void sourceErrorProducesReadableErrorState() {
        repository.callback.onFailure(new IllegalStateException("offline"));

        assertEquals(ListingFeedState.Status.ERROR, viewModel.state().getValue().status);
        assertFalse(viewModel.state().getValue().message.isEmpty());
    }

    @Test public void clearingViewModelCancelsFeedSubscription() {
        viewModel.cancelFeedSubscription();
        assertTrue(repository.cancelled);
    }

    private Listing listing(String id, String title, String category, String type) {
        return new Listing(id, title, "Good condition", category, "Good", type, 10,
                "", "Campus member", "owner", true);
    }

    private static final class FakeRepository implements ListingRepository {
        Callback<List<Listing>> callback;
        boolean cancelled;

        @Override public Subscription observePublicListings(Callback<List<Listing>> callback) {
            this.callback = callback;
            return () -> cancelled = true;
        }
        @Override public void createListing(FirebaseUser user, String title, String description,
                String category, String condition, String type, int price, Uri photo, Callback<String> callback) {}
        @Override public void getSellerEmail(String listingId, Callback<String> callback) {}
        @Override public void requestDonation(Listing listing, FirebaseUser buyer, Callback<Void> callback) {}
    }
}
