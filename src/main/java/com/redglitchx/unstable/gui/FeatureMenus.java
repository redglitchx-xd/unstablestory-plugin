package com.redglitchx.unstable.gui;

import java.util.List;

import com.redglitchx.unstable.UnstablePlugin;

import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Builds the per-feature action menus opened from the hub. Vanilla icons only. */
public final class FeatureMenus {

    private FeatureMenus() {
    }

    public static ActionMenu vexbot(UnstablePlugin plugin) {
        return new ActionMenu("VexBot", 3, List.of(
                new ActionMenu.Action(Material.CHEST, "§eBrowse kits",
                        List.of("§7View the loaded kits"),
                        player -> new KitBrowserMenu(plugin, plugin.vexbot().kits(), "VexBot Kits", 0).open(player)),
                new ActionMenu.Action(Material.ZOMBIE_HEAD, "§eSpawn a bot",
                        List.of("§7Spawn a basic combat bot", "§8Admin"),
                        player -> {
                            if (admin(player)) {
                                plugin.bots().spawn(player.getLocation(), "VexBot", null);
                                player.sendMessage("§aSpawned a bot.");
                            }
                        }),
                new ActionMenu.Action(Material.COMPARATOR, "§eSettings",
                        List.of("§7Show current settings"),
                        player -> player.performCommand("vexbot settings")),
                new ActionMenu.Action(Material.PAPER, "§eList bots",
                        List.of("§7Show active bots"),
                        player -> player.performCommand("vexbot list")),
                new ActionMenu.Action(Material.BARRIER, "§cClear bots",
                        List.of("§7Remove all bots", "§8Admin"),
                        player -> {
                            if (admin(player)) {
                                player.sendMessage("§aRemoved " + plugin.bots().clear() + " bot(s).");
                            }
                        })
        ));
    }

    public static ActionMenu story(UnstablePlugin plugin) {
        return new ActionMenu("UnstableStory", 3, List.of(
                new ActionMenu.Action(Material.PLAYER_HEAD, "§aStart story",
                        List.of("§7Begin the text story"),
                        player -> plugin.story().start(player)),
                new ActionMenu.Action(Material.ARROW, "§eNext stage",
                        List.of("§7Advance the story"),
                        player -> plugin.story().next(player)),
                new ActionMenu.Action(Material.FEATHER, "§eSkip stage",
                        List.of("§7Skip the current stage"),
                        player -> plugin.story().skip(player)),
                new ActionMenu.Action(Material.BOOK, "§eStatus",
                        List.of("§7Show current stage"),
                        player -> plugin.story().status(player)),
                new ActionMenu.Action(Material.REDSTONE, "§cStop",
                        List.of("§7Clear story progress"),
                        player -> plugin.story().stop(player))
        ));
    }

    public static ActionMenu orbital(UnstablePlugin plugin) {
        return new ActionMenu("Orbital+", 3, List.of(
                new ActionMenu.Action(Material.LIGHTNING_ROD, "§eStrike nearest player",
                        List.of("§7Call an orbital strike on the", "§7nearest other player"),
                        player -> {
                            Player target = nearestOther(player);
                            if (target == null) {
                                player.sendMessage("§cNo other player nearby.");
                                return;
                            }
                            if (!plugin.orbital().strike(player, target)) {
                                player.sendMessage("§cOn cooldown: "
                                        + plugin.orbital().remainingCooldownSeconds(player) + "s.");
                            }
                        }),
                new ActionMenu.Action(Material.CLOCK, "§eCooldown status",
                        List.of("§7Show remaining cooldown"),
                        player -> player.sendMessage("§6Cooldown: §e"
                                + plugin.orbital().remainingCooldownSeconds(player) + "s"))
        ));
    }

    public static ActionMenu generation(UnstablePlugin plugin) {
        return new ActionMenu("Unstable Generation", 3, List.of(
                new ActionMenu.Action(Material.GRASS_BLOCK, "§eCreate test world",
                        List.of("§7Disposable test world", "§8Admin"),
                        player -> {
                            if (admin(player)) {
                                player.performCommand("unstablegeneration testworld demo");
                            }
                        }),
                new ActionMenu.Action(Material.PAPER, "§eConfig",
                        List.of("§7Show generation config"),
                        player -> player.performCommand("unstablegeneration config")),
                new ActionMenu.Action(Material.MAP, "§eStatus",
                        List.of("§7Show test worlds"),
                        player -> player.performCommand("unstablegeneration status"))
        ));
    }

    private static Player nearestOther(Player player) {
        Player best = null;
        double bestDist = 64 * 64;
        for (Player other : player.getWorld().getPlayers()) {
            if (other.equals(player)) continue;
            double dist = other.getLocation().distanceSquared(player.getLocation());
            if (dist < bestDist) {
                bestDist = dist;
                best = other;
            }
        }
        return best;
    }

    private static boolean admin(Player player) {
        if (!player.hasPermission("unstable.admin")) {
            player.sendMessage("§cYou need unstable.admin for that.");
            return false;
        }
        return true;
    }
}
