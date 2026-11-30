package com.redglitchx.unstable.feature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Holds the set of feature modules being ported. Pure Java, unit-testable off-server.
 * Registration order is preserved so the GUI shows a stable ordering.
 */
public final class FeatureRegistry {

    private final Map<String, FeatureModule> modules = new LinkedHashMap<>();

    /**
     * Register a module.
     *
     * @throws NullPointerException     if the module or its id is null
     * @throws IllegalArgumentException if the id is blank or already registered
     */
    public void register(FeatureModule module) {
        Objects.requireNonNull(module, "module");
        String id = Objects.requireNonNull(module.id(), "module.id()");
        if (id.isBlank()) {
            throw new IllegalArgumentException("module id must not be blank");
        }
        if (modules.containsKey(id)) {
            throw new IllegalArgumentException("duplicate module id: " + id);
        }
        modules.put(id, module);
    }

    public Optional<FeatureModule> byId(String id) {
        return Optional.ofNullable(modules.get(id));
    }

    /** Immutable snapshot of all modules in registration order. */
    public List<FeatureModule> all() {
        return Collections.unmodifiableList(new ArrayList<>(modules.values()));
    }

    public int size() {
        return modules.size();
    }

    public boolean isEmpty() {
        return modules.isEmpty();
    }
}
