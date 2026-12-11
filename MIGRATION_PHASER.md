# Echo Shadow — TypeScript + Vite + Phaser 3 + Capacitor Migration Blueprint

> **Purpose:** Single source of truth for rebuilding **Echo Shadow** (*"Echo: Your Shadow Is Late"*) from its existing Android Kotlin/Jetpack Compose codebase into a production-ready **TypeScript + Vite + Phaser 3** game that runs natively in Web browsers (desktop & mobile) and packages cleanly to Android/iOS via **Capacitor** (including AdMob Rewarded Ads + UMP Consent).

---

## 0. Quick Start for Antigravity / Coding Agents

Everything needed to scaffold and verify the PhaserJS port is pre-exported inside **`phaser-migration/`**:

| Path | Contents |
| :--- | :--- |
| `MIGRATION_PHASER.md` | This complete engineering & visual specification |
| `phaser-migration/data/levels.json` | All **40 mathematically verified levels** (20 World 1 + 20 World 2), world metadata, and exact winning `solution` arrays |
| `phaser-migration/data/i18n.json` | Full **Vietnamese (`vi`) & English (`en`)** UI copy dictionary |
| `phaser-migration/data/sprite-manifest.json` | Exact dimensions, file paths, and calibrated `anchorX`, `anchorY`, `diamondRxFrac` for all **26 active PNG sprites** + **3 TTF fonts** |
| `phaser-migration/assets/sprites/` | Clean web-ready sprites organized into `crests/`, `world1/`, `world2/` (legacy unused Android assets excluded) |
| `phaser-migration/assets/fonts/` | `orbitron.ttf`, `space_grotesk.ttf`, `jetbrains_mono.ttf` |

### Recommended Prompt When Handing This Repo to Antigravity

> *"Read `MIGRATION_PHASER.md` and inspect `phaser-migration/`. Rebuild **Echo Shadow** as a standalone **TypeScript + Vite + Phaser 3 + Capacitor** project using `phaser-migration/data/levels.json`, `i18n.json`, `sprite-manifest.json`, and `phaser-migration/assets/`. Implement the exact 3-pass puzzle engine first and prove all 40 level solutions pass in Vitest before building the Phaser scenes (`BootScene`, `HomeScene`, `LevelSelectScene`, `GameplayScene`), Web Audio synth, and Capacitor AdMob + Web `AdService`."*

### Reference Kotlin Source Map (If Cross-Checking Edge Cases)

The original working Android app remains untouched under `app/src/main/java/com/example/`:

- **Core Engine:** `core/Models.kt`, `core/GridManager.kt`, `core/Controllers.kt`, `core/GameManager.kt`, `core/LevelProgression.kt`, `core/LevelSolutions.kt`
- **Level Data:** `core/LevelRepository.kt` (World 1, IDs 1–20), `core/World2Levels.kt` (World 2, IDs 21–40)
- **Isometric Map:** `core/IsometricTrackGenerator.kt`, `ui/LevelMapAssetCache.kt`, `ui/IsometricBackdropRenderer.kt`, `ui/EchoLevelMapCanvas.kt`, `ui/DiagonalTrackPrimitives.kt`, `ui/EchoLevelSelectScreen.kt`
- **Gameplay Board & VFX:** `ui/GridCanvasRenderer.kt`, `ui/NoirBoardPrimitives.kt`, `ui/EntityMotionAnimation.kt`, `ui/ParadoxCollisionAnimation.kt`, `ui/VictoryGoalAnimation.kt`
- **Audio, Storage, Ads, i18n:** `audio/EchoSoundEngine.kt`, `audio/EchoAcousticSynthesizer.kt`, `audio/EchoAmbientBed.kt`, `audio/EchoReverbDsp.kt`, `data/EchoProgressStore.kt`, `ads/EchoRewardedAdManager.kt`, `ui/EchoStrings.kt`

---

## 1. Target Tech Stack & Project Structure

### Stack
- **Build & Language:** `vite` + `typescript` (strict mode)
- **Game Engine:** `phaser` (Phaser 3.85+, `Phaser.AUTO` WebGL with Canvas fallback, `Phaser.Scale.RESIZE` responsive viewport, landscape-friendly with safe margins)
- **Testing:** `vitest` (mandatory 40-level solver verification)
- **Mobile Packaging:** `@capacitor/core`, `@capacitor/cli`, `@capacitor/android`, `@capacitor/ios`
- **Native Plugins:** `@capacitor/preferences` (offline persistence), `@capacitor-community/admob` (Rewarded Ads + UMP consent), `@capacitor/haptics` (optional tactile step/paradox feedback)

### Suggested Directory Layout

```text
echo-shadow-web/
├── capacitor.config.ts
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
├── public/
│   ├── assets/                 # Copied verbatim from phaser-migration/assets/
│   │   ├── fonts/              # orbitron.ttf, space_grotesk.ttf, jetbrains_mono.ttf
│   │   └── sprites/            # crests/, world1/, world2/
│   └── data/                   # Copied verbatim from phaser-migration/data/
│       ├── levels.json
│       ├── i18n.json
│       └── sprite-manifest.json
└── src/
    ├── main.ts
    ├── core/                   # 100% pure TypeScript (zero Phaser/DOM imports!)
    │   ├── models.ts
    │   ├── gridManager.ts
    │   ├── controllers.ts
    │   ├── gameManager.ts
    │   ├── levelProgression.ts
    │   ├── hintEngine.ts
    │   └── isometricTrackGenerator.ts
    ├── services/
    │   ├── storageService.ts   # Capacitor Preferences / localStorage adapter
    │   ├── adService.ts        # Capacitor AdMob + UMP / Web H5 Ads / Dev Preview
    │   ├── i18nService.ts      # VI / EN strings loader + formatters
    │   └── audioService.ts     # Web Audio API procedural synth + ambient + reverb
    ├── scenes/
    │   ├── BootScene.ts        # Preloads sprites, fonts, JSON data
    │   ├── HomeScene.ts        # Neon Noir title backdrop & menu
    │   ├── LevelSelectScene.ts # 2.5D Isometric diagonal track + backdrops + drag inertia
    │   └── GameplayScene.ts    # 2.5D Neon Noir puzzle board + VFX + swipe/keyboard
    ├── ui/                     # Crisp responsive HTML/CSS HUD overlays (pointer-events layered cleanly over Phaser canvas)
    │   ├── HomeOverlay.ts
    │   ├── LevelSelectHud.ts
    │   ├── GameplayHud.ts      # Step timeline bar, D-pad, Undo/Restart/Hint/Menu
    │   └── Modals.ts           # Settings, How-To-Play, Watch-Ad, Victory, Defeat
    └── tests/
        ├── allLevels.test.ts   # Simulates all 40 solutions from levels.json
        └── progression.test.ts # HintEconomy, LevelProgression, TrackGenerator
```

---

## 2. Pure TypeScript Core Puzzle Engine Specification

**CRITICAL:** Port the engine cleanly in `src/core/` with **zero Phaser or DOM dependencies** so Vitest can verify all 40 levels in milliseconds.

### 2.1 Coordinate System & Models

- `GridCoord = { x: number; y: number }`: Integer 2D grid. **`y = 0` is the lowest floor; `y < 0` is the Abyss.** Increasing `y` goes **UP** on screen.
- `Direction = 'LEFT' | 'RIGHT' | 'UP' | 'DOWN'`:
  - `LEFT:  dx = -1, dy =  0` (opposite `RIGHT`)
  - `RIGHT: dx = +1, dy =  0` (opposite `LEFT`)
  - `UP:    dx =  0, dy = +1` (opposite `DOWN`)
  - `DOWN:  dx =  0, dy = -1` (opposite `UP`)
- `GameStatus = 'PLAYING' | 'VICTORY' | 'DEFEAT'`
- `DefeatReason = 'ABYSS_FALL' | 'DIRECT_COLLISION' | 'SWAP_COLLISION' | 'TRAPPED_BY_ONE_WAY'`
- `LevelData` matches each item in `phaser-migration/data/levels.json` verbatim.

### 2.2 `GridManager` Exact Rules

Use string keys `"${x},${y}"` for all `Set`/`Map` lookups in TypeScript (never object-reference equality!).

1. **Road Sets:**
   - `primaryInactiveRoadSet = Set(level.inactiveRoads)`
   - `secondaryInactiveRoadSet = Set(level.secondaryInactiveRoads)`
   - `allInactiveRoadSet = primaryInactiveRoadSet ∪ secondaryInactiveRoadSet`
   - `allPortalCoords = Set(level.teleports.flatMap(p => [p.portalA, p.portalB]))`
   - `permanentRoadSet = Set(level.roads ∪ [level.start, level.goal] ∪ level.oneWayTiles.map(t => t.coord) ∪ (allPortalCoords \ allInactiveRoadSet))`
   - *Note:* If a portal sits on an `inactiveRoad`, it is **not** permanent—it only works when that inactive road is currently active!
2. **Dual-Channel Pressure Plates:**
   - `primaryOn = level.pressurePlates.some(p => eq(p, playerPos) || (shadowPos && eq(p, shadowPos)))`
   - `secondaryOn = level.secondaryPressurePlates.some(p => eq(p, playerPos) || (shadowPos && eq(p, shadowPos)))`
   - `getActiveInactiveRoads(playerPos, shadowPos)`: returns union of `primaryInactiveRoadSet` (if `primaryOn`) and `secondaryInactiveRoadSet` (if `secondaryOn`).
3. **Solid Floor Check:** `isSolidRoad(coord, activeSet)` is true iff `coord ∈ permanentRoadSet || coord ∈ activeSet`.
4. **Ladders (`ladderSegments` vs legacy `ladders`):**
   - `getLadderRangesForColumn(x)`:
     - If `level.ladderSegments` has any segment with `seg.x === x`, return ONLY those explicit `[min(fromY, toY), max(fromY, toY)]` ranges.
     - Otherwise, if `x ∈ level.ladders`, compute `[minY, maxY]` across all tiles in `(permanentRoadSet ∪ allInactiveRoadSet)` at column `x` and return that single range.
   - `findConnectedLadderLanding(currentPos, dir, activeSet)` (for `UP` / `DOWN`):
     - Filter column ranges where `currentPos.y ∈ [minY, maxY]` and strictly inside the move direction (`UP`: `currentPos.y < maxY`; `DOWN`: `currentPos.y > minY`).
     - Gather all `y` of tiles in `(permanentRoadSet ∪ activeSet)` at `x = currentPos.x` falling inside any matching range, deduplicated and sorted ascending.
     - For `UP`: pick the **smallest** `y > currentPos.y`. For `DOWN`: pick the **largest** `y < currentPos.y`. Return `null` if none exists.
5. **One-Way Tiles:**
   - `isExitBlockedByOneWay(origin, dir)`: true if `origin` has a one-way tile and `dir === opposite(allowedDirection)`.
   - `isEntryBlockedByOneWay(target, dir)`: true if `target` has a one-way tile and `dir === opposite(allowedDirection)`.
6. **Bidirectional Quantum Teleport Portals (`applyTeleportWithEntry`):**
   - Given `(coord, activeSet)`:
     - If `coord.y < 0` or `!isSolidRoad(coord, activeSet)` → return `{ finalPos: coord, warpEntry: null }`.
     - Look up paired `dest` in `teleportDestinationMap`. If none or `!isSolidRoad(dest, activeSet)` → return `{ finalPos: coord, warpEntry: null }`.
     - Otherwise warp instantly: return `{ finalPos: dest, warpEntry: coord }`.
7. **Horizontal Move (`resolveHorizontalMoveWithWarp`):**
   - If `isExitBlockedByOneWay(currentPos, dir)` → return `null`.
   - `nextX = currentPos.x + dir.dx`, `sameFloor = { x: nextX, y: currentPos.y }`.
   - Compute `activeAtSame = getActiveInactiveRoads(sameFloor, otherEntityPos)`.
   - If `isSolidRoad(sameFloor, activeAtSame)`:
     - If `isEntryBlockedByOneWay(sameFloor, dir)` → return `null`.
     - Return `applyTeleportWithEntry(sameFloor, activeAtSame)`.
   - Otherwise apply gravity downward: `landing = findGravityLandingBelow(nextX, currentPos.y, otherEntityPos)`:
     - Loop `candidateY` from `currentPos.y - 1` down to `0`:
       - Compute `activeIfLanded = getActiveInactiveRoads({ x: nextX, y: candidateY }, otherEntityPos)`.
       - If `isSolidRoad(candidate, activeIfLanded)` return `candidate`.
     - If none found, return `{ x: nextX, y: -1 }` (Abyss).
   - Compute `activeAtLanding = getActiveInactiveRoads(landing, otherEntityPos)` and return `applyTeleportWithEntry(landing, activeAtLanding)`.
8. **Vertical Ladder Move (`getLadderTargetWithWarp`):**
   - If `isExitBlockedByOneWay(currentPos, dir)` → return `null`.
   - `target = findConnectedLadderLanding(currentPos, dir, activeSet)`; if `null` → return `null`.
   - If `isEntryBlockedByOneWay(target, dir)` → return `null`.
   - Return `applyTeleportWithEntry(target, activeSet)`.

### 2.3 `ShadowController` Finite K-Step Echo Lifecycle

Let `K = level.shadowMaxSteps`:
- **Steps `1 .. K` (Recording Phase):** Records each player `direction` and `newPlayerPos`.
  - When `stepCount < K`: `shadowPos = null`, `playbackIndex = -1`.
  - When `stepCount === K`: Shadow spawns at `level.start`, `playbackIndex = 0`, `isFinishedPlayback = false`.
- **Steps `K + 1 .. 2K` (Playback Phase):**
  - `getScheduledDirectionForStep(nextStepCount)`: for `K < nextStepCount <= 2K`, returns `recordedDirections[nextStepCount - K - 1]`.
  - Shadow executes that direction against the **live** `GridManager` (enabling **Path Mutation**: if Player toggles a bridge or ladder floor, Shadow walks across or climbs instead of falling!). If blocked by a missing ladder or one-way tile, Shadow **stalls in place** (`currentShadow`).
  - When `stepCount === 2K`, `isFinishedPlayback = true`.
- **Steps `> 2K` (Stationary Phase):** Shadow remains on its tile permanently—**except** Pass 3 gravity still drops it if an `inactiveRoad` deactivates underneath it (the "Vault Rug-Pull" mechanic!).

### 2.4 `GameManager.executeTurn(direction)` — Exact 3-Pass Turn Loop

Do **not** simplify this loop—levels 7–40 rely on every pass:

1. If `status !== 'PLAYING'`, return `{ moved: false, snapshot }`.
2. Let `nextStep = stepCount + 1`, `scheduledShadowDir = shadow.getScheduledDirectionForStep(nextStep)`.
3. **Ladder pre-check (`UP`/`DOWN`):** Call `grid.getLadderTarget(currentPos, dir, grid.allInactiveRoadSet)` to see if a climb is reachable even if a phantom floor flashes ON this turn (`possibleLadderIfActive`). If `null`, reject turn (`moved: false`).
4. **Pass 1 (Preliminary positions):**
   - `prelimPlayerPos = resolveEntityMove(currentPos, dir, currentShadow) ?? possibleLadderIfActive`. If `null`, reject turn.
   - `prelimShadowPos`:
     - `nextStep < K` → `null`
     - `nextStep === K` → `level.start`
     - `scheduledShadowDir && currentShadow` → `resolveEntityMove(currentShadow, scheduledShadowDir, prelimPlayerPos) ?? currentShadow`
     - else → `currentShadow`
5. **Pass 2 (Coupled re-evaluation with warp tracking — critical for 1-tick Fly-By bridges & flash-climbs):**
   - `targetPlayerRes = resolveEntityMoveWithWarp(currentPos, dir, prelimShadowPos)`. If `null`, reject turn!
   - `targetShadowRes`:
     - `nextStep < K` → `null`
     - `nextStep === K` → `{ finalPos: level.start, warpEntry: null }`
     - `scheduledShadowDir && currentShadow` → `resolveEntityMoveWithWarp(currentShadow, scheduledShadowDir, targetPlayerRes.finalPos) ?? { finalPos: currentShadow, warpEntry: null }`
     - else → `{ finalPos: currentShadow, warpEntry: null }`
6. Push deep-cloned undo snapshot onto `historyStack`.
7. Commit `stepCount = nextStep`, `moveHistory.push(dir)`, `player.moveTo(targetPlayerRes.finalPos, dir)`, and `shadow.commitStep(...)`.
8. **Pass 3 (End-of-turn gravity collapse on deactivated `inactiveRoads`):**
   - Recompute `activeRoadsNow = grid.getActiveInactiveRoads(player.currentPos, shadow.currentPos)`.
   - **Shadow first:** If `shadow.currentPos && shadow.currentPos.y >= 0 && !grid.isSolidRoad(shadow.currentPos, activeRoadsNow)`:
     - Drop via `findGravityLandingBelow(s.x, s.y, player.currentPos)`, check `applyTeleportWithEntry` on landing, update `shadow.updateFallenPos(...)`, and recompute `activeRoadsNow`!
   - **Player second:** If `player.currentPos.y >= 0 && !grid.isSolidRoad(player.currentPos, activeRoadsNow)`:
     - Drop via `findGravityLandingBelow(p.x, p.y, shadow.currentPos)`, check `applyTeleportWithEntry` on landing, update `player.updateFallenPos(...)`.
9. **Outcome Evaluation (Strict Priority Order):**
   1. `finalPlayerPos.y < 0` → `DEFEAT (ABYSS_FALL)`
   2. `finalShadowPos && eq(finalPlayerPos, finalShadowPos)` → `DEFEAT (DIRECT_COLLISION)`
   3. `prevPlayerPos && prevShadowPos && finalShadowPos && eq(prevPlayerPos, finalShadowPos) && eq(finalPlayerPos, prevShadowPos)` → `DEFEAT (SWAP_COLLISION)`
   4. `eq(finalPlayerPos, level.goal)` → `VICTORY`
   5. `level.oneWayTiles.length > 0 && !hasAnyLegalPlayerMove(finalPlayerPos, finalShadowPos)` → `DEFEAT (TRAPPED_BY_ONE_WAY)`
10. Return `{ moved: true, snapshot }`.

### 2.5 Progression & Step-by-Step Hint Economy

- **Sequential Unlock (`LevelProgression`):**
  - Global index `0` (Level 1) is always unlocked.
  - Global index `i` is unlocked iff `levels[i].id ∈ completedLevelIds || levels[i - 1].id ∈ completedLevelIds`.
  - World 2 unlocks automatically when Level 20 (global index 19) is completed.
- **Step Hint Matcher (`computeStepHint`):**
  - Compare `snapshot.moveHistory` prefix-by-prefix against `level.solution`.
  - Let `matched` be the length of the matching prefix.
  - If `matched >= solution.length` return `null`.
  - Return `{ stepIndex: matched, direction: solution[matched], matchedPrefixCount: matched, needsUndo: moveHistory.length > matched }`.
- **Hint Economy (`HintEconomy`):**
  - New players start with **`3`** hints (`DEFAULT_INITIAL_HINTS = 3`).
  - Watching a completed Rewarded Ad grants **`+1`** hint (`REWARDED_AD_HINT_BONUS = 1`).
  - Tapping Hint when a step hint is already visible never double-charges (`AlreadyRevealed`).
  - Executing the exact hinted direction clears the active hint; undoing wrong moves preserves it.

---

## 3. Visual Aesthetic, Color Palette & Typography

### 3.1 Bundled Fonts (`@font-face` in CSS + loaded before Phaser Text creation)

| Font Family | File | Usage |
| :--- | :--- | :--- |
| `Orbitron` | `assets/fonts/orbitron.ttf` | Game title, World headers, level numbers on pillars, HUD counters |
| `Space Grotesk` | `assets/fonts/space_grotesk.ttf` | Buttons, dialogs, subtitles, tutorial hints |
| `JetBrains Mono` | `assets/fonts/jetbrains_mono.ttf` | Step counts, technical badges, coordinates |

### 3.2 Neon Noir Color Tokens

| Token | Hex | Role |
| :--- | :--- | :--- |
| `MapVoidBg` | `#050914` | Deep midnight void background |
| `World1SkyStops` | `#040914` → `#081428` → `#0C203B` → `#071529` | World 1 twilight gradient |
| `World2SkyStops` | `#04020F` → `#0C0626` → `#150A36` → `#07041A` | World 2 deep cosmos gradient |
| `PlayerCyan` | `#00F0FF` / `#2CE8FF` | Player cube, World 1 active accents |
| `PlayerCoreWhite` | `#E0FFFF` | Inner core highlight |
| `ShadowViolet` | `#9D4EDD` / `#B565F7` | Shadow mirror entity & World 2 locked links |
| `GoalEmerald` | `#06D6A0` / `#24F2A8` | Goal prism & completed pillars |
| `World2Gold` | `#F5B731` / `#FFC857` | World 2 selected accent & CTA |
| `PrimaryPlateOrange` | `#FF8C2A` / `#FFD166` | Channel 1 pressure plates & energy bridges |
| `SecondaryPlateMagenta` | `#FF4DD2` | Channel 2 pressure plates & energy bridges |
| `OneWayGold` | `#FACC15` | One-way directional chevron slabs |
| `ParadoxCrimson` | `#FF477E` | Defeat flash & K-step recording timeline |
| `PortalPair1` | `#B366FF` / `#E9D5FF` | Teleport Portal Pair #1 (Violet) |
| `PortalPair2` | `#14F1C6` / `#CCFBF1` | Teleport Portal Pair #2 (Teal) |
| `PortalPair3` | `#FBBF24` / `#FEF3C7` | Teleport Portal Pair #3 (Gold) |

---

## 4. 2.5D Isometric Level Select Map Specification (`LevelSelectScene`)

### 4.1 Deterministic Track Generator (`IsometricTrackGenerator`)

Port these exact constants and formulas from `core/IsometricTrackGenerator.kt`:

```ts
export const ISO_Y_RATIO = 0.56;
export const STEP_Y_RATIO = 0.43;
export const ELEV_Y_SCALE = 0.38;
export const VISIBLE_SPAN = 10.2;
// Meandering zig-zag indices for BOTH World 1 and World 2 (0-based within 20 levels)
const TURN_STEPS_B = new Set([3, 6, 10, 11, 15, 18]);
// World 1 milestone columns with bolted vertical steel ladder
const W1_LADDER_INDICES = new Set([4, 9, 13, 17]);
```

- **World projection:**
  - `worldX(gx, gy) = gx - gy`
  - `worldY(gx, gy, elev) = -(gx + gy) * STEP_Y_RATIO - elev * ELEV_Y_SCALE`
- **World 2 organic wave offsets:**
  - `w2WaveX = i > 0 ? Math.sin(i * 1.15 + 0.55) * 0.17 : 0`
  - `w2WaveY = Math.sin(i * 1.55) * 0.22`
- **World 2 live zero-gravity bobbing** (shared by islands, links, crests, AND level numbers):
  ```ts
  export function world2IslandBobOffsetPx(
    worldId: number, indexInWorld: number, floatPhase: number, viewportHeightPx: number, perspectiveScale: number
  ): number {
    if (worldId !== 2) return 0;
    return Math.sin(floatPhase * 2 * Math.PI + indexInWorld * 1.18) * viewportHeightPx * 0.0115 * perspectiveScale;
  }
  ```
- **Camera smoothing & projection:**
  - 5-node weighted rolling average (`weights = [1, 2, 3, 2, 1] / 9`) along `wx` and `wy`.
  - `maxCameraPos = Math.max(0, (levelCount - 1) - VISIBLE_SPAN * 0.76)`
  - `unitXFrac = clamp(0.088 + clamp(safeAspect - 1.78, -0.35, 0.55) * 0.007, 0.080, 0.092)`
  - `unitYFrac = Math.min(unitXFrac * safeAspect * 0.86, 0.156)`
  - `t = (spinePos - cameraPos) / VISIBLE_SPAN`
  - `depthSpacing = clamp(1.07 - clamp(t, -0.20, 1.20) * 0.23, 0.78, 1.11)`
  - `xFraction = 0.58 + (wx - camWx) * depthSpacing * unitXFrac`
  - `yFraction = 0.48 + (wy - camWy) * depthSpacing * unitYFrac`
  - `perspectiveScale = clamp(1.08 - clamp(t, -0.20, 1.20) * 0.34, 0.68, 1.12)`
- **Smart Dual-End Mist Fade (`computeDualEndEdgeAlpha`):**
  - Near `cameraPos ≈ 0` (Level 1): bottom-left stays crisp (`1.0`); only far upper-right dissolves.
  - Mid-journey: **both** lower-left and upper-right ends dissolve smoothly (`1.0 → 0.0`).
  - Near `maxCameraPos` (Level 20): summit stays crisp; lower-left dissolves.
- **World 1 Scattered Ruined Stone Columns:**
  - Place up to 8 collision-free decorative props (`RUINED_CRACKED`, `RUINED_BROKEN`, `RUINED_CRUMBLED`) near anchor indices `[1, 4, 6, 8, 11, 14, 16, 18]` on alternating upper-left / lower-right flanks with `extraScale = 0.94 / 0.86 / 0.90` and `alpha *= 0.80` (no staircases attached to decorative ruins).

### 4.2 Calibrated Sprite Anchors & Sizing Formula

For every anchored pillar/shard/ruin sprite in `phaser-migration/data/sprite-manifest.json`, compute display size directly from the node's isometric half-width `rx = baseRx * perspectiveScale` (where `baseRx = worldId === 1 ? Math.min(w * 0.0365, h * 0.076) : Math.min(w * 0.038, h * 0.078)`):

```ts
const dstW = (rx / spec.diamondRxFrac) * extraScale;
const dstH = dstW * (spec.height / spec.width);
sprite.setOrigin(spec.anchorX, spec.anchorY);
sprite.setPosition(center.x, center.y);
sprite.setDisplaySize(dstW, dstH);
```

| Sprite Key | Native Size | `anchorX` | `anchorY` | `diamondRxFrac` | Notes |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `w1_pillar_selected` | 170×457 | `0.4971` | `0.1225` | `0.4618` | Glowing cyan fluted pillar |
| `w1_pillar_completed` | 172×460 | `0.4942` | `0.1217` | `0.4651` | Emerald fluted pillar |
| `w1_pillar_unlocked` | 174×464 | `0.4971` | `0.1250` | `0.4684` | White/silver pillar (`sprite_w1_terrace_prop.png`) |
| `w1_pillar_locked` | 169×458 | `0.4970` | `0.1245` | `0.4675` | Dark slate pillar |
| `w1_ruin_cracked` | 158×460 | `0.5000` | `0.1300` | `0.4700` | Decorative (`extraScale = 0.94`) |
| `w1_ruin_broken` | 143×450 | `0.5000` | `0.2200` | `0.4400` | Decorative (`extraScale = 0.86`) |
| `w1_ruin_crumbled` | 172×455 | `0.5000` | `0.1450` | `0.4550` | Decorative (`extraScale = 0.90`) |
| `w2_shard_selected` | 227×368 | `0.4978` | `0.2255` | `0.4581` | Golden-aura obsidian crystal shard |
| `w2_shard_completed` | 225×340 | `0.4978` | `0.1853` | `0.4578` | Cyan-aura obsidian crystal shard |
| `w2_shard_unlocked` | 279×436 | `0.5150` | `0.4550` | `0.4400` | Playable obsidian crystal shard |
| `w2_shard_locked` | 276×278 | `0.4891` | `0.2400` | `0.4638` | Locked dark crystal shard |
| `crest_player_cube` | 224×224 | `0.5000` | `0.5000` | — | Drawn at `y = center.y - ry * 1.54 + hover`, size `rx * 1.24`, with outer cyan/gold halo (`1.44 * rx`) + dark teal backing (`#03192B`, `0.84 * rx`) |
| `crest_check` | 164×164 | `0.5000` | `0.5000` | — | Drawn at `y = center.y - ry * 1.54`, size `rx * 0.90` |
| `crest_lock` | 141×141 | `0.5000` | `0.5000` | — | Drawn at `y = center.y - ry * 1.56`, size `rx * 0.92` |

### 4.3 Backdrops, Path Links & Depth Sorting

- **Unified Painter's Algorithm Sort:** Sort all visible `LevelPillar`, `SideMonument`, and `PathLink` items ascending by `sortY` every frame (smaller `y` drawn first; `depth = sortY` in Phaser).
- **World 1 Backdrop Layers (back → front):**
  1. Sky gradient + diagonal abyssal cyan glow + upper-right moonlit haze.
  2. `w1_bg_clocktower` (`dstH = 1.12h`, `x = 0.135w + drift * 0.042w`, `y = 0.06h - drift * 0.024h`, `alpha = 0.88`) with pulsing dial halo.
  3. `w1_fog_layer_2` (`1.16w × 1.04h`, anchored bottom, drifting `+mistDrift * 0.75 + drift * 0.024w`).
  4. `w1_bg_scaffolding` (`dstH = 0.96h`, `x = 0.032w + drift * 0.030w`, `y = 0.30h - drift * 0.020h`, `alpha = 0.78`).
  5. `w1_bg_belltower` (`dstH = 1.08h`, `x = 0.745w + drift * 0.048w`, `y = 0.27h - drift * 0.028h`, `alpha = 0.86`) with cyan lancet lantern glow.
  6. `w1_fog_layer_1` (`1.16w × 1.04h`, anchored bottom, drifting `-mistDrift + drift * 0.036w`).
  7. Top sky vignette (`#030814` 48% → transparent at 20% height).
- **World 2 Backdrop Layers (back → front):**
  1. Deep void-to-amethyst gradient + 3 radial nebula washes.
  2. **Cosmic Astrolabe & Orbits:** Full-screen crosshairs, outer astrolabe rings (`R = 0.445w` and `0.94R`), 4 tilted concentric ellipses rotated `-13.5°` + 1 counter-tilted ellipse at `-6.0°`, 2 glowing starlight nodes orbiting smoothly, and 12 twinkling constellation stars.
  3. Floating monoliths with gentle sinusoidal hover: distant `w2_bg_spire_monolith` (`0.34h`, alpha `0.26`), left `w2_bg_spire_monolith` (`0.50h`, alpha `0.72`), twin portal islands (`w2_bg_portal_ring` `0.40h` + `w2_bg_portal_pad` `0.29h`) connected by an animated quadratic Bezier stream of **14 shimmering quantum motes**, and lower-right `w2_bg_arch_monolith` (`0.54h`, alpha `0.84`).
- **Path Link Gating Rule (Important!):**
  - Wide luminous 3D `HOLO_BRIDGE` is **ONLY** rendered when `isNextLevelUnlocked` (`toNode.state !== 'LOCKED'`).
  - On World 2, locked/upcoming links render as sleek **quadratic Bezier curved violet filaments** (`#B46EFF`, alternating perpendicular bow `±0.115 * dist`).
  - On World 1, `+Axis B` rising turns use `w1_stair_segment` (flipped horizontally for `AXIS_B_UP_LEFT` / `AXIS_B_DOWN_RIGHT`), upper `+Axis A` stretches (`i >= 8`) use steel walkways, and locked early links use thin slate energy beams.
- **Selected Pillar Expanding Diamond Frame:**
  - Expanding isometric diamond centered on `item.center`: `expand = 1.22 + pulsePhase * 0.66`, `capDiamondRy = worldId === 1 ? rx * 0.595 : ry`, alpha `(1 - pulsePhase) * 0.90`.
- **Interactions:**
  - Pointer drag / touch swipe / mouse wheel smoothly updates `cameraPos` with exponential decay inertia.
  - Clicking an unlocked pillar selects it (and focuses camera); clicking the already-selected pillar OR tapping the bottom-right `PLAY LEVEL N` CTA launches `GameplayScene`.
  - Clicking a locked pillar shakes horizontally (`[-10, 10, -7, 7, -4, 3, 0]` px) and shows the unlock toast (`"Complete Level X-Y to unlock"`).

---

## 5. Gameplay Scene Specification (`GameplayScene`)

### 5.1 Responsive Board Layout (`GridCanvasRenderer.kt`)
- Compute bounding box `minX..maxX`, `minY = Math.min(0, ...ys)..maxY`.
- Safe margins: `horizontalPad = w * 0.16`, `verticalPad = maxY >= 10 ? 0.145h : maxY >= 6 ? 0.17h : 0.21h`.
- `verticalScale = maxY >= 10 ? 0.54 : maxY >= 8 ? 0.60 : maxY >= 6 ? 0.70 : 0.94`.
- `cellSize = clamp(Math.min(availW / cols, availH / ((rows - 1) * verticalScale + 1.25)), 8, w * 0.088)`.
- `rowPitch = cellSize * verticalScale`.
- Center board with slight downward offset `+0.02h` (+ screen shake on Paradox defeat).

### 5.2 Board Render Layers (back → front)
1. Dashed quantum portal link lines connecting each `TeleportPair` (`A ↔ B`) in its pair color.
2. Permanent 2.5D beveled floor slabs (top plane + shaded front face) & one-way golden chevron slabs.
3. Inactive roads: dashed hollow wireframe when OFF (Orange for primary, Magenta for secondary); solid luminous energy bridge when ON.
4. Pressure plates: recessed diamond/pad glowing brightly when pressed.
5. 3D metallic vertical ladders spanning exact `ladderSegments` (or legacy column spans) with side rails & rungs.
6. Spinning quantum portal rings (`PortalPair 1/2/3` colors) + faceted rotating emerald Goal prism.
7. Entities with smooth tween motion (~120–160ms easing; warp dissolve/reappear animation when `warpEntry != null`):
   - **Player:** Luminous hollow cyan-framed cube with white core (matching `crest_player_cube` style) + subtle idle hover.
   - **Shadow:** Dark obsidian/violet translucent mirror cube (`#2B193D` / `#9D4EDD`) with trailing ghostly particles.
8. Active Step Hint indicator: pulsing golden directional chevron floating beside the Player (or flashing the Undo button when `stepHint.needsUndo === true`).
9. Paradox Collision VFX (crimson shockwave + brief camera shake) & Victory Burst VFX (emerald radial burst).

### 5.3 Input & HUD
- **Controls:**
  - Desktop keyboard: `ArrowUp/Down/Left/Right` & `W/A/S/D` for movement, `Z` / `Backspace` for Undo, `R` for Restart, `H` for Hint, `Esc` for Level Select.
  - Touch / Mouse: Swipe anywhere on the board (40px threshold) + translucent bottom-left / bottom-right **D-Pad** (48px+ hit targets).
- **Top HUD:**
  - Level badge (`W1-1 • Two-Floor Sync`), K-step crimson recording/playback timeline bar showing recorded direction arrows (`← → ↑ ↓`) and current playback cursor, plus top-right icon buttons: **Hint (with remaining count badge)**, **Undo**, **Restart**, **Levels Menu**.
- **Modals:** Victory (Replay / Next Level), Defeat (Undo 1 Step / Retry), Settings (Language VI/EN, SFX toggle, Ambient toggle, Hints balance + `+1 AD` chip, Privacy Options if UMP requires it, Reset Progress), How-To-Play (4 concise bullets from `i18n.json`), and Watch Rewarded Ad modal.

---

## 6. Web Audio API Procedural Sound Engine (`audioService.ts`)

Port the acoustic design of `audio/EchoSoundEngine.kt` using **Web Audio API** (zero external `.mp3`/`.wav` downloads required!):
- **Lazy AudioContext Unlock:** Resume `AudioContext` on the first user pointer/key gesture (required by Safari/Chrome/Mobile WebViews).
- **Musical Tuning:**
  - World 1: **D Dorian** pentatonic step motif (8-step cycling phrase)
  - World 2: **E Lydian** crystalline pentatonic step motif (8-step cycling phrase)
- **Stereo Panning:** Map entity grid X coordinate across `[-0.85, +0.85]` using `StereoPannerNode`.
- **Shared Reverb Bus:** Synthesize a procedural stereo stone-chamber impulse response (`ConvolverNode`) with per-SFX reverb send gain (`0.24..0.74`) + master `DynamicsCompressorNode` soft limiter.
- **SFX Set:** `playUiClick`, `playStep`, `playClimb(isUp)`, `playShadowSpawn`, `playDrop`, `playPlate`, `playTeleport` (210ms vacuum implosion at `entryPan` → 28ms silence gap → hollow pop at `exitPan`), `playParadox`, `playAbyss`, `playVictory`, `playUndo`, `playRestart`.
- **Ambient Bed:** Subtle generative drone/pad smoothly crossfading between World 1 & World 2 when `isAmbientEnabled === true`, automatically fading out and suspending on `document.visibilitychange` (`hidden`).

---

## 7. Cross-Platform Ads, Persistence & Localization

### 7.1 Unified Rewarded Ad Adapter (`src/services/adService.ts`)

Keep all monetization behind one clean interface so the exact same game code runs on **Web** and **Capacitor Android/iOS**:

```ts
export type RewardedAdState = 'LOADING' | 'READY' | 'SHOWING' | 'UNAVAILABLE';

export interface AdService {
  initialize(): Promise<void>;
  getState(): RewardedAdState;
  onStateChange(cb: (state: RewardedAdState) => void): () => void;
  preloadRewarded(): Promise<void>;
  showRewarded(): Promise<{ earnedReward: boolean }>;
  isPrivacyOptionsRequired(): boolean;
  showPrivacyOptionsForm(): Promise<void>;
}
```

#### A. Capacitor Mobile Implementation (`Capacitor.isNativePlatform() === true`)
- Package: **`@capacitor-community/admob`**
- **Consent (UMP / GDPR):**
  1. Call `AdMob.requestConsentInfo()` on launch.
  2. If `consentInfo.isConsentFormAvailable && status === 'REQUIRED'`, call `AdMob.showConsentForm()`.
  3. Expose `isPrivacyOptionsRequired` to show the *"Ad Privacy Options"* button in Settings.
  4. Initialize `AdMob.initialize({ initializeForTesting: import.meta.env.DEV })` only once consent permits ad requests.
- **AdMob IDs (Environment Variables — NEVER hardcode live production IDs in git):**
  - Android Test App ID (current repo): `ca-app-pub-3940256099942544~3347511713`
  - Android Test Rewarded Unit ID (current repo): `ca-app-pub-3940256099942544/5224354917`
  - iOS Test Rewarded Unit ID: `ca-app-pub-3940256099942544/1712485313`
  - Read live IDs via `import.meta.env.VITE_ADMOB_REWARDED_ANDROID` / `VITE_ADMOB_REWARDED_IOS` with automatic fallback to Google's official test IDs in `DEV`.
- **Reward Flow:** Call `AdMob.prepareRewardVideoAd({ adId })` on init & after every dismissal; on `showRewarded()`, wait for `RewardAdPluginEvents.Rewarded` and `RewardAdPluginEvents.Dismissed` before resolving `{ earnedReward }`, then immediately call `prepareRewardVideoAd()` again.
- **Android Manifest Tip:** In Capacitor's `android/app/src/main/AndroidManifest.xml`, add the AdMob `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" ... />`, and if targeting emulators without AdServices, keep the `tools:node="remove"` entries for `ACCESS_ADSERVICES_*` if needed to avoid `onNullBinding` log errors.

#### B. Web Browser Implementation (`Capacitor.isNativePlatform() === false`)
- **Production Web (Optional):** If `window.adBreak` (Google H5 Games Ads / AdSense for Games) is loaded on the page, invoke:
  ```ts
  window.adBreak({
    type: 'reward',
    name: 'extra_step_hint',
    beforeReward: (showAdFn) => showAdFn(),
    adViewed: () => resolve({ earnedReward: true }),
    adDismissed: () => resolve({ earnedReward: false }),
    adBreakDone: (info) => { /* fallback resolve if no fill */ }
  });
  ```
- **Dev / Local Web Fallback:** Render the built-in 5-second **Sandbox Preview Modal** (localized via `debugTestAd*` keys in `i18n.json`) allowing instant testing of the `+1 Hint` reward loop without a live ad fill.

### 7.2 Persistence (`src/services/storageService.ts`)

Use `@capacitor/preferences` when `Capacitor.isNativePlatform()`, else `window.localStorage`, storing a single JSON payload under key `echo_shadow_progress_v1`:

```ts
export interface SavedEchoProgress {
  currentLevelIndex: number;          // default 0
  completedLevelIds: number[];        // default []
  bestStepsByLevel: Record<number, number>; // default {}
  isSoundEnabled: boolean;            // default true
  isAmbientEnabled: boolean;          // default true
  hintCount: number;                  // default 3
  languageCode: 'vi' | 'en' | null;   // default auto-detect navigator.language
}
```

### 7.3 Localization (`phaser-migration/data/i18n.json`)

Load `i18n.json` directly. Auto-detect default language (`navigator.language.toLowerCase().startsWith('vi') ? 'vi' : 'en'`) if `languageCode` is `null`, and allow instant live switching in Settings without reloading the scene.

---

## 8. Capacitor Packaging Quick Reference

```bash
npm install phaser @capacitor/core @capacitor/preferences @capacitor-community/admob
npm install -D vite typescript vitest @capacitor/cli @capacitor/android @capacitor/ios

# Build web bundle & sync native wrappers
npm run build
npx cap add android
npx cap add ios
npx cap sync
```

In `capacitor.config.ts`:
```ts
import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.aistudio.echoshadow.vpxkqm',
  appName: 'Echo Shadow',
  webDir: 'dist',
  server: { androidScheme: 'https' }
};

export default config;
```

---

## 9. Mandatory Verification Checklist (Definition of Done)

Before declaring the TypeScript + Vite + PhaserJS build complete, verify **all** items below:

1. **40-Level Mathematical Proof (Vitest — BLOCKING):**
   - Load `public/data/levels.json` in `src/tests/allLevels.test.ts`.
   - For every single level (`id` 1..40), run `level.solution` step-by-step through `GameManager.executeTurn(dir)`:
     - Every intermediate move returns `moved === true` and `status === 'PLAYING'`.
     - The exact final move reaches `status === 'VICTORY'` and `playerPos` equals `level.goal`.
2. **Engine Edge-Case Tests (Vitest):**
   - Level 7 Sky Bridge Mutation (Player holds lower switch so Shadow walks across `(2,2)` instead of falling).
   - Level 9 Vault Rug-Pull (Player steps off switch at Step 11, dropping stationary Shadow into `(4,2)`).
   - Undo & Restart restore exact `stepCount`, `playerPos`, `shadowPos`, `recordedDirections`, and `moveHistory`.
   - `HintEconomy` starts at `3`, deducts `1` once per step, grants `+1` on ad reward, and sets `needsUndo = true` after a divergent move.
   - `LevelProgression` locks Level 2 until Level 1 is cleared and unlocks World 2 upon clearing Level 20.
3. **Visual & UX Verification in Browser:**
   - All 26 sprites load with zero 404s or misaligned anchors (level numbers sit dead-center inside pillar top diamonds; expanding cyan/gold diamond aligns on selected pillar).
   - World 1 shows large landmarks, opposing drifting blue-grey fog layers, and scattered ruined stone pillars without cluttering extra stairs.
   - World 2 shows cosmic astrolabe + tilted orbital ellipses, 14-particle portal stream, smoothly bobbing islands, curved violet threads on locked links, and wide glowing holo-bridges **only** on unlocked links.
   - Keyboard (`WASD`/Arrows/`Z`/`R`/`H`), swipe gestures, on-screen D-pad, EN/VI language toggle, Web Audio synth, and Watch-Ad hint reward flow all work smoothly.
4. **Production Build:** `npm run build` compiles with zero TypeScript or Vite errors and `npx cap sync` succeeds cleanly.
