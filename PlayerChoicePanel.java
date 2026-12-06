import javax.swing.*;
import java.awt.*;

public class PlayerChoicePanel extends JPanel {
    public PlayerChoicePanel(CardLayout cardLayout, JPanel mainPanel, String onePlayerTarget, String twoPlayerTarget) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout()); // outer layout, only used to center content

        // --- Back button, top-left ---
        JButton backBtn = new JButton("Back");
        backBtn.setFont(AppTheme.BODY_FONT);
        backBtn.setForeground(AppTheme.TEXT_SECONDARY);
        backBtn.setBackground(AppTheme.BACKGROUND);
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setIcon(createBackArrowIcon());
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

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

        // --- Centered content block (title + subtitle + two cards) ---
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 16, 10, 16);

        JLabel title = new JLabel("Choose Mode", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Play solo or challenge a friend on the same device.", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.BODY_FONT);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);

        JPanel onePlayerCard = createMenuCard(IconType.PERSON, "One Player", "Test your skills against the computer.",
        () -> cardLayout.show(mainPanel, onePlayerTarget));
JPanel twoPlayerCard = createMenuCard(IconType.PEOPLE, "Two Player", "Duel a friend locally, take turns guessing.",
        () -> cardLayout.show(mainPanel, twoPlayerTarget));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        content.add(title, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 16, 20, 16);
        content.add(subtitle, gbc);

        gbc.gridy = 2; gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 16, 10, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.weightx = 0.5;
        content.add(onePlayerCard, gbc);

        gbc.gridx = 1; gbc.weightx = 0.5;
        content.add(twoPlayerCard, gbc);

        content.setMaximumSize(new Dimension(700, Integer.MAX_VALUE));
        content.setPreferredSize(new Dimension(700, 260));

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 1.0; centerGbc.weighty = 1.0;
        centerGbc.fill = GridBagConstraints.NONE;
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(content, centerGbc);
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
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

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

private enum IconType { PERSON, PEOPLE }

private JComponent createIconBadge(IconType type) {
    JComponent badge = new JComponent() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(AppTheme.ACCENT);
            g2.fillOval(0, 0, getWidth(), getHeight());

            g2.setColor(AppTheme.BACKGROUND);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int w = getWidth(), h = getHeight();
            int cx = w / 2, cy = h / 2;

            switch (type) {
                case PERSON -> {
                    // single head + shoulders
                    g2.fillOval(cx - 4, cy - 9, 8, 8);
                    g2.drawArc(cx - 8, cy + 1, 16, 10, 0, 180);
                }
                case PEOPLE -> {
                    // two overlapping heads + shoulders
                    g2.fillOval(cx - 9, cy - 8, 7, 7);
                    g2.fillOval(cx + 2, cy - 8, 7, 7);
                    g2.drawArc(cx - 12, cy + 1, 12, 9, 0, 180);
                    g2.drawArc(cx, cy + 1, 12, 9, 0, 180);
                }
            }
            g2.dispose();
        }
    };
    badge.setPreferredSize(new Dimension(40, 40));
    badge.setMaximumSize(new Dimension(40, 40));
    badge.setMinimumSize(new Dimension(40, 40));
    badge.setOpaque(false);
    return badge;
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
}