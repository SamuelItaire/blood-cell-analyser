package com.example.ca1samuelitaire;

import javafx.scene.image.Image;
import java.util.Collections;
import java.util.List;

public class CellDetectionResult {
    private final Image markedImage;
    private final int rbcCount;
    private final int wbcCount;
    private final int clusterCount;
    private final List<CellInfo> clusters;

    public CellDetectionResult(Image markedImage, int rbcCount, int wbcCount, int clusterCount, List<CellInfo> clusters) {
        this.markedImage = markedImage;
        this.rbcCount = rbcCount;
        this.wbcCount = wbcCount;
        this.clusterCount = clusterCount;
        this.clusters = clusters != null ? clusters : Collections.emptyList();
    }

    // Constructor for backward compatibility
    public CellDetectionResult(Image markedImage, int rbcCount, int wbcCount, int clusterCount) {
        this(markedImage, rbcCount, wbcCount, clusterCount, Collections.emptyList());
    }

    public Image getMarkedImage() {
        return markedImage;
    }

    public int getRbcCount() {
        return rbcCount;
    }

    public int getWbcCount() {
        return wbcCount;
    }

    public int getClusterCount() {
        return clusterCount;
    }

    public List<CellInfo> getClusters() {
        return clusters;
    }

    /**
     * Find a cluster at the given coordinates and return its estimated cell count
     * @param x The x coordinate
     * @param y The y coordinate
     * @return The estimated number of cells in the cluster, or -1 if no cluster found
     */
    public int getEstimatedCellCountAt(int x, int y) {
        for (CellInfo cluster : clusters) {
            if (cluster.contains(x, y)) {
                return cluster.getEstimatedCellCount();
            }
        }
        return -1; // No cluster found at the given coordinates
    }
}
