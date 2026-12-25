package com.example.assignmnet_two;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.core.content.ContextCompat;

/** Collects the player's name and avatar after the countdown ends. */
public class PlayerActivity extends ComponentActivity {
    static final String EXTRA_SCORE = "com.example.assignmnet_two.SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        MainActivity.applyStatusBar(findViewById(android.R.id.content));

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avator);
        leaderboardInstance = Leaderboard.getInstance();
        finalScore = getIntent().getIntExtra(EXTRA_SCORE, 0);
        tv_playerscore.setText(getString(R.string.game_score, finalScore));

        // Keep the avatar choices and Submit button accessible after typing.
        et_playername.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                hideKeyboard();
                return true;
            }
            return false;
        });
        rg_avatar.setOnCheckedChangeListener((group, checkedId) -> hideKeyboard());
    }

    private void hideKeyboard() {
        InputMethodManager keyboard = getSystemService(InputMethodManager.class);
        if (keyboard != null) {
            keyboard.hideSoftInputFromWindow(et_playername.getWindowToken(), 0);
        }
    }

    public void onclickSubmit(View view) {
        if (isFinishing()) {
            return;
        }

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

        // Only submit once, even if the button is tapped twice.
        view.setEnabled(false);
        Player player = new Player(name, ContextCompat.getDrawable(this, avatar), finalScore);
        leaderboardInstance.updateLeaderboard(player);
        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }
}
