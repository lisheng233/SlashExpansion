# Changelog

English changelog. The 1.20.1 / Forge line keeps its own history in that repository.

## 2.1 — hardening

### Added

- Optional integration with **Toxic Sword** (by MCdestined): the moment any SA activates,
  nearby animals and aquatic mobs are harvested. Implemented via reflection because the
  NeoForge 1.21.1 build of Toxic Sword (1.2.1) does not ship its API yet — with that
  build installed nothing happens (logged once); once the author ships an API-enabled
  1.21.1 build the integration activates automatically, no SlashExpansion update needed.
  Config: `compat.toxicSwordHarvest` (on by default), `compat.harvestRadius` (0-32).
  Verified against Toxic Sword NeoForge 1.3.0 via FakePlayer acceptance: 3 cows
  harvested on a target-less release, zombie and owned tamed wolf unharmed.

### Fixed

- **Server freeze from phantom sword entities**, ported from the 1.20.1 line:
  concurrent budget for summoned blades (`entities.giant_slash.phantomSwordCap`,
  default 64, reconciled against live entities), `maxSwords` range narrowed to 256,
  Senbonzakura no longer streams 2 particle packets per blade per tick.
- Rift Slash: `bladeCount` range narrowed 1-360 to 1-64 and the ring now spawns one
  blade per tick.
- Thor's Wrath: paralysis records are cleaned up (expired purged every 30s, removed
  when the target dies).
- Qi Sha Jian Jie: new `maxTicks` config (default 400) — the domain no longer lives
  forever while the owner idles nearby.
- VFX scheduler: uncapped (gameplay) tasks now have a hard limit of 512 queued tasks.
- Damage-type registry lookups cached instead of queried every tick.

English changelog. The 1.20.1 / Forge line keeps its own history in that repository.

## 2.0.0 — Minecraft 1.21.1 · NeoForge

First release of SlashExpansion for **Minecraft 1.21.1 / NeoForge 21.1.249**, built against
**SlashBlade: Resharped 2.1.9-1.21.1**. Content matches the 1.20.1 line: 12 Special Attacks,
12 Special Effects, the full VFX timeline and all four protection mixins.

### Added

- Ported the whole mod to NeoForge 1.21.1: 12 SAs, 12 SEs, 4 custom entities, custom
  glow/rune particles, timed animation director, screen flash / vignette / camera shake,
  and the network channel for screen effects.
- `ConfigRecipeInjector` ported: all 12 SE crafting recipes are generated from the config
  and can be reshaped (pattern, ingredients, shapeless, on/off) without a data pack.
- SA chest loot reimplemented as a Global Loot Modifier (1.21 removed `LootTableLoadEvent`).
  The `"table|sa|chance"` config format is unchanged from 1.20.1.
- `/slashexpansion vfx <name>` and `/slashexpansion vfx list` are available again.
- `/slashexpansion vfx ping` — a diagnostic that emits one ring of custom glow particles,
  a rune, vanilla particles and a screen flash, then reports how many effects are queued.
  Useful to tell "effects never fired" apart from "particles do not render".

### Changed

- Blade state is read through SlashBlade 2.x **data components** (`BladeStateAccess`)
  instead of capabilities; NBT on items is replaced by `minecraft:custom_data`.
- Enchantment handling uses `ItemEnchantments` with `Holder<Enchantment>` (1.21 registries).
- Attribute modifiers use `ResourceLocation` ids and `ADD_MULTIPLIED_BASE`.
- Networking rewritten on `CustomPacketPayload` + `RegisterPayloadHandlersEvent`.
- Damage and effect events moved to `LivingIncomingDamageEvent`,
  `PlayerTickEvent.Post` and `ServerTickEvent.Post`.
- Recipes ship in the 1.21 `recipe/` format; the SE marker on the result item is written to
  the `minecraft:custom_data` component.
- Admin's Might kick protection now hooks `ServerCommonPacketListenerImpl#disconnect`.

### Notes

- Requires Minecraft 1.21.1, NeoForge 21.1.249 or newer, and SlashBlade: Resharped 2.1.9-1.21.1.
- Install on both client and server.
