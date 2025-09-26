package com.example.ca1samuelitaire;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

public class CellDetector {
    private final Image triColorImage;
    private final ProcessorSettings settings;
    private UnionFind uf;
    private int width;
    private int height;

    public CellDetector(Image triColorImage, ProcessorSettings settings) {
        this.triColorImage = triColorImage;
        this.settings = settings;
        this.width = (int) triColorImage.getWidth();
        this.height = (int) triColorImage.getHeight();
    }

    public CellDetectionResult detectCells(boolean showNumbers) {
        // Initialize Union-Find structure
        uf = new UnionFind(width * height);
        PixelReader reader = triColorImage.getPixelReader();

        // First pass: union adjacent pixels of the same color
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = reader.getColor(x, y);
                if (color.equals(Color.WHITE)) continue;

                int currentIdx = y * width + x;

                // Check right neighbor
                if (x < width - 1) {
                    Color rightColor = reader.getColor(x + 1, y);
                    if (color.equals(rightColor)) {
                        uf.union(currentIdx, y * width + (x + 1));
                    }
                }

                // Check bottom neighbor
                if (y < height - 1) {
                    Color bottomColor = reader.getColor(x, y + 1);
                    if (color.equals(bottomColor)) {
                        uf.union(currentIdx, (y + 1) * width + x);
                    }
                }
            }
        }

        // Second pass: identify cells and clusters with bounding boxes
        List<CellBoundary> rbcBoundaries = new ArrayList<>();
        List<CellBoundary> wbcBoundaries = new ArrayList<>();
        List<CellBoundary> clusterBoundaries = new ArrayList<>();
        List<CellInfo> clusterInfos = new ArrayList<>(); // For public access
        boolean[] processed = new boolean[width * height];
        int rbcCount = 0;
        int wbcCount = 0;
        int clusterCount = 0;

        // Track total size of individual RBCs to calculate average
        int totalRbcSize = 0;
        List<Integer> rbcSizes = new ArrayList<>();

        // First pass to collect individual RBC sizes
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int idx = y * width + x;
                int root = uf.find(idx);

                if (processed[root]) continue;

                Color color = reader.getColor(x, y);
                if (color.equals(Color.WHITE)) continue;

                int componentSize = uf.getSize(root);

                if (componentSize >= settings.getMinCellSize() &&
                        componentSize <= settings.getMaxCellSize() &&
                        color.equals(Color.RED)) {
                    totalRbcSize += componentSize;
                    rbcSizes.add(componentSize);
                    processed[root] = true;
                }
            }
        }

        // Calculate average RBC size
        int avgRbcSize = rbcSizes.isEmpty() ? settings.getMaxCellSize() / 2 : totalRbcSize / rbcSizes.size();

        // Reset processed array for second pass
        processed = new boolean[width * height];

        // Second pass to identify all cells and clusters
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int idx = y * width + x;
                int root = uf.find(idx);

                if (processed[root]) continue;

                Color color = reader.getColor(x, y);
                if (color.equals(Color.WHITE)) continue;

                int componentSize = uf.getSize(root);
                int[] bounds = calculateBoundaryCoordinates(root);
                int minX = bounds[0], minY = bounds[1], maxX = bounds[2], maxY = bounds[3];
                CellBoundary boundary = new CellBoundary(minX, minY, maxX, maxY);

                if (componentSize >= settings.getMinCellSize() &&
                        componentSize <= settings.getMaxCellSize()) {

                    processed[root] = true;

                    if (color.equals(Color.RED)) {
                        rbcCount++;
                        if (showNumbers) {
                            boundary.setNumber(rbcCount);
                        }
                        rbcBoundaries.add(boundary);
                    } else if (color.equals(Color.PURPLE)) {
                        wbcCount++;
                        if (showNumbers) {
                            boundary.setNumber(wbcCount + rbcCount);
                        }
                        wbcBoundaries.add(boundary);
                    }
                } else if (componentSize > settings.getMaxCellSize()) {
                    processed[root] = true;
                    if (color.equals(Color.RED)) {
                        clusterCount++;

                        // Estimate number of cells in cluster based on average RBC size
                        int estimatedCells = Math.max(2, componentSize / avgRbcSize);
                        boundary.setEstimatedCellCount(estimatedCells);

                        if (showNumbers) {
                            boundary.setNumber(clusterCount + rbcCount + wbcCount);
                        }
                        clusterBoundaries.add(boundary);

                        // Create a public CellInfo object for this cluster
                        CellInfo clusterInfo = new CellInfo(minX, minY, maxX, maxY, CellInfo.CellType.CLUSTER);
                        clusterInfo.setEstimatedCellCount(estimatedCells);
                        if (showNumbers) {
                            clusterInfo.setNumber(clusterCount + rbcCount + wbcCount);
                        }
                        clusterInfos.add(clusterInfo);
                    }
                }
            }
        }

        // Create marked image with bounding boxes
        WritableImage markedImage = new WritableImage(reader, width, height);
        drawBoundingBoxes(markedImage, rbcBoundaries, wbcBoundaries, clusterBoundaries, showNumbers);

        return new CellDetectionResult(markedImage, rbcCount, wbcCount, clusterCount, clusterInfos);
    }

    // Overload for backward compatibility
    public CellDetectionResult detectCells() {
        return detectCells(false);
    }

    private CellBoundary calculateBoundary(int root) {
        int[] bounds = calculateBoundaryCoordinates(root);
        return new CellBoundary(bounds[0], bounds[1], bounds[2], bounds[3]);
    }

    private int[] calculateBoundaryCoordinates(int root) {
        int minX = width, minY = height, maxX = 0, maxY = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (uf.find(y * width + x) == root) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        return new int[] {minX, minY, maxX, maxY};
    }

    private void drawBoundingBoxes(WritableImage image,
                                   List<CellBoundary> rbcBoundaries,
                                   List<CellBoundary> wbcBoundaries,
                                   List<CellBoundary> clusterBoundaries,
                                   boolean showNumbers) {

        PixelWriter writer = image.getPixelWriter();

        // Draw RBC boundaries in green
        for (CellBoundary boundary : rbcBoundaries) {
            drawRectangle(writer, boundary, Color.GREEN);
            if (showNumbers) {
                drawNumber(writer, boundary, Color.GREEN);
            }
        }

        // Draw WBC boundaries in purple
        for (CellBoundary boundary : wbcBoundaries) {
            drawRectangle(writer, boundary, Color.PURPLE);
            if (showNumbers) {
                drawNumber(writer, boundary, Color.PURPLE);
            }
        }

        // Draw cluster boundaries in blue
        for (CellBoundary boundary : clusterBoundaries) {
            drawRectangle(writer, boundary, Color.BLUE);
            if (showNumbers) {
                drawNumber(writer, boundary, Color.BLUE);
            }
        }
    }

    private void drawNumber(PixelWriter writer, CellBoundary boundary, Color color) {
        // Calculate center position for the number
        int centerX = (boundary.minX + boundary.maxX) / 2;
        int centerY = (boundary.minY + boundary.maxY) / 2;


        String number = String.valueOf(boundary.getNumber());

        // Draw each digit of the number
        for (int i = 0; i < number.length(); i++) {
            char digit = number.charAt(i);
            drawDigit(writer, centerX - (number.length() - 1) * 3 + i * 6, centerY, digit, color);
        }
    }

    private void drawDigit(PixelWriter writer, int x, int y, char digit, Color color) {
        // Simple 5x7 pixel font for digits
        boolean[][] digitPattern = getDigitPattern(digit);

        for (int dy = 0; dy < 7; dy++) {
            for (int dx = 0; dx < 5; dx++) {
                if (digitPattern[dy][dx]) {
                    int px = x + dx;
                    int py = y + dy - 3; // Center vertically

                    if (px >= 0 && px < width && py >= 0 && py < height) {
                        writer.setColor(px, py, color);
                    }
                }
            }
        }
    }

    private boolean[][] getDigitPattern(char digit) {
        // Simple 5x7 pixel patterns for digits 0-9
        boolean[][][] patterns = {
            // 0
            {
                {true, true, true, true, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, true, true, true, true}
            },
            // 1
            {
                {false, false, true, false, false},
                {false, true, true, false, false},
                {true, false, true, false, false},
                {false, false, true, false, false},
                {false, false, true, false, false},
                {false, false, true, false, false},
                {true, true, true, true, true}
            },
            // 2
            {
                {true, true, true, true, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {true, true, true, true, true},
                {true, false, false, false, false},
                {true, false, false, false, false},
                {true, true, true, true, true}
            },
            // 3
            {
                {true, true, true, true, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {true, true, true, true, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {true, true, true, true, true}
            },
            // 4
            {
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, true, true, true, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {false, false, false, false, true}
            },
            // 5
            {
                {true, true, true, true, true},
                {true, false, false, false, false},
                {true, false, false, false, false},
                {true, true, true, true, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {true, true, true, true, true}
            },
            // 6
            {
                {true, true, true, true, true},
                {true, false, false, false, false},
                {true, false, false, false, false},
                {true, true, true, true, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, true, true, true, true}
            },
            // 7
            {
                {true, true, true, true, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {false, false, false, false, true}
            },
            // 8
            {
                {true, true, true, true, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, true, true, true, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, true, true, true, true}
            },
            // 9
            {
                {true, true, true, true, true},
                {true, false, false, false, true},
                {true, false, false, false, true},
                {true, true, true, true, true},
                {false, false, false, false, true},
                {false, false, false, false, true},
                {true, true, true, true, true}
            }
        };

        int index = Character.getNumericValue(digit);
        if (index >= 0 && index <= 9) {
            return patterns[index];
        } else {

            return new boolean[7][5];
        }
    }

    private void drawRectangle(PixelWriter writer, CellBoundary boundary, Color color) {
        int thickness = 2; // Rectangle border thickness

        // Draw top and bottom borders
        for (int x = boundary.minX - thickness; x <= boundary.maxX + thickness; x++) {
            for (int t = 0; t < thickness; t++) {
                if (x >= 0 && x < width && boundary.minY - t >= 0) {
                    writer.setColor(x, boundary.minY - t, color);
                }
                if (x >= 0 && x < width && boundary.maxY + t < height) {
                    writer.setColor(x, boundary.maxY + t, color);
                }
            }
        }

        // Draw left and right borders
        for (int y = boundary.minY - thickness; y <= boundary.maxY + thickness; y++) {
            for (int t = 0; t < thickness; t++) {
                if (y >= 0 && y < height && boundary.minX - t >= 0) {
                    writer.setColor(boundary.minX - t, y, color);
                }
                if (y >= 0 && y < height && boundary.maxX + t < width) {
                    writer.setColor(boundary.maxX + t, y, color);
                }
            }
        }
    }

    private static class CellBoundary {
        final int minX, minY, maxX, maxY;
        private int number = 0; // For sequential numbering
        private int estimatedCellCount = 1; // Default for individual cells

        CellBoundary(int minX, int minY, int maxX, int maxY) {
            this.minX = minX;
            this.minY = minY;
            this.maxX = maxX;
            this.maxY = maxY;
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

        public boolean contains(int x, int y) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY;
        }
    }
}
