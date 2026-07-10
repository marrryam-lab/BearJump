import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * GamePanel is the heart of the game.
 * It contains:
 * - the game loop (a Timer that "ticks" ~60 times per second)
 * - the difficulty menu screen
 * - collision checking
 * - score tracking and high score saving
 *
 * GAME FLOW :
 * MENU -> player picks Easy / Medium / Hard
 * PLAYING -> bear runs, buildings scroll, player jumps with SPACE
 * GAME_OVER -> shows score + high score, press R to go back to menu
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {

    // ---- screen settings ----
    private final int WIDTH = 1000;
    private final int HEIGHT = 600;
    private final int GROUND_Y = 400; // the "floor" the bear stands on

    // ---- game state ----
    private enum State {
        MENU, PLAYING, GAME_OVER
    }

    private State state = State.MENU;

    // ---- game objects ----
    private Bear bear;
    private ArrayList<Building> buildings;
    private Random random = new Random();

    // ---- difficulty settings (changed when player picks a level) ----
    private int buildingSpeed = 6;
    private int spawnIntervalFrames = 90; // lower = buildings appear more often
    private int minBuildingHeight = 40;
    private int maxBuildingHeight = 90;
    private String difficultyName = "Medium";

    // ---- score tracking ----
    private int score = 0;
    private int highScore = 0;
    private int frameCount = 0;

    private Timer timer;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);

        highScore = HighScoreManager.loadHighScore();

        // Timer fires every 16ms -> about 60 frames per second
        timer = new Timer(16, this);
        timer.start();
    }

    // Sets up a fresh game with the chosen difficulty
    private void startGame() {
        bear = new Bear(80, GROUND_Y - 50);
        buildings = new ArrayList<>();
        score = 0;
        frameCount = 0;
        state = State.PLAYING;
    }

    private void chooseDifficulty(String level) {
        switch (level) {
            case "Easy":
                buildingSpeed = 5;
                spawnIntervalFrames = 110;
                minBuildingHeight = 30;
                maxBuildingHeight = 60;
                difficultyName = "Easy";
                break;
            case "Hard":
                buildingSpeed = 9;
                spawnIntervalFrames = 65;
                minBuildingHeight = 50;
                maxBuildingHeight = 110;
                difficultyName = "Hard";
                break;
            default: // Medium
                buildingSpeed = 7;
                spawnIntervalFrames = 85;
                minBuildingHeight = 40;
                maxBuildingHeight = 90;
                difficultyName = "Medium";
                break;
        }
        startGame();
    }

    // ---------------- GAME LOOP ----------------
    // This method runs automatically every 16ms because of the Timer
    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == State.PLAYING) {
            updateGame();
        }
        repaint(); // tells Swing to call paintComponent() again
    }

    private void updateGame() {
        frameCount++;

        // 1. Move the bear (gravity pulls it down)
        bear.applyGravity();

        // Keep the bear from falling through the ground
        if (bear.y + bear.height > GROUND_Y) {
            bear.y = GROUND_Y - bear.height;
            bear.velocityY = 0;
        }

        // 2. Spawn new buildings at fixed intervals
        if (frameCount % spawnIntervalFrames == 0) {
            int height = minBuildingHeight + random.nextInt(maxBuildingHeight - minBuildingHeight + 1);
            int width = 40;
            buildings.add(new Building(WIDTH, GROUND_Y - height, width, height, buildingSpeed));
        }

        // 3. Move buildings, remove ones that left the screen, check collisions
        ArrayList<Building> toRemove = new ArrayList<>();
        for (Building b : buildings) {
            b.move();
            if (b.isOffScreen()) {
                toRemove.add(b);
                score++; // +1 point for every building the bear successfully passes
            }
            if (bear.getBounds().intersects(b.getBounds())) {
                gameOver();
                return;
            }
        }
        buildings.removeAll(toRemove);
    }

    private void gameOver() {
        state = State.GAME_OVER;
        SoundUtil.hitSound();
        if (score > highScore) {
            highScore = score;
            HighScoreManager.saveHighScore(highScore);
        }
    }

    // ---------------- DRAWING ----------------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // sky background
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // ground
        g.setColor(new Color(80, 160, 80));
        g.fillRect(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);

        if (state == State.MENU) {
            drawMenu(g);
        } else if (state == State.PLAYING) {
            drawGame(g);
        } else if (state == State.GAME_OVER) {
            drawGame(g);
            drawGameOver(g);
        }
    }

    private void drawMenu(Graphics g) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("BEAR JUMP", WIDTH / 2 - 90, 100);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Press 1 for EASY", WIDTH / 2 - 80, 180);
        g.drawString("Press 2 for MEDIUM", WIDTH / 2 - 80, 215);
        g.drawString("Press 3 for HARD", WIDTH / 2 - 80, 250);

        g.setFont(new Font("Arial", Font.ITALIC, 14));
        g.drawString("High Score: " + highScore, WIDTH / 2 - 50, 300);
    }

    private void drawGame(Graphics g) {
        for (Building b : buildings) {
            b.draw(g);
        }
        bear.draw(g);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 20, 30);
        g.drawString("High Score: " + highScore, 20, 55);
        g.drawString("Difficulty: " + difficultyName, 20, 80);
    }

    private void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("GAME OVER", WIDTH / 2 - 100, 150);

        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Score: " + score, WIDTH / 2 - 40, 190);
        g.drawString("High Score: " + highScore, WIDTH / 2 - 60, 220);
        g.drawString("Press R to return to Menu", WIDTH / 2 - 110, 260);
    }

    // ---------------- INPUT HANDLING ----------------
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (state == State.MENU) {
            if (key == KeyEvent.VK_1)
                chooseDifficulty("Easy");
            else if (key == KeyEvent.VK_2)
                chooseDifficulty("Medium");
            else if (key == KeyEvent.VK_3)
                chooseDifficulty("Hard");
        } else if (state == State.PLAYING) {
            if (key == KeyEvent.VK_SPACE) {
                bear.jump();
                SoundUtil.jumpSound();
            }
        } else if (state == State.GAME_OVER) {
            if (key == KeyEvent.VK_R) {
                state = State.MENU;
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
