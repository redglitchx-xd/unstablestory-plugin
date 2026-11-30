package com.redglitchx.unstable.feature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class FeatureRegistryTest {

    private record TestModule(String id, String displayName, FeatureStatus status, String summary)
            implements FeatureModule {
    }

    private TestModule module(String id) {
        return new TestModule(id, id.toUpperCase(), FeatureStatus.NOT_IMPLEMENTED, "summary");
    }

    @Test
    void registersAndLooksUp() {
        FeatureRegistry registry = new FeatureRegistry();
        registry.register(module("a"));
        assertEquals(1, registry.size());
        assertTrue(registry.byId("a").isPresent());
        assertFalse(registry.byId("missing").isPresent());
    }

    @Test
    void preservesRegistrationOrder() {
        FeatureRegistry registry = new FeatureRegistry();
        registry.register(module("vexbot"));
        registry.register(module("story"));
        registry.register(module("orbital"));
        List<FeatureModule> all = registry.all();
        assertEquals(List.of("vexbot", "story", "orbital"), all.stream().map(FeatureModule::id).toList());
    }

    @Test
    void rejectsDuplicateId() {
        FeatureRegistry registry = new FeatureRegistry();
        registry.register(module("a"));
        assertThrows(IllegalArgumentException.class, () -> registry.register(module("a")));
    }

    @Test
    void rejectsBlankId() {
        FeatureRegistry registry = new FeatureRegistry();
        assertThrows(IllegalArgumentException.class, () -> registry.register(module("  ")));
    }

    @Test
    void rejectsNullModule() {
        FeatureRegistry registry = new FeatureRegistry();
        assertThrows(NullPointerException.class, () -> registry.register(null));
    }

    @Test
    void allSnapshotIsImmutable() {
        FeatureRegistry registry = new FeatureRegistry();
        registry.register(module("a"));
        List<FeatureModule> all = registry.all();
        assertThrows(UnsupportedOperationException.class, () -> all.add(module("b")));
    }

    @Test
    void emptyRegistry() {
        FeatureRegistry registry = new FeatureRegistry();
        assertTrue(registry.isEmpty());
        assertEquals(0, registry.size());
    }
}
