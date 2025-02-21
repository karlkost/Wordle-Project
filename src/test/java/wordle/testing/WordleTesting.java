package wordle.testing;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;  


class WordleTesting {


    @Test
    void sampleTest() {
        assertEquals(2, 1+1);
    }

    /**
     * unit test for checking presence of file
     * @param fileName
     */
    @Test
    void testFileEntry() {

        // creating a file object
        File file = new File("src/test/java/wordle/testing/SampleWords.txt");

        // checking if the file exists or not
        assertTrue(file.exists() && !file.isDirectory());
    }

    @ParameterizedTest
    @ValueSource(strings = {"apple", "banana", "cherry"})
    void testLength(String fruit) {
        assertTrue(fruit.length() > 0);  
    }





    


}
