import javax.swing.*;

/**
 * Entry point of the game.
 * created a window (JFrame) and put my GamePanel inside it.
 */
public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Bear Jump");
        GamePanel panel = new GamePanel();

        frame.add(panel);
        frame.pack(); // sizes the window to fit the panel
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // center on screen
        frame.setVisible(true);

        panel.requestFocusInWindow(); // so key presses are captured immediately
    }
}
