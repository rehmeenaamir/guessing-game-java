
import java.util.Random;
import java.util.Scanner;

public class OnePlayer {
    LeaderBoard leader;
public OnePlayer(LeaderBoard leader){
    this.leader = leader;
}
   
   

    Random rm = new Random();//created the object of random class and store in it rm so that we can use rm to complete funtionality
   
    Scanner input = new Scanner(System.in);//created object scanner class 
    ScoreCalculator cal=new ScoreCalculator();

    public void GuessNumber(int difficultyLevel) {
         int turns = 0;//initialize variable to count the turns of user took to guess number
         boolean isWon = false;//initialized variable to terminate ehile loop when user guess the number correctly
       System.out.print("Enter your name: ");
String playerName = input.nextLine();
        int number = rm.nextInt(cal.getMaxRange(difficultyLevel));//a line of code that generates a rsndom number between 0 to 999
        int penalty =cal.getPenalty(difficultyLevel);
        System.out.println("Welcome to Guessing Game");

        while (!isWon) {//this loop will return infinite time unless and untill isWon become true
            turns++;
            System.out.println("Turn: " + turns);
            System.out.print("Enter Number: ");
            int num = input.nextInt();
            if (num == number) {
                isWon = true;              
                int score =cal.scoreCalculate(turns,penalty);
                System.out.println("Congratulation!You guessed the number rigt. It was " + number + " You guessed it in " + turns + "turns");
                System.out.println("Score: "+score);
                  leader.addScore(difficultyLevel, playerName, score);
            } else if (num > number) {
                System.out.println("Number is higher");
            } else {
                System.out.println("Number is lower");
            }
        }
    }
    public void GuessNumberDigit(int difficultyLevel) {
        boolean isWonDigit=false;
         int turnsDigit = 0;//initialize variable to count the turns of user took to guess number
       System.out.print("Enter your name: ");
String playerName = input.nextLine();
        int digitCount = cal.getDigitCount(difficultyLevel);
int penalty = cal.getPenalty(difficultyLevel);
String secretStr = "";
for (int i = 0; i < digitCount; i++) {
    secretStr = secretStr + rm.nextInt(10);
}
       
        while (!isWonDigit) {//this loop will return infinite time unless and untill isWon become true
            turnsDigit++;
            System.out.println("Turn: " + turnsDigit);
            System.out.print("Enter Number: ");
            int guessNumber = input.nextInt();
                  String guessStr = String.valueOf(guessNumber);
           
String[] feedback = cal.compareDigits(secretStr, guessStr);

boolean allCorrect = true;
for (int i = 0; i < feedback.length; i++) {
    if (!feedback[i].equals("Correct")) {
        allCorrect = false;
    }
}

if (allCorrect) {
    isWonDigit = true;
    int score =cal.scoreCalculate(turnsDigit,penalty);
                System.out.println("Congratulation!You guessed the number rigt. It was " +  secretStr + " You guessed it in " + turnsDigit + "turns");
                System.out.println("Score: "+score);
  leader.addScoreDigit(difficultyLevel, playerName, score);}
else {
for (int i = 0; i < feedback.length; i++) {
    System.out.println("Position " + i + ": " + guessStr.charAt(i) + " - " + feedback[i]);
}
}
            
            
        }
    }
}
