package com.redglitchx.unstable.feature.vexbot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KitParserTest {

    @Test
    void parsesBasicKitWithArmorAndEnder() {
        String json = "{\"0\":{\"id\":\"minecraft:iron_sword\",\"count\":1},"
                + "\"36\":{\"id\":\"minecraft:iron_boots\",\"count\":1},"
                + "\"40\":{\"id\":\"minecraft:shield\",\"count\":1},"
                + "\"ender\":{}}";
        Kit kit = KitParser.parse("ali", json);
        assertEquals("ali", kit.name());
        assertEquals(3, kit.itemCount());
        assertEquals("minecraft:iron_sword", kit.slots().get(0).id());
        assertEquals("minecraft:iron_boots", kit.slots().get(36).id());
        assertEquals("minecraft:shield", kit.slots().get(40).id());
        assertTrue(kit.ender().isEmpty());
    }

    @Test
    void parsesComponentsAndIgnoresNbt() {
        String json = "{\"0\":{\"id\":\"minecraft:netherite_sword\",\"count\":1,\"components\":{"
                + "\"minecraft:enchantments\":{\"minecraft:sharpness\":5,\"minecraft:mending\":1},"
                + "\"minecraft:repair_cost\":7,\"minecraft:damage\":10,\"minecraft:custom_name\":\"Excalibur\"},"
                + "\"vexbot:nbt\":\"CgAA\"}}";
        KitItem item = KitParser.parse("t", json).slots().get(0);
        assertEquals(5, item.enchantments().get("minecraft:sharpness"));
        assertEquals(1, item.enchantments().get("minecraft:mending"));
        assertEquals(7, item.repairCost());
        assertEquals(10, item.damage());
        assertEquals("Excalibur", item.customName());
    }

    @Test
    void parsesEnderContents() {
        String json = "{\"0\":{\"id\":\"minecraft:stone\",\"count\":1},"
                + "\"ender\":{\"5\":{\"id\":\"minecraft:totem_of_undying\",\"count\":1}}}";
        Kit kit = KitParser.parse("t", json);
        assertEquals(1, kit.ender().size());
        assertEquals("minecraft:totem_of_undying", kit.ender().get(5).id());
    }

    @Test
    void defaultsCountToOne() {
        KitItem item = KitParser.parse("t", "{\"0\":{\"id\":\"minecraft:stone\"}}").slots().get(0);
        assertEquals(1, item.count());
        assertNull(item.damage());
        assertTrue(item.enchantments().isEmpty());
    }

    @Test
    void rejectsInvalidJson() {
        assertThrows(KitParseException.class, () -> KitParser.parse("t", "{not json"));
    }

    @Test
    void rejectsNonObjectRoot() {
        assertThrows(KitParseException.class, () -> KitParser.parse("t", "[]"));
    }

    @Test
    void rejectsMissingId() {
        assertThrows(KitParseException.class, () -> KitParser.parse("t", "{\"0\":{\"count\":1}}"));
    }

    @Test
    void rejectsNonNumericSlot() {
        assertThrows(KitParseException.class,
                () -> KitParser.parse("t", "{\"abc\":{\"id\":\"minecraft:stone\"}}"));
    }

    @Test
    void rejectsOutOfRangeSlot() {
        assertThrows(KitParseException.class,
                () -> KitParser.parse("t", "{\"41\":{\"id\":\"minecraft:stone\"}}"));
    }

    @Test
    void rejectsZeroCount() {
        assertThrows(KitParseException.class,
                () -> KitParser.parse("t", "{\"0\":{\"id\":\"minecraft:stone\",\"count\":0}}"));
    }
}
