package com.redglitchx.unstable.feature.generation;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * Unstable Generation feature module (CC0 in the original pack).
 *
 * <p>Milestone 3 implements safe, test-world-only generation tweaks ({@link GenerationService}):
 * disposable test worlds, villager/golem and vault removal on chunk load, and ender-chest wipe on
 * join. It never modifies a live player world. Full vanilla world-gen parity (farlands terrain,
 * debris, portals) is not replicated. Status is PARTIAL.</p>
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
        return FeatureStatus.PARTIAL;
    }

    @Override
    public String summary() {
        return "Test-world-only tweaks (/unstablegeneration): villages/vaults removal, ender-chest wipe. Never live worlds.";
    }
}
