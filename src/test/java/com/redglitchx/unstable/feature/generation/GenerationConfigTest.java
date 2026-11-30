package com.redglitchx.unstable.feature.generation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GenerationConfigTest {

    @Test
    void defaults() {
        GenerationConfig c = GenerationConfig.defaults();
        assertTrue(c.enderchestWipe());
        assertFalse(c.removeVillages());
        assertFalse(c.removeVaults());
        assertFalse(c.removeOminousVaults());
        assertFalse(c.mobsSpawnFarlands());
        assertFalse(c.ancientDebris());
    }

    @Test
    void parsesOverridesAndKeepsDefaultsForMissing() {
        String json = "{\"enderchestWipe\":false,\"removeVillages\":true,\"removeVaults\":true,"
                + "\"mobsSpawnFarlands\":true}";
        GenerationConfig c = GenerationConfig.fromJson(json);
        assertFalse(c.enderchestWipe());
        assertTrue(c.removeVillages());
        assertTrue(c.removeVaults());
        assertTrue(c.mobsSpawnFarlands());
        assertFalse(c.ancientDebris(), "missing field keeps default");
        assertFalse(c.removeOminousVaults(), "missing field keeps default");
    }
}
