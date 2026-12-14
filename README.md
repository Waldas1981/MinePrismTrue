# MinePrism True

MinePrism True is a **client-side Fabric mod for Minecraft Java 26.3** that provides an autonomous PvP combat baseline. It scans the real player inventory, selects a target, decides between approach/attack/reposition/eat/retreat actions, and drives the player using Minecraft's normal input/game-mode APIs.

This project is intentionally **honest and testable**: it is a rule-based/utility baseline, not a claim of perfect play, not a neural network, and not a guarantee of winning every fight.

## What it does

- **Configurable control key (default `[`):** opens an in-game control screen.
- **Emergency stop key (default `]`):** immediately stops the bot and releases inputs.
- **Start / Pause / Resume / Stop** controls in the UI.
- **Live HUD overlay** showing status, target, plan, and reason.
- **Real inventory scan** (hotbar/main inventory/offhand): finds best melee weapon, food, shield, totem, ranged weapon, blocks, cobweb, water bucket.
- **Target selection** from actual loaded entities (players/mobs configurable), with range and line-of-sight checks.
- **Cooldown-aware melee combat:** waits for attack strength instead of spam-clicking.
- **Smooth aim:** bounded per-tick rotation toward the target (humanized mode available).
- **Basic survival logic:** eat when safe/needed, retreat when low health.
- **Safety stops:** releases inputs on stop, pause, death/removal, GUI open, or missing world/player.
- **Config persistence:** saves to `config/mineprismtrue.json`.

## What it does *not* claim

- No claim of "mastering every PvP style" or winning every fight.
- No hidden server information (opponent inventory/health internals are not assumed).
- No machine-learning model is bundled or trained by default.
- No guarantee of server rule compatibility (anti-cheat, custom plugins, non-vanilla combat).
- No automatic GitHub release was published by this commit unless CI/release steps were actually run.

## Requirements

- Minecraft Java Edition **26.3** (verified target)
- Java **25** (required by Minecraft 26.3 / Fabric Loom 1.19 setup)
- Fabric Loader **>= 0.20.1**
- Fabric API **0.169.4+26.3** (or compatible 26.3 build)

## Install

1. Install Minecraft Java 26.3.
2. Install Fabric Loader 0.20.1+ for Minecraft 26.3.
3. Put `mineprismtrue-<version>.jar` and the matching Fabric API jar in your `mods` folder.
4. Launch the Fabric profile.

## Usage

1. Join a world/server where you are allowed to use client-side automation.
2. Press **`[`** (default) or type **`/mineprism`** to open the MinePrism True control screen.
3. Configure mode/targets/toggles.
4. Click **Start**.
5. Close the screen - the bot runs hands-free.
6. Press **`]`** (default) for immediate emergency stop, type **`/mineprism stop`**, or press **`[`** and click **Stop**.

All keybinds are configurable in Minecraft's normal Controls menu under "MinePrism True".

## Modes

- **Auto:** conservative default. Uses melee when in range, approaches when out of range, eats/retreats based on health.
- **Melee Only:** melee-focused behavior.
- **Melee + Ranged:** currently uses the same baseline melee planner (ranged hooks are limited; see feature matrix).

## Safety notes

- The bot releases movement/attack/use inputs when stopped, paused, GUI opens, player dies, or the world unloads.
- Use "Safe Mode" (default ON) to keep conservative decisions.
- Crystal/anchor/web/bucket tactics are **disabled by default** because they are situational and can self-damage.
- This mod is for local testing, training environments, or servers that explicitly allow it.

## Build from source

### Prerequisites

- JDK 25
- Internet access to Maven Central, Fabric Maven, and Mojang libraries (standard Gradle/Minecraft build deps)

### Commands

```bash
./gradlew build
```

The built mod jar will be in:

```text
build/libs/mineprismtrue-<version>.jar
```

### GitHub Actions

This repo includes:

- `.github/workflows/build.yml` - builds on push/PR and uploads `build/libs/*.jar` as an artifact.
- `.github/workflows/release.yml` - builds and publishes a GitHub Release when a `v*` tag is pushed.

To publish a release manually:

```bash
git tag v0.1.0
git push origin v0.1.0
```

(Requires GitHub Actions enabled and permission for the workflow to create releases.)

## Project layout

```text
src/main/java/                 Common mod constants
src/main/resources/             fabric.mod.json, lang, icon
src/client/java/                Client-only bot code
  config/                       JSON config load/save
  bot/                          Runtime state machine
  ai/                           Decision engine + opponent model
  combat/                       Aim, target selection, combat helpers
  inventory/                    Inventory scanning/selection
  input/                        Input application/release
  ui/                           Control screen + HUD overlay
docs/                           Research, feature matrix, test report
```

## Known limitations (v0.1.0 baseline)

- No Baritone/pathfinding integration; movement is direct steering.
- No full crystal/anchor placement/detonation planner yet (detection/config hooks only).
- No packet-level desync recovery beyond conservative checks.
- No ML training pipeline; opponent model is a simple local heuristic.
- No in-game automated GameTest coverage was executed in this development environment (no Java 25 runtime / no MC client runtime here).
- Combat rules are based on vanilla 26.3 assumptions; servers/plugins may differ.

## Responsible use

Use only where automation is permitted. You are responsible for complying with server rules and applicable terms.

## License

MIT (see `LICENSE`).
