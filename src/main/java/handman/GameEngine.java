package handman;

public class GameEngine {
    // результат одного хода
    public static class GuessResult {
        public boolean hit;             // угадал букву
        public boolean alreadyGuessed;  // вводили ли букву раньше
        public String message;

        public GuessResult(boolean hit, boolean alreadyGuessed, String message) {
            this.hit = hit;
            this.alreadyGuessed = alreadyGuessed;
            this.message = message;
        }
    }

    public GuessResult guess(GameSession session, char letter) {
        letter = Character.toLowerCase(letter);

        if (!Character.isLetter(letter)) {
            return new GuessResult(false, false, "Нужно вводить только букву");
        }

        // если вводили то не тратим попытку
        if (session.guessedLetters.contains(letter)) {
            return new GuessResult(false, true, "Эту букву уже вводили");
        }

        // пишем что эту букву уже использ
        session.guessedLetters.add(letter);

        boolean found = false; // встретилась ли буква в слове

        // пробегаемся по слову и открываем все совпадения
        for (int i = 0; i < session.answer.length(); i++) {
            if (session.answer.charAt(i) == letter) {
                // открываем букву в маске на нужной позиции
                session.mask[i] = letter;
                found = true;
            }
        }

        // хотя бы одно совпадение
        if (found) {
            return new GuessResult(true, false, "Есть такая буква!");
        } else {
            // увеличиваем количество ошибок
            session.mistakesMade++;
            return new GuessResult(false, false, "Неправильно");
        }
    }
}