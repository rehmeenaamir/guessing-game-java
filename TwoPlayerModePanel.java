import javax.swing.*;
import java.awt.*;

public class TwoPlayerModePanel extends JPanel {
    public TwoPlayerModePanel(CardLayout cardLayout, JPanel mainPanel, String raceTarget, String gameTarget) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // --- Back button, top-left ---
        JButton backBtn = createBackButton();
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

        JLabel title = new JLabel("Choose Game Type", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Pick how you and your friend want to play.", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.BODY_FONT);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);

        JPanel raceCard = createMenuCard(IconType.RACE, "Race Mode", "Guess the same number, fastest wins.",
                () -> cardLayout.show(mainPanel, raceTarget));
        JPanel gameCard = createMenuCard(IconType.EXCHANGE, "Swap Mode", "Players sets a secret for the other.",
                () -> cardLayout.show(mainPanel, gameTarget));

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
        content.add(raceCard, gbc);

        gbc.gridx = 1; gbc.weightx = 0.5;
        content.add(gameCard, gbc);

        content.setMaximumSize(new Dimension(700, Integer.MAX_VALUE));
        content.setPreferredSize(new Dimension(700, 260));

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 1.0; centerGbc.weighty = 1.0;
        centerGbc.fill = GridBagConstraints.NONE;
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(content, centerGbc);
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

    private JPanel createMenuCard(IconType iconType, String title, String description, Runnable onClick) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(300, 140));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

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

    private enum IconType { RACE, EXCHANGE }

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
                    case RACE -> {
                        // small flag: pole + triangle pennant
                        g2.drawLine(cx - 6, cy - 9, cx - 6, cy + 9);
                        int[] xs = {cx - 6, cx + 7, cx - 6};
                        int[] ys = {cy - 9, cy - 4, cy + 1};
                        g2.fillPolygon(xs, ys, 3);
                    }
                    case EXCHANGE -> {
                        // two curved arrows swapping, drawn as two opposing arcs with arrowheads
                        g2.drawArc(cx - 9, cy - 8, 18, 12, 20, 160);
                        g2.drawLine(cx + 7, cy - 8, cx + 9, cy - 4);
                        g2.drawLine(cx + 7, cy - 8, cx + 3, cy - 7);

                        g2.drawArc(cx - 9, cy - 4, 18, 12, 200, 160);
                        g2.drawLine(cx - 7, cy + 8, cx - 9, cy + 4);
                        g2.drawLine(cx - 7, cy + 8, cx - 3, cy + 7);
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
}