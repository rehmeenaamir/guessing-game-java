import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class DigitGuessingPanel extends JPanel {
    ScoreCalculator cal = new ScoreCalculator();
    LeaderBoard leader;
    WinPanel winPanel;
    CardLayout cardLayout;
    JPanel mainPanel;
    String playerName;
    String secretStr;

    int turns;
    int penalty;
    int difficultyLevel;
    boolean isWon = false;

    JLabel titleLabel;
    JLabel subtitleLabel;
    JLabel turnLabel;
    JLabel timerLabel;
    JPanel feedbackPanel;
    JLabel resultLabel;
    JPanel historyCard;
    JPanel historyListPanel;

    JPanel digitBoxRow;
    JTextField[] digitBoxes;
    JPanel keypadPanel;

    Timer digitcountdownTimer;
    int digitsecondsLeft;

    ArrayList<String[]> historyList = new ArrayList<>();
    Random rm = new Random();

    public DigitGuessingPanel(CardLayout cardLayout, JPanel mainPanel, LeaderBoard leader,WinPanel winPanel) {
        this.leader = leader;
        this.winPanel=winPanel;
        this.mainPanel=mainPanel;
        this.cardLayout=cardLayout;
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

        titleLabel = new JLabel("Forest Wanderer · Medium", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(AppTheme.TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel mainTitle = new JLabel("Crack the code", SwingConstants.CENTER);
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        mainTitle.setForeground(Color.WHITE);
        mainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        subtitleLabel = new JLabel("Guess digits of number. Green = right spot, amber = wrong spot.");
        subtitleLabel.setFont(AppTheme.BODY_FONT);
        subtitleLabel.setForeground(AppTheme.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        digitBoxRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        digitBoxRow.setOpaque(false);
        digitBoxRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        keypadPanel = new JPanel(new GridLayout(4, 3, 8, 8));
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
                delBtn.addActionListener(e -> handleKeypadPress("DEL"));
                keypadPanel.add(delBtn);
                continue;
            }
            JButton keyBtn = AppTheme.secondaryButton(key);
            keyBtn.addActionListener(e -> handleKeypadPress(key));
            keypadPanel.add(keyBtn);
        }

       RoundedButton guessBtn = AppTheme.primaryButton("Submit Guess");
        guessBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
                guessBtn.setMaximumSize(new Dimension(300, 44));
        

        resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(AppTheme.BODY_FONT);
        resultLabel.setForeground(AppTheme.TEXT_SECONDARY);
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        turnLabel = new JLabel("Turn: 0", SwingConstants.CENTER);
        turnLabel.setFont(AppTheme.BODY_FONT);
        turnLabel.setForeground(AppTheme.TEXT_SECONDARY);
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timerLabel = new JLabel("Time: 30", SwingConstants.CENTER);
        timerLabel.setFont(AppTheme.BODY_FONT);
        timerLabel.setForeground(AppTheme.ACCENT);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        feedbackPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        feedbackPanel.setOpaque(false);
        feedbackPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(titleLabel);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(mainTitle);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(subtitleLabel);
        centerPanel.add(Box.createVerticalStrut(24));
        centerPanel.add(digitBoxRow);
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(keypadPanel);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(guessBtn);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(resultLabel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(feedbackPanel);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(timerLabel);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(turnLabel);

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 0.65;
        centerGbc.weightx = 0.65; centerGbc.weighty = 1.0; 
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(centerPanel, centerGbc);

        historyCard = new JPanel();
        historyCard.setLayout(new BoxLayout(historyCard, BoxLayout.Y_AXIS));
        historyCard.setBackground(AppTheme.CARD);
        historyCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        historyCard.setPreferredSize(new Dimension(260, 320));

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
        for (JTextField box : digitBoxes) {
            box.setText("");
        }
        if (digitBoxes.length > 0) {
            digitBoxes[0].requestFocusInWindow();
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

    // Backspace/delete icon — a keyboard-style backspace shape with an X, drawn manually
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

    public void startNewGame(int difficultyLevel, String playerName) {
        historyList.clear();
        historyListPanel.removeAll();
        historyListPanel.revalidate();
        historyListPanel.repaint();

        int digitCount = cal.getDigitCount(difficultyLevel);
        secretStr = "";
        for (int i = 0; i < digitCount; i++) {
            secretStr += rm.nextInt(10);
        }
        this.playerName = playerName;
        this.difficultyLevel = difficultyLevel;
        this.penalty = cal.getPenalty(difficultyLevel);
        this.turns = 0;
        this.isWon = false;

        if (difficultyLevel == 1) {
            titleLabel.setText(playerName + " · EASY");
        } else if (difficultyLevel == 2) {
            titleLabel.setText(playerName + " · MEDIUM");
        } else if (difficultyLevel == 3) {
            titleLabel.setText(playerName + " · HARD");
        }

        buildDigitBoxes(digitCount);

        turnLabel.setText("Turn: 0");
        resultLabel.setText(" ");
        feedbackPanel.removeAll();
        feedbackPanel.revalidate();
        feedbackPanel.repaint();

        if (digitcountdownTimer != null) digitcountdownTimer.stop();
        digitsecondsLeft = 30;
        timerLabel.setText("Time: " + digitsecondsLeft);
        digitcountdownTimer = new Timer(1000, e -> {
            digitsecondsLeft--;
            timerLabel.setText("Time: " + digitsecondsLeft);
            if (digitsecondsLeft <= 0) {
                digitcountdownTimer.stop();
                handleTimeUp();
            }
        });
        digitcountdownTimer.start();
    }

    private void handleGuess() {
        if (isWon) return;
        String guessStr = readDigitBoxes();
        if (guessStr.length() != secretStr.length()) {
            resultLabel.setText("Please enter exactly " + secretStr.length() + " digits");
            return;
        }
        turns++;
        turnLabel.setText("Turn: " + turns);
        String[] feedback = cal.compareDigits(secretStr, guessStr);
        boolean allCorrect = true;
        for (String f : feedback) if (!f.equals("Correct")) allCorrect = false;

        feedbackPanel.removeAll();
       if (allCorrect) {
    isWon = true;
    digitcountdownTimer.stop();
    int score = cal.scoreCalculate(turns, penalty);
    resultLabel.setText("Found a number");
    leader.addScoreDigit(difficultyLevel, playerName, score);
    addHistoryEntry(guessStr, feedback);

    // ---- WIN PANEL WIRING ----
    String difficultyLabel = difficultyLevel == 1 ? "Easy" : difficultyLevel == 2 ? "Medium" : "Hard";
    winPanel.showResult(playerName, secretStr, turns, score, difficultyLabel, () -> {
        startNewGame(difficultyLevel, playerName);   // "Play Again" = same player/difficulty, fresh secret
        cardLayout.show(mainPanel, "DIGIT_GUESSING");
    });
    cardLayout.show(mainPanel, "WIN");
}else {
            resultLabel.setText(" ");
            for (int i = 0; i < feedback.length; i++) {
                JLabel box = createFeedbackBox(guessStr.charAt(i), feedback[i]);
                feedbackPanel.add(box);
            }
            digitsecondsLeft = 30;
            timerLabel.setText("Time: " + digitsecondsLeft);
            addHistoryEntry(guessStr, feedback);
            clearDigitBoxes();
        }
        feedbackPanel.revalidate();
        feedbackPanel.repaint();
    }

    private JLabel createFeedbackBox(char digit, String feedbackType) {
        JLabel box = new JLabel(String.valueOf(digit), SwingConstants.CENTER);
        box.setOpaque(true);
        box.setPreferredSize(new Dimension(42, 42));
        box.setFont(new Font("Segoe UI", Font.BOLD, 20));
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

    private void addHistoryEntry(String guessStr, String[] feedback) {
        if (historyList.size() >= 5) {
            historyList.remove(0);
            historyListPanel.remove(0);
        }
        historyList.add(new String[]{guessStr});

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(45, 48, 54));
        row.setMaximumSize(new Dimension(220, 38));
        row.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JLabel guessLabel = new JLabel(guessStr);
        guessLabel.setFont(new Font("Consolas", Font.BOLD, 15));
        guessLabel.setForeground(Color.WHITE);

        JPanel dots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        dots.setOpaque(false);
        for (String f : feedback) {
            JComponent dot = createDot(f);
            dots.add(dot);
        }

        row.add(guessLabel, BorderLayout.WEST);
        row.add(dots, BorderLayout.EAST);

        historyListPanel.add(row);
        historyListPanel.add(Box.createVerticalStrut(6));
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    // Small colored dot for history feedback — drawn manually, no font dependency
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
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setMaximumSize(new Dimension(10, 10));
        dot.setOpaque(false);
        return dot;
    }

    private void handleTimeUp() {
        if (isWon) return;
        turns++;
        turnLabel.setText("Turn: " + turns);
        resultLabel.setText("Time's up! Try again.");
        clearDigitBoxes();
        digitsecondsLeft = 30;
        timerLabel.setText("Time: " + digitsecondsLeft);
        digitcountdownTimer.start();
    }
}