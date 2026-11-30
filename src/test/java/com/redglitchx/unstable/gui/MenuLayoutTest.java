package com.redglitchx.unstable.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class MenuLayoutTest {

    @Test
    void sizeIsRowsTimesNine() {
        assertEquals(9, MenuLayout.size(1));
        assertEquals(27, MenuLayout.size(3));
        assertEquals(54, MenuLayout.size(6));
    }

    @Test
    void rejectsInvalidRows() {
        assertThrows(IllegalArgumentException.class, () -> MenuLayout.size(0));
        assertThrows(IllegalArgumentException.class, () -> MenuLayout.size(7));
    }

    @Test
    void threeRowBorderAndInnerPartition() {
        List<Integer> border = MenuLayout.borderSlots(3);
        List<Integer> inner = MenuLayout.innerSlots(3);
        // 3 rows: border = 9 + 9 + 2 + 2 = wait, compute: perimeter of 3x9 = 2*9 + 2*(3-2) = 20
        assertEquals(20, border.size());
        assertEquals(7, inner.size());
        // inner slots are the middle row, columns 1..7
        assertEquals(List.of(10, 11, 12, 13, 14, 15, 16), inner);
        // no overlap and full coverage
        for (int slot = 0; slot < 27; slot++) {
            assertTrue(border.contains(slot) ^ inner.contains(slot), "slot " + slot);
        }
    }

    @Test
    void singleRowHasNoInnerSlots() {
        assertEquals(9, MenuLayout.borderSlots(1).size());
        assertTrue(MenuLayout.innerSlots(1).isEmpty());
    }

    @Test
    void centerSlotOfThreeRows() {
        assertEquals(13, MenuLayout.centerSlot(3));
    }

    @Test
    void borderContainsCorners() {
        List<Integer> border = MenuLayout.borderSlots(3);
        assertTrue(border.contains(0));
        assertTrue(border.contains(8));
        assertTrue(border.contains(18));
        assertTrue(border.contains(26));
        assertFalse(border.contains(13));
    }
}
