package com.redglitchx.unstable.tools;

import java.util.List;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureRegistry;
import com.redglitchx.unstable.feature.FeatureStatus;
import com.redglitchx.unstable.feature.generation.GenerationConfig;
import com.redglitchx.unstable.feature.story.StoryData;
import com.redglitchx.unstable.feature.story.StoryEngine;
import com.redglitchx.unstable.feature.vexbot.Kit;
import com.redglitchx.unstable.feature.vexbot.KitItem;
import com.redglitchx.unstable.feature.vexbot.KitParseException;
import com.redglitchx.unstable.feature.vexbot.KitParser;
import com.redglitchx.unstable.feature.vexbot.VexBotSettings;
import com.redglitchx.unstable.gui.MenuLayout;

/**
 * Zero-dependency smoke test for the pure-logic core. Runs on a plain JRE (no Bukkit, no JUnit),
 * so it can verify the build in restricted environments where Maven Central is unreachable.
 *
 * <p>The authoritative test suite is JUnit 5 under src/test/java, run by Maven Surefire in CI.
 * This smoke test exercises the same core logic for local/offline verification.</p>
 */
public final class LocalSmokeTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        featureStatus();
        featureRegistry();
        menuLayout();
        vexBotKits();
        storyEngine();
        vexBotSettings();
        generationConfig();

        System.out.println();
        System.out.println("Smoke test: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void featureStatus() {
        check(FeatureStatus.IMPLEMENTED.isUsable(), "IMPLEMENTED usable");
        check(FeatureStatus.PARTIAL.isUsable(), "PARTIAL usable");
        check(!FeatureStatus.BLOCKED.isUsable(), "BLOCKED not usable");
        check(!FeatureStatus.NOT_IMPLEMENTED.isUsable(), "NOT_IMPLEMENTED not usable");
        check(!FeatureStatus.UNTESTED.isUsable(), "UNTESTED not usable");
        check(FeatureStatus.IMPLEMENTED.coloredLabel().equals("§aImplemented"), "colored label");
        for (FeatureStatus s : FeatureStatus.values()) {
            check(!s.label().isBlank(), "label non-blank: " + s);
        }
    }

    private static void featureRegistry() {
        FeatureRegistry registry = new FeatureRegistry();
        check(registry.isEmpty(), "empty registry");
        registry.register(module("vexbot"));
        registry.register(module("story"));
        registry.register(module("orbital"));
        check(registry.size() == 3, "size 3");
        check(registry.byId("story").isPresent(), "lookup story");
        check(registry.byId("missing").isEmpty(), "lookup missing");
        List<String> ids = registry.all().stream().map(FeatureModule::id).toList();
        check(ids.equals(List.of("vexbot", "story", "orbital")), "registration order");
        expectThrows(IllegalArgumentException.class, () -> registry.register(module("vexbot")), "duplicate id");
        expectThrows(IllegalArgumentException.class, () -> registry.register(module(" ")), "blank id");
        expectThrows(NullPointerException.class, () -> registry.register(null), "null module");
        expectThrows(UnsupportedOperationException.class, () -> registry.all().add(module("x")), "immutable snapshot");
    }

    private static void menuLayout() {
        check(MenuLayout.size(3) == 27, "size 3 rows");
        check(MenuLayout.size(6) == 54, "size 6 rows");
        expectThrows(IllegalArgumentException.class, () -> MenuLayout.size(0), "rows 0 invalid");
        expectThrows(IllegalArgumentException.class, () -> MenuLayout.size(7), "rows 7 invalid");
        check(MenuLayout.borderSlots(3).size() == 20, "3-row border count");
        check(MenuLayout.innerSlots(3).equals(List.of(10, 11, 12, 13, 14, 15, 16)), "3-row inner slots");
        check(MenuLayout.innerSlots(1).isEmpty(), "1-row no inner");
        check(MenuLayout.centerSlot(3) == 13, "center slot");
        check(MenuLayout.borderSlots(3).contains(0) && MenuLayout.borderSlots(3).contains(26), "corners");
    }

    private static void vexBotKits() {
        String json = "{\"0\":{\"id\":\"minecraft:netherite_sword\",\"count\":1,\"components\":{"
                + "\"minecraft:enchantments\":{\"minecraft:sharpness\":5},\"minecraft:repair_cost\":7}},"
                + "\"36\":{\"id\":\"minecraft:iron_boots\",\"count\":1},"
                + "\"ender\":{\"2\":{\"id\":\"minecraft:totem_of_undying\",\"count\":1}}}";
        Kit kit = KitParser.parse("smoke", json);
        check(kit.name().equals("smoke"), "kit name");
        check(kit.itemCount() == 2, "kit item count");
        KitItem sword = kit.slots().get(0);
        check(sword.enchantments().get("minecraft:sharpness") == 5, "kit enchantment");
        check(sword.repairCost() == 7, "kit repair cost");
        check(kit.slots().get(36).id().equals("minecraft:iron_boots"), "kit armor slot");
        check(kit.ender().get(2).id().equals("minecraft:totem_of_undying"), "kit ender");
        expectThrows(KitParseException.class, () -> KitParser.parse("bad", "{invalid"), "kit invalid json");
        expectThrows(KitParseException.class,
                () -> KitParser.parse("bad", "{\"41\":{\"id\":\"minecraft:stone\"}}"), "kit slot out of range");
        expectThrows(KitParseException.class,
                () -> KitParser.parse("bad", "{\"0\":{\"id\":\"minecraft:stone\",\"count\":0}}"), "kit zero count");
    }

    private static void storyEngine() {
        StoryEngine engine = StoryData.newEngine();
        check(engine.stageCount() == 6, "story has 6 stages");
        check(!engine.hasStarted("p1"), "story not started");
        check(engine.currentIndex("p1") == -1, "story index -1 before start");
        check(engine.current("p1").isEmpty(), "story no current before start");
        engine.start("p1");
        check(engine.isActive("p1"), "story active after start");
        check(engine.currentIndex("p1") == 0, "story index 0 after start");
        check(engine.current("p1").isPresent(), "story current present");
        check(engine.current("p1").get().id().equals("awakening"), "story first stage id");
        check(engine.advance("p1"), "story advance returns true mid-arc");
        check(engine.currentIndex("p1") == 1, "story index 1 after advance");
        for (int i = 0; i < 10; i++) {
            engine.advance("p1");
        }
        check(engine.isComplete("p1"), "story complete after advancing past end");
        check(!engine.isActive("p1"), "story not active when complete");
        check(engine.current("p1").isEmpty(), "story no current when complete");
        engine.reset("p1");
        check(!engine.hasStarted("p1"), "story reset clears progress");
        check(!engine.advance("p2"), "story advance false when not started");
        // independent per-player progress
        engine.start("a");
        engine.start("b");
        engine.advance("a");
        check(engine.currentIndex("a") == 1 && engine.currentIndex("b") == 0, "story per-player isolation");
    }

    private static void vexBotSettings() {
        VexBotSettings def = VexBotSettings.defaults();
        check(def.difficulty().equals("PERFECT"), "settings default difficulty");
        check(def.attackRange() == 3.0, "settings default attackRange");
        check(def.targetPlayers(), "settings default targetPlayers");
        check(!def.targetBots(), "settings default targetBots false");
        String json = "{\"global\":{\"difficulty\":\"HARD\",\"attackRange\":4.5,"
                + "\"targetPlayers\":false,\"targetBots\":true,\"revengeMode\":false,"
                + "\"playStyleChances\":{\"AGGRESSIVE\":50,\"BALANCED\":50},"
                + "\"techniques\":{\"stunSlam\":\"OPTIMAL\"},\"difficultyParams\":{\"missChance\":10}}}";
        VexBotSettings s = VexBotSettings.fromJson(json);
        check(s.difficulty().equals("HARD"), "settings parsed difficulty");
        check(s.attackRange() == 4.5, "settings parsed attackRange");
        check(!s.targetPlayers(), "settings parsed targetPlayers false");
        check(s.targetBots(), "settings parsed targetBots true");
        check(!s.revengeMode(), "settings parsed revengeMode false");
        check(s.playStyleChances().get("AGGRESSIVE") == 50, "settings playStyleChances");
        check(s.techniques().containsKey("stunSlam"), "settings techniques kept");
        check(s.difficultyParams().containsKey("missChance"), "settings difficultyParams kept");
        // bare object (no global wrapper) also accepted
        VexBotSettings bare = VexBotSettings.fromJson("{\"difficulty\":\"EASY\"}");
        check(bare.difficulty().equals("EASY"), "settings bare object accepted");
        s.setDifficulty("NORMAL");
        check(s.difficulty().equals("NORMAL"), "settings setter difficulty");
        expectThrows(IllegalArgumentException.class, () -> VexBotSettings.fromJson("[]"), "settings non-object rejected");
    }

    private static void generationConfig() {
        GenerationConfig def = GenerationConfig.defaults();
        check(def.enderchestWipe(), "gen default enderchestWipe true");
        check(!def.removeVillages(), "gen default removeVillages false");
        String json = "{\"enderchestWipe\":false,\"removeVillages\":true,\"removeVaults\":true,"
                + "\"mobsSpawnFarlands\":true}";
        GenerationConfig c = GenerationConfig.fromJson(json);
        check(!c.enderchestWipe(), "gen parsed enderchestWipe false");
        check(c.removeVillages(), "gen parsed removeVillages true");
        check(c.removeVaults(), "gen parsed removeVaults true");
        check(c.mobsSpawnFarlands(), "gen parsed mobsSpawnFarlands true");
        check(!c.ancientDebris(), "gen missing field keeps default");
    }

    private static FeatureModule module(String id) {
        return new FeatureModule() {
            @Override public String id() { return id; }
            @Override public String displayName() { return id; }
            @Override public FeatureStatus status() { return FeatureStatus.NOT_IMPLEMENTED; }
            @Override public String summary() { return "summary"; }
        };
    }

    private static void check(boolean condition, String name) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static void expectThrows(Class<? extends Throwable> type, Runnable action, String name) {
        try {
            action.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                passed++;
                return;
            }
            failed++;
            System.out.println("FAIL: " + name + " (wrong exception " + t.getClass().getSimpleName() + ")");
            return;
        }
        failed++;
        System.out.println("FAIL: " + name + " (no exception thrown)");
    }
}
