package com.example.assignmnet_two;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.ComponentActivity;

import java.util.ArrayList;

/** Displays the timer, score and nine mole holes. */
public class GameActivity extends ComponentActivity {
    private GameLogic gameLogic;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        MainActivity.applyStatusBar(findViewById(android.R.id.content));

        // Keep the board in row order, from top left to bottom right.
        int[] holeIds = {
                R.id.iv_without_mole_01, R.id.v_without_mole_02, R.id.iv_without_mole_03,
                R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
                R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
        };
        ArrayList<ImageView> moleImageViews = new ArrayList<>();
        for (int id : holeIds) {
            moleImageViews.add(findViewById(id));
        }

        gameLogic = new GameLogic(this, moleImageViews,
                findViewById(R.id.tv_score_text), findViewById(R.id.tv_timer_text));
    }
}
