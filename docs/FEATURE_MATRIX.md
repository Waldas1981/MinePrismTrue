# Feature Matrix

Status legend:
- **Implemented**: code exists in this repo.
- **Tested (static)**: validated by static/source checks in this environment.
- **Tested (CI build)**: expected to be covered by GitHub Actions build (if workflow runs).
- **Tested (in-game)**: manually/automatically verified in Minecraft runtime.
- **Experimental/Partial**: present but limited.
- **Not implemented**: not built.

| Feature | Status | Notes | Main files |
|---|---|---|---|
| Fabric 26.3 mod skeleton (split sources, Mojang mappings) | Implemented, Tested (static) | Based on official Fabric example mod 26.3 structure. | `build.gradle`, `gradle.properties`, `settings.gradle`, `src/main/resources/fabric.mod.json` |
| Configurable keybind default `[` to open control screen | Implemented, Tested (static) | Uses Fabric Key Mapping API v1 (26.3). | `client/MinePrismTrueClient.java`, `lang/en_us.json` |
| Emergency stop key (default `]`) | Implemented, Tested (static) | Immediately stops bot and releases inputs. | `client/MinePrismTrueClient.java`, `client/bot/BotController.java` |
| Toggle bot keybind (unbound default) | Implemented, Tested (static) | Optional extra binding. | `client/MinePrismTrueClient.java` |
| In-game control screen (Start/Stop/Pause/Resume/settings) | Implemented, Tested (static) | 26.3 Screen API (`extractRenderState` / `GuiGraphicsExtractor`). | `client/ui/MinePrismScreen.java` |
| HUD overlay (status/target/plan/reason) | Implemented, Tested (static) | Registered via `HudElementRegistry`. | `client/ui/HudOverlay.java` |
| JSON config load/save + clamping | Implemented, Tested (static) | Saves to `config/mineprismtrue.json`. | `client/config/MinePrismConfig.java` |
| Bot start/stop/pause/resume + status | Implemented, Tested (static) | Releases inputs on stop/pause. | `client/bot/BotController.java`, `client/bot/BotStatus.java` |
| Safety: stop/pause on death, GUI, missing world/player | Implemented, Tested (static) | GUI pauses actions (including own screen). | `client/bot/BotController.java` |
| Real inventory scan (hotbar + inventory + offhand) | Implemented, Tested (static) | Detects weapons, food, shield, totem, blocks, cobweb, bucket, pearls, ranged. | `client/inventory/InventoryManager.java` |
| Best melee weapon selection (swords/axes/mace/tools) | Implemented, Tested (static) | Heuristic scoring; sword preferred by default. | `client/inventory/InventoryManager.java` |
| Food selection heuristic | Implemented, Tested (static) | Prefers strong foods; avoids risky foods. Uses food component. | `client/inventory/InventoryManager.java` |
| Target selection (players/mobs, range, LOS, alive checks) | Implemented, Tested (static) | Nearest valid LivingEntity in range. | `client/combat/TargetSelector.java` |
| Smooth aim / look-at-target (bounded turn speed) | Implemented, Tested (static) | Humanized mode clamps/steps rotation. | `client/combat/AimHelper.java`, `client/util/MathUtil.java` |
| Attack cooldown-aware melee (1.9+ style) | Implemented, Tested (static) | Waits for attack strength >= threshold before attacking. | `client/ai/DecisionEngine.java`, `client/bot/BotController.java` |
| Approach / strafe / retreat movement | Implemented, Partial | Simple key-state movement; no pathfinding around blocks. | `client/ai/DecisionEngine.java`, `client/input/InputController.java` |
| Auto-eat when safe/needed | Implemented, Partial | Selects food and holds use; basic safety window check. | `client/ai/DecisionEngine.java`, `client/bot/BotController.java` |
| Shield hold during retreat (basic) | Implemented, Partial | Uses offhand shield or hotbar shield. No advanced shield-disable prediction. | `client/bot/BotController.java`, `client/inventory/InventoryManager.java` |
| Opponent movement tendency model (strafe/range) | Implemented, Tested (static) | Simple evidence-based local heuristic, not mind reading. | `client/ai/OpponentModel.java` |
| Pure decision logic unit tests | Implemented, Tested (static source only) | Tests written for decision engine/math/opponent model; not executed locally (no JDK). | `src/test/java/...` |
| GitHub Actions build workflow | Implemented | Builds with JDK 25 on ubuntu-24.04. | `.github/workflows/build.yml` |
| GitHub Actions release workflow (tag) | Implemented | Publishes release on `v*` tag with jar/checksums. | `.github/workflows/release.yml` |
| In-game runtime verification (Minecraft 26.3) | Not tested in this environment | No MC client/runtime/Java 25 available here. | N/A |
| CI build execution | Not executed in this session | Requires push + GitHub Actions run. | `.github/workflows/build.yml` |
| Pathfinding / obstacle navigation (Baritone-like) | Not implemented | Baseline uses direct steering only. | N/A |
| Crystal PvP planner (placement/damage calc/detonation) | Not implemented (config flag only) | Too risky without in-game validation; disabled by default. | `client/config/MinePrismConfig.java` |
| Anchor PvP planner | Not implemented | Dimension/rule specific; needs validation. | N/A |
| Bow/crossbow aim & projectile prediction | Not implemented (detection only) | Ranged weapon detection exists; no firing planner. | `client/inventory/InventoryManager.java` |
| Mace/wind-charge combo planner | Not implemented | Version mechanics require in-game validation. | N/A |
| Web/bucket tactical placement | Not implemented (config flags only) | High risk of self-trap; disabled by default. | `client/config/MinePrismConfig.java` |
| Totem auto-equip to offhand | Not implemented | Needs safe container-click handling and server confirmation. | N/A |
| ML training / self-play / neural policy | Not implemented | Roadmap only; no training data/pipeline/model. | N/A |
| Full video/tutorial corpus analysis | Not implemented | External video sources not accessible in sandbox. | `docs/RESEARCH.md` |
| Server-specific anti-cheat bypass / hidden-state inference | Not implemented | Out of scope and unsafe/unreliable. | N/A |

## Honest summary

The delivered v0.1.0 is a **working baseline architecture** with real config/UI/input/decision/inventory code for Minecraft 26.3 Fabric. It is not a finished "perfect PvP god bot". The next safe improvements are: in-game validation, better navigation, ranged logic, and carefully tested crystal/anchor/web modules behind config flags.
