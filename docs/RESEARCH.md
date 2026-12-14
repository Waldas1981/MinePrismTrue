# Research Notes (MinePrism True)

Date: 2026-12-14 (session date)
Target: Minecraft Java **26.3** (Fabric, client-side)

## Scope and honesty

This document records what was actually checked during development in this environment. It distinguishes:

- **Verified**: confirmed from primary source code/releases in this session.
- **Inferred**: likely based on verified evidence, but not runtime-tested here.
- **Not accessible**: requested by the prompt but blocked by environment/network allowlist.

No claim is made that every PvP mechanic was mastered or that every external source was read.

## Network/environment constraints

Allowed outbound hosts in this environment: `github.com`, `codeload.github.com`, `api.github.com`, `registry.npmjs.org`, `pypi.org`, `files.pythonhosted.org`.

Not accessible (blocked by allowlist / not attempted outside allowlist):
- https://minecraft.net (release notes page) - **not accessible**
- https://minecraft.wiki (PvP/mechanics pages) - **not accessible**
- https://fabricmc.net / https://docs.fabricmc.net (official docs) - **not accessible**
- https://minedojo.org / https://github.com/MineDojo/voyager (research refs) - GitHub repo pages may be accessible, but not used as runtime dependency; no model training performed
- YouTube/tutorial videos/transcripts - **not accessible**

Because of this, version/mechanics claims are grounded in Fabric source repositories and the target example mod, plus general Minecraft knowledge (labeled as inferred where not directly tested).

## Verified version facts (from GitHub sources)

| Item | Value | Evidence |
|---|---:|---|
| Minecraft version | `26.3` | `FabricMC/fabric-example-mod` branch `26.3`, `gradle.properties` (`minecraft_version=26.3`) |
| Fabric Loader | `0.20.1` | example mod `gradle.properties`; loader releases on GitHub show 0.20.1 published 2026-10-19 |
| Fabric Loom | `1.19-SNAPSHOT` | example mod `gradle.properties` |
| Fabric API (example mod) | `0.169.0+26.3` | example mod `gradle.properties` |
| Fabric API (latest seen for 26.3) | `0.169.4+26.3` | GitHub release `FabricMC/fabric-api` tag `0.169.4+26.3` (2026-12-13) |
| Java target | 25 | example mod `build.gradle` (`release = 25`, source/target compatibility 25) |
| Mappings style | Official Mojang mappings (no Yarn) | example mod build uses `minecraft "com.mojang:minecraft:${...}"` with no yarn mappings; code uses `net.minecraft.resources.Identifier`, `Identifier.fromNamespaceAndPath(...)` |
| Fabric Loom plugin id | `net.fabricmc.fabric-loom` | example mod `build.gradle` |

Sources (verified):
- https://github.com/FabricMC/fabric-example-mod/tree/26.3
- https://github.com/FabricMC/fabric-example-mod/blob/26.3/build.gradle
- https://github.com/FabricMC/fabric-example-mod/blob/26.3/gradle.properties
- https://github.com/FabricMC/fabric-example-mod/blob/26.3/src/main/java/com/example/ExampleMod.java
- https://github.com/FabricMC/fabric-api/releases (26.3 releases visible)
- https://github.com/FabricMC/fabric-loader/releases

## Verified 26.3 API patterns (from Fabric API 26.3 testmods/source)

### Key mappings
- Package: `net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper` (renamed from key-binding to key-mapping naming)
- Category registration: `KeyMapping.Category.register(Identifier.fromNamespaceAndPath(modid, "category"))`
- Key mapping creation: `new KeyMapping("key.modid.name", InputConstants.Type.KEYBOARD, GLFW_KEY, category)`
- Tick usage: `ClientTickEvents.END_CLIENT_TICK.register(client -> { ... })`
- Consume click: `keyMapping.consumeClick()`
- Local player message: `client.player.sendSystemMessage(Component.literal("..."))`

Source:
- https://github.com/FabricMC/fabric-api/tree/26.3/fabric-key-mapping-api-v1
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-key-mapping-api-v1/src/testmodClient/java/net/fabricmc/fabric/test/client/keymapping/KeyMappingsTest.java

### HUD rendering
- `HudElementRegistry.attachElementBefore/After(...)` used for HUD overlays.
- `HudElement` callback: `extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker)`.
- Text drawing: `graphics.text(Minecraft.getInstance().font, "text", x, y, color)` / `centeredText(...)`.
- Uses `net.minecraft.client.gui.GuiGraphicsExtractor` and `net.minecraft.client.DeltaTracker`.

Source:
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-rendering-v1/src/client/java/net/fabricmc/fabric/api/client/rendering/v1/hud/HudElementRegistry.java
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-rendering-v1/src/client/java/net/fabricmc/fabric/api/client/rendering/v1/hud/HudElement.java
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-rendering-v1/src/testmodClient/java/net/fabricmc/fabric/test/rendering/client/HudTests.java

### Screen/UI
- `Screen` render method in 26.3 examples: `extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta)`.
- Background: `this.extractBackground(graphics, mouseX, mouseY, delta)`.
- Buttons: `Button.builder(...).pos(...).size(...).tooltip(...).build()`.
- Add widget: `this.addRenderableWidget(...)`.

Source:
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-networking-api-v1/src/testmodClient/java/net/fabricmc/fabric/test/networking/client/channeltest/ChannelScreen.java
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-menu-api-v1/src/testmodClient/java/net/fabricmc/fabric/test/menu/client/PositionedScreen.java

## Combat mechanics used as design assumptions (inferred, not runtime-verified here)

These informed the baseline planner; they should be validated in-game for the exact 26.3 ruleset/server:

- **Attack cooldown (1.9+):** weapon attacks have cooldown; attacking too early reduces damage strongly. The bot waits for near-full strength (>= 0.9) before attacking.
- **Attack strength threshold 84.8%:** commonly documented for crit/sweep/knockback eligibility in vanilla; used as a conservative reference, not hard-coded as a server truth.
- **Critical hits:** require falling + conditions (not sprinting in some cases, not on ladder/water/blindness etc. in vanilla). Bot does not force jump-crits by default.
- **Shields:** block frontal attacks but use adds delay/cooldown in some interactions; axes can disable shields in vanilla rules. Bot has basic shield-hold only during retreat.
- **Cobwebs:** slow movement; do not guarantee safety; water can remove cobwebs; projectiles can still be dangerous. Bot does not auto-place webs by default.
- **Crystal/anchor PvP:** high risk, dimension/rule dependent, requires precise placement and self-damage estimation. Disabled by default.
- **W-tap/sprint reset:** timing-sensitive and version/server dependent. Not implemented as a special trick; bot uses normal sprint movement.

## Sources requested by prompt but not accessible in this environment

The prompt requested consulting these; they were not accessible from this sandbox's allowlist:

- https://www.minecraft.net/en-us/article/minecraft-java-edition-26-3
- https://fabricmc.net/2026/09/15/263.html
- https://docs.fabricmc.net/develop/key-mappings
- https://docs.fabricmc.net/develop/porting/mappings/
- https://docs.fabricmc.net/develop/automatic-testing
- https://minecraft.wiki/w/Tutorial:PvP_(Java_Edition)
- https://minecraft.wiki/w/Melee_attack
- https://minecraft.wiki/w/Cobweb
- https://minecraft.wiki/w/Hitbox
- https://github.com/cabaletta/baritone
- https://minedojo.org/
- https://github.com/MineDojo/voyager
- https://arxiv.org/abs/2305.16291
- https://arxiv.org/abs/1811.11682
- https://jqwik.net/docs/current/user-guide.html
- https://dl.acm.org/doi/pdf/10.1613/jair.1.12889

These are still relevant references for future work; the code and docs should be reviewed against them when network/docs access is available.

## What was actually tested

See `docs/TEST_REPORT.md`. In short: static checks and source validation were performed in this environment; no Java 25/Gradle MC build or in-game runtime test was executed locally because no JDK/MC runtime is installed and Maven/Mojang endpoints are outside the sandbox allowlist.
