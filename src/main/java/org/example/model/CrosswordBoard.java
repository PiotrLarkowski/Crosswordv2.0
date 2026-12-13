package org.example.model;

import java.util.Arrays;

public class CrosswordBoard {
    private final int width;
    private final int height;
    private final char[][] grid;

    public static final char EMPTY = ' ';
    public static final char BLACK_CELL = '#';

    public CrosswordBoard(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new char[height][width];
        for (char[] row : grid) {
            Arrays.fill(row, EMPTY);
        }
    }

    public void setBlackCell(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            grid[y][x] = BLACK_CELL;
        }
    }

    public boolean canPlaceWord(WordPlacement placement) {
        String word = placement.getWord();
        int x = placement.getStartX();
        int y = placement.getStartY();
        int len = word.length();

        if (placement.isHorizontal()) {
            if (x < 0 || x + len > width || y < 0 || y >= height) return false;
        } else {
            if (x < 0 || x >= width || y < 0 || y + len > height) return false;
        }

        for (int i = 0; i < len; i++) {
            int currentX = placement.isHorizontal() ? x + i : x;
            int currentY = placement.isHorizontal() ? y : y + i;
            char currentGridChar = grid[currentY][currentX];

            if (currentGridChar == BLACK_CELL) {
                return false;
            }

            if (currentGridChar != EMPTY && currentGridChar != word.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    public void placeWord(WordPlacement placement) {
        String word = placement.getWord();
        for (int i = 0; i < word.length(); i++) {
            int currentX = placement.isHorizontal() ? placement.getStartX() + i : placement.getStartX();
            int currentY = placement.isHorizontal() ? placement.getStartY() : placement.getStartY() + i;
            grid[currentY][currentX] = word.charAt(i);
        }
    }

    public void removeWord(WordPlacement placement) {
        String word = placement.getWord();
        for (int i = 0; i < word.length(); i++) {
            int currentX = placement.isHorizontal() ? placement.getStartX() + i : placement.getStartX();
            int currentY = placement.isHorizontal() ? placement.getStartY() : placement.getStartY() + i;
            grid[currentY][currentX] = EMPTY;
        }
    }

    public String getPatternForSlot(WordSlot slot) {
        StringBuilder pattern = new StringBuilder();
        for (int i = 0; i < slot.getLength(); i++) {
            int currentX = slot.isHorizontal() ? slot.getStartX() + i : slot.getStartX();
            int currentY = slot.isHorizontal() ? slot.getStartY() : slot.getStartY() + i;

            char currentGridChar = grid[currentY][currentX];
            if (currentGridChar == EMPTY) {
                pattern.append('.');
            } else {
                pattern.append(currentGridChar);
            }
        }
        return pattern.toString();
    }

    public char[][] getGridCopy() {
        char[][] copy = new char[height][width];
        for (int i = 0; i < height; i++) {
            System.arraycopy(grid[i], 0, copy[i], 0, width);
        }
        return copy;
    }

    public void setGridFromCopy(char[][] copy) {
        for (int i = 0; i < height; i++) {
            System.arraycopy(copy[i], 0, grid[i], 0, width);
        }
    }

    public java.util.List<WordSlot> detectAllSlots() {
        java.util.List<WordSlot> detectedSlots = new java.util.ArrayList<>();

        for (int y = 0; y < height; y++) {
            int startX = -1;
            int currentLength = 0;

            for (int x = 0; x < width; x++) {
                if (grid[y][x] != BLACK_CELL) {
                    if (startX == -1) startX = x;
                    currentLength++;
                } else {
                    if (currentLength >= 2) {
                        detectedSlots.add(new WordSlot(startX, y, currentLength, true));
                    }
                    startX = -1;
                    currentLength = 0;
                }
            }
            if (currentLength >= 2) {
                detectedSlots.add(new WordSlot(startX, y, currentLength, true));
            }
        }

        for (int x = 0; x < width; x++) {
            int startY = -1;
            int currentLength = 0;

            for (int y = 0; y < height; y++) {
                if (grid[y][x] != BLACK_CELL) {
                    if (startY == -1) startY = y;
                    currentLength++;
                } else {
                    if (currentLength >= 2) {
                        detectedSlots.add(new WordSlot(x, startY, currentLength, false));
                    }
                    startY = -1;
                    currentLength = 0;
                }
            }
            if (currentLength >= 2) {
                detectedSlots.add(new WordSlot(x, startY, currentLength, false));
            }
        }

        return detectedSlots;
    }

    public void printBoard() {
        for (char[] row : grid) {
            for (char cell : row) {
                if (cell == BLACK_CELL) {
                    System.out.print("■ ");
                } else if (cell == EMPTY) {
                    System.out.print(". ");
                } else {
                    System.out.print(cell + " ");
                }
            }
            System.out.println();
        }
    }
    public char getCellChar(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return grid[y][x];
        }
        return ' ';
    }
    public void clearLetters() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (grid[y][x] != BLACK_CELL) {
                    grid[y][x] = EMPTY;
                }
            }
        }
    }
}
