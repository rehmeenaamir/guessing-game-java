import javax.swing.*;
import java.awt.*;

public class SecretTwoPanel extends JPanel {
    StringBuilder secretBuilder = new StringBuilder();
    boolean isRevealed = false;

    JLabel displayLabel;
    JLabel errorLabel;
    JLabel turnBadge;

    String playerOne;
    String playerTwo;
    int difficultyLevel;
    String secretOne;

    public SecretTwoPanel(CardLayout cardLayout, JPanel mainPanel, TwoPlayerGameGuessingPanel guessingPanel) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // --- Back button, top-left ---
        JButton backBtn = createBackButton();
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "TWO_PLAYER_MODE"));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(AppTheme.BACKGROUND);
        topPanel.setOpaque(false);
        topPanel.add(backBtn);

        GridBagConstraints topGbc = new GridBagConstraints();
        topGbc.gridx = 0; topGbc.gridy = 0;
        topGbc.weightx = 1.0; topGbc.weighty = 0.0;
        topGbc.fill = GridBagConstraints.HORIZONTAL;
        topGbc.anchor = GridBagConstraints.NORTHWEST;
        add(topPanel, topGbc);

        // --- Centered content ---
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        turnBadge = createTurnBadge("PLAYER 2 TURN");
        turnBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Set the secret number for Player 1", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Choose a number. Keep it hidden!", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.BODY_FONT);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Masked display box with eye toggle ---
        JPanel displayBox = new JPanel(new BorderLayout());
        displayBox.setBackground(AppTheme.CARD);
        displayBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        displayBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        displayBox.setMaximumSize(new Dimension(260, 50));
        displayBox.setPreferredSize(new Dimension(260, 50));

        displayLabel = new JLabel(" ", SwingConstants.CENTER);
        displayLabel.setFont(new Font("Consolas", Font.BOLD, 20));
        displayLabel.setForeground(AppTheme.TEXT_PRIMARY);

        JButton eyeBtn = createEyeButton();
        eyeBtn.addActionListener(e -> {
            isRevealed = !isRevealed;
            updateDisplay();
        });

        displayBox.add(displayLabel, BorderLayout.CENTER);
        displayBox.add(eyeBtn, BorderLayout.EAST);

        // --- Keypad ---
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
                delBtn.addActionListener(e -> handleKeypadPress("DEL"));
                keypadPanel.add(delBtn);
                continue;
            }
            RoundedButton keyBtn = AppTheme.secondaryButton(key);
            keyBtn.addActionListener(e -> handleKeypadPress(key));
            keypadPanel.add(keyBtn);
        }

        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setFont(AppTheme.BODY_FONT);
        errorLabel.setForeground(AppTheme.WRONG);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton startBtn = AppTheme.primaryButton("Start Game");
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startBtn.setMaximumSize(new Dimension(260, 44));
        startBtn.addActionListener(e -> {
            String secretTwoStr = secretBuilder.toString();

            if (secretTwoStr.isBlank()) {
                errorLabel.setText("Please enter a number");
                return;
            }

            int secretTwoNum, secretOneNum;
            try {
                secretTwoNum = Integer.parseInt(secretTwoStr);
                secretOneNum = Integer.parseInt(secretOne);
            } catch (NumberFormatException ex) {
                errorLabel.setText("Something went wrong, try again");
                return;
            }

            guessingPanel.startGameMode(difficultyLevel, playerOne, playerTwo, secretOneNum, secretTwoNum);
            cardLayout.show(mainPanel, "TWO_GAME_GUESSING");
        });

        content.add(turnBadge);
        content.add(Box.createVerticalStrut(14));
        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(20));
        content.add(displayBox);
        content.add(Box.createVerticalStrut(16));
        content.add(keypadPanel);
        content.add(Box.createVerticalStrut(10));
        content.add(errorLabel);
        content.add(Box.createVerticalStrut(14));
        content.add(startBtn);

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 1.0; centerGbc.weighty = 1.0;
        centerGbc.fill = GridBagConstraints.NONE;
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(content, centerGbc);

        updateDisplay();
    }

    private void handleKeypadPress(String key) {
        errorLabel.setText(" ");
        if (key.equals("DEL")) {
            if (secretBuilder.length() > 0) {
                secretBuilder.deleteCharAt(secretBuilder.length() - 1);
            }
        } else {
            if (secretBuilder.length() < 6) {
                secretBuilder.append(key);
            }
        }
        updateDisplay();
    }

    private void updateDisplay() {
        if (secretBuilder.length() == 0) {
            displayLabel.setText(" ");
            return;
        }
        if (isRevealed) {
            displayLabel.setText(secretBuilder.toString());
        } else {
            displayLabel.setText("• ".repeat(secretBuilder.length()).trim());
        }
    }

    public void receiveDataFromPlayerOne(int difficultyLevel, String playerOne, String playerTwo, String secretOne) {
        this.difficultyLevel = difficultyLevel;
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.secretOne = secretOne;
        secretBuilder.setLength(0);
        isRevealed = false;
        updateDisplay();
        errorLabel.setText(" ");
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

    private JButton createEyeButton() {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.TEXT_SECONDARY);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int w = getWidth(), h = getHeight();
                int cx = w / 2, cy = h / 2;

                g2.drawArc(cx - 9, cy - 6, 18, 12, 0, 180);
                g2.drawArc(cx - 9, cy - 6, 18, 12, 180, 180);
                g2.fillOval(cx - 2, cy - 2, 4, 4);

                if (!isRevealed) {
                    g2.drawLine(cx - 9, cy - 6, cx + 9, cy + 6);
                }
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(30, 30));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel createTurnBadge(String text) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(AppTheme.ACCENT.getRed(), AppTheme.ACCENT.getGreen(), AppTheme.ACCENT.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(AppTheme.ACCENT);
        badge.setOpaque(false);
        badge.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return badge;
    }
}