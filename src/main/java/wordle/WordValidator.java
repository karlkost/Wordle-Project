/*
 * Course SWE2710-141
 * Spring 2024-2025
 * File header contains class WordValidator
 * Name: kosterkiewiczk
 * Created 2/13/2025
 */
package wordle;

import java.util.HashMap;

import wordle.gui.ui.TileState;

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
     * Removes coloring of duplicate letters if only one occurrence is found in the reference word
     *
     * @param userWord - word user guessed
     * @param originalStates - Array of states for each letter in the word
     * @return corrected states for each letter in the word
     */
    private TileState[] checkDuplicates(String userWord, TileState[] originalStates) {
        HashMap<Character, Integer> letterCounts = new HashMap<>();
        for (char c : referenceWord.toCharArray()) {
            if (letterCounts.containsKey(c)) {
                letterCounts.put(c, letterCounts.get(c) + 1);
            } else {
                letterCounts.put(c, 1);
            }
        }

        TileState[] correctedStates = new TileState[originalStates.length];
        for (int i = 0; i < referenceWord.length(); i++) {
            char c = userWord.charAt(i);
            TileState state = originalStates[i];

            if (state == TileState.CORRECT) {
                letterCounts.put(c, letterCounts.get(c)-1);
                correctedStates[i] = TileState.CORRECT;
            } else {
                correctedStates[i] = TileState.INCORRECT;
            }
        }

        for (int i = 0; i < referenceWord.length(); i++) {
            char c = userWord.charAt(i);
            TileState state = originalStates[i];

            if (state == TileState.MISPLACED && letterCounts.get(c) > 0) {
                letterCounts.put(c, letterCounts.get(c)-1);
                correctedStates[i] = TileState.MISPLACED;
            } else if(state != TileState.CORRECT) {
                correctedStates[i] = TileState.INCORRECT;
            }
        }

        return correctedStates;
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
     * @return an array of TileState values which indicate if the letter was guessed correctly
     */
    @SuppressWarnings("exports")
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
        return checkDuplicates(userWord, states);
    }

    public String getReferenceWord() {
        return referenceWord;
    }
}

