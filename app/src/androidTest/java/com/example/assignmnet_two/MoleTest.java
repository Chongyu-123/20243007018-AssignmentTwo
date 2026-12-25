package com.example.assignmnet_two;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.view.View;
import android.widget.ImageView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MoleTest {
    @Test
    public void visibilityChangesOnlyTheSelectedHole() {
        try (ActivityScenario<GameActivity> scenario = ActivityScenario.launch(GameActivity.class)) {
            scenario.onActivity(activity -> {
                // Use a separate board so the live game cannot change the test images.
                View board = activity.getLayoutInflater().inflate(R.layout.activity_game, null);
                ImageView hole = board.findViewById(R.id.iv_without_mole_05);
                ImageView neighbour = board.findViewById(R.id.iv_without_mole_06);
                hole.setImageResource(R.drawable.img_with_mole);
                Mole mole = new Mole(4, hole);

                assertEquals(4, mole.getIndex());
                assertSame(hole, mole.getImageView());
                assertFalse(mole.isVisible());
                assertImage(hole, R.drawable.img_without_mole);

                mole.setVisible(true);
                assertTrue(mole.isVisible());
                assertImage(hole, R.drawable.img_with_mole);
                assertImage(neighbour, R.drawable.img_without_mole);

                mole.setVisible(false);
                assertFalse(mole.isVisible());
                assertImage(hole, R.drawable.img_without_mole);
            });
        }
    }

    private void assertImage(ImageView view, int resourceId) {
        assertEquals(View.VISIBLE, view.getVisibility());
        Bitmap expected = ((BitmapDrawable) view.getContext().getDrawable(resourceId)).getBitmap();
        Bitmap actual = ((BitmapDrawable) view.getDrawable()).getBitmap();
        assertTrue(expected.sameAs(actual));
    }
}
