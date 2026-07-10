import java.awt.*;

/**
 * The Bear is our player.
 * It has a position (x, y), a vertical speed (velocityY),
 * and it falls down due to "gravity" unless it jumps.
 *
 * This is the easiest class to explain:
 * - jump() gives the bear an upward speed
 * - applyGravity() pulls it back down every frame
 * - draw() just paints a simple bear shape on screen
 */
public class Bear {

    public int x, y;          // position on screen
    public int width = 50, height = 50;
    public double velocityY = 0;   // current vertical speed
    public double gravity = 0.6;   // how fast it falls (tweak for difficulty)
    public double jumpStrength = -10; // negative = moves up

    public Bear(int startX, int startY) {
        this.x = startX;
        this.y = startY;
    }

    // Called every frame to simulate falling
    public void applyGravity() {
        velocityY += gravity;
        y += velocityY;
    }

    // Called when the player presses SPACE
    public void jump() {
        velocityY = jumpStrength;
    }

    // Returns the hitbox used for collision checking
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    // Draws a simple bear: a brown circle body + two ears + eyes
    public void draw(Graphics g) {
        // body
        g.setColor(new Color(121, 85, 61));
        g.fillOval(x, y, width, height);

        // ears
        g.fillOval(x - 5, y - 5, 15, 15);
        g.fillOval(x + width - 10, y - 5, 15, 15);

        // eyes
        g.setColor(Color.BLACK);
        g.fillOval(x + 12, y + 15, 6, 6);
        g.fillOval(x + width - 18, y + 15, 6, 6);

        // nose
        g.setColor(new Color(60, 40, 30));
        g.fillOval(x + width / 2 - 4, y + 25, 8, 6);
    }
}
