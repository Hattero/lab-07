package com.example.androiduitesting;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.anything;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;

import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class MainActivityTest {

    @Rule
    public ActivityScenarioRule<MainActivity> scenario =
            new ActivityScenarioRule<MainActivity>(MainActivity.class);

    @Test
    public void testAddCity() {
        // Click on Add City button
        onView(withId(R.id.button_add)).perform(click());
        // Type "Edmonton" in the editText
        onView(withId(R.id.editText_name)).perform(ViewActions.replaceText("Edmonton"));
        // Close keyboard so it doesn't block the Confirm button
        onView(withId(R.id.editText_name)).perform(closeSoftKeyboard());
        // Click on Confirm
        onView(withId(R.id.button_confirm)).perform(click());
        // Check if text "Edmonton" is matched with any of the text displayed on the screen
        onView(withText("Edmonton")).check(matches(isDisplayed()));
    }

    @Test
    public void testClearCity() {
        // Add first city to the list
        onView(withId(R.id.button_add)).perform(click());
        onView(withId(R.id.editText_name)).perform(ViewActions.replaceText("Edmonton"));
        onView(withId(R.id.editText_name)).perform(closeSoftKeyboard());
        onView(withId(R.id.button_confirm)).perform(click());

        // Add another city to the list
        onView(withId(R.id.button_add)).perform(click());
        onView(withId(R.id.editText_name)).perform(ViewActions.replaceText("Vancouver"));
        onView(withId(R.id.editText_name)).perform(closeSoftKeyboard());
        onView(withId(R.id.button_confirm)).perform(click());

        // Clear the list
        onView(withId(R.id.button_clear)).perform(click());
        onView(withText("Edmonton")).check(doesNotExist());
        onView(withText("Vancouver")).check(doesNotExist());
    }

    @Test
    public void testListView() {
        // Add a city
        onView(withId(R.id.button_add)).perform(click());
        onView(withId(R.id.editText_name)).perform(ViewActions.replaceText("Edmonton"));
        onView(withId(R.id.editText_name)).perform(closeSoftKeyboard());
        onView(withId(R.id.button_confirm)).perform(click());

        // Check if the String at position 0 matches "Edmonton"
        onData(is(instanceOf(String.class)))
                .inAdapterView(withId(R.id.city_list))
                .atPosition(0)
                .check(matches(withText("Edmonton")));
    }

    // Helper to add a city (reuses your existing UI)
    private void addCity(String name) {
        onView(withId(R.id.button_add)).perform(click());
        onView(withId(R.id.editText_name)).perform(ViewActions.replaceText(name), closeSoftKeyboard());
        onView(withId(R.id.button_confirm)).perform(click());
    }

    // 4) Check whether the activity correctly switched
    @Test
    public void testActivitySwitchesToShowActivity() {
        addCity("Edmonton");

        // Click the first city in the list to open ShowActivity
        onData(anything())
                .inAdapterView(withId(R.id.city_list))
                .atPosition(0)
                .perform(click());

        // If ShowActivity is displayed, its TextView should be visible
        onView(withId(R.id.text_city_name)).check(matches(isDisplayed()));
    }

    // 5) Test whether the city name is consistent
    @Test
    public void testCityNameIsConsistentInShowActivity() {
        addCity("Edmonton");

        onData(anything())
                .inAdapterView(withId(R.id.city_list))
                .atPosition(0)
                .perform(click());

        onView(withId(R.id.text_city_name)).check(matches(withText("Edmonton")));
    }

    // 6) Test the "back" button
    @Test
    public void testBackButtonReturnsToMainActivity() {
        addCity("Edmonton");

        onData(anything())
                .inAdapterView(withId(R.id.city_list))
                .atPosition(0)
                .perform(click());

        onView(withId(R.id.button_back)).perform(click());

        // Back on MainActivity: verify a MainActivity view is visible
        onView(withId(R.id.button_add)).check(matches(isDisplayed()));
    }
}