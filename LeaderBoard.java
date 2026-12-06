
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
public class LeaderBoard {
    ArrayList<ScoreEntry> easyMode=new ArrayList<>();
    ArrayList<ScoreEntry> mediumMode=new ArrayList<>();
    ArrayList<ScoreEntry> hardMode=new ArrayList<>();
     ArrayList<ScoreEntry> gameScore=new ArrayList<>();
      ArrayList<ScoreEntry> easyDigit=new ArrayList<>();
    ArrayList<ScoreEntry> mediumDigit=new ArrayList<>();
    ArrayList<ScoreEntry> hardDigit=new ArrayList<>();
     ArrayList<ScoreEntry> gameDigit=new ArrayList<>();
    public void addScore(int difficultyLevel,String name,int score){
        if(difficultyLevel==1){
            easyMode.add(new ScoreEntry(name,score));
        }
        else if(difficultyLevel==2){
            mediumMode.add(new ScoreEntry(name,score));
        }
        else if(difficultyLevel==3){
            hardMode.add(new ScoreEntry(name,score));
        }
    }
      public void addScoreDigit(int difficultyLevel,String name,int score){
        if(difficultyLevel==1){
            easyDigit.add(new ScoreEntry(name,score));
        }
        else if(difficultyLevel==2){
            mediumDigit.add(new ScoreEntry(name,score));
        }
        else if(difficultyLevel==3){
            hardDigit.add(new ScoreEntry(name,score));
        }
    }
    public void addGameScore(String name,int turns){
        gameScore.add(new ScoreEntry(name,turns));
    }
    public void addGameScoreDigit(String name,int turns){
        gameDigit.add(new ScoreEntry(name,turns));
    }
    
    public void printLeaderboard(int difficultyLevel) {
    if(difficultyLevel==1){
      if(easyMode.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
      Collections.sort(easyMode, (a, b) -> b.score - a.score);
         for(ScoreEntry entry:easyMode){
      System.out.println(entry.name + ": " + entry.score);
    }}}
    else if(difficultyLevel==2){
         if(mediumMode.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
       Collections.sort(mediumMode, (a, b) -> b.score - a.score);
       for(ScoreEntry entry:mediumMode){
      System.out.println(entry.name + ": " + entry.score);
    }}}
    else if(difficultyLevel==3){
         if(hardMode.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
       Collections.sort(hardMode, (a, b) -> b.score - a.score);
       for(ScoreEntry entry:hardMode){
      System.out.println(entry.name + ": " + entry.score);
    }}   } 
    
}
    public void printGameScore(){
         if(gameScore.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
        Collections.sort(gameScore, (a, b) -> a.score - b.score);
         for(ScoreEntry entry:gameScore){
      System.out.println(entry.name + ": " + entry.score+"turns");
    }}
}
      public void printLeaderboardDigit(int difficultyLevel) {
    if(difficultyLevel==1){
      if(easyDigit.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
      Collections.sort(easyDigit, (a, b) -> b.score - a.score);
         for(ScoreEntry entry:easyDigit){
      System.out.println(entry.name + ": " + entry.score);
    }}}
    else if(difficultyLevel==2){
         if(mediumDigit.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
       Collections.sort(mediumDigit, (a, b) -> b.score - a.score);
       for(ScoreEntry entry:mediumDigit){
      System.out.println(entry.name + ": " + entry.score);
    }}}
    else if(difficultyLevel==3){
         if(hardDigit.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
       Collections.sort(hardDigit, (a, b) -> b.score - a.score);
       for(ScoreEntry entry:hardDigit){
      System.out.println(entry.name + ": " + entry.score);
    }}   } 
    
}
    public void printGameScoreDigit(){
         if(gameDigit.isEmpty()){
          System.out.println("EMPTY LIST");
         
      }else{      
        Collections.sort(gameDigit, (a, b) -> a.score - b.score);
         for(ScoreEntry entry:gameDigit){
      System.out.println(entry.name + ": " + entry.score+"turns");
    }}
}
    public void saveToFile(String filename) throws IOException {
    BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
    
    for (ScoreEntry entry : easyMode) {
        writer.write("EASY," + entry.name + "," + entry.score);
        writer.newLine();
    }
    for (ScoreEntry entry : mediumMode) {
        writer.write("MEDIUM," + entry.name + "," + entry.score);
        writer.newLine();
    }
    for (ScoreEntry entry : hardMode) {
        writer.write("HARD," + entry.name + "," + entry.score);
        writer.newLine();
    }
    for (ScoreEntry entry : gameScore) {
        writer.write("GAMESCORE," + entry.name + "," + entry.score);
        writer.newLine();
    }
    
    writer.close();
}
    
 public void saveToFileDigit(String filename) throws IOException {
    BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
    
    for (ScoreEntry entry : easyDigit) {
        writer.write("EASY_DIGIT," + entry.name + "," + entry.score);
        writer.newLine();
    }
    for (ScoreEntry entry : mediumDigit) {
        writer.write("MEDIUM_DIGIT," + entry.name + "," + entry.score);
        writer.newLine();
    }
    for (ScoreEntry entry : hardDigit) {
        writer.write("HARD_DIGIT," + entry.name + "," + entry.score);
        writer.newLine();
    }
    for (ScoreEntry entry : gameDigit) {
        writer.write("GAMESCORE_DIGIT," + entry.name + "," + entry.score);
        writer.newLine();
    }
    
    writer.close();
}
    
public void loadFromFileDigit(String filename) throws IOException {
    BufferedReader reader = new BufferedReader(new FileReader(filename));
    
    String line;
    while ((line = reader.readLine()) != null) {
        String[] parts = line.split(",");
        if (parts[0].equals("EASY_DIGIT")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    easyDigit.add(new ScoreEntry(name, score));
    
}
        else  if (parts[0].equals("MEDIUM_DIGIT")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    mediumDigit.add(new ScoreEntry(name, score));
}
        else if (parts[0].equals("HARD_DIGIT")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    hardDigit.add(new ScoreEntry(name, score));
}
      else  if (parts[0].equals("GAMESCORE_DIGIT")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    gameDigit.add(new ScoreEntry(name, score));
}
        
    }
    
    reader.close();
}
public void loadFromFile(String filename) throws IOException {
    BufferedReader reader = new BufferedReader(new FileReader(filename));
    
    String line;
    while ((line = reader.readLine()) != null) {
        String[] parts = line.split(",");
        if (parts[0].equals("EASY")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    easyMode.add(new ScoreEntry(name, score));
    
}
        else  if (parts[0].equals("MEDIUM")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    mediumMode.add(new ScoreEntry(name, score));
}
        else if (parts[0].equals("HARD")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    hardMode.add(new ScoreEntry(name, score));
}
      else  if (parts[0].equals("GAMESCORE")) {
    String name = parts[1];
    int score = Integer.parseInt(parts[2]);
    gameScore.add(new ScoreEntry(name, score));
}
        
    }
    
    reader.close();
}
public void leaderBoardMenu(Scanner input){
    boolean leaderboard=true;
     while(leaderboard){
     System.out.println("1.Guess by higher or loower");
    System.out.println("2.Guess by digit");
    System.out.println("3.Back");
    System.out.print("Enter Choice: ");
    String choice=input.next();
    switch(choice){
        case "1":
            boolean choiceOne=true;
            while(choiceOne){
             System.out.println("1.Easy");
    System.out.println("2.Medium");
    System.out.println("3.Hard");
    System.out.println("4.Game Mode");
                System.out.println("5.Back");
    System.out.print("Enter Choice: ");
    String choice1 = input.next();
    switch(choice1){
        
    
                case "1":
                   printLeaderboard(1);
                    break;
                case "2":
                   printLeaderboard(2);
                    break;
                    case"3":
                    printLeaderboard(3);
                    break;
                    case "4":
                        printGameScore();
                        break;
                        case"5":
                            choiceOne=false;
                            
            break;}}
            break;
    case"2":
        boolean choiceTwo=true;
        while(choiceTwo){
                    System.out.println("1.Easy");
    System.out.println("2.Medium");
    System.out.println("3.Hard");
    System.out.println("4.Game Mode");
            System.out.println("5.Back");
    System.out.print("Enter Choice: ");
    String choice2 = input.next();
    switch(choice2){
        
    
                case "1":
                    printLeaderboardDigit(1);
                    break;
                case "2":
                    printLeaderboardDigit(2);
                    break;
                    case"3":
                    printLeaderboardDigit(3);
                    break;
                    case "4":
                        printGameScoreDigit();
                        break;
                    case "5":
                        choiceTwo=false;
                        break;
                    default:
                        System.out.println("Enter Valid Number");
    }break;}
    case "3":
    leaderboard=false;
    }}
}
public String getLeaderboardText(int difficultyLevel) {
    ArrayList<ScoreEntry> list;
    if (difficultyLevel == 1) list = easyMode;
    else if (difficultyLevel == 2) list = mediumMode;
    else list = hardMode;
    
    if (list.isEmpty()) {
        return "EMPTY LIST";
    }
    
    Collections.sort(list, (a, b) -> b.score - a.score);
    String result = "";
    for (ScoreEntry entry : list) {
        result = result + entry.name + "-" + entry.score + "\n";
    }
    return result;
}
public String getGameScoreText(){
         if(gameScore.isEmpty()){
          return "EMPTY LIST";
         
      }else{      
        Collections.sort(gameScore, (a, b) -> a.score - b.score);
        String result="";
         for(ScoreEntry entry:gameScore){
      result = result + entry.name + "-" + entry.score + "\n";
    }
          return result;}
        
}
public String getLeaderboardTextDigit(int difficultyLevel) {
    ArrayList<ScoreEntry> list;
    if (difficultyLevel == 1) list = easyDigit;
    else if (difficultyLevel == 2) list = mediumDigit;
    else list = hardDigit;
    
    if (list.isEmpty()) {
        return "EMPTY LIST";
    }
    
    Collections.sort(list, (a, b) -> b.score - a.score);
    String result = "";
    for (ScoreEntry entry : list) {
        result = result + entry.name + "-" + entry.score + "\n";
    }
    return result;
}
public String getGameScoreTextDigit(){
         if(gameDigit.isEmpty()){
          return "EMPTY LIST";
         
      }else{      
        Collections.sort(gameDigit, (a, b) -> a.score - b.score);
        String result="";
         for(ScoreEntry entry:gameDigit){
      result = result + entry.name + "-" + entry.score + "\n";
    }
          return result;
         }
        
}
// Add these 4 methods inside LeaderBoard.java, before the final closing brace.
// They return sorted ScoreEntry lists directly, so the UI can build styled rows
// without parsing "name-score" text (which breaks if a name contains a hyphen).

public ArrayList<ScoreEntry> getSortedLeaderboard(int difficultyLevel) {
    ArrayList<ScoreEntry> list;
    if (difficultyLevel == 1) list = easyMode;
    else if (difficultyLevel == 2) list = mediumMode;
    else list = hardMode;

    ArrayList<ScoreEntry> sorted = new ArrayList<>(list);
    Collections.sort(sorted, (a, b) -> b.score - a.score);
    return sorted;
}

public ArrayList<ScoreEntry> getSortedGameScore() {
    ArrayList<ScoreEntry> sorted = new ArrayList<>(gameScore);
    Collections.sort(sorted, (a, b) -> a.score - b.score);
    return sorted;
}

public ArrayList<ScoreEntry> getSortedLeaderboardDigit(int difficultyLevel) {
    ArrayList<ScoreEntry> list;
    if (difficultyLevel == 1) list = easyDigit;
    else if (difficultyLevel == 2) list = mediumDigit;
    else list = hardDigit;

    ArrayList<ScoreEntry> sorted = new ArrayList<>(list);
    Collections.sort(sorted, (a, b) -> b.score - a.score);
    return sorted;
}

public ArrayList<ScoreEntry> getSortedGameScoreDigit() {
    ArrayList<ScoreEntry> sorted = new ArrayList<>(gameDigit);
    Collections.sort(sorted, (a, b) -> a.score - b.score);
    return sorted;
}
}

