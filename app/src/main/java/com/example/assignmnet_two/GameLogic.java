package com.example.assignmnet_two;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.savedstate.SavedStateRegistry;

import java.util.ArrayList;
import java.util.Random;

/** Runs one timed round and updates the board and score. */
public class GameLogic {
    private static final long MOLE_DISPLAY_TIME = 1000L;
    private static final long GAME_DURATION = 30_000L;

    private int currentScore = 0;
    private int timeRemaining = (int) (GAME_DURATION / 1000);
    private long roundEndsAt;
    private int currentMoleIndex = -1;
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private CountDownTimer gameTimer;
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
            Mole mole = new Mole(i, moleImageViews.get(i));
            moles.add(mole);
            mole.getImageView().setOnClickListener(view -> {
                if (isGameRunning && mole.isVisible() && SystemClock.elapsedRealtime() < roundEndsAt) {
                    // Hide immediately so a second tap cannot score the same mole.
                    hideMole();
                    currentScore++;
                    updateScoreText();
                }
            });
        }

        if (context instanceof GameActivity) {
            GameActivity game = (GameActivity) context;
            restoreRound(game.getSavedStateRegistry());
            game.getLifecycle().addObserver((LifecycleEventObserver) (source, event) -> {
                if (event == Lifecycle.Event.ON_RESUME) {
                    startGame();
                } else if (event == Lifecycle.Event.ON_PAUSE) {
                    stopMoleLoop();
                    if (gameTimer != null) {
                        gameTimer.cancel();
                        gameTimer = null;
                    }
                }
            });
        }
    }

    // Save a fixed deadline so rotating the screen cannot restart the countdown.
    private void restoreRound(SavedStateRegistry registry) {
        Bundle saved = registry.consumeRestoredStateForKey("round");
        if (saved != null) {
            currentScore = saved.getInt("score");
            roundEndsAt = saved.getLong("deadline");
        }
        registry.registerSavedStateProvider("round", () -> {
            Bundle state = new Bundle();
            state.putInt("score", currentScore);
            state.putLong("deadline", roundEndsAt);
            return state;
        });
    }

    public void startGame() {
        if (isGameRunning || timeRemaining == 0) {
            return;
        }
        isGameRunning = true;
        updateScoreText();
        startTimer();
        startMoleLoop();
    }

    public void startTimer() {
        if (gameTimer != null) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (roundEndsAt == 0) {
            roundEndsAt = now + GAME_DURATION;
        }
        // Time spent away from the game still counts towards the 30 seconds.
        long remaining = Math.max(0, roundEndsAt - now);
        gameTimer = new CountDownTimer(remaining, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                // Round up so the last fraction of a second still shows 1.
                timeRemaining = (int) ((millisUntilFinished + 999) / 1000);
                timerTextView.setText(context.getString(R.string.game_time, timeRemaining));
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                stopMoleLoop();
                timerTextView.setText(context.getString(R.string.game_time, timeRemaining));
                showPlayerScreen();
            }
        };
        gameTimer.start();
    }

    private void showPlayerScreen() {
        if (!(context instanceof GameActivity)) {
            return;
        }
        GameActivity game = (GameActivity) context;
        if (game.isFinishing() || game.getLifecycle().getCurrentState() != Lifecycle.State.RESUMED) {
            return;
        }

        Intent intent = new Intent(game, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_SCORE, currentScore);
        game.startActivity(intent);
        game.finish(); // Back from the player screen returns to the main menu.
    }

    private void startMoleLoop() {
        // Show the first mole immediately on the main thread.
        moleRunnable.run();
    }

    private void stopMoleLoop() {
        isGameRunning = false;
        moleHandler.removeCallbacks(moleRunnable);
        hideMole();
        currentMoleIndex = -1;
    }

    private void showMole(int index) {
        hideMole();
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex != -1) {
            // Remember the last position until the next hole has been chosen.
            moles.get(currentMoleIndex).setVisible(false);
        }
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.game_score, currentScore));
    }
}
