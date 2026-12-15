
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class NumberGuessingGame extends JFrame {

    private final Random random = new Random();
    private final ArrayList<String> history = new ArrayList<>();

    private int targetNumber;
    private int maxNumber = 100;
    private int maxAttempts = 7;
    private int attempts;
    private int round = 1;
    private int bestScore = Integer.MAX_VALUE;

    private JTextField guessField;
    private JLabel statusLabel;
    private JLabel attemptsLabel;
    private JLabel rangeLabel;
    private JLabel roundLabel;
    private JLabel bestLabel;
    private JProgressBar progressBar;
    private JTextArea historyArea;
    private JComboBox<String> difficultyBox;
    private JButton guessButton;
    private JButton replayButton;

    private final Color background = new Color(16, 22, 42);
    private final Color panelColor = new Color(28, 37, 65);
    private final Color accent = new Color(135, 105, 255);
    private final Color white = Color.WHITE;

    public NumberGuessingGame() {

        setTitle("Number Quest - Guess the Number");
        setSize(850, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(background);
        setLayout(new BorderLayout(15, 15));

        add(createHeader(), BorderLayout.NORTH);
        add(createGamePanel(), BorderLayout.CENTER);
        add(createHistoryPanel(), BorderLayout.EAST);

        setDifficulty((String) difficultyBox.getSelectedItem());
        startNewRound();

        setVisible(true);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(background);
        header.setBorder(new EmptyBorder(20, 20, 10, 20));

        JLabel title = new JLabel(
            "NUMBER QUEST", SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(new Color(170, 145, 255));

        JLabel subtitle = new JLabel(
            "GUESS THE NUMBER • TEST YOUR SKILLS",
            SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(190, 200, 220));

        header.add(title);
        header.add(subtitle);

        return header;
    }

    private JPanel createGamePanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(panelColor);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel difficultyTitle = new JLabel("SELECT DIFFICULTY");
        difficultyTitle.setForeground(white);
        difficultyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        difficultyBox = new JComboBox<>(
            new String[]{"Easy", "Medium", "Hard"}
        );

        difficultyBox.setMaximumSize(new Dimension(300, 38));

        difficultyBox.addActionListener(e -> {
            String level = (String) difficultyBox.getSelectedItem();

            if (level != null) {
                setDifficulty(level);
                startNewRound();
            }
        });

        rangeLabel = createLabel("", 16);
        roundLabel = createLabel("", 15);
        attemptsLabel = createLabel("", 16);
        bestLabel = createLabel("Best Score: --", 14);

        statusLabel = createLabel(
            "Make your first guess!", 20
        );

        guessField = new JTextField();
        guessField.setFont(new Font("Arial", Font.BOLD, 20));
        guessField.setHorizontalAlignment(JTextField.CENTER);
        guessField.setMaximumSize(new Dimension(300, 45));
        guessField.setToolTipText("Enter your guess");

        guessButton = createButton("GUESS NOW");
        replayButton = createButton("PLAY AGAIN");

        replayButton.setEnabled(false);

        guessButton.addActionListener(e -> checkGuess());

        guessField.addActionListener(e -> checkGuess());

        replayButton.addActionListener(e -> {
            round++;
            startNewRound();
        });

        progressBar = new JProgressBar(
            0, maxAttempts
        );

        progressBar.setStringPainted(true);
        progressBar.setForeground(accent);
        progressBar.setBackground(new Color(55, 60, 80));
        progressBar.setMaximumSize(new Dimension(300, 22));

        panel.add(difficultyTitle);
        panel.add(Box.createVerticalStrut(8));
        panel.add(difficultyBox);

        panel.add(Box.createVerticalStrut(20));
        panel.add(rangeLabel);

        panel.add(Box.createVerticalStrut(10));
        panel.add(roundLabel);

        panel.add(Box.createVerticalStrut(25));
        panel.add(statusLabel);

        panel.add(Box.createVerticalStrut(20));
        panel.add(guessField);

        panel.add(Box.createVerticalStrut(15));
        panel.add(guessButton);

        panel.add(Box.createVerticalStrut(20));
        panel.add(attemptsLabel);

        panel.add(Box.createVerticalStrut(10));
        panel.add(progressBar);

        panel.add(Box.createVerticalStrut(20));
        panel.add(bestLabel);

        panel.add(Box.createVerticalStrut(20));
        panel.add(replayButton);

        return panel;
    }

    private JPanel createHistoryPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(235, 0));
        panel.setBackground(background);
        panel.setBorder(new EmptyBorder(15, 5, 15, 15));

        JLabel title = createLabel("ROUND HISTORY", 16);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historyArea.setBackground(panelColor);
        historyArea.setForeground(white);
        historyArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(null);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createLabel(String text, int size) {

        JLabel label = new JLabel(text);
        label.setForeground(white);
        label.setFont(new Font("Arial", Font.BOLD, size));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(white);
        button.setBackground(accent);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(300, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void setDifficulty(String level) {

        switch (level) {

            case "Easy":
                maxNumber = 50;
                maxAttempts = 10;
                break;

            case "Medium":
                maxNumber = 100;
                maxAttempts = 7;
                break;

            case "Hard":
                maxNumber = 200;
                maxAttempts = 5;
                break;
        }
    }

    private void startNewRound() {

        targetNumber = random.nextInt(maxNumber) + 1;
        attempts = 0;

        rangeLabel.setText(
            "Guess a number between 1 and " + maxNumber
        );

        roundLabel.setText("ROUND " + round);

        statusLabel.setText("Make your first guess!");
        statusLabel.setForeground(white);

        guessField.setText("");
        guessField.setEnabled(true);

        guessButton.setEnabled(true);
        replayButton.setEnabled(false);

        progressBar.setMaximum(maxAttempts);
        progressBar.setValue(0);
        progressBar.setString("0 / " + maxAttempts);

        updateAttempts();

    }

    private void checkGuess() {

        if (!guessButton.isEnabled()) {
            return;
        }

        String input = guessField.getText().trim();

        if (input.isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Please enter a number!"
            );

            return;
        }

        int guess;

        try {
            guess = Integer.parseInt(input);
        }
        catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Enter a valid whole number!"
            );

            return;
        }

        if (guess < 1 || guess > maxNumber) {

            JOptionPane.showMessageDialog(
                this,
                "Enter a number between 1 and " + maxNumber
            );

            return;
        }

        attempts++;

        if (guess == targetNumber) {

            statusLabel.setText("CORRECT! YOU WON!");
            statusLabel.setForeground(
                new Color(70, 230, 150)
            );

            if (attempts < bestScore) {
                bestScore = attempts;

                bestLabel.setText(
                    "Best Score: " + bestScore + " attempts"
                );
            }

            finishRound(
                "Round " + round + " - Won in "
                + attempts + " attempts"
            );

        } else if (attempts >= maxAttempts) {

            statusLabel.setText(
                "YOU LOST! Number was " + targetNumber
            );

            statusLabel.setForeground(
                new Color(255, 110, 110)
            );

            finishRound(
                "Round " + round + " - Lost. Answer: "
                + targetNumber
            );

        } else if (guess > targetNumber) {

            statusLabel.setText("TOO HIGH! Try Lower.");
            statusLabel.setForeground(
                new Color(255, 180, 90)
            );

        } else {

            statusLabel.setText("TOO LOW! Try Higher.");
            statusLabel.setForeground(
                new Color(100, 190, 255)
            );
        }

        updateAttempts();
        guessField.setText("");
        guessField.requestFocus();
    }

    private void updateAttempts() {

        attemptsLabel.setText(
            "Attempts Used: " + attempts
            + " / " + maxAttempts
            + "     Remaining: " + (maxAttempts - attempts)
        );

        progressBar.setValue(attempts);

        progressBar.setString(
            attempts + " / " + maxAttempts
        );
    }

    private void finishRound(String result) {

        history.add(result);

        historyArea.setText("");

        for (String item : history) {
            historyArea.append("• " + item + "\n\n");
        }

        guessButton.setEnabled(false);
        guessField.setEnabled(false);
        replayButton.setEnabled(true);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new NumberGuessingGame();
        });
    }
}
