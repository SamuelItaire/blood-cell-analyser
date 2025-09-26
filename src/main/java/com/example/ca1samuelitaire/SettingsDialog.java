package com.example.ca1samuelitaire;


import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

public class SettingsDialog extends Dialog<ProcessorSettings> {
    public SettingsDialog(ProcessorSettings currentSettings) {
        setTitle("Image Processing Settings");
        setHeaderText("Adjust the thresholds for cell detection");

        ButtonType applyButtonType = new ButtonType("Apply", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(applyButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        // Red blood cell settings
        Slider redHueMinSlider = createSlider(0, 360, currentSettings.getRedHueMin());
        Slider redHueMaxSlider = createSlider(0, 360, currentSettings.getRedHueMax());
        Slider redSatMinSlider = createSlider(0, 1, currentSettings.getRedSaturationMin());
        Slider redBrightMinSlider = createSlider(0, 1, currentSettings.getRedBrightnessMin());

        // White blood cell settings
        Slider whiteHueMinSlider = createSlider(0, 360, currentSettings.getWhiteHueMin());
        Slider whiteHueMaxSlider = createSlider(0, 360, currentSettings.getWhiteHueMax());
        Slider whiteSatMinSlider = createSlider(0, 1, currentSettings.getWhiteSaturationMin());
        Slider whiteBrightMaxSlider = createSlider(0, 1, currentSettings.getWhiteBrightnessMax());

        // Size settings
        Slider minSizeSlider = createSlider(1, 200, currentSettings.getMinCellSize());
        Slider maxSizeSlider = createSlider(1, 500, currentSettings.getMaxCellSize());

        grid.add(new Label("Red Blood Cells:"), 0, 0);
        grid.add(new Label("Hue Min:"), 0, 1);
        grid.add(redHueMinSlider, 1, 1);
        grid.add(new Label("Hue Max:"), 0, 2);
        grid.add(redHueMaxSlider, 1, 2);
        grid.add(new Label("Sat Min:"), 0, 3);
        grid.add(redSatMinSlider, 1, 3);
        grid.add(new Label("Bright Min:"), 0, 4);
        grid.add(redBrightMinSlider, 1, 4);

        grid.add(new Label("White Blood Cells:"), 2, 0);
        grid.add(new Label("Hue Min:"), 2, 1);
        grid.add(whiteHueMinSlider, 3, 1);
        grid.add(new Label("Hue Max:"), 2, 2);
        grid.add(whiteHueMaxSlider, 3, 2);
        grid.add(new Label("Sat Min:"), 2, 3);
        grid.add(whiteSatMinSlider, 3, 3);
        grid.add(new Label("Bright Max:"), 2, 4);
        grid.add(whiteBrightMaxSlider, 3, 4);

        grid.add(new Label("Size Settings:"), 0, 5);
        grid.add(new Label("Min Cell Size:"), 0, 6);
        grid.add(minSizeSlider, 1, 6);
        grid.add(new Label("Max Cell Size:"), 0, 7);
        grid.add(maxSizeSlider, 1, 7);

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == applyButtonType) {
                ProcessorSettings newSettings = new ProcessorSettings();

                // Set red cell settings
                newSettings.setRedHueMin(redHueMinSlider.getValue());
                newSettings.setRedHueMax(redHueMaxSlider.getValue());
                newSettings.setRedSaturationMin(redSatMinSlider.getValue());
                newSettings.setRedBrightnessMin(redBrightMinSlider.getValue());

                // Set white cell settings
                newSettings.setWhiteHueMin(whiteHueMinSlider.getValue());
                newSettings.setWhiteHueMax(whiteHueMaxSlider.getValue());
                newSettings.setWhiteSaturationMin(whiteSatMinSlider.getValue());
                newSettings.setWhiteBrightnessMax(whiteBrightMaxSlider.getValue());

                // Set size settings
                newSettings.setMinCellSize((int) minSizeSlider.getValue());
                newSettings.setMaxCellSize((int) maxSizeSlider.getValue());

                return newSettings;
            }
            return null;
        });
    }

    private Slider createSlider(double min, double max, double initial) {
        Slider slider = new Slider(min, max, initial);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit((max - min) / 5);
        slider.setMinorTickCount(4);
        slider.setSnapToTicks(true);
        return slider;
    }
}