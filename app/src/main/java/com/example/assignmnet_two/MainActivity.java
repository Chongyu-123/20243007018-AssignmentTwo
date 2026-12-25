package com.example.assignmnet_two;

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

        // Android 15 and later draw the app behind the transparent status bar.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            View content = findViewById(android.R.id.content);
            content.setBackgroundColor(getColor(R.color.menu_purple));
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
        Toast.makeText(this, R.string.play_game, Toast.LENGTH_SHORT).show();
    }

    public void onClickLeaderboard() {
        Toast.makeText(this, R.string.leaderboard, Toast.LENGTH_SHORT).show();
    }
}
