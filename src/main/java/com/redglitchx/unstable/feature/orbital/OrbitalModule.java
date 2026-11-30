package com.redglitchx.unstable.feature.orbital;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * Orbital+ feature module.
 *
 * <p>Milestone 1 ships metadata only. Orbital+ is marked All-Rights-Reserved in the pack metadata,
 * so a clean-room implementation must be made from documented behaviour (no bytecode/assets copied).
 * Blocked until the modpack is inspected and the rights position is confirmed. No gameplay behaviour
 * is implemented yet.</p>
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
        return FeatureStatus.BLOCKED;
    }

    @Override
    public String summary() {
        return "Orbital mechanics. Blocked: modpack + ARR permission review pending.";
    }
}
