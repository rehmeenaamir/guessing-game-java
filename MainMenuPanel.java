import javax.swing.*;
import java.awt.*;

public class MainMenuPanel extends JPanel {
    public MainMenuPanel(CardLayout cardLayout, JPanel mainPanel, LeaderboardPanel leaderboardPanel, LeaderBoard leader, Runnable onExit) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout()); // outer layout, used only to center the inner content

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 16, 10, 16);

      

JLabel title = new JLabel("Welcome To Number Guess", SwingConstants.CENTER);
title.setFont(new Font("Segoe UI", Font.BOLD, 32)); // bigger, standalone size — not AppTheme.TITLE_FONT
title.setForeground(AppTheme.TEXT_PRIMARY);

JLabel subtitle = new JLabel("Master the art of deduction in two distinct game modes.", SwingConstants.CENTER);
subtitle.setFont(AppTheme.BODY_FONT);
subtitle.setForeground(AppTheme.TEXT_SECONDARY);

        JPanel higherLowerCard = createMenuCard(IconType.HIGHER_LOWER,"Higher or lower", "Guess if the number is higher or lower.",
        () -> cardLayout.show(mainPanel, "PLAYER_CHOICE"));
JPanel digitCard = createMenuCard(IconType.DIGIT_GRID,"Digit guess", "Match each digit individually.",
        () -> cardLayout.show(mainPanel, "DIGIT_PLAYER_CHOICE"));
JPanel leaderboardCard = createMenuCard(IconType.TROPHY,"Leaderboard", "See top scores across all modes.", () -> {
    leaderboardPanel.refresh(leader);
    cardLayout.show(mainPanel, "LEADERBOARD");
});

        RoundedButton exitBtn = AppTheme.secondaryButton("Exit");
        exitBtn.addActionListener(e -> onExit.run());

        // --- Title ---
       gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
gbc.fill = GridBagConstraints.HORIZONTAL;
gbc.weightx = 1.0; gbc.weighty = 0.0;
gbc.insets = new Insets(4, 16, 4, 16);

gbc.gridy = 1;
content.add(title, gbc);

gbc.gridy = 2;
gbc.insets = new Insets(4, 16, 20, 16); // extra bottom space before cards
content.add(subtitle, gbc);

// shift everything below down by 2 rows (cards → gridy=3, leaderboard → gridy=4, exit → gridy=5)

        // --- Two cards side by side ---
        gbc.gridy = 3; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0.0;

        gbc.gridx = 0; gbc.weightx = 0.5;
        content.add(higherLowerCard, gbc);

        gbc.gridx = 1; gbc.weightx = 0.5;
        content.add(digitCard, gbc);

        // --- Leaderboard, full width ---
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        content.add(leaderboardCard, gbc);

        // --- Exit button, small ---
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(10, 16, 16, 16); // breathing room above + below Exit
        content.add(exitBtn, gbc);

        // --- Center the whole "content" block inside the window ---
        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0; outer.gridy = 0;
        outer.weightx = 1.0; outer.weighty = 1.0;
        outer.fill = GridBagConstraints.NONE;   // don't stretch content, just center it
        outer.anchor = GridBagConstraints.CENTER;

        // Cap the WIDTH only (so it doesn't sprawl edge-to-edge on wide windows).
        // Do NOT cap the height — let GridBagLayout size it from its actual children
        // (eyebrow + title + subtitle + 2 cards + leaderboard card + exit button).
        // Capping height at a fixed number (e.g. 420) was cutting the Exit button off,
        // regardless of window size, because the real content needed ~500+px.
        content.setMaximumSize(new Dimension(800, Integer.MAX_VALUE));
        content.setPreferredSize(new Dimension(800, 520));

        add(content, outer);
    }

    private JPanel createMenuCard(IconType iconType, String title, String description, Runnable onClick) {
    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(AppTheme.CARD);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
    ));
    card.setCursor(new Cursor(Cursor.HAND_CURSOR));
    card.setPreferredSize(new Dimension(300, 130));
    card.setMaximumSize(new Dimension(300, 130));


    JComponent iconBadge = createIconBadge(iconType);
    iconBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(AppTheme.TITLE_FONT);
    titleLabel.setForeground(AppTheme.TEXT_PRIMARY);
    titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel descLabel = new JLabel("<html><body style='width: 220px'>" + description + "</body></html>");
    descLabel.setFont(AppTheme.BODY_FONT);
    descLabel.setForeground(AppTheme.TEXT_SECONDARY);
    descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    card.add(iconBadge);
    card.add(Box.createVerticalStrut(10));
    card.add(titleLabel);
    card.add(Box.createVerticalStrut(6));
    card.add(descLabel);

    card.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseClicked(java.awt.event.MouseEvent e) { onClick.run(); }
        public void mouseEntered(java.awt.event.MouseEvent e) { card.setBackground(AppTheme.SECONDARY_HOVER); }
        public void mouseExited(java.awt.event.MouseEvent e) { card.setBackground(AppTheme.CARD); }
    });

    return card;
}

// Enum for which icon shape to draw
private enum IconType { HIGHER_LOWER, DIGIT_GRID, TROPHY }

private JComponent createIconBadge(IconType type) {
    JComponent badge = new JComponent() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Circle background
            g2.setColor(AppTheme.ACCENT);
            g2.fillOval(0, 0, getWidth(), getHeight());

            // Icon glyph, drawn manually — no font dependency
            g2.setColor(AppTheme.BACKGROUND);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int w = getWidth(), h = getHeight();

            switch (type) {
                case HIGHER_LOWER -> {
                    // up-down arrows
                    int cx = w / 2;
                    g2.drawLine(cx, h / 4, cx, 3 * h / 4);
                    g2.drawLine(cx - 5, h / 4 + 6, cx, h / 4);
                    g2.drawLine(cx + 5, h / 4 + 6, cx, h / 4);
                    g2.drawLine(cx - 5, 3 * h / 4 - 6, cx, 3 * h / 4);
                    g2.drawLine(cx + 5, 3 * h / 4 - 6, cx, 3 * h / 4);
                }
                case DIGIT_GRID -> {
    g2.setFont(new Font("Segoe UI", Font.BOLD, 16));

    FontMetrics fm = g2.getFontMetrics();
    String text = "123";

    int x = (w - fm.stringWidth(text)) / 2;
    int y = (h - fm.getHeight()) / 2 + fm.getAscent();

    g2.drawString(text, x, y);
}
               case TROPHY -> {

    int cx = w / 2;

    g2.drawRoundRect(cx - 7, 10, 14, 10, 5, 5);

    g2.drawArc(cx - 11, 11, 6, 8, 90, 180);
    g2.drawArc(cx + 5, 11, 6, 8, 270, 180);

    g2.drawLine(cx, 20, cx, 26);

    g2.drawLine(cx - 5, 28, cx + 5, 28);

}
            }
            g2.dispose();
        }
    };
    badge.setPreferredSize(new Dimension(34,34));
badge.setMaximumSize(new Dimension(34,34));
badge.setMinimumSize(new Dimension(34,34));
    badge.setOpaque(false);
    return badge;
}
}