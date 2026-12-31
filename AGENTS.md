# AGENTS.md — Fists of Rage

> **Start here (2026-12-31):** the game is being rebuilt in Unity for the Galaxy Z Fold7 and Quest 3.
> Follow `docs/GAME_DESIGN.md` and `docs/REBUILD_BRIEF.md`; fighter numbers are in `design/fighters.json`.
> AI tools: read `docs/AI_TEAM_BRIEF.md` first. Research and advise before building.
> The hard boundaries and proof standard below still apply. The Java build steps are for the old app. Where they disagree, those files win.

Agent instructions for this repository. Read this before touching anything.
Full project record: `docs/FISTS_OF_RAGE_PRODUCTION.md` (the production
bible). Next work queue: `BUILD_BRIEF.md`. Repo layout: `REPO_SETUP.md`.

## Project identity

**Fists of Rage** is Tor's custom **phone augmented-reality tabletop
fighting game** in the old-school Street Fighter II style: two original 3D
fighters battle on a solid ground slab placed on a real table/desktop
through the phone camera. Best-of-3, health bars, 99-second timer, energy
specials, touch controls, CPU opponent.

- **Owner:** Tor (GitHub `wilzon409`). This is his game; he is the final
  judge of quality. Passing your own checks is necessary, never acceptance.
- **Target device:** Samsung **Galaxy Z Fold7** — folded (cover screen,
  compact arena + thumb controls) and unfolded (inner screen, bigger arena
  and buttons), live resize mid-fight. **Not** his older S23; he corrected
  that himself on 2026-12-22. Older projects scoped to the S23 stay scoped
  there; this one does not.
- **Form factor:** installable **Android phone app**, not a PC workflow and
  not only a web space. Tor selects the area with the phone camera and the
  fighting scene loads there.
- **Later lane:** Meta Quest 3 headset build, once phone AR lock is real.
  Not started.
- **Package / identity (current):** package `com.tor.tabletopfighter`
  (unchanged — preserves install-over), in-app title **"FISTS OF RAGE
  v1.3.0"**, launcher label "Fists of Rage". Title-only rebrand (D4(a))
  settled and shipped in v1.2.1 on 2026-12-25; package rename would break
  install-over and is not planned.

## Hard boundaries — do not cross, do not relitigate

1. **Original fighters only.** All six fighters, art, sounds, and code are
   original. Nothing from Capcom or any commercial game: no decompiling
   Tor's uploaded Street Fighter II APK, no ripped/downloaded/modelled
   Capcom characters, moves, animations, or sounds — **including renamed,
   rebranded, or "one syllable changed" versions** ("Chump Fighting" was
   proposed 2026-12-24 and declined; non-commercial use does not change
   this). Tor's own Meshy/Krypto renders are the quality path.
2. **Separate projects stay separate.** Fists of Rage has nothing to do
   with **Nightglass** (Tor's Unreal espionage FPS), the **Pokémon Gen 1
   rebuild**, or **BayBlocks**. Never mix their content, characters, or
   assets into this repo, or this game's into theirs.
3. **Proof standard.** Evidence is recorded footage/screenshots **from the
   running game** — emulator screenrecord, real screenshots, logcat.
   Never generated/AI video, never a screenshot slideshow passed off as
   footage, never a target render passed off as gameplay. Target art is
   labelled "target" in the same message. Tor's words: *"actual visual
   footage of it being played specifically that is from the game. Not a
   video creation."*
4. **Honest limits in every delivery.** State what the build does NOT do
   in the same message as the delivery, plainly, once. Never affirm a
   capability from Tor's leading question ("it locks in place, right?")
   before checking what the build actually does. On 2026-12-24 table-lock
   was overstated and had to be corrected in the same call — do not repeat
   that pattern.
5. **Never claim ARCore / world-lock / walk-around** until it is built and
   shown in footage. Current placement is camera preview + four tapped
   corners + gyro parallax. Walking around the table will not keep the
   arena perfectly anchored.
6. **Never claim Fold7-tested** until Tor confirms he installed and ran
   it. As of 2026-12-25 he has not reported installing any version.
   Emulator evidence proves function, not performance or real-camera feel.
7. **Do not create or push to Tor's GitHub repos without his explicit
   go.** For this repo Tor gave that go on 2026-12-25 and created
   `wilzon409/Fists-of-rage` himself (currently **public**, against the
   D2 private default — flipping visibility is Tor's settings call, do
   not do it unilaterally). Merges, releases, and any write to his other
   repos still need his go (BayBlocks rule: read-only copy, nothing back
   into the real repo unless he says so).
8. **Silence is not acceptance.** If Tor doesn't reply to a delivery, do
   not re-send it, do not record it as approved, do not chase a verdict.

## Current state (2026-12-26, verified against disk)

| Version | Date | Size | What |
|---|---|---|---|
| v1.0 | 2026-12-22 | 29,149 B, versionCode 1 | First APK: select, four-corner placement, slab, best-of-3 fight, CPU, drawn placeholder fighters, GLB import stub (verify only) |
| v1.1 | 2026-12-24 | 37,341 B, versionCode 2 | GLB import **renders** the imported model as the player; test-fighter.glb shipped alongside |
| v1.2 | 2026-12-24 | 156,248 B, versionCode 3 | KAIRO + VEXA bundled as real 3D GLB models (select + fight, player and CPU); other four still drawn figures; Meshy import still overrides player |
| v1.2.1 | 2026-12-25 | 156,248 B, versionCode 4 | Title-only rebrand: in-app title "FISTS OF RAGE v1.2.1", launcher "Fists of Rage", stale v1.1 label fixed; package unchanged, installs over v1.2. SHA-256 `8445591b0f0e1dbf5d5eca197fc525cf59ea78d50c7e3df54e3f45568957e999` (stored artifact). Build-verified from staged tree; not emulator-verified (title-only change) |
| v1.2.2 | 2026-12-25 | 156,248 B, versionCode 5 | Slab bounds clamp (fighter centres 0.20–0.80 of slab, final guard after separation/knockback) + placement BACK/title overlap fix; title "FISTS OF RAGE v1.2.2"; package unchanged, installs over v1.2.1. SHA-256 `71c9b5f055bea073b6797472ea0c4e62271336a6652ce8867922b7a2599c9919`. Emulator: install-over Success, placement screenshot clear at 720px, genuine screenrecord pressure segment (timer 99→91 in screenshots, fighters on-slab at left bound); full-round footage gate NOT yet met (slow TCG emulator) — drift stays OPEN below |
| v1.3.0 | 2026-12-25 | 394,059 B, versionCode 6 | All six fighters bundled as 3D GLB models (BRAM/SOLA/NYX/ORIN wired select + fight, player and CPU; drawn figures fallback only) + Tor locked stats applied (KAIRO 100/1.00/1.00, BRAM 130/0.70/1.40, SOLA 80/1.40/0.80, NYX 95/1.20/1.00, ORIN 100/1.00/1.05; VEXA 90/1.25/1.00 assigned pending Tor confirmation, not locked); title "FISTS OF RAGE v1.3.0"; installs over v1.2.2. SHA-256 `0a9edd803b8ddb802cffe4c02d5158fa9c327bde98a4b6bdc136b2125eba8209`. Emulator evidence in `v1.3.0-evidence/`; drift full-round gate still OPEN |
| v1.4.0 | 2026-12-26 | 652,107 B, versionCode 7 | Character polish production pass: all six GLBs rebuilt with definition-accurate detail parts + smoother tessellation (KAIRO 7,036 / VEXA 7,120 / BRAM 8,316 / SOLA 4,824 / NYX 7,200 / ORIN 8,316 tris, under 15k cap), proof-rendered lineup + turnarounds from GLB files, parser-verified; Canvas renderer backface culling + menu loop-rate fix (first polish cut ANR'd the TCG emulator on select — fixed and re-verified); stats unchanged (VEXA still assigned, not locked); title "FISTS OF RAGE v1.4.0"; installs over v1.3.0. SHA-256 `00f8222f696e180182fcdc6fe009bf23ff9304fbad04e95f46ab2b14ed09821d`. Emulator evidence in `v1.4.0-evidence/`; drift full-round gate still OPEN |
| **v1.5.0 (current build; release pending)** | 2026-12-26 | 1,000,267 B, versionCode 8 | Character upgrade v2 (`tools/upgrade_fighters_v2.py`): sculpt layer over v1.4.0 — higher tessellation, muscle masses, layered clothing shells with shade-variant colors, hair strands, full faces (brows/nose/mouth/ears/jaw; NYX masked brow band + cloak folds), fingers, shoe detail; KAIRO 12,764 / VEXA 12,504 / BRAM 13,632 / SOLA 9,044 / NYX 10,280 / ORIN 12,948 tris, under 15k cap, parser-verified sampled=false, lineup + turnarounds re-rendered from GLBs; Canvas renderer two-light rig (key+fill+rim) + contact shadow; stats unchanged (VEXA still assigned, not locked); SFX NOT wired (Tor: tweak first); title "FISTS OF RAGE v1.5.0"; installs over v1.4.0. SHA-256 `21ff449fb35a6fdab21784c35c2a421d738de7a6fa243c7d7dae542bb1ece406`. Emulator evidence in `v1.5.0-evidence/`; drift full-round gate still OPEN; GitHub push pending Tor explicit go (v1.4.0 card declined) |

- All versions: minSdk 26, targetSdk 34, **CAMERA permission only** — no
  internet, no accounts, nothing leaves the phone. Debug-signed (v2+v3),
  same key, each installs over the previous.
- **Emulator-verified 2026-12-24/25:** v1.1 and v1.2 install (`adb install
  -r` → Success), launch, and play through select → placement → locked
  arena → live fight; no crashes in logcat; genuine screenrecord footage
  captured. Full report: `docs/EMULATOR_TEST.md`.
- **Roster:** all six fighters have four-angle production sheets +
  bundled low-poly GLBs, polished v1.4.0 (KAIRO 7,036, VEXA 7,120,
  BRAM 8,316, SOLA 4,824, NYX 7,200, ORIN 8,316 tris), wired select + fight since
  v1.3.0. Sheets approved by Tor 2026-12-25 (Workstream A); models
  built/proof-rendered/parser-verified (Workstream B). Locked stats in
  `FIGHTER_DEFINITIONS.md`; VEXA numbers assigned pending Tor
  confirmation.
- **Quality gap (state it plainly):** sheets match the target render;
  bundled GLBs are stylized low-poly, flat-shaded base colours, no
  textures/faces/hair detail, baked poses — roughly PS1/early-PS2 level,
  a plainly visible gap below the sheets. Biggest jump = Meshy/Krypto
  image-to-3D from the sheets (import path already renders it), then
  texture rendering + rigging/animation.
- **Limits:** not ARCore (no plane detection/world-lock); GLB textures
  ignored; rigged models in bind pose, whole-body procedural motion only;
  no sound; no two-player (CPU only); untested on Fold7 hardware.

## Architecture

Dependency-free pure Java. No Gradle, no AndroidX, no external libraries —
Gradle plugin downloads stall in this environment, which is also why
ARCore (an external dependency) is not in yet.

```
android-app/
├── AndroidManifest.xml        package, versionCode, CAMERA, fullSensor,
│                              configChanges for fold/unfold live resize
├── build.sh                   the whole build (see below)
├── res/drawable/ic_launcher.xml
├── (no assets/ dir — build.sh stages GLBs from ../assets/fighters/,
│                              single canonical copy, D6 dedupe applied 2026-12-25)
└── src/com/tor/tabletopfighter/
    ├── MainActivity.java      ~1,095 lines — the whole app
    └── GlbModel.java          477 lines — GLB parser + model
```

- **`MainActivity.java`** — camera2 rear-camera preview
  (`CameraManager`/`CameraDevice`), four set points A-B-C-D tapped on the
  table (A back-left, B back-right, C front-right, D front-left; 5th tap
  restarts; or lock default arena), solid ground slab with glowing edge +
  grid + P1/P2 spawns, "LOCK ARENA & FIGHT", `SensorManager` gyro
  parallax (code comment: *"parallax offsets (px), fallback not
  world-lock"*), game loop, Canvas rendering, fight logic (best-of-3,
  ROUND/FIGHT/K.O. banners, health bars, 99s timer, win pips, energy
  meter, SPC projectile costs half meter, BLK hold with chip damage),
  CPU AI (approaches, attacks in range, blocks, jumps, fires specials),
  multi-touch controls (◀ ▶ hold-move, JMP, BLK, PUN, KCK, SPC),
  camera-denied fallback (fight runs on dark backdrop), GLB import UI.
- **`GlbModel.java`** — dependency-free GLB parser: header/JSON/BIN
  chunks, scene node tree with TRS/matrix transforms, POSITION accessors
  (float32), indices uint8/16/32 or non-indexed, bufferView/accessor
  offsets and strides, per-triangle material `baseColorFactor`. Model
  normalized (centred XZ, feet at ground, scaled to fighter height).
  **15,000-triangle cap** — heavier models stride-sampled down, status
  line says so. 80 MB file cap; external `.bin`/sparse accessors rejected
  with on-screen error. Import is player-side only, session-only.
- **Rendering:** Android Canvas, software 3D pipeline (projection,
  painter's-algorithm depth sort, flat shading, fixed light, 3/4 profile
  flipping with facing). No OpenGL ES yet — that is why the triangle cap
  exists and why textures/animation are a renderer upgrade, not a tweak.
- **Fighter motion:** whole-body procedural — idle bob, jump, punch/kick
  lunge + lean, block crouch, hit flash, special glow, KO fall. Bundled
  KAIRO/VEXA poses are baked into the GLBs.

## Build and test — commands that actually work here

Toolchain lives at `~/workspace/android-build/` (Temurin JDK 17 in `jdk/`,
Android SDK 34 in `sdk/`). `build.sh` hardcodes those paths via
`$HOME/workspace/android-build`.

```bash
# Build (javac + d8 + aapt2, debug-signs, verifies, prints SHA-256)
cd android-app && bash build.sh
# → build/tabletop-ar-fighter.apk

# Install over existing (same signing key)
~/workspace/android-build/sdk/platform-tools/adb install -r build/tabletop-ar-fighter.apk

# Grant camera without tapping through UI
adb shell pm grant com.tor.tabletopfighter android.permission.CAMERA

# Crash check
adb logcat | grep -iE "FATAL|AndroidRuntime|com.tor.tabletopfighter"
```

Notes:
- `build.sh` regenerates `debug.keystore` if missing — **a fresh keystore
  breaks install-over** for Tor's existing install. Never commit
  `debug.keystore`; never delete the working copy without flagging it.
- Bump `versionCode`/`versionName` in `AndroidManifest.xml` **and** the
  in-app title label together (the v1.1-title bug came from bumping one).
- GLB parser is unit-testable on desktop JVM (no Android deps in
  `GlbModel.java`): compile it standalone and feed it test GLBs —
  interleaved-stride, uint32-index, over-cap (51,200-tri → sampled), and
  corrupt-input cases were all verified this way for v1.1.

### Emulator (the combo that works on this VM)

No `/dev/kvm` here; emulator 37.x refuses x86_64 without KVM and ARM64 on
x86 hosts; sdkmanager downloads fail through the proxy (curl-fetch from
dl.google.com instead). Working combo: **emulator 30.7.3 + API 28 x86_64
under TCG**. AVD `tabletop` (720×1280, 1536 MB, 2 cores) at
`~/.android/avd/tabletop.avd`.

```bash
~/workspace/android-build/sdk/emulator-old/emulator/emulator \
  -avd tabletop -no-window -no-audio -no-boot-anim -no-snapshot \
  -gpu swiftshader_indirect -memory 1536 -cores 2 -no-accel \
  -qemu -icount shift=2,sleep=off

adb wait-for-device
adb install -r <apk>
adb shell pm grant com.tor.tabletopfighter android.permission.CAMERA
adb shell am start -n com.tor.tabletopfighter/.MainActivity
adb exec-out screencap -p > shot.png

# Genuine gameplay footage (170 s guest-time limit per recording;
# guest time runs ~3× slower than wall time under TCG, ~0.6 fps capture —
# proves function, not performance; label any sped-up version as such)
adb shell screenrecord /sdcard/gameplay.mp4
adb pull /sdcard/gameplay.mp4

adb emu kill   # shut down cleanly
```

API 30 image watchdog-looped under TCG — do not retry it. Drive the flow
with `adb shell input tap/swipe` and screenshot each stage: select → CPU
select → placement → lock → fight (timer/health visibly changing).

## Conventions

- **Verify before presenting:** read screenshots, ffprobe footage, count
  files, recompute hashes. Never claim a file/build exists without
  checking disk. APK SHA-256s for v1.0/v1.1/v1.2/v1.2.1 are in the production
  bible §2 — recompute after any rebuild.
- **Label evidence honestly:** target art = "target"; offscreen model
  renders = "render of the model file"; emulator footage = "emulator,
  slow-motion, function not performance"; sped-up footage labelled with
  the factor; concatenated recordings disclose the join.
- **Version discipline:** every delivered APK gets versionCode+1, matching
  versionName and in-app title, installs over the previous, and a build
  log entry (size, SHA-256, what changed, what was verified, limits).
- **Fighter assets:** four-angle production sheet first (front / 3-4 /
  side / back, one image, target quality), then model. Bundled/imported
  GLBs: single file, ≤15,000 tris (remesh Meshy exports toward the cap),
  feet at ground origin, centred XZ. Current bundled models are
  ~3.5–4k tris.
- **Docs:** update `docs/ANDROID_APP.md` (build log) and the production
  bible when state changes; record decisions with dates. The Fists of
  Rage space (slug `fists-of-rage`) mirrors status/pipeline — keep it in
  sync when you change either.
- **Tone with Tor:** short, casual, direct. Execute concrete briefs fast;
  don't re-ask settled questions; a terse redirect ("Redo", "More
  realistic") means adjust the same anchored work, not re-specify. If a
  voice note garbles, quote what was caught and ask him to repeat that
  part — never bluff.

## Known bugs (found 2026-12-24/25 emulator test)

1. **Slab-edge drift — OPEN.** Not fixed in v1.2.1. Fighters drifted to
   the left slab edge, partly off-arena, during the recorded fight.
   Bounds/clamp check needed; confirm on-device whether it's movement or
   bounds. **Do not mark fixed until v1.2.2 footage shows both fighters
   staying inside the slab for a full round under CPU pressure.**
   v1.2.2 clamp shipped (centres 0.20–0.80 + final guard) with pressure
   evidence `v1.2.2-evidence/v1.2.2-fight.mp4` +
   `04-left-edge.png`/`05-pressure-1.png` (timer 99→91, on-slab), but
   that is not a full round, so this stays OPEN per the gate.
2. ~~**Stale title:** in-app title still reads "TABLETOP AR FIGHTER v1.1"
   in the v1.2 build.~~ **Fixed** in v1.2.1 — title reads "FISTS OF RAGE
   v1.2.1" (and v1.2.2).
3. ~~**UI overlap:** placement-screen BACK button overlaps the title at
   720px width.~~ **Fixed** in v1.2.2 — title centred right of BACK and
   width-sized; gate met by 720px placement screenshot
   `v1.2.2-evidence/02-placement-720.png` (button clear of title,
   instructions fit). Also verified at 480px folded-width layout
   (`02-placement-480.png`).

## Pipeline priorities (detail + acceptance criteria in BUILD_BRIEF.md)

1. Fold7 on-device test support + full-round drift-gate footage (overlap fixed in v1.2.2; drift clamp shipped, gate open).
2. Meshy/Krypto hero renders from the sheets (all six sheets +
   procedural models done 2026-12-25, wired in v1.3.0).
3. GLB texture/PBR rendering (likely OpenGL ES renderer;
   draft spec `docs/GLES_RENDERER_SPEC.md`, Workstream C, not built).
4. Skeletal animation (bone mapping; baked poses become keyframe refs).
5. Sound (original synth hits/announcer; none yet, no design doc).
6. True ARCore world-lock (plane detection + hit test + anchor; keep
   four-tap fallback; needs dependency route).
7. Two-player (local Wi-Fi versus; CPU only now).
8. Quest 3 lane (Unity passthrough bridge specced in the VR space).

Repo: `wilzon409/Fists-of-rage` exists (created by Tor 2026-12-25,
currently public — D2 default was private; Tor decides flip). Text tree
pushed via connector; binary assets (GLB/webp/png) pending Tor web upload
— see `REPO_SETUP.md`.

## What NOT to do

- Don't push/create/merge anything on GitHub without Tor's explicit go.
- Don't claim ARCore, world-lock, walk-around, or Fold7-tested until
  built/confirmed and shown in footage.
- Don't use Capcom assets/characters/animations/sounds in any form,
  renamed or not; don't decompile the uploaded SFII APK for reuse.
- Don't mix in Nightglass, Pokémon, or BayBlocks content.
- Don't present target renders, generated video, or screenshot slideshows
  as gameplay proof.
- Don't commit `debug.keystore`, `build/`, APKs, or emulator files to git
  (APKs/footage go to GitHub Releases — see `REPO_SETUP.md`).
- Don't regenerate the debug keystore casually (breaks install-over).
- Don't treat Tor's silence as acceptance, and don't re-send deliveries.
- Don't default any of this work to the S23 or to a PC workflow.

## Babylon.js web game + WebXR (2026-12-26)

Tor ordered a Babylon.js web build with Material Maker-style materials,
Effekseer-style effects, Jolt-style physics, voices/combos, then a
visual bible, collision testing, AR/XR build, and Claude Code setup.
State written into this repo 2026-12-26; **GitHub push pending Tor's
explicit go** (v1.4.0 card declined — do not push on this section alone).

- **Game:** Babylon.js 9.40.0 vendored (zero CDN), all six v2 GLBs,
  select/arena/best-of-3/CPU AI/specials/combos/touch+keyboard.
  Source currently in workspace `fists-of-rage/babylon/`
  (zip `fists-of-rage-babylon.zip` 6,182,027 B, 71 files); run via
  `python3 -m http.server` (HTTP required for GLB fetch).
- **Docs in repo:** `docs/VISUAL_BIBLE.md` (771 lines — per-fighter
  look/moves/effects, arena, TARGET vs ACTUAL, 12 discrepancies),
  `docs/CLAUDE_CODE_HANDOFF.md` (795 lines — 20 repos mapped,
  10-step pipeline, afternoon polish, 5 AR/XR gates),
  `docs/WEBXR_TEST_SCRIPT.md` (Fold7 Chrome + Quest 3 steps),
  `docs/VIDEO_GENERATION_SPEC.md` (target-render/video generator
  prompts, flaws, acceptance checklist), `docs/CLAUDE_CODE_STACK_SETUP.md`
  (Claude Code + full stack install order P0-P5),
  `docs/RENDER_PIPELINE_REFERENCE.md` (exact sheet→Meshy/TRELLIS→
  Blender rig/GLB spec→Material Maker→Effekseer→Babylon values→
  WebXR/Android/Quest render pipeline + acceptance checklist),
  `docs/EMULATED_RENDER_SPECS.md` (actual emulated v1.5.0 specs/setup
  vs honest real-time estimate vs target tier, gap table, comparison
  video segment labels — actual footage vs generated stills),
  `docs/VERIFICATION.md`, `docs/target-refs/` (4 target renders +
  README — **target art, never screenshots/gameplay**).
- **Tests (independent verification PASS):** combat **151/151**
  (7 bugs fixed incl. power-scaled knockback), WebXR logic **61/61**
  (mock navigator.xr only), logic 25/25, combo 9/9, physics 9/9,
  modules 4/4, syntax 17/17, zero CDN, GLBs byte-identical.
- **WebXR:** `modules/webxr.js` immersive-ar → immersive-vr →
  fallback; tabletop 1.2 m slab, hit-test tap-to-place, Quest
  controllers. **Not device-verified** — Tor's Fold7/Quest run per
  test script is the proof. No in-XR HUD yet.
- **Honest limits:** WebGL rendering never seen from the build VM
  (no GL driver); native Material Maker/Effekseer/Jolt/Blender/
  TRELLIS/ComfyUI did NOT run — web equivalents built, native
  swap-in documented; procedural whole-body animation, no skeleton;
  SFX/announcer placeholders (Tor: tweak sounds first); VEXA stats
  assigned, not locked.
