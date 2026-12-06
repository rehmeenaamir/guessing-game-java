import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class GuessingPanel extends JPanel {
    ScoreCalculator cal = new ScoreCalculator();
    LeaderBoard leader;
    WinPanel winPanel;
    CardLayout cardLayout;
    JPanel mainPanel;
    String playerName;

    int secretNumber;
    int turns;
    int penalty;
    int difficultyLevel;
    boolean isWon = false;

    JLabel titleLabel;
    JLabel turnLabel;
    JLabel timerLabel;
    JLabel resultLabel;
    JTextField guessField;
    JLabel placeholderLabel;
    JPanel historyListPanel;

    Timer countdownTimer;
    int secondsLeft;

    ArrayList<String[]> historyList = new ArrayList<>(); // {guessValue, resultType}

    public GuessingPanel(CardLayout cardLayout, JPanel mainPanel, LeaderBoard leader,WinPanel winPanel) {
        this.leader = leader;
        this.winPanel=winPanel;
        this.cardLayout=cardLayout;
        this.mainPanel=mainPanel;
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // --- Back button, top-left ---
        JButton backBtn = createBackButton();
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.setBackground(AppTheme.BACKGROUND);
        topRow.add(backBtn);

        GridBagConstraints topGbc = new GridBagConstraints();
        topGbc.gridx = 0; topGbc.gridy = 0; topGbc.gridwidth = 2;
        topGbc.anchor = GridBagConstraints.NORTHWEST;
        add(topRow, topGbc);

        // --- Center: game card ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        titleLabel = new JLabel("Forest Wanderer · Medium", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(AppTheme.TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel mainTitle = new JLabel("Higher or Lower", SwingConstants.CENTER);
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        mainTitle.setForeground(Color.WHITE);
        mainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Guess the secret number. We'll tell you if it's higher or lower.");
        subtitleLabel.setFont(AppTheme.BODY_FONT);
        subtitleLabel.setForeground(AppTheme.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        turnLabel = new JLabel("Turn: 0", SwingConstants.CENTER);
        turnLabel.setFont(AppTheme.BODY_FONT);
        turnLabel.setForeground(AppTheme.TEXT_SECONDARY);
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timerLabel = new JLabel("Time: 30", SwingConstants.CENTER);
        timerLabel.setFont(AppTheme.BODY_FONT);
        timerLabel.setForeground(AppTheme.ACCENT);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Guess field with overlay placeholder ---
        int fieldWidth = 300;
        int fieldHeight = 42;

        JLayeredPane fieldContainer = new JLayeredPane();
        fieldContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        fieldContainer.setPreferredSize(new Dimension(fieldWidth, fieldHeight));
        fieldContainer.setMaximumSize(new Dimension(fieldWidth, fieldHeight));
        fieldContainer.setMinimumSize(new Dimension(fieldWidth, fieldHeight));

        guessField = new JTextField();
        guessField.setFont(AppTheme.BODY_FONT);
        guessField.setForeground(AppTheme.TEXT_PRIMARY);
        guessField.setBackground(AppTheme.CARD);
        guessField.setCaretColor(AppTheme.TEXT_PRIMARY);
        guessField.setHorizontalAlignment(JTextField.CENTER);
        guessField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        guessField.setBounds(0, 0, fieldWidth, fieldHeight);

        placeholderLabel = new JLabel("Enter your guess", SwingConstants.CENTER);
        placeholderLabel.setFont(AppTheme.BODY_FONT);
        placeholderLabel.setForeground(AppTheme.TEXT_SECONDARY);
        placeholderLabel.setBounds(13, 0, fieldWidth - 26, fieldHeight);
        placeholderLabel.setVerticalAlignment(SwingConstants.CENTER);

        fieldContainer.add(guessField, Integer.valueOf(0));
        fieldContainer.add(placeholderLabel, Integer.valueOf(1));

        guessField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            private void toggle() {
                placeholderLabel.setVisible(guessField.getText().isEmpty());
            }
        });

        RoundedButton guessBtn = AppTheme.primaryButton(" Submiit guess");
        guessBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        guessBtn.setMaximumSize(new Dimension(fieldWidth, 44));

        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(titleLabel);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(mainTitle);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(subtitleLabel);
        centerPanel.add(Box.createVerticalStrut(24));
        centerPanel.add(fieldContainer);
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(createKeypad());   
        centerPanel.add(Box.createVerticalStrut(14));
        centerPanel.add(guessBtn);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(resultLabel);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(timerLabel);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(turnLabel);

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 0.65;
        centerGbc.weightx = 0.65; centerGbc.weighty = 1.0;  // add weighty here
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(centerPanel, centerGbc);

        // --- Right: history card ---
        JPanel historyCard = new JPanel();
        historyCard.setLayout(new BoxLayout(historyCard, BoxLayout.Y_AXIS));
        historyCard.setBackground(AppTheme.CARD);
        historyCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        historyCard.setPreferredSize(new Dimension(220, 300));

        JLabel historyTitle = new JLabel("GUESS HISTORY");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        historyTitle.setForeground(AppTheme.TEXT_SECONDARY);

        historyListPanel = new JPanel();
        historyListPanel.setLayout(new BoxLayout(historyListPanel, BoxLayout.Y_AXIS));
        historyListPanel.setOpaque(false);

        historyCard.add(historyTitle);
        historyCard.add(Box.createVerticalStrut(12));
        historyCard.add(historyListPanel);

        GridBagConstraints histGbc = new GridBagConstraints();
        histGbc.gridx = 1; histGbc.gridy = 1;
        histGbc.weightx = 0.35;
        histGbc.anchor = GridBagConstraints.NORTH;
        histGbc.insets = new Insets(40, 30, 0, 40);
        add(historyCard, histGbc);

        guessBtn.addActionListener(e -> handleGuess());
    }

    private JButton createBackButton() {
        JButton btn = new JButton("Back");
        btn.setFont(AppTheme.BODY_FONT);
        btn.setForeground(AppTheme.TEXT_SECONDARY);
        btn.setBackground(AppTheme.BACKGROUND);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setIcon(createBackArrowIcon());
        return btn;
    }

    // Back arrow, drawn manually — no font/emoji dependency, never clips
    private Icon createBackArrowIcon() {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.TEXT_SECONDARY);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 10, y + 2, x + 2, y + 8);
                g2.drawLine(x + 2, y + 8, x + 10, y + 14);
                g2.dispose();
            }
            public int getIconWidth() { return 12; }
            public int getIconHeight() { return 16; }
        };
    }

    public void startNewGame(int difficultyLevel, String playerName) {
        this.playerName = playerName;
        this.difficultyLevel = difficultyLevel;
        this.penalty = cal.getPenalty(difficultyLevel);
        this.secretNumber = (int) (Math.random() * cal.getMaxRange(difficultyLevel));
        this.turns = 0;
        this.isWon = false;

        if (difficultyLevel == 1) {
            titleLabel.setText(playerName + " · EASY");
        } else if (difficultyLevel == 2) {
            titleLabel.setText(playerName + " · MEDIUM");
        } else if (difficultyLevel == 3) {
            titleLabel.setText(playerName + " · HARD");
        }

        turnLabel.setText("Turn: 0");
        resultLabel.setText(" ");
        resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
        guessField.setText("");

        historyList.clear();
        historyListPanel.removeAll();
        historyListPanel.revalidate();
        historyListPanel.repaint();

        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        secondsLeft = 30;
        timerLabel.setText("Time: " + secondsLeft);
        countdownTimer = new Timer(1000, e -> {
            secondsLeft--;
            timerLabel.setText("Time: " + secondsLeft);
            if (secondsLeft <= 0) {
                countdownTimer.stop();
                handleTimeUp();
            }
        });
        countdownTimer.start();
    }

    private void handleTimeUp() {
        if (isWon) {
            return;
        }
        turns++;
        turnLabel.setText("Turn: " + turns);
        resultLabel.setText("Time's up! Try again.");
        resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
        guessField.setText("");

        secondsLeft = 30;
        timerLabel.setText("Time: " + secondsLeft);
        countdownTimer.start();
    }

    private void handleGuess() {
        if (isWon) {
            return;
        }

        int num;
        try {
            num = Integer.parseInt(guessField.getText());
        } catch (NumberFormatException ex) {
            resultLabel.setText("Enter a valid number");
            resultLabel.setForeground(AppTheme.WRONG);
            return;
        }

        turns++;
        turnLabel.setText("Turn: " + turns);

        if (num == secretNumber) {
            isWon = true;
            countdownTimer.stop();

            int score = cal.scoreCalculate(turns, penalty);
            resultLabel.setText("Found the number!");
            resultLabel.setForeground(AppTheme.CORRECT);
            leader.addScore(difficultyLevel, playerName, score);
            addHistoryEntry(guessField.getText(), "Correct");
             String difficultyLabel = difficultyLevel == 1 ? "Easy" : difficultyLevel == 2 ? "Medium" : "Hard";
    winPanel.showResult(playerName, String.valueOf(secretNumber), turns, score, difficultyLabel, () -> {
        startNewGame(difficultyLevel, playerName);
        cardLayout.show(mainPanel, "GUESSING");
    });
    cardLayout.show(mainPanel, "WIN");


        } else if (num > secretNumber) {
            resultLabel.setText("Lower ↓");
            resultLabel.setForeground(new Color(234, 179, 8));
            addHistoryEntry(guessField.getText(), "Lower");
            secondsLeft = 30;
            timerLabel.setText("Time: " + secondsLeft);

        } else {
            resultLabel.setText("Higher ↑");
            resultLabel.setForeground(new Color(96, 165, 250));
            addHistoryEntry(guessField.getText(), "Higher");
            secondsLeft = 30;
            timerLabel.setText("Time: " + secondsLeft);
        }

        guessField.setText("");
    }

    // Adds a styled row to the history panel — guess value + colored indicator dot + label
    private void addHistoryEntry(String guessValue, String resultType) {
        if (historyList.size() >= 5) {
            historyList.remove(0);
            historyListPanel.remove(0);
        }
        historyList.add(new String[]{guessValue, resultType});

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(45, 48, 54));
        row.setMaximumSize(new Dimension(190, 34));
        row.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JLabel guessLabel = new JLabel(guessValue);
        guessLabel.setFont(new Font("Consolas", Font.BOLD, 14));
        guessLabel.setForeground(Color.WHITE);

        JPanel indicator = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        indicator.setOpaque(false);

        Color dotColor;
        String labelText;
        if (resultType.equals("Correct")) {
            dotColor = AppTheme.CORRECT;
            labelText = "Correct";
        } else if (resultType.equals("Higher")) {
            dotColor = new Color(96, 165, 250);
            labelText = "Higher";
        } else {
            dotColor = new Color(234, 179, 8);
            labelText = "Lower";
        }

        JLabel typeLabel = new JLabel(labelText);
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        typeLabel.setForeground(AppTheme.TEXT_SECONDARY);

        indicator.add(typeLabel);
        indicator.add(createDot(dotColor));

        row.add(guessLabel, BorderLayout.WEST);
        row.add(indicator, BorderLayout.EAST);

        historyListPanel.add(row);
        historyListPanel.add(Box.createVerticalStrut(6));
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    // Small colored dot, drawn manually — no font/emoji dependency
    private JComponent createDot(Color color) {
        JComponent dot = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setMaximumSize(new Dimension(10, 10));
        dot.setOpaque(false);
        return dot;
    }
    private JPanel createKeypad() {
    JPanel keypadPanel = new JPanel(new GridLayout(4, 3, 8, 8));
    keypadPanel.setOpaque(false);
    keypadPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    keypadPanel.setMaximumSize(new Dimension(200, 260));
    String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "DEL", "0", ""};
    for (String key : keys) {
        if (key.isEmpty()) {
            keypadPanel.add(new JLabel());
            continue;
        }
        if (key.equals("DEL")) {
            RoundedButton delBtn = AppTheme.secondaryButton("");
            delBtn.setIcon(createDeleteIcon()); 
            delBtn.addActionListener(e -> {
                String current = guessField.getText();
                if (!current.isEmpty()) {
                    guessField.setText(current.substring(0, current.length() - 1));
                }
            });
            keypadPanel.add(delBtn);
            continue;
        }
        JButton keyBtn = AppTheme.secondaryButton(key);
        keyBtn.addActionListener(e -> guessField.setText(guessField.getText() + key));
        keypadPanel.add(keyBtn);
    }
    return keypadPanel;
}
    private Icon createDeleteIcon() {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.TEXT_PRIMARY);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int w = 20, h = 14;
                int[] xs = {x, x + 6, x + w, x + w, x + 6};
                int[] ys = {y + h / 2, y, y, y + h, y + h};
                g2.drawPolygon(xs, ys, 5);

                int cx = x + 12, cy = y + h / 2;
                g2.drawLine(cx - 3, cy - 3, cx + 3, cy + 3);
                g2.drawLine(cx + 3, cy - 3, cx - 3, cy + 3);

                g2.dispose();
            }
            public int getIconWidth() { return 22; }
            public int getIconHeight() { return 16; }
        };
    }
}