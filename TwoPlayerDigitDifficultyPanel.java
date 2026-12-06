import javax.swing.*;
import java.awt.*;

public class TwoPlayerDigitDifficultyPanel extends JPanel {
    public TwoPlayerDigitDifficultyPanel(CardLayout cardLayout, JPanel mainPanel, TwoNamesPanel twoDigitNamesPanel) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // --- Back button, top-left ---
        JButton backBtn = createBackButton();
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "DIGIT_TWO_PLAYER_MODE"));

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
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 16, 10, 16);

        JLabel title = new JLabel("Choose a difficulty", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Higher difficulty means more digits to guess.", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.BODY_FONT);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);

        JPanel easyCard = createMenuCard("1", new Color(0x3F, 0xCF, 0x8E), "Easy",
                "2 digits to guess.",
                () -> { twoDigitNamesPanel.setDifficulty(1); cardLayout.show(mainPanel, "TWO_DIGIT_RACE_NAMES"); });

        JPanel mediumCard = createMenuCard("2", new Color(0xEA, 0xB3, 0x08), "Medium",
                "4 digits to guess.",
                () -> { twoDigitNamesPanel.setDifficulty(2); cardLayout.show(mainPanel, "TWO_DIGIT_RACE_NAMES"); });

        JPanel hardCard = createMenuCard("3", new Color(0xE2, 0x49, 0x3F), "Hard",
                "6 digits to guess.",
                () -> { twoDigitNamesPanel.setDifficulty(3); cardLayout.show(mainPanel, "TWO_DIGIT_RACE_NAMES"); });

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        content.add(title, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 16, 20, 16);
        content.add(subtitle, gbc);

        gbc.gridy = 2; gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 8, 10, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.weightx = 1.0 / 3;
        content.add(easyCard, gbc);

        gbc.gridx = 1;
        content.add(mediumCard, gbc);

        gbc.gridx = 2;
        content.add(hardCard, gbc);

        content.setMaximumSize(new Dimension(760, Integer.MAX_VALUE));
        content.setPreferredSize(new Dimension(760, 260));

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

    private JPanel createMenuCard(String number, Color badgeColor, String title, String description, Runnable onClick) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(230, 130));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JComponent badge = createNumberBadge(number, badgeColor);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.TITLE_FONT);
        titleLabel.setForeground(AppTheme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(AppTheme.BODY_FONT);
        descLabel.setForeground(AppTheme.TEXT_SECONDARY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(badge);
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

    private JComponent createNumberBadge(String number, Color color) {
        JComponent badge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.setColor(AppTheme.BACKGROUND);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(number);
                int textHeight = fm.getAscent();
                g2.drawString(number, (getWidth() - textWidth) / 2, (getHeight() + textHeight) / 2 - 2);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(36, 36));
        badge.setMaximumSize(new Dimension(36, 36));
        badge.setMinimumSize(new Dimension(36, 36));
        badge.setOpaque(false);
        return badge;
    }
}