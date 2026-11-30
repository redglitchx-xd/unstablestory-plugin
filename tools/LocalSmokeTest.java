package com.redglitchx.unstable.tools;

import java.util.List;

import com.redglitchx.unstable.feature.FeatureModule;
import com.redglitchx.unstable.feature.FeatureRegistry;
import com.redglitchx.unstable.feature.FeatureStatus;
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
