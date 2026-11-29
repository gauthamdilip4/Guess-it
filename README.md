# Guess It — Java Wordle Desktop Game

**Guess It** is an interactive, desktop-based word-guessing game inspired by Wordle, developed in Java as an Object-Oriented Programming (OOP) project. It combines a graphical user interface built with Java Swing, file-based dictionary handling, and persistent storage using MySQL via JDBC.

## Features
- **Interactive GUI (`WordleFrame.java`):** Clean desktop interface for entering guesses, viewing visual feedback on letter accuracy, and tracking remaining attempts.
- **Core Game Logic (`Game.java`):** Handles word selection, guess validation, letter-by-letter matching, and win/loss conditions.
- **Dictionary Support (`wordle_words.txt`):** Loads valid five-letter words from a local word list for dynamic gameplay.
- **Database Integration (`Database.java`):** Connects to a MySQL database using MySQL Connector/J (`mysql-connector-j-26.10.0.jar`) to store and retrieve player scores, game history, or user records.

## Tech Stack
- **Language:** Java (JDK 8 or higher)
- **GUI Framework:** Java Swing / AWT
- **Database:** MySQL
- **Database Driver:** MySQL Connector/J (`mysql-connector-j-26.10.0.jar`)

## Project Structure
```text
├── Main.java                      # Application entry point
├── WordleFrame.java               # Swing GUI window and event handling
├── Game.java                      # Core Wordle game mechanics and validation
├── Database.java                  # JDBC connection and MySQL queries
├── wordle_words.txt               # Word bank for the game
└── mysql-connector-j-26.10.0.jar  # MySQL JDBC driver
