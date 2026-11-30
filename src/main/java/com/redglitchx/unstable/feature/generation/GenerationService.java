package com.redglitchx.unstable.feature.generation;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.plugin.Plugin;

/**
 * Unstable Generation (CC0) — safe approximation. Only ever acts on disposable test worlds
 * (name prefix {@code unstable_test_}); never touches a live player world. Implements structure /
 * entity removal and ender-chest wipe as post-generation tweaks. Full vanilla world-gen parity
 * (farlands terrain, debris, portals) is not replicated.
 */
public final class GenerationService implements Listener {

    public static final String TEST_PREFIX = "unstable_test_";

    private final Plugin plugin;
    private GenerationConfig config = GenerationConfig.defaults();
    private final Set<String> testWorlds = new HashSet<>();

    public GenerationService(Plugin plugin) {
        this.plugin = plugin;
    }

    public void setConfig(GenerationConfig config) {
        this.config = config;
    }

    public GenerationConfig config() {
        return config;
    }

    public boolean isTestWorld(String worldName) {
        return testWorlds.contains(worldName) || worldName.startsWith(TEST_PREFIX);
    }

    public Set<String> testWorlds() {
        return Set.copyOf(testWorlds);
    }

    /** Create (or return) a disposable test world. Never modifies existing live worlds. */
    public World createTestWorld(String name) {
        String full = name.startsWith(TEST_PREFIX) ? name : TEST_PREFIX + name;
        World existing = Bukkit.getWorld(full);
        if (existing != null) {
            testWorlds.add(full);
            return existing;
        }
        World world = new WorldCreator(full).createWorld();
        if (world != null) {
            testWorlds.add(full);
            plugin.getLogger().info("Unstable Generation: created disposable test world '" + full + "'.");
        }
        return world;
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        World world = event.getWorld();
        if (!isTestWorld(world.getName())) {
            return; // SAFETY: never modify non-test worlds
        }
        if (config.removeVillages()) {
            for (Entity entity : event.getChunk().getEntities()) {
                if (entity instanceof Villager || entity instanceof IronGolem) {
                    entity.remove();
                }
            }
        }
        if (config.removeVaults() || config.removeOminousVaults()) {
            Material vault = Material.matchMaterial("minecraft:vault");
            if (vault != null) {
                for (BlockState state : event.getChunk().getTileEntities()) {
                    if (state.getType() == vault) {
                        state.getBlock().setType(Material.AIR);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (config.enderchestWipe() && isTestWorld(event.getPlayer().getWorld().getName())) {
            event.getPlayer().getEnderChest().clear();
        }
    }
}
