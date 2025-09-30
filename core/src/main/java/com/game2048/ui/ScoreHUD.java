package com.game2048.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.game2048.interfaces.ScoreObserver;

public class ScoreHUD implements ScoreObserver {
    private Label scoreLabel;
    private Label highScoreLabel;

    public ScoreHUD(Skin skin) {
        scoreLabel = new Label("Score: 0", skin);
        scoreLabel.setPosition(40, 620);
        scoreLabel.setFontScale(2f);

        highScoreLabel = new Label("Best: 0", skin);
        highScoreLabel.setPosition(280, 620);
        highScoreLabel.setFontScale(2f);
    }

    public Label getScoreLabel() { return scoreLabel; }
    public Label getHighScoreLabel() { return highScoreLabel; }

    @Override
    public void onScoreChanged(int currentScore, int highScore) {
        scoreLabel.setText("Score: " + currentScore);
        highScoreLabel.setText("Best: " + highScore);
    }
}
