# Porting Status

Source of truth for what is implemented. **No mod gameplay is ported yet.** Placeholder behaviour
is never listed as completed.

Legend: **Implemented** · **Partial** · **Untested** · **Blocked** · **Not implemented**

## Implemented — milestone 1 (skeleton / infrastructure)

| Item | Status | Notes |
|------|--------|-------|
| Maven project, JDK 21, Spigot API 1.21.x target | Implemented | `pom.xml`; exact patch configurable via `spigot.api.version` |
| `/unstable` command (`status`, `help`, `reload`) + tab completion | Implemented | `UnstableCommand` |
| Vanilla inventory status menu (no resource pack) | Implemented | `Menu`, `MenuManager`, `MainMenu`, `FeatureIcons` |
| Honest feature-status registry | Implemented | `FeatureRegistry`, `FeatureStatus`, `FeatureModule` |
| GitHub Actions CI (build + test on JDK 21) | Implemented | `.github/workflows/ci.yml` (runs on GitHub; not yet observed green) |
| JUnit 5 unit tests for pure-logic core | Implemented | `src/test/java` (run by Maven Surefire in CI) |
| Offline smoke test + offline build script | Implemented | `tools/LocalSmokeTest.java`, `tools/local-build.sh` — **29/29 passed locally** |

## Blocked — awaiting the original modpack archive

The modpack archive was **not provided**, so gameplay cannot be inventoried or ported faithfully.

| Feature | Status | Blocker |
|---------|--------|---------|
| VexBot kit/data handling | Blocked | Modpack not provided; kit/data format unknown |
| UnstableStory progression | Blocked | Modpack not provided; progression/quest data unknown |
| Orbital+ mechanics | Blocked | Modpack not provided **and** ARR permission review pending |
| Unstable Generation | Blocked | Modpack not provided; needs safe disposable test-world design + backups |

## Untested

| Item | Why untested |
|------|--------------|
| Loading on a live Spigot/Paper 1.21.x server | No server jar/runtime available in this sandbox |
| Full Maven build (`mvn clean verify`) | Maven Central / SpigotMC unreachable here; CI performs it |
| Runtime behaviour across 1.21.x patches | Requires a live server; not yet verified |

## Not implemented / out of scope (by design)

| Item | Notes |
|------|-------|
| Voice transport | Use the **official Simple Voice Chat Spigot plugin**; players need its client mod |
| "26.3" target | Not a recognised Minecraft Java/Spigot version; needs clarification |
| Resource pack | Not needed; GUI uses vanilla items/icons only |

## Testing log

- **2026-11-30** — Offline build (ECJ 3.36, `--release 21`, Spigot API 1.20.2 jar): all main sources
  compiled; smoke test **29 passed / 0 failed**; plugin jar packaged and verified to contain
  `plugin.yml`, `config.yml`, and classes (no test classes). Live-server and full-Maven tests pending.
