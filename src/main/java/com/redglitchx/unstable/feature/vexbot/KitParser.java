package com.redglitchx.unstable.feature.vexbot;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Parses the pack's VexBot kit JSON format into a {@link Kit}. Pure logic (Gson only, no Bukkit),
 * unit-testable off-server. The redundant base64 {@code vexbot:nbt} field is ignored; the structured
 * {@code components} are authoritative.
 */
public final class KitParser {

    private KitParser() {
    }

    public static Kit parse(String name, String json) {
        JsonElement rootElement;
        try {
            rootElement = JsonParser.parseString(json);
        } catch (RuntimeException e) {
            throw new KitParseException("kit '" + name + "': invalid JSON", e);
        }
        if (!rootElement.isJsonObject()) {
            throw new KitParseException("kit '" + name + "': root must be a JSON object");
        }
        JsonObject root = rootElement.getAsJsonObject();

        Map<Integer, KitItem> slots = new TreeMap<>();
        Map<Integer, KitItem> ender = new TreeMap<>();
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (key.equals("ender")) {
                if (value.isJsonObject()) {
                    parseSlots(value.getAsJsonObject(), ender, Kit.MAX_ENDER_SLOT, name);
                }
                continue;
            }
            int slot = parseSlot(key, name);
            if (slot < Kit.MIN_SLOT || slot > Kit.MAX_SLOT) {
                throw new KitParseException("kit '" + name + "': slot out of range 0.." + Kit.MAX_SLOT + ": " + slot);
            }
            slots.put(slot, parseItem(value, name, slot));
        }
        return new Kit(name, slots, ender);
    }

    private static void parseSlots(JsonObject object, Map<Integer, KitItem> target, int max, String name) {
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            int slot = parseSlot(entry.getKey(), name);
            if (slot < Kit.MIN_SLOT || slot > max) {
                throw new KitParseException("kit '" + name + "': ender slot out of range 0.." + max + ": " + slot);
            }
            target.put(slot, parseItem(entry.getValue(), name, slot));
        }
    }

    private static int parseSlot(String key, String name) {
        try {
            return Integer.parseInt(key.trim());
        } catch (NumberFormatException e) {
            throw new KitParseException("kit '" + name + "': non-numeric slot key '" + key + "'", e);
        }
    }

    private static KitItem parseItem(JsonElement element, String name, int slot) {
        if (!element.isJsonObject()) {
            throw new KitParseException("kit '" + name + "' slot " + slot + ": item must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        if (!object.has("id") || !object.get("id").isJsonPrimitive()) {
            throw new KitParseException("kit '" + name + "' slot " + slot + ": missing item id");
        }
        String id = object.get("id").getAsString();
        int count = object.has("count") ? object.get("count").getAsInt() : 1;

        Map<String, Integer> enchantments = new LinkedHashMap<>();
        Integer damage = null;
        Integer repairCost = null;
        String customName = null;

        if (object.has("components") && object.get("components").isJsonObject()) {
            JsonObject components = object.getAsJsonObject("components");
            JsonElement ench = components.get("minecraft:enchantments");
            if (ench != null && ench.isJsonObject()) {
                for (Map.Entry<String, JsonElement> e : ench.getAsJsonObject().entrySet()) {
                    enchantments.put(e.getKey(), e.getValue().getAsInt());
                }
            }
            if (components.has("minecraft:damage")) {
                damage = components.get("minecraft:damage").getAsInt();
            }
            if (components.has("minecraft:repair_cost")) {
                repairCost = components.get("minecraft:repair_cost").getAsInt();
            }
            if (components.has("minecraft:custom_name")) {
                customName = parseCustomName(components.get("minecraft:custom_name"));
            }
        }

        try {
            return new KitItem(id, count, enchantments, damage, customName, repairCost);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new KitParseException("kit '" + name + "' slot " + slot + ": " + e.getMessage(), e);
        }
    }

    private static String parseCustomName(JsonElement element) {
        if (element.isJsonPrimitive()) {
            return element.getAsString();
        }
        if (element.isJsonObject() && element.getAsJsonObject().has("text")) {
            return element.getAsJsonObject().get("text").getAsString();
        }
        return element.toString();
    }
}
