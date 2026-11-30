package com.redglitchx.unstable.feature.story;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.redglitchx.unstable.feature.vexbot.BotManager;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Drives the text story for players, spawns story combat via VexBot bots, and places original
 * story builds ({@link StoryStructures}) non-destructively. Clean-room: the narrative and builds
 * are original ({@link StoryData}); the ARR mod's exact text/builds are not copied.
 */
public final class StoryService {

    private final BotManager bots;
    private final StoryEngine engine = StoryData.newEngine();
    private final Map<String, List<Location>> structures = new HashMap<>();

    public StoryService(Plugin plugin, BotManager bots) {
        this.bots = bots;
    }

    public StoryEngine engine() {
        return engine;
    }

    public void start(Player player) {
        clearStructures(key(player));
        engine.start(key(player));
        player.sendMessage("§6§lUnstableStory §r§7— the story begins.");
        showStage(player);
        onStageEnter(player);
    }

    public void next(Player player) {
        if (!engine.isActive(key(player))) {
            player.sendMessage("§7You are not in the story. Use §e/flstory start§7.");
            return;
        }
        boolean more = engine.advance(key(player));
        if (more) {
            showStage(player);
            onStageEnter(player);
        } else {
            player.sendMessage("§6§lStory complete. §r§7The world is stable… for now.");
        }
    }

    public void skip(Player player) {
        next(player);
    }

    public void stop(Player player) {
        engine.reset(key(player));
        clearStructures(key(player));
        player.sendMessage("§7Story progress cleared.");
    }

    public void status(Player player) {
        String key = key(player);
        if (!engine.hasStarted(key)) {
            player.sendMessage("§7Not started. Use §e/flstory start§7.");
            return;
        }
        if (engine.isComplete(key)) {
            player.sendMessage("§6Story complete.");
            return;
        }
        player.sendMessage("§6Stage " + (engine.currentIndex(key) + 1) + "/" + engine.stageCount() + ":");
        showStage(player);
    }

    private void showStage(Player player) {
        Optional<StoryStage> stage = engine.current(key(player));
        if (stage.isEmpty()) {
            return;
        }
        StoryStage s = stage.get();
        player.sendMessage("§6§l" + s.title());
        player.sendMessage("§7" + s.text());
        player.sendMessage("§eObjective: §f" + s.objective());
        player.sendMessage("§8/flstory next §7to continue, §8/flstory skip §7to skip.");
    }

    private void onStageEnter(Player player) {
        Optional<StoryStage> stage = engine.current(key(player));
        if (stage.isEmpty()) {
            return;
        }
        Location base = player.getLocation();
        switch (stage.get().id()) {
            case "awakening" -> addStructures(key(player), StoryStructures.rallyBeacon(base));
            case "the_line" -> spawnWave(base, "Null Soldier", 3);
            case "the_commander" -> spawnWave(base, "Null Commander", 1);
            case "the_breach" -> addStructures(key(player), StoryStructures.breachFrame(base));
            default -> {
            }
        }
    }

    private void addStructures(String key, List<Location> placed) {
        structures.computeIfAbsent(key, k -> new ArrayList<>()).addAll(placed);
    }

    private void clearStructures(String key) {
        List<Location> placed = structures.remove(key);
        if (placed != null) {
            StoryStructures.clear(placed);
        }
    }

    private void spawnWave(Location base, String name, int count) {
        for (int i = 0; i < count; i++) {
            Location loc = base.clone().add(3 + i * 2, 0, 3);
            bots.spawn(loc, name, null);
        }
    }

    private String key(Player player) {
        return player.getUniqueId().toString();
    }
}
