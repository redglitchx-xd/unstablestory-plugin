package com.redglitchx.unstable.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.redglitchx.unstable.UnstablePlugin;
import com.redglitchx.unstable.feature.vexbot.BotManager;
import com.redglitchx.unstable.feature.vexbot.Kit;
import com.redglitchx.unstable.feature.vexbot.KitApplier;
import com.redglitchx.unstable.gui.KitBrowserMenu;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

/**
 * /vexbot — mirrors the original VexBot command surface for the implemented subset.
 * Advanced subcommands (team/ffa/null/portal) are present but report "not implemented yet".
 */
public final class VexBotCommand implements CommandExecutor, TabCompleter {

    private final UnstablePlugin plugin;

    public VexBotCommand(UnstablePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            help(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "spawn" -> spawn(sender, args);
            case "give" -> give(sender, args);
            case "kit", "kits" -> {
                if (sender instanceof Player player) {
                    new KitBrowserMenu(plugin, plugin.vexbot().kits(), "VexBot Kits", 0).open(player);
                } else {
                    sender.sendMessage("Kits (" + plugin.vexbot().kits().size() + "): "
                            + String.join(", ", plugin.vexbot().kits().names()));
                }
            }
            case "list" -> {
                BotManager bots = plugin.bots();
                sender.sendMessage("§6Active bots (" + bots.count() + "):");
                bots.bots().forEach(b -> sender.sendMessage("§7 - " + b.name()
                        + (b.kitName().isEmpty() ? "" : " §8[" + b.kitName() + "]")));
            }
            case "clear" -> {
                if (!admin(sender)) return true;
                sender.sendMessage("§aRemoved " + plugin.bots().clear() + " bot(s).");
            }
            case "remove" -> {
                if (!admin(sender)) return true;
                if (args.length < 2) { sender.sendMessage("§cUsage: /vexbot remove <name>"); return true; }
                sender.sendMessage(plugin.bots().removeByName(args[1])
                        ? "§aRemoved bot " + args[1] : "§cNo bot named " + args[1]);
            }
            case "settings" -> settings(sender);
            case "difficulty" -> {
                if (!admin(sender)) return true;
                if (args.length < 2) { sender.sendMessage("§cUsage: /vexbot difficulty <level>"); return true; }
                plugin.vexbotSettings().setDifficulty(args[1].toUpperCase(Locale.ROOT));
                sender.sendMessage("§aDifficulty set to " + args[1].toUpperCase(Locale.ROOT));
            }
            case "reload" -> {
                if (!admin(sender)) return true;
                plugin.reloadVexBot();
                sender.sendMessage("§aVexBot kits + settings reloaded.");
            }
            case "team", "ffa", "null", "portal", "orbital", "skin", "name" ->
                sender.sendMessage("§e/vexbot " + sub + " §7is not implemented yet in the Spigot port.");
            case "help" -> help(sender);
            default -> help(sender);
        }
        return true;
    }

    private void spawn(CommandSender sender, String[] args) {
        if (!admin(sender)) return;
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cSpawn requires a player location.");
            return;
        }
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /vexbot spawn <kit> [name] [count]");
            return;
        }
        Optional<Kit> kit = plugin.vexbot().kits().byName(args[1]);
        String name = args.length >= 3 ? args[2] : "VexBot";
        int count = 1;
        if (args.length >= 4) {
            try { count = Math.max(1, Math.min(32, Integer.parseInt(args[3]))); }
            catch (NumberFormatException ignored) { }
        }
        for (int i = 0; i < count; i++) {
            String botName = count > 1 ? name + "_" + (i + 1) : name;
            plugin.bots().spawn(player.getLocation().add(i, 0, 1), botName, kit.orElse(null));
        }
        sender.sendMessage("§aSpawned " + count + " bot(s)"
                + (kit.isPresent() ? " with kit " + kit.get().name() : "") + ".");
    }

    private void give(CommandSender sender, String[] args) {
        if (!admin(sender)) return;
        if (args.length < 2) { sender.sendMessage("§cUsage: /vexbot give <kit> [player]"); return; }
        Optional<Kit> kit = plugin.vexbot().kits().byName(args[1]);
        if (kit.isEmpty()) { sender.sendMessage("§cUnknown kit: " + args[1]); return; }
        Player target;
        if (args.length >= 3) {
            target = Bukkit.getPlayerExact(args[2]);
            if (target == null) { sender.sendMessage("§cPlayer not found: " + args[2]); return; }
        } else if (sender instanceof Player player) {
            target = player;
        } else { sender.sendMessage("§cConsole must specify a player."); return; }
        try {
            KitApplier.apply(target, kit.get());
            sender.sendMessage("§aApplied kit " + kit.get().name() + " to " + target.getName() + ".");
        } catch (IllegalArgumentException e) {
            sender.sendMessage("§cFailed: " + e.getMessage());
        }
    }

    private void settings(CommandSender sender) {
        var s = plugin.vexbotSettings();
        sender.sendMessage("§6VexBot settings:");
        sender.sendMessage("§7 difficulty: §f" + s.difficulty());
        sender.sendMessage("§7 attackRange: §f" + s.attackRange());
        sender.sendMessage("§7 targetPlayers: §f" + s.targetPlayers()
                + " §7targetBots: §f" + s.targetBots() + " §7targetMobs: §f" + s.targetMobs());
        sender.sendMessage("§7 revengeMode: §f" + s.revengeMode() + " §7retreat: §f" + s.retreat());
        sender.sendMessage("§8Advanced techniques are parsed but not simulated yet.");
    }

    private boolean admin(CommandSender sender) {
        if (!sender.hasPermission("unstable.admin")) {
            sender.sendMessage("§cYou need unstable.admin for that.");
            return false;
        }
        return true;
    }

    private void help(CommandSender sender) {
        sender.sendMessage("§6/vexbot spawn <kit> [name] [count] §7— spawn combat bots");
        sender.sendMessage("§6/vexbot give <kit> [player] §7— apply a kit");
        sender.sendMessage("§6/vexbot kits §7— browse kits");
        sender.sendMessage("§6/vexbot list | clear | remove <name> §7— manage bots");
        sender.sendMessage("§6/vexbot settings | difficulty <level> | reload");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("spawn", "give", "kits", "list", "clear", "remove", "settings",
                    "difficulty", "reload", "help", "team", "ffa", "null", "portal"), args[0]);
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("spawn") || args[0].equalsIgnoreCase("give"))) {
            return filter(plugin.vexbot().kits().names(), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("difficulty")) {
            return filter(List.of("PERFECT", "HARD", "NORMAL", "EASY"), args[1]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) result.add(option);
        }
        return result;
    }
}
