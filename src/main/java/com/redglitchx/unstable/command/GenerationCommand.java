package com.redglitchx.unstable.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.redglitchx.unstable.UnstablePlugin;
import com.redglitchx.unstable.feature.generation.GenerationConfig;
import com.redglitchx.unstable.feature.generation.GenerationService;

import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

/** /unstablegeneration — safe, test-world-only generation tweaks (CC0). */
public final class GenerationCommand implements CommandExecutor, TabCompleter {

    private final UnstablePlugin plugin;

    public GenerationCommand(UnstablePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "status" : args[0].toLowerCase(Locale.ROOT);
        GenerationService gen = plugin.generation();
        switch (sub) {
            case "testworld" -> {
                if (!admin(sender)) return true;
                if (args.length < 2) { sender.sendMessage("§cUsage: /unstablegeneration testworld <name>"); return true; }
                World world = gen.createTestWorld(args[1]);
                if (world == null) { sender.sendMessage("§cFailed to create test world."); return true; }
                sender.sendMessage("§aTest world ready: " + world.getName());
                if (sender instanceof Player player) {
                    player.teleport(world.getSpawnLocation());
                }
            }
            case "config" -> {
                GenerationConfig c = gen.config();
                sender.sendMessage("§6Unstable Generation config:");
                sender.sendMessage("§7 enderchestWipe=" + c.enderchestWipe()
                        + " removeVillages=" + c.removeVillages()
                        + " removeVaults=" + c.removeVaults()
                        + " removeOminousVaults=" + c.removeOminousVaults());
                sender.sendMessage("§7 mobsSpawnFarlands=" + c.mobsSpawnFarlands()
                        + " ancientDebris=" + c.ancientDebris()
                        + " fireworkFarlands=" + c.fireworkFarlands()
                        + " netherportalFarlands=" + c.netherportalFarlands());
                sender.sendMessage("§8Edit config/unstable-generation.json in the plugin folder, then reload.");
            }
            case "reload" -> {
                if (!admin(sender)) return true;
                plugin.reloadGeneration();
                sender.sendMessage("§aUnstable Generation config reloaded.");
            }
            case "status" -> {
                sender.sendMessage("§6Unstable Generation test worlds: §f" + gen.testWorlds());
                sender.sendMessage("§7Only disposable test worlds are modified; live worlds are never touched.");
            }
            case "help" -> {
                sender.sendMessage("§6/unstablegeneration testworld <name> §7— create a disposable test world");
                sender.sendMessage("§6/unstablegeneration config | reload | status");
            }
            default -> sender.sendMessage("§6/unstablegeneration testworld | config | reload | status");
        }
        return true;
    }

    private boolean admin(CommandSender sender) {
        if (!sender.hasPermission("unstable.admin")) {
            sender.sendMessage("§cYou need unstable.admin for that.");
            return false;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String lower = args[0].toLowerCase(Locale.ROOT);
            List<String> result = new ArrayList<>();
            for (String option : List.of("testworld", "config", "reload", "status", "help")) {
                if (option.startsWith(lower)) result.add(option);
            }
            return result;
        }
        return Collections.emptyList();
    }
}
