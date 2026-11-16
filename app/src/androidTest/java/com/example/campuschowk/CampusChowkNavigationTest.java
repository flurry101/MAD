package com.example.campuschowk;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;
import com.google.firebase.auth.FirebaseAuth;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import dagger.hilt.android.testing.HiltAndroidRule;
import dagger.hilt.android.testing.HiltAndroidTest;

@HiltAndroidTest
@RunWith(AndroidJUnit4.class)
public class CampusChowkNavigationTest {
    @Rule(order = 0) public final HiltAndroidRule hilt = new HiltAndroidRule(this);
    @Rule(order = 1) public final ActivityTestRule<MainActivity> activity =
            new ActivityTestRule<>(MainActivity.class, true, false);

    @Before public void setUp() {
        hilt.inject();
        FirebaseAuth.getInstance().signOut();
    }

    @Test public void browseProfileAndEmailSignupNavigationAreAvailable() {
        activity.launchActivity(null);

        onView(withId(R.id.enterCampus)).perform(click());
        onView(withId(R.id.searchListings)).check(matches(isDisplayed()));

        onView(withId(R.id.navProfile)).perform(click());
        onView(withId(R.id.profileAuthAction)).perform(click());
        onView(withId(R.id.authGoogle)).check(matches(isDisplayed()));
        onView(withId(R.id.authSwitch)).perform(click());
        onView(withId(R.id.authSubmit)).check(matches(withText("Create account")));
    }

    @Test public void signupFormShowsEmailPasswordAndGoogleOptions() {
        activity.launchActivity(null);
        onView(withId(R.id.enterCampus)).perform(click());
        onView(withId(R.id.navProfile)).perform(click());
        onView(withId(R.id.profileAuthAction)).perform(click());
        onView(withId(R.id.authSwitch)).perform(click());

        onView(withId(R.id.authEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.authPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.authGoogle)).check(matches(isDisplayed()));
        onView(withId(R.id.authSubmit)).check(matches(withText("Create account")));
    }
}
