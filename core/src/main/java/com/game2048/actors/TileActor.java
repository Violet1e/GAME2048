package com.game2048.actors;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.game2048.utils.Utilities;

public class TileActor extends Group {
    private final Image background;
    private final Label label;
    private int mValue;
    private float posX, posY;

    public TileActor(int value, float size, Skin skin, float posX, float posY) {
        this.mValue = value;
        this.posX = posX;
        this.posY = posY;
        // Create colored background
        Pixmap pixmap = new Pixmap((int)size, (int)size, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        background = new Image(new Texture(pixmap));
        pixmap.dispose();
        background.setColor(Utilities.getColorForValue(mValue));

        // Create label
        label = new Label(value == 0 ? "" : String.valueOf(value), skin);

        if (value > 4) {
            label.setColor(Color.WHITE);
        } else {
            label.setColor(Color.BLACK);
        }

        label.setFontScale(2f);
        label.setAlignment(1); // center

        background.setSize(size, size);
        label.setSize(size, size);

        addActor(background);
        addActor(label);
        setSize(size, size);
    }

    public void setValue(int mValue) {
        this.mValue = mValue;
        label.setText(mValue == 0 ? "" : String.valueOf(mValue));

        if (mValue > 4) {
            label.setColor(Color.WHITE);
        } else {
            label.setColor(Color.BLACK);
        }

        background.setColor(Utilities.getColorForValue(mValue));
    }

    public void moveTo(float x, float y, int newValue, boolean merge) {
        if (merge) {
            addAction(Actions.sequence(
                Actions.moveTo(x, y, 0.1f),
                Actions.run(() -> {
                    setValue(newValue);
                    setPosition(posX, posY);
                }),
                Actions.scaleTo(1.2f, 1.2f, 0.02f),
                Actions.scaleTo(1f, 1f, 0.02f)
            ));
        } else {
            addAction(Actions.sequence(
                Actions.moveTo(x, y, 0.1f),
                Actions.run(() -> {
                    setValue(newValue);
                    setPosition(posX, posY);
                })
            ));
        }
    }

    public void undo(float x, float y, int newValue) {
        addAction(Actions.sequence(
            Actions.run(() -> {
                setPosition(x, y);
                setValue(newValue);
            }),
            Actions.moveTo(posX, posY, 0.1f)
        ));
    }
}
