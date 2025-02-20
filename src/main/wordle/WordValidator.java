/*
 * Course: SWE2410-121
 * Fall 2024-2025
 * File header contains class WordValidator
 * Name: kosterkiewiczk
 * Created 2/13/2025
 */
package main.wordle;

/**
 * Course SWE2410-121
 * Fall 2024-2025
 * Class WordValidator Purpose: Validates the user guessed word to the stored reference word
 *
 * @author kosterkiewiczk
 * @version created on 2/13/2025 4:39 PM
 */
public class WordValidator {
    private String referenceWord;

    /**
     * Checks if the letter which the user guessed is in the right position
     * or if it's at any position in the reference word
     *
     * @param userLetter - letter which the user guessed as part of a word
     * @param letterPosition - position of the letter in the user's word
     * @return 2 if the letter is in the correct position for the reference word;
     *         1 if the letter is in the wrong position but exists in the reference word;
     *         0 if the letter is not in the reference word
     */
    private int checkLetterPosition(char userLetter, int letterPosition) {
        if(referenceWord.charAt(letterPosition) == userLetter) {
            return 2;
        } else if(referenceWord.indexOf(userLetter) > -1) {
            return 1;
        } else {
            return 0;
        }
    }

    /**
     * Sets a new reference word for WordValidator
     *
     * @param referenceWord - new word for the validator class to store
     */
    public void setReferenceWord(String referenceWord) {
        this.referenceWord = referenceWord;
    }

    /**
     * Checks if the user word is the
     *
     * @param userWord -
     * @return
     */
    public String validateWord(String userWord) {
        StringBuilder userGuess = new StringBuilder();
        for(int i = 0; i < userWord.length(); i++) {
            char c = userWord.charAt(i);
            int guess = checkLetterPosition(c, i);

            userGuess.append(guess);
        }

        return userGuess.toString();
    }
}

