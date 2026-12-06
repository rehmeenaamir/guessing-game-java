# Guessing Game (Java Swing)

A desktop guessing game inspired by the social media trend where players try to guess a secret number. You can play against the computer or against a friend, in two different modes.

## Game Modes

**Play options**
- **One Player:** play against the computer, which picks a secret number.
- **Two Player:** two players on the same device, in two variations:
  - **Shared secret:** one secret number, and both players take turns guessing it.
  - **Set for each other:** each player sets a secret number for the other to guess.

**Guessing styles**
- **Higher / Lower:** after each guess, you are told whether the secret number is higher or lower.
- **Digit mode:** you guess the digits of the number. Green means the right digit in the right spot, and amber means the right digit in the wrong spot.

## Features

- Multiple difficulty levels
- One-player and two-player modes
- Score calculation based on your performance
- Leaderboard that saves scores to a file
- Win screen and a custom-styled interface (rounded buttons, themed panels)

## Tech Used

- Java
- Java Swing (GUI)
- File handling (saving scores)
- Object-oriented programming

## How to Run

1. Clone or download this repository.
2. Open the project in NetBeans (or any Java IDE).
3. Run the `GuessingGameGUI` class.

## Screenshots

### Main Menu
![Main menu](menu.png)

### Choose Mode
![Choose mode](player.png)

### Higher or Lower
![Higher or Lower](higher-lower.png)

### Digit Mode
![Digit mode](digit-guess.png)

### Win Screen
![Win screen](win-panel.png)

### Leaderboard
![Leaderboard](leaderboard.png)

## What I Learned

- Building multi-screen GUIs with Swing
- Organizing a larger project into separate classes
- Saving and loading data using files
- Handling game logic and user input

## Future Improvements

- Smarter bot that adjusts to the player
- Sound effects
- Online multiplayer
