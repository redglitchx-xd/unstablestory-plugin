package com.redglitchx.unstable.feature.orbital;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * Orbital+ feature module.
 *
 * <p>Milestone 3 implements a clean-room orbital-strike ability ({@link OrbitalService}) with a
 * per-caller cooldown, warning, then lightning + damage + knockback, via {@code /orbital} and a GUI.
 * The original Orbital+ mod is All-Rights-Reserved; this is an original approximation, not a 1:1
 * copy of its mechanics. Status is PARTIAL.</p>
 */
public final class OrbitalModule implements FeatureModule {

    @Override
    public String id() {
        return "orbital";
    }

    @Override
    public String displayName() {
        return "Orbital+";
    }

    @Override
    public FeatureStatus status() {
        return FeatureStatus.PARTIAL;
    }

    @Override
    public String summary() {
        return "Clean-room orbital strike (/orbital): cooldown, warning, lightning + damage. Not 1:1.";
    }
}
