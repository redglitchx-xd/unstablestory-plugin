# Feature & Data Inventory — UNSTABLESTORYFULLPACK.zip

Inspected from the original archive supplied via Google Drive. The original is preserved
read-only and is **never committed** (it contains ARR content). Extracted data stays git-ignored.

## Archive record

| Field | Value |
|-------|-------|
| Filename | `UNSTABLESTORYFULLPACK.zip` |
| Size | 97,998,853 bytes (~93.5 MB) |
| SHA-256 | `d88f137a036826f5715b589554835bdfd1c0f09a2ee10bf00b9a2e77ef02dfd6` |
| Loader / MC version | **Fabric, Minecraft 1.21.11** |
| Entries | 838 |

## Mods (22) and licences

| Mod | Version | Licence | Port approach |
|-----|---------|---------|---------------|
| **VexBot** (`vexbot`) | 3.2.0+mc1.21.11 | **MIT** | Faithful reimplementation OK (attribution) |
| **Unstable Generation** (`unstablegeneration`) | 1.0.7 | **CC0-1.0** | Free to reimplement/use |
| **UnstableStory** (`unstablefarlands`) | 1.0.38 | **All-Rights-Reserved** | Clean-room from behaviour only |
| **Orbital+** (`orbital`, jar `o+`) | fabric-1.4-mc1.21.11 | **ARR** | Clean-room from behaviour only |
| Simple Voice Chat (`voicechat`) | 2.6.22 | — | Use official Spigot plugin; client mod required |
| fabric-api, placeholder-api, ukulib, ukus-armor-hud | — | — | Support libs |
| sodium, lithium, ferritecore, immediatelyfast, entityculling, dynamic-fps, alternate-current, Clumps, MouseTweaks, appleskin, shulkerboxtooltip, modmenu | — | — | Client perf/QoL; not ported |

> ARR applies to **UnstableStory** and **Orbital+** only. VexBot (MIT) and Unstable Generation (CC0)
> are permissive, so close parity is permissible for those.

## VexBot (priority 1 — kit/data handling)

Data-driven PvP bot mod. Data files (all JSON unless noted):

- **`vexbot_kits/*.json`** — **710 kit files**, one per named loadout (e.g. `ali.json`, `4Blaze.json`).
  Format: object keyed by **slot number** (`"0"`–`"40"`) → item, plus an `"ender"` map (ender chest).
  - Slot map matches the Bukkit player inventory: `0–8` hotbar, `9–35` main, `36` boots,
    `37` leggings, `38` chestplate, `39` helmet, `40` offhand.
  - Item: `{ "id": "minecraft:<item>", "count": N, "components": { ... }, "vexbot:nbt": "<base64>" }`.
    `vexbot:nbt` is a redundant base64 NBT blob; the structured `components` are authoritative.
  - Observed `components`: `minecraft:enchantments` (map ench→level), `minecraft:repair_cost`,
    `minecraft:damage`, `minecraft:custom_name`, `minecraft:potion_contents`, `minecraft:trim`,
    `minecraft:banner_patterns`, `minecraft:base_color`.
- **`vexbot_settings.json`** — global combat AI: `equipArmor`, `usePotions`, `revengeMode`,
  `retreat`, `useCobwebs`, `bunnyHopMode`, `autoTarget`, `targetPlayers/Bots/Mobs`, `difficulty`
  (e.g. `PERFECT`) with `difficultyParams` (missChance, accuracy, reaction ticks, shield reaction,
  strafe, crit, anchor/stun/crystal/cart timings, elytra/crystal levels…) and `techniques`
  (maceSwap, windchargeMace, spearDash, dashChain, pearlCatch, wcReset, …).
- **`vexbot_voicelines.json`** — voice-line chance/cooldown/per-moment overrides; clips are user
  audio in `vexbot_voicelines/` (moments: spawn, fight, kill, death, totem_pop, heal).
- **`vexbot_namepools/`**, **`vexbot_teamskins/`**, **`vexbot_paths.json`** (empty `{}`),
  `config/vexbot-blocked.json` (`players: []`), `config/vexbot_nameids.json`,
  `config/vexbot_noaccount.json`, `config/vexbot-extensions.txt`, `config/vexbot-install-id.txt`.

**Port plan:** milestone 2 implements kit **data handling** (parse/validate/load/list/apply kits).
Bot spawning + combat AI + techniques + voice lines are later milestones (large surface).

## UnstableStory / `unstablefarlands` (priority 2 — ARR, clean-room)

`config/unstablefarlands.json`: `mode=STORY`, `progression=INDIVIDUAL`, `difficulty=NORMAL`,
`maxStoryBots=210`, `activeSoldiers=24`, `spawnsPerTick=1`, `nullArmyPercent=100`, `tntPerSecond=12`,
`noMobsDuringStory=true`, `missionMusic=true`, `useVexBotOrbitals=true`, `witherCannonEnabled=true`,
`storyTeleports=true`, `cinematics=true`, `giveWemmbuKitToPlayer=true`, `kitOverrides={}`,
companion recovery/teleport/stuck params, `configVersion=7`. Also `config/unstablestory_kits.properties`
(kit installer marker) and `config/unstablefarlands/skins/*.json` (bot/player skins) + `music/`.
Behaviour: a story mode that spawns VexBot soldiers, runs missions/cinematics/teleports. Clean-room only.

## Orbital+ / `orbital` (priority 3 — ARR, clean-room)

Jar `o+-fabric-1.4-mc1.21.11.jar`. No dedicated config file found in `config/` (uses defaults).
Referenced by UnstableStory via `useVexBotOrbitals`. Mechanics must be documented from behaviour
before any clean-room implementation. **Blocked** pending behaviour documentation + rights review.

## Unstable Generation / `unstablegeneration` (priority 4 — CC0)

`config/unstable-generation.json`: `enderchestWipe`, `mobsSpawnFarlands`, `ancientDebris`,
`fireworkFarlands`, `netherportalFarlands`, `removeVillages`, `removeOminousVaults`, `removeVaults`,
`seenPlayers[]`. World-gen tweaks (farlands effects, structure removal). Must run only on disposable
test worlds with mandatory backups.

## Other config present (not target features)

`config/strike/…` (per-world `config.json`/`ps.dat`), `config/transition.json`, `config/trender.json`,
`config/voicechat/*` (Simple Voice Chat client/server settings), and client perf-mod configs.

## Rights / asset handling

- Do **not** commit the archive, mod jars, or extracted assets (skins, voice lines, resource packs).
- VexBot (MIT) / Unstable Generation (CC0): reuse permitted with attribution / freely.
- UnstableStory / Orbital+ (ARR): no code/asset copying; clean-room from documented behaviour.
