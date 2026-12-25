package com.example.assignmnet_two;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import java.util.ArrayList;

public class LeaderboardTest {
    @Test
    public void keepsTheBestFiveInOrderAndPreservesEarlierTies() {
        Leaderboard board = Leaderboard.getInstance();
        assertSame(board, Leaderboard.getInstance());
        int[] scores = {2, 7, 0, 5, 7, 9, 2, 1};
        for (int i = 0; i < scores.length; i++) {
            board.updateLeaderboard(new Player("Player " + i, null, scores[i]));
        }

        ArrayList<Player> top = board.getLeaderboard();
        assertEquals(5, top.size());
        int[] expected = {5, 1, 4, 3, 0};
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Player " + expected[i], top.get(i).getPlayerName());
            assertEquals(scores[expected[i]], top.get(i).getPlayerScore());
        }

        top.clear();
        assertEquals(5, board.getLeaderboard().size());
    }
}
