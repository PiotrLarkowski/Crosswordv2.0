package org.example;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordRepository {
    // Kluczem jest długość słowa, a wartością lista słów o tej długości
    private final Map<Integer, List<String>> wordsByLength;

    public WordRepository() {
        this.wordsByLength = new HashMap<>();
        loadWordsFromFile();
    }

    private void loadWordsFromFile() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("words.txt")) {
            if (is == null) {
                System.out.println("BŁĄD: Nie znaleziono pliku words.txt w resources!");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                int totalCount = 0;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim().toUpperCase();
                    if (!trimmed.isEmpty()) {
                        int len = trimmed.length();
                        // Jeśli nie ma jeszcze listy dla danej długości, tworzymy ją
                        wordsByLength.putIfAbsent(len, new ArrayList<>());
                        wordsByLength.get(len).add(trimmed);
                        totalCount++;
                    }
                }
                System.out.println("Pomyślnie załadowano " + totalCount + " słów z pliku i podzielono według długości.");
            }
        } catch (Exception e) {
            System.out.println("Wystąpił błąd podczas ładowania słownika: " + e.getMessage());
        }
    }

    public List<String> findMatchingWords(String pattern) {
        List<String> matches = new ArrayList<>();
        String upperPattern = pattern.toUpperCase();
        int targetLength = upperPattern.length();

        // Pobieramy TYLKO słowa o interesującej nas długości (błyskawiczne przeszukiwanie)
        List<String> candidates = wordsByLength.get(targetLength);
        if (candidates == null) {
            return matches;
        }

        for (String word : candidates) {
            boolean isMatch = true;
            for (int i = 0; i < targetLength; i++) {
                char patternChar = upperPattern.charAt(i);
                if (patternChar != '.' && patternChar != word.charAt(i)) {
                    isMatch = false;
                    break;
                }
            }

            if (isMatch) {
                matches.add(word);
            }
        }
        return matches;
    }
}
