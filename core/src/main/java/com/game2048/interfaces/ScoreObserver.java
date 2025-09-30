package com.game2048.interfaces;

public interface ScoreObserver {
    void onScoreChanged(int currentScore, int highScore);
}
