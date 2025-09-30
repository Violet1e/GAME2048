package com.game2048.utils;

import com.game2048.entities.Tile;

public class GameState {
    public Tile[][] tiles;
    public int score;

    public GameState(Tile[][] tiles, int score) {
        this.tiles = tiles;
        this.score = score;
    }
}
