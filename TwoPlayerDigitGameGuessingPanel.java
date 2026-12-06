import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class TwoPlayerDigitGameGuessingPanel extends JPanel implements TwoPlayerStarter {
    ScoreCalculator cal = new ScoreCalculator();
    LeaderBoard leader;
    WinPanel winPanel;
CardLayout cardLayout;
JPanel mainPanel;
    String playerOne, playerTwo;
    String secretStrForOne;
    String secretStrForTwo;
    int turnsOne, turnsTwo;
    int difficultyLevel;
    int userTurn;
    boolean isWon = false;

    JPanel playerOneCard, playerTwoCard;
    JLabel playerOneNameLabel, playerOneScoreLabel;
    JLabel playerTwoNameLabel, playerTwoScoreLabel;
    JLabel turnBadge;
    JLabel timerLabel;
    JLabel resultLabel;
    JPanel feedbackPanel;
    JPanel historyListPanel;

    // --- per-digit input boxes (replaces the old single guessField + keypad) ---
    JPanel digitBoxRow;
    JTextField[] digitBoxes;
    JPanel keypadPanel;

    Timer countdownTimer;
    int secondsLeft;

    ArrayList<String[]> historyList = new ArrayList<>(); 

    public TwoPlayerDigitGameGuessingPanel(CardLayout cardLayout, JPanel mainPanel, LeaderBoard leader,WinPanel winPanel) {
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
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        mainTitle.setForeground(Color.WHITE);
        mainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Each player set a secret digit string for the other.");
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

        // --- digit box row (built empty here; populated in startGameMode once we know digit count) ---
        digitBoxRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        digitBoxRow.setOpaque(false);
        digitBoxRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        keypadPanel = buildKeypad();
        keypadPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton guessBtn = AppTheme.primaryButton("Submit guess");
        guessBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        guessBtn.setMaximumSize(new Dimension(300, 44));

        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        feedbackPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        feedbackPanel.setOpaque(false);
        feedbackPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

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
        centerPanel.add(digitBoxRow);
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(keypadPanel);
        centerPanel.add(Box.createVerticalStrut(14));
        centerPanel.add(guessBtn);
        centerPanel.add(Box.createVerticalStrut(14));
        centerPanel.add(resultLabel);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(feedbackPanel);

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 0.65;
        centerGbc.weightx = 0.65; centerGbc.weighty = 1.0;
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

    // ---------- Digit box construction (same pattern as DigitGuessingPanel) ----------

    private void buildDigitBoxes(int count) {
        digitBoxRow.removeAll();
        digitBoxes = new JTextField[count];

        for (int i = 0; i < count; i++) {
            JTextField box = new JTextField();
            box.setHorizontalAlignment(JTextField.CENTER);
            box.setFont(new Font("Segoe UI", Font.BOLD, 22));
            box.setForeground(AppTheme.TEXT_PRIMARY);
            box.setBackground(AppTheme.CARD);
            box.setCaretColor(AppTheme.TEXT_PRIMARY);
            box.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER, 1, true));
            box.setPreferredSize(new Dimension(42, 48));

            ((javax.swing.text.AbstractDocument) box.getDocument()).setDocumentFilter(new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                    if (!string.matches("[0-9]")) return;
                    if (fb.getDocument().getLength() >= 1) return;
                    super.insertString(fb, offset, string, attr);
                }
                @Override
                public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                    if (text != null && !text.isEmpty() && !text.matches("[0-9]")) return;
                    super.replace(fb, offset, length, text, attrs);
                }
            });

            final int index = i;
            box.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) {
                    if (!box.getText().isEmpty() && index < digitBoxes.length - 1) {
                        SwingUtilities.invokeLater(() -> digitBoxes[index + 1].requestFocusInWindow());
                    }
                }
                public void removeUpdate(DocumentEvent e) { }
                public void changedUpdate(DocumentEvent e) { }
            });

            box.addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && box.getText().isEmpty() && index > 0) {
                        digitBoxes[index - 1].requestFocusInWindow();
                        digitBoxes[index - 1].setText("");
                    }
                }
            });

            digitBoxes[i] = box;
            digitBoxRow.add(box);
        }

        digitBoxRow.revalidate();
        digitBoxRow.repaint();

        if (digitBoxes.length > 0) {
            SwingUtilities.invokeLater(() -> digitBoxes[0].requestFocusInWindow());
        }
    }

    private JPanel buildKeypad() {
        JPanel panel = new JPanel(new GridLayout(4, 3, 8, 8));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(200, 260));
        String[] keys = {"1","2","3","4","5","6","7","8","9","DEL","0",""};
        for (String key : keys) {
            if (key.isEmpty()) {
                panel.add(new JLabel());
                continue;
            }
             if (key.equals("DEL")) {
            RoundedButton delBtn = AppTheme.secondaryButton("");
            delBtn.setIcon(createDeleteIcon());
            delBtn.addActionListener(e -> handleKeypadPress("DEL"));
            panel.add(delBtn);
            continue;
        }
            JButton keyBtn = AppTheme.secondaryButton(key);
            keyBtn.addActionListener(e -> handleKeypadPress(key));
            panel.add(keyBtn);
        }
        return panel;
    }

    private void handleKeypadPress(String key) {
        if (digitBoxes == null || digitBoxes.length == 0) return;

        if (key.equals("DEL")) {
            for (int i = digitBoxes.length - 1; i >= 0; i--) {
                if (!digitBoxes[i].getText().isEmpty()) {
                    digitBoxes[i].setText("");
                    digitBoxes[i].requestFocusInWindow();
                    return;
                }
            }
            return;
        }

        int target = -1;
        for (int i = 0; i < digitBoxes.length; i++) {
            if (digitBoxes[i].isFocusOwner()) { target = i; break; }
        }
        if (target == -1) {
            for (int i = 0; i < digitBoxes.length; i++) {
                if (digitBoxes[i].getText().isEmpty()) { target = i; break; }
            }
        }
        if (target == -1) return;

        digitBoxes[target].setText(key);
    }

    private String readDigitBoxes() {
        StringBuilder sb = new StringBuilder();
        for (JTextField box : digitBoxes) {
            sb.append(box.getText());
        }
        return sb.toString();
    }

    private void clearDigitBoxes() {
        if (digitBoxes == null) return;
        for (JTextField box : digitBoxes) {
            box.setText("");
        }
        if (digitBoxes.length > 0) {
            digitBoxes[0].requestFocusInWindow();
        }
    }

    // ---------- Player cards / turn highlight / icons (unchanged from before) ----------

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

    // ---------- Interface method — kept so this class satisfies TwoPlayerStarter ----------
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
        feedbackPanel.removeAll();
        feedbackPanel.revalidate();
        feedbackPanel.repaint();
        historyList.clear();
        historyListPanel.removeAll();
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    public void startGameMode(int difficultyLevel, String playerOne, String playerTwo, String secretOne, String secretTwo) {
        this.difficultyLevel = difficultyLevel;
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.secretStrForOne = secretOne;
        this.secretStrForTwo = secretTwo;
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

        // Both secrets share the same digit count (same difficulty), so build boxes once
        buildDigitBoxes(secretOne.length());

        feedbackPanel.removeAll();
        feedbackPanel.revalidate();
        feedbackPanel.repaint();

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
        String guessStr = readDigitBoxes();
        String targetSecret = (userTurn == 0) ? secretStrForTwo : secretStrForOne;

        if (guessStr.length() != targetSecret.length()) {
            resultLabel.setText("Please enter exactly " + targetSecret.length() + " digits");
            return;
        }

        String currentPlayer = (userTurn == 0) ? playerOne : playerTwo;

        if (userTurn == 0) {
            turnsOne++;
            playerOneScoreLabel.setText(turnsOne + " turns");
        } else {
            turnsTwo++;
            playerTwoScoreLabel.setText(turnsTwo + " turns");
        }
        int currentTurns = (userTurn == 0) ? turnsOne : turnsTwo;

        String[] feedback = cal.compareDigits(targetSecret, guessStr);
        boolean allCorrect = true;
        for (int i = 0; i < feedback.length; i++) {
            if (!feedback[i].equals("Correct")) {
                allCorrect = false;
            }
        }

        feedbackPanel.removeAll();

       if (allCorrect) {
    isWon = true;
    countdownTimer.stop();
    resultLabel.setText(currentPlayer + " won it in " + currentTurns + " turns!");
    resultLabel.setForeground(AppTheme.CORRECT);
    leader.addGameScoreDigit(currentPlayer, currentTurns);
    addHistoryEntry(currentPlayer, guessStr, feedback);

    // ---- WIN PANEL WIRING ----
    winPanel.showResult(currentPlayer, guessStr, currentTurns, currentTurns, "Swap", () -> {
        cardLayout.show(mainPanel, "DIGIT_TWO_PLAYER_MODE"); // "Play Again" -> back to mode select
    });
    cardLayout.show(mainPanel, "WIN");
}else {
            resultLabel.setText(" ");
            resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
            for (int i = 0; i < feedback.length; i++) {
                feedbackPanel.add(createFeedbackBox(guessStr.charAt(i), feedback[i]));
            }
            addHistoryEntry(currentPlayer, guessStr, feedback);
            userTurn = (userTurn == 0) ? 1 : 0;
            turnBadge.setText("« " + (userTurn == 0 ? playerOne : playerTwo) + "'s turn");
            highlightActiveCard();
            secondsLeft = 30;
            timerLabel.setText("Time: " + secondsLeft);
            clearDigitBoxes();
        }
        feedbackPanel.revalidate();
        feedbackPanel.repaint();
    }

    private JLabel createFeedbackBox(char digit, String feedbackType) {
        JLabel box = new JLabel(String.valueOf(digit), SwingConstants.CENTER);
        box.setOpaque(true);
        box.setPreferredSize(new Dimension(38, 38));
        box.setFont(new Font("Segoe UI", Font.BOLD, 18));
        box.setHorizontalAlignment(SwingConstants.CENTER);
        if (feedbackType.equals("Correct")) {
            box.setBackground(AppTheme.CORRECT);
            box.setForeground(Color.WHITE);
        } else if (feedbackType.equals("Incorrect Place")) {
            box.setBackground(new Color(234, 179, 8));
            box.setForeground(Color.WHITE);
        } else {
            box.setBackground(new Color(60, 60, 65));
            box.setForeground(AppTheme.TEXT_SECONDARY);
        }
        return box;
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
        clearDigitBoxes();

        userTurn = (userTurn == 0) ? 1 : 0;
        turnBadge.setText("« " + (userTurn == 0 ? playerOne : playerTwo) + "'s turn");
        highlightActiveCard();

        secondsLeft = 30;
        timerLabel.setText("Time: " + secondsLeft);
        countdownTimer.start();
    }

    private void addHistoryEntry(String playerName, String guessStr, String[] feedback) {
        if (historyList.size() >= 5) {
            historyList.remove(0);
            historyListPanel.remove(0);
        }
        historyList.add(new String[]{playerName, guessStr});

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

        JLabel guessLabel = new JLabel(guessStr);
        guessLabel.setFont(new Font("Consolas", Font.BOLD, 14));
        guessLabel.setForeground(Color.WHITE);

        JPanel dots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        dots.setOpaque(false);
        for (String f : feedback) {
            dots.add(createDot(f));
        }

        guessRow.add(guessLabel, BorderLayout.WEST);
        guessRow.add(dots, BorderLayout.EAST);

        row.add(nameLabel);
        row.add(guessRow);

        historyListPanel.add(row);
        historyListPanel.add(Box.createVerticalStrut(6));
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    private JComponent createDot(String feedbackType) {
        Color color;
        if (feedbackType.equals("Correct")) color = AppTheme.CORRECT;
        else if (feedbackType.equals("Incorrect Place")) color = new Color(234, 179, 8);
        else color = AppTheme.TEXT_SECONDARY;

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