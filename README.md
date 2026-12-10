# Mob Check Plugin

[![RuneLite Compatible](https://img.shields.io/badge/RuneLite-Plugin-orange.svg?style=flat-square)](https://runelite.net/)
[![Java](https://img.shields.io/badge/Java-11%2B-blue.svg?style=flat-square)](https://openjdk.org/)
[![Gradle](https://img.shields.io/badge/Gradle-8.10-02303a.svg?style=flat-square)](https://gradle.org/)
[![License](https://img.shields.io/badge/License-BSD--2--Clause-green.svg?style=flat-square)](LICENSE)

**Mob Check** is an intelligent, high-performance PvM Priority Prayer Helper plugin for the [RuneLite](https://runelite.net/) client. Built specifically for high-intensity PvM encounters—such as **The Inferno**, **Fortis Colosseum**, **Tormented Demons**, **Phantom Muspah**, and **Dagannoth Kings**—Mob Check calculates and displays the exact server ticks remaining before incoming NPC attacks hit the player, helping you execute flawless prayer timing and 1-tick prayer flicks with complete confidence.

---

## Key Features

### 1. Overhead Countdown & Progress Arc

- **Visual Overhead Indicator**: Displays the required protection prayer icon ([Magic](https://oldschool.runescape.wiki/w/Protect_from_Magic), [Missiles / Range](https://oldschool.runescape.wiki/w/Protect_from_Missiles), [Melee](https://oldschool.runescape.wiki/w/Protect_from_Melee)) and remaining tick count directly above your character.
- **Tick Progress Arc**: Renders a smooth circular countdown progress ring around the overhead prayer sprite showing the travel progression of incoming projectiles from launch to impact.
- **Dynamic Urgency Color-Coding**:
  - 🟢 **Green**: Correct protection prayer is active.
  - ⚪ **White / Style Color**: Safe countdown period ($> \text{warning threshold}$).
  - 🔴 **Red**: Urgent impact threshold ($\le \text{warning threshold}$, default $1\text{t}$) when prayer is not active.

### 2. Interactive Prayer Tab Widget Highlights

- **Active Prayer Status Border**:
  - 🟢 **Solid Green Outline**: Correct protection prayer is currently active.
  - 🔴 **Pulsing Red Border & Flash**: Unprotected or wrong prayer active with an attack landing within the warning threshold (default $\le 1\text{t}$).
  - 🔵 **Style-Coded Outline**: Highlights the required prayer when safe ($> \text{warning threshold}$).
- **On-Widget Tick Counter**: Renders the exact tick countdown directly over the corresponding prayer button in your Prayer Tab for fast, focused clicking without looking away from your inventory/prayers.

### 3. Screen Danger Vignette Flash

- Flashes a high-visibility red danger border across the game screen when an attack is within the warning threshold (default $\le 1\text{t}$) and the player is not protected, giving you an instantaneous visual reflex cue.

### 4. Attacking NPC Outlines & Ground True Tiles

- **Model Hull Outline**: Highlights the 3D model convex hull of whichever monster is actively attacking you, color-coded by attack style (Cyan for Magic, Green for Range, Orange for Melee).
- **Server-Side Ground True Tile**: Highlights the actual server tile location using `npc.getWorldLocation()`. Supports multi-tile boss scaling (e.g., $3\times3$ bosses like Sol Heredit, General Graardor, Dagannoth Rex).
- **On-NPC Tick Timer**: Displays the attack countdown number above the attacking NPC's head.

### 5. Configurable Audio Alerts & Emergency Cues

- **Style-Specific Sounds**: Plays customizable sound effect IDs when the priority prayer style changes (defaults match official prayer activation sounds: Magic `2675`, Range `2677`, Melee `2676`).
- **Suppression When Protected**: Optional setting (`Only Alert When Unprotected`) to suppress priority style-switch audio cues if you already have the correct protection prayer activated.
- **Emergency Wrong Prayer Buzzer**: Plays an emergency warning sound (Default ID: `2277`) when an attack is within the configured warning threshold (default $\le 1$ tick) without the correct protection active.

### 6. Top-Threat Queue & Manticore Combo Sequence Panel

- **Sidebar Info Box**: Displays up to 4 upcoming attacks ordered by impact tick (with deterministic 4-tier threat weighting tie-breaking), showing prayer sprites, remaining ticks, and interactive hover tooltips displaying the attacking NPC name and required prayer style.
- **Manticore 3-Hit Combo Visualizer**: Explicitly highlights rapid multi-hit combo cycles during Fortis Colosseum encounters.

---

## Supported Bosses & Monsters

| Encounter / Category  | Monster                         | Attack Styles & Mechanics Tracked                                                                          | Projectile / Anim IDs                                        |
| :-------------------- | :------------------------------ | :--------------------------------------------------------------------------------------------------------- | :----------------------------------------------------------- |
| **The Inferno**       | **Jal-Ak (Blob)**               | Magic projectile, Ranged projectile, Melee bite                                                            | Proj: `1380` (M), `1378` (R)<br>Anim: `7582` (Melee)         |
|                       | **Jal-AkRek (Mini-Blobs)**      | Magic and Ranged spit projectiles                                                                          | Proj: `1381` (M), `1379` (R)                                 |
|                       | **Jal-MejRah (Bat)**            | Ranged projectile                                                                                          | Proj: `1382` (R)                                             |
|                       | **Jal-Xil (Ranger)**            | Ranged boulder projectile & melee punch                                                                    | Proj: `1377` (R)<br>Anim: `7604` (Melee)                     |
|                       | **Jal-Zek (Mage)**              | Magic blast projectile & melee punch                                                                       | Proj: `1376` (M)<br>Anim: `7612` (Melee)                     |
|                       | **Jal-ImKot (Meleer)**          | Melee dig & swing animation                                                                                | Anim: `7597` (Melee)                                         |
|                       | **JalTok-Jad**                  | Magic fireball/telegraph, Ranged stomp telegraph, Melee bite                                               | Proj: `448` (M)<br>Anim: `7592` (M), `7593` (R), `7590` (Melee) |
| **Fortis Colosseum**  | **Manticore**                   | 3-hit rapid sequence (Magic, Ranged & Melee orbs)                                                          | Proj: `2681` (M), `2683` (R), `2685` (Melee)                 |
|                       | **Serpent Shaman**              | Water Surge magic projectile _(Region-gated to Colosseum)_                                                 | Proj: `1459` (M)                                             |
|                       | **Javelin Colossus**            | Heavy Ranged javelin projectiles                                                                           | Proj: `2673`, `2677`, `2678` (R)                             |
|                       | **Jaguar Warrior**              | Fast Melee claw attack                                                                                     | Anim: `10847` (Melee)                                        |
|                       | **Minotaur**                    | Melee club smash                                                                                           | Anim: `10843` (Melee)                                        |
|                       | **Fremennik Warband**           | Archer arrow _(Region-gated)_, Seer Magic cast, Berserker sword                                            | Proj: `15` (R)<br>Anim: `10853` (M), `10856` (Melee)         |
|                       | **Shockwave Colossus**          | Magic shockwave clap                                                                                       | Anim: `10903` (M)                                            |
| **Tormented Demons**  | **Tormented Demon**             | Magic fireball, Ranged rib-shard, Melee claw attack                                                        | Proj: `2853` (M), `2857` (R)<br>Anim: `11392` (Melee)        |
| **Phantom Muspah**    | **Phantom Muspah**              | Magic orb, Ranged spikes, Melee swipe                                                                      | Proj: `2327` (M), `2329` (R)<br>Anim: `9920` (Melee)         |
| **Dagannoth Kings**   | **Dagannoth Prime**             | Water Wave magic projectile _(Region-gated to DK Lair)_                                                    | Proj: `162` (M)                                              |
|                       | **Dagannoth Supreme**           | Spine throw ranged projectiles                                                                             | Proj: `475` (R), `476` (R)                                   |
|                       | **Dagannoth Rex**               | Melee claw swipes                                                                                          | Anim: `2853` (Melee)                                         |
| **Additional Bosses** | **Zulrah**                      | Magic fireball & Ranged orb projectiles                                                                    | Proj: `1046` (M), `1044` (R)                                 |
|                       | **Vorkath**                     | Standard Magic & Ranged projectiles                                                                        | Proj: `1479` (M), `1477` (R)                                 |
|                       | **Cerberus**                    | Magic hellfire, Ranged bone ball, Melee bite                                                               | Proj: `1242` (M), `1245` (R)<br>Anim: `4491` (Melee)         |
|                       | **Alchemical Hydra**            | Standard Magic & Ranged projectiles                                                                        | Proj: `1662` (M), `1663` (R)                                 |
|                       | **Hunllef (Gauntlet)**          | Magic, Prayer-disable & Ranged crystal projectiles (Normal & Corrupted)                                    | Proj: `1707`/`1708`/`1713`/`1714` (M), `1711`/`1712` (R)     |
|                       | **Demonic Gorillas**            | Magic orb, Ranged boulder & Melee punch                                                                    | Proj: `1304` (M), `1302` (R)<br>Anim: `7226` (Melee)         |
|                       | **God Wars Dungeon**            | Zilyana (Magic anim `6970`, Melee 2t `6967`), Graardor (Melee 6t `7018`), K'ril (Magic `1225`, Melee 6t `6948`) | Proj: `1225`<br>Anim: `6970` (M), `6967`, `7018`, `6948`     |
| **Slayer Monsters**   | **Abyssal Demons & Bloodvelds** | Melee attack animations                                                                                    | Anim: `1537`, `1552`                                         |

---

## Configuration Reference

Inside the RuneLite Configuration Panel under **Mob Check**, the following options can be customized:

| Section                    | Setting                         | Default          | Description                                                                                         |
| :------------------------- | :------------------------------ | :--------------- | :-------------------------------------------------------------------------------------------------- |
| **Overhead & HUD**         | `Show Overhead Icon`            | `true`           | Renders the required prayer icon and tick countdown directly above your player character.           |
|                            | `Show Tick Progress Arc`        | `true`           | Draws a smooth circular countdown progress ring around the overhead prayer sprite.                  |
|                            | `Warning Threshold`             | `1`              | Remaining tick count at which urgency visuals turn red and emergency wrong-prayer alerts trigger.               |
| **Prayer Book Highlights** | `Highlight Prayer Button`       | `true`           | Highlights the required protection prayer directly in the Prayer Tab interface.                     |
|                            | `Show Ticks on Prayer Button`   | `true`           | Displays remaining ticks directly over the prayer button in the Prayer Tab.                         |
|                            | `Flash Wrong Prayer`            | `true`           | Pulses a bright red border & fill over the required prayer button when unprotected within the warning threshold. |
| **Danger & Warnings**      | `Flash Screen on Wrong Prayer`  | `true`           | Flashes a red screen border if unprotected when an incoming attack is within the warning threshold.              |
|                            | `Danger Flash Color`            | `Red (Alpha 70)` | Color and transparency for the emergency screen flash border.                                       |
| **Audio Alerts**           | `Play Sound Alert`              | `true`           | Plays an audio cue when the priority prayer style switches.                                         |
|                            | `Only Alert When Unprotected`   | `false`          | Suppresses priority-change sound cues when the required protection prayer is already active.        |
|                            | `Magic Sound ID`                | `2675`           | Sound effect ID played when Magic protection is required.                                           |
|                            | `Range Sound ID`                | `2677`           | Sound effect ID played when Range protection is required.                                           |
|                            | `Melee Sound ID`                | `2676`           | Sound effect ID played when Melee protection is required.                                           |
|                            | `Wrong Prayer Emergency Sound`  | `true`           | Plays an emergency sound warning if unprotected within the configured warning threshold.            |
|                            | `Wrong Prayer Sound ID`         | `2277`           | Sound effect ID used for the wrong prayer emergency warning.                                        |
| **NPC Threat & World**     | `Highlight Attacking NPC`       | `true`           | Outlines the 3D model convex hull of the monster currently attacking you.                           |
|                            | `Highlight NPC True Tile`       | `true`           | Draws the ground true tile of the attacking NPC (supporting multi-tile sizes).                      |
| **Info Box & Sequences**   | `Show Info Box`                 | `true`           | Displays the upcoming threat queue in a side overlay panel.                                         |
|                            | `Show Manticore/Combo Sequence` | `true`           | Highlights rapid combo sequences (e.g. Manticore 3-hit cycles) in order.                            |
|                            | `Track Unknown Projectiles`     | `false`          | Fallback mode to Pray Magic for unrecognized projectiles targeting the player.                      |

---

## Technical Architecture & Design

1. **Per-Tick Cache Synchronization**:
   - The attack list is rebuilt once per game tick inside `onGameTick()` via `buildActiveAttacks()` and cached in `cachedAttacks`.
   - All visual overlays (`MobCheckOverlay`, `MobCheckHudOverlay`, `MobCheckPrayerWidgetOverlay`, `MobCheckWorldOverlay`) consume this cached snapshot, guaranteeing zero mid-frame tearing or coordinate drift across rendering layers.
2. **Coordinate-Space Isolation (`MobCheckHudOverlay`)**:
   - Isolates dynamic canvas-space HUD indicators (`OverlayPosition.DYNAMIC`, `OverlayLayer.ABOVE_WIDGETS`)—including the player overhead prayer icon, countdown progress ring, and full-screen red danger flash—from draggable sidebar panels.
   - Prevents `Alt`-drag or snap-corner canvas translations on `MobCheckOverlay` (`OverlayPosition.TOP_LEFT`) from displacing the player overhead icon or screen border.
3. **Deterministic 4-Tier Threat Priority**:
   - Incoming attacks are sorted by flight/impact ticks ascending (`ticks`).
   - Same-tick collisions are resolved deterministically using a 4-tier threat weighting hierarchy (`THREAT_CRITICAL (4) > THREAT_HIGH (3) > THREAT_MEDIUM (2) > THREAT_LOW (1)`) applied across both projectiles and melee animations.
   - Ensures fatal boss hits (e.g. JalTok-Jad, Sol Heredit, Jal-Zek, Alchemical Hydra, General Graardor) always take precedence over chip-damage threats (e.g. Jal-MejRah bats, Jal-AkRek mini-blobs), matching standard Inferno and Colosseum PvM prayer flicking hierarchies.
4. **Interactive Hover Tooltips via `TooltipManager`**:
   - The draggable sidebar Info Box (`MobCheckOverlay`) integrates with RuneLite's `TooltipManager` to display the attacking NPC name and required prayer style on mouse hover.
   - Tooltips are rendered without allocations on unhovered frames, preserving 60–144 FPS render loop performance.
5. **Deterministic Projectile Cycle Conversion**:
   - Projectile flight duration is converted from client engine cycles into game ticks using `(remainingCycles + 29) / 30`.
   - The initial tick count is cached on first sight in an `IdentityHashMap<Projectile, Integer>` to drive the overhead progress arc accurately without hash collisions or integer boxing.
6. **Region-Gated Projectile Verification**:
   - Generic engine projectile IDs (e.g. standard arrows `15` and Serpent Shaman Water Surge `1459` in the Colosseum, or Water Wave `162` in Dagannoth Kings Lair) are strictly gated by player map region (`client.getMapRegions()`) to prevent false positives across the wider game world.
7. **Animation-Tracked Attack Lifecycle**:
   - Melee attacks and non-projectile telegraphs (such as JalTok-Jad's Ranged stomp, Shockwave Colossus's Magic clap, Fremennik Seer's Magic cast, and Zilyana's Magic attack) are tracked via `AnimationChanged` keyed by `NPC.getIndex()` in a `LinkedHashMap` for deterministic iteration.
   - Decremented on each game tick and preserved until `ticks < 0` so the $0\text{t}$ impact tick remains visible to the player during the decisive tick.
8. **Server-Side True Tile Calculation**:
   - Calculated with `LocalPoint.fromWorld(client, npc.getWorldLocation())` rather than visual interpolated coordinates. Multi-tile NPCs are rendered via `Perspective.getCanvasTileAreaPoly(client, lp, npcSize)` using `npc.getComposition().getSize()`.
9. **Modern `gameval` Type Safety**:
   - Uses official constants from `net.runelite.api.gameval.InterfaceID.Prayerbook`, `SpriteID.Prayeron`, `SpotanimID`, and `AnimationID`, eliminating hardcoded widget child IDs and magic numbers.

---

## Building & Development

### Prerequisites

- **Java 11 through Java 23** (Gradle 8.10 wrapper included).
- Make sure `JAVA_HOME` points to a compatible JDK (JDK 11 or JDK 17 recommended):
  ```bash
  export JAVA_HOME=$(/usr/libexec/java_home -v 11)  # macOS
  # or export JAVA_HOME=/path/to/jdk-11
  ```

### Build & Run Commands

| Command               | Description                                                                                   |
| :-------------------- | :-------------------------------------------------------------------------------------------- |
| `./gradlew test`      | Runs the full unit test suite (71 unit tests covering all bosses, overlays, and edge cases). |
| `./gradlew build`     | Compiles the plugin classes and generates the distribution archive.                           |
| `./gradlew shadowJar` | Builds a standalone shaded JAR including all runtime dependencies.                            |
| `./gradlew run`       | Launches a live development RuneLite client with Mob Check pre-injected and `-ea` enabled.    |

---

## Developer Tooling & MCP Server

This repository includes a built-in [Model Context Protocol (MCP)](https://modelcontextprotocol.io/) server (`.agents/plugins/runelite-osrs-docs/`) that provides LLM assistants and developer tooling with live indexed access to:

- **[RuneLite API Javadocs](https://static.runelite.net/runelite-api/apidocs/)**: Classes, interfaces, methods, fields, events, constants, and widget hierarchies.
- **[Old School RuneScape Wiki](https://oldschool.runescape.wiki/)**: Monster mechanics, combat stats, projectile IDs, animation IDs, and tick timings.

### Running MCP Tests

```bash
cd .agents/plugins/runelite-osrs-docs
npm test
```

---

## License

This project is open-source software licensed under the **BSD 2-Clause License**. See [LICENSE](LICENSE) for details.
