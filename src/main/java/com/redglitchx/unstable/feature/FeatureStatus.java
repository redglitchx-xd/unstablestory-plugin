package com.redglitchx.unstable.feature;

/**
 * Honest lifecycle status of a ported feature. This is deliberately explicit so the GUI and
 * documentation never describe placeholder behaviour as completed.
 *
 * <p>This enum is pure Java (no Bukkit imports) so it can be unit-tested off-server.</p>
 */
public enum FeatureStatus {
    IMPLEMENTED("Implemented", "§a"),
    PARTIAL("Partial", "§e"),
    UNTESTED("Untested", "§6"),
    BLOCKED("Blocked", "§c"),
    NOT_IMPLEMENTED("Not implemented", "§7");

    private final String label;
    private final String legacyColor;

    FeatureStatus(String label, String legacyColor) {
        this.label = label;
        this.legacyColor = legacyColor;
    }

    /** Human-readable label, e.g. "Not implemented". */
    public String label() {
        return label;
    }

    /** Legacy section-sign colour code used in chat/GUI lore. */
    public String legacyColor() {
        return legacyColor;
    }

    /** Coloured label for chat/lore, e.g. "§7Not implemented". */
    public String coloredLabel() {
        return legacyColor + label;
    }

    /** Whether the feature is safe to expose as usable gameplay. */
    public boolean isUsable() {
        return this == IMPLEMENTED || this == PARTIAL;
    }
}
