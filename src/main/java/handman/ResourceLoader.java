package handman;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class ResourceLoader {
    //чтение строк в тхтшниках
    public List<String> loadLines(String fileName) {
        List<String> lines = new ArrayList<>();

        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream(fileName);
            if (is == null) {
                return lines;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
            br.close();
        } catch (Exception e) {
            System.out.println("Ошибка чтения файла: " + fileName);
        }

        return lines;
    }
    //чтение инфы настроек
    public List<String> loadWordsRaw() {
        return loadLines("words.txt");
    }
    //чтение чела
    public List<String> loadHangmanStages() {
        List<String> lines = loadLines("hangman.txt");
        List<String> stages = new ArrayList<>();

        StringBuilder oneStage = new StringBuilder();

        for (String line : lines) {
            //добавляем стадии до порогов
            if (line.trim().equals("---")) {
                stages.add(oneStage.toString());
                oneStage.setLength(0);
            } else {
                oneStage.append(line).append("\n");
            }
        }

        if (!oneStage.isEmpty()) {
            stages.add(oneStage.toString());
        }

        return stages;
    }
}