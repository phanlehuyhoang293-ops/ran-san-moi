package model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * MODEL — GameState
 * Tracks score, level, high score, and game-lifecycle flags.
 *
 * High score persistence:
 * - Loaded from "highscore.txt" at startup via loadHighScore()
 * - Written back on game over via saveHighScore() (only if beaten)
 */
public class GameState {

    private int score;
    private int level;
    private int highScore;
    private boolean gameOver;
    private boolean running;
    private boolean paused;

    /** Path to the high-score file (relative to working directory) */
    private static final String HIGH_SCORE_FILE = "highscore.txt";

    /** Points needed to advance one level (score 0–4 = level 1, 5–9 = level 2 …) */
    public static final int SCORE_PER_LEVEL = 10;

    public GameState() {
        highScore = loadHighScore(); // read persisted record before first reset
        score = 0;
        level = 1;
        gameOver = false;
        running = false; // wait for first key press before moving
        paused = false;
    }

    /**
     * Resets all mutable state for a new game.
     * The high score is intentionally NOT reset here.
     */
    public void reset() {
        score = 0;
        level = 1;
        gameOver = false;
        running = true; // start immediately on restart
        paused = false;
    }

    /**
     * Increments the score by one and checks whether the player leveled up.
     *
     * @return true if a level-up occurred this tick
     */
    public boolean incrementScore() {
        score++;
        // Update high score in memory immediately so the HUD reflects it live
        if (score > highScore) {
            highScore = score;
        }
        int newLevel = (score / SCORE_PER_LEVEL) + 1;
        if (newLevel > level) {
            level = newLevel;
            return true; // level-up!
        }
        return false;
    }

    // ----------------------------------------------------------------
    // File I/O — High Score
    // ----------------------------------------------------------------

    /**
     * Reads the high score from the text file.
     * Returns 0 on the first run (file absent) or if the file is corrupt.
     */
    public int loadHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader(HIGH_SCORE_FILE))) {
            String line = reader.readLine();
            if (line != null && !line.isBlank()) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException e) {
            // File doesn't exist yet — normal on first run, no action needed
        } catch (NumberFormatException e) {
            System.err.println("[GameState] Invalid high-score file content; resetting to 0.");
        }
        return 0;
    }

    /**
     * Writes the new high score to disk, but only if the current score
     * exceeds the stored record.
     */
    public void saveHighScore() {
        if (score > highScore) {
            highScore = score;
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
                writer.write(String.valueOf(highScore));
            } catch (IOException e) {
                System.err.println("[GameState] Could not save high score: " + e.getMessage());
            }
        }
    }

    // ---- Getters & setters ----

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setGameOver(boolean val) {
        gameOver = val;
    }

    public void setRunning(boolean val) {
        running = val;
    }

    public void setPaused(boolean val) {
        paused = val;
    }
}
