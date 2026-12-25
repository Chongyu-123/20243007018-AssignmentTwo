package com.example.assignmnet_two;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class NavigationTest {
    @Test
    public void backReturnsToMenuAndExitsFromRoot() throws InterruptedException {
        try (ActivityScenario<MainActivity> menu = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.btn_play)).perform(click());
            onView(withId(R.id.tv_score_text)).check(matches(withText("Score: 0")));
            pressBack();
            onView(withId(R.id.btn_play)).check(matches(isDisplayed()));

            openPlayerForm(menu);
            pressBack();
            onView(withId(R.id.btn_leaderboard)).perform(click());
            onView(withText(R.string.leaderboard)).check(matches(isDisplayed()));
            pressBack();
            onView(withId(R.id.btn_play)).check(matches(isDisplayed()));

            // Android finishes the exit animation before dispatching ON_DESTROY.
            CountDownLatch destroyed = new CountDownLatch(1);
            menu.onActivity(activity -> activity.getLifecycle().addObserver(
                    (LifecycleEventObserver) (source, event) -> {
                        if (event == Lifecycle.Event.ON_DESTROY) {
                            destroyed.countDown();
                        }
                    }));
            pressBackUnconditionally();
            assertTrue("Back should finish the menu", destroyed.await(5, TimeUnit.SECONDS));
        }
    }

    @Test
    public void validSubmissionIsVisibleFromBothLeaderboardEntries() {
        try (ActivityScenario<MainActivity> menu = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.btn_leaderboard)).perform(click());
            onView(withId(R.id.tv_leaderboard_empty)).check(matches(isDisplayed()));
            pressBack();
            openPlayerForm(menu);
            onView(withId(R.id.btn_submit)).perform(click());
            onView(withId(R.id.et_playername)).check(matches(hasErrorText("Enter name")))
                    .perform(replaceText("Judy"), closeSoftKeyboard());
            onView(withId(R.id.btn_submit)).perform(click());
            onView(withId(R.id.rb_blue)).perform(click());
            onView(withId(R.id.btn_submit)).perform(click());
            onView(withId(R.id.tv_leaderboard_name1)).check(matches(withText("Judy scored:")));
            onView(withId(R.id.tv_leaderboard_score1)).check(matches(withText("16")));
            assertEquals(1, Leaderboard.getInstance().getLeaderboard().size());
            pressBack();
            onView(withId(R.id.btn_leaderboard)).perform(click());
            onView(withId(R.id.tv_leaderboard_score1)).check(matches(withText("16")));
            pressBack();
            onView(withId(R.id.btn_play)).check(matches(isDisplayed()));
        }
    }

    // The timer test covers the real countdown. Start here to isolate form navigation.
    private void openPlayerForm(ActivityScenario<MainActivity> menu) {
        menu.onActivity(activity -> activity.startActivity(
                new Intent(activity, PlayerActivity.class).putExtra(PlayerActivity.EXTRA_SCORE, 16)));
        onView(withId(R.id.tv_playerscore)).check(matches(withText("Score: 16")));
    }
}
