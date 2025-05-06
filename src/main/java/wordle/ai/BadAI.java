/*
 * Course: SWE2410-121
 * Fall 2024-2025
 * File header contains class BetterAI
 * Name: kosterkiewiczk
 * Created 4/15/2025
 */
package wordle.ai;

import wordle.game.WordleGame;
import wordle.gui.controller.WordleController;
import wordle.gui.ui.TileState;

import java.util.*;

/**
 * Course SWE2710-141
 * Spring 2024-2025
 * Class BadAI Purpose: Implementing a bad AI solution
 *
 * @author kosterkiewiczk
 * @version created on 4/15/2025 3:13 PM
 */
public class BadAI extends AISolution {
    private final List<String> allWords;
    private List<String> possibleWords;
    private final Integer[] characterFrequency;
    private final Map<Integer, Integer>[] characterPositionFrequency;
    private String guessedWord;
    private int numberOfGuesses;
    private Map<Integer, Character> greenLetters;
    private Map<Character, Set<Integer>> yellowLetters;
    private Set<Character> greyLetters;
    private final Map<Character, Integer> duplicateLetters;
    private final double POS_WEIGHT;

    public BadAI(WordleController wordleController, List<WordleGame> wordleGames) {
        super(wordleController, wordleGames);
        allWords = wordleController.getGames().get(0).getPossibleWords();

        POS_WEIGHT = 1.5;
        duplicateLetters = new HashMap<>();

        characterFrequency = new Integer[26];
        Arrays.fill(characterFrequency, 0);

        characterPositionFrequency = new HashMap[26];
        for (int i = 0; i < characterPositionFrequency.length; i++) {
            characterPositionFrequency[i] = new HashMap<>();
        }

        resetGameState(null);
    }

    /**
     * Must be implemented by competitors to generate their next guess.
     *
     * @return the next guessed word
     */
    @Override
    protected String generateGuess() {
        if (numberOfGuesses == 0) {
            guessedWord = getFirstWord();
        } else {
            guessedWord = getNextWord();
        }
        numberOfGuesses++;
        System.out.println("Guess: " + guessedWord);
        return guessedWord;
    }

    /**
     * Gets the first word from the entire un-filtered word list
     * @return The word with the highest score from all possible words
     */
    private String getFirstWord() {
        int highestScore = Integer.MIN_VALUE;
        String bestWord = allWords.get(0);

        for (String word : allWords) {
            int wordScore = 0;
            Set<Character> charEntries = new HashSet<>();
            for (int j = 0; j < word.length(); j++) {
                char ch = word.charAt(j);
                //ensures no duplicate character are in the first entry
                if (charEntries.contains(ch)) {
                    wordScore = -1;
                    break;
                } else {
                    charEntries.add(ch);
                }

                //total appearance of characters
                wordScore += characterFrequency[ch - 'a'];
                //weighted total of position appearance
                wordScore += (int) (POS_WEIGHT * characterPositionFrequency[ch - 'a'].get(j));
            }

            if (wordScore > highestScore) {
                highestScore = wordScore;
                bestWord = word;
            }
        }

        return bestWord;
    }

    /**
     * Use the filtered string to go through each word and give it a score
     * @return The word with the highest score
     */
    private String getNextWord() {
        int highestScore = Integer.MIN_VALUE;
        String bestWord = possibleWords.get(0);

        for (String word : possibleWords) {
            int wordScore = 0;

            Set<Character> charDuplicates = new HashSet<>();
            for (int j = 0; j < word.length(); j++) {
                char ch = word.charAt(j);

                //total appearance of characters
                wordScore += characterFrequency[ch - 'a'];
                //weighted total of position appearance
                wordScore += (int) (POS_WEIGHT * characterPositionFrequency[ch - 'a'].get(j));
                charDuplicates.add(ch);
            }

            wordScore += (charDuplicates.size() - word.length()) * 3000;

            if (wordScore > highestScore) {
                highestScore = wordScore;
                bestWord = word;
            }
        }

        return bestWord;
    }

    private List<String> filterWords(List<String> words) {
        List<String> possibleWords = new ArrayList<>();

        for (String word : words) {
            boolean isValid = true;

            Map<Character, Integer> lettersFrequency = new HashMap<>();
            Set<Character> seenYellowLetters = new HashSet<>();
            for (int i = 0; isValid && i < word.length(); i++) {
                char ch = word.charAt(i);
                lettersFrequency.merge(ch, 1, Integer::sum);

                if (greyLetters.contains(ch)) {
                    isValid = false;
                }

                if (yellowLetters.containsKey(ch)) {
                    // If this yellow letter is in a wrong position
                    if (yellowLetters.get(ch).contains(i)) {
                        isValid = false;
                    } else {
                        seenYellowLetters.add(ch);
                    }
                }

                if (greenLetters.containsKey(i) && greenLetters.get(i) != ch) {
                    isValid = false;
                }

                if (lettersFrequency.get(ch) > duplicateLetters.get(ch)) {
                    isValid = false;
                }
            }


            // make sure all yellow letters appear in new words but not in previous positions
            if (!seenYellowLetters.containsAll(yellowLetters.keySet())) {
                isValid = false;
            }

            if (isValid) {
                possibleWords.add(word);
            }
        }

        return possibleWords;
    }

    /**
     * Process the feedback from the submitted guess.
     * Competitors can update AI strategy based on the feedback.
     *
     * @param feedback the feedback string from the game
     */
    @Override
    protected void processFeedback(int gameIndex, TileState[] feedback) {
        for (int i = 0; i < feedback.length; i++) {
            char ch = guessedWord.charAt(i);

            switch (feedback[i]) {
                case CORRECT:
                    greenLetters.put(i, ch);
                    break;
                case MISPLACED:
                    yellowLetters.computeIfAbsent(ch, k -> new HashSet<>()).add(i);
                    break;
            }
        }

        for (int i = 0; i < feedback.length; i++) {
            char ch = guessedWord.charAt(i);

            if (feedback[i] == TileState.INCORRECT) {
                if (yellowLetters.containsKey(ch) || greenLetters.containsValue(ch)) {
                    duplicateLetters.merge(ch, -1, Integer::sum);
                } else {
                    greyLetters.add(ch);
                }
            }
        }

        possibleWords = filterWords(possibleWords);
    }

    /**
     * Reset any internal state that should be restarted for new games.
     */
    @Override
    protected void resetGameState(List<WordleGame> games) {
        numberOfGuesses = 0;
        greenLetters = new HashMap<>();
        yellowLetters = new HashMap<>();
        greyLetters = new LinkedHashSet<>();
        possibleWords = new ArrayList<>(allWords);
        duplicateLetters.clear();

        createAlgorithm();
        System.out.println("\n\n\n");
    }

    private void createAlgorithm() {
        for (char ch = 'a'; ch <= 'z'; ch++) {
            duplicateLetters.put(ch, 3);
        }

        //creates a frequency count for each letter found in every word in the database
        for (String word : allWords) {
            for (int i = 0; i < word.length(); i++) {
                char c = Character.toLowerCase(word.charAt(i));
                int num = c - 'a';

                //total character count
                characterFrequency[num] += 1;

                //add to positional character frequency
                characterPositionFrequency[num].merge(i, 1, Integer::sum);
            }
        }
    }
}

