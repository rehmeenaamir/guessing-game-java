import javax.swing.*;
import java.awt.*;

public class TwoNamesPanel extends JPanel {
    JTextField nameOneField, nameTwoField;
    int difficultyLevel;
    private static final String DEFAULT_NAME_ONE = "Forest Wanderer";
    private static final String DEFAULT_NAME_TWO = "River Voyager";

    public void setDifficulty(int level) {
        this.difficultyLevel = level;
    }

    public TwoNamesPanel(CardLayout cardLayout, JPanel mainPanel, TwoPlayerStarter starter, String targetCard, String backTarget) {
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // --- Back button, top-left ---
        JButton backBtn = createBackButton();
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, backTarget));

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

        JComponent iconBadge = createPeopleBadge();
        iconBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Name your players", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setPreferredSize(new Dimension(360, 32));
        title.setMaximumSize(new Dimension(360, 32));

        JLabel subtitle = new JLabel("Both legends will be remembered by the forest", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.BODY_FONT);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setPreferredSize(new Dimension(360, 20));
        subtitle.setMaximumSize(new Dimension(360, 20));

        int fieldWidth = 340;
        int fieldHeight = 40;

        // --- Player 1 field ---
        JLabel labelOne = new JLabel("Player 1 name");
        labelOne.setFont(AppTheme.BODY_FONT);
        labelOne.setForeground(AppTheme.TEXT_SECONDARY);
        labelOne.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameOneField = new JTextField();
        JLayeredPane fieldContainerOne = createFieldWithPlaceholder(nameOneField, "Enter player 1 name", fieldWidth, fieldHeight);
        fieldContainerOne.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Player 2 field ---
        JLabel labelTwo = new JLabel("Player 2 name");
        labelTwo.setFont(AppTheme.BODY_FONT);
        labelTwo.setForeground(AppTheme.TEXT_SECONDARY);
        labelTwo.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameTwoField = new JTextField();
        JLayeredPane fieldContainerTwo = createFieldWithPlaceholder(nameTwoField, "Enter player 2 name", fieldWidth, fieldHeight);
        fieldContainerTwo.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton continueBtn = AppTheme.primaryButton("Let's play");
        continueBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        continueBtn.setMaximumSize(new Dimension(fieldWidth, 44));
        continueBtn.addActionListener(e -> {
            String nameOne = nameOneField.getText().isBlank() ? DEFAULT_NAME_ONE : nameOneField.getText();
            String nameTwo = nameTwoField.getText().isBlank() ? DEFAULT_NAME_TWO : nameTwoField.getText();
            starter.startNewGame(difficultyLevel, nameOne, nameTwo);
            cardLayout.show(mainPanel, targetCard);
        });

        card.add(iconBadge);
        card.add(Box.createVerticalStrut(14));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(labelOne);
        card.add(Box.createVerticalStrut(6));
        card.add(fieldContainerOne);
        card.add(Box.createVerticalStrut(16));
        card.add(labelTwo);
        card.add(Box.createVerticalStrut(6));
        card.add(fieldContainerTwo);
        card.add(Box.createVerticalStrut(22));
        card.add(continueBtn);

        card.setMaximumSize(new Dimension(440, 460));
        card.setPreferredSize(new Dimension(440, 460));

        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0; centerGbc.gridy = 1;
        centerGbc.weightx = 1.0; centerGbc.weighty = 1.0;
        centerGbc.fill = GridBagConstraints.NONE;
        centerGbc.anchor = GridBagConstraints.CENTER;
        add(card, centerGbc);
    }

    // Builds a JLayeredPane containing the given field plus an overlay placeholder label
    private JLayeredPane createFieldWithPlaceholder(JTextField field, String placeholderText, int width, int height) {
        JLayeredPane container = new JLayeredPane();
        container.setPreferredSize(new Dimension(width, height));
        container.setMaximumSize(new Dimension(width, height));
        container.setMinimumSize(new Dimension(width, height));

        field.setFont(AppTheme.BODY_FONT);
        field.setForeground(AppTheme.TEXT_PRIMARY);
        field.setBackground(AppTheme.BACKGROUND);
        field.setCaretColor(AppTheme.TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setBounds(0, 0, width, height);

        JLabel placeholderLabel = new JLabel(placeholderText);
        placeholderLabel.setFont(AppTheme.BODY_FONT);
        placeholderLabel.setForeground(AppTheme.TEXT_SECONDARY);
        placeholderLabel.setBounds(13, 0, width - 26, height);
        placeholderLabel.setVerticalAlignment(SwingConstants.CENTER);

        container.add(field, Integer.valueOf(0));
        container.add(placeholderLabel, Integer.valueOf(1));

        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { toggle(); }
            private void toggle() {
                placeholderLabel.setVisible(field.getText().isEmpty());
            }
        });

        return container;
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

    // Two overlapping heads badge — matches the "Two Player" icon style used in PlayerChoicePanel
    private JComponent createPeopleBadge() {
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

                g2.fillOval(cx - 10, cy - 8, 8, 8);
                g2.fillOval(cx + 2, cy - 8, 8, 8);
                g2.drawArc(cx - 13, cy + 2, 14, 10, 0, 180);
                g2.drawArc(cx - 1, cy + 2, 14, 10, 0, 180);

                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(48, 48));
        badge.setMaximumSize(new Dimension(48, 48));
        badge.setMinimumSize(new Dimension(48, 48));
        badge.setOpaque(false);
        return badge;
    }
}