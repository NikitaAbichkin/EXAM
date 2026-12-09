package com.company;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Rules {

    Map<Integer, Map<String, Integer>> rules = new HashMap<>();

    private Rules(Map<Integer, Map<String, Integer>> rules){
        this.rules  =  rules;
    }

    public static Rules readFile(String filePath) throws IOException {
        return parse(Files.readAllLines(Path.of(filePath)));
    }

    // Строит схему из строк вида источник:событие:таргет
    public static Rules parse(List<String> lines) {
        Map<Integer, Map<String, Integer>> rulesFromFile = new HashMap<>();

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            line = line.replace("\uFEFF", "");
            String[] parts = line.split(":");
            int key = Integer.parseInt(parts[0].trim());
            String action = parts[1].trim();
            int value = Integer.parseInt(parts[2].trim());

            rulesFromFile.computeIfAbsent(key, k -> new HashMap<>()).put(action, value);
        }
        return   new Rules(rulesFromFile);

    }
    public Map<Integer, Map<String, Integer>> getRulesFromFile(){
        return rules;
    }


}
