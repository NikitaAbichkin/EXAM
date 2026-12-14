package com.company;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Схема: этап -> (действие -> новый этап).
 * Строка файла: этап:действие:новый_этап (например 1:login:2).
 * Фабричный метод: объект создаётся только через Rules.readFile() / Rules.parse(),
 * конструктор закрыт.
 */
public class Rules {

    private final Map<Integer, Map<String, Integer>> rules;

    private Rules(Map<Integer, Map<String, Integer>> rules) {
        this.rules = rules;
    }

    public static Rules FarbicSchemaMethod(String filePath) throws IOException {
        return parse(Files.readAllLines(Path.of(filePath)));
    }

    public static Rules parse(List<String> lines) {
        Map<Integer, Map<String, Integer>> result = new HashMap<>();
        for (String line : lines) {
            line = line.replace("\uFEFF", "").trim();  // BOM и пробелы
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(":");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Неверная строка схемы: " + line);
            }
            int from = Integer.parseInt(parts[0].trim());
            String action = parts[1].trim();
            int to = Integer.parseInt(parts[2].trim());
            result.computeIfAbsent(from, k -> new HashMap<>()).put(action, to);
        }

        // мы отдаем копию чтобы каждоый обьект имел ссылку на свою копию
        return new Rules(Map.copyOf(result));
    }


    /** Действия, доступные на этапе, с новыми этапами. */
    public Map<String, Integer> getActions(int stage) {
        return rules.getOrDefault(stage, Map.of());
    }
}
