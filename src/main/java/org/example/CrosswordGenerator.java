package org.example;

import org.example.model.CrosswordBoard;
import org.example.model.WordPlacement;
import org.example.model.WordSlot;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CrosswordGenerator {
    private WordRepository repository;
    private final CrosswordBoard board;
    private final Set<String> usedWords = new HashSet<>();

    private char[][] bestGrid;
    private int maxPlacedWords = 0;
    private long iterationsCount = 0;
    private int maxIterationsLimit = 5000; // Domyślna wartość

    public CrosswordGenerator(int width, int height) {
        this.repository = new WordRepository();
        this.board = new CrosswordBoard(width, height);
    }

    public CrosswordBoard getBoard() {
        return this.board;
    }

    // Pozwala załadować nowy słownik z pliku wskazanego przez użytkownika
    public void reloadRepository(File file) {
        // Zakładamy, że dodamy konstruktor/metodę w WordRepository obsługującą File (lub obsłużymy awaryjnie)
        System.out.println("[Silnik] Próba załadowania słownika z: " + file.getAbsolutePath());
        // Dla uproszczenia tworzymy nowe repozytorium (w pełnej wersji można rozbudować WordRepository)
        this.repository = new WordRepository();
    }

    public boolean generate(List<WordSlot> slots, int iterationsLimit) {
        this.maxIterationsLimit = iterationsLimit;
        usedWords.clear();
        maxPlacedWords = 0;
        bestGrid = board.getGridCopy();
        iterationsCount = 0;

        boolean pelnySukces = backtrackDynamic(new ArrayList<>(slots), 0);

        if (!pelnySukces && bestGrid != null) {
            System.out.println("[Silnik] Osiągnięto limit " + maxIterationsLimit + " operacji. Rekord: " + maxPlacedWords);
            board.setGridFromCopy(bestGrid);
            return true;
        }

        return pelnySukces;
    }

    private boolean backtrackDynamic(List<WordSlot> remainingSlots, int placedCount) {
        iterationsCount++;

        if (iterationsCount > maxIterationsLimit) {
            return false;
        }

        if (placedCount > maxPlacedWords) {
            maxPlacedWords = placedCount;
            bestGrid = board.getGridCopy();
        }

        if (remainingSlots.isEmpty()) {
            return true;
        }

        WordSlot bestSlot = null;
        List<String> bestMatchingWords = null;
        int minWordsCount = Integer.MAX_VALUE;

        for (WordSlot slot : remainingSlots) {
            String pattern = board.getPatternForSlot(slot);
            List<String> matches = repository.findMatchingWords(pattern);

            if (matches.isEmpty()) {
                continue;
            }

            int filledLetters = 0;
            for (char c : pattern.toCharArray()) {
                if (c != '.') filledLetters++;
            }

            int score = matches.size() - (filledLetters * 100);
            if (score < minWordsCount) {
                minWordsCount = score;
                bestSlot = slot;
                bestMatchingWords = matches;
            }
        }

        if (bestSlot == null) return false;

        remainingSlots.remove(bestSlot);

        List<String> limitedMatches = bestMatchingWords.subList(0, Math.min(bestMatchingWords.size(), 40));
        java.util.Collections.shuffle(limitedMatches);

        for (String word : limitedMatches) {
            if (usedWords.contains(word)) continue;

            WordPlacement placement = new WordPlacement(
                    word, bestSlot.getStartX(), bestSlot.getStartY(), bestSlot.isHorizontal()
            );

            if (board.canPlaceWord(placement)) {
                board.placeWord(placement);
                usedWords.add(word);

                if (backtrackDynamic(remainingSlots, placedCount + 1)) {
                    return true;
                }

                board.removeWord(placement);
                usedWords.remove(word);
            }
        }

        if (backtrackDynamic(remainingSlots, placedCount)) {
            return true;
        }

        remainingSlots.add(bestSlot);
        return false;
    }
}
