package com.redglitchx.unstable.feature.vexbot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KitRepositoryTest {

    @TempDir
    Path dir;

    @Test
    void loadsValidKitsAndSkipsMalformed() throws IOException {
        Files.writeString(dir.resolve("alpha.json"), "{\"0\":{\"id\":\"minecraft:stone\",\"count\":1}}");
        Files.writeString(dir.resolve("beta.json"), "{\"1\":{\"id\":\"minecraft:dirt\",\"count\":2}}");
        Files.writeString(dir.resolve("bad.json"), "{invalid");
        Files.writeString(dir.resolve("ignored.txt"), "not a kit");

        KitRepository repo = new KitRepository();
        int loaded = repo.loadDirectory(dir);

        assertEquals(2, loaded);
        assertEquals(2, repo.size());
        assertTrue(repo.byName("ALPHA").isPresent(), "case-insensitive lookup");
        assertEquals(List.of("alpha", "beta"), repo.names());
        assertEquals(1, repo.errors().size(), "one malformed file recorded");
    }

    @Test
    void missingDirectoryReturnsZero() throws IOException {
        KitRepository repo = new KitRepository();
        assertEquals(0, repo.loadDirectory(dir.resolve("does-not-exist")));
        assertTrue(repo.isEmpty());
    }

    @Test
    void addAndLookup() {
        KitRepository repo = new KitRepository();
        repo.add(new Kit("gamma", java.util.Map.of(0, new KitItem("minecraft:stone", 1, null, null, null, null)), java.util.Map.of()));
        assertTrue(repo.byName("gamma").isPresent());
        assertEquals(1, repo.size());
    }

    @Test
    void clearRemovesKitsAndErrors() throws IOException {
        Files.writeString(dir.resolve("alpha.json"), "{\"0\":{\"id\":\"minecraft:stone\",\"count\":1}}");
        Files.writeString(dir.resolve("bad.json"), "{invalid");
        KitRepository repo = new KitRepository();
        repo.loadDirectory(dir);
        assertEquals(1, repo.size());
        assertEquals(1, repo.errors().size());
        repo.clear();
        assertTrue(repo.isEmpty());
        assertTrue(repo.errors().isEmpty());
    }
}
