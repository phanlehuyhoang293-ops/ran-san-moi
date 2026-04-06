package model;

import java.awt.Point;
import java.util.List;
import java.util.Random;

/**
 * MODEL — FoodModel
 * Manages the single food item on the board.
 * Spawns at a random empty grid cell each time the snake eats.
 */
public class FoodModel {

    private Point position;
    private final Random random;

    public FoodModel() {
        random = new Random();
    }

    /**
     * Spawns food at a random grid cell not already occupied by the snake or
     * obstacles.
     * Loops until a free cell is found (safe because the grid is always mostly
     * empty).
     *
     * @param gridWidth  number of columns in the grid
     * @param gridHeight number of rows in the grid
     * @param occupied   list of already-occupied grid points
     */
    public void spawn(int gridWidth, int gridHeight, List<Point> occupied) {
        Point candidate;
        do {
            int x = random.nextInt(gridWidth);
            int y = random.nextInt(gridHeight);
            candidate = new Point(x, y);
        } while (occupied.contains(candidate));

        position = candidate;
    }

    public Point getPosition() {
        return position;
    }
}
