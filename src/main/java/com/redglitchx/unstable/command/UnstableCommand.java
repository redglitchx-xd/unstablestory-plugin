package com.redglitchx.unstable.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.redglitchx.unstable.UnstablePlugin;
import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.gui.MainMenu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

/**
 * The /unstable command. Opens the status menu for players; also supports status/help/reload.
 */
public final class UnstableCommand implements CommandExecutor, TabCompleter {

    private final UnstablePlugin plugin;

    public UnstableCommand(UnstablePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("The menu is player-only. Use /unstable status from the console.");
                return true;
            }
            new MainMenu(plugin.featureRegistry(), plugin.menuTitle(), plugin.menuRows()).open(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "status" -> sendStatus(sender);
            case "reload" -> {
                if (!sender.hasPermission("unstable.admin")) {
                    sender.sendMessage("§cYou do not have permission to reload UnstableStory.");
                    return true;
                }
                plugin.reloadConfig();
                sender.sendMessage("§aUnstableStory configuration reloaded.");
            }
            case "help" -> sendHelp(sender);
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendStatus(CommandSender sender) {
        sender.sendMessage("§6UnstableStory port status:");
        for (FeatureModule module : plugin.featureRegistry().all()) {
            sender.sendMessage("§7 - " + module.displayName() + ": " + module.status().coloredLabel());
        }
        sender.sendMessage("§7No gameplay features are implemented yet (milestone 1).");
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6/unstable §7— open the port menu");
        sender.sendMessage("§6/unstable status §7— show feature status");
        sender.sendMessage("§6/unstable help §7— show this help");
        sender.sendMessage("§6/unstable reload §7— reload config (admin)");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            List<String> options = new ArrayList<>(List.of("status", "help", "reload"));
            options.removeIf(option -> !option.startsWith(prefix));
            return options;
        }
        return Collections.emptyList();
    }
}
