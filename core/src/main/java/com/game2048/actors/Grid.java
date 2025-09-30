package com.game2048.actors;

import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.game2048.entities.Position;
import com.game2048.entities.Tile;
import com.game2048.entities.Vector;
import com.game2048.interfaces.GameOverListener;
import com.game2048.ui.ScoreManager;
import com.game2048.utils.GameState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class Grid extends Group {
    private final ScoreManager scoreManager;
    private GameOverListener listener;
    private final int SIZE = 4;
    private final TileActor[][] tileActors = new TileActor[SIZE][SIZE];
    private Tile[][] tiles = new Tile[SIZE][SIZE];
    private final Stack<GameState> history = new Stack<>();
    private final float tileSize = 100f;
    private final float spacing = 10f;
    private final float margin = 15f;

    Vector[] directions = {
        new Vector(0, -1), // Down
        new Vector(1, 0),  // Right
        new Vector(0, 1),  // Up
        new Vector(-1, 0)  // Left
    };

    public Grid(Skin skin, ScoreManager scoreManager) {
        this.scoreManager = scoreManager;
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                float posX = margin + x * (tileSize + spacing);
                float posY = margin + y * (tileSize + spacing);
                TileActor tileActor = new TileActor(0, tileSize, skin, posX, posY);
                tileActor.setPosition(posX, posY);
                tileActor.debug();
                addActor(tileActor);
                tileActors[x][y] = tileActor;

                tiles[x][y] = new Tile(0);
            }
        }
        float large = SIZE * tileSize + (SIZE - 1) * spacing + 2 * margin;

        setSize(large, large);

        addRandomTile();
        addRandomTile();
    }

    public void setGameOverListener(GameOverListener listener) {
        this.listener = listener;
    }

    public static class Traversals {
        public List<Integer> x;
        public List<Integer> y;

        public Traversals(List<Integer> x, List<Integer> y) {
            this.x = x;
            this.y = y;
        }
    }

    public Traversals buildTraversals(Vector vector) {
        List<Integer> x = new ArrayList<>();
        List<Integer> y = new ArrayList<>();

        for (int pos = 0; pos < SIZE; pos++) {
            x.add(pos);
            y.add(pos);
        }

        if (vector.x == 1) Collections.reverse(x);
        if (vector.y == 1) Collections.reverse(y);

        return new Traversals(x, y);
    }

    private Vector getVector(int direction) {
        return directions[direction];
    }

    private void addRandomTile() {
        Position position = randomAvailablePosition();
        if (position == null) return;

        int value = Math.random() < 0.9 ? 2 : 4;
        Tile newTile = new Tile(value);
        tiles[position.x][position.y] = newTile;

        TileActor tileActor = tileActors[position.x][position.y];
        tileActor.setValue(value);
    }

    private Tile[][] copyTiles(Tile[][] src) {
        Tile[][] copy = new Tile[src.length][src[0].length];
        for (int x = 0; x < src.length; x++) {
            for (int y = 0; y < src[x].length; y++) {
                copy[x][y] = (src[x][y] != null) ? new Tile(src[x][y]) : null;
            }
        }
        return copy;
    }

    private void saveState() {
        Tile[][] snapshot = copyTiles(tiles);
        history.push(new GameState(snapshot, scoreManager.getCurrentScore()));
    }

    public void moveUp() {
        moveTiles(getVector(2));
    }

    public void moveDown() {
        moveTiles(getVector(0));
    }

    public void moveLeft() {
        moveTiles(getVector(3));
    }

    public void moveRight() {
        moveTiles(getVector(1));
    }

    public void undo() {
        if (history.isEmpty()) return;
        GameState lastState = history.pop();
        Tile[][] previousTiles = lastState.tiles;
        scoreManager.subtractScore(scoreManager.getCurrentScore() - lastState.score);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Tile current = tiles[x][y];
                Tile previous = previousTiles[x][y];

                if (!previous.isEmpty()) {
                    if (current.getValue() != previous.getValue()) {
                        TileActor tileActor = tileActors[x][y];
                        Position toPos = current.toPosition != null ? current.toPosition : new Position(x, y);
                        tileActor.undo(toPos.x * (tileSize + spacing) + margin,
                            toPos.y * (tileSize + spacing) + margin,
                             previous.getValue());

                        tileActors[toPos.x][toPos.y].setValue(previousTiles[toPos.x][toPos.y].getValue());
                    }
                } else {
                    if (!current.isEmpty()) {
                        TileActor tileActor = tileActors[x][y];
                        tileActor.setValue(previous.getValue());
                    }
                }
            }
        }
        addAction(Actions.sequence(
            Actions.delay(0.1f),
            Actions.run(() -> this.tiles = previousTiles)
        ));
    }

    private void moveTiles(Vector direction) {
        if (!move(direction)) {
            history.pop();
            return;
        }

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Tile tile = tiles[x][y];

                if (tile.toPosition == null) continue;

                TileActor tileActor = tileActors[x][y];
                tileActor.moveTo(tile.toPosition.x * (tileSize + spacing) + margin,
                    tile.toPosition.y * (tileSize + spacing) + margin, tile.getValue(), tile.getMerged());
            }
        }
        addAction(Actions.sequence(
            Actions.delay(0.14f),
            Actions.run(this::addRandomTile),
            Actions.run(this::checkGameOver)
        ));
    }

    private void prepareMove() {
        saveState();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                tiles[x][y].setMerged(false);
                tiles[x][y].toPosition = new Position(x, y);
            }
        }
    }

    private boolean move(Vector direction) {
        prepareMove();
        boolean moved = false;

        Traversals traversals = buildTraversals(direction);

        for (int x : traversals.x) {
            for (int y : traversals.y) {
                Tile currentTile = tiles[x][y];
                if (currentTile.isEmpty()) continue;

                Position currentPosition = new Position(x, y);

                // Tìm vị trí rỗng gần nhất để đi đến
                Position targetPosition = findPreEmptyPosition(direction, currentPosition);
                if (targetPosition == null) {
                    targetPosition = currentPosition;
                }

                // Tìm tile kế tiếp để kiểm tra merge
                Position nextPosition = findNextPosition(direction, currentPosition);

                // Merge nếu có thể
                if (nextPosition != null) {
                    Tile nextTile = tiles[nextPosition.x][nextPosition.y];

                    if (currentTile.getValue() == nextTile.getValue()) {
                        // Ưu tiên gộp ở targetPosition nếu khác current
                        Position mergePosition = targetPosition.equals(currentPosition)
                            ? currentPosition
                            : targetPosition;

                        Tile mergedTile = tiles[mergePosition.x][mergePosition.y];
                        mergedTile.setValue(currentTile.getValue() * 2);
                        scoreManager.addScore(mergedTile.getValue());
                        mergedTile.setMerged(true);
                        currentTile.toPosition = mergePosition;
                        nextTile.toPosition = mergePosition;

                        // Clear current và next
                        if (!mergePosition.equals(currentPosition)) {
                            tiles[currentPosition.x][currentPosition.y].setValue(0);
                        }
                        tiles[nextPosition.x][nextPosition.y].setValue(0);

                        moved = true;
                        continue;
                    }
                }

                // Nếu không merge nhưng có thể di chuyển
                if (!targetPosition.equals(currentPosition)) {
                    currentTile.toPosition = targetPosition;
                    tiles[targetPosition.x][targetPosition.y].setValue(currentTile.getValue());
                    tiles[currentPosition.x][currentPosition.y].setValue(0);

                    moved = true;
                }
            }
        }
        return moved;
    }

    private Position findPreEmptyPosition(Vector direction, Position position) {
        Position current = new Position(position);
        Position lastEmpty = null;

        while (true) {
            current.x += direction.x;
            current.y += direction.y;

            if (!withinBounds(current)) {
                break;
            }

            if (!tiles[current.x][current.y].isEmpty()) {
                break;
            }

            lastEmpty = new Position(current);
        }

        return lastEmpty;
    }

    private Position findNextPosition(Vector direction, Position position) {
        Position newPosition = new Position(position);

        do {
            newPosition.x -= direction.x;
            newPosition.y -= direction.y;
            if (!withinBounds(newPosition)) {
                return null;
            }
        } while (tiles[newPosition.x][newPosition.y].isEmpty());

        return newPosition;
    }

    private boolean withinBounds(Position position) {
        return position.x >= 0 && position.x < SIZE && position.y >= 0 && position.y < SIZE;
    }

    private Position randomAvailablePosition() {
        List<Position> availablePositions = new ArrayList<>();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                if (tiles[x][y].isEmpty()) {
                    availablePositions.add(new Position(x, y));
                }
            }
        }
        if (availablePositions.isEmpty()) return null;
        Collections.shuffle(availablePositions);
        return availablePositions.get(0);
    }

    private boolean tileMatchesAvailable() {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Tile currentTile = tiles[x][y];
                if (currentTile.isEmpty()) return true;

                for (Vector direction : directions) {
                    Position newPosition = new Position(x + direction.x, y + direction.y);
                    if (withinBounds(newPosition) &&
                        tiles[newPosition.x][newPosition.y].getValue() == currentTile.getValue()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isWin() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Tile tile = tiles[row][col];
                if (tile != null && tile.getValue() == 2048) {
                    return true;
                }
            }
        }
        return false;
    }

    private void checkGameOver() {
        if (!tileMatchesAvailable()) {
            if (listener != null) listener.onGameOver(false);
            return;
        }
        if (isWin()) {
            if (listener != null) listener.onGameOver(true);
        }
    }
}
