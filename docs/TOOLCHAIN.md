# Toolchain & Build Environments

## Normal build (recommended)

Requires **JDK 21+** and **Maven**, with network access to Maven Central and the SpigotMC repository:

```bash
mvn clean verify
```

- Spigot API version is set by the `spigot.api.version` property in `pom.xml`
  (default `1.21.1-R0.1-SNAPSHOT`). Bump to a newer verified 1.21.x patch as needed.
- Tests: JUnit 5 via Maven Surefire.
- CI (`.github/workflows/ci.yml`) runs this exact build on JDK 21 for every push/PR.

## Restricted / offline build

Some sandboxes (including the one this milestone was built in) only allow a small host allowlist
(e.g. GitHub, npm, PyPI) and block Maven Central / SpigotMC, and ship **no full JDK**. In that case
use the offline build:

```bash
bash tools/local-build.sh
```

It uses:
- a **JRE 21+** (`JAVA`),
- the **Eclipse batch compiler (ECJ)** jar (`ECJ_JAR`) — a pure-Java compiler that runs on a JRE,
- a local **Spigot/Paper API jar** (`SPIGOT_API_JAR`) for compilation.

It compiles main sources at `--release 21`, runs the zero-dependency smoke test
(`tools/LocalSmokeTest.java`), and packages a plugin jar. Override the three paths via environment
variables.

### How the toolchain was obtained in this sandbox (reference)

- **JRE 21:** `pip install jdk4py==21.0.8.2` (PyPI bundles a Temurin 21 runtime). Note: it is a
  trimmed runtime **without `javac`**, hence ECJ is used for compilation.
- **ECJ 3.36:** a vendored `org.eclipse.jdt.core.compiler.batch` jar retrieved from a public GitHub
  repository (Maven Central is blocked).
- **Spigot API:** `spigot-api-1.20.2-R0.1-SNAPSHOT-shaded.jar` from a public GitHub Maven mirror.
  **1.20.2 was the newest API reachable here**; the pom/CI target **1.21.x**. The skeleton uses only
  stable Bukkit API present in both, so it compiles unchanged against 1.21.x in CI.

> Git-committed full JDKs on GitHub were found to be either Windows builds or Git-LFS pointers
> (LFS objects are unreachable here), so they could not be used.

## Version targets

- **Minecraft 1.21.x** (Spigot API). Whether separate builds/API targets are needed per patch will be
  determined once a live server is available; the Bukkit API is largely stable within 1.21.x.
- **"26.3"** is not a recognised Minecraft Java/Spigot version and is **not** targeted; it needs
  clarification from the project owner.

## Safety

- Never run Unstable Generation against a live player world. Use disposable test worlds only, and
  back up worlds before any generation test. Test worlds/backups are git-ignored.
