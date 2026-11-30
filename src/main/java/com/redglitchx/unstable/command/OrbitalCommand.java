package com.redglitchx.unstable.command;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.redglitchx.unstable.UnstablePlugin;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

/** /orbital — clean-room orbital-strike ability. */
public final class OrbitalCommand implements CommandExecutor, TabCompleter {

    private final UnstablePlugin plugin;

    public OrbitalCommand(UnstablePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Orbital strikes require a player caller.");
            return true;
        }
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "strike" -> {
                if (args.length < 2) { player.sendMessage("§cUsage: /orbital strike <player>"); return true; }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { player.sendMessage("§cPlayer not found: " + args[1]); return true; }
                if (target.equals(player)) { player.sendMessage("§cYou cannot strike yourself."); return true; }
                boolean ok = plugin.orbital().strike(player, target);
                if (!ok) {
                    player.sendMessage("§cOrbital on cooldown: "
                            + plugin.orbital().remainingCooldownSeconds(player) + "s remaining.");
                }
            }
            case "status" -> player.sendMessage("§6Orbital cooldown remaining: §e"
                    + plugin.orbital().remainingCooldownSeconds(player) + "s");
            case "help" -> {
                player.sendMessage("§6/orbital strike <player> §7— call an orbital strike");
                player.sendMessage("§6/orbital status §7— show cooldown");
            }
            default -> player.sendMessage("§6/orbital strike <player> | status");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String lower = args[0].toLowerCase(Locale.ROOT);
            return "strike".startsWith(lower) ? List.of("strike", "status", "help") : Collections.emptyList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("strike")) {
            return null; // default player completion
        }
        return Collections.emptyList();
    }
}
