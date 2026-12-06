import javax.swing.*;
import java.awt.*;

/**
 * Generic "You Won" screen, shared across all game modes (one-player /
 * two-player, higher-lower / digit). Call showResult(...) right before
 * navigating to this card to populate it with that game's outcome, and
 * pass a Runnable for what "Play Again" should do (since that differs
 * per mode — e.g. show the NAME card again, or re-call startNewGame on
 * the same guessing panel).
 */
public class WinPanel extends JPanel {

    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel turnsValueLabel;
    private JLabel scoreValueLabel;
    private JLabel difficultyValueLabel;

    private Runnable onPlayAgain;

    public WinPanel(CardLayout cardLayout, JPanel mainPanel) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // --- Trophy badge with glow ring ---
        JComponent trophyBadge = createTrophyBadge();
        trophyBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- "YOU WON" eyebrow ---
        JLabel eyebrow = new JLabel("YOU WON", SwingConstants.CENTER);
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        eyebrow.setForeground(AppTheme.ACCENT);
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Title: "Well guessed, {name}!" ---
        titleLabel = new JLabel("Well guessed!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(AppTheme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setMaximumSize(new Dimension(400, 34));

        // --- Subtitle: "The number was {secret}" ---
        subtitleLabel = new JLabel(" ", SwingConstants.CENTER);
        subtitleLabel.setFont(AppTheme.BODY_FONT);
        subtitleLabel.setForeground(AppTheme.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Stat row: Turns / Score / Difficulty ---
        JPanel statRow = new JPanel(new GridLayout(1, 3, 10, 0));
        statRow.setOpaque(false);
        statRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        statRow.setMaximumSize(new Dimension(360, 74));
        statRow.setPreferredSize(new Dimension(360, 74));

        JPanel turnsCard = createStatCard();
        turnsValueLabel = addStatLabels(turnsCard, "Turns");

        JPanel scoreCard = createStatCard();
        scoreValueLabel = addStatLabels(scoreCard, "Score");

        JPanel difficultyCard = createStatCard();
        difficultyValueLabel = addStatLabels(difficultyCard, "Difficulty");

        statRow.add(turnsCard);
        statRow.add(scoreCard);
        statRow.add(difficultyCard);

        // --- Buttons ---
        RoundedButton playAgainBtn = AppTheme.primaryButton("Play Again");
        playAgainBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        playAgainBtn.setMaximumSize(new Dimension(360, 46));
        playAgainBtn.addActionListener(e -> {
            if (onPlayAgain != null) onPlayAgain.run();
        });

        RoundedButton mainMenuBtn = AppTheme.secondaryButton("Main Menu");
        mainMenuBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainMenuBtn.setMaximumSize(new Dimension(360, 46));
        mainMenuBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

        content.add(trophyBadge);
        content.add(Box.createVerticalStrut(16));
        content.add(eyebrow);
        content.add(Box.createVerticalStrut(6));
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(4));
        content.add(subtitleLabel);
        content.add(Box.createVerticalStrut(24));
        content.add(statRow);
        content.add(Box.createVerticalStrut(26));
        content.add(playAgainBtn);
        content.add(Box.createVerticalStrut(10));
        content.add(mainMenuBtn);

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 0;
        centerGbc.weightx = 1.0; centerGbc.weighty = 1.0;
        centerGbc.fill = GridBagConstraints.NONE;
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(content, centerGbc);
    }

    /**
     * Populates the panel with a specific game's result and sets what
     * "Play Again" should do. Call this immediately before
     * cardLayout.show(mainPanel, "WIN").
     */
    public void showResult(String playerName, String secretDisplay, int turns, int score, String difficultyLabel, Runnable onPlayAgain) {
        titleLabel.setText("Well guessed, " + playerName + "!");
        subtitleLabel.setText("The number was " + secretDisplay);
        turnsValueLabel.setText(String.valueOf(turns));
        scoreValueLabel.setText(String.valueOf(score));
        difficultyValueLabel.setText(difficultyLabel);
        this.onPlayAgain = onPlayAgain;
    }

    // Rounded stat card (Turns / Score / Difficulty), matches the app's card style
    private JPanel createStatCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(AppTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
        return card;
    }

    // Adds a value label (big, accent-colored) + a small caption label to a stat card.
    // Returns the value label so the caller can update it later.
    private JLabel addStatLabels(JPanel card, String caption) {
        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(AppTheme.ACCENT);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel captionLabel = new JLabel(caption, SwingConstants.CENTER);
        captionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        captionLabel.setForeground(AppTheme.TEXT_SECONDARY);
        captionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(valueLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(captionLabel);

        return valueLabel;
    }

    // Trophy icon inside a glowing accent circle
   private JComponent createTrophyBadge() {
    JComponent badge = new JComponent() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // outer glow ring
            g2.setColor(new Color(AppTheme.ACCENT.getRed(), AppTheme.ACCENT.getGreen(), AppTheme.ACCENT.getBlue(), 45));
            g2.fillOval(0, 0, w, h);

            // solid inner circle
            int pad = 10;
            g2.setColor(AppTheme.ACCENT);
            g2.fillOval(pad, pad, w - pad * 2, h - pad * 2);

            // trophy glyph — centered around cx, cy
            g2.setColor(AppTheme.BACKGROUND);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = w / 2, cy = h / 2;

            g2.drawRoundRect(cx - 8, cy - 14, 16, 10, 5, 5);          // cup body
            g2.drawArc(cx - 11, cy - 13, 6, 8, 90, 180);              // left handle
            g2.drawArc(cx + 5, cy - 13, 6, 8, 270, 180);              // right handle
            g2.drawLine(cx, cy - 4, cx, cy + 2);                      // stem
            g2.drawLine(cx - 5, cy + 4, cx + 5, cy + 4);              // base

            g2.dispose();   // <-- ye wapas add karna zaroori hai
        }
    };
    badge.setPreferredSize(new Dimension(76, 76));
    badge.setMaximumSize(new Dimension(76, 76));
    badge.setMinimumSize(new Dimension(76, 76));
    badge.setOpaque(false);
    return badge;
}
}