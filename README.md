# Wordle Application Development Using SCRUM

## Project Description
This project is a mock-up of the popular word-guessing game Wordle. The objective of the game is to guess a hidden five-letter word in six tries or fewer, with feedback provided after each guess to help narrow down the possibilities. This Wordle version has additional features like hints and a ranked system.

This project is extended to have a couple of extra different features as listed below:
- Hints are provided to the user to allow them to come up with better guesses as they play the game
- The user can adjust the length of the word to allow them to guess longer words and give themselves a challenge
- The user can see the most commonly guessed letters and words to allow them to track their choices

## Installation Instructions
Make sure Java 23 is installed from https://www.oracle.com/java/technologies/downloads/#jdk23-windows and run the wordle.jar file using the command line listed below. This will make the need to install Maven or JavaFX redudant as the .jar file allows for a smooth project set up.

```
java -jar wordle.jar
```

## Project Usage Instructions
Type a word into the application and press enter to submit your guess. After submitting a guess, if a letter is grayed, that letter is not in the correct word. If the letter is yellow, the letter is in the word, but in the wrong position. If the letter is green, the letter is in the word and in the right position.

Be sure to look out for hints or commonly guessed letters to improve the quality of your guesses. If you're looking for a challenge, try increasing the number of letters that you would like to guess. If you'd like to exit the application, then hit the `x` button on the top right on the application. 

## The Development Team 
- [Adam Chang](changa@msoe.edu)
- [Jawadul Chowdhury](chowdhuryjawadul@icloud.com)
- [Michael Wood](woodm@msoe.edu)
- [Karl Kosterkiewicz](kosterkiewiczk@msoe.edu)

## Credits and Acknowledgement
This project has been created under the Milwaukee School of Engineering, for the course Software Tools and Processes,
with the course code SWE 2710. To learn more about the Computer Science program at MSOE, click [here](https://catalog.msoe.edu/preview_program.php?catoid=40&poid=2045&returnto=1397).

This project would not have been possible without the guidance of Dr. Pezewski, who is the course instructor and Scrum Master for this project. 