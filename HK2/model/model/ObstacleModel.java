package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * MODEL — ObstacleModel
 * Manages the set of immovable obstacle blocks on the grid.
 *
 * Obstacle count scales with level: level * 2 blocks (capped at MAX_OBSTACLES).
 * Level 1 → 2 obstacles
 * Level 2 → 4 obstacles
 * Level 3 → 6 obstacles … etc.
 *
 * Additionally, addSingleObstacle() lets the controller insert one extra
 * obstacle mid-level (every N food items eaten within the same level).
 */
public class ObstacleModel {
    /** Hard cap on obstacles regardless of level (avoids filling the board). */
    public static final int MAX_OBSTACLES = 60;

    /**
     * Min distance (cells) from each grid edge where obstacles can spawn.
     * Keeps the border lane clear so the player always has an escape path.
     */
    private static final int MARGIN = 2;

    private final List<Point> obstacles;
    private final Random random;

    public ObstacleModel() {
        obstacles = new ArrayList<>();
        random = new Random();
    }

    /**
     * Generates obstacles for the given level, avoiding all currently occupied
     * cells.
     *
     * @param level      current game level (1-based)
     * @param gridWidth  grid columns
     * @param gridHeight grid rows
     * @param occupied   cells already taken (snake body + current food position)
     */
    public void generateObstacles(int level, int gridWidth, int gridHeight, List<Point> occupied) {
        obstacles.clear();

        // 16 obstacles at level 1, +6 per level, capped at MAX_OBSTACLES
        int count = Math.min(16 + (level - 1) * 6, MAX_OBSTACLES);

        for (int i = 0; i < count; i++) {
            Point candidate;
            int attempts = 0;
            do {
                // Spawn within [MARGIN, gridWidth-MARGIN) to stay away from edges
                int x = MARGIN + random.nextInt(gridWidth - MARGIN * 2);
                int y = MARGIN + random.nextInt(gridHeight - MARGIN * 2);
                candidate = new Point(x, y);
                if (++attempts > 500)
                    break; // safety: board too full
            } while (occupied.contains(candidate) || obstacles.contains(candidate));

            obstacles.add(candidate);
        }
    }

    /**
     * Adds a single new obstacle at a random free cell.
     * Used to insert mid-level obstacles after eating every N food items.
     * Does nothing silently if the MAX_OBSTACLES cap has been reached.
     *
     * @param gridWidth  grid columns
     * @param gridHeight grid rows
     * @param occupied   cells already taken (snake body + food position)
     */
    public void addSingleObstacle(int gridWidth, int gridHeight, List<Point> occupied) {
        if (obstacles.size() >= MAX_OBSTACLES)
            return;

        Point candidate;
        int attempts = 0;
        do {
            // Respect the same edge margin as generateObstacles
            int x = MARGIN + random.nextInt(gridWidth - MARGIN * 2);
            int y = MARGIN + random.nextInt(gridHeight - MARGIN * 2);
            candidate = new Point(x, y);
            if (++attempts > 300)
                return; // safety valve — grid nearly full
        } while (occupied.contains(candidate) || obstacles.contains(candidate));

        obstacles.add(candidate);
    }

    /** Removes all obstacles (called on game restart). */
    public void clear() {
        obstacles.clear();
    }

    public List<Point> getObstacles() {
        return obstacles;
    }
}
