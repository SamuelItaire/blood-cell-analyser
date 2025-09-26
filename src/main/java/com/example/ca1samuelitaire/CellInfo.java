package com.example.ca1samuelitaire;

/**
 * Represents information about a blood cell or cluster, including its boundary and properties.
 */
public class CellInfo {
    private final int minX, minY, maxX, maxY;
    private int number = 0; // For sequential numbering
    private int estimatedCellCount = 1; // Default for individual cells
    private final CellType type;

    /**
     * Enum representing the type of cell
     */
    public enum CellType {
        RED_BLOOD_CELL,
        WHITE_BLOOD_CELL,
        CLUSTER
    }

    public CellInfo(int minX, int minY, int maxX, int maxY, CellType type) {
        this.minX = minX;
        this.minY = minY;
        this.maxX = maxX;
        this.maxY = maxY;
        this.type = type;
    }

    public int getMinX() {
        return minX;
    }

    public int getMinY() {
        return minY;
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMaxY() {
        return maxY;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public int getNumber() {
        return number;
    }

    public void setEstimatedCellCount(int count) {
        this.estimatedCellCount = count;
    }

    public int getEstimatedCellCount() {
        return estimatedCellCount;
    }

    public CellType getType() {
        return type;
    }

    public boolean contains(int x, int y) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY;
    }
}