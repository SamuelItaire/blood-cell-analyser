package com.example.ca1samuelitaire;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

public class ImageProcessor {
    private ProcessorSettings settings;

    public ImageProcessor() {
        this.settings = new ProcessorSettings();
    }

    public Image convertToTriColor(Image original) {
        int width = (int) original.getWidth();
        int height = (int) original.getHeight();

        WritableImage triColorImage = new WritableImage(width, height);
        PixelReader reader = original.getPixelReader();
        PixelWriter writer = triColorImage.getPixelWriter();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color originalColor = reader.getColor(x, y);

                // Convert to tricolor based on hue/saturation/brightness
                double hue = originalColor.getHue();
                double saturation = originalColor.getSaturation();
                double brightness = originalColor.getBrightness();

                // Determine if pixel is red blood cell, white blood cell, or background
                if (isRedBloodCell(hue, saturation, brightness)) {
                    writer.setColor(x, y, Color.RED);
                } else if (isWhiteBloodCell(hue, saturation, brightness)) {
                    writer.setColor(x, y, Color.PURPLE);
                } else {
                    writer.setColor(x, y, Color.WHITE);
                }
            }
        }

        return triColorImage;
    }

    private boolean isRedBloodCell(double hue, double saturation, double brightness) {
        // Adjust these thresholds based on your staining
        return hue >= settings.getRedHueMin() && hue <= settings.getRedHueMax() &&
                saturation >= settings.getRedSaturationMin() &&
                brightness >= settings.getRedBrightnessMin();
    }

    private boolean isWhiteBloodCell(double hue, double saturation, double brightness) {
        // White blood cells typically have darker purple-blue hue
        return hue >= settings.getWhiteHueMin() && hue <= settings.getWhiteHueMax() &&
                saturation >= settings.getWhiteSaturationMin() &&
                brightness <= settings.getWhiteBrightnessMax();
    }

    public CellDetectionResult detectCells(Image original, boolean showNumbers) {
        Image triColor = convertToTriColor(original);
        CellDetector detector = new CellDetector(triColor, settings);
        return detector.detectCells(showNumbers);
    }

    // Overload for backward compatibility
    public CellDetectionResult detectCells(Image original) {
        return detectCells(original, false);
    }

    public ProcessorSettings getSettings() {
        return settings;
    }

    public void updateSettings(ProcessorSettings newSettings) {
        this.settings = newSettings;
    }
}
