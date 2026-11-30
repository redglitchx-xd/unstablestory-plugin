# UnstableStory Port (Spigot) — all-in-one

A **staged, clean-room Spigot reimplementation** that consolidates the four gameplay mods of the
UnstableStory modpack into **one plugin**: **VexBot**, **UnstableStory**, **Orbital+**, and
**Unstable Generation**. The FPS-booster / performance / QoL mods are deliberately **not** ported.

> **Status: Milestone 3 (all-in-one).** Each feature has commands and a vanilla GUI. This is a
> functional port, **not a 1:1 reproduction** — see the honesty statement below and
> [PORTING_STATUS.md](PORTING_STATUS.md), which is the source of truth. Placeholder behaviour is never
> described as completed.

---

## Important caveats (read first)

1. **Not 1:1.** VexBot bots are mob-based approximations (not player-skin NPCs with advanced PvP).
   The Story arc and builds are **original clean-room designs**. Orbital+ is an original approximation.
   Generation is safe test-world tweaks, not full world-gen parity.
2. **Licensing.** From the pack metadata: **VexBot = MIT** and **Unstable Generation = CC0** (faithful
   reimplementation permitted), while **UnstableStory and Orbital+ = All-Rights-Reserved**. This project
   does **not** copy or redistribute ARR bytecode/code/assets; those are clean-room from documented
   behaviour only. The original archive and extracted assets are git-ignored and **never committed**.
3. **No resource pack needed.** All GUIs use vanilla item icons. A resource pack is only added if
   custom visuals genuinely require it (currently they do not).
4. **J keybind is impossible server-side** — it requires a client mod.
5. **Repository visibility.** The GitHub repo `redglitchx-xd/unstablestory-plugin` is currently
   **public**; the owner asked to keep it private. Visibility change is blocked by the current token
   (403) and needs the owner to do it in GitHub settings.
6. **Version targets.** The plugin targets Minecraft **1.21.x** (Spigot API). The requested "26.3" is
   not a recognised Minecraft Java/Spigot version and needs clarification.

## Commands & GUIs

| Command | Feature | Subcommands |
|---------|---------|-------------|
| `/unstable` | Hub | opens the feature menu; `status`, `help`, `reload`, `vexbot …` |
| `/vexbot` | VexBot (MIT) | `spawn`, `give`, `kits`, `list`, `clear`, `remove`, `settings`, `difficulty`, `reload`, `help` |
| `/flstory` | UnstableStory (ARR, clean-room) | `start`, `next`, `skip`, `status`, `stop`, `help` |
| `/orbital` | Orbital+ (ARR, clean-room) | `strike <player>`, `status`, `help` |
| `/unstablegeneration` | Unstable Generation (CC0) | `testworld <name>`, `config`, `reload`, `status`, `help` |

`/unstable` opens a hub menu; clicking a feature opens its action menu. Admin actions (spawn bots,
give kits, create test worlds, reload) require `unstable.admin` (default: op). Player-facing features
require `unstable.use` (default: true).

## What each feature does

- **VexBot** — loads the pack's kit JSON (validated against all 666 real kits), applies kits to
  players, and spawns basic combat bots (zombie-based, named, kit-equipped, nearest-player targeting).
  Advanced PvP techniques / player-skin NPCs / voice lines are **not** replicated.
- **UnstableStory** — an original 6-stage text story (`/flstory`) with combat waves and original
  story builds (a rally beacon and a breach frame) placed **non-destructively** (air-only) and removed
  when the story is stopped. The ARR mod's exact text/builds are **not** copied.
- **Orbital+** — a clean-room orbital strike: per-caller cooldown, a warning, then lightning + damage +
  knockback. An original approximation, not a copy of the ARR mod.
- **Unstable Generation** — safe, **test-world-only** tweaks: disposable `unstable_test_` worlds,
  villager/golem and vault removal on chunk load, ender-chest wipe on join. **Never modifies a live
  player world.** Full world-gen parity is not replicated.

## Building

### Normal environment (recommended)
Requires JDK 21+ and Maven, with access to Maven Central and the SpigotMC repository:
```bash
mvn clean verify
```
The plugin jar is written to `target/unstablestory-plugin-<version>.jar`.

### Restricted / offline environment
If Maven Central / SpigotMC are unreachable, use the offline build (JRE 21 + Eclipse compiler +
a local Spigot API jar). See [docs/TOOLCHAIN.md](docs/TOOLCHAIN.md):
```bash
bash tools/setup-toolchain.sh   # one-time bootstrap of the offline toolchain
bash tools/local-build.sh       # compile + smoke test + package
```

## What was actually tested

- **Compiled** all main sources with the Eclipse batch compiler (ECJ 3.36) at `--release 21`
  against a Spigot API jar, **0 warnings**. (In this sandbox the newest reachable API was **1.20.2**;
  the pom/CI target **1.21.x**. The code uses only stable Bukkit API present in both; 1.21-only
  materials are resolved via `Material.matchMaterial`.)
- **Ran** the offline smoke test: **76 assertions passed, 0 failed** (feature registry, menu layout,
  kit parsing, story engine, VexBot settings, generation config).
- **Validated** the kit parser against **all 666 real kit files** from the pack: **666 loaded, 0 errors**.
- **Packaged** a loadable plugin jar containing `plugin.yml` (5 commands), `config.yml`, and classes.
- **Not yet tested:** loading on a live Spigot/Paper server, in-game bot combat / story waves / builds /
  orbital strikes / generation tweaks, and the full Maven build + JUnit suite (CI performs these).

## Roadmap

1. **Build/CI/tests + skeleton** — done.
2. **VexBot kit/data handling** — done (validated against all 666 kits).
3. **All-in-one gameplay** — done (M3): VexBot bots/settings, Story (text + waves + builds), Orbital
   strike, Generation test-world tweaks; 5 commands + GUIs.
4. **Next** — deeper VexBot combat fidelity, more story stages/builds, live-server testing, and
   (optionally) a resource pack if custom visuals are wanted.

See [PORTING_STATUS.md](PORTING_STATUS.md) for the detailed implemented/partial/blocked/untested list.

## Simple Voice Chat

Voice chat is **optional**. The intended approach is to rely on the **official Simple Voice Chat
Spigot plugin** rather than reimplementing voice transport. Players must still have the Simple Voice
Chat **client mod** installed to use voice. This plugin does not implement voice transport.
