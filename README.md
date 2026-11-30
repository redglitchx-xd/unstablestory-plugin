# UnstableStory Port (Spigot)

A **staged, clean-room Spigot reimplementation** of features from the UnstableStory modpack:
**UnstableStory**, **Orbital+**, **VexBot**, and **Unstable Generation**.

> **Status: Milestone 1 (build/CI/tests + skeleton).** No mod gameplay has been ported yet.
> This README and [PORTING_STATUS.md](PORTING_STATUS.md) are the source of truth for what is and
> is not implemented. Placeholder behaviour is never described as completed.

---

## Important caveats (read first)

1. **The original modpack archive was not provided.** The task asked to inspect an attached
   modpack, but no archive is present in this repository/workspace. A feature/data inventory and
   faithful gameplay port are therefore **blocked** until the archive is supplied. See
   [docs/FEATURE_INVENTORY.md](docs/FEATURE_INVENTORY.md).
2. **All-Rights-Reserved (ARR).** UnstableStory and Orbital+ metadata indicate ARR. This project
   does **not** copy or redistribute their bytecode, code, or assets. Implementations are
   clean-room, made from documented behaviour only. Supplied assets are used only when their
   rights allow it.
3. **Repository visibility.** The GitHub repo `redglitchx-xd/unstablestory-plugin` is currently
   **public**. The project owner asked to keep it private; visibility should be confirmed/changed
   before publishing further work.
4. **Version targets.** The plugin targets Minecraft **1.21.x** (Spigot API). The requested
   "26.3" is not a recognised Minecraft Java/Spigot version and needs clarification; it is not
   targeted here.

## What milestone 1 includes

- Maven project (`pom.xml`) targeting **Spigot API 1.21.x** and **JDK 21**.
- A working **`/unstable`** command (`status`, `help`, `reload`) with tab completion.
- **Vanilla inventory menus** using only vanilla item icons — **no resource pack required**.
- An honest **feature-status registry** and GUI: each feature shows its real status and clicking a
  non-implemented feature explains that it is not playable (no fake behaviour).
- **GitHub Actions CI** (`.github/workflows/ci.yml`) that builds and runs tests on JDK 21.
- **JUnit 5** unit tests for the pure-logic core, plus a **zero-dependency offline smoke test**.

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
  target **1.21.x**. The skeleton uses only stable Bukkit API present in both.)
- **Ran** the offline smoke test: **29 assertions passed, 0 failed**.
- **Packaged** a loadable plugin jar containing `plugin.yml`, `config.yml`, and compiled classes.
- **Not yet tested:** loading on a live Spigot/Paper server, and the full Maven build (both require
  network/server access unavailable in this sandbox). CI performs the authoritative Maven build.

## Roadmap (small, honest milestones)

1. **Build/CI/tests + skeleton** — done (this milestone).
2. **VexBot kit/data handling** — blocked on the modpack archive.
3. **Story progression** — blocked on the modpack archive.
4. **Orbital+ mechanics** — blocked on the modpack + ARR review.
5. **Unstable Generation** — safe, disposable test-world implementation with mandatory backups.

See [PORTING_STATUS.md](PORTING_STATUS.md) for the detailed implemented/partial/blocked/untested list.

## Simple Voice Chat

Voice chat is **optional**. The intended approach is to rely on the **official Simple Voice Chat
Spigot plugin** rather than reimplementing voice transport. Players must still have the Simple Voice
Chat **client mod** installed to use voice. This plugin does not implement voice transport.
