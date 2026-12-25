package com.example.assignmnet_two;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;

/** Collects the player's name and avatar after the countdown ends. */
public class PlayerActivity extends ComponentActivity {
    static final String EXTRA_SCORE = "com.example.assignmnet_two.SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        MainActivity.applyStatusBar(findViewById(android.R.id.content));

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avator);
        finalScore = getIntent().getIntExtra(EXTRA_SCORE, 0);
        tv_playerscore.setText(getString(R.string.game_score, finalScore));
    }

    public void onclickSubmit(View view) {
        String name = et_playername.getText().toString().trim();
        if (name.isEmpty()) {
            et_playername.setError(getString(R.string.enter_name));
            et_playername.requestFocus();
            return;
        }

        int selected = rg_avatar.getCheckedRadioButtonId();
        int avatar;
        if (selected == R.id.rb_grey) {
            avatar = R.drawable.img_grey_mole;
        } else if (selected == R.id.rb_blue) {
            avatar = R.drawable.img_blue_mole;
        } else if (selected == R.id.rb_orange) {
            avatar = R.drawable.img_orange_mole;
        } else if (selected == R.id.rb_green) {
            avatar = R.drawable.img_green_mole;
        } else if (selected == R.id.rb_purple) {
            avatar = R.drawable.img_purple_mole;
        } else if (selected == R.id.rb_pink) {
            avatar = R.drawable.img_pink_mole;
        } else {
            Toast.makeText(this, R.string.choose_avatar, Toast.LENGTH_SHORT).show();
            return;
        }

        Player player = new Player(name, getDrawable(avatar), finalScore);
        // Preview the entry until the leaderboard is connected.
        String preview = getString(R.string.player_preview,
                player.getPlayerName(), player.getPlayerScore());
        Toast.makeText(this, preview, Toast.LENGTH_SHORT).show();
    }
}
