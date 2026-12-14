# Changelog

## 0.1.3 - 2026-12-14

### Fixed / improved
- Added `/mineprism` client command (open menu) plus `/mineprism start|stop|toggle|status` as a reliable fallback when keybinds are unavailable.
- Made keybind registration resilient: falls back to `KeyMapping.Category.MISC` if custom category registration fails.
- HUD/chat hints now mention `/mineprism`.

## 0.1.2 - 2026-12-14

### Fixed / improved
- Added always-visible HUD hint when idle: "MinePrism True ready ([ = menu)" so users can confirm the mod is loaded.
- Added one-time in-game chat message on world join with keybind instructions.
- Tick errors are now reported once in chat (class + message) to make diagnosis possible without log files.

## 0.1.1 - 2026-12-14

Crash-hardening release (no user crash log was provided; fixes are defensive).

### Fixed / hardened
- Removed empty mixin config/reference (no mixins are used by this mod).
- Made client initialization defensive so HUD/keybinding registration failures are logged instead of crashing startup.
- Made HUD rendering defensive (null checks + one-time error logging) so render-loop exceptions do not crash the game.
- Made tick handling defensive (null GUI/keybinding guards; uncaught tick errors trigger emergency stop and are logged).
- Added GUI null guard in bot screen-blocking check.

### Notes
- If you still get a crash, share the crash report (`crash-reports/*.txt`) or `logs/latest.log`; the root cause can then be confirmed and fixed precisely.

## 0.1.0 - 2026-12-14

Initial baseline release (source-first, honest scope).

### Added
- Fabric 26.3 client mod skeleton (Mojang mappings, Java 25, Loom 1.19-SNAPSHOT).
- Configurable keybind to open control screen (default `[`) and emergency stop key (default `]`).
- In-game control screen with Start/Stop/Pause/Resume and basic toggles.
- HUD overlay showing bot status, target, plan, and reason.
- JSON config persistence (`config/mineprismtrue.json`) with value clamping.
- Real inventory scanning for melee weapons, food, shield, totem, ranged weapons, blocks, cobwebs, water bucket, pearls.
- Rule-based decision engine (approach/attack/reposition/eat/retreat) with attack-cooldown awareness.
- Smooth, bounded aim and basic movement/strafe.
- Safety handling for GUI open, death/removal, missing world/player, and manual stop.
- Opponent movement tendency tracker (simple local heuristic).
- Pure-logic unit tests for math/decision/opponent model.
- GitHub Actions build and tag-release workflows.
- Research, feature matrix, and test report docs.

### Known limitations
- No in-game runtime validation in the development sandbox.
- No pathfinding, crystal/anchor planner, or ML training pipeline yet.
