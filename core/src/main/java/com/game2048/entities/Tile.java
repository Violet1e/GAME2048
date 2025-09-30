package com.game2048.entities;

public class Tile {
    private int mValue;
    private boolean merged;

    public Position toPosition;

    public Tile(int value) {
        this.mValue = value;
        this.merged = false;
        this.toPosition = null;
    }

    public Tile(Tile other) {
        this.mValue = other.mValue;
        this.merged = other.merged;
        this.toPosition = (other.toPosition != null) ? new Position(other.toPosition) : null;
    }

    public int getValue() {
        return mValue;
    }

    public boolean getMerged() {
        return merged;
    }

    public void setValue(int value) {
        this.mValue = value;
    }

    public boolean isEmpty() {
        return mValue == 0;
    }

    public void setMerged(boolean merged) {
        this.merged = merged;
    }
}
