# Porting Status

Source of truth for what is implemented. Placeholder behaviour is never listed as completed.
The original pack is **Fabric / Minecraft 1.21.11**; this Spigot port targets **1.21.x**.

**Milestone 3 consolidates all four gameplay mods into ONE plugin** (`UnstableStory`), each with
commands and a vanilla GUI. The FPS-booster / performance / QoL mods are deliberately **out of scope**.

Legend: **Implemented** · **Partial** · **Untested** · **Blocked** · **Not implemented**

## Implemented — infrastructure (milestone 1)

| Item | Status | Notes |
|------|--------|-------|
| Maven project, JDK 21, Spigot API 1.21.x target | Implemented | `pom.xml`; patch configurable via `spigot.api.version` |
| `/unstable` hub command (status/help/reload/vexbot) + tab completion | Implemented | `UnstableCommand` |
| Vanilla inventory menus (no resource pack) | Implemented | `Menu`, `MenuManager`, `MainMenu`, `ActionMenu`, `FeatureMenus`, `KitBrowserMenu` |
| Honest feature-status registry | Implemented | `FeatureRegistry`, `FeatureStatus`, `FeatureModule` |
| GitHub Actions CI (build + test on JDK 21) | Implemented | `.github/workflows/ci.yml` (runs on GitHub) |
| JUnit 5 tests + zero-dependency offline smoke test | Implemented | smoke test **76/76 passed locally** |

## The four gameplay features (milestone 3) — all PARTIAL, none 1:1

### VexBot (MIT) — `/vexbot`
| Item | Status | Notes |
|------|--------|-------|
| Kit JSON parser/validator/loader/apply | Implemented | `KitParser`, `Kit`, `KitItem`, `KitRepository`, `KitApplier`; validated vs all 666 kits |
| Kit browser GUI | Implemented | `KitBrowserMenu` (45/page) |
| Settings (typed view of pack `global` block) | Implemented | `VexBotSettings`; advanced techniques parsed but **not simulated** |
| Basic combat bots (spawn/list/clear/remove) | **Partial** | `BotManager`: zombie-based named bots, kit equip, nearest-player targeting |
| `spawn/give/kits/list/clear/remove/settings/difficulty/reload` | Implemented | `VexBotCommand` |
| `team/ffa/null/portal/orbital/skin/name` | **Not implemented** | Present as stubs that report "not implemented yet" |
| Player-skin NPCs, advanced PvP techniques, voice lines | **Not implemented** | Need client support / NPC library; bots are mob-based approximations |

### UnstableStory (ARR) — `/flstory`
| Item | Status | Notes |
|------|--------|-------|
| Text-story progression engine | Implemented | `StoryEngine`, `StoryStage` (pure logic, unit-tested) |
| Original 6-stage clean-room arc | Implemented | `StoryData` — **original writing, NOT the ARR mod's text** |
| Story combat waves | **Partial** | `StoryService` spawns bots via `BotManager` on combat stages |
| Story builds/structures | **Partial** | `StoryStructures`: original rally beacon + breach frame, placed **air-only** (non-destructive), removed on stop |
| `start/next/skip/status/stop` + GUI | Implemented | `StoryCommand`, `FeatureMenus.story` |
| 1:1 reproduction of the ARR story/builds | **Not possible** | ARR — clean-room only; no bytecode/asset copying |

### Orbital+ (ARR) — `/orbital`
| Item | Status | Notes |
|------|--------|-------|
| Clean-room orbital strike | **Partial** | `OrbitalService`: 10 s cooldown, warning, then lightning + 8.0 damage + knockback |
| `strike <player> / status` + GUI | Implemented | `OrbitalCommand`, `FeatureMenus.orbital` |
| 1:1 reproduction of Orbital+ mechanics | **Not possible** | ARR — original approximation, not a copy |

### Unstable Generation (CC0) — `/unstablegeneration`
| Item | Status | Notes |
|------|--------|-------|
| Typed config | Implemented | `GenerationConfig` |
| Disposable test worlds + entity/structure removal + ender-chest wipe | **Partial** | `GenerationService`; **only acts on `unstable_test_` worlds, never live worlds** |
| `testworld/config/reload/status` + GUI | Implemented | `GenerationCommand`, `FeatureMenus.generation` |
| Full world-gen parity (farlands terrain, debris, portals) | **Not implemented** | Post-generation tweaks only, not vanilla world-gen replacement |

## Parity / honesty statement

**This is NOT a 1:1 reproduction.** It is a functional all-in-one plugin that uses the original
command names (`/vexbot`, `/flstory`, `/unstablegeneration`) and a vanilla menu structure, but:
- VexBot bots are mob-based approximations, not the mod's player-skin NPCs with advanced PvP.
- The Story arc and builds are **original clean-room designs** (the ARR mod's text/builds are not copied).
- Orbital+ is an original approximation (ARR).
- Generation is safe test-world tweaks, not full world-gen parity.

The **J keybind cannot be implemented server-side** (it requires a client mod). A resource pack is
**not required** — all GUIs use vanilla item icons.

## Untested

| Item | Why untested |
|------|--------------|
| Loading on a live Spigot/Paper 1.21.x server | No server jar/runtime in this sandbox |
| In-game bot combat, story waves/builds, orbital strikes, generation tweaks | Require a live server |
| Full Maven build (`mvn clean verify`) + JUnit suite | Maven Central / SpigotMC unreachable here; CI performs it |

## Not implemented / out of scope (by design)

| Item | Notes |
|------|-------|
| FPS-booster / performance / QoL mods | Explicitly excluded by the user |
| Voice transport | Use the **official Simple Voice Chat Spigot plugin**; players need its client mod |
| Client keybinds (e.g. J) | Impossible server-side; needs a client mod |
| "26.3" target | Not a recognised Minecraft Java/Spigot version; needs clarification |
| Resource pack | Not needed; GUI uses vanilla items/icons only |

## Licensing (from pack metadata)

- **VexBot = MIT**, **Unstable Generation = CC0-1.0** → faithful reimplementation permitted.
- **UnstableStory = All-Rights-Reserved**, **Orbital+ = ARR** → clean-room from behaviour only;
  no bytecode/asset copying. The original archive and extracted assets are git-ignored, never committed.

## Testing log

- **2026-11-30 (M1)** — Offline build (ECJ 3.36, `--release 21`, Spigot API 1.20.2 jar): compiled;
  smoke test 29/29; jar packaged.
- **2026-11-30 (M2)** — VexBot kit/data handling: smoke test **38/38**; parser validated against
  **all 666 real kits (0 errors)**; jar packaged. CI green (35 JUnit tests).
- **2026-11-30 (M3)** — All-in-one plugin: VexBot bots/settings, Story (text + waves + builds),
  Orbital strike, Generation test-world tweaks; 5 commands + GUIs wired. Offline build clean
  (0 warnings); smoke test **76/76**; jar packaged (74,035 B). Added JUnit tests for StoryEngine,
  VexBotSettings, GenerationConfig, KitRepository.clear. Live-server and full-Maven/JUnit tests
  pending (CI).

> Note: local compilation uses the newest reachable API (1.20.2); the pom/CI target 1.21.x. The code
> uses only stable Bukkit API present across 1.21.x (1.21-only materials resolved via
> `Material.matchMaterial`). "1:1" is **not** claimed.
