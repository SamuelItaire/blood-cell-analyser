package com.example.ca1samuelitaire;

import javafx.application.Platform;
import javafx.scene.image.Image;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

public class CellDetectionResultTest {
    private static boolean javafxInitialized = false;
    private Image mockImage;
    private List<CellInfo> mockClusters;

    @BeforeAll
    public static void initJavaFX() throws Exception {
        if (!Platform.isFxApplicationThread()) {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(() -> {
                javafxInitialized = true;
                latch.countDown();
            });
            latch.await();
        }
    }

    @BeforeEach
    public void setUp() {
        // Make sure JavaFX is started
        if (!javafxInitialized) {
            throw new IllegalStateException("JavaFX platform not initialized");
        }

        // Base64 1x1 transparent pixel image
        mockImage = new Image("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGMAAQAABQABDQottAAAAABJRU5ErkJggg==");

        mockClusters = new ArrayList<>();
        CellInfo cluster1 = new CellInfo(10, 10, 20, 20, CellInfo.CellType.CLUSTER);
        cluster1.setEstimatedCellCount(3);
        mockClusters.add(cluster1);

        CellInfo cluster2 = new CellInfo(30, 30, 40, 40, CellInfo.CellType.CLUSTER);
        cluster2.setEstimatedCellCount(5);
        mockClusters.add(cluster2);
    }

    @Test
    public void testConstructorAndGetters() {
        CellDetectionResult result = new CellDetectionResult(mockImage, 10, 2, 2, mockClusters);
        assertSame(mockImage, result.getMarkedImage());
        assertEquals(10, result.getRbcCount());
        assertEquals(2, result.getWbcCount());
        assertEquals(2, result.getClusterCount());
        assertEquals(mockClusters, result.getClusters());
    }

    @Test
    public void testBackwardCompatibilityConstructor() {
        CellDetectionResult result = new CellDetectionResult(mockImage, 10, 2, 2);
        assertSame(mockImage, result.getMarkedImage());
        assertEquals(10, result.getRbcCount());
        assertEquals(2, result.getWbcCount());
        assertEquals(2, result.getClusterCount());
        assertNotNull(result.getClusters());
        assertTrue(result.getClusters().isEmpty());
    }

    @Test
    public void testGetEstimatedCellCountAt() {
        CellDetectionResult result = new CellDetectionResult(mockImage, 10, 2, 2, mockClusters);
        assertEquals(3, result.getEstimatedCellCountAt(15, 15));
        assertEquals(5, result.getEstimatedCellCountAt(35, 35));
        assertEquals(3, result.getEstimatedCellCountAt(10, 10));
        assertEquals(5, result.getEstimatedCellCountAt(40, 40));
        assertEquals(-1, result.getEstimatedCellCountAt(5, 5));
        assertEquals(-1, result.getEstimatedCellCountAt(25, 25));
    }

    @Test
    public void testNullClusters() {
        CellDetectionResult result = new CellDetectionResult(mockImage, 10, 2, 2, null);
        assertNotNull(result.getClusters());
        assertTrue(result.getClusters().isEmpty());
        assertEquals(-1, result.getEstimatedCellCountAt(15, 15));
    }

    @Test
    public void testEmptyClusters() {
        CellDetectionResult result = new CellDetectionResult(mockImage, 10, 2, 2, new ArrayList<>());
        assertTrue(result.getClusters().isEmpty());
        assertEquals(-1, result.getEstimatedCellCountAt(15, 15));
    }

    @Test
    public void testClusterBoundaryConditions() {
        CellInfo boundaryCluster = new CellInfo(50, 50, 60, 60, CellInfo.CellType.CLUSTER);
        boundaryCluster.setEstimatedCellCount(7);
        List<CellInfo> singleCluster = List.of(boundaryCluster);

        CellDetectionResult result = new CellDetectionResult(mockImage, 0, 0, 1, singleCluster);
        assertEquals(7, result.getEstimatedCellCountAt(50, 50));
        assertEquals(7, result.getEstimatedCellCountAt(60, 60));
        assertEquals(-1, result.getEstimatedCellCountAt(49, 50));
        assertEquals(-1, result.getEstimatedCellCountAt(50, 49));
        assertEquals(-1, result.getEstimatedCellCountAt(61, 60));
        assertEquals(-1, result.getEstimatedCellCountAt(60, 61));
    }
}
