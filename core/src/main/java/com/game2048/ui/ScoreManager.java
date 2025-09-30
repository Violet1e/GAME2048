package com.game2048.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.game2048.interfaces.ScoreObserver;

import java.util.ArrayList;
import  java.util.List;

public class ScoreManager {
    private int currentScore;
    private int highScore;

    private final List<ScoreObserver> observers = new ArrayList<>();

    private final Preferences prefs;
    private static final String PREFS_NAME = "MyGamePrefs";
    private static final String BEST_SCORE_KEY = "BestScore";
    private static ScoreManager instance;

    public ScoreManager() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        highScore = prefs.getInteger(BEST_SCORE_KEY, 0);
        currentScore = 0;
    }

    public static ScoreManager getInstance() {
        if (instance == null) {
            instance = new ScoreManager();
        }
        return instance;
    }

    // Đăng ký observer (UI, HUD,...)
    public void addObserver(ScoreObserver observer) {
        observers.add(observer);
        observer.onScoreChanged(currentScore, highScore);
    }

    // Notify tất cả observer
    private void notifyObservers() {
        for (ScoreObserver o : observers) {
            o.onScoreChanged(currentScore, highScore);
        }
    }

    public void addScore(int amount) {
        currentScore += amount;
        if (currentScore > highScore) {
            highScore = currentScore;
            prefs.putInteger(BEST_SCORE_KEY, highScore);
            prefs.flush();
        }
        notifyObservers();
    }

    public void subtractScore(int amount) {
        currentScore -= amount;
        if (currentScore < 0) currentScore = 0;
        notifyObservers();
    }

    public void resetScore() {
        currentScore = 0;
        notifyObservers();
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public int getHighScore() {
        return highScore;
    }
}
