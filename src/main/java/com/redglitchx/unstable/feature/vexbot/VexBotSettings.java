package com.redglitchx.unstable.feature.vexbot;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Typed view of the pack's {@code vexbot_settings.json} "global" block. Pure data (Gson only),
 * unit-testable off-server. Only the fields the Spigot port currently uses are typed; the rest are
 * kept as raw maps so no data is lost. Advanced combat techniques are NOT simulated yet.
 */
public final class VexBotSettings {

    private boolean equipArmor = true;
    private boolean usePotions = true;
    private boolean revengeMode = true;
    private boolean retreat = false;
    private boolean autoTarget = false;
    private boolean targetPlayers = true;
    private boolean targetBots = false;
    private boolean targetMobs = false;
    private boolean ignoreCreative = true;
    private boolean botLeaveOnDeath = true;
    private boolean voiceLines = false;
    private String difficulty = "PERFECT";
    private double attackRange = 3.0;
    private Map<String, Integer> playStyleChances = new LinkedHashMap<>();
    private Map<String, JsonElement> techniques = new LinkedHashMap<>();
    private Map<String, JsonElement> difficultyParams = new LinkedHashMap<>();

    public static VexBotSettings defaults() {
        return new VexBotSettings();
    }

    /** Parse the pack settings JSON. Tolerant of missing fields; throws on invalid JSON. */
    public static VexBotSettings fromJson(String json) {
        JsonElement root = JsonParser.parseString(json);
        if (!root.isJsonObject()) {
            throw new IllegalArgumentException("settings root must be an object");
        }
        JsonObject global = root.getAsJsonObject().has("global")
                ? root.getAsJsonObject().getAsJsonObject("global")
                : root.getAsJsonObject();
        VexBotSettings s = new VexBotSettings();
        s.equipArmor = bool(global, "equipArmor", s.equipArmor);
        s.usePotions = bool(global, "usePotions", s.usePotions);
        s.revengeMode = bool(global, "revengeMode", s.revengeMode);
        s.retreat = bool(global, "retreat", s.retreat);
        s.autoTarget = bool(global, "autoTarget", s.autoTarget);
        s.targetPlayers = bool(global, "targetPlayers", s.targetPlayers);
        s.targetBots = bool(global, "targetBots", s.targetBots);
        s.targetMobs = bool(global, "targetMobs", s.targetMobs);
        s.ignoreCreative = bool(global, "ignoreCreative", s.ignoreCreative);
        s.botLeaveOnDeath = bool(global, "botLeaveOnDeath", s.botLeaveOnDeath);
        s.voiceLines = bool(global, "voiceLines", s.voiceLines);
        s.difficulty = string(global, "difficulty", s.difficulty);
        s.attackRange = doubleVal(global, "attackRange", s.attackRange);
        if (global.has("playStyleChances") && global.get("playStyleChances").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : global.getAsJsonObject("playStyleChances").entrySet()) {
                s.playStyleChances.put(e.getKey(), e.getValue().getAsInt());
            }
        }
        copyObject(global, "techniques", s.techniques);
        copyObject(global, "difficultyParams", s.difficultyParams);
        return s;
    }

    private static void copyObject(JsonObject global, String key, Map<String, JsonElement> target) {
        if (global.has(key) && global.get(key).isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : global.getAsJsonObject(key).entrySet()) {
                target.put(e.getKey(), e.getValue());
            }
        }
    }

    private static boolean bool(JsonObject o, String k, boolean def) {
        return o.has(k) ? o.get(k).getAsBoolean() : def;
    }

    private static String string(JsonObject o, String k, String def) {
        return o.has(k) ? o.get(k).getAsString() : def;
    }

    private static double doubleVal(JsonObject o, String k, double def) {
        return o.has(k) ? o.get(k).getAsDouble() : def;
    }

    public boolean equipArmor() { return equipArmor; }
    public boolean usePotions() { return usePotions; }
    public boolean revengeMode() { return revengeMode; }
    public boolean retreat() { return retreat; }
    public boolean autoTarget() { return autoTarget; }
    public boolean targetPlayers() { return targetPlayers; }
    public boolean targetBots() { return targetBots; }
    public boolean targetMobs() { return targetMobs; }
    public boolean ignoreCreative() { return ignoreCreative; }
    public boolean botLeaveOnDeath() { return botLeaveOnDeath; }
    public boolean voiceLines() { return voiceLines; }
    public String difficulty() { return difficulty; }
    public double attackRange() { return attackRange; }
    public Map<String, Integer> playStyleChances() { return Collections.unmodifiableMap(playStyleChances); }
    public Map<String, JsonElement> techniques() { return Collections.unmodifiableMap(techniques); }
    public Map<String, JsonElement> difficultyParams() { return Collections.unmodifiableMap(difficultyParams); }

    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public void setAttackRange(double attackRange) { this.attackRange = attackRange; }
    public void setTargetPlayers(boolean targetPlayers) { this.targetPlayers = targetPlayers; }
    public void setTargetBots(boolean targetBots) { this.targetBots = targetBots; }
    public void setTargetMobs(boolean targetMobs) { this.targetMobs = targetMobs; }
    public void setRevengeMode(boolean revengeMode) { this.revengeMode = revengeMode; }
    public void setRetreat(boolean retreat) { this.retreat = retreat; }
}
