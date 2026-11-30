# UnstableStory Port (Spigot)

A **staged, clean-room Spigot reimplementation** of features from the UnstableStory modpack:
**UnstableStory**, **Orbital+**, **VexBot**, and **Unstable Generation**.

> **Status: Milestone 2 (VexBot kit/data handling).** Infrastructure + a working `/unstable` command
> and vanilla menus are in place, and VexBot **kit/data handling** is implemented and validated against
> all 666 real kits from the pack. Bot AI, Story, Orbital+ and Generation are **not** ported yet.
> This README and [PORTING_STATUS.md](PORTING_STATUS.md) are the source of truth. Placeholder behaviour
> is never described as completed, and "1:1" is not claimed until each feature is implemented and tested.

---

## Important caveats (read first)

1. **Modpack inspected.** `UNSTABLESTORYFULLPACK.zip` (Fabric, **Minecraft 1.21.11**) was supplied via
   Google Drive and inspected. The feature/data inventory is in
   [docs/FEATURE_INVENTORY.md](docs/FEATURE_INVENTORY.md). The original archive and extracted assets
   are git-ignored and **never committed**.
2. **Licensing.** From the pack metadata: **VexBot = MIT** and **Unstable Generation = CC0** (faithful
   reimplementation permitted), while **UnstableStory and Orbital+ = All-Rights-Reserved**. This project
   does **not** copy or redistribute ARR bytecode/code/assets; those are clean-room from documented
   behaviour only.
3. **Repository visibility.** The GitHub repo `redglitchx-xd/unstablestory-plugin` is currently
   **public**. The project owner asked to keep it private; visibility should be confirmed/changed
   before publishing further work.
4. **Version targets.** The plugin targets Minecraft **1.21.x** (Spigot API). The requested
   "26.3" is not a recognised Minecraft Java/Spigot version and needs clarification; it is not
   targeted here.

## What is included

**Milestone 1 — infrastructure**
- Maven project (`pom.xml`) targeting **Spigot API 1.21.x** and **JDK 21**.
- A working **`/unstable`** command with tab completion.
- **Vanilla inventory menus** using only vanilla item icons — **no resource pack required**.
- An honest **feature-status registry** and GUI (no fake behaviour).
- **GitHub Actions CI** (`.github/workflows/ci.yml`) building and testing on JDK 21.
- **JUnit 5** unit tests plus a **zero-dependency offline smoke test**.

**Milestone 2 — VexBot kit/data handling** (VexBot is MIT)
- Parser/validator/loader for the pack's kit JSON (`KitParser`, `Kit`, `KitItem`, `KitRepository`):
  slots 0–40, item `components` (enchantments, damage, custom_name, repair_cost), and ender chest.
- Apply a kit to a player with vanilla items (`KitApplier`).
- Paginated **kit browser GUI** and `/unstable vexbot kits | kit <name> | give <name> [player]`.
- Validated against **all 666 real kits** from the pack (0 parse errors).
- Bot spawning / combat AI / techniques / voice lines are **not** implemented yet.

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
bash tools/local-build.sh
```

## What was actually tested

- **Compiled** all main sources with the Eclipse batch compiler (ECJ 3.36) at `--release 21`
  against a Spigot API jar. (In this sandbox the newest reachable API was **1.20.2**; the pom/CI
  target **1.21.x**. The code uses only stable Bukkit API present in both.)
- **Ran** the offline smoke test: **38 assertions passed, 0 failed**.
- **Validated** the kit parser against **all 666 real kit files** from the pack: **666 loaded, 0 errors**
  (24,195 items; 645 with enchantments; 24 with ender contents).
- **Packaged** a loadable plugin jar containing `plugin.yml`, `config.yml`, and compiled classes.
- **Not yet tested:** loading on a live Spigot/Paper server, in-game kit application, and the full
  Maven build (these require network/server access unavailable here). CI performs the Maven build.

## Roadmap (small, honest milestones)

1. **Build/CI/tests + skeleton** — done.
2. **VexBot kit/data handling** — done (data layer validated against all 666 kits).
3. **VexBot bot spawning + combat AI** — next; large surface (settings/techniques/voice lines).
4. **Story progression** — ARR; clean-room from documented behaviour.
5. **Orbital+ mechanics** — ARR; clean-room from documented behaviour.
6. **Unstable Generation** — CC0; safe, disposable test-world implementation with mandatory backups.

See [PORTING_STATUS.md](PORTING_STATUS.md) for the detailed implemented/partial/blocked/untested list.

## Simple Voice Chat

Voice chat is **optional**. The intended approach is to rely on the **official Simple Voice Chat
Spigot plugin** rather than reimplementing voice transport. Players must still have the Simple Voice
Chat **client mod** installed to use voice. This plugin does not implement voice transport.
