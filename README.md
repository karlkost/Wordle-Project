# Wordle Application Development Using SCRUM

## Project Description
This project is a mock-up of the popular word-guessing game Wordle. The objective of the game is to guess a hidden word in a limited number of tries, with feedback provided after each guess to help narrow down the possibilities. This Wordle version has additional features like hints, adjustable word length, and a ranked system.

### Key Features:
- **Hints**: Provides hints to the user to help them make better guesses.
- **Adjustable Word Length**: Allows users to adjust the length of the word for a more challenging experience.
- **Commonly Guessed Letters and Words**: Displays the most commonly guessed letters and words to help users track their choices.
- **Ranked System**: Tracks user performance and ranks them accordingly.
- **Asynchronous Stats Saving**: Ensures that game statistics are saved asynchronously without causing database conflicts.
- **User and Word Management**: Manages user data and word lists efficiently.

## Installation Instructions
Make sure Java 23 is installed from [Oracle's official website](https://www.oracle.com/java/technologies/downloads/#jdk23-windows) and run the `wordle.jar` file using the command line listed below. This will make the need to install Maven or JavaFX redundant as the `.jar` file allows for a smooth project setup.

```sh
java -jar wordle.jar
```

## Project Usage Instructions
1. **Start the Game**: Launch the application and start a new game.
2. **Make a Guess**: Type a word into the application and press enter to submit your guess.
3. **Feedback**: After submitting a guess:
    - **Gray Letter**: The letter is not in the correct word.
    - **Yellow Letter**: The letter is in the word but in the wrong position.
    - **Green Letter**: The letter is in the word and in the correct position.
4. **Hints**: Look out for hints to improve the quality of your guesses.
5. **Adjust Word Length**: Increase the number of letters for a more challenging game.
6. **Track Performance**: View commonly guessed letters and words to track your choices.
7. **Exit**: Click the `x` button on the top right of the application to exit.

## The Development Team
- **Michael Wood**
   - [GitHub](https://github.com/woodrmichael)
   - [LinkedIn](https://www.linkedin.com/in/woodrmichael)
   - [Email](mailto:woodm@msoe.edu)
- **Karl Kosterkiewicz**
   - [GitLab](https://gitlab.com/kosterkk)
   - [LinkedIn](https://www.linkedin.com/in/kosterkiewiczk)
   - [Email](mailto:kosterkiewiczk@msoe.edu)
- **Jawadul Chowdhury**
   - [GitHub](https://github.com/chowdhuryj-github)
   - [LinkedIn](https://www.linkedin.com/in/chowdhuryj-computer-science)
   - [Email](mailto:chowdhuryjawadul@icloud.com)
- **Adam Chang**
   - [GitLab](https://gitlab.com/changa962)
   - [LinkedIn](https://www.linkedin.com/in/adamchangcs)
   - [Email](mailto:changa@msoe.edu)

## Credits and Acknowledgement
This project has been created under the Milwaukee School of Engineering, for the course Software Tools and Processes,
with the course code SWE 2710. To learn more about the Computer Science program at MSOE, click [here](https://catalog.msoe.edu/preview_program.php?catoid=40&poid=2045&returnto=1397).

This project would not have been possible without the guidance of Dr. Pezewski, who is the course instructor and Scrum Master for this project. 