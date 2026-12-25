package com.example.assignmnet_two;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;

import java.util.ArrayList;
import java.util.Random;

/** Controls which mole is visible on the game board. */
public class GameLogic {
    private static final long MOLE_DISPLAY_TIME = 1000L;

    private int currentMoleIndex = -1;
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final ArrayList<Mole> moles = new ArrayList<>();
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private boolean isGameRunning;
    private final Context context;

    private final Runnable moleRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isGameRunning) {
                return;
            }

            // Pick a different hole so every change is visible.
            int nextIndex;
            do {
                nextIndex = random.nextInt(moles.size());
            } while (nextIndex == currentMoleIndex);

            showMole(nextIndex);
            moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
        }
    };

    public GameLogic(Context context, ArrayList<ImageView> moleImageViews,
                     TextView scoreText, TextView timerText) {
        if (moleImageViews.size() != 9) {
            throw new IllegalArgumentException("The game board needs nine holes.");
        }
        this.context = context;
        scoreTextView = scoreText;
        timerTextView = timerText;

        for (int i = 0; i < moleImageViews.size(); i++) {
            moles.add(new Mole(i, moleImageViews.get(i)));
        }

        // Run only while the game screen is visible.
        if (context instanceof LifecycleOwner) {
            Lifecycle lifecycle = ((LifecycleOwner) context).getLifecycle();
            lifecycle.addObserver((LifecycleEventObserver) (source, event) -> {
                if (event == Lifecycle.Event.ON_START) {
                    startGame();
                } else if (event == Lifecycle.Event.ON_STOP) {
                    stopMoleLoop();
                }
            });
        }
    }

    public void startGame() {
        if (isGameRunning) {
            return;
        }
        isGameRunning = true;
        startMoleLoop();
    }

    private void startMoleLoop() {
        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        isGameRunning = false;
        moleHandler.removeCallbacks(moleRunnable);
        hideMole();
    }

    private void showMole(int index) {
        hideMole();
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex != -1) {
            moles.get(currentMoleIndex).setVisible(false);
            currentMoleIndex = -1;
        }
    }
}
