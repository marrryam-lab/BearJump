import java.io.*;

/**
 * Handles saving and loading the high score to a simple text file.
 * - loadHighScore() reads one number from a file
 * - saveHighScore() writes one number to a file
 *
 * If the file doesn't exist yet (first time playing), it just
 * returns 0 instead of crashing.
 */
public class HighScoreManager {

    private static final String FILE_NAME = "highscore.txt";

    public static int loadHighScore() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return 0;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null && !line.isEmpty()) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read high score: " + e.getMessage());
        }
        return 0;
    }

    public static void saveHighScore(int score) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println(score);
        } catch (IOException e) {
            System.out.println("Could not save high score: " + e.getMessage());
        }
    }
}
