package com.redglitchx.unstable.feature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FeatureStatusTest {

    @Test
    void usableStatuses() {
        assertTrue(FeatureStatus.IMPLEMENTED.isUsable());
        assertTrue(FeatureStatus.PARTIAL.isUsable());
        assertFalse(FeatureStatus.BLOCKED.isUsable());
        assertFalse(FeatureStatus.NOT_IMPLEMENTED.isUsable());
        assertFalse(FeatureStatus.UNTESTED.isUsable());
    }

    @Test
    void coloredLabelContainsColorAndLabel() {
        assertEquals("§aImplemented", FeatureStatus.IMPLEMENTED.coloredLabel());
        assertEquals("§cBlocked", FeatureStatus.BLOCKED.coloredLabel());
    }

    @Test
    void labelsAreNonBlank() {
        for (FeatureStatus status : FeatureStatus.values()) {
            assertFalse(status.label().isBlank());
            assertFalse(status.legacyColor().isBlank());
        }
    }
}
