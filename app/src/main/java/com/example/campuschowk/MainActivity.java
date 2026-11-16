package com.example.campuschowk;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity implements SplashFragment.Listener {
    private LinearLayout bottomNavigation;
    private View createNavigation;
    private boolean campusEntered;
    @Inject FirebaseAuth auth;
    private final FirebaseAuth.AuthStateListener authListener = firebaseAuth -> updateCreateNavigation();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        WindowInsetsControllerCompat bars = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.appRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bottomNavigation = findViewById(R.id.bottomNavigation);
        createNavigation = findViewById(R.id.navCreate);
        findViewById(R.id.navBrowse).setOnClickListener(v -> showBrowse());
        createNavigation.setOnClickListener(v -> showCreate());
        findViewById(R.id.navProfile).setOnClickListener(v -> showProfile());

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.screenContainer, new SplashFragment())
                    .commit();
        } else {
            campusEntered = true;
            bottomNavigation.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        auth.addAuthStateListener(authListener);
        updateCreateNavigation();
    }

    @Override
    protected void onStop() {
        auth.removeAuthStateListener(authListener);
        super.onStop();
    }

    @Override
    public void onEnterCampus() {
        campusEntered = true;
        bottomNavigation.setVisibility(View.VISIBLE);
        updateCreateNavigation();
        showBrowse();
    }

    private void updateCreateNavigation() {
        FirebaseUser user = auth.getCurrentUser();
        boolean canCreate = user != null && user.isEmailVerified();
        if (createNavigation != null) createNavigation.setVisibility(canCreate ? View.VISIBLE : View.GONE);
    }

    public void showBrowse() {
        show(new BrowseFragment());
        selectNav(R.id.navBrowse);
    }

    public void showCreate() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || !user.isEmailVerified()) {
            showLogin();
            return;
        }
        show(new CreateFragment());
        selectNav(R.id.navCreate);
    }

    public void showProfile() {
        show(new ProfileFragment());
        selectNav(R.id.navProfile);
    }

    public void showLogin() {
        show(new LoginFragment());
    }

    public void showListing(Listing listing) {
        show(ListingDetailFragment.newInstance(listing));
    }

    private void show(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.screenContainer, fragment)
                .commit();
    }

    private void selectNav(int selectedId) {
        int[] ids = {R.id.navBrowse, R.id.navCreate, R.id.navProfile};
        for (int id : ids) {
            View item = findViewById(id);
            if (item.getVisibility() != View.GONE) {
                item.setSelected(id == selectedId);
                item.setAlpha(id == selectedId ? 1f : 0.76f);
            }
        }
    }
}
