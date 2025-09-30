package com.game2048.utils;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;

public class Utilities {
    public static AssetManager ASSETS;

    public static Color getColorForValue(int value) {
        switch (value) {
            case 2: return Color.valueOf("#eee4da");
            case 4: return Color.valueOf("#ede0c8");
            case 8: return Color.valueOf("#f2b179");
            case 16: return Color.valueOf("#f59563");
            case 32: return Color.valueOf("#f67c5f");
            case 64: return Color.valueOf("#f65e3b");
            case 128: return Color.valueOf("#edcf72");
            case 256: return Color.valueOf("#edcc61");
            case 512: return Color.valueOf("#edc850");
            case 1024: return Color.valueOf("#edc53f");
            case 2048: return Color.valueOf("#edc22e");
            default: return Color.valueOf("#ffffff00");
        }
    }
}
