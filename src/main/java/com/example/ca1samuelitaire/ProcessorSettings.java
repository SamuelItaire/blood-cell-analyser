package com.example.ca1samuelitaire;


public class ProcessorSettings {
    private double redHueMin = 330;
    private double redHueMax = 360;
    private double redSaturationMin = 0.2;
    private double redBrightnessMin = 0.2;

    private double whiteHueMin = 270;
    private double whiteHueMax = 320;
    private double whiteSaturationMin = 0.5;
    private double whiteBrightnessMax = 1;

    private int minCellSize = 10;
    private int maxCellSize = 2099;

    // Getters and setters for all fields
    public double getRedHueMin() { return redHueMin; }
    public void setRedHueMin(double redHueMin) { this.redHueMin = redHueMin; }

    public double getRedHueMax() { return redHueMax; }
    public void setRedHueMax(double redHueMax) { this.redHueMax = redHueMax; }

    public double getRedSaturationMin() { return redSaturationMin; }
    public void setRedSaturationMin(double redSaturationMin) { this.redSaturationMin = redSaturationMin; }

    public double getRedBrightnessMin() { return redBrightnessMin; }
    public void setRedBrightnessMin(double redBrightnessMin) { this.redBrightnessMin = redBrightnessMin; }

    public double getWhiteHueMin() { return whiteHueMin; }
    public void setWhiteHueMin(double whiteHueMin) { this.whiteHueMin = whiteHueMin; }

    public double getWhiteHueMax() { return whiteHueMax; }
    public void setWhiteHueMax(double whiteHueMax) { this.whiteHueMax = whiteHueMax; }

    public double getWhiteSaturationMin() { return whiteSaturationMin; }
    public void setWhiteSaturationMin(double whiteSaturationMin) { this.whiteSaturationMin = whiteSaturationMin; }

    public double getWhiteBrightnessMax() { return whiteBrightnessMax; }
    public void setWhiteBrightnessMax(double whiteBrightnessMax) { this.whiteBrightnessMax = whiteBrightnessMax; }

    public int getMinCellSize() { return minCellSize; }
    public void setMinCellSize(int minCellSize) { this.minCellSize = minCellSize; }

    public int getMaxCellSize() { return maxCellSize; }
    public void setMaxCellSize(int maxCellSize) { this.maxCellSize = maxCellSize; }
}
