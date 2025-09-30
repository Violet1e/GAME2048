package com.game2048.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.game2048.GAME2048;
import com.game2048.actors.Grid;
import com.game2048.interfaces.GameOverListener;
import com.game2048.ui.ScoreHUD;
import com.game2048.ui.ScoreManager;
import com.game2048.utils.Utilities;

public class GameplayScreen implements Screen, GameOverListener {
    private Stage mStage;
    private GAME2048 game;

    private Table pauseMenu;
    private boolean isPaused = false;

    public GameplayScreen(GAME2048 game) {
        this.game = game;
    }


    @Override
    public void show() {
        mStage = new Stage();

        Skin skin = Utilities.ASSETS.get("freezing-ui.json", Skin.class);

        ScoreHUD scoreHUD = new ScoreHUD(skin);

        ScoreManager scoreManager = ScoreManager.getInstance();

        scoreManager.addObserver(scoreHUD);

        mStage.addActor(scoreHUD.getScoreLabel());
        mStage.addActor(scoreHUD.getHighScoreLabel());

        Grid grid = new Grid(skin, scoreManager);
        grid.setGameOverListener(this);
        grid.debug();
        grid.setPosition(240, 360, 1);

        mStage.addActor(grid);

        TextButton undoButton = new TextButton("Undo", skin);
        undoButton.setPosition(240, 60, 1);

        undoButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                grid.undo();
            }
        });

        mStage.addActor(undoButton);

        InputMultiplexer multiplexer = new InputMultiplexer();

        GestureDetector gestureDetector = new GestureDetector(new GestureDetector.GestureAdapter() {
            @Override
            public boolean fling(float velocityX, float velocityY, int button) {
                if (Math.abs(velocityX) > Math.abs(velocityY)) {
                    if (velocityX > 0) {
                        Gdx.app.log("Swipe", "RIGHT");
                        grid.moveRight();
                    } else {
                        Gdx.app.log("Swipe", "LEFT");
                        grid.moveLeft();
                    }
                } else {
                    if (velocityY > 0) {
                        Gdx.app.log("Swipe", "DOWN");
                        grid.moveDown();
                    } else {
                        Gdx.app.log("Swipe", "UP");
                        grid.moveUp();
                    }
                }
                return true;
            }
        });

        InputAdapter keyProcessor = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                switch (keycode) {
                    case Input.Keys.UP:
                        Gdx.app.log("Key", "UP");
                        grid.moveUp();
                        break;
                    case Input.Keys.DOWN:
                        Gdx.app.log("Key", "DOWN");
                        grid.moveDown();
                        break;
                    case Input.Keys.LEFT:
                        Gdx.app.log("Key", "LEFT");
                        grid.moveLeft();
                        break;
                    case Input.Keys.RIGHT:
                        Gdx.app.log("Key", "RIGHT");
                        grid.moveRight();
                        break;
                }
                return true;
            }
        };

        TextButton pauseButton = new TextButton("Pause", skin);
        pauseButton.setPosition(Gdx.graphics.getWidth() - 120, Gdx.graphics.getHeight() - 60);
        pauseButton.setSize(100, 40);
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                togglePauseMenu();
            }
        });
        mStage.addActor(pauseButton);

        pauseMenu = new Table();
        pauseMenu.setFillParent(true);
        pauseMenu.center();
        pauseMenu.setVisible(false);

        Label title = new Label("PAUSED", skin);
        TextButton continueBtn = new TextButton("Continue", skin);
        TextButton newGameBtn = new TextButton("New Game", skin);
        TextButton exitBtn = new TextButton("Exit", skin);

        continueBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                togglePauseMenu();
            }
        });

        newGameBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                scoreManager.resetScore();
                togglePauseMenu();
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        pauseMenu.add(title).padBottom(20).row();
        pauseMenu.add(continueBtn).width(200).height(50).padBottom(10).row();
        pauseMenu.add(newGameBtn).width(200).height(50).padBottom(10).row();
        pauseMenu.add(exitBtn).width(200).height(50);

        mStage.addActor(pauseMenu);

        multiplexer.addProcessor(gestureDetector);
        multiplexer.addProcessor(keyProcessor);
        multiplexer.addProcessor(mStage);

        Gdx.input.setInputProcessor(multiplexer);
    }

    private void togglePauseMenu() {
        isPaused = !isPaused;
        pauseMenu.setVisible(isPaused);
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

    @Override
    public void onGameOver(boolean won) {
        game.setScreen(new GameOverSreen(game, won));
    }
}
