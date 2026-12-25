package com.example.assignmnet_two;

import java.util.ArrayList;
import java.util.Comparator;

/** Shares the five highest scores across activities while the app is running. */
public class Leaderboard {
    private static final int MAX_LEADERBOARD_SIZE = 5;
    private static final Leaderboard leaderboardInstance = new Leaderboard();
    private final ArrayList<Player> leaderboard = new ArrayList<>();

    private Leaderboard() {
    }

    public static Leaderboard getInstance() {
        return leaderboardInstance;
    }

    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);
        // Stable sorting keeps earlier entries ahead when scores are equal.
        leaderboard.sort(Comparator.comparingInt(Player::getPlayerScore).reversed());

        if (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(MAX_LEADERBOARD_SIZE);
        }
    }

    public ArrayList<Player> getLeaderboard() {
        // Callers can change their copy without affecting the rankings.
        return new ArrayList<>(leaderboard);
    }
}
