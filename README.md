# Fists of Rage

> **Start here (2026-12-31):** the game is being rebuilt in Unity for the Galaxy Z Fold7 and Quest 3.
> Follow `docs/GAME_DESIGN.md` and `docs/REBUILD_BRIEF.md`; fighter numbers are in `design/fighters.json`.
> AI tools: read `docs/AI_TEAM_BRIEF.md` first. Research and advise before building.
> The Android v1.5.0 app described below is the old version, kept for reference. Where they disagree, those files win.

**Original-fighter tabletop AR fighting game for the Galaxy Z Fold7.**

Point your phone at a table, tap the four corners of your arena, lock it
down — and two 3D fighters battle on a solid ground slab sitting on your
real table. Best-of-3, health bars, 99-second timer, energy specials,
old-school touch controls. Every fighter, model, and line of code is
original.

![Fighter select — KAIRO and VEXA as 3D models](docs/media/01-v12-launch.png)
![Live fight on the locked slab](docs/media/04-fight.png)

*Screenshots from the actual app running in an Android emulator
(v1.2). Recorded gameplay footage (genuine screenrecord of the running
game, slow-motion emulator capture — proves function, not performance)
ships with the release assets.*

## Status — straight talk

Current build: **v1.5.0** (2026-12-26, versionCode 8 — character upgrade
v2: sculpt layer on all six models, faces/muscle/layered clothing/hair
strands/fingers, 9,044–13,632 tris under the 15k cap, two-light Canvas
renderer with rim + contact shadow; package unchanged, installs over
v1.4.0). Still procedural low-poly below the production sheets.
Emulator-verified: installs,
launches, plays select → placement → locked arena → live fight, no
crashes. **Not yet tested on a real Fold7** — that install is the first
real-hardware test.

What works now:

- Pick your fighter and a CPU opponent from six originals — KAIRO, VEXA,
  BRAM, SOLA, NYX, ORIN — each with distinct HP/speed/power
- Live rear-camera view; tap four set points **A-B-C-D** on your table to
  define the arena, or lock the default arena
- Solid ground slab with glowing edge and grid; fighters stand and fight
  on it; gyro parallax for placement feel
- Best-of-3 fight: ROUND/FIGHT/K.O. banners, health bars, 99s timer, win
  pips, energy meter; move / jump / block (chip damage) / punch / kick /
  energy projectile; multi-touch; CPU that approaches, blocks, jumps, and
  fires specials
- All six fighters fight as real bundled 3D models (select + fight,
  player and CPU), with Tor's locked HP/speed/power stats
- **Import your own fighter:** render a character in Meshy AI / Krypto,
  export GLB, import it in-app and fight as your own model
- Folded and unfolded layouts; resize live mid-fight
- Camera permission only. No internet, no accounts, nothing leaves the
  phone

Honest limits:

- **Not ARCore yet.** Placement is camera preview + four taps + gyro
  parallax — the arena does not truly world-lock when you walk around
  the table. True ARCore anchoring is on the roadmap.
- Models are low-poly and flat-shaded; GLB textures aren't rendered yet,
  so a textured Meshy export looks plainer in-app than in Meshy
- No skeletal animation — rigged models move as one body (bob, lunge,
  lean, KO fall)
- No sound yet. CPU opponent only — no two-player yet

## How to play

1. Install the APK (allow "install from this app" once if Android asks),
   open it, allow camera.
2. Pick your fighter, then the CPU fighter.
3. Point the camera at your table or desk. Tap the four corners of the
   fighting area — **A** back-left, **B** back-right, **C** front-right,
   **D** front-left — or lock the default arena.
4. **LOCK ARENA & FIGHT.** Controls: ◀ ▶ hold to move, **JMP** jump,
   **BLK** hold to block, **PUN** punch, **KCK** kick, **SPC** energy
   projectile (costs half your energy meter).
5. First to win 2 rounds takes the match.

Want your own fighter in the arena? Render it in Meshy/Krypto, export a
single-file **GLB** (remesh to ≤15,000 triangles for the current
renderer), tap **Import my Meshy/Krypto GLB** on the select screen, and
fight. Base colours render; textures don't yet.

## Build from source

Dependency-free pure Java — no Gradle, no AndroidX, no downloads. You
need JDK 17 and Android SDK 34 (build-tools 34.0.0, platform android-34).

```bash
cd android-app
bash build.sh
# → build/tabletop-ar-fighter.apk (debug-signed, verified, SHA-256 printed)
```

`build.sh` currently expects the toolchain at `~/workspace/android-build/`
(`jdk/` + `sdk/`); adjust `AB` at the top of the script for your machine.
Install with `adb install -r build/tabletop-ar-fighter.apk`
(minSdk 26 / Android 8.0+, targetSdk 34).

Architecture in two files: `MainActivity.java` (camera, placement, fight
logic, CPU AI, Canvas software-3D rendering) and `GlbModel.java`
(dependency-free GLB parser). See `AGENTS.md` for the full code map,
emulator setup, and project rules; `docs/FISTS_OF_RAGE_PRODUCTION.md` for
the complete production record; `BUILD_BRIEF.md` for what's next.

## Roadmap

1. Fold7 on-device test + bug fixes (slab bounds, title, UI overlap)
2. Meshy/Krypto hero renders from the fighter sheets
3. GLB texture/PBR rendering (OpenGL ES)
4. Skeletal animation
5. Sound — original synth hits and announcer
6. True ARCore world-lock — walk around the table, arena stays put
7. Two-player over local Wi-Fi
8. Quest 3 headset build

## Fighters

| Fighter | Status |
|---|---|
| **KAIRO** — teal/black, energy-projectile striker | 3D model in game |
| **VEXA** — silver ponytail, crimson/black, high-kick specialist | 3D model in game |
| **BRAM** grappler · **SOLA** rushdown · **NYX** counter · **ORIN** kicker | 3D models in game since v1.3.0 |

![KAIRO vs VEXA — render of the actual game model files](assets/fighters/versus-model-proof.png)

*Offscreen render of the bundled GLB model files themselves — that's
exactly what the in-game models look like. Four-angle target sheets for
all six fighters are in `assets/fighters/`; the gap between sheet quality and
current low-poly models is the known next jump (Meshy renders + texture
rendering).*

---

*Fists of Rage is an original work. All fighters, art, and code are
original — no assets from any commercial game. Built for Tor's Galaxy
Z Fold7; Quest 3 lane to follow.*

## Babylon.js web game + AR/XR (2026-12-26)

A Babylon.js web build now exists alongside the Android app: all six
fighters, arena world, best-of-3, CPU AI, per-fighter specials, combo
counter, procedural PBR materials, tracer/burst/shockwave effects,
power-scaled knockback physics, announcer voices, touch + keyboard,
and a WebXR tabletop AR/VR mode. Combat tests 151/151, WebXR logic
tests 61/61, independently verified.

See `docs/VISUAL_BIBLE.md` (how each character/scene should look,
target vs actual), `docs/CLAUDE_CODE_HANDOFF.md` (production pipeline
and tool setup), `docs/WEBXR_TEST_SCRIPT.md` (Fold7/Quest test steps),
`docs/VIDEO_GENERATION_SPEC.md` (generator prompts + acceptance),
`docs/CLAUDE_CODE_STACK_SETUP.md` (Claude Code/stack setup),
`docs/RENDER_PIPELINE_REFERENCE.md` (exact render pipeline:
sheet → model → rig → materials → effects → Babylon/WebXR),
`docs/EMULATED_RENDER_SPECS.md` (actual emulated v1.5.0 vs honest
real-time estimate vs target — specs, setup, gap table), and
`docs/target-refs/` — polished target renders showing the quality
standard. **Target renders are not screenshots**; current models are
low-poly below that standard, and WebXR is not yet device-verified.
