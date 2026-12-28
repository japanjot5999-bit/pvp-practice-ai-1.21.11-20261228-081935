# PvP Practice AI — Fabric 1.21.11

A real Fabric mod project that builds a PvP training hub automatically in a newly-created single-player or server world whose save-folder name is exactly **PvP Practice**. It is not just a prebuilt save folder.

## What it does

- Detects a world save folder named `PvP Practice` and queues the arena build on the server thread. The first build places 128 themed arena platforms, a central hub and a spawn point at Y=121. Generation is incremental (900 block placements per server tick) and records `pvppractice.generated` to prevent rebuilding on every launch.
- Spawns visible Fabric `FakePlayer` opponents with variable reaction delay, aim drift, turn-rate limits, imperfect reach judgement, movement noise, orbiting strafes, approach stutters, feints, attack cooldown jitter and real whiff attempts.
- Misses are intentional: a swing can animate without causing damage. Default profiles have non-zero miss chance, delayed decisions and non-repeatable movement. Hard bots still have imperfect timing and aim.
- Includes **416 built-in kit presets** over common Java PvP formats plus player-created kits saved to the world folder as `pvppractice/custom-kits.json`.
- Bundles **1024 individually toggleable bot behaviour modifiers** in six domains: aim, movement, attack, defence, tactics and simulation.
- Includes a world map, arena map cards, documentation and the previous arena datapack world as a legacy reference/fallback.

## Compatibility

- Minecraft Java Edition **1.21.11**
- Fabric Loader **0.18.4 or newer**
- Fabric API **0.141.7+1.21.11 or newer for 1.21.11**
- Java **21**

Fabric 1.21.11 is still an obfuscated Minecraft release; use the 1.21.11 Fabric toolchain and do not substitute 26.1 dependencies. See the official Fabric release notes and current Fabric docs.

## Build the mod JAR

This ZIP is the complete **mod source project**, not a precompiled JAR. The environment used to prepare it has no network access to retrieve the Gradle/Minecraft dependencies, so the JAR has not been compiled here.

### GitHub Actions (recommended)

1. Create an empty GitHub repository and upload the contents of this ZIP to its root.
2. Open **Actions** and run **Build PvP Practice AI** (or push to `main`).
3. Download the workflow artifact named `pvp-practice-ai-1.21.11`. It contains the compiled `pvp-practice-ai-1.1.0.jar`.
4. Put that JAR and Fabric API in the Minecraft `mods` folder.
5. Launch Fabric 1.21.11, create a world with the save name exactly `PvP Practice`, and enter it. The mod builds the arenas automatically.

The workflow uses Java 21, Gradle 9.2.1 and Fabric Loom 1.14.10. The build runs the catalog validator before compiling.

## In-game commands

| Command | Purpose |
|---|---|
| `/pvp menu` | Main help menu |
| `/pvp arena hub` | Teleport to the hub |
| `/pvp arena sword` | Teleport to sword arena |
| `/pvp arena crystal` | Teleport to crystal arena |
| `/pvp bot spawn easy` | Spawn a forgiving bot |
| `/pvp bot spawn human` | Spawn the default human-like bot |
| `/pvp bot spawn hard` | Spawn a stronger but still imperfect bot |
| `/pvp bot spawn human crystal_classic` | Spawn a bot with a selected kit template |
| `/pvp bot limit unlimited` | Remove the per-player cap (default) |
| `/pvp bot limit 40` | Set a configurable cap |
| `/pvp arena list 2` | Browse generated platforms |
| `/pvp drill list 1` | Browse the 128 practice drills |
| `/pvp drill combo_starter_001` | View drill instructions |
| `/pvp mode duel_casual_01` | View a session preset description |
| `/pvp mutator low_gravity_light` | View a mutator preset description |
| `/pvp mode list 1` | Browse session presets |
| `/pvp mutator list 1` | Browse rule presets |
| `/pvp bot stop` | Remove your practice bots |
| `/pvp bot features` | List behaviour features |
| `/pvp bot feature crosshair_miss off` | Toggle a behaviour for active and future bots; saved per world |
| `/pvp kit list` | List built-in presets and your saved custom kits |
| `/pvp kit apply sword_nodebuff` | Apply a built-in kit |
| `/pvp kit save My Kit` | Save your inventory, armor and offhand as a custom kit |
| `/pvp kit apply My Kit` | Apply a saved custom kit |
| `/pvp stats` | Show training status |

Use the exact kit IDs from `docs/KITS.md`; command IDs use underscores. Custom kits can be applied to bots with `/pvp bot spawn human My Custom Kit`. Custom kits preserve the full serialized item stack, including supported enchantment and potion components.

## Bot realism and limitations

These are server-side fake-player entities controlled by a lightweight randomized combat brain with per-bot random movement and timing. They are not full player-input emulators. They simulate imperfect human-like decisions; they are not machine-learning agents and do not reproduce a particular person's play style. Their movement controller now uses smoothed acceleration, strafing arcs, short feints, visible jump arcs, delayed reactions and variable attack cadence. They do not yet perform reliable full parkour, autonomous crystal placement, inventory-driven potion use, or complete world-pathfinding. Damage is applied through the player's damage source on a successful simulated hit, while whiffs animate without damage. The default per-player bot cap is unlimited. Set a configurable cap with `/pvp bot limit <number>` or remove it with `/pvp bot limit unlimited`. Unlimited spawning is not performance-free: large bot populations can overwhelm memory, CPU, chunk/entity ticking and network bandwidth. Performance warnings appear at 32, 64 and 128 active bots. Multiplayer visibility and combat behaviour should be verified in an actual 1.21.11 Fabric instance before public use.

## World-name behaviour

The generator checks the Minecraft save-folder name. Create the save as `PvP Practice` exactly (capitalization is ignored). If you later rename the save folder, automatic detection will no longer match. Existing generated worlds are protected by the marker file and are not overwritten.

## Previous datapack world

`legacy_world/` contains the original `PvP Arena Training 1.21.11` save from the earlier ZIP. It is included as a fallback and reference, not silently merged into every new world. The new mod generates its own hub and pads.

## Safety and backup

Make a backup before installing this mod into an existing save. World generation places blocks around X/Z 0 at Y=120. It only runs for a save directory named `PvP Practice` and only once per save unless the marker file is removed.


## Expanded catalog (v2)

This release contains 416 built-in kit presets, 1,024 toggleable bot modifiers, 128 generated platform blueprints, 128 drill instructions, 64 session-mode presets and 64 rule-mutator presets: **1,824 catalog entries**. These are data-driven entries with unique IDs. Bot modifier entries feed six behaviour domains (aim, movement, attack, defence, tactics and simulation); they are not 1024 separate AI neural networks or fully independent combat engines.

The world generator builds all 128 platforms during first world load. The drills are browsable training instructions. Session modes and mutators are currently catalogued descriptions—not automated rule systems or world-physics switches yet. Browse with `/pvp arena list <page>` and teleport with `/pvp arena <platform_id>`. The bot limit is unlimited by default and configurable in each world's `pvppractice/settings.json`; a value of zero means unlimited. Use `/pvp bot limit 40` to set a cap or `/pvp bot limit unlimited` to remove it. No software can guarantee unlimited bots without performance consequences.
