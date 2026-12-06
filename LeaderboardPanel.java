import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class LeaderboardPanel extends JPanel {
    LeaderBoard leaderRef;

    boolean showingDigit = false;   // false = Higher/Lower mode, true = Digit mode
    int currentTab = 1;             // 1=Easy, 2=Medium, 3=Hard, 4=Game

    JPanel listPanel;
    JLabel emptyLabel;

    RoundedButton higherLowerToggleBtn, digitToggleBtn;
    RoundedButton easyTab, mediumTab, hardTab, gameTab;

    public LeaderboardPanel(CardLayout cardLayout, JPanel mainPanel, LeaderBoard leader) {
        this.leaderRef = leader;
        setBackground(AppTheme.BACKGROUND);
        setLayout(new GridBagLayout());

        // --- Back button, top-left ---
        JButton backBtn = createBackButton();
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MENU"));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.setBackground(AppTheme.BACKGROUND);
        topRow.add(backBtn);

        GridBagConstraints topGbc = new GridBagConstraints();
        topGbc.gridx = 0; topGbc.gridy = 0;
        topGbc.weightx = 1.0; topGbc.weighty = 0.0;
        topGbc.fill = GridBagConstraints.HORIZONTAL;
        topGbc.anchor = GridBagConstraints.NORTHWEST;
        add(topRow, topGbc);

        // --- Centered content ---
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel title = new JLabel("Leaderboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Top scores across every mode and difficulty.", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.BODY_FONT);
        subtitle.setForeground(AppTheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Mode toggle: Higher/Lower vs Digit ---
        higherLowerToggleBtn = AppTheme.primaryButton("Higher / Lower");
        digitToggleBtn = AppTheme.secondaryButton("Digit");

        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        togglePanel.setOpaque(false);
        togglePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        togglePanel.add(higherLowerToggleBtn);
        togglePanel.add(digitToggleBtn);

        higherLowerToggleBtn.setActiveStyle(AppTheme.ACCENT, AppTheme.ACCENT_HOVER, Color.WHITE,
                AppTheme.SECONDARY, AppTheme.SECONDARY_HOVER, AppTheme.TEXT_PRIMARY);
        digitToggleBtn.setActiveStyle(AppTheme.ACCENT, AppTheme.ACCENT_HOVER, Color.WHITE,
                AppTheme.SECONDARY, AppTheme.SECONDARY_HOVER, AppTheme.TEXT_PRIMARY);

        higherLowerToggleBtn.addActionListener(e -> {
            showingDigit = false;
            refresh(leaderRef);
        });
        digitToggleBtn.addActionListener(e -> {
            showingDigit = true;
            refresh(leaderRef);
        });

        // --- Difficulty tabs: Easy / Medium / Hard / Game ---
        easyTab = AppTheme.secondaryButton("Easy");
        mediumTab = AppTheme.secondaryButton("Medium");
        hardTab = AppTheme.secondaryButton("Hard");
        gameTab = AppTheme.secondaryButton("Game");

        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        tabPanel.setOpaque(false);
        tabPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        tabPanel.add(easyTab);
        tabPanel.add(mediumTab);
        tabPanel.add(hardTab);
        tabPanel.add(gameTab);

        for (RoundedButton tab : new RoundedButton[]{easyTab, mediumTab, hardTab, gameTab}) {
            tab.setActiveStyle(AppTheme.ACCENT, AppTheme.ACCENT_HOVER, Color.WHITE,
                    AppTheme.SECONDARY, AppTheme.SECONDARY_HOVER, AppTheme.TEXT_PRIMARY);
        }

        easyTab.addActionListener(e -> { currentTab = 1; refresh(leaderRef); });
        mediumTab.addActionListener(e -> { currentTab = 2; refresh(leaderRef); });
        hardTab.addActionListener(e -> { currentTab = 3; refresh(leaderRef); });
        gameTab.addActionListener(e -> { currentTab = 4; refresh(leaderRef); });

        // --- Score list card ---
        JPanel listCard = new JPanel(new BorderLayout());
        listCard.setBackground(AppTheme.CARD);
        listCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        listCard.setAlignmentX(Component.CENTER_ALIGNMENT);
        listCard.setPreferredSize(new Dimension(420, 320));
        listCard.setMaximumSize(new Dimension(420, 320));

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        emptyLabel = new JLabel("No scores yet — be the first!", SwingConstants.CENTER);
        emptyLabel.setFont(AppTheme.BODY_FONT);
        emptyLabel.setForeground(AppTheme.TEXT_SECONDARY);
        emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);

        listCard.add(scrollPane, BorderLayout.CENTER);

        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(20));
        content.add(togglePanel);
        content.add(Box.createVerticalStrut(12));
        content.add(tabPanel);
        content.add(Box.createVerticalStrut(20));
        content.add(listCard);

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

    // Refreshes the list and updates which toggle/tab buttons look "active"
    public void refresh(LeaderBoard leader) {
        this.leaderRef = leader;

        // Highlight active mode toggle
        if (showingDigit) {
            swapButtonStyle(digitToggleBtn, true);
            swapButtonStyle(higherLowerToggleBtn, false);
        } else {
            swapButtonStyle(higherLowerToggleBtn, true);
            swapButtonStyle(digitToggleBtn, false);
        }

        // Highlight active difficulty tab
        swapButtonStyle(easyTab, currentTab == 1);
        swapButtonStyle(mediumTab, currentTab == 2);
        swapButtonStyle(hardTab, currentTab == 3);
        swapButtonStyle(gameTab, currentTab == 4);

        ArrayList<ScoreEntry> entries;
        boolean isGameMode = (currentTab == 4);

        if (showingDigit) {
            entries = isGameMode ? leader.getSortedGameScoreDigit() : leader.getSortedLeaderboardDigit(currentTab);
        } else {
            entries = isGameMode ? leader.getSortedGameScore() : leader.getSortedLeaderboard(currentTab);
        }

        listPanel.removeAll();

        if (entries.isEmpty()) {
            listPanel.add(Box.createVerticalStrut(80));
            listPanel.add(emptyLabel);
        } else {
            int rank = 1;
            for (ScoreEntry entry : entries) {
                String scoreLabel = isGameMode ? (entry.score + " turns") : String.valueOf(entry.score);
                listPanel.add(createRankRow(rank, entry.name, scoreLabel));
                listPanel.add(Box.createVerticalStrut(8));
                rank++;
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    // A single row: rank badge, name, score — right-aligned
    private JPanel createRankRow(int rank, String name, String scoreText) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(true);
        row.setBackground(AppTheme.SECONDARY);
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.setMaximumSize(new Dimension(400, 46));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComponent rankBadge = createRankBadge(rank);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(AppTheme.TEXT_PRIMARY);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(rankBadge);
        left.add(nameLabel);

        JLabel scoreLabel = new JLabel(scoreText);
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        scoreLabel.setForeground(AppTheme.ACCENT);

        row.add(left, BorderLayout.WEST);
        row.add(scoreLabel, BorderLayout.EAST);

        return row;
    }

    // Circular rank badge with the rank number drawn manually — top 3 get gold/silver/bronze
    private JComponent createRankBadge(int rank) {
        Color badgeColor;
        if (rank == 1) badgeColor = new Color(234, 179, 8);       // gold
        else if (rank == 2) badgeColor = new Color(192, 192, 192); // silver
        else if (rank == 3) badgeColor = new Color(205, 127, 50);  // bronze
        else badgeColor = AppTheme.BORDER;

        String number = String.valueOf(rank);

        JComponent badge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(badgeColor);
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.setColor(AppTheme.BACKGROUND);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(number);
                int textHeight = fm.getAscent();
                g2.drawString(number, (getWidth() - textWidth) / 2, (getHeight() + textHeight) / 2 - 2);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(28, 28));
        badge.setMaximumSize(new Dimension(28, 28));
        badge.setMinimumSize(new Dimension(28, 28));
        badge.setOpaque(false);
        return badge;
    }

    // Swaps a button between "active" (accent) and "inactive" (secondary/muted) look
    private void swapButtonStyle(RoundedButton btn, boolean active) {
        btn.setActive(active);
    }
}