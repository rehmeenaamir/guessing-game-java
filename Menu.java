
import java.io.IOException;
import java.util.Scanner;

public class Menu {

    boolean isRunning = true;
    boolean mainLoop=true;
    boolean isRunningDigit=true;
    ScoreCalculator cal = new ScoreCalculator();
    LeaderBoard leader = new LeaderBoard();
     OnePlayer play = new OnePlayer(leader);
    public void main() {
        try{
              leader.loadFromFile("scores.txt");
              leader.loadFromFileDigit("scoresDigit.txt");
        }
        catch(IOException e){
            System.out.println("File not found!");
        }
      while(mainLoop){
           System.out.println("Welcome To Number Guessing Game");
              System.out.println("1.Guess by lower or higher");
            System.out.println("2.Guess by digit");
            System.out.println("3.Leaderboard");
            System.out.println("4.Exit");
            
             Scanner input = new Scanner(System.in);
            System.out.print("Enter Choice: ");
            String mainChoice = input.next();
            
            switch(mainChoice){
                case "1":
                 while (isRunning) {
           
            System.out.println("1.One Player");
            System.out.println("2.Two Player");
            System.out.println("3.Back");

            System.out.print("Enter Choice: ");
            String number = input.next();


            switch (number) {
                case "1":
                    play.GuessNumber(cal.getDifficulty(input));
                    break;
                case "2":
                    boolean isSubMenuRunning = true;
                    TwoPlayer play1 = new TwoPlayer(leader);
                    while (isSubMenuRunning) {
                        System.out.println("1.Race Mode");
                        System.out.println("2.Give each other number");
                        System.out.println("3.Go back");
                        System.out.print("Enter Choice: ");
                        String choice1 = input.next();
                        switch (choice1) {
                            case "1":
                                play1.race(cal.getDifficulty(input));
                                break;
                            case "2":
                                play1.game();
                                break;
                            case "3":
                                isSubMenuRunning = false;
                                break;
                            default:
                                System.out.println("Enter Valid Choice");
                        }
                    }

                    break;
               
               case "3":
                    isRunning = false;
                    break;
                default:
                    System.out.println("Enter Valid Choice");

            }

        }
                 break;
                case "2":
                  while (isRunningDigit) {
           
            System.out.println("1.One Player");
            System.out.println("2.Two Player");
            System.out.println("3.Back");

            System.out.print("Enter Choice: ");
            String number = input.next();


            switch (number) {
                case "1":
                    play.GuessNumberDigit(cal.getDifficulty(input));
                    break;
                case "2":
                    boolean isSubMenuRunning = true;
                    TwoPlayer play1 = new TwoPlayer(leader);
                    while (isSubMenuRunning) {
                        System.out.println("1.Race Mode");
                        System.out.println("2.Give each other number");
                        System.out.println("3.Go back");
                        System.out.print("Enter Choice: ");
                        String choice1 = input.next();
                        switch (choice1) {
                            case "1":
                                play1.raceDigit(cal.getDifficulty(input));
                                break;
                            case "2":
                                play1.gameDigit();
                                break;
                            case "3":
                                isSubMenuRunning = false;
                                break;
                            default:
                                System.out.println("Enter Valid Choice");
                        }
                    }

                    break;
               
               case "3":
                    isRunningDigit = false;
                    break;
                default:
                    System.out.println("Enter Valid Choice");

            }

        }
                 break;
                 
 case "3":
     leader.leaderBoardMenu(input);
     break;
     case "4":
                    mainLoop = false;
                    try{
                    leader.saveToFile("scores.txt");
                    leader.saveToFileDigit("scoresDigit.txt");
                    }
                    catch(IOException e){
                        System.out.println("Error Found!");
                    }
                    System.out.println("TYSM! for playing our game");
                    break;
    }
      
            }

           

      }
       

}
