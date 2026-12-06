
import java.util.Scanner;
import java.util.Random;

public class TwoPlayer {//public class declared with the name "GuessingGame"
    LeaderBoard leader;

    public TwoPlayer(LeaderBoard leader) {
        this.leader = leader;
    }

    public void race(int difficultyLevel) {

        boolean isWon = false;//initialized variable to terminate ehile loop when user guess the number correctly
        int turnsOne = 0;//initialize variable to count the turns of user took to guess number
        int turnsTwo = 0;
        int userTurn = 0;
        Random rm = new Random();//created the object of random class and store in it rm so that we can use rm to complete funtionality
          ScoreCalculator cal = new ScoreCalculator();

        int number = rm.nextInt(cal.getMaxRange(difficultyLevel));//a line of code that generates a rsndom number between 0 to 999
             
        int penalty = cal.getPenalty(difficultyLevel);//a line of code that generates a rsndom number between 0 to 999

        Scanner input = new Scanner(System.in);//created object scanner class 

        System.out.println("Welcome to Guessing Game");
        System.out.print("Name of player 1: ");
        String playerOne = input.nextLine();
        System.out.print("Name of player 2: ");
        String playerTwo = input.nextLine();

        while (!isWon) {//this loop will return infinite time unless and untill isWon become true
            if (userTurn == 0) {
                turnsOne++;
                System.out.println("Turn of " + playerOne + " :" + turnsOne);
                System.out.print("Enter Number: ");
                int numOne = input.nextInt();
                if (numOne == number) {
                    isWon = true;
                    int score = cal.scoreCalculate(turnsOne, penalty);
                    System.out.println("Congratulation!" + playerOne + ", guessed the number right. It was " + number + " You guessed it in " + turnsOne + "turns");
                    System.out.println("Score: " + score);
                    leader.addScore(difficultyLevel, playerOne, score);
                } else if (numOne > number) {
                    System.out.println("Number you guessed is higher");
                } else {
                    System.out.println("Number you guessed is lower");

                }
                System.out.println("");

                userTurn = 1;
            } else if (userTurn == 1) {
                turnsTwo++;
                System.out.println("Turn of " + playerTwo + " :" + turnsTwo);
                System.out.print("Enter Number: ");
                int numTwo = input.nextInt();
                if (numTwo == number) {
                    isWon = true;
                    int score = cal.scoreCalculate(turnsTwo, penalty);
                    System.out.println("Congratulation!" + playerTwo + ", guessed the number right. It was " + number + " You guessed it in " + turnsTwo + " turns");
                    System.out.println("Score: " + score);
                    leader.addScore(difficultyLevel, playerTwo, score);
                } else if (numTwo > number) {
                    System.out.println("Number you guessed is higher");
                } else {
                    System.out.println("Number you guessed is lower");

                }
                System.out.println("");

                userTurn = 0;
            }
        }
    }

    public void game() {

        boolean isWon = false;
        int turnsOne = 0;
        int turnsTwo = 0;
        int userTurn = 0;
        Scanner input = new Scanner(System.in);//created object scanner class 

        System.out.print("Name of player 1: ");
        String playerOne = input.nextLine();
        System.out.print("Name of player 2: ");
        String playerTwo = input.nextLine();

        System.out.print(playerOne + ", enter a number for " + playerTwo + " to guess: ");
        int numberOne = input.nextInt();
        System.out.print(playerTwo + ", enter a number for " + playerOne + " to guess: ");
        int numberTwo = input.nextInt();
      

        while (!isWon) {//this loop will return infinite time unless and untill isWon become true

            if (userTurn == 0) {

                turnsOne++;
                System.out.println("Turn of " + playerOne + " :" + turnsOne);
                System.out.print("Enter Number: ");
                int numOne = input.nextInt();
                if (numOne == numberTwo) {
                    isWon = true;
                    System.out.println("Congratulation!" + playerOne + ", guessed the number right. It was " + numberTwo + " You guessed it in " + turnsOne + "turns");
                    leader.addGameScore(playerOne, turnsOne);
                } else if (numOne > numberTwo) {
                    System.out.println("Number you guessed is higher");
                } else {
                    System.out.println("Number you guessed is lower");

                }
                System.out.println("");

                userTurn = 1;
            } else if (userTurn == 1) {

                turnsTwo++;
                System.out.println("Turn of " + playerTwo + " :" + turnsTwo);
                System.out.print("Enter Number: ");
                int numTwo = input.nextInt();
                if (numTwo == numberOne) {
                    isWon = true;
                    System.out.println("Congratulation!" + playerTwo + ", guessed the number right. It was " + numberOne + " You guessed it in " + turnsTwo + " turns");
                    leader.addGameScore(playerTwo, turnsTwo);
                } else if (numTwo > numberOne) {
                    System.out.println("Number you guessed is higher");
                } else {
                    System.out.println("Number you guessed is lower");

                }
                System.out.println("");

                userTurn = 0;

            }
        }
    }

    public void raceDigit(int difficultyLevel) {

        boolean isWonRaceDigit = false;//initialized variable to terminate ehile loop when user guess the number correctly
        int turnsOne = 0;//initialize variable to count the turns of user took to guess number
        int turnsTwo = 0;
        int userTurn = 0;
        ScoreCalculator cal = new ScoreCalculator();
        Random rm = new Random();//created the object of random class and store in it rm so that we can use rm to complete funtionality
        int digitCount = cal.getDigitCount(difficultyLevel);
int penalty = cal.getPenalty(difficultyLevel);
String secretStr = "";
for (int i = 0; i < digitCount; i++) {
    secretStr = secretStr + rm.nextInt(10);
}
        Scanner input = new Scanner(System.in);//created object scanner class 

        System.out.println("Welcome to Guessing Game");
        System.out.print("Name of player 1: ");
        String playerOne = input.nextLine();
        System.out.print("Name of player 2: ");
        String playerTwo = input.nextLine();

        while (!isWonRaceDigit) {//this loop will return infinite time unless and untill isWon become true
            if (userTurn == 0) {
                turnsOne++;
                System.out.println("Turn of " + playerOne + " :" + turnsOne);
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
                    isWonRaceDigit = true;
                    int score = cal.scoreCalculate(turnsOne, penalty);
                    System.out.println("Congratulation!You guessed the number rigt. It was " + secretStr + " You guessed it in " + turnsOne + "turns");
                    System.out.println("Score: " + score);
                    leader.addScoreDigit(difficultyLevel, playerOne, score);
                } else {
                    for (int i = 0; i < feedback.length; i++) {
                        System.out.println("Position " + i + ": " + guessStr.charAt(i) + " - " + feedback[i]);
                    }
                }

                System.out.println("");

                userTurn = 1;
            } else if (userTurn == 1) {
                turnsTwo++;
                System.out.println("Turn of " + playerTwo + " :" + turnsTwo);
                System.out.print("Enter Number: ");
               int guessNumber = input.nextInt();
                String guessStrTwo = String.valueOf(guessNumber);

                String[] feedback = cal.compareDigits(secretStr, guessStrTwo);

                boolean allCorrect = true;
                for (int i = 0; i < feedback.length; i++) {
                    if (!feedback[i].equals("Correct")) {
                        allCorrect = false;
                    }
                }

                if (allCorrect) {
                    isWonRaceDigit = true;
                    int score = cal.scoreCalculate(turnsTwo, penalty);
                    System.out.println("Congratulation!You guessed the number rigt. It was " + secretStr + " You guessed it in " + turnsTwo + "turns");
                    System.out.println("Score: " + score);
                    leader.addScoreDigit(difficultyLevel, playerTwo, score);
                } else {
                    for (int i = 0; i < feedback.length; i++) {
                        System.out.println("Position " + i + ": " + guessStrTwo.charAt(i) + " - " + feedback[i]);
                    }
                }
                System.out.println("");

                userTurn = 0;
            }
        }
    }

    public void gameDigit() {

        boolean isWonGameDigit = false;
        int turnsOne = 0;
        int turnsTwo = 0;
        int userTurn = 0;
        Scanner input = new Scanner(System.in);//created object scanner class 
        ScoreCalculator cal = new ScoreCalculator();

        System.out.print("Name of player 1: ");
        String playerOne = input.nextLine();
        System.out.print("Name of player 2: ");
        String playerTwo = input.nextLine();

        System.out.print(playerOne + ", enter a number for " + playerTwo + " to guess: ");
int secretNumberForTwo = input.nextInt();
String secretStrForTwo = String.valueOf(secretNumberForTwo);

System.out.print(playerTwo + ", enter a number for " + playerOne + " to guess: ");
int secretNumberForOne = input.nextInt();
String secretStrForOne = String.valueOf(secretNumberForOne);
        while (!isWonGameDigit) {//this loop will return infinite time unless and untill isWon become true

            if (userTurn == 0) {
    turnsOne++;
    System.out.println("Turn of " + playerOne + " :" + turnsOne);
    System.out.print("Enter Number: ");
    int guessNumber = input.nextInt();
    String guessStrOne = String.valueOf(guessNumber);
    
    String[] feedback = cal.compareDigits(secretStrForOne, guessStrOne);
    
    boolean allCorrect = true;
    for (int i = 0; i < feedback.length; i++) {
        if (!feedback[i].equals("Correct")) {
            allCorrect = false;
        }
    }
    
    if (allCorrect) {
        isWonGameDigit = true;
        System.out.println("Congratulation!" + playerOne + ", guessed the number right. It was " + secretStrForOne + " You guessed it in " + turnsOne + "turns");
        leader.addGameScoreDigit(playerOne, turnsOne);
    } else {
        for (int i = 0; i < feedback.length; i++) {
            System.out.println("Position " + i + ": " + guessStrOne.charAt(i) + " - " + feedback[i]);
        }
    }
    System.out.println("");
    userTurn = 1;

            } else if (userTurn == 1) {

                turnsTwo++;
                System.out.println("Turn of " + playerTwo + " :" + turnsTwo);
                System.out.print("Enter Number: ");
               int guessNumber = input.nextInt();
                String guessStrTwo = String.valueOf(guessNumber);

                String[] feedback = cal.compareDigits(secretStrForTwo, guessStrTwo);

                boolean allCorrect = true;
                for (int i = 0; i < feedback.length; i++) {
                    if (!feedback[i].equals("Correct")) {
                        allCorrect = false;
                    }
                }

                if (allCorrect) {
                    isWonGameDigit = true;
                    System.out.println("Congratulation!You guessed the number rigt. It was " + secretStrForTwo + " You guessed it in " + turnsTwo + "turns");
                    leader.addGameScoreDigit( playerTwo, turnsTwo);
                } else {
                    for (int i = 0; i < feedback.length; i++) {
                        System.out.println("Position " + i + ": " + guessStrTwo.charAt(i) + " - " + feedback[i]);
                    }
                }
                System.out.println("");


                userTurn = 0;

            }
        }
    }
}
