package com.redglitchx.unstable.gui;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure slot math for vanilla chest inventory menus. No Bukkit imports, so it is unit-testable
 * off-server. Rows are 1..6; each row has 9 slots.
 */
public final class MenuLayout {

    public static final int COLUMNS = 9;
    public static final int MIN_ROWS = 1;
    public static final int MAX_ROWS = 6;

    private MenuLayout() {
    }

    /** Total slot count for a chest with the given number of rows. */
    public static int size(int rows) {
        validateRows(rows);
        return rows * COLUMNS;
    }

    /** Perimeter slots (first/last row and first/last column). */
    public static List<Integer> borderSlots(int rows) {
        validateRows(rows);
        List<Integer> border = new ArrayList<>();
        int size = size(rows);
        for (int slot = 0; slot < size; slot++) {
            int row = slot / COLUMNS;
            int col = slot % COLUMNS;
            if (row == 0 || row == rows - 1 || col == 0 || col == COLUMNS - 1) {
                border.add(slot);
            }
        }
        return border;
    }

    /** Non-perimeter slots, in ascending order. */
    public static List<Integer> innerSlots(int rows) {
        validateRows(rows);
        List<Integer> border = borderSlots(rows);
        List<Integer> inner = new ArrayList<>();
        int size = size(rows);
        for (int slot = 0; slot < size; slot++) {
            if (!border.contains(slot)) {
                inner.add(slot);
            }
        }
        return inner;
    }

    /** The single centre slot of a chest (used for a lone info item). */
    public static int centerSlot(int rows) {
        validateRows(rows);
        int middleRow = rows / 2;
        return middleRow * COLUMNS + (COLUMNS / 2);
    }

    private static void validateRows(int rows) {
        if (rows < MIN_ROWS || rows > MAX_ROWS) {
            throw new IllegalArgumentException("rows must be in " + MIN_ROWS + ".." + MAX_ROWS + ", got " + rows);
        }
    }
}
