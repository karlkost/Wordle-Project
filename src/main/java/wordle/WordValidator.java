/*
 * Course SWE2710-141
 * Spring 2024-2025
 * File header contains class WordValidator
 * Name: kosterkiewiczk
 * Created 2/13/2025
 */
package wordle;

import javafx.scene.layout.Pane;

import javax.swing.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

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
    private HashMap<Character, Integer> letterCounts;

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
        if (referenceWord.charAt(letterPosition) == userLetter) {
            //user guessed the correct letter at the correct position
            return 2;
        } else if (referenceWord.indexOf(userLetter) > -1) {
            //user guessed a correct letter but not in the correct position
            return 1;
        } else {
            //user guessed letter was not found in reference word
            return 0;
        }
    }

    /**
     * Removes coloring of duplicate letters if only one occurrence is found in the reference word
     *
     * @param userWord - word user guessed
     * @param numCode - 0, 1, 2 based on letter from checkLetterPosition from userWord
     * @return corrected numberCode with no duplicates if not found in referenceWord
     */
    private String checkDuplicates(String userWord, String numCode) {
        letterCounts = new HashMap<>();
        for (char c : referenceWord.toCharArray()) {
            if (letterCounts.containsKey(c)) {
                letterCounts.put(c, letterCounts.get(c) + 1);
            } else {
                letterCounts.put(c, 1);
            }
        }

        StringBuilder correctedCode = new StringBuilder();
        for (int i = 0; i < referenceWord.length(); i++) {
            char c = userWord.charAt(i);
            int num = numCode.charAt(i) - '0';

            if (num == 2) {
                letterCounts.put(c, letterCounts.get(c)-1);
                correctedCode.append(2);
            } else {
                correctedCode.append(0);
            }
        }

        for (int i = 0; i < referenceWord.length(); i++) {
            char c = userWord.charAt(i);
            int num = numCode.charAt(i) - '0';

            if (num == 1 && letterCounts.get(c) > 0) {
                letterCounts.put(c, letterCounts.get(c)-1);
                correctedCode.replace(i, i+1,"1");
            } else if(correctedCode.charAt(i) != '2') {
                correctedCode.replace(i, i+1, "0");
            }
        }

        return correctedCode.toString();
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
    public String validateWord(String userWord) {
        userWord = userWord.toLowerCase();
        StringBuilder guessValidation = new StringBuilder();

        //goes through each letter in word
        for (int i = 0; i < userWord.length(); i++) {
            char c = userWord.charAt(i);
            //gets a numerical value for each letter based on reference word
            int guess = checkLetterPosition(c, i);

            //adds numerical value
            //StringBuilder is faster for appending since Strings are immutable
            guessValidation.append(guess);
        }

        //returns string of values which should be the same length as input word
        return checkDuplicates(userWord, guessValidation.toString());
    } // TODO switch to return an array of TileStates

    public String getReferenceWord() {
        return referenceWord;
    }
}

