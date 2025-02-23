package wordle.testing;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


/**
 * class for Wordle Testing
 */
class WordleTesting {


    /**
     * unit test for checking presence of file
     * @param fileName name of the file
     */
    @Test
    void testFileEntry() {

        // creating a file object
        File file = new File("src/test/java/wordle/testing/SampleWords.txt");

        // checking if the file exists or not
        assertTrue(file.exists() && !file.isDirectory(), "File has been found!");
    }

    /**
     * unit tests for checking the length of a word
     * @param word the string of the word
     * @param length the length of the word
     */
    @ParameterizedTest
    @CsvSource(
        {"apple, 5",
        "banana, 6",
        "dragonfruit, 11"
    })
    void testLength(String word, int length) {

        // checking if the length is equal to the length of the word
        assertEquals(length, word.length(), "The length of the word is correct!");

    }

    /**
     * unit tests for checking the position of a letter
     * @param word the word being used
     * @param letter the letter in that word
     * @param position the position of that letter
     */
    @ParameterizedTest
    @CsvSource(
        {"apple, a, 0",
        "orange, e, 5",
        "banana, a, 1" 
    })
    void testLetterPosition(String word, char letter, int position) {

        // a boolean variable to check if letter is found
        boolean letterFound = false;

        if(word.charAt(position) == letter) {
            letterFound = true;
        }

        // we check if the letter has been found or not
        assertEquals(true, letterFound, "Letter is at the correct position!");

    }  






    


}
