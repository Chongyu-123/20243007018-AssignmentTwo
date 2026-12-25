package com.example.assignmnet_two;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.SystemClock;
import android.widget.ImageView;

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

    private int visibleHole(ActivityScenario<GameActivity> scenario) {
        int[] result = {-1};
        scenario.onActivity(activity -> {
            Bitmap mole = ((BitmapDrawable) activity.getDrawable(R.drawable.img_with_mole)).getBitmap();
            for (int i = 0; i < HOLES.length; i++) {
                ImageView hole = activity.findViewById(HOLES[i]);
                Bitmap image = ((BitmapDrawable) hole.getDrawable()).getBitmap();
                if (image.sameAs(mole)) {
                    assertEquals("More than one mole is visible", -1, result[0]);
                    result[0] = i;
                }
            }
        });
        return result[0];
    }
}
