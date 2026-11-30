package com.redglitchx.unstable.feature.story;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * UnstableStory progression feature module.
 *
 * <p>Milestone 1 ships metadata only. Story progression is blocked until the original modpack
 * archive is provided and its progression data/quests are inspected. No gameplay behaviour is
 * implemented yet.</p>
 */
public final class StoryModule implements FeatureModule {

    @Override
    public String id() {
        return "story";
    }

    @Override
    public String displayName() {
        return "UnstableStory";
    }

    @Override
    public FeatureStatus status() {
        return FeatureStatus.BLOCKED;
    }

    @Override
    public String summary() {
        return "Story progression. Blocked: original modpack archive not yet provided.";
    }
}
