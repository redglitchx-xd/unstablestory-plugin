package com.redglitchx.unstable.feature.story;

/**
 * One stage of the story: a title, narrative text, and an objective. Pure data.
 *
 * <p>The text here is original clean-room writing for the Spigot port. The original UnstableStory
 * mod is All-Rights-Reserved; its exact narrative/assets are not copied.</p>
 */
public record StoryStage(String id, String title, String text, String objective) {
}
