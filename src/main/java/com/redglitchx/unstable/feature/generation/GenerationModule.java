package com.redglitchx.unstable.feature.generation;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * Unstable Generation feature module.
 *
 * <p>Milestone 1 ships metadata only. Generation must only ever run against disposable test worlds
 * with mandatory backups, never against a live player world. Blocked until the modpack is inspected
 * and a safe test-world design is in place. No gameplay behaviour is implemented yet.</p>
 */
public final class GenerationModule implements FeatureModule {

    @Override
    public String id() {
        return "generation";
    }

    @Override
    public String displayName() {
        return "Unstable Generation";
    }

    @Override
    public FeatureStatus status() {
        return FeatureStatus.BLOCKED;
    }

    @Override
    public String summary() {
        return "World generation. Blocked: needs modpack + safe disposable test-world design.";
    }
}
