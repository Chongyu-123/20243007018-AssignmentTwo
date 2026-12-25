package com.example.assignmnet_two;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class GameLogicTest {
    private static final int[] HOLES = {
            R.id.iv_without_mole_01, R.id.v_without_mole_02, R.id.iv_without_mole_03,
            R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
            R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
    };

    @Test
    public void oneMoleMovesAndStopsWithTheScreen() {
        try (ActivityScenario<GameActivity> scenario = ActivityScenario.launch(GameActivity.class)) {
            int first = visibleHole(scenario);
            assertTrue(first >= 0);

            // Poll on the test thread, leaving the main thread free to move the mole.
            long deadline = SystemClock.uptimeMillis() + 3000;
            int next = first;
            while (next == first && SystemClock.uptimeMillis() < deadline) {
                SystemClock.sleep(100);
                next = visibleHole(scenario);
            }
            assertTrue(next >= 0 && next != first);

            scenario.moveToState(Lifecycle.State.CREATED);
            assertEquals(-1, visibleHole(scenario));
            SystemClock.sleep(1200);
            assertEquals(-1, visibleHole(scenario));

            scenario.moveToState(Lifecycle.State.RESUMED);
            assertTrue(visibleHole(scenario) >= 0);
        }
    }

    @Test
    public void onlyVisibleMolesScoreAndEachHitCountsOnce() {
        try (ActivityScenario<GameActivity> scenario = ActivityScenario.launch(GameActivity.class)) {
            scenario.onActivity(activity -> {
                TextView score = activity.findViewById(R.id.tv_score_text);
                int first = visibleHole(activity);
                assertTrue(first >= 0);
                activity.findViewById(HOLES[(first + 1) % HOLES.length]).performClick();
                assertEquals("Score: 0", score.getText().toString());
                assertEquals(first, visibleHole(activity));

                ImageView target = activity.findViewById(HOLES[first]);
                target.performClick();
                assertEquals(-1, visibleHole(activity));
                target.performClick();
                assertEquals("Score: 1", score.getText().toString());
            });

            SystemClock.sleep(1200);
            scenario.onActivity(activity -> {
                int next = visibleHole(activity);
                assertTrue(next >= 0);
                activity.findViewById(HOLES[next]).performClick();
                TextView score = activity.findViewById(R.id.tv_score_text);
                assertEquals("Score: 2", score.getText().toString());
            });
        }
    }

    @Test
    public void roundSurvivesRecreationAndSendsTheFinalScoreAfterThirtySeconds() {
        try (ActivityScenario<GameActivity> scenario = ActivityScenario.launch(GameActivity.class)) {
            scenario.onActivity(activity -> {
                TextView timer = activity.findViewById(R.id.tv_timer_text);
                assertEquals("Time: 30", timer.getText().toString());
                int first = visibleHole(activity);
                assertTrue(first >= 0);
                activity.findViewById(HOLES[first]).performClick();
            });

            // Wait on the test thread while the real countdown runs.
            SystemClock.sleep(5000);
            scenario.recreate();
            SystemClock.sleep(10_000);
            scenario.onActivity(activity -> {
                TextView timer = activity.findViewById(R.id.tv_timer_text);
                int seconds = Integer.parseInt(timer.getText().toString().substring("Time: ".length()));
                assertTrue(seconds >= 11 && seconds <= 16);
                TextView score = activity.findViewById(R.id.tv_score_text);
                assertEquals("Score: 1", score.getText().toString());
                assertTrue(visibleHole(activity) >= 0);
            });

            SystemClock.sleep(16_500);
            // The finished game leaves the back stack and the player form owns the score.
            onView(withId(R.id.tv_playerscore)).check(matches(withText("Score: 1")));
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
            pressBackUnconditionally();
        }
    }

    private int visibleHole(ActivityScenario<GameActivity> scenario) {
        int[] result = {-1};
        scenario.onActivity(activity -> result[0] = visibleHole(activity));
        return result[0];
    }

    private int visibleHole(GameActivity activity) {
        int result = -1;
        Bitmap mole = ((BitmapDrawable) activity.getDrawable(R.drawable.img_with_mole)).getBitmap();
        for (int i = 0; i < HOLES.length; i++) {
            ImageView hole = activity.findViewById(HOLES[i]);
            Bitmap image = ((BitmapDrawable) hole.getDrawable()).getBitmap();
            if (image.sameAs(mole)) {
                assertEquals("More than one mole is visible", -1, result);
                result = i;
            }
        }
        return result;
    }
}
