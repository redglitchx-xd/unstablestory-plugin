package com.redglitchx.unstable;

import com.redglitchx.unstable.command.UnstableCommand;
import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureRegistry;
import com.redglitchx.unstable.feature.generation.GenerationModule;
import com.redglitchx.unstable.feature.orbital.OrbitalModule;
import com.redglitchx.unstable.feature.story.StoryModule;
import com.redglitchx.unstable.feature.vexbot.VexBotModule;
import com.redglitchx.unstable.gui.MenuManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entry point for the UnstableStory Spigot port.
 *
 * <p>Milestone 1: a working /unstable command and vanilla inventory status menu. No mod gameplay
 * is implemented yet; each feature module reports an honest status. See PORTING_STATUS.md.</p>
 */
public final class UnstablePlugin extends JavaPlugin {

    private final FeatureRegistry featureRegistry = new FeatureRegistry();
    private VexBotModule vexBotModule;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        vexBotModule = new VexBotModule();
        loadVexBotKits();
        featureRegistry.register(vexBotModule);
        featureRegistry.register(new StoryModule());
        featureRegistry.register(new OrbitalModule());
        featureRegistry.register(new GenerationModule());

        getServer().getPluginManager().registerEvents(new MenuManager(), this);

        UnstableCommand command = new UnstableCommand(this);
        PluginCommand pluginCommand = getCommand("unstable");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        } else {
            getLogger().severe("Command 'unstable' is missing from plugin.yml; command will not work.");
        }

        getLogger().info("UnstableStory port enabled (milestone 1 skeleton). No gameplay features are implemented yet.");
        for (FeatureModule module : featureRegistry.all()) {
            getLogger().info("  feature " + module.id() + ": " + module.status().label());
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("UnstableStory port disabled.");
    }

    private void loadVexBotKits() {
        Path kitsDir = getDataFolder().toPath().resolve("vexbot_kits");
        try {
            Files.createDirectories(kitsDir);
            int loaded = vexBotModule.loadKits(kitsDir);
            getLogger().info("VexBot: loaded " + loaded + " kit(s) from " + kitsDir);
            for (String error : vexBotModule.kits().errors()) {
                getLogger().warning("VexBot kit skipped: " + error);
            }
            if (loaded == 0) {
                getLogger().info("VexBot: drop the pack's vexbot_kits/*.json into " + kitsDir + " to load kits.");
            }
        } catch (IOException e) {
            getLogger().severe("VexBot: failed to load kits: " + e.getMessage());
        }
    }

    public FeatureRegistry featureRegistry() {
        return featureRegistry;
    }

    public VexBotModule vexbot() {
        return vexBotModule;
    }

    public String menuTitle() {
        return getConfig().getString("gui.title", "UnstableStory Port");
    }

    public int menuRows() {
        int rows = getConfig().getInt("gui.rows", 3);
        return Math.max(1, Math.min(6, rows));
    }
}
