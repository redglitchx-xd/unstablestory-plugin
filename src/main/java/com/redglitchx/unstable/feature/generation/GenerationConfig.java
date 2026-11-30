package com.redglitchx.unstable.feature.generation;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Typed view of the pack's {@code config/unstable-generation.json}. Pure data (Gson only),
 * unit-testable off-server. Unstable Generation is CC0-licensed in the original pack.
 */
public final class GenerationConfig {

    private boolean enderchestWipe = true;
    private boolean mobsSpawnFarlands = false;
    private boolean ancientDebris = false;
    private boolean fireworkFarlands = false;
    private boolean netherportalFarlands = false;
    private boolean removeVillages = false;
    private boolean removeOminousVaults = false;
    private boolean removeVaults = false;

    public static GenerationConfig defaults() {
        return new GenerationConfig();
    }

    public static GenerationConfig fromJson(String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();
        GenerationConfig c = new GenerationConfig();
        c.enderchestWipe = bool(o, "enderchestWipe", c.enderchestWipe);
        c.mobsSpawnFarlands = bool(o, "mobsSpawnFarlands", c.mobsSpawnFarlands);
        c.ancientDebris = bool(o, "ancientDebris", c.ancientDebris);
        c.fireworkFarlands = bool(o, "fireworkFarlands", c.fireworkFarlands);
        c.netherportalFarlands = bool(o, "netherportalFarlands", c.netherportalFarlands);
        c.removeVillages = bool(o, "removeVillages", c.removeVillages);
        c.removeOminousVaults = bool(o, "removeOminousVaults", c.removeOminousVaults);
        c.removeVaults = bool(o, "removeVaults", c.removeVaults);
        return c;
    }

    private static boolean bool(JsonObject o, String k, boolean def) {
        return o.has(k) ? o.get(k).getAsBoolean() : def;
    }

    public boolean enderchestWipe() { return enderchestWipe; }
    public boolean mobsSpawnFarlands() { return mobsSpawnFarlands; }
    public boolean ancientDebris() { return ancientDebris; }
    public boolean fireworkFarlands() { return fireworkFarlands; }
    public boolean netherportalFarlands() { return netherportalFarlands; }
    public boolean removeVillages() { return removeVillages; }
    public boolean removeOminousVaults() { return removeOminousVaults; }
    public boolean removeVaults() { return removeVaults; }
}
