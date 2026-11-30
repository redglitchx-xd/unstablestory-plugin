package com.redglitchx.unstable.feature.vexbot;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * A named VexBot kit: a slot→item map for the player inventory plus an ender-chest map.
 * Pure data (no Bukkit imports).
 *
 * <p>Slot numbering matches the Bukkit player inventory: 0–8 hotbar, 9–35 main, 36 boots,
 * 37 leggings, 38 chestplate, 39 helmet, 40 offhand. Ender slots are 0–26.</p>
 */
public final class Kit {

    public static final int MIN_SLOT = 0;
    public static final int MAX_SLOT = 40;
    public static final int MAX_ENDER_SLOT = 26;

    private final String name;
    private final Map<Integer, KitItem> slots;
    private final Map<Integer, KitItem> ender;

    public Kit(String name, Map<Integer, KitItem> slots, Map<Integer, KitItem> ender) {
        this.name = Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("kit name must not be blank");
        }
        this.slots = validated(slots, MAX_SLOT, "slot");
        this.ender = validated(ender, MAX_ENDER_SLOT, "ender slot");
    }

    private static Map<Integer, KitItem> validated(Map<Integer, KitItem> map, int max, String label) {
        Map<Integer, KitItem> copy = new TreeMap<>();
        if (map != null) {
            for (Map.Entry<Integer, KitItem> e : map.entrySet()) {
                int slot = e.getKey();
                if (slot < MIN_SLOT || slot > max) {
                    throw new IllegalArgumentException(label + " out of range 0.." + max + ": " + slot);
                }
                copy.put(slot, Objects.requireNonNull(e.getValue(), label + " item"));
            }
        }
        return Collections.unmodifiableMap(copy);
    }

    public String name() {
        return name;
    }

    /** Immutable slot→item map (ascending slot order). Never null. */
    public Map<Integer, KitItem> slots() {
        return slots;
    }

    /** Immutable ender-chest slot→item map. Never null. */
    public Map<Integer, KitItem> ender() {
        return ender;
    }

    public boolean isEmpty() {
        return slots.isEmpty() && ender.isEmpty();
    }

    /** Number of populated inventory slots (excluding ender chest). */
    public int itemCount() {
        return slots.size();
    }
}
