package com.redglitchx.unstable.feature.vexbot;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * One item in a VexBot kit. Pure data (no Bukkit imports) so it is unit-testable off-server.
 *
 * <p>Mirrors the pack's kit item format: {@code id}, {@code count}, and structured {@code components}
 * (enchantments, damage, custom_name, repair_cost). The redundant base64 {@code vexbot:nbt} blob is
 * intentionally ignored in favour of the structured components.</p>
 */
public final class KitItem {

    private final String id;
    private final int count;
    private final Map<String, Integer> enchantments;
    private final Integer damage;
    private final String customName;
    private final Integer repairCost;

    public KitItem(String id, int count, Map<String, Integer> enchantments,
                   Integer damage, String customName, Integer repairCost) {
        this.id = Objects.requireNonNull(id, "id");
        if (id.isBlank()) {
            throw new IllegalArgumentException("item id must not be blank");
        }
        if (count < 1) {
            throw new IllegalArgumentException("item count must be >= 1, got " + count);
        }
        this.count = count;
        this.enchantments = enchantments == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(enchantments));
        this.damage = damage;
        this.customName = customName;
        this.repairCost = repairCost;
    }

    /** Namespaced item id, e.g. {@code minecraft:iron_sword}. */
    public String id() {
        return id;
    }

    public int count() {
        return count;
    }

    /** Namespaced enchantment id → level. Never null. */
    public Map<String, Integer> enchantments() {
        return enchantments;
    }

    /** Durability damage applied, or null if unspecified. */
    public Integer damage() {
        return damage;
    }

    /** Plain-text custom name, or null if unspecified. */
    public String customName() {
        return customName;
    }

    /** Anvil repair cost, or null if unspecified. */
    public Integer repairCost() {
        return repairCost;
    }
}
