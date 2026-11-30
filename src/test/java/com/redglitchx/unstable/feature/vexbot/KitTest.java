package com.redglitchx.unstable.feature.vexbot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class KitTest {

    private KitItem item() {
        return new KitItem("minecraft:stone", 1, null, null, null, null);
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Kit(" ", Map.of(), Map.of()));
    }

    @Test
    void rejectsOutOfRangeSlot() {
        assertThrows(IllegalArgumentException.class, () -> new Kit("t", Map.of(41, item()), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new Kit("t", Map.of(-1, item()), Map.of()));
    }

    @Test
    void rejectsOutOfRangeEnderSlot() {
        assertThrows(IllegalArgumentException.class, () -> new Kit("t", Map.of(), Map.of(27, item())));
    }

    @Test
    void emptyKit() {
        Kit kit = new Kit("t", Map.of(), Map.of());
        assertTrue(kit.isEmpty());
        assertEquals(0, kit.itemCount());
    }

    @Test
    void slotsAreSortedAndImmutable() {
        Kit kit = new Kit("t", Map.of(5, item(), 1, item(), 39, item()), Map.of());
        assertEquals(List.of(1, 5, 39), List.copyOf(kit.slots().keySet()));
        assertEquals(3, kit.itemCount());
        assertThrows(UnsupportedOperationException.class, () -> kit.slots().put(0, item()));
    }

    @Test
    void kitItemRejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> new KitItem(" ", 1, null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new KitItem("minecraft:stone", 0, null, null, null, null));
        assertThrows(NullPointerException.class, () -> new KitItem(null, 1, null, null, null, null));
    }
}
