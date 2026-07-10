import java.awt.*;

/**
 * A Building is an obstacle that scrolls from right to left.
 * The bear must jump over it (or avoid it) to survive.
 *
 * Easy to explain: it's just a rectangle that moves left every frame.
 * If it goes off-screen, GamePanel removes it from the list.
 */
public class Building {

    public int x, y;
    public int width, height;
    public int speed; // how fast it moves left (depends on difficulty)

    public Building(int x, int y, int width, int height, int speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    // Move the building to the left every frame
    public void move() {
        x -= speed;
    }

    // True if building has gone fully off the left edge of the screen
    public boolean isOffScreen() {
        return x + width < 0;
    }

    // Used for collision checking against the bear
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    // Draws a simple building: a gray rectangle with a few "windows"
    public void draw(Graphics g) {
        g.setColor(new Color(90, 90, 100));
        g.fillRect(x, y, width, height);

        // windows (just small yellow squares for visual detail)
        g.setColor(new Color(255, 230, 120));
        for (int row = 0; row + 20 < height; row += 25) {
            for (int col = 5; col + 10 < width; col += 18) {
                g.fillRect(x + col, y + row + 5, 8, 8);
            }
        }
    }
}
