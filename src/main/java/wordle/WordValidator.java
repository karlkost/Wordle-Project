/*
 * Course SWE2710-141
 * Spring 2024-2025
 * File header contains class WordValidator
 * Name: kosterkiewiczk
 * Created 2/13/2025
 */
package wordle;

import wordle.gui.TileState;

/**
 * Course SWE2710-141
 * Spring 2024-2025
 * Class WordValidator Purpose: Validates the user guessed word against the stored reference word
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
     * @return a TileState value which indicates if the letter was guessed correctly
     */
    private TileState checkLetterPosition(char userLetter, int letterPosition) {
        if (referenceWord.charAt(letterPosition) == userLetter) {
            //user guessed the correct letter at the correct position
            return TileState.CORRECT;
        } else if (referenceWord.indexOf(userLetter) > -1) {
            //user guessed a correct letter but not in the correct position
            return TileState.MISPLACED;
        } else {
            //user guessed letter was not found in reference word
            return TileState.INCORRECT;
        }
    }

    /**
     * Sets a new reference word for WordValidator
     *
     * @param referenceWord - new word for the validator class to store
     */
    public void setReferenceWord(String referenceWord) {
        this.referenceWord = referenceWord.toLowerCase();
    }

    /**
     * Compares each letter of the user guessed word to the reference word and returns numbers
     *
     * @param userWord - the users guess for reference word
     * @return a String comprised of numbers from checkLetterPosition for the controller to parse
     *         and display how close the guessed word was
     */
    public TileState[] validateWord(String userWord) {
        userWord = userWord.toLowerCase();
        TileState[] states = new TileState[userWord.length()];
        //goes through each letter in word
        for (int i = 0; i < userWord.length(); i++) {
            char c = userWord.charAt(i);
            //gets a numerical value for each letter based on reference word
            TileState state = checkLetterPosition(c, i);

            states[i] = state;
        }

        //returns an array of TileStates which should be the same length as input word
        return states;
    }

    public String getReferenceWord() {
        return referenceWord;
    }
}

