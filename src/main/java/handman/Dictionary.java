package handman;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Dictionary {
    public static class WordEntry {
        public String word;
        public String category;
        public String difficulty;
        public String hint;

        public WordEntry(String word, String category, String difficulty, String hint) {
            this.word = word;
            this.category = category;
            this.difficulty = difficulty;
            this.hint = hint;
        }
    }

    // все слова
    private final List<WordEntry> words = new ArrayList<>();

    public Dictionary(ResourceLoader loader) {
        // все строки
        List<String> lines = loader.loadWordsRaw();

        for (String line : lines) {
            String s = line.trim();
            if (s.isEmpty()) continue;      // скип пустые

            // слово;категория;сложность;подсказка
            String[] parts = s.split(";");
            if (parts.length < 3) {
                continue;
            }

            String word = parts[0].trim().toLowerCase();
            String category = parts[1].trim().toLowerCase();
            String difficulty = parts[2].trim().toUpperCase();

            String hint = "";
            if (parts.length >= 4) {
                hint = parts[3].trim();
            }

            // слишком короткие скип
            if (word.length() < 3) continue;

            words.add(new WordEntry(word, category, difficulty, hint));
        }
    }

    public boolean isEmpty() {
        return words.isEmpty();
    }

    public String randomCategory(Random rnd) {
        // уникальные категории
        List<String> categories = new ArrayList<>();
        for (WordEntry w : words) {
            if (!categories.contains(w.category)) {
                categories.add(w.category);
            }
        }
        //вывод рандомного
        return categories.get(rnd.nextInt(categories.size()));
    }

    public String randomDifficulty(Random rnd) {
        // случайная сложность
        String[] diffs = {"EASY", "MEDIUM", "HARD"};
        return diffs[rnd.nextInt(diffs.length)];
    }

    public WordEntry randomWord(String categoryOrNull, String diffOrNull, Random rnd) {
        String category = categoryOrNull;
        String diff = diffOrNull;

        // случайно не выбрано
        if (category == null) category = randomCategory(rnd);
        if (diff == null) diff = randomDifficulty(rnd);

        // фильтр
        List<WordEntry> filtered = new ArrayList<>();
        for (WordEntry w : words) {
            if (w.category.equals(category.toLowerCase()) && w.difficulty.equals(diff.toUpperCase())) {
                filtered.add(w);
            }
        }

        // рандомное слово если в фильтре ничо
        if (filtered.isEmpty()) {
            return words.get(rnd.nextInt(words.size()));
        }

        // рандомное слово из филтра
        return filtered.get(rnd.nextInt(filtered.size()));
    }

    public int maxMistakesForDifficulty(String difficulty) {
        if ("EASY".equalsIgnoreCase(difficulty)) return 8;
        if ("MEDIUM".equalsIgnoreCase(difficulty)) return 7;
        return 6; // HARD
    }

    public List<String> getCategoriesForDifficulty(String difficulty) {
        // категории для сложности
        List<String> categories = new ArrayList<>();
        for (WordEntry w : words) {
            if (w.difficulty.equalsIgnoreCase(difficulty)) {
                if (!categories.contains(w.category)) {
                    categories.add(w.category);
                }
            }
        }

        // если нет категорий возврат всех
        if (categories.isEmpty()) {
            for (WordEntry w : words) {
                if (!categories.contains(w.category)) {
                    categories.add(w.category);
                }
            }
        }

        return categories;
    }
}