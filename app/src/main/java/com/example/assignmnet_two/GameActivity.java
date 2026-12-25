package com.example.assignmnet_two;

import android.os.Bundle;

import androidx.activity.ComponentActivity;

/** Displays the timer, score and nine mole holes. */
public class GameActivity extends ComponentActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        MainActivity.applyStatusBar(findViewById(android.R.id.content));
    }
}
