package com.redglitchx.unstable.feature.story;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

/**
 * Original clean-room story builds for the Spigot port. These are NOT the ARR UnstableStory mod's
 * structures — they are small original designs that accompany the text stages.
 *
 * <p>Safety: blocks are only ever placed into air, so existing terrain/player builds are never
 * overwritten. Every placed block is recorded so it can be removed (set back to air) when the story
 * is stopped, restoring the world to its prior state.</p>
 */
public final class StoryStructures {

    private StoryStructures() {
    }

    /** A small rally beacon: a polished-blackstone pillar topped with glowstone. */
    public static List<Location> rallyBeacon(Location base) {
        List<Location> placed = new ArrayList<>();
        Location origin = base.clone().add(4, 0, 0);
        World world = origin.getWorld();
        if (world == null) {
            return placed;
        }
        for (int y = 0; y < 3; y++) {
            placeIfAir(placed, world, origin.getBlockX(), origin.getBlockY() + y, origin.getBlockZ(),
                    Material.POLISHED_BLACKSTONE);
        }
        placeIfAir(placed, world, origin.getBlockX(), origin.getBlockY() + 3, origin.getBlockZ(),
                Material.GLOWSTONE);
        return placed;
    }

    /** A breach frame: an obsidian rectangle with a purple-glass interior, evoking a portal. */
    public static List<Location> breachFrame(Location base) {
        List<Location> placed = new ArrayList<>();
        Location origin = base.clone().add(6, 0, 0);
        World world = origin.getWorld();
        if (world == null) {
            return placed;
        }
        int x0 = origin.getBlockX();
        int y0 = origin.getBlockY();
        int z0 = origin.getBlockZ();
        int width = 4;
        int height = 5;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                boolean border = x == 0 || x == width - 1 || y == 0 || y == height - 1;
                Material material = border ? Material.OBSIDIAN : Material.PURPLE_STAINED_GLASS;
                placeIfAir(placed, world, x0 + x, y0 + y, z0, material);
            }
        }
        return placed;
    }

    /** Remove previously placed blocks, restoring them to air (they were only placed into air). */
    public static void clear(List<Location> placed) {
        for (Location loc : placed) {
            World world = loc.getWorld();
            if (world != null) {
                world.getBlockAt(loc).setType(Material.AIR);
            }
        }
    }

    private static void placeIfAir(List<Location> placed, World world, int x, int y, int z, Material material) {
        Block block = world.getBlockAt(x, y, z);
        if (block.getType().isAir()) {
            block.setType(material);
            placed.add(block.getLocation());
        }
    }
}
