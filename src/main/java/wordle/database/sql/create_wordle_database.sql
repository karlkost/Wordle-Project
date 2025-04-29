-- @Author: Michael Wood
USE wordle;

DROP TABLE IF EXISTS words;
CREATE TABLE words (
    word_id INT AUTO_INCREMENT PRIMARY KEY,
    word VARCHAR(8) NOT NULL UNIQUE,
    times_played INT DEFAULT 0 -- Possibly have a second variable for total times used to track all words ever used
);

DROP TABLE IF EXISTS user_words;
CREATE TABLE user_words (
	user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    word_id INT REFERENCES words(word_id) ON DELETE CASCADE,
    times_played INT DEFAULT 0,
    PRIMARY KEY (user_id, word_id)
);

DROP TABLE IF EXISTS users;
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    account_type VARCHAR(10) DEFAULT 'regular',
    total_games_played INT DEFAULT 0,
    total_guesses_made INT DEFAULT 0,
    total_wins INT DEFAULT 0,
    current_streak INT DEFAULT 0,
    best_streak INT DEFAULT 0
);

DROP TABLE IF EXISTS games;
CREATE TABLE games (
    game_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    word_id INT REFERENCES words(word_id) ON DELETE CASCADE,
    game_mode VARCHAR(50) DEFAULT 'standard',
    word_length INT NOT NULL,
    max_guesses INT NOT NULL,
    guesses_made INT DEFAULT 0,
    game_won BOOLEAN DEFAULT NULL,
    elapsed_time DOUBLE DEFAULT NULL,
    game_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS guesses;
CREATE TABLE guesses (
    guess_id INT AUTO_INCREMENT PRIMARY KEY,
    game_id INT REFERENCES games(game_id) ON DELETE CASCADE,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    word_id INT REFERENCES words(word_id) ON DELETE CASCADE,
    guess VARCHAR(8) NOT NULL,
    guess_position INT NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- New table for tracking overall letter usage
DROP TABLE IF EXISTS letters;
CREATE TABLE letters (
    letter_id INT AUTO_INCREMENT PRIMARY KEY,
    letter CHAR(1) UNIQUE NOT NULL,
    times_used INT DEFAULT 0
);

-- Associative table for tracking how many times a user has used each letter
DROP TABLE IF EXISTS user_letters;
CREATE TABLE user_letters (
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    letter_id INT REFERENCES letters(letter_id) ON DELETE CASCADE,
    times_used INT DEFAULT 0,
    PRIMARY KEY (user_id, letter_id)
);

-- Associative table for tracking how many times each letter has been guessed for a word
DROP TABLE IF EXISTS word_letters;
CREATE TABLE word_letters (
    word_id INT REFERENCES words(word_id) ON DELETE CASCADE,
    letter_id INT REFERENCES letters(letter_id) ON DELETE CASCADE,
    times_used INT DEFAULT 0,
    PRIMARY KEY (word_id, letter_id)
);

DROP TABLE IF EXISTS additional_words;
CREATE TABLE additional_words (
    word VARCHAR(8) PRIMARY KEY,
    word_length INT NOT NULL
);

DROP TABLE IF EXISTS excluded_words;
CREATE TABLE excluded_words (
    word VARCHAR(8) PRIMARY KEY,
    word_length INT NOT NULL
);

DROP TABLE IF EXISTS keylog;
CREATE TABLE keylog (
    key_id INT AUTO_INCREMENT PRIMARY KEY,
    input_key VARCHAR(255),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS game_keylog;
CREATE TABLE game_keylog (
    game_id INT REFERENCES games(game_id) ON DELETE CASCADE,
    key_id INT REFERENCES keylog(key_id) ON DELETE CASCADE,
    PRIMARY KEY (game_id, key_id)
);

-- could maybe do daily wordle with events in sql where at midnight it will add a new word to table
-- and the when users go to play it they will get that word