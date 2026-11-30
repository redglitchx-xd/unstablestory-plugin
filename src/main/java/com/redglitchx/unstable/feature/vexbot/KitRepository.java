package com.redglitchx.unstable.feature.vexbot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Holds loaded VexBot kits by name (case-insensitive). Pure logic, unit-testable off-server.
 * {@link #loadDirectory(Path)} is lenient: a malformed kit file is skipped, not fatal, so one bad
 * file among hundreds does not abort loading. Skipped files are recorded in {@link #errors()}.
 */
public final class KitRepository {

    private final Map<String, Kit> kits = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final List<String> errors = new ArrayList<>();

    /**
     * Load every {@code *.json} kit in a directory. Returns the number successfully loaded.
     * Malformed files are skipped and recorded in {@link #errors()}.
     */
    public int loadDirectory(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        List<Path> files;
        try (Stream<Path> stream = Files.list(dir)) {
            // Kit files are "<name>.json"; "<name>.icon.json" files are kit display icons, not kits.
            files = stream.filter(p -> {
                String fileName = p.getFileName().toString();
                return fileName.endsWith(".json") && !fileName.endsWith(".icon.json");
            }).sorted().toList();
        }
        int loaded = 0;
        for (Path file : files) {
            String name = file.getFileName().toString().replaceFirst("\\.json$", "");
            try {
                Kit kit = KitParser.parse(name, Files.readString(file));
                kits.put(name, kit);
                loaded++;
            } catch (KitParseException | IOException e) {
                errors.add(name + ": " + e.getMessage());
            }
        }
        return loaded;
    }

    public void add(Kit kit) {
        kits.put(kit.name(), kit);
    }

    /** Clear all loaded kits and recorded errors (used before a reload). */
    public void clear() {
        kits.clear();
        errors.clear();
    }

    public Optional<Kit> byName(String name) {
        return Optional.ofNullable(kits.get(name));
    }

    /** Sorted kit names. */
    public List<String> names() {
        return List.copyOf(kits.keySet());
    }

    public int size() {
        return kits.size();
    }

    public boolean isEmpty() {
        return kits.isEmpty();
    }

    /** Messages for files that failed to load. */
    public List<String> errors() {
        return List.copyOf(errors);
    }
}
