package com.redglitchx.unstable.feature.story;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Text-story progression engine. Pure logic (no Bukkit), unit-testable off-server. Tracks each
 * player's current stage by a string key (e.g. UUID string). Clean-room implementation.
 */
public final class StoryEngine {

    private final List<StoryStage> stages;
    private final Map<String, Integer> progress = new HashMap<>();

    public StoryEngine(List<StoryStage> stages) {
        this.stages = List.copyOf(stages);
    }

    public List<StoryStage> stages() {
        return stages;
    }

    public int stageCount() {
        return stages.size();
    }

    /** Begin the story for a player (stage 0). */
    public void start(String player) {
        progress.put(player, 0);
    }

    public boolean isActive(String player) {
        Integer idx = progress.get(player);
        return idx != null && idx < stages.size();
    }

    public boolean isComplete(String player) {
        Integer idx = progress.get(player);
        return idx != null && idx >= stages.size();
    }

    public boolean hasStarted(String player) {
        return progress.containsKey(player);
    }

    /** Current stage index, or -1 if not started. May equal stageCount() when complete. */
    public int currentIndex(String player) {
        return progress.getOrDefault(player, -1);
    }

    public Optional<StoryStage> current(String player) {
        int idx = currentIndex(player);
        if (idx < 0 || idx >= stages.size()) {
            return Optional.empty();
        }
        return Optional.of(stages.get(idx));
    }

    /** Advance to the next stage. Returns true if a stage is still active afterwards. */
    public boolean advance(String player) {
        int idx = currentIndex(player);
        if (idx < 0) {
            return false;
        }
        int next = Math.min(idx + 1, stages.size());
        progress.put(player, next);
        return next < stages.size();
    }

    /** Skip the current stage (same as advance). */
    public boolean skip(String player) {
        return advance(player);
    }

    /** Stop and clear a player's progress. */
    public void reset(String player) {
        progress.remove(player);
    }
}
