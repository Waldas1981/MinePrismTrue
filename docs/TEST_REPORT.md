# Test Report

Date: 2026-12-14
Branch: `arena/26f9b390-mineprismtrue`
Commit base: `2d8013e2adec3f64bc3ea564055e56211f0c4ccb`

## Environment

- OS: Debian GNU/Linux 12 (bookworm), x86_64 (sandbox)
- Git: 2.39.5
- Python: 3.11.2
- Node: v22.22.3
- Java/JDK: **not installed** in sandbox
- Gradle: wrapper files present (`gradle-9.8.2-bin`), but not executable locally without JDK
- Network allowlist: `github.com`, `codeload.github.com`, `api.github.com`, `registry.npmjs.org`, `pypi.org`, `files.pythonhosted.org`
  - No access to Maven Central / Fabric Maven / Mojang libraries from this sandbox shell, so Minecraft dependency resolution/build cannot be completed locally.

## Tests/checks actually run

### 1) JSON validation (PASS)

Command:

```bash
python3 - <<'PY'
import json
for p in [
  'src/main/resources/fabric.mod.json',
  'src/main/resources/mineprismtrue.mixins.json',
  'src/client/resources/mineprismtrue.client.mixins.json',
  'src/main/resources/assets/mineprismtrue/lang/en_us.json'
]:
    json.load(open(p))
    print('JSON OK:', p)
PY
```

Result: all JSON files parsed successfully.

### 2) Java source brace/structure sanity check (PASS)

Command:

```bash
python3 - <<'PY'
import os
errors = []
count = 0
for root,dirs,files in os.walk('src'):
    for fn in files:
        if not fn.endswith('.java'): continue
        count += 1
        path = os.path.join(root, fn)
        text = open(path).read()
        if text.count('{') != text.count('}'):
            errors.append(path + ': brace mismatch')
        if 'package ' not in text:
            errors.append(path + ': missing package')
print('checked', count, 'java files')
print('errors', errors)
PY
```

Result: `checked 18 java files`, no brace/package errors.

### 3) Source presence / packaging sanity (PASS)

Manual checks performed:
- `fabric.mod.json` points to `com.mineprismtrue.client.MinePrismTrueClient` (client entrypoint). 
- Mod environment is `client`.
- Minecraft target is `~26.3`, Java `>=25`, Fabric Loader `>=0.20.1`.
- Build uses Loom `1.19-SNAPSHOT`, Minecraft `26.3`, Fabric API `0.169.4+26.3`.
- Gradle wrapper files present (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`).
- GitHub Actions workflows present (`build.yml`, `release.yml`).

### 4) Unit tests (NOT EXECUTED locally)

JUnit 5 tests were written for pure logic:
- `src/test/java/com/mineprismtrue/client/util/MathUtilTest.java`
- `src/test/java/com/mineprismtrue/client/ai/DecisionEngineTest.java`
- `src/test/java/com/mineprismtrue/client/ai/OpponentModelTest.java`

Reason not executed locally: no JDK/Gradle runtime in sandbox and no external Maven/Mojang dependency access for a full Loom build.

Expected command (CI / local machine with JDK 25):

```bash
./gradlew test
```

### 5) Full mod build (NOT EXECUTED locally)

Reason not executed locally: missing JDK 25 and sandbox network allowlist does not include Fabric/Mojang/Maven dependency hosts required by Loom.

Expected command (CI / local machine):

```bash
./gradlew build
```

Expected output artifact:

```text
build/libs/mineprismtrue-0.1.0.jar
```

### 6) In-game Minecraft runtime test (NOT EXECUTED)

Reason: no Minecraft client/runtime, no Java 25, no GUI/game environment in this sandbox.

Manual test plan (to run on a real machine):
1. Install Minecraft 26.3 + Fabric Loader 0.20.1+ + Fabric API 0.169.4+26.3.
2. Place `mineprismtrue-0.1.0.jar` in `mods`.
3. Launch game, join a test world.
4. Press `[` - confirm control screen opens.
5. Click Start - confirm HUD shows Running and bot selects target.
6. Verify bot attacks a test mob/player target (where allowed), respects cooldown, and stops on Stop/`]`.
7. Open inventory/chat - confirm bot pauses and releases inputs.
8. Kill player / disconnect - confirm no stuck inputs.
9. Rebind keys in Controls - confirm new bindings work.

## Bugs found/fixed during development

- **Potential compile issue (fixed):** initially used `Inventory.getSelectedSlot()/setSelectedSlot()` style in inventory manager; switched to Mojang field access `inventory.selected` for 26.3 mapping safety.
- **Potential compile issue (fixed):** avoided hard dependency on version-sensitive item classes for weapon detection by using item IDs/tags/component checks.
- **Fallback naming risk (fixed):** `EntityType#toShortString()` replaced with safer `toString()` fallback in target name display.

## Remaining risks / not verified

- 26.3 Mojang-mapped method names for some entity/player calls (`onGround()`, `hasLineOfSight(...)`, `level()`, etc.) are based on modern mappings but were **not compile-verified locally**.
- HUD/screen method signatures were matched to Fabric API 26.3 testmods, but not runtime-verified.
- No in-game combat behavior validation was performed.
- No server/plugin compatibility testing was performed.

## Conclusion

Static/source checks pass. The project is structured to build on GitHub Actions with JDK 25 and the Fabric 26.3 toolchain. Runtime gameplay validation is still required on a real Minecraft 26.3 client.
