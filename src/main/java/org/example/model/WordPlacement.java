package org.example.model;

public class WordPlacement {
    private final String word;
    private final int startX;
    private final int startY;
    private final boolean isHorizontal; // true = poziomo, false = pionowo

    public WordPlacement(String word, int startX, int startY, boolean isHorizontal) {
        this.word = word.toUpperCase();
        this.startX = startX;
        this.startY = startY;
        this.isHorizontal = isHorizontal;
    }

    // Gettery
    public String getWord() { return word; }
    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
    public boolean isHorizontal() { return isHorizontal; }
    public int getLength() { return word.length(); }
}