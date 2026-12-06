import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class GameWindow extends JFrame {
    CardLayout cardLayout;
    JPanel mainPanel;
    LeaderBoard leader;

    public GameWindow() {
        setTitle("Number Guessing Game");
        setSize(820, 680);
setMaximumSize(new Dimension(820, 680)); 
setMinimumSize(new Dimension(820, 680)); 
setPreferredSize(new Dimension(820, 680));
setLocationRelativeTo(null);
// GameWindow.java (ya jahan JFrame create hota hai) mein, frame banane ke baad:
addComponentListener(new java.awt.event.ComponentAdapter() {
    @Override
    public void componentResized(java.awt.event.ComponentEvent e) {
        SwingUtilities.invokeLater(() -> {
            getContentPane().revalidate();
            getContentPane().repaint();
        });
    }
});

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(AppTheme.BACKGROUND);
        leader = new LeaderBoard();

        try {
            leader.loadFromFile("scores.txt");
            leader.loadFromFileDigit("scoresDigit.txt");
        } catch (IOException e) {
            System.out.println("No previous save found");
        }

        LeaderboardPanel leaderboardPanel = new LeaderboardPanel(cardLayout, mainPanel, leader);
        
       

        MainMenuPanel menuPanel = new MainMenuPanel(cardLayout, mainPanel, leaderboardPanel, leader, () -> saveAndExit());
        mainPanel.add(menuPanel, "MENU");
        
 WinPanel winPanel = new WinPanel(cardLayout, mainPanel);

        // ---- One Player Higher/Lower ----
        GuessingPanel guessingPanel = new GuessingPanel(cardLayout, mainPanel, leader,winPanel);
        mainPanel.add(guessingPanel, "GUESSING");

        NamePanel namePanel = new NamePanel(cardLayout, mainPanel, guessingPanel);
        mainPanel.add(namePanel, "NAME");

       

        // ---- One Player Digit ----
        DigitGuessingPanel digitGuessingPanel = new DigitGuessingPanel(cardLayout, mainPanel, leader,winPanel);
        mainPanel.add(digitGuessingPanel, "DIGIT_GUESSING");

        DigitNamePanel digitNamePanel = new DigitNamePanel(cardLayout, mainPanel, digitGuessingPanel);
        mainPanel.add(digitNamePanel, "DIGIT_NAME");

        DigitDifficultyPanel digitDiffPanel = new DigitDifficultyPanel(cardLayout, mainPanel, digitNamePanel);
        mainPanel.add(digitDiffPanel, "DIGIT_DIFFICULTY");

        PlayerChoicePanel digitPlayerChoicePanel = new PlayerChoicePanel(cardLayout, mainPanel, "DIGIT_DIFFICULTY", "DIGIT_TWO_PLAYER_MODE");
        mainPanel.add(digitPlayerChoicePanel, "DIGIT_PLAYER_CHOICE");

        mainPanel.add(leaderboardPanel, "LEADERBOARD");
        
//---------------Difficulty Panel higher/Lower OnePlayer------------------//
 DifficultyPanel diffPanel = new DifficultyPanel(cardLayout, mainPanel, namePanel);
        mainPanel.add(diffPanel, "DIFFICULTY");
//-------------------ChoOSE NUMBER OF PLAYER----------------------//
        PlayerChoicePanel playerChoicePanel = new PlayerChoicePanel(cardLayout, mainPanel, "DIFFICULTY", "TWO_PLAYER_MODE");
        mainPanel.add(playerChoicePanel, "PLAYER_CHOICE");
        
        // ---- Two Player Higher/Lower Mode chooser ----
        TwoPlayerModePanel twoPlayerModePanel = new TwoPlayerModePanel(cardLayout, mainPanel, "TWO_DIFFICULTY", "TWO_GAME_NAMES");
        mainPanel.add(twoPlayerModePanel, "TWO_PLAYER_MODE");

        // ---- Two Player Higher/Lower: Race Mode ----
        TwoPlayerGuessingPanel twoPlayerGuessingPanel = new TwoPlayerGuessingPanel(cardLayout, mainPanel, leader,winPanel);
        mainPanel.add(twoPlayerGuessingPanel, "TWO_RACE_GUESSING");

        TwoNamesPanel raceNamesPanel = new TwoNamesPanel(cardLayout, mainPanel, twoPlayerGuessingPanel, "TWO_RACE_GUESSING", "TWO_PLAYER_MODE");
        mainPanel.add(raceNamesPanel, "TWO_NAMES");

        TwoPlayerDifficultyPanel twoPlayerDifficultyPanel = new TwoPlayerDifficultyPanel(cardLayout, mainPanel, raceNamesPanel);
        mainPanel.add(twoPlayerDifficultyPanel, "TWO_DIFFICULTY");

        // ---- Two Player Higher/Lower: Give each other number ----
        TwoPlayerGameGuessingPanel gameGuessingPanel = new TwoPlayerGameGuessingPanel(cardLayout, mainPanel, leader,winPanel);
        mainPanel.add(gameGuessingPanel, "TWO_GAME_GUESSING");

        SecretTwoPanel secretTwoPanel = new SecretTwoPanel(cardLayout, mainPanel, gameGuessingPanel);
        mainPanel.add(secretTwoPanel, "TWO_GAME_SECRET_TWO");

        SecretOnePanel secretOnePanel = new SecretOnePanel(cardLayout, mainPanel, "TWO_GAME_SECRET_TWO", secretTwoPanel);
        mainPanel.add(secretOnePanel, "TWO_GAME_SECRET_ONE");

        TwoNamesPanel gameNamesPanel = new TwoNamesPanel(cardLayout, mainPanel, secretOnePanel, "TWO_GAME_SECRET_ONE", "TWO_PLAYER_MODE");
        mainPanel.add(gameNamesPanel, "TWO_GAME_NAMES");

        // ---- Two Player Digit Mode chooser ----
        TwoPlayerDigitModePanel twoPlayerDigitModePanel = new TwoPlayerDigitModePanel(cardLayout, mainPanel, "TWO_DIGIT_DIFFICULTY", "TWO_DIGIT_GAME_NAMES");
        mainPanel.add(twoPlayerDigitModePanel, "DIGIT_TWO_PLAYER_MODE");

        // ---- Two Player Digit: Race Mode ----
        TwoPlayerDigitGuessingPanel twoPlayerDigitGuessingPanel = new TwoPlayerDigitGuessingPanel(cardLayout, mainPanel, leader,winPanel);
        mainPanel.add(twoPlayerDigitGuessingPanel, "TWO_RACE_GUESSING_DIGIT");

        TwoNamesPanel raceDigitNamesPanel = new TwoNamesPanel(cardLayout, mainPanel, twoPlayerDigitGuessingPanel, "TWO_RACE_GUESSING_DIGIT", "TWO_DIGIT_DIFFICULTY");
        mainPanel.add(raceDigitNamesPanel, "TWO_DIGIT_RACE_NAMES");

        TwoPlayerDigitDifficultyPanel twoPlayerDigitDifficultyPanel = new TwoPlayerDigitDifficultyPanel(cardLayout, mainPanel, raceDigitNamesPanel);
        mainPanel.add(twoPlayerDigitDifficultyPanel, "TWO_DIGIT_DIFFICULTY");

        // ---- Two Player Digit: Give each other number ----
        TwoPlayerDigitGameGuessingPanel digitGameGuessingPanel = new TwoPlayerDigitGameGuessingPanel(cardLayout, mainPanel, leader,winPanel);
        mainPanel.add(digitGameGuessingPanel, "TWO_DIGIT_GAME_GUESSING");

        DigitSecretTwoPanel digitSecretTwoPanel = new DigitSecretTwoPanel(cardLayout, mainPanel, digitGameGuessingPanel);
        mainPanel.add(digitSecretTwoPanel, "TWO_DIGIT_GAME_SECRET_TWO");

        DigitSecretOnePanel digitSecretOnePanel = new DigitSecretOnePanel(cardLayout, mainPanel, "TWO_DIGIT_GAME_SECRET_TWO", digitSecretTwoPanel);
        mainPanel.add(digitSecretOnePanel, "TWO_DIGIT_GAME_SECRET_ONE");

        TwoNamesPanel digitGameNamesPanel = new TwoNamesPanel(cardLayout, mainPanel, digitSecretOnePanel, "TWO_DIGIT_GAME_SECRET_ONE", "DIGIT_TWO_PLAYER_MODE");
        mainPanel.add(digitGameNamesPanel, "TWO_DIGIT_GAME_NAMES");

        mainPanel.add(winPanel, "WIN");
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveAndExit();
            }
        });

        add(mainPanel);
        setVisible(true);
    }

    private void saveAndExit() {
        try {
            leader.saveToFile("scores.txt");
            leader.saveToFileDigit("scoresDigit.txt");
        } catch (IOException e) {
            System.out.println("Save failed");
        }
        System.exit(0);
    }
}