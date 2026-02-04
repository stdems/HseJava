package handman;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        ResourceLoader loader = new ResourceLoader();
        Dictionary dictionary = new Dictionary(loader);

        if (dictionary.isEmpty()) {
            System.out.println("Словарь пустой или не найден.");
            return;
        }

        // выбор сложности
        String difficulty = askDifficulty(scanner);

        // выбор категории
        String category = askCategory(scanner, dictionary, difficulty);

        // слово по сложности + категории
        Dictionary.WordEntry entry = dictionary.randomWord(category, difficulty, random);

        int maxMistakes = dictionary.maxMistakesForDifficulty(entry.difficulty);

        // стадии челика
        List<String> stages = loader.loadHangmanStages();
        if (stages.isEmpty()) {
            System.out.println("hangman.txt пустой или не найден");
            return;
        }

        // попытки для челика
        if (stages.size() - 1 < maxMistakes) {
            maxMistakes = stages.size() - 1;
        }

        if (entry.word.length() < 3) {
            System.out.println("Некорректная длина слова");
            return;
        }

        GameSession session = new GameSession(entry.word, maxMistakes, entry.category, entry.difficulty, entry.hint);
        GameEngine engine = new GameEngine();

        System.out.println("=== ВИСЕЛИЦА ===");
        System.out.println("Категория: " + session.category);
        System.out.println("Сложность: " + session.difficulty);
        System.out.println("Макс ошибок: " + session.maxMistakes);
        System.out.println();

        while (true) {
            System.out.println("----------------------------------------");

            // стадии чела
            int stageIndex = session.mistakesMade;
            if (stageIndex < 0) {
                stageIndex = 0;
            }
            if (stageIndex >= stages.size()) {
                stageIndex = stages.size() - 1;
            }

            System.out.println(stages.get(stageIndex));
            System.out.println("Слово: " + session.maskedWord());
            System.out.println("Ошибки: " + session.mistakesMade + "/" + session.maxMistakes + " (осталось: " + session.attemptsLeft() + ")");

            // подсказка если больше половины ошибки
            if (shouldShowHint(session) && session.hint != null && !session.hint.isEmpty()) {
                System.out.println("Подсказка: " + session.hint);
            }

            System.out.println("Введённые буквы: " + session.guessedLetters);
            System.out.println();

            if (session.isWon()) {
                System.out.println("🎉 Победа! Слово: " + session.answer);
                break;
            }
            if (session.isLost()) {
                System.out.println("----------------------------------------");
                System.out.println(stages.get(stages.size() - 1));
                System.out.println("💀 Поражение! Слово было: " + session.answer);
                break;
            }

            System.out.print("Введи 1 букву: ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.length() != 1) {
                System.out.println("Ввод: \"" + input + "\" -> нужно ввести ОДНУ букву");
                continue;
            }

            char letter = input.charAt(0);
            GameEngine.GuessResult result = engine.guess(session, letter);

            //проверка на наличие
            System.out.println("Ввод: " + input + " -> " + result.message);
        }

        scanner.close();
    }

    private static String askDifficulty(Scanner scanner) {
        //выбор сложности при вызове
        System.out.println("Выбери сложность:");
        System.out.println("1 - EASY");
        System.out.println("2 - MEDIUM");
        System.out.println("3 - HARD");
        System.out.print("Твой выбор (1/2/3) или что угодно другое для рандомного уровня: ");

        String s = scanner.nextLine().trim();

        return switch (s) {
            case "1" -> "EASY";
            case "2" -> "MEDIUM";
            case "3" -> "HARD";
            default -> {
                String[] diffs = {"EASY", "MEDIUM", "HARD"};
                String randomDiff = diffs[new Random().nextInt(diffs.length)];
                System.out.println("Выбора нет в пуле - случайная сложность: " + randomDiff);
                yield randomDiff;
            }
        };
    }

    private static String askCategory(Scanner scanner, Dictionary dictionary, String difficulty) {
        // чтение
        List<String> categories = dictionary.getCategoriesForDifficulty(difficulty);

        System.out.println();
        System.out.println("Доступные категории для " + difficulty + ":");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println((i + 1) + " - " + categories.get(i));
        }
        System.out.print("Выбери категорию (число) или что угодно другое для рандомной категории: ");

        String s = scanner.nextLine().trim();
        try {
            int idx = Integer.parseInt(s) - 1;
            if (idx >= 0 && idx < categories.size()) {
                return categories.get(idx);
            }
        } catch (Exception ignored) {
        }

        // рандом если выбор не найден в пуле
        System.out.println("Выбор не входит в доступный пул, случайный выбор");
        return categories.get(new Random().nextInt(categories.size()));
    }

    private static boolean shouldShowHint(GameSession session) {
        //подсказка если больше половины мистейков
        int half = (session.maxMistakes + 1) / 2;
        return session.mistakesMade >= half;
    }
}