package handman;

import java.util.HashSet;
import java.util.Set;

public class GameSession {
    // загаданное слово
    public String answer;
    // текущее состояние (х___й)
    public char[] mask;
    // все введенные
    public Set<Character> guessedLetters = new HashSet<>();
    public int mistakesMade;
    public int maxMistakes;

    public String category;
    public String difficulty;
    public String hint;

    public GameSession(String answer, int maxMistakes, String category, String difficulty, String hint) {
        this.answer = answer;
        this.maxMistakes = maxMistakes;
        this.category = category;
        this.difficulty = difficulty;
        this.hint = hint;

        // маска слова
        this.mask = new char[answer.length()];
        for (int i = 0; i < answer.length(); i++) {
            char c = answer.charAt(i);
            if (Character.isLetter(c)) {
                mask[i] = '_';
            } else {
                mask[i] = c;
            }
        }

        this.mistakesMade = 0;
    }

    public boolean isWon() {
        for (char c : mask) {
            if (c == '_') return false;
        }
        return true;
    }

    public boolean isLost() {
        return mistakesMade >= maxMistakes;
    }

    public int attemptsLeft() {
        return maxMistakes - mistakesMade;
    }

    public String maskedWord() {
        StringBuilder sb = new StringBuilder();
        for (char c : mask) {
            sb.append(c).append(' ');
        }
        return sb.toString().trim();
    }
}