package com.redglitchx.unstable.feature.story;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * UnstableStory progression feature module.
 *
 * <p>Milestone 3 implements a clean-room text story ({@link StoryData}) driven by {@code /flstory}
 * and a GUI, with combat waves spawned via VexBot bots and original story builds
 * ({@link StoryStructures}) placed non-destructively. The original mod is All-Rights-Reserved;
 * its exact narrative text and builds are NOT copied. Status is PARTIAL: the arc and builds are
 * original clean-room designs, not a 1:1 reproduction.</p>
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
        return FeatureStatus.PARTIAL;
    }

    @Override
    public String summary() {
        return "Clean-room text story + waves + builds (/flstory). Original arc/structures; ARR assets not copied.";
    }
}
