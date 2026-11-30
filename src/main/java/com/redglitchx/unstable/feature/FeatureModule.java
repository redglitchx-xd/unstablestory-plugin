package com.redglitchx.unstable.feature;

/**
 * Metadata for a feature module being ported from the original modpack.
 *
 * <p>Pure Java (no Bukkit imports) so the registry and status logic can be tested off-server.
 * Behavioural interfaces will be added in later milestones as each feature is implemented.</p>
 */
public interface FeatureModule {

    /** Stable, unique identifier, e.g. "vexbot". */
    String id();

    /** Human-readable name shown in the GUI, e.g. "VexBot". */
    String displayName();

    /** Current honest port status. */
    FeatureStatus status();

    /** One-line summary of what the feature does / what is blocking it. */
    String summary();
}
