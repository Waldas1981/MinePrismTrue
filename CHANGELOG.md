# Changelog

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
