import javax.swing.*;
import java.awt.*;

public class NamePanel extends JPanel {
    JTextField nameField;
    int difficultyLevel;
    private static final String DEFAULT_NAME = "Forest Wanderer";

    public void setDifficulty(int level) {
        this.difficultyLevel = level;
    }
    public String getPlayerName() {
        return nameField.getText();
    }
    public int getDifficultyLevel() {
        return difficultyLevel;
    }

    public NamePanel(CardLayout cardLayout, JPanel mainPanel, GuessingPanel guessingPanel) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // --- Back button, top-left ---
        JButton backBtn = new JButton("Back");
        backBtn.setFont(AppTheme.BODY_FONT);
        backBtn.setForeground(AppTheme.TEXT_SECONDARY);
        backBtn.setBackground(AppTheme.BACKGROUND);
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setIcon(createBackArrowIcon());
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "DIFFICULTY"));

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

        // --- The centered card ---
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JComponent iconBadge = createIconBadge();
        iconBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Identify yourself", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setPreferredSize(new Dimension(360, 32)); // force enough width, no ellipsis
title.setMaximumSize(new Dimension(360, 32));

        JLabel subtitle = new JLabel("Set your legend in the forest", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.BODY_FONT);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setPreferredSize(new Dimension(360, 20)); // same trick
subtitle.setMaximumSize(new Dimension(360, 20));

        JLabel fieldLabel = new JLabel("Player name");
        fieldLabel.setFont(AppTheme.BODY_FONT);
        fieldLabel.setForeground(AppTheme.TEXT_SECONDARY);
        fieldLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Field with overlay placeholder (the ONLY name field in this panel) ---
        int fieldWidth = 340;
        int fieldHeight = 40;

        JLayeredPane fieldContainer = new JLayeredPane();
        fieldContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        fieldContainer.setPreferredSize(new Dimension(fieldWidth, fieldHeight));
        fieldContainer.setMaximumSize(new Dimension(fieldWidth, fieldHeight));
        fieldContainer.setMinimumSize(new Dimension(fieldWidth, fieldHeight));

        nameField = new JTextField();
        nameField.setFont(AppTheme.BODY_FONT);
        nameField.setForeground(AppTheme.TEXT_PRIMARY);
        nameField.setBackground(AppTheme.BACKGROUND);
        nameField.setCaretColor(AppTheme.TEXT_PRIMARY);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        nameField.setBounds(0, 0, fieldWidth, fieldHeight);

        JLabel placeholderLabel = new JLabel("Enter your name");
        placeholderLabel.setFont(AppTheme.BODY_FONT);
        placeholderLabel.setForeground(AppTheme.TEXT_SECONDARY);
        placeholderLabel.setBounds(13, 0, fieldWidth - 26, fieldHeight);
        placeholderLabel.setVerticalAlignment(SwingConstants.CENTER);

        fieldContainer.add(nameField, Integer.valueOf(0));
        fieldContainer.add(placeholderLabel, Integer.valueOf(1));

        nameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            private void toggle() {
                placeholderLabel.setVisible(nameField.getText().isEmpty());
            }
        });

        RoundedButton continueBtn = AppTheme.primaryButton("Let's play");
        continueBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        continueBtn.setMaximumSize(new Dimension(340, 44));
        continueBtn.addActionListener(e -> {
            String name = nameField.getText().isBlank() ? DEFAULT_NAME : nameField.getText();
            guessingPanel.startNewGame(difficultyLevel, name);
            cardLayout.show(mainPanel, "GUESSING");
        });

        card.add(iconBadge);
        card.add(Box.createVerticalStrut(14));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(fieldLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(fieldContainer);   
        card.add(Box.createVerticalStrut(20));
        card.add(continueBtn);

        card.setMaximumSize(new Dimension(440, 380));
        card.setPreferredSize(new Dimension(440, 380));

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 1.0; centerGbc.weighty = 1.0;
        centerGbc.fill = GridBagConstraints.NONE;
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(card, centerGbc);
    }

    private JComponent createIconBadge() {
        JComponent badge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(AppTheme.BACKGROUND);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2, cy = getHeight() / 2;
                g2.fillOval(cx - 5, cy - 11, 10, 10);
                g2.drawArc(cx - 10, cy + 1, 20, 12, 0, 180);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(48, 48));
        badge.setMaximumSize(new Dimension(48, 48));
        badge.setMinimumSize(new Dimension(48, 48));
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