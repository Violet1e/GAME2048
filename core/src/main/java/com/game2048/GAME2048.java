package com.game2048;


import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.ScreenUtils;
import com.game2048.screens.GameOverSreen;
import com.game2048.screens.GameplayScreen;
import com.game2048.screens.MenuScreen;
import com.game2048.ui.ScoreManager;
import com.game2048.utils.Utilities;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class GAME2048 extends Game {

    @Override
    public void create() {
        Utilities.ASSETS = new AssetManager();
        Utilities.ASSETS.load("freezing-ui.json", Skin.class);
        Utilities.ASSETS.finishLoading();
        setScreen(new MenuScreen(this));
    }


    @Override
    public void dispose() {
        Utilities.ASSETS.dispose();
    }

    @Override
    public void resume() {
        Utilities.ASSETS.update();
    }
}
