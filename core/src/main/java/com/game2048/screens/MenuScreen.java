package com.game2048.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.game2048.GAME2048;
import com.game2048.ui.ScoreManager;
import com.game2048.utils.Utilities;

public class MenuScreen implements Screen {
    private Stage mStage;
    private GAME2048 game;
    private Skin skin;


    public MenuScreen(GAME2048 game) {
        this.game = game;
        mStage = new Stage();
        Gdx.input.setInputProcessor(mStage);

        skin = Utilities.ASSETS.get("freezing-ui.json", Skin.class);

        // Tạo Table để căn chỉnh layout
        Table table = new Table();
        table.setFillParent(true);
        mStage.addActor(table);

        // Nút Play
        TextButton playButton = new TextButton("Play", skin);
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameplayScreen(game));
            }
        });

        // Nút Exit
        TextButton exitButton = new TextButton("Exit", skin);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // Thêm nút vào Table
        table.add(playButton).pad(10).row();
        table.add(exitButton).pad(10);
    }
    @Override
    public void show() {

    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        mStage.act(delta);
        mStage.draw();
    }

    @Override
    public void resize(int i, int i1) {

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
        skin.dispose();
    }
}
