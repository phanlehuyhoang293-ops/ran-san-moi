package model;

import java.awt.Point;
import java.util.LinkedList;

/**
 * MODEL — SnakeModel
 * Manages the snake's body segments, movement direction, and growth.
 * The head is always at index 0 of the body list.
 */
public class SnakeModel {

    /** Enum representing possible movement directions */
    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private final LinkedList<Point> body; // snake body; body.getFirst() = head
    private Direction direction; // current active direction
    private Direction nextDirection; // buffered input (avoids mid-tick reversal)

    /** Starting length of the snake in segments */
    public static final int INITIAL_LENGTH = 3;

    /**
     * Constructs a snake at the given grid position, facing RIGHT.
     *
     * @param startX grid column of the head
     * @param startY grid row of the head
     */
    public SnakeModel(int startX, int startY) {
        body = new LinkedList<>();
        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;

        // Build initial segments stretching to the left from the head
        for (int i = 0; i < INITIAL_LENGTH; i++) {
            body.addLast(new Point(startX - i, startY));
        }
    }

    /**
     * Moves the snake one step in the current direction.
     * A new head is prepended and the tail is removed (net movement of one cell).
     */
    public void move() {
        direction = nextDirection; // apply buffered input

        Point head = getHead();
        Point newHead;

        // Calculate new head position
        switch (direction) {
            case UP:
                newHead = new Point(head.x, head.y - 1);
                break;
            case DOWN:
                newHead = new Point(head.x, head.y + 1);
                break;
            case LEFT:
                newHead = new Point(head.x - 1, head.y);
                break;
            case RIGHT:
                newHead = new Point(head.x + 1, head.y);
                break;
            default:
                newHead = new Point(head.x + 1, head.y);
                break;
        }

        body.addFirst(newHead);
        body.removeLast(); // remove tail (will be replaced by grow() if food was eaten)
    }

    /**
     * Grows the snake by duplicating the current tail segment.
     * Must be called AFTER move() — the duplicate tail prevents shrinkage next
     * tick.
     */
    public void grow() {
        Point tail = body.getLast();
        body.addLast(new Point(tail.x, tail.y));
    }

    /**
     * Buffers a direction change, preventing illegal 180-degree reversals.
     *
     * @param newDir the desired new direction
     */
    public void setDirection(Direction newDir) {
        if (newDir == Direction.UP && direction == Direction.DOWN)
            return;
        if (newDir == Direction.DOWN && direction == Direction.UP)
            return;
        if (newDir == Direction.LEFT && direction == Direction.RIGHT)
            return;
        if (newDir == Direction.RIGHT && direction == Direction.LEFT)
            return;
        nextDirection = newDir;
    }

    /**
     * Returns true if any body segment (excluding the head at index 0)
     * occupies the given grid point — used for self-collision detection.
     *
     * @param p grid point to test
     * @return true if p is inside the body (not counting head)
     */
    public boolean bodyContains(Point p) {
        for (int i = 1; i < body.size(); i++) {
            if (body.get(i).equals(p))
                return true;
        }
        return false;
    }

    // ---- Getters ----

    public Point getHead() {
        return body.getFirst();
    }

    public LinkedList<Point> getBody() {
        return body;
    }

    public int getLength() {
        return body.size();
    }

    public Direction getDirection() {
        return direction;
    }
}
