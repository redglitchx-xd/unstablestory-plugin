package com.redglitchx.unstable.feature.vexbot;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * VexBot feature module.
 *
 * <p>Milestone 1 ships metadata only. Kit/data handling is the first gameplay milestone, but it
 * is blocked until the original modpack archive is provided and its kit/data format is inspected.
 * No gameplay behaviour is implemented yet.</p>
 */
public final class VexBotModule implements FeatureModule {

    @Override
    public String id() {
        return "vexbot";
    }

    @Override
    public String displayName() {
        return "VexBot";
    }

    @Override
    public FeatureStatus status() {
        return FeatureStatus.BLOCKED;
    }

    @Override
    public String summary() {
        return "Kit/data handling. Blocked: original modpack archive not yet provided.";
    }
}
