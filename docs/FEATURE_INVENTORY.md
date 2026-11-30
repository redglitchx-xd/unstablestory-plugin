# Feature & Data Inventory — TEMPLATE (pending modpack)

> **The original modpack archive was not provided.** Complete this inventory **before** porting any
> gameplay. Do not guess mechanics from names alone.

## Process (when the archive is supplied)

1. **Preserve the original.** Keep a read-only copy of the archive and its configs; never modify the
   original. Record its filename, size, and SHA-256 here.
2. **List contents.** Enumerate mods, their versions, and licenses. Flag **ARR** mods
   (UnstableStory, Orbital+) — clean-room only, no bytecode/asset copying.
3. **Per feature, document:**
   - Config files and their keys/defaults.
   - Data files (kits, quests, progression tables, world-gen parameters) and their formats.
   - Items/blocks/entities and their vanilla-icon equivalents for the GUI.
   - Commands, permissions, and GUIs.
   - Observable behaviour (from playing/testing the mod, or documented sources) — enough to
     reimplement without reading the mod's code.
4. **Rights.** Record whether supplied assets may be used. Default to **no** unless explicitly allowed.

## Target features

### VexBot (priority 1 — kit/data handling)
- [ ] Kit/data file format and location
- [ ] Kit contents, cooldowns, costs
- [ ] Commands / GUI
- [ ] Licence / asset rights

### UnstableStory (priority 2 — progression)
- [ ] Progression/quest data model
- [ ] Stages, triggers, rewards
- [ ] Persistence format
- [ ] Licence / asset rights (ARR)

### Orbital+ (priority 3 — mechanics)
- [ ] Core mechanics (documented behaviour)
- [ ] Data/config
- [ ] Licence / asset rights (ARR — confirm permission)

### Unstable Generation (priority 4 — safe test world)
- [ ] Generation parameters and features
- [ ] How to run only against disposable test worlds
- [ ] Backup/restore procedure
- [ ] Licence / asset rights

## Archive record

| Field | Value |
|-------|-------|
| Filename | _not provided_ |
| SHA-256 | _not provided_ |
| Mods present | _pending_ |
| ARR mods | UnstableStory, Orbital+ (per task description) |
