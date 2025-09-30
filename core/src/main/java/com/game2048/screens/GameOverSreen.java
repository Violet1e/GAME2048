package com.game2048.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.game2048.GAME2048;
import com.game2048.ui.ScoreManager;
import com.game2048.utils.Utilities;

public class GameOverSreen implements Screen {
    private Stage mStage;
    private final GAME2048 game;
    private final boolean gameState;

    public GameOverSreen(GAME2048 game, boolean state) {
        this.game = game;
        this.gameState = state;
    }
    @Override
    public void show() {
        mStage = new Stage();
        Gdx.input.setInputProcessor(mStage);

        Skin skin = Utilities.ASSETS.get("freezing-ui.json", Skin.class);

        ScoreManager scoreManager = ScoreManager.getInstance();

        Table root = new Table();
        root.setFillParent(true);
        root.center();
        mStage.addActor(root);

        Label title = new Label(gameState? "YOU WIN" : "GAME OVER", skin);
        title.setFontScale(4f);
        title.setAlignment(Align.center);

        Label scoreLabel = new Label("Score: " + scoreManager.getCurrentScore(), skin);
        scoreLabel.setAlignment(Align.center);
        scoreLabel.setFontScale(2f);

        Label bestLabel = new Label("Best: " + scoreManager.getHighScore(), skin);
        bestLabel.setAlignment(Align.center);
        bestLabel.setFontScale(2f);

        TextButton btnRestart = new TextButton("Restart", skin);
        TextButton btnExit = new TextButton("Exit", skin);

        btnRestart.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                scoreManager.resetScore();
                game.setScreen(new GameplayScreen(game));
            }
        });

        // Nút Exit
        btnExit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        root.add(title).padBottom(20).row();
        root.add(scoreLabel).padBottom(50).row();
        root.add(bestLabel).padBottom(50).row();
        root.add(btnRestart).width(200).height(50).padBottom(10).row();
        root.add(btnExit).width(200).height(50);

    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.5f, 0.5f, 0.5f, 1.f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        mStage.act(delta);
        mStage.draw();
    }

    @Override
    public void resize(int width, int height) {
        mStage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        mStage.dispose();
    }
}
