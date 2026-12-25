package com.example.assignmnet_two;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Toast;

import androidx.activity.ComponentActivity;

/** Entry screen for Whack-a-Mole. */
public class MainActivity extends ComponentActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applyStatusBar(findViewById(android.R.id.content));
    }

    static void applyStatusBar(View content) {
        // Android 15 and later draw the app behind the transparent status bar.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            content.setBackgroundColor(content.getContext().getColor(R.color.menu_purple));
            content.setOnApplyWindowInsetsListener((view, insets) -> {
                int top = insets.getInsets(WindowInsets.Type.statusBars()).top;
                view.setPadding(0, top, 0, 0);
                return insets.inset(0, top, 0, 0);
            });
        }
    }

    // XML callbacks receive a View. Delegate to the no-argument UML methods.
    public void onClickPlay(View view) {
        onClickPlay();
    }

    public void onClickLeaderboard(View view) {
        onClickLeaderboard();
    }

    public void onClickPlay() {
        startActivity(new Intent(this, GameActivity.class));
    }

    public void onClickLeaderboard() {
        Toast.makeText(this, R.string.leaderboard, Toast.LENGTH_SHORT).show();
    }
}
