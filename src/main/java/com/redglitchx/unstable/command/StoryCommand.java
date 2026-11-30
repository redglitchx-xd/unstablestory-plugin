package com.redglitchx.unstable.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.redglitchx.unstable.UnstablePlugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

/** /flstory — text-story progression (clean-room). */
public final class StoryCommand implements CommandExecutor, TabCompleter {

    private final UnstablePlugin plugin;

    public StoryCommand(UnstablePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("The story is player-only.");
            return true;
        }
        String sub = args.length == 0 ? "status" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "start" -> plugin.story().start(player);
            case "next", "continue" -> plugin.story().next(player);
            case "skip" -> plugin.story().skip(player);
            case "stop", "reset" -> plugin.story().stop(player);
            case "status" -> plugin.story().status(player);
            case "help" -> help(player);
            default -> help(player);
        }
        return true;
    }

    private void help(Player player) {
        player.sendMessage("§6/flstory start §7— begin the story");
        player.sendMessage("§6/flstory next §7— advance to the next stage");
        player.sendMessage("§6/flstory skip §7— skip the current stage");
        player.sendMessage("§6/flstory status §7— show current stage");
        player.sendMessage("§6/flstory stop §7— clear progress");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String lower = args[0].toLowerCase(Locale.ROOT);
            List<String> result = new ArrayList<>();
            for (String option : List.of("start", "next", "skip", "status", "stop", "help")) {
                if (option.startsWith(lower)) result.add(option);
            }
            return result;
        }
        return Collections.emptyList();
    }
}
