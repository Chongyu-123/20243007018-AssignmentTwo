package com.example.assignmnet_two;

import android.graphics.drawable.Drawable;

/** Stores the player's details for one completed round. */
public class Player {
    private final String playerName;
    private final Drawable playerAvatar;
    private final int playerScore;

    public Player(String name, Drawable avatar, int score) {
        playerName = name;
        playerAvatar = avatar;
        playerScore = score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
