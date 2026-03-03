import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

/**
 * Rock Paper Scissors GUI game using the Strategy pattern.
 * Includes external strategies (Random, Cheat) and inner strategies
 * (LeastUsed, MostUsed, LastUsed).
 */
public class RockPaperScissorsFrame extends JFrame {

    private JButton rockButton;
    private JButton paperButton;
    private JButton scissorsButton;
    private JButton quitButton;

    private JTextField playerWinsField;
    private JTextField computerWinsField;
    private JTextField tiesField;

    private JTextArea resultsArea;

    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    // Player usage counts (needed for LeastUsed/MostUsed)
    private int playerRockCount = 0;
    private int playerPaperCount = 0;
    private int playerScissorsCount = 0;

    // Last move (needed for LastUsed)
    private String lastPlayerMove = null;

    // Strategy instances
    private final Strategy randomStrategy = new RandomStrategy();
    private final Strategy cheatStrategy = new CheatStrategy();
    private final Strategy leastUsedStrategy = new LeastUsedStrategy();
    private final Strategy mostUsedStrategy = new MostUsedStrategy();
    private final Strategy lastUsedStrategy = new LastUsedStrategy();

    private final Random rand = new Random();

    public RockPaperScissorsFrame() {
        setTitle("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(buildButtonPanel(), BorderLayout.NORTH);
        add(buildResultsPanel(), BorderLayout.CENTER);
        add(buildStatsPanel(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBorder(new TitledBorder("Choose Move"));

        rockButton = new JButton("Rock");
        paperButton = new JButton("Paper");
        scissorsButton = new JButton("Scissors");
        quitButton = new JButton("Quit");

        // Images must be in src (resources). If icons don't show, buttons still show text.
        setButtonIcon(rockButton, "/rock.png");
        setButtonIcon(paperButton, "/paper.png");
        setButtonIcon(scissorsButton, "/scissors.png");
        setButtonIcon(quitButton, "/quit.png");

        ActionListener moveListener = new MoveListener();
        rockButton.addActionListener(moveListener);
        paperButton.addActionListener(moveListener);
        scissorsButton.addActionListener(moveListener);

        quitButton.addActionListener(new QuitListener());

        panel.add(rockButton);
        panel.add(paperButton);
        panel.add(scissorsButton);
        panel.add(quitButton);

        return panel;
    }

    private JScrollPane buildResultsPanel() {
        resultsArea = new JTextArea(12, 38);
        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(resultsArea);
        scroll.setBorder(new TitledBorder("Results"));
        return scroll;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.setBorder(new TitledBorder("Stats"));

        playerWinsField = new JTextField("0");
        computerWinsField = new JTextField("0");
        tiesField = new JTextField("0");

        playerWinsField.setEditable(false);
        computerWinsField.setEditable(false);
        tiesField.setEditable(false);

        panel.add(new JLabel("Player Wins:"));
        panel.add(playerWinsField);

        panel.add(new JLabel("Computer Wins:"));
        panel.add(computerWinsField);

        panel.add(new JLabel("Ties:"));
        panel.add(tiesField);

        return panel;
    }

    private void setButtonIcon(JButton button, String resourcePath) {
        java.net.URL url = getClass().getResource(resourcePath);
        if (url != null) {
            button.setIcon(new ImageIcon(url));
            button.setText("");
        }
    }

    private void updateStatsFields() {
        playerWinsField.setText(String.valueOf(playerWins));
        computerWinsField.setText(String.valueOf(computerWins));
        tiesField.setText(String.valueOf(ties));
    }

    /**
     * Choose which strategy to use based on the lab probability table:
     * 1-10 Cheat
     * 11-30 Least Used
     * 31-50 Most Used
     * 51-70 Last Used
     * 71-100 Random
     */
    private StrategyPick pickStrategy() {
        int roll = rand.nextInt(100) + 1; // 1..100

        if (roll <= 10) return new StrategyPick(cheatStrategy, "Cheat");
        if (roll <= 30) return new StrategyPick(leastUsedStrategy, "Least Used");
        if (roll <= 50) return new StrategyPick(mostUsedStrategy, "Most Used");
        if (roll <= 70) return new StrategyPick(lastUsedStrategy, "Last Used");
        return new StrategyPick(randomStrategy, "Random");
    }

    private void recordPlayerMove(String playerMove) {
        if ("R".equals(playerMove)) playerRockCount++;
        if ("P".equals(playerMove)) playerPaperCount++;
        if ("S".equals(playerMove)) playerScissorsCount++;
    }

    private String moveToWord(String m) {
        if ("R".equals(m)) return "Rock";
        if ("P".equals(m)) return "Paper";
        if ("S".equals(m)) return "Scissors";
        return "Unknown";
    }

    /**
     * Returns 0 = tie, 1 = player wins, 2 = computer wins.
     */
    private int winner(String playerMove, String computerMove) {
        if (playerMove.equals(computerMove)) return 0;

        // Player win cases
        if (playerMove.equals("R") && computerMove.equals("S")) return 1;
        if (playerMove.equals("P") && computerMove.equals("R")) return 1;
        if (playerMove.equals("S") && computerMove.equals("P")) return 1;

        return 2;
    }

    private String ruleText(String playerMove, String computerMove) {
        // We produce a sentence like:
        // Rock breaks Scissors
        // Paper covers Rock
        // Scissors covers Paper  (lab text says "covers")
        if (playerMove.equals("R") && computerMove.equals("S")) return "Rock breaks Scissors";
        if (playerMove.equals("S") && computerMove.equals("R")) return "Rock breaks Scissors";

        if (playerMove.equals("P") && computerMove.equals("R")) return "Paper covers Rock";
        if (playerMove.equals("R") && computerMove.equals("P")) return "Paper covers Rock";

        if (playerMove.equals("S") && computerMove.equals("P")) return "Scissors covers Paper";
        if (playerMove.equals("P") && computerMove.equals("S")) return "Scissors covers Paper";

        return moveToWord(playerMove) + " vs " + moveToWord(computerMove);
    }

    private void appendResultLine(String rule, String outcome, String strategyName) {
        resultsArea.append(rule + ". (" + outcome + " Computer: " + strategyName + ")\n");
    }

    private class MoveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String playerMove;

            if (e.getSource() == rockButton) playerMove = "R";
            else if (e.getSource() == paperButton) playerMove = "P";
            else playerMove = "S";

            recordPlayerMove(playerMove);

            StrategyPick pick = pickStrategy();
            String computerMove = pick.strategy.getMove(playerMove);

            int whoWon = winner(playerMove, computerMove);
            String rule = ruleText(playerMove, computerMove);

            if (whoWon == 0) {
                ties++;
                appendResultLine(rule, "Tie!", pick.name);
            } else if (whoWon == 1) {
                playerWins++;
                appendResultLine(rule, "Player wins!", pick.name);
            } else {
                computerWins++;
                appendResultLine(rule, "Computer wins!", pick.name);
            }

            updateStatsFields();
            lastPlayerMove = playerMove;
        }
    }

    private class QuitListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int choice = JOptionPane.showConfirmDialog(
                    RockPaperScissorsFrame.this,
                    "Are you sure you want to quit?",
                    "Quit",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        }
    }

    private static class StrategyPick {
        Strategy strategy;
        String name;

        StrategyPick(Strategy strategy, String name) {
            this.strategy = strategy;
            this.name = name;
        }
    }

    /**
     * Inner strategy: beat the player's least used move.
     */
    private class LeastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            String least = "R";
            int r = playerRockCount;
            int p = playerPaperCount;
            int s = playerScissorsCount;

            // Find least used (simple comparisons)
            if (p < r && p <= s) least = "P";
            else if (s < r && s < p) least = "S";

            return moveThatBeats(least);
        }
    }

    /**
     * Inner strategy: beat the player's most used move.
     */
    private class MostUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            String most = "R";
            int r = playerRockCount;
            int p = playerPaperCount;
            int s = playerScissorsCount;

            // Find most used
            if (p > r && p >= s) most = "P";
            else if (s > r && s > p) most = "S";

            return moveThatBeats(most);
        }
    }

    /**
     * Inner strategy: beat the player's last move.
     * If no last move yet, fall back to Random.
     */
    private class LastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) {
                return randomStrategy.getMove(playerMove);
            }
            return moveThatBeats(lastPlayerMove);
        }
    }

    private String moveThatBeats(String move) {
        // Return the winning move vs given move
        if ("R".equals(move)) return "P";
        if ("P".equals(move)) return "S";
        if ("S".equals(move)) return "R";
        return "R";
    }
}