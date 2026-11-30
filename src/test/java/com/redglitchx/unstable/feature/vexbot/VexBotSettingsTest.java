package com.redglitchx.unstable.feature.vexbot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VexBotSettingsTest {

    @Test
    void defaultsMatchPackGlobal() {
        VexBotSettings s = VexBotSettings.defaults();
        assertEquals("PERFECT", s.difficulty());
        assertEquals(3.0, s.attackRange());
        assertTrue(s.targetPlayers());
        assertFalse(s.targetBots());
        assertFalse(s.targetMobs());
        assertTrue(s.revengeMode());
        assertFalse(s.retreat());
    }

    @Test
    void parsesGlobalBlock() {
        String json = "{\"global\":{\"difficulty\":\"HARD\",\"attackRange\":4.5,"
                + "\"targetPlayers\":false,\"targetBots\":true,\"revengeMode\":false,"
                + "\"playStyleChances\":{\"AGGRESSIVE\":50,\"BALANCED\":50},"
                + "\"techniques\":{\"stunSlam\":\"OPTIMAL\"},\"difficultyParams\":{\"missChance\":10}}}";
        VexBotSettings s = VexBotSettings.fromJson(json);
        assertEquals("HARD", s.difficulty());
        assertEquals(4.5, s.attackRange());
        assertFalse(s.targetPlayers());
        assertTrue(s.targetBots());
        assertFalse(s.revengeMode());
        assertEquals(50, s.playStyleChances().get("AGGRESSIVE"));
        assertTrue(s.techniques().containsKey("stunSlam"));
        assertTrue(s.difficultyParams().containsKey("missChance"));
    }

    @Test
    void acceptsBareObjectWithoutGlobalWrapper() {
        VexBotSettings s = VexBotSettings.fromJson("{\"difficulty\":\"EASY\"}");
        assertEquals("EASY", s.difficulty());
        assertEquals(3.0, s.attackRange(), "missing field keeps default");
    }

    @Test
    void settersUpdateValues() {
        VexBotSettings s = VexBotSettings.defaults();
        s.setDifficulty("NORMAL");
        s.setAttackRange(5.0);
        s.setTargetBots(true);
        s.setRetreat(true);
        assertEquals("NORMAL", s.difficulty());
        assertEquals(5.0, s.attackRange());
        assertTrue(s.targetBots());
        assertTrue(s.retreat());
    }

    @Test
    void rejectsNonObjectRoot() {
        assertThrows(IllegalArgumentException.class, () -> VexBotSettings.fromJson("[]"));
    }
}
