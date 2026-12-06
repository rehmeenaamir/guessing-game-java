import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class TwoPlayerGameGuessingPanel extends JPanel implements TwoPlayerStarter {
    ScoreCalculator cal = new ScoreCalculator();
    LeaderBoard leader;
    WinPanel winPanel;
    JPanel mainPanel;
    CardLayout cardLayout;

    String playerOne, playerTwo;
    int secretNumberForOne;
    int secretNumberForTwo;
    int turnsOne, turnsTwo;
    int penalty, difficultyLevel;
    int userTurn;
    boolean isWon = false;

    JPanel playerOneCard, playerTwoCard;
    JLabel playerOneNameLabel, playerOneScoreLabel;
    JLabel playerTwoNameLabel, playerTwoScoreLabel;
    JLabel turnBadge;
    JLabel timerLabel;
    JLabel resultLabel;
    JTextField guessField;
    JLabel placeholderLabel;
    JPanel historyListPanel;

    Timer countdownTimer;
    int secondsLeft;

    ArrayList<String[]> historyList = new ArrayList<>(); // {playerName, guessValue, resultType}

    public TwoPlayerGameGuessingPanel(CardLayout cardLayout, JPanel mainPanel, LeaderBoard leader,WinPanel winPanel) {
        this.leader = leader;
        this.winPanel=winPanel;
        this.cardLayout=cardLayout;
        this.mainPanel=mainPanel;
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        JButton backBtn = createBackButton();
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.setBackground(AppTheme.BACKGROUND);
        topRow.add(backBtn);

        GridBagConstraints topGbc = new GridBagConstraints();
        topGbc.gridx = 0; topGbc.gridy = 0; topGbc.gridwidth = 2;
        topGbc.anchor = GridBagConstraints.NORTHWEST;
        add(topRow, topGbc);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        JLabel mainTitle = new JLabel("Give Each Other a Number", SwingConstants.CENTER);
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        mainTitle.setForeground(Color.WHITE);
        mainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Each player set a secret for the other. Take turns guessing.");
        subtitleLabel.setFont(AppTheme.BODY_FONT);
        subtitleLabel.setForeground(AppTheme.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel vsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        vsRow.setOpaque(false);
        vsRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        playerOneCard = createPlayerCard();
        playerOneNameLabel = (JLabel) playerOneCard.getClientProperty("nameLabel");
        playerOneScoreLabel = (JLabel) playerOneCard.getClientProperty("scoreLabel");

        JLabel vsLabel = new JLabel("vs");
        vsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        vsLabel.setForeground(AppTheme.TEXT_SECONDARY);

        playerTwoCard = createPlayerCard();
        playerTwoNameLabel = (JLabel) playerTwoCard.getClientProperty("nameLabel");
        playerTwoScoreLabel = (JLabel) playerTwoCard.getClientProperty("scoreLabel");

        vsRow.add(playerOneCard);
        vsRow.add(vsLabel);
        vsRow.add(playerTwoCard);

        turnBadge = new JLabel("Turn of Player", SwingConstants.CENTER);
        turnBadge.setFont(new Font("Segoe UI", Font.BOLD, 13));
        turnBadge.setForeground(AppTheme.ACCENT);
        turnBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        turnBadge.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        timerLabel = new JLabel("Time: 30", SwingConstants.CENTER);
        timerLabel.setFont(AppTheme.BODY_FONT);
        timerLabel.setForeground(AppTheme.TEXT_SECONDARY);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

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
        guessField.addActionListener(e -> handleGuess());

        RoundedButton guessBtn = AppTheme.primaryButton("Submit guess");
        guessBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        guessBtn.setMaximumSize(new Dimension(fieldWidth, 44));

        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(mainTitle);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(subtitleLabel);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(vsRow);
        centerPanel.add(Box.createVerticalStrut(14));
        centerPanel.add(turnBadge);
        centerPanel.add(Box.createVerticalStrut(4));
        centerPanel.add(timerLabel);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(fieldContainer);
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(createKeypad());
        centerPanel.add(Box.createVerticalStrut(14));
        centerPanel.add(guessBtn);
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(resultLabel);

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 0.65;
        centerGbc.weightx = 0.65; centerGbc.weighty = 1.0;  // add weighty here
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(centerPanel, centerGbc);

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

    private JPanel createPlayerCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));
        card.setPreferredSize(new Dimension(130, 60));

        JLabel nameLabel = new JLabel("Player", SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(AppTheme.TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel scoreLabel = new JLabel("0 turns", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        scoreLabel.setForeground(AppTheme.TEXT_SECONDARY);
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(nameLabel);
        card.add(scoreLabel);
        card.putClientProperty("nameLabel", nameLabel);
        card.putClientProperty("scoreLabel", scoreLabel);
        return card;
    }

    private void highlightActiveCard() {
        if (userTurn == 0) {
            playerOneCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.ACCENT, 2, true),
                    BorderFactory.createEmptyBorder(9, 17, 9, 17)));
            playerTwoCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                    BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        } else {
            playerTwoCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.ACCENT, 2, true),
                    BorderFactory.createEmptyBorder(9, 17, 9, 17)));
            playerOneCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                    BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        }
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

    // Interface method — not used to start a real game here (secrets come via startGameMode),
    // but kept so this panel satisfies TwoPlayerStarter if ever chained directly.
    public void startNewGame(int difficultyLevel, String playerOne, String playerTwo) {
        this.difficultyLevel = difficultyLevel;
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.turnsOne = 0;
        this.turnsTwo = 0;
        this.userTurn = 0;
        this.isWon = false;
        playerOneNameLabel.setText(playerOne);
        playerOneScoreLabel.setText("0 turns");
        playerTwoNameLabel.setText(playerTwo);
        playerTwoScoreLabel.setText("0 turns");
        turnBadge.setText("« " + playerOne + "'s turn");
        resultLabel.setText(" ");
        guessField.setText("");
        historyList.clear();
        historyListPanel.removeAll();
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    public void startGameMode(int difficultyLevel, String playerOne, String playerTwo, int secretOne, int secretTwo) {
        this.difficultyLevel = difficultyLevel;
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.penalty = cal.getPenalty(difficultyLevel);
        this.secretNumberForOne = secretOne;
        this.secretNumberForTwo = secretTwo;
        this.turnsOne = 0;
        this.turnsTwo = 0;
        this.userTurn = 0;
        this.isWon = false;

        playerOneNameLabel.setText(playerOne);
        playerOneScoreLabel.setText("0 turns");
        playerTwoNameLabel.setText(playerTwo);
        playerTwoScoreLabel.setText("0 turns");
        highlightActiveCard();

        turnBadge.setText("« " + playerOne + "'s turn");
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
        guessField.setText("");

        String currentPlayer = (userTurn == 0) ? playerOne : playerTwo;
        int targetSecret = (userTurn == 0) ? secretNumberForTwo : secretNumberForOne;

        if (userTurn == 0) {
            turnsOne++;
            playerOneScoreLabel.setText(turnsOne + " turns");
        } else {
            turnsTwo++;
            playerTwoScoreLabel.setText(turnsTwo + " turns");
        }
        int currentTurns = (userTurn == 0) ? turnsOne : turnsTwo;

        if (num == targetSecret) {
            isWon = true;
            countdownTimer.stop();
            int score = cal.scoreCalculate(currentTurns, penalty);
            resultLabel.setText(currentPlayer + " won! Score: " + score);
            resultLabel.setForeground(AppTheme.CORRECT);
            leader.addGameScore(currentPlayer, score);
            addHistoryEntry(currentPlayer, String.valueOf(num), "Correct");
             winPanel.showResult(currentPlayer, String.valueOf(targetSecret), currentTurns, score, "Swap", () -> {
        cardLayout.show(mainPanel, "TWO_PLAYER_MODE");
    });
    cardLayout.show(mainPanel, "WIN");
        } else if (num > targetSecret) {
            resultLabel.setText("Lower ↓");
            resultLabel.setForeground(new Color(234, 179, 8));
            addHistoryEntry(currentPlayer, String.valueOf(num), "Lower");
            switchTurn();

        } else {
            resultLabel.setText("Higher ↑");
            resultLabel.setForeground(new Color(96, 165, 250));
            addHistoryEntry(currentPlayer, String.valueOf(num), "Higher");
            switchTurn();
        }
    }

    private void switchTurn() {
        userTurn = (userTurn == 0) ? 1 : 0;
        turnBadge.setText("« " + (userTurn == 0 ? playerOne : playerTwo) + "'s turn");
        highlightActiveCard();
        secondsLeft = 30;
        timerLabel.setText("Time: " + secondsLeft);
    }

    private void handleTimeUp() {
        if (isWon) return;

        if (userTurn == 0) {
            turnsOne++;
            playerOneScoreLabel.setText(turnsOne + " turns");
        } else {
            turnsTwo++;
            playerTwoScoreLabel.setText(turnsTwo + " turns");
        }
        resultLabel.setText("Time's up! Turn switched.");
        resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
        guessField.setText("");

        switchTurn();
        countdownTimer.start();
    }

    private void addHistoryEntry(String playerName, String guessValue, String resultType) {
        if (historyList.size() >= 4) {
            historyList.remove(0);
            historyListPanel.remove(0);
        }
        historyList.add(new String[]{playerName, guessValue, resultType});

        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBackground(new Color(45, 48, 54));
        row.setMaximumSize(new Dimension(190, 46));
        row.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(playerName);
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        nameLabel.setForeground(AppTheme.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel guessRow = new JPanel(new BorderLayout());
        guessRow.setOpaque(false);
        guessRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel guessLabel = new JLabel(guessValue);
        guessLabel.setFont(new Font("Consolas", Font.BOLD, 14));
        guessLabel.setForeground(Color.WHITE);

        Color dotColor;
        String typeText;
        if (resultType.equals("Correct")) { dotColor = AppTheme.CORRECT; typeText = "Correct"; }
        else if (resultType.equals("Higher")) { dotColor = new Color(96, 165, 250); typeText = "Higher"; }
        else { dotColor = new Color(234, 179, 8); typeText = "Lower"; }

        JPanel indicator = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        indicator.setOpaque(false);
        JLabel typeLabel = new JLabel(typeText);
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        typeLabel.setForeground(AppTheme.TEXT_SECONDARY);
        indicator.add(typeLabel);
        indicator.add(createDot(dotColor));

        guessRow.add(guessLabel, BorderLayout.WEST);
        guessRow.add(indicator, BorderLayout.EAST);

        row.add(nameLabel);
        row.add(guessRow);

        historyListPanel.add(row);
        historyListPanel.add(Box.createVerticalStrut(6));
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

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
        dot.setPreferredSize(new Dimension(9, 9));
        dot.setMaximumSize(new Dimension(9, 9));
        dot.setOpaque(false);
        return dot;
    }
}