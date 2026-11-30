package com.redglitchx.unstable.feature.story;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StoryEngineTest {

    @Test
    void defaultArcHasSixStages() {
        StoryEngine engine = StoryData.newEngine();
        assertEquals(6, engine.stageCount());
        assertEquals("awakening", engine.stages().get(0).id());
        assertEquals("aftermath", engine.stages().get(5).id());
    }

    @Test
    void progressionFromStartToComplete() {
        StoryEngine engine = StoryData.newEngine();
        assertFalse(engine.hasStarted("p"));
        assertEquals(-1, engine.currentIndex("p"));
        assertTrue(engine.current("p").isEmpty());

        engine.start("p");
        assertTrue(engine.isActive("p"));
        assertEquals(0, engine.currentIndex("p"));
        assertEquals("awakening", engine.current("p").orElseThrow().id());

        assertTrue(engine.advance("p"));
        assertEquals(1, engine.currentIndex("p"));

        for (int i = 0; i < 10; i++) {
            engine.advance("p");
        }
        assertTrue(engine.isComplete("p"));
        assertFalse(engine.isActive("p"));
        assertTrue(engine.current("p").isEmpty());
    }

    @Test
    void resetClearsProgress() {
        StoryEngine engine = StoryData.newEngine();
        engine.start("p");
        engine.advance("p");
        engine.reset("p");
        assertFalse(engine.hasStarted("p"));
        assertEquals(-1, engine.currentIndex("p"));
    }

    @Test
    void advanceWithoutStartReturnsFalse() {
        StoryEngine engine = StoryData.newEngine();
        assertFalse(engine.advance("nobody"));
    }

    @Test
    void perPlayerProgressIsIndependent() {
        StoryEngine engine = StoryData.newEngine();
        engine.start("a");
        engine.start("b");
        engine.advance("a");
        assertEquals(1, engine.currentIndex("a"));
        assertEquals(0, engine.currentIndex("b"));
    }

    @Test
    void skipBehavesLikeAdvance() {
        StoryEngine engine = StoryData.newEngine();
        engine.start("p");
        assertTrue(engine.skip("p"));
        assertEquals(1, engine.currentIndex("p"));
    }
}
