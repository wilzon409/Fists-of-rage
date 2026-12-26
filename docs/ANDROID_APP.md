# Tabletop AR Fighter — Android App

## v1.5.0 (2026-12-26) — character upgrade v2 + two-light renderer

- APK: `fists-of-rage-v1.5.0.apk`, 1,000,267 B, versionCode 8 / 1.5.0,
  package `com.tor.tabletopfighter` (installs over v1.4.0, same key),
  CAMERA only, apksigner v2+v3 verified. All six v2 GLBs in `assets/`.
- SHA-256: `21ff449fb35a6fdab21784c35c2a421d738de7a6fa243c7d7dae542bb1ece406`
- Tor: "I need characters upgraded." Sculpt layer
  (`tools/upgrade_fighters_v2.py`) over v1.4.0 polish: higher
  tessellation, muscle masses, layered clothing shells with
  shade-variant colors, hair strands, full faces (brows/nose/mouth/
  ears/jaw; NYX masked brow band + cloak folds), fingers, shoe detail.
  Tris: KAIRO 12,764 / VEXA 12,504 / BRAM 13,632 / SOLA 9,044 /
  NYX 10,280 / ORIN 12,948 — under 15k cap, parser-verified
  sampled=false (`v1.5.0-evidence/parser-verify.txt`), lineup +
  turnarounds re-rendered from GLB files and read.
- Renderer: Canvas two-light rig (warm key + cool fill + rim) +
  contact shadow ellipse in drawModel. No GLES yet (Workstream C draft).
- Stats unchanged; VEXA 90/1.25/1.00 assigned, NOT locked. SFX pack
  NOT wired (Tor: tweak sounds first).
- Emulator (30.7.3 + API 28 TCG, 720x1280): v1.4.0 -> v1.5.0
  install-over Success both, dumpsys versionCode 8 / 1.5.0; select
  all six v2 models (`v1.5.0-evidence/01b-select.png`), CPU select
  BRAM vs SOLA, placement BACK clear, ROUND 1 timer 99
  (`04-fight.png`), pressure timer 95 both health bars draining,
  fighters on-slab (`05-fight-pressure.png`), genuine screenrecord
  `v1.5.0-evidence/v1.5.0-fight.mp4` (171.0 s, 720x1280, 80 frames).
  Logcat FATAL EXCEPTION 0, ANR 0, app alive at end.
- Honest limits: slow emulator = function not performance; not
  Fold7-tested; not ARCore; drift full-round gate still OPEN;
  procedural low-poly, baked poses, no textures/skeletal/sound;
  CPU only. Below production sheets — Meshy/Krypto hero renders +
  GLES textures remain the quality jump. GitHub push pending Tor
  explicit go (v1.4.0 card declined); nothing pushed.

## v1.4.0 (2026-12-26) — character polish production pass

- APK: `fists-of-rage-v1.4.0.apk`, 652,107 B, versionCode 7 / 1.4.0,
  package `com.tor.tabletopfighter` (installs over v1.3.0, same key),
  CAMERA only, apksigner v2+v3 verified. All six polished GLBs in
  `assets/` (build.sh stages from `assets/fighters/`, D6).
- SHA-256: `00f8222f696e180182fcdc6fe009bf23ff9304fbad04e95f46ab2b14ed09821d`
- All six fighters polished per production sheets/definitions
  (`tools/polish_fighters.py`): smoother tessellation + detail parts
  (eyes, hair, belts/buckles, tape/wrap bands, trim, pouches, claws,
  orb core/ring, etc.). Tris: KAIRO 7,036 / VEXA 7,120 / BRAM 8,316 /
  SOLA 4,824 / NYX 7,200 / ORIN 8,316 — under the 15k cap,
  parser-verified with the app's own GlbModel, proof renders
  (lineup + turnarounds) rendered from the GLB files.
- Renderer: backface culling in drawModel + 50 ms menu loop (fight
  stays 16 ms). First polish cut ANR'd the TCG emulator on the select
  screen (input timeout); fixed, rebuilt, re-verified.
- Stats unchanged: locked spread as v1.3.0; VEXA 90/1.25/1.00 still
  assigned pending Tor confirmation, NOT locked.
- Emulator (30.7.3 + API 28 TCG, 720x1280): v1.3.0 -> v1.4.0
  install-over Success both; select shows all six polished models +
  v1.4.0 title (`v1.4.0-evidence/01b-select.png`); CPU select,
  placement (BACK clear), BRAM vs SOLA fight FIGHT! timer 99
  (`04-fight.png`), genuine screenrecord
  `v1.4.0-evidence/v1.4.0-fight.mp4` (168.4 s, 720x1280, 100 frames,
  timer 99->98, health draining, fighters on-slab).
- Honest limits: slow emulator proves function not performance; not
  Fold7-tested; not ARCore; drift full-round gate still OPEN;
  flat-shaded, no textures/skeletal/sound, baked poses; CPU only.
  Models are polished low-poly, NOT sheet quality — Meshy/Krypto
  image-to-3D from the sheets remains the quality jump.

## v1.3.0 (2026-12-25) — all six fighters as 3D models + locked stats

- APK: `fists-of-rage-v1.3.0.apk`, 394,059 B, versionCode 6 / 1.3.0,
  package `com.tor.tabletopfighter` (installs over v1.2.2, same key),
  CAMERA only, apksigner v2+v3 verified. All six GLBs packaged in
  `assets/` (build.sh stages from `assets/fighters/`, D6).
- SHA-256: `0a9edd803b8ddb802cffe4c02d5158fa9c327bde98a4b6bdc136b2125eba8209`
- BRAM/SOLA/NYX/ORIN GLBs (Workstream B: 4,464 / 3,272 / 4,116 /
  3,528 tris) wired through the same bundled-model path as KAIRO/VEXA:
  select cards + fight, player and CPU. Drawn figures remain fallback
  only if a model fails to load. Meshy/Krypto import override unchanged.
- Locked stats applied (Tor 2026-12-25): KAIRO HP100 spd1.00 pow1.00,
  BRAM 130/0.70/1.40, SOLA 80/1.40/0.80, NYX 95/1.20/1.00,
  ORIN 100/1.00/1.05. VEXA 90/1.25/1.00 assigned from direction-only,
  pending Tor confirmation (not locked).
- Emulator (30.7.3 + API 28 TCG, 720×1280): v1.2.2 → v1.3.0
  install-over Success; select screenshot shows all six fighters as
  3D models with locked HP (`v1.3.0-evidence/01b-select.png`);
  BRAM vs SOLA (CPU) placement → lock → fight screenshots
  (`03-placement.png`, `04-fight.png` timer 99 FIGHT!,
  `05-fight-pressure.png` timer 93, both health bars dropping,
  fighters on-slab); genuine screenrecord
  `v1.3.0-evidence/v1.3.0-fight.mp4` (170.9 s, 720×1280, 91 frames,
  slow TCG capture); logcat FATAL EXCEPTION count 0.
- Honest limits: emulator slow-motion proves function not performance;
  not Fold7-tested; not ARCore; drift full-round gate still OPEN;
  flat-shaded, no textures/skeletal animation/sound; CPU only.

## v1.2.2 (2026-12-25) — slab clamp + placement overlap fix

- APK: `fists-of-rage-v1.2.2.apk`, 156,248 B, versionCode 5 / 1.2.2,
  package `com.tor.tabletopfighter` (installs over v1.2.1, same key),
  CAMERA only, apksigner v2+v3 verified.
- SHA-256: `71c9b5f055bea073b6797472ea0c4e62271336a6652ce8867922b7a2599c9919`
- Slab-edge drift: fighter centres clamped to 0.20–0.80 of the slab
  (was 0.06–0.94, which let the drawn body hang past the edge) in
  movement, CPU, separation and knockback, plus a final
  `enforceSlabBounds()` guard each update.
- Placement UI: BACK button shared rect, title centred in the space
  right of it and width-sized, instructions on two fitted lines.
- Emulator (30.7.3 + API 28 TCG): v1.2.1 → v1.2.2 install-over Success;
  720px placement screenshot shows BACK clear of title
  (`v1.2.2-evidence/02-placement-720.png`, also 480px layout);
  genuine screenrecord `v1.2.2-evidence/v1.2.2-fight.mp4`
  (172.7 s, 480×852, 131 frames) of lock → fight under hold-left CPU
  pressure, screenshots timer 99→91 with both fighters on-slab at the
  left bound; logcat no FATAL EXCEPTION, app alive.
- Honest limit: that footage is a pressure segment, not a full round
  (TCG emulator runs the game far slower than real time), so the
  AGENTS.md full-round drift gate remains OPEN. Not ARCore, not
  Fold7-tested.

## v1.2.1 (2026-12-25) — title-only rebrand

In-app title "FISTS OF RAGE v1.2.1", launcher "Fists of Rage", stale
v1.1 label fixed; package unchanged. 156,248 B, versionCode 4,
SHA-256 `8445591b0f0e1dbf5d5eca197fc525cf59ea78d50c7e3df54e3f45568957e999`.
Build-verified; not emulator-verified (title-only change).

## v1.2 (2026-12-24) — bundled KAIRO/VEXA 3D models

KAIRO and VEXA now render as real bundled GLB models (procedural, flat-shaded,
action poses baked in, whole-body motion only) on select cards and in fights,
player and CPU. Other four fighters keep drawn figures; GLB import still
overrides the player. APK `fighter-production/tabletop-ar-fighter-v1.2.apk`
(156,248 bytes, versionCode 3 / 1.2, installs over v1.1). Production sheets,
model proof renders and honest quality gap: `fighter-production/FIGHTER_PRODUCTION.md`.
Untested on Fold7/emulator at build time.

## v1.1 (2026-12-24) — GLB import now RENDERS

The "Import my Meshy/Krypto GLB" button now actually renders the imported model
as **your** fighter, instead of only verifying the header. Everything from v1.0
(fighter select, camera corner-tap arena, ground slab, best-of-3 fight, touch
controls, CPU, gyro parallax) is unchanged. Original fighters only — nothing
from any commercial game.

- APK: `~/workspace/proactivity/tabletop-v11/tabletop-ar-fighter-v1.1.apk`
  (v1.0 in `your_files/` left untouched)
- Size: 37,341 bytes
- SHA-256: `ee8866da55daa2f717fd6553cc56058b70bf004de53fe388769f180504999577`
- Package: `com.tor.tabletopfighter`, versionCode 2, versionName 1.1
  (installs over v1.0 — same debug signing key; apksigner v2+v3 verified)
- Test model: `~/workspace/proactivity/tabletop-v11/test-fighter.glb`
  (12,484 bytes, SHA-256 `4eb939e5f24e148cfc9ca9dc0301367ed83c6a3110da0640a94778092f76e2ec`)
  — an original boxy low-poly fighter generated by script, so import can be
  tried immediately before exporting anything from Meshy/Krypto. Download both
  to the Fold7, install the APK, tap **Import my Meshy/Krypto GLB**, pick
  `test-fighter.glb`.

### How it works

1. Tap **Import my Meshy/Krypto GLB** on the select screen, pick a `.glb`.
   Parsing runs off the UI thread; the status line then shows the file name,
   vertex and triangle counts (or a plain error, keeping the placeholder /
   previous model).
2. A dependency-free GLB parser (`GlbModel.java`, pure Java) reads the header,
   JSON and BIN chunks, walks the default scene's node tree applying
   translation/rotation/scale or matrix transforms, and reads every mesh
   primitive's POSITION accessor (float32) and indices (uint8/16/32 or
   non-indexed), honouring bufferView/accessor byteOffset and byteStride.
   Material `baseColorFactor` is kept per triangle.
3. The model is normalized: centred on XZ, feet at ground level, scaled to
   fighter height. It previews in your selected fighter card, then fights in
   the arena: flat-shaded triangles, painter's-algorithm depth sort, fixed
   light, 3/4 profile that flips with facing. Idle bob, jump height, punch/kick
   lunge + lean, block crouch, hit flash, special glow and the KO fall all
   apply to the whole model. Your chosen roster fighter still sets HP/speed/
   power; the CPU keeps its placeholder figure.
4. Triangle cap: models over 15,000 triangles are stride-sampled down to the
   cap for Canvas rendering, and the status line says so
   (e.g. "51,200 tris (rendering 12,800 — triangle cap)").

### Honest limits (v1.1)

- **Not ARCore yet** — same as v1.0: four-tap placement over the camera
  preview plus gyro parallax, no plane detection or world-lock.
- **Flat-shaded and untextured.** Material base colours show, but texture
  images in the GLB are not rendered, so a textured Meshy export will look
  plainer than in Meshy — shape and base colour only.
- **No skeletal animation.** Rigged models render in their bind pose and move/
  bob/lunge/fall as one rigid body; bones are not driven. Real limb animation
  needs bone mapping (next step).
- Model is session-only: re-import after closing the app. Player side only —
  the CPU cannot wear a GLB yet. 80 MB file cap. External `.bin` buffers and
  sparse accessors are rejected with an on-screen error (single-file `.glb`
  exports are fine).
- **Untested on the Fold7** — verified by building/signing and by desktop JVM
  parser tests only (see below). First install is still the real test.

### Verified before delivery

- `bash build.sh` compiles both Java sources, d8 + aapt2 + zipalign +
  apksigner verify (v2+v3) pass; badging shows versionCode 2 / versionName 1.1.
- Parser unit-tested on a desktop JVM against: the generated test fighter
  (312 verts / 156 tris, node translations, material colours, normalization
  feet-at-0 / height-1 / centred), a non-indexed interleaved-stride variant
  with node rotation+scale, a uint32-index variant, a 51,200-triangle model
  (stride-sampled to 12,800), and corrupt input (clean error).
- A Python render using the same projection/shading math was eyeballed to
  confirm the test fighter reads correctly front-on and in 3/4 profile.
- Not verified: anything on a real phone (camera, touch, frame rate with a
  high-poly Meshy model).

---

## v1.0 (2026-12-22, superseded by v1.1 above)

First installable Android phone app prototype. Built 2026-12-22. **Not yet tested on
Tor's Fold7** — first install is the test.

## The file

- APK: `~/workspace/your_files/tabletop-ar-fighter.apk`
- Size: 29,149 bytes
- SHA-256: `8165967432adc9dc8569a1a2e9b2585f0a3aa7dfcd883359e551c3c9d219ad93`
- Package: `com.tor.tabletopfighter`, versionCode 1, versionName 1.0
- minSdk 26 (Android 8.0), targetSdk 34 (Android 14) — Fold7 is well above both
- Signed with a local debug key (APK Signature Scheme v2 + v3 verified by apksigner)
- Permission: CAMERA only. No internet, no accounts, nothing leaves the phone.

## Install on the Fold7

1. Download `tabletop-ar-fighter.apk` to the phone.
2. Tap the file. Android will ask to allow installs from that app (Files/Chrome) —
   allow it once ("Install unknown apps").
3. Install, open **Tabletop AR Fighter**, allow the camera permission.
4. Works folded or unfolded; unfold for the bigger arena and controls.

If Android refuses because of an older copy with a different signature, uninstall the
old one first, then install this.

## What works (in the APK)

1. **Choose two fighters** — tap your fighter, tap NEXT, tap the CPU fighter.
   Six original fighters (KAIRO, VEXA, BRAM, SOLA, NYX, ORIN) with different
   HP/speed/power. All original — no Capcom characters, sprites, sounds, or stage art,
   and nothing was taken from any uploaded game file.
2. **Select the fighting area with the camera** — live rear-camera preview; tap four
   corners on the table (A back-left, B back-right, C front-right, D front-left), or
   skip and lock the default arena. Tapping a 5th time restarts the corners.
3. **Solid ground slab locks in** — a thick slab with glowing edge and grid sits on
   the selected quad; fighters stand and fight on it.
4. **Fighting scene** — best-of-3 rounds, ROUND/FIGHT/K.O. banners, health bars,
   99-second timer, win pips, energy meter.
5. **Touch controls** — ◀ ▶ move (hold), JMP, BLK (hold, chip damage), PUN, KCK,
   SPC (energy projectile, costs half meter). Multi-touch: move and punch together.
6. **CPU opponent** — approaches, attacks in range, blocks, jumps, fires specials,
   reacts to your attacks and projectiles.
7. **Gyro parallax** — tilting the phone shifts the slab a few pixels so it feels
   placed on the table.
8. **Camera-denied fallback** — if camera permission is refused or no camera is
   available, the arena still places and fights on a dark backdrop.
9. **GLB import (stub in v1.0; renders since v1.1)** — "Import my Meshy/Krypto GLB"
   opens the file picker. In v1.0 it only verified the header; v1.1 parses and
   renders the model as the player fighter (see v1.1 section above).

## Honest limits (fallback, not the final thing)

- **Not ARCore.** No plane detection, no hit-test anchoring, no true world-lock.
  The slab is placed by your four taps over the camera preview, with gyro parallax.
  Walking around the table will not keep it perfectly anchored — that needs ARCore.
  ARCore was not used because it is an external dependency and this build was kept
  dependency-free (the earlier Gradle plugin downloads stalled in this environment;
  this APK was built with javac + d8 + aapt2 directly, no Gradle, no downloads).
- Fighters are stylized 2.5D articulated figures drawn in code, not 3D models.
  They animate (idle, punch, kick, block, jump, hit, KO, special) but they are
  placeholders until Tor's Meshy/Krypto renders are wired in.
- No sound yet. No two-player. CPU only.

## Source + rebuild

- Source: `~/workspace/goals/vr-game-production-space/android-app/`
  (`src/com/tor/tabletopfighter/MainActivity.java`, `AndroidManifest.xml`, `res/`)
- Rebuild: `bash build.sh` in that folder (uses `~/workspace/android-build/`
  JDK 17 + SDK 34; produces `build/tabletop-ar-fighter.apk`).

## Next steps, in order

1. **Tor installs and reports back** — camera preview correct on Fold7? Corner taps
   land where expected? Controls reachable folded and unfolded?
2. **GLB textures + skeletal animation** — v1.1 renders flat-shaded base colours
   with whole-body procedural motion. Next: decode embedded textures and map
   bones so rigged Meshy/Krypto models animate limbs (likely needs an OpenGL ES
   renderer to stay smooth).
3. **True ARCore anchoring** — add the ARCore dependency (needs a working
   dependency download route or vendored AAR), plane detection + hit test,
   anchor the slab to the table so Tor can walk around it. Keep the four-tap
   fallback for devices/situations where ARCore tracking fails.
4. Sound (original synth hits/announcer), then two-player over local Wi-Fi.
