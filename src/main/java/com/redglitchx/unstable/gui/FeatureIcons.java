package com.redglitchx.unstable.gui;

import com.redglitchx.unstable.feature.FeatureStatus;

import org.bukkit.Material;

/**
 * Maps a {@link FeatureStatus} to a vanilla item icon. No custom textures / resource pack.
 */
public final class FeatureIcons {

    private FeatureIcons() {
    }

    public static Material iconFor(FeatureStatus status) {
        return switch (status) {
            case IMPLEMENTED -> Material.EMERALD;
            case PARTIAL -> Material.GOLD_INGOT;
            case UNTESTED -> Material.ORANGE_DYE;
            case BLOCKED -> Material.BARRIER;
            case NOT_IMPLEMENTED -> Material.GRAY_DYE;
        };
    }
}
