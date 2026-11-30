package com.redglitchx.unstable.feature.story;

import java.util.List;

/**
 * Original clean-room story arc for the Spigot port, inspired by the pack's "Unstable" theme
 * (a null-army invasion, companions, and missions). This is NOT the ARR mod's narrative text.
 * The original UnstableStory mod is All-Rights-Reserved and its exact story/assets are not copied.
 */
public final class StoryData {

    private StoryData() {
    }

    public static List<StoryStage> defaultArc() {
        return List.of(
                new StoryStage("awakening", "Awakening",
                        "You wake on the edge of the Farlands. The sky flickers. Something is wrong with the world.",
                        "Survive and reach the rally point."),
                new StoryStage("first_contact", "First Contact",
                        "A lone companion finds you. 'The Null Army is coming,' they warn. 'We hold the line here.'",
                        "Stand with your companion against the first wave."),
                new StoryStage("the_line", "Hold the Line",
                        "Soldiers of the Null pour through the breach. Your companions fight beside you.",
                        "Defeat the attacking soldiers."),
                new StoryStage("the_commander", "The Commander",
                        "A commander leads the assault. Cut the head from the snake and the army falters.",
                        "Defeat the Null commander."),
                new StoryStage("the_breach", "Seal the Breach",
                        "The portal that feeds the army still hums with energy. It must be closed.",
                        "Reach the breach and seal it."),
                new StoryStage("aftermath", "Aftermath",
                        "The land is quiet again. The Farlands settle. For now, the world is stable.",
                        "Story complete. well fought.")
        );
    }

    public static StoryEngine newEngine() {
        return new StoryEngine(defaultArc());
    }
}
