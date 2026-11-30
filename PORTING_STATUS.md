# Porting Status

Source of truth for what is implemented. Placeholder behaviour is never listed as completed.
The original pack is **Fabric / Minecraft 1.21.11**; this Spigot port targets **1.21.x**.

Legend: **Implemented** · **Partial** · **Untested** · **Blocked** · **Not implemented**

## Implemented — infrastructure (milestone 1)

| Item | Status | Notes |
|------|--------|-------|
| Maven project, JDK 21, Spigot API 1.21.x target | Implemented | `pom.xml`; patch configurable via `spigot.api.version` |
| `/unstable` command (status/help/reload/vexbot) + tab completion | Implemented | `UnstableCommand` |
| Vanilla inventory menus (no resource pack) | Implemented | `Menu`, `MenuManager`, `MainMenu`, `KitBrowserMenu` |
| Honest feature-status registry | Implemented | `FeatureRegistry`, `FeatureStatus`, `FeatureModule` |
| GitHub Actions CI (build + test on JDK 21) | Implemented | `.github/workflows/ci.yml` (runs on GitHub) |
| JUnit 5 tests + zero-dependency offline smoke test | Implemented | smoke test **38/38 passed locally** |

## Partial — VexBot (milestone 2)

| Item | Status | Notes |
|------|--------|-------|
| **VexBot kit/data handling** | **Partial (data layer done)** | Parse/validate/load/list/apply the pack's kit JSON |
| — Kit JSON parser (slots 0–40, components, ender) | Implemented | `KitParser`, `Kit`, `KitItem`; ignores redundant `vexbot:nbt` |
| — Kit repository (load dir, case-insensitive lookup, skip icons/bad files) | Implemented | `KitRepository` |
| — Apply kit to player (vanilla items, enchants, damage, name, repair cost) | Implemented | `KitApplier` |
| — Kit browser GUI + `/unstable vexbot kits/kit/give` | Implemented | `KitBrowserMenu`, `UnstableCommand` |
| — Bot spawning / combat AI / techniques / voice lines | **Not implemented** | Large surface; later milestones |

**Parity check:** the parser was run against **all 666 real kit files** from the pack —
**666 loaded, 0 parse errors** (24,195 items; 645 kits with enchantments; 24 with ender contents).
The 43 `.icon.json` files are kit display icons and are correctly skipped.
Potion/trim/banner components are parsed-but-not-yet-applied (partial).

## Blocked — awaiting behaviour documentation / rights review

| Feature | Status | Blocker |
|---------|--------|---------|
| UnstableStory progression (`unstablefarlands`) | Blocked | **ARR** — clean-room only; behaviour must be documented first |
| Orbital+ mechanics (`orbital`) | Blocked | **ARR** — clean-room only; no config found, behaviour unknown |
| Unstable Generation (`unstablegeneration`) | Blocked | CC0 (permissive) but needs safe disposable test-world design + backups |

## Untested

| Item | Why untested |
|------|--------------|
| Loading on a live Spigot/Paper 1.21.x server | No server jar/runtime in this sandbox |
| Full Maven build (`mvn clean verify`) | Maven Central / SpigotMC unreachable here; CI performs it |
| Applying kits in-game (enchant/damage/name rendering) | Requires a live server |

## Not implemented / out of scope (by design)

| Item | Notes |
|------|-------|
| Voice transport | Use the **official Simple Voice Chat Spigot plugin**; players need its client mod |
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
  **all 666 real kits (0 errors)**; jar packaged. Live-server and full-Maven tests pending (CI).

> Note: local compilation uses the newest reachable API (1.20.2); the pom/CI target 1.21.x. The code
> uses only stable Bukkit API present across 1.21.x. "1:1" is **not** claimed — only the kit data layer
> is validated for parity so far.
