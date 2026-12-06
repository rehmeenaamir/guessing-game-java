
import java.util.Scanner;


public class ScoreCalculator {
    
    public int getDifficulty(Scanner input){
        System.out.println("Difficulty Level");
        System.out.println("1.Easy");
        System.out.println("2.Medium");
        System.out.println("3.difficult");
        System.out.println("Enter Choice");
        int choice = input.nextInt();
        switch(choice){
            case 1:
            return 1;
            case 2:
                return 2;
            case 3:
                return 3;
            
            default:
                System.out.println("Invalid choice! ");
                return 1;
                
        }
        
    } 
    public int getMaxRange(int difficultyLevel){
        
       
        if (difficultyLevel==1){
           return 99;
         
        }
        else  if (difficultyLevel==2){
           return  999;
           
        }
        else if (difficultyLevel==3){
           return 9999;
           
        }
        return 99;
    }
     public int getPenalty(int difficultyLevel){

        if (difficultyLevel==1){
           
            
            return 10;
        }
        else  if (difficultyLevel==2){
          
            return 7;
        }
        else if (difficultyLevel==3){
            
            return 5;
        }
        return 10;
    }
    public int scoreCalculate(int turns,int penalty){
        int score = 100 - (turns * penalty);
        if (score < 10) {
    score = 10;
}
        return score;
    }
    public String[] compareDigits(String secretStr, String guessStr) {
    String[] feedback = new String[secretStr.length()];
    
    for (int i = 0; i < secretStr.length(); i++) {
        if (secretStr.charAt(i) == guessStr.charAt(i)) {
            feedback[i] = "Correct";
        }
    }
    
    for (int i = 0; i < guessStr.length(); i++) {
        if (!"Correct".equals(feedback[i])) {
            if (secretStr.contains(String.valueOf(guessStr.charAt(i)))) {
                feedback[i] = "Incorrect Place";
            } else {
                feedback[i] = "Wrong";
            }
        }
    }
    
    return feedback;
}
    public int getDigitCount(int difficultyLevel){
    if (difficultyLevel==1){
        return 2;
    }
    else if (difficultyLevel==2){
        return 4;
    }
    else if (difficultyLevel==3){
        return 6;
    }
    return 2;
}
}
