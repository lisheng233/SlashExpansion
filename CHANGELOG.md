**Full Changelog**: https://github.com/lisheng233/SlashExpansion/compare/1.5...2.0

## 2.1

### Added

- Optional integration with **Toxic Sword 1.3.0+** (by MCdestined): the moment any SA activates,
  nearby animals and aquatic mobs are harvested (252 player-attack damage each, radius 6 by
  default). Fully optional — without Toxic Sword the mod behaves exactly as before.
  Config: `compat.toxicSwordHarvest` (on by default), `compat.harvestRadius` (0-32).
  The API deals damage via the standard `playerAttack(player)` source, so SlashBlade
  kill counts and drops are credited to the player as usual (verified in bytecode).

### Fixed

- **Server freeze from phantom sword entities.** The summoned swords of Wan Jian Gui Zong
  (up to 256), Geng Jin Jian Jue (up to 100) and Senbonzakura are SlashBlade swords that
  perform a block ray trace *and* an entity ray trace every tick, and missed blades stick
  around for another 100 ticks. A level-256 player casting Wan Jian Gui Zong alone kept
  200+ ray-tracing entities alive, collapsing the server TPS.
  - New `phantomSwordCap` config (default 64): spawning skips blades while the live count
    is at the cap. The count survives chunk unload/reload.
  - `maxSwords` config range narrowed from 1-4096 to 1-256.
  - Senbonzakura no longer sends 2 cherry-leaf particle packets per sword per tick
    (client-side petal visuals unchanged).
- Hardening pass from code review:
  - Rift Slash: `bladeCount` config range narrowed 1-360 to 1-64, and the ring now spawns
    one blade per tick instead of all at once.
  - Qi Sha Jian Jie: new `maxTicks` config (default 400) — the domain no longer lives
    forever while the owner idles nearby without targets.
  - Thor`s Wrath: paralysis records are now cleaned up (expired entries purged every 30s,
    entries removed when the paralyzed target dies), fixing a slow memory leak.
  - VFX scheduler: uncapped (gameplay) tasks now also have a hard limit of 512 queued tasks.
  - Giant Slash / Qi Sha domain: damage-type registry lookups are cached instead of
    queried every tick.

**Full Changelog**: https://github.com/lisheng233/SlashExpansion/compare/1.5...2.0

## 2.0

### Fixed

- Rift Slash dealt roughly ten times the intended damage: attack damage was applied twice
  (`EntityDrive` already carries it). A single slash no longer one-shots a Warden.

- Ghost players freezing the server: `setRemoved(KILLED)` is intercepted in addition to
  `remove(KILLED)`, and disconnects are allowed through when the player is already removed
  or dying.

- Server freeze caused by the removal interception.
- Clearing effects no longer wipes a creative player's abilities.
- Blood Moon Slash now deals base damage plus health-converted damage (armor-ignoring),
  scaling with the refine count.

- Admin's Might instakill fallback is delayed by one tick and removes the entity from the
  level side, bypassing mods that intercept `Entity#remove`.

- Admin's Might instakill fallback now triggers the level-side removal callback and sends
  the client remove packet, so the target disappears for everyone.

### Added

- Visual effects overhaul. Every SA now plays a multi-stage timeline animation
  (charge → slash → impact → aftermath) instead of a single particle burst.
- Two procedurally drawn particles: `glow` (soft halo) and `rune` (ground circle).
- Screen presentation: impact flash, edge vignette and camera shake, sent to nearby players.
- `[vfx]` config section: master switch, particle scale, concurrent effect limit,
  per-tick particle budget, screen flash / shake toggles and intensity. Hot-reloaded.

- 3 new SAs: Blood Moon Slash, Thor's Wrath, Immovable King.
- 6 new SEs: Flame Heart, Void Walker, Tempered Soul, Grim Reaper's Pact,
  Elven Blessing, Dragon Soul Resonance.
- SlashExpansion now ships 12 SAs and 12 SEs.

- Mixin configuration; Admin's Might now intercepts `setHealth`, entity removal and kicks,
  with a removal fallback for instakills.
- Admin's Might: stronger damage immunity and instakill.

### Changed

- Effects are driven server-side by a tick director; disabling them never changes damage.

- Tempered Soul now converts kills and proud souls into refine: every 10 kills consume
  100 proud souls for +1 refine, up to 100 times.

- Development dependency raised to SlashBlade: Resharped 1.9.65.
- Thor's Wrath lightning is visual only by default (`[sa.thors_wrath] visualOnly`).

- All hard-coded numbers moved into the config file.
- SA chest loot and SE crafting recipes are configurable (`[loot]`, `[recipe]`).

---
