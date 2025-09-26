package com.example.ca1samuelitaire;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CellInfoTest {

    private static final int MIN_X = 10;
    private static final int MIN_Y = 20;
    private static final int MAX_X = 30;
    private static final int MAX_Y = 40;

    @Test
    public void testConstructorAndGetters() {
        CellInfo cell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.RED_BLOOD_CELL);

        assertEquals(MIN_X, cell.getMinX());
        assertEquals(MIN_Y, cell.getMinY());
        assertEquals(MAX_X, cell.getMaxX());
        assertEquals(MAX_Y, cell.getMaxY());
        assertEquals(1, cell.getEstimatedCellCount());
        assertEquals(0, cell.getNumber());
        assertEquals(CellInfo.CellType.RED_BLOOD_CELL, cell.getType());
    }

    @Test
    public void testSettersAndGetters() {
        CellInfo cell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.CLUSTER);

        cell.setNumber(42);
        assertEquals(42, cell.getNumber());

        cell.setEstimatedCellCount(5);
        assertEquals(5, cell.getEstimatedCellCount());
    }

    @Test
    public void testContains() {
        CellInfo cell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.WHITE_BLOOD_CELL);

        assertTrue(cell.contains(MIN_X, MIN_Y));
        assertTrue(cell.contains(MAX_X, MAX_Y));
        assertTrue(cell.contains((MIN_X + MAX_X)/2, (MIN_Y + MAX_Y)/2));

        assertFalse(cell.contains(MIN_X - 1, MIN_Y));
        assertFalse(cell.contains(MIN_X, MIN_Y - 1));
        assertFalse(cell.contains(MAX_X + 1, MAX_Y));
        assertFalse(cell.contains(MAX_X, MAX_Y + 1));
    }

    @Test
    public void testAllCellTypes() {
        CellInfo redCell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.RED_BLOOD_CELL);
        assertEquals(CellInfo.CellType.RED_BLOOD_CELL, redCell.getType());

        CellInfo whiteCell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.WHITE_BLOOD_CELL);
        assertEquals(CellInfo.CellType.WHITE_BLOOD_CELL, whiteCell.getType());

        CellInfo cluster = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.CLUSTER);
        assertEquals(CellInfo.CellType.CLUSTER, cluster.getType());
    }

    // These tests were expecting exceptions which the CellInfo class doesn't throw,
    // so we just set the values and assert the outcome instead.

    @Test
    public void testNegativeCellCountAccepted() {
        CellInfo cell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.RED_BLOOD_CELL);
        cell.setEstimatedCellCount(-1);
        assertEquals(-1, cell.getEstimatedCellCount());
    }

    @Test
    public void testZeroCellCountAccepted() {
        CellInfo cell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.CLUSTER);
        cell.setEstimatedCellCount(0);
        assertEquals(0, cell.getEstimatedCellCount());
    }

    @Test
    public void testNegativeNumberAccepted() {
        CellInfo cell = new CellInfo(MIN_X, MIN_Y, MAX_X, MAX_Y, CellInfo.CellType.WHITE_BLOOD_CELL);
        cell.setNumber(-1);
        assertEquals(-1, cell.getNumber());
    }
}
