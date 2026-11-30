package com.redglitchx.unstable.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.redglitchx.unstable.UnstablePlugin;
import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.vexbot.Kit;
import com.redglitchx.unstable.feature.vexbot.KitApplier;
import com.redglitchx.unstable.feature.vexbot.KitItem;
import com.redglitchx.unstable.feature.vexbot.VexBotModule;
import com.redglitchx.unstable.gui.KitBrowserMenu;
import com.redglitchx.unstable.gui.MainMenu;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

/**
 * The /unstable command. Opens the status menu; supports status/help/reload and VexBot kit commands.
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
            case "vexbot" -> handleVexBot(sender, args);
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

    private void handleVexBot(CommandSender sender, String[] args) {
        VexBotModule vexbot = plugin.vexbot();
        if (args.length < 2) {
            sender.sendMessage("§6/unstable vexbot §ekits§6 | §ekit <name>§6 | §egive <name> [player]");
            return;
        }
        String sub = args[1].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "kits" -> {
                if (sender instanceof Player player) {
                    new KitBrowserMenu(plugin, vexbot.kits(), plugin.menuTitle() + " — VexBot Kits", 0).open(player);
                } else {
                    sender.sendMessage("VexBot kits (" + vexbot.kits().size() + "): "
                            + String.join(", ", vexbot.kits().names()));
                }
            }
            case "kit" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUsage: /unstable vexbot kit <name>");
                    return;
                }
                Optional<Kit> kit = vexbot.kits().byName(args[2]);
                if (kit.isEmpty()) {
                    sender.sendMessage("§cUnknown kit: " + args[2]);
                    return;
                }
                sender.sendMessage("§6Kit §e" + kit.get().name() + " §7(" + kit.get().itemCount() + " items)");
                for (Map.Entry<Integer, KitItem> entry : kit.get().slots().entrySet()) {
                    sender.sendMessage("§7 [" + entry.getKey() + "] " + entry.getValue().id()
                            + " x" + entry.getValue().count());
                }
            }
            case "give" -> {
                if (!sender.hasPermission("unstable.admin")) {
                    sender.sendMessage("§cYou do not have permission to give kits.");
                    return;
                }
                if (args.length < 3) {
                    sender.sendMessage("§cUsage: /unstable vexbot give <name> [player]");
                    return;
                }
                Optional<Kit> kit = vexbot.kits().byName(args[2]);
                if (kit.isEmpty()) {
                    sender.sendMessage("§cUnknown kit: " + args[2]);
                    return;
                }
                Player target;
                if (args.length >= 4) {
                    target = Bukkit.getPlayerExact(args[3]);
                    if (target == null) {
                        sender.sendMessage("§cPlayer not found: " + args[3]);
                        return;
                    }
                } else if (sender instanceof Player player) {
                    target = player;
                } else {
                    sender.sendMessage("§cConsole must specify a player: /unstable vexbot give <name> <player>");
                    return;
                }
                try {
                    KitApplier.apply(target, kit.get());
                    sender.sendMessage("§aApplied kit " + kit.get().name() + " to " + target.getName() + ".");
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("§cFailed to apply kit: " + e.getMessage());
                }
            }
            default -> sender.sendMessage("§6/unstable vexbot §ekits§6 | §ekit <name>§6 | §egive <name> [player]");
        }
    }

    private void sendStatus(CommandSender sender) {
        sender.sendMessage("§6UnstableStory port status:");
        for (FeatureModule module : plugin.featureRegistry().all()) {
            sender.sendMessage("§7 - " + module.displayName() + ": " + module.status().coloredLabel());
        }
        sender.sendMessage("§7VexBot kit/data handling is implemented; other gameplay is not yet ported.");
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6/unstable §7— open the port menu");
        sender.sendMessage("§6/unstable status §7— show feature status");
        sender.sendMessage("§6/unstable vexbot kits §7— browse VexBot kits");
        sender.sendMessage("§6/unstable vexbot kit <name> §7— show a kit's contents");
        sender.sendMessage("§6/unstable vexbot give <name> [player] §7— apply a kit (admin)");
        sender.sendMessage("§6/unstable reload §7— reload config (admin)");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("status", "help", "reload", "vexbot"), args[0]);
        }
        if (args[0].equalsIgnoreCase("vexbot")) {
            if (args.length == 2) {
                return filter(List.of("kits", "kit", "give"), args[1]);
            }
            if (args.length == 3 && (args[1].equalsIgnoreCase("kit") || args[1].equalsIgnoreCase("give"))) {
                return filter(plugin.vexbot().kits().names(), args[2]);
            }
            if (args.length == 4 && args[1].equalsIgnoreCase("give")) {
                return null; // default player-name completion
            }
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(option);
            }
        }
        return result;
    }
}
