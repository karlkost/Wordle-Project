/**
 * MichaelAI.java
 *
 * @author Michael Wood
 * Created: 4/15/2025
 */
package wordle.ai;

import wordle.game.WordleGame;
import wordle.gui.controller.WordleController;
import wordle.gui.ui.TileState;

import java.util.*;

public class MichaelAI extends SingleGameAISolution {

    private int guessNumber;
    private final int maxGuesses;
    private List<String> validGuesses;
    private final List<String> possibleGuesses;
    private String currentGuess;

    private final boolean DEBUG;

    public MichaelAI(WordleController wordleController, List<WordleGame> wordleGames, boolean debug) {
        super(wordleController, wordleGames);
        this.validGuesses = wordleGames.get(0).getPossibleWords();
        guessNumber = 0;
        this.DEBUG = debug;
        maxGuesses = wordleGames.get(0).getMaxGuesses();
        possibleGuesses = new ArrayList<>(validGuesses);

        if (DEBUG) {
            System.out.println("System Initialized");
            System.out.println("Found all possible guesses:\n" + possibleGuesses);
        }
        currentGuess = "";
    }

    @Override
    protected String generateGuess() {
        if (DEBUG) {
            System.out.println("Generating guess with guess number " + guessNumber);
        }

        if (possibleGuesses.size() <= 2) {
            // If there are only 2 or fewer possible words left, guess the first one. (save time)
            currentGuess = possibleGuesses.get(0);
        } else {
            int remainingGuesses = maxGuesses - guessNumber;
            if (possibleGuesses.size() > remainingGuesses) {
                currentGuess = findOptimalGuess(possibleGuesses);
                //currentGuess = findEliminationGuess(validGuesses);
            } else {
                currentGuess = findOptimalGuess(possibleGuesses);
            }
        }

        if (DEBUG) {
            System.out.println("Guessing: " + currentGuess);
        }

        guessNumber++;
        return currentGuess;
    }

    private String findOptimalGuess(List<String> words) {
        // calculate all frequencies of letters
        // then go through each word and give them a score based on wat letters they have
        // higher score if they have more frequent letters
        final Map<Character, Integer> letterFrequencies = new HashMap<>();
        final Map<Character, Integer> positionFrequencies = new HashMap<>();
        final int wordLength = words.get(0).length();

        for (String word : words) {
            for (int i = 0; i < wordLength; i++) {
                char letter = word.charAt(i);
                letterFrequencies.put(letter, letterFrequencies.getOrDefault(letter, 0) + 1);
                positionFrequencies.put(letter, positionFrequencies.getOrDefault(letter, 0) + 1);
            }
        } // could also test with assigning higher priority to vowels
        // though they likely already show up the most anyways

        if (DEBUG) {
            System.out.println("Found all letter frequencies:\n" + letterFrequencies);
            System.out.println("Found all position frequencies:\n" + positionFrequencies);
        }

        // TODO need a way to not lose scenarios where you get 4 letters right and you waste the rest of the guesses trying to get the last letter
        // ex patch, match, batch, ....
        // store previous guesses / feedback then go back to one of those feedback to get an optimal word

        String optimalWord = "";
        int bestScore = 0;

        for (String word : words) {
            int score = 0;
            Set<Character> uniqueLetters = new HashSet<>();
            for (int i = 0; i < wordLength; i++) {
                char letter = word.charAt(i);

                score += positionFrequencies.get(letter);

                if (uniqueLetters.add(letter)) {
                    score += letterFrequencies.get(letter);
                }
            }
            if (score > bestScore) {
                bestScore = score;
                optimalWord = word;
            }
        }

        if (DEBUG) {
            System.out.println("Best word: " + optimalWord);
            System.out.println("Best score: " + bestScore);
        }

        return optimalWord;
    }

    @Override
    protected void processFeedback(TileState[] feedback) {
        if (DEBUG) {
            System.out.println("Processing feedback for game with guess number " + (guessNumber - 1));
            System.out.println("Feedback: " + Arrays.toString(feedback) + " for guess: " + currentGuess);
        }

        // Count required occurrences for each letter from CORRECT and MISPLACED feedback.
        Map<Character, Integer> requiredCounts = new HashMap<>();
        for (int i = 0; i < feedback.length; i++) {
            if (feedback[i] == TileState.CORRECT || feedback[i] == TileState.MISPLACED) {
                char letter = currentGuess.charAt(i);
                requiredCounts.put(letter, requiredCounts.getOrDefault(letter, 0) + 1);
            }
        }

        // remove all words not possible based off the feedback received.
        List<String> impossibleWords = new ArrayList<>();
        for (String word : possibleGuesses) {
            boolean valid = true;
            for (int i = 0; valid && i < feedback.length; i++) {
                TileState currentState = feedback[i];
                char guessedLetter = currentGuess.charAt(i);
                switch (currentState) {
                    case TileState.CORRECT:
                        if (word.charAt(i) != guessedLetter) {
                            valid = false;
                        }
                        break;
                    case TileState.MISPLACED:
                        if (!word.contains(guessedLetter + "") || word.charAt(i) == guessedLetter) {
                            valid = false;
                        }
                        break;
                    case TileState.INCORRECT:
                        int requiredCount = requiredCounts.getOrDefault(guessedLetter, 0);
                        int actualCount = 0;
                        for (char letter : word.toCharArray()) {
                            if (letter == guessedLetter) {
                                actualCount++;
                            }
                        }
                        if (actualCount > requiredCount) {
                            valid = false;
                        }
                        break;
                }
            }
            if (!valid) {
                impossibleWords.add(word);
            }
        }
        possibleGuesses.removeAll(impossibleWords);

        if (DEBUG) {
            System.out.println("Removed impossible words: " + impossibleWords);
            System.out.println("Possible words after feedback: " + possibleGuesses);
            System.out.println("Total possible words: " + possibleGuesses.size());
        }
    }

    @Override
    protected void resetGameState(List<WordleGame> games) {
        this.validGuesses = games.get(0).getPossibleWords();
        guessNumber = 0;
        possibleGuesses.clear();
        possibleGuesses.addAll(validGuesses);

        if (DEBUG) {
            System.out.println("New Game Started");
            System.out.println("Found all possible guesses:\n" + possibleGuesses);
        }
        this.currentGuess = "";
    }
}
