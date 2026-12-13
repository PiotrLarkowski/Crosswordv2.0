package org.example.model;

public class WordSlot {
    private final int startX;
    private final int startY;
    private final int length;
    private final boolean isHorizontal;

    public WordSlot(int startX, int startY, int length, boolean isHorizontal) {
        this.startX = startX;
        this.startY = startY;
        this.length = length;
        this.isHorizontal = isHorizontal;
    }

    // Gettery
    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
    public int getLength() { return length; }
    public boolean isHorizontal() { return isHorizontal; }
}