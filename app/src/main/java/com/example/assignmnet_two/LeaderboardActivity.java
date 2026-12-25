package com.example.assignmnet_two;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.ComponentActivity;

import java.util.ArrayList;

/** Displays the top five scores from the current app session. */
public class LeaderboardActivity extends ComponentActivity {
    private Leaderboard leaderboardInstance;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);
        MainActivity.applyStatusBar(findViewById(android.R.id.content));

        leaderboardInstance = Leaderboard.getInstance();
        ArrayList<Player> players = leaderboardInstance.getLeaderboard();
        LinearLayout rows = findViewById(R.id.leaderboard_rows);

        // Each row contains an avatar, the player's name and their score.
        int[][] rowIds = {
                {R.id.iv_leaderboard_avatar1, R.id.tv_leaderboard_name1, R.id.tv_leaderboard_score1},
                {R.id.iv_leaderboard_avatar2, R.id.tv_leaderboard_name2, R.id.tv_leaderboard_score2},
                {R.id.iv_leaderboard_avatar3, R.id.tv_leaderboard_name3, R.id.tv_leaderboard_score3},
                {R.id.iv_leaderboard_avatar4, R.id.tv_leaderboard_name4, R.id.tv_leaderboard_score4},
                {R.id.iv_leaderboard_avatar5, R.id.tv_leaderboard_name5, R.id.tv_leaderboard_score5}
        };

        for (int i = 0; i < rowIds.length; i++) {
            if (i >= players.size()) {
                rows.getChildAt(i).setVisibility(View.GONE);
                continue;
            }

            Player player = players.get(i);
            ImageView avatar = findViewById(rowIds[i][0]);
            TextView name = findViewById(rowIds[i][1]);
            TextView score = findViewById(rowIds[i][2]);
            avatar.setImageDrawable(player.getPlayerAvatar());
            name.setText(getString(R.string.leaderboard_name, player.getPlayerName()));
            score.setText(String.valueOf(player.getPlayerScore()));
        }

        if (players.isEmpty()) {
            findViewById(R.id.tv_leaderboard_empty).setVisibility(View.VISIBLE);
        }
    }
}
