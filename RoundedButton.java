import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class RoundedButton extends JButton {
    private Color baseColor;
    private Color hoverColor;
    private Color textColor;
    private boolean isHovering = false;

    // Remembers the button's two possible looks so setActive() can swap between them
    private Color activeBase, activeHover, activeText;
    private Color inactiveBase, inactiveHover, inactiveText;

    public RoundedButton(String text, Color baseColor, Color hoverColor, Color textColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.textColor = textColor;

        // by default, "active" and "inactive" both look like whatever was passed in
        this.activeBase = baseColor;
        this.activeHover = hoverColor;
        this.activeText = textColor;
        this.inactiveBase = baseColor;
        this.inactiveHover = hoverColor;
        this.inactiveText = textColor;

        setFont(AppTheme.BODY_FONT);
        setForeground(textColor);
        setFocusPainted(false);
        setBorderPainted(false);
                setBorder(BorderFactory.createEmptyBorder());   // yeh line add karo — border insets ZERO kar do
        setContentAreaFilled(false);
        setOpaque(false);
        setMargin(new Insets(8, 16, 8, 16));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                isHovering = true;
                repaint();
            }
            public void mouseExited(MouseEvent e) {
                isHovering = false;
                repaint();
            }
        });
    }

    // Lets a caller define what "active" (selected) vs "inactive" (unselected) should look like.
    // Useful for tab-style / toggle-style buttons like in LeaderboardPanel.
    public void setActiveStyle(Color activeBase, Color activeHover, Color activeText,
                                Color inactiveBase, Color inactiveHover, Color inactiveText) {
        this.activeBase = activeBase;
        this.activeHover = activeHover;
        this.activeText = activeText;
        this.inactiveBase = inactiveBase;
        this.inactiveHover = inactiveHover;
        this.inactiveText = inactiveText;
    }

    // Switches the button to its active or inactive look.
    public void setActive(boolean active) {
        if (active) {
            this.baseColor = activeBase;
            this.hoverColor = activeHover;
            this.textColor = activeText;
        } else {
            this.baseColor = inactiveBase;
            this.hoverColor = inactiveHover;
            this.textColor = inactiveText;
        }
        setForeground(this.textColor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isHovering ? hoverColor : baseColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }

    // Compute size directly from font metrics + margin — never trust super.getPreferredSize(),
    // which is unreliable once setBorderPainted(false)/setContentAreaFilled(false) are set.
    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int textWidth = fm.stringWidth(getText());
        int textHeight = fm.getHeight();
        Insets m = getMargin();
        int width = textWidth + m.left + m.right;
        int height = textHeight + m.top + m.bottom;
        return new Dimension(Math.max(width, 44), Math.max(height, 40));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }
}