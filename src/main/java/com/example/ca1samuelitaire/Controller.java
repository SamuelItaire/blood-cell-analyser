package com.example.ca1samuelitaire;

import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class Controller {
    @FXML private ImageView imageView;
    @FXML private Label rbcCountLabel;
    @FXML private Label wbcCountLabel;
    @FXML private Label clusterCountLabel;

    private Stage primaryStage;
    private ImageProcessor imageProcessor;
    private Image originalImage;
    private Image triColorImage;
    private Image detectionImage;
    private boolean showNumbers = false;
    private boolean showingDetection = false;
    private CellDetectionResult lastResult;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    private void initialize() {
        imageProcessor = new ImageProcessor();

        // Add mouse click handler to the image view
        imageView.setOnMouseClicked(this::handleImageClick);
    }

    private void handleImageClick(MouseEvent event) {
        if (detectionImage == null || !showingDetection) return;

        // Convert mouse coordinates to image coordinates
        Point2D imagePoint = imageViewToImage(event.getX(), event.getY());
        if (imagePoint == null) return;

        int x = (int) imagePoint.getX();
        int y = (int) imagePoint.getY();

        // Check if a cluster was clicked
        int estimatedCells = lastResult.getEstimatedCellCountAt(x, y);
        if (estimatedCells > 0) {
            // Find the clicked cluster
            CellInfo clickedCluster = findClusterAt(x, y);
            if (clickedCluster != null) {
                showClusterInfo(clickedCluster, estimatedCells);
            }
        }
    }

    /**
     * Finds the cluster at the specified coordinates
     * @param x The x coordinate
     * @param y The y coordinate
     * @return The CellInfo object for the cluster, or null if no cluster found
     */
    private CellInfo findClusterAt(int x, int y) {
        for (CellInfo cluster : lastResult.getClusters()) {
            if (cluster.contains(x, y)) {
                return cluster;
            }
        }
        return null;
    }

    /**
     * Shows information about a cluster, including whether its area is over 2100
     * @param cluster The cluster to show information about
     * @param estimatedCells The estimated number of cells in the cluster
     */
    private void showClusterInfo(CellInfo cluster, int estimatedCells) {
        // Calculate the area of the cluster (area of bounding rectangle)
        int width = cluster.getMaxX() - cluster.getMinX();
        int height = cluster.getMaxY() - cluster.getMinY();
        int area = width * height;

        // Determine if the area is over 2100
        boolean isLargeCluster = area > 2100;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Cluster Information");
        alert.setHeaderText("Red Blood Cell Cluster");

        StringBuilder content = new StringBuilder();
        content.append("Estimated number of cells in this cluster: ").append(estimatedCells).append("\n");
        content.append("Cluster dimensions: ").append(width).append("x").append(height).append("\n");
        content.append("Cluster area: ").append(area).append(" pixels\n");
        content.append("Is large cluster (area > 2100): ").append(isLargeCluster ? "Yes" : "No");

        alert.setContentText(content.toString());
        alert.showAndWait();
    }

    private Point2D imageViewToImage(double viewX, double viewY) {
        if (imageView.getImage() == null) return null;

        // Get the image dimensions
        double imageWidth = imageView.getImage().getWidth();
        double imageHeight = imageView.getImage().getHeight();

        // Get the image view dimensions
        double viewWidth = imageView.getFitWidth();
        double viewHeight = imageView.getFitHeight();

        // Calculate the scaling factors
        double scaleX = imageWidth / viewWidth;
        double scaleY = imageHeight / viewHeight;

        // Calculate the actual image coordinates
        double imageX = viewX * scaleX;
        double imageY = viewY * scaleY;

        // Check if the point is within the image bounds
        if (imageX >= 0 && imageX < imageWidth && imageY >= 0 && imageY < imageHeight) {
            return new Point2D(imageX, imageY);
        }

        return null;
    }

    @FXML
    private void handleOpenImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Blood Sample Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(primaryStage);
        if (selectedFile != null) {
            originalImage = new Image(selectedFile.toURI().toString());
            processImage(originalImage);
            showOriginalImage();
        }
    }

    private void processImage(Image image) {
        // Process the image
        triColorImage = imageProcessor.convertToTriColor(image);

        // Detect cells with bounding boxes
        lastResult = imageProcessor.detectCells(image, showNumbers);
        detectionImage = lastResult.getMarkedImage();

        // Update counts
        updateCounts(lastResult.getRbcCount(), lastResult.getWbcCount(), lastResult.getClusterCount());
    }

    @FXML
    private void showOriginalImage() {
        imageView.setImage(originalImage);
        showingDetection = false;
    }

    @FXML
    private void showTricolorImage() {
        imageView.setImage(triColorImage);
        showingDetection = false;
    }

    @FXML
    private void showCellDetection() {
        imageView.setImage(detectionImage);
        showingDetection = true;
    }

    @FXML
    private void toggleNumbering() {
        showNumbers = !showNumbers;
        if (originalImage != null) {
            processImage(originalImage);
            if (showingDetection) {
                showCellDetection();
            } else {
                showOriginalImage();
            }
        }
    }

    @FXML
    private void showSettingsDialog() {
        SettingsDialog dialog = new SettingsDialog(imageProcessor.getSettings());
        dialog.showAndWait().ifPresent(settings -> {
            imageProcessor.updateSettings(settings);
            if (originalImage != null) {
                processImage(originalImage);
                if (showingDetection) {
                    showCellDetection();
                }
            }
        });
    }

    /**
     * Shows information about all clusters in the image
     * This method can be called from the UI to display information about all clusters
     */
    @FXML
    private void showAllClustersInfo() {
        if (lastResult == null || lastResult.getClusters().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Cluster Information");
            alert.setHeaderText("No Clusters Found");
            alert.setContentText("No clusters were detected in the image.");
            alert.showAndWait();
            return;
        }

        StringBuilder content = new StringBuilder();
        content.append("Clusters with area > 2100:\n\n");

        int largeClusterCount = 0;

        for (CellInfo cluster : lastResult.getClusters()) {
            int width = cluster.getMaxX() - cluster.getMinX();
            int height = cluster.getMaxY() - cluster.getMinY();
            int area = width * height;

            if (area > 2100) {
                largeClusterCount++;
                content.append("Cluster ").append(cluster.getNumber()).append(":\n");
                content.append("  Position: (").append(cluster.getMinX()).append(", ").append(cluster.getMinY()).append(")\n");
                content.append("  Dimensions: ").append(width).append("x").append(height).append("\n");
                content.append("  Area: ").append(area).append(" pixels\n");
                content.append("  Estimated cells: ").append(cluster.getEstimatedCellCount()).append("\n\n");
            }
        }

        if (largeClusterCount == 0) {
            content = new StringBuilder("No clusters with area > 2100 were found.");
        } else {
            content.insert(0, "Found " + largeClusterCount + " clusters with area > 2100:\n\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Large Clusters Information");
        alert.setHeaderText("Clusters with Area > 2100");
        alert.setContentText(content.toString());
        alert.showAndWait();
    }

    @FXML
    private void handleExit() {
        primaryStage.close();
    }

    private void updateCounts(int rbcCount, int wbcCount, int clusterCount) {
        rbcCountLabel.setText(String.valueOf(rbcCount));
        wbcCountLabel.setText(String.valueOf(wbcCount));
        clusterCountLabel.setText(String.valueOf(clusterCount));
    }
}
