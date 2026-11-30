package com.redglitchx.unstable.feature.vexbot;

import java.io.IOException;
import java.nio.file.Path;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureStatus;

/**
 * VexBot feature module.
 *
 * <p>Milestone 2 implements kit/data handling (parse/validate/load/list/apply the pack's kit JSON).
 * Milestone 3 adds basic combat-bot spawning ({@link BotManager}) and settings. Advanced PvP
 * techniques, player-skin NPCs and voice lines are NOT replicated, so the module stays
 * {@link FeatureStatus#PARTIAL}. VexBot is MIT-licensed in the original pack.</p>
 */
public final class VexBotModule implements FeatureModule {

    private final KitRepository kits = new KitRepository();
    private int loadedCount;

    /** Load kits from a directory of {@code *.json} files. Returns the number loaded. */
    public int loadKits(Path dir) throws IOException {
        kits.clear();
        loadedCount = kits.loadDirectory(dir);
        return loadedCount;
    }

    public KitRepository kits() {
        return kits;
    }

    public int loadedCount() {
        return loadedCount;
    }

    @Override
    public String id() {
        return "vexbot";
    }

    @Override
    public String displayName() {
        return "VexBot";
    }

    @Override
    public FeatureStatus status() {
        return FeatureStatus.PARTIAL;
    }

    @Override
    public String summary() {
        return "Kits (" + loadedCount + " loaded) + basic combat bots (/vexbot). Advanced techniques not replicated.";
    }
}
