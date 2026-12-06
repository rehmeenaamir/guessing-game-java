import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class AppTheme {

    public static final Color ACCENT_HOVER = new Color(90, 230, 180); // lighter mint on hover
   
    public static final Color BACKGROUND = new Color(10, 20, 15);
public static final Color CARD = new Color(18, 32, 25);
public static final Color BORDER = new Color(35, 56, 48);
public static final Color ACCENT = new Color(52, 211, 153);
public static final Color TEXT_PRIMARY = new Color(234, 245, 239);
public static final Color TEXT_SECONDARY = new Color(127, 168, 148);
public static final Color CORRECT = new Color(74, 222, 128);
public static final Color WRONG = new Color(248, 113, 113);// red

    // Naye colors — secondary buttons ke liye (jaise Easy/Medium/Hard, One/Two Player)
  public static final Color SECONDARY = new Color(24, 40, 32);
public static final Color SECONDARY_HOVER = new Color(32, 52, 42);

    public static final Font TITLE_FONT = new Font("Verdana", Font.BOLD, 20);
public static final Font BODY_FONT = new Font("Verdana", Font.PLAIN, 13);

    // Primary button — accent color wala (jaise "Submit guess", "Continue")
    public static RoundedButton primaryButton(String text) {
        return new RoundedButton(text, ACCENT, ACCENT_HOVER, Color.WHITE);
    }

    // Secondary button — muted color wala (jaise "Easy", "One Player")
    public static RoundedButton secondaryButton(String text) {
        return new RoundedButton(text, SECONDARY, SECONDARY_HOVER, TEXT_PRIMARY);
    }
   
  
}
