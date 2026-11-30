package com.redglitchx.unstable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.redglitchx.unstable.command.GenerationCommand;
import com.redglitchx.unstable.command.OrbitalCommand;
import com.redglitchx.unstable.command.StoryCommand;
import com.redglitchx.unstable.command.UnstableCommand;
import com.redglitchx.unstable.command.VexBotCommand;
import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureRegistry;
import com.redglitchx.unstable.feature.generation.GenerationConfig;
import com.redglitchx.unstable.feature.generation.GenerationModule;
import com.redglitchx.unstable.feature.generation.GenerationService;
import com.redglitchx.unstable.feature.orbital.OrbitalModule;
import com.redglitchx.unstable.feature.orbital.OrbitalService;
import com.redglitchx.unstable.feature.story.StoryModule;
import com.redglitchx.unstable.feature.story.StoryService;
import com.redglitchx.unstable.feature.vexbot.BotManager;
import com.redglitchx.unstable.feature.vexbot.VexBotModule;
import com.redglitchx.unstable.feature.vexbot.VexBotSettings;
import com.redglitchx.unstable.gui.MenuManager;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entry point for the unified UnstableStory Spigot port: VexBot, UnstableStory, Orbital+ and
 * Unstable Generation in one plugin. See PORTING_STATUS.md for what is faithful vs approximate.
 */
public final class UnstablePlugin extends JavaPlugin {

    private final FeatureRegistry featureRegistry = new FeatureRegistry();
    private VexBotModule vexBotModule;
    private BotManager botManager;
    private VexBotSettings vexBotSettings;
    private OrbitalService orbitalService;
    private GenerationService generationService;
    private StoryService storyService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getDataFolder().mkdirs();

        vexBotModule = new VexBotModule();
        botManager = new BotManager(this);
        vexBotSettings = loadVexBotSettings();
        loadVexBotKits();
        featureRegistry.register(vexBotModule);

        storyService = new StoryService(this, botManager);
        featureRegistry.register(new StoryModule());

        orbitalService = new OrbitalService(this);
        featureRegistry.register(new OrbitalModule());

        generationService = new GenerationService(this);
        generationService.setConfig(loadGenerationConfig());
        featureRegistry.register(new GenerationModule());

        getServer().getPluginManager().registerEvents(new MenuManager(), this);
        getServer().getPluginManager().registerEvents(botManager, this);
        getServer().getPluginManager().registerEvents(generationService, this);

        register("unstable", new UnstableCommand(this));
        register("vexbot", new VexBotCommand(this));
        register("flstory", new StoryCommand(this));
        register("orbital", new OrbitalCommand(this));
        register("unstablegeneration", new GenerationCommand(this));

        getLogger().info("UnstableStory port enabled. VexBot kits loaded: " + vexBotModule.loadedCount()
                + ", bots active: " + botManager.count());
        for (FeatureModule module : featureRegistry.all()) {
            getLogger().info("  feature " + module.id() + ": " + module.status().label());
        }
    }

    @Override
    public void onDisable() {
        if (botManager != null) {
            botManager.clear();
        }
        getLogger().info("UnstableStory port disabled.");
    }

    private void register(String name, Object handler) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Command '" + name + "' missing from plugin.yml.");
            return;
        }
        command.setExecutor((CommandExecutor) handler);
        command.setTabCompleter((TabCompleter) handler);
    }

    private VexBotSettings loadVexBotSettings() {
        Path path = getDataFolder().toPath().resolve("vexbot_settings.json");
        if (Files.exists(path)) {
            try {
                return VexBotSettings.fromJson(Files.readString(path));
            } catch (IOException | RuntimeException e) {
                getLogger().warning("Failed to read vexbot_settings.json: " + e.getMessage());
            }
        }
        return VexBotSettings.defaults();
    }

    private GenerationConfig loadGenerationConfig() {
        Path path = getDataFolder().toPath().resolve("unstable-generation.json");
        if (Files.exists(path)) {
            try {
                return GenerationConfig.fromJson(Files.readString(path));
            } catch (IOException | RuntimeException e) {
                getLogger().warning("Failed to read unstable-generation.json: " + e.getMessage());
            }
        }
        return GenerationConfig.defaults();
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
        } catch (IOException e) {
            getLogger().severe("VexBot: failed to load kits: " + e.getMessage());
        }
    }

    public void reloadVexBot() {
        vexBotSettings = loadVexBotSettings();
        loadVexBotKits();
    }

    public void reloadGeneration() {
        generationService.setConfig(loadGenerationConfig());
    }

    public FeatureRegistry featureRegistry() { return featureRegistry; }
    public VexBotModule vexbot() { return vexBotModule; }
    public BotManager bots() { return botManager; }
    public VexBotSettings vexbotSettings() { return vexBotSettings; }
    public OrbitalService orbital() { return orbitalService; }
    public GenerationService generation() { return generationService; }
    public StoryService story() { return storyService; }

    public String menuTitle() {
        return getConfig().getString("gui.title", "UnstableStory Port");
    }

    public int menuRows() {
        int rows = getConfig().getInt("gui.rows", 3);
        return Math.max(1, Math.min(6, rows));
    }
}
