import javax.swing.SwingUtilities;

/**
 * Runner for the Rock Paper Scissors GUI.
 */
public class RockPaperScissorsRunner {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RockPaperScissorsFrame());
    }
}
