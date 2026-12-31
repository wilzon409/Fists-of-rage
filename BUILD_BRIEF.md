# BUILD_BRIEF.md — Fists of Rage next builds

> **Start here (2026-12-31):** the game is being rebuilt in Unity for the Galaxy Z Fold7 and Quest 3.
> Follow `docs/GAME_DESIGN.md` and `docs/REBUILD_BRIEF.md`; fighter numbers are in `design/fighters.json`.
> The work queue below is for the old Java app and is on hold. Where they disagree, those files win.

Prioritized work queue for coding agents. Read `AGENTS.md` first (hard
boundaries, proof standard, build/test commands). Full state:
`docs/FISTS_OF_RAGE_PRODUCTION.md`. Do items in order unless Tor redirects.
Every item: emulator verification (screenshots read + logcat clean;
screenrecord footage for anything visual/gameplay), honest limits in the
delivery, version bump + build log entry for anything Tor installs.

**Global specs**

- Target: Galaxy Z Fold7 folded + unfolded, live resize mid-fight.
- Package `com.tor.tabletopfighter`, minSdk 26 / targetSdk 34, CAMERA
  permission only (adding permissions needs Tor's OK and a stated reason).
- Dependency-free Java, no Gradle — until/unless an item below explicitly
  changes that (ARCore, OpenGL ES) with a working download/vendoring route
  proven first. Gradle plugin downloads stall in this environment;
  sdkmanager too — curl from dl.google.com works.
- GLB budget: **15,000-tri cap** per model in the current Canvas renderer
  (stride-sampled above that). Bundled models today: KAIRO 4,024, VEXA
  3,572, BRAM 4,464, SOLA 3,272, NYX 4,116, ORIN 3,528 tris.
  Single-file GLB, feet at ground origin, centred XZ. **v1.4.0 polish
  (2026-12-26):** all six rebuilt higher-tessellation + detail parts via
  `tools/polish_fighters.py` — KAIRO 7,036 / VEXA 7,120 / BRAM 8,316 /
  SOLA 4,824 / NYX 7,200 / ORIN 8,316 tris, parser-verified, proof renders
  from GLB files. Builders consolidated in `tools/` (build_fighters.py,
  build_fighters_b.py, polish_fighters.py). **v1.5.0 upgrade v2
  (2026-12-26):** sculpt layer via `tools/upgrade_fighters_v2.py` —
  KAIRO 12,764 / VEXA 12,504 / BRAM 13,632 / SOLA 9,044 / NYX 10,280 /
  ORIN 12,948 tris, faces/muscle/layered clothing/hair strands/fingers,
  two-light renderer. Next quality jump remains Meshy/Krypto hero
  renders + GLES textures (item 3), not more procedural parts.
- Original content only. No Capcom anything, renamed or not.

---

## 1. Fold7 test support + bug fixes *(next — do first)*

Tor has not yet reported installing any version; his Fold7 install is the
first real test. Make that test succeed and fix the three known bugs.

**Fixes (files: `android-app/src/com/tor/tabletopfighter/MainActivity.java`,
`AndroidManifest.xml`):**

1. **Slab-edge drift** — clamp shipped in v1.2.2 (centres 0.20–0.80 +
   final guard; pressure screenshots/footage on-slab, timer 99→91).
   Still OPEN per AGENTS.md gate: needs full-round footage under CPU
   pressure (slow TCG emulator only captured a segment).
2. ~~**Stale title**~~ — **done in v1.2.1 (2026-12-25):** title reads
   "FISTS OF RAGE v1.2.1" (title-only rebrand D4(a); package unchanged).
3. ~~**UI overlap**~~ — **done in v1.2.2:** BACK clear of title in
   720px placement screenshot; also checked at 480px width.

**Test support:**

- v1.2.2 (versionCode 5) shipped the clamp + overlap fix; installs
  over v1.2.1, same key. Full-round drift footage still owed.
- Include plain install steps for Tor: download APK → allow
  install-from-app once if asked → install → allow camera → pick fighters
  → point at table → tap A-B-C-D → LOCK ARENA & FIGHT.
- Ask Tor to report: camera preview OK? corner taps accurate? controls
  reachable folded/unfolded? gyro feel? frame rate? slab drift gone?
- **Acceptance:** emulator flow select → placement → lock → full round
  with fighters staying on-slab under CPU pressure (screenshots +
  screenrecord), title correct, no overlap at 720px, logcat clean.
  Fold7 confirmation is Tor's to give — never claim it for him.

## 2. Remaining fighters + hero renders

**2a. Meshy/Krypto hero renders of KAIRO/VEXA** — biggest quality jump.
Input: `assets/fighters/kairo-production-sheet.webp` /
`vexa-production-sheet.webp` (four angles, target quality). Tor runs
Meshy/Krypto (his accounts/tools); agent supplies exact settings: image-
to-3D from sheet, PBR textures on, remesh toward ≤15k tris for the
current renderer (higher only after item 3), export single-file GLB,
real-world scale, pivot at feet. Blender cleanup if needed: decimate,
fix pivot/scale, export glTF. Verify by importing in-app (emulator or
Tor's phone) and screenshotting select + fight. Note: until item 3,
textures won't render in-app — model will look plainer than in Meshy;
say so.

~~**2b. BRAM, SOLA, NYX, ORIN to KAIRO/VEXA standard.**~~ **Done
2026-12-25:** sheets approved by Tor (Workstream A), procedural GLBs
built/proof-rendered/parser-verified (Workstream B), all six wired
select + fight with locked stats in v1.3.0. Remaining quality jump is
2a hero renders.

- **Acceptance per fighter:** sheet read and verified against Tor's
  approved concept; GLB parses with the app's own `GlbModel` on desktop
  JVM, not triangle-sampled; turnaround + versus proof rendered from the
  model file; emulator screenshots of select card + fight; quality gap vs
  sheet stated plainly. All six selectable as 3D models = item done.

## 3. GLB texture / PBR rendering (Workstream C — draft spec `docs/GLES_RENDERER_SPEC.md`, not built)

Current renderer: Canvas, flat-shaded `baseColorFactor` only, textures
ignored. Goal: embedded GLB textures (baseColor, ideally normal/roughness
approximation) actually visible, so Meshy exports look like Meshy exports.

- **Route decision first:** (a) software texture mapping in Canvas
  (perspective-correct UV rasterization — doable, slow, keeps
  dependency-free); or (b) **OpenGL ES 2.0/3.0 renderer** (recommended:
  real PBR-ish shading, raises tri budget well past 15k, prerequisite for
  smooth skeletal animation). Prototype, measure on emulator (function)
  and Tor's Fold7 (performance), then commit.
- **Files:** new renderer class alongside `GlbModel.java` (extend parser:
  TEXCOORD_0, embedded image decode, material texture refs); `MainActivity.java`
  render path swap; keep Canvas path as fallback until GL path is proven.
- **Acceptance:** textured test GLB (make one: `tools/` generator or a
  Meshy export) renders with textures in select + fight, screenshots +
  footage; bundled KAIRO/VEXA unchanged or improved; no regression in
  import (over-cap, corrupt, external-.bin cases still handled); tri cap
  re-stated honestly for the new renderer.

## 4. Skeletal animation

Rigged models currently stand in bind pose, whole-body procedural motion.
Goal: limb animation — idle, walk, punch, kick, block, jump, hit, KO,
special — for rigged GLBs (Meshy auto-rig output is the expected input).

- **Files:** `GlbModel.java` (skins, joints, inverse bind matrices,
  JOINTS_0/WEIGHTS_0, animation channels/samplers), renderer (skinning —
  CPU skinning acceptable at ≤15k tris; GPU skinning if item 3 chose GL),
  `MainActivity.java` (animation state machine wired to fight states;
  keep procedural motion as fallback for unrigged models).
- Baked KAIRO/VEXA poses become keyframe references, not the final state.
- **Acceptance:** rigged test GLB with at least idle/punch/kick clips
  animates in fight (footage, not stills); unrigged models still work via
  procedural fallback; bind-pose regression impossible to ship silently
  (status line or log states which path a model took).

## 5. Sound

None yet, no design doc. Original synth only — no ripped/commercial audio.

- **Scope:** hit/block/whiff impacts, energy special, jump/land, ROUND /
  FIGHT / K.O. announcer (original voice or synth), UI taps, optional
  background loop. Keep the APK lean; generate WAV/OGG procedurally
  (script in `tools/`) or synthesize at runtime with `AudioTrack`.
- **Files:** new `SoundBank.java` (SoundPool), assets or runtime synth,
  hooks in `MainActivity.java` fight events; mute toggle; respect
  fold/unfold and audio focus.
- **Acceptance:** emulator can't prove feel — verify triggers fire
  (logcat/instrumentation) and ship for Tor's Fold7 verdict; state that
  plainly. No copyrighted samples, ever.

## 6. True ARCore world-lock *(the headline feature)*

Current: camera preview + four taps + gyro parallax — **not** locked when
walking around. Goal: slab anchored to the real table; Tor stands up,
walks around, changes angles, arena stays put. This is his reference
point from the headset examples he has seen.

- **Prerequisite:** dependency route. ARCore is an external AAR; Gradle
  downloads stall here. Prove one route first: vendored AARs fetched via
  curl from dl.google.com/Maven and linked manually in `build.sh`
  (javac classpath + d8 + aapt2 resource merge), or a working Gradle
  setup. Do not start feature work until a hello-ARCore build installs.
- **Build:** ARCore session, plane detection, hit test on tap → anchor;
  slab + fighters rendered anchored (needs the item-3 GL renderer for
  sane anchored 3D; Canvas projection from anchor pose is a possible
  interim — label it as such). Keep four-tap placement as fallback for
  non-ARCore devices/camera-denied. Depth/occlusion only if Fold7
  supports it well.
- **Permissions:** CAMERA already granted; ARCore may add metadata/
  optional features — no new dangerous permissions without Tor's OK.
- **Acceptance:** cannot be proven in this emulator (no real camera/
  planes). Ship with footage requirement: Tor records on his Fold7
  walking around the table; until that footage exists, describe it as
  "ARCore build, awaiting on-device proof" — never "locked" on faith.

## 7. Two-player

CPU only now. Goal: local Wi-Fi versus (two phones, same table or
separate), later maybe same-device split controls.

- **Scope:** host/join over LAN (Socket.IO-free: raw sockets/UDP in pure
  Java to stay dependency-free, or NSD discovery + TCP), input sync with
  rollback-lite or lockstep at fight tick rate, rematch flow. Tor's
  BayBlocks multiplayer experience is the reference for feel, but no code
  or content crosses projects.
- **Files:** new net classes, lobby UI in `MainActivity.java`, fight loop
  made deterministic enough to sync (fixed timestep, seeded RNG).
- **Acceptance:** two emulator instances (or emulator + Fold7) complete a
  best-of-3 with health/timer in sync, footage from one side + logcat
  from both; disconnect/rejoin handled without crash.

## 8. Quest 3 lane

Headset build once phone AR lock is real. Unity passthrough bridge is
specced in the vr-game-production space (AR Builder scene manifest +
build sheet export); nothing started.

- **Scope:** Unity project (separate `quest/` tree when it exists),
  passthrough tabletop arena, same six original fighters (Meshy GLBs),
  controller/hand input mapped to move/jump/block/punch/kick/special.
- **Acceptance:** Tor sideloads and plays it on his Quest 3; proof is
  headset-captured footage. Agents without a headset state that limit
  plainly and never claim headset verification.

---

## Verification checklist (every item)

- [ ] `bash android-app/build.sh` clean; apksigner verify OK; versionCode/
      versionName/title bumped together; SHA-256 recorded
- [ ] Emulator (30.7.3 + API 28 TCG, see `AGENTS.md`): install-over
      Success, launch, full flow screenshots read, logcat no FATAL
- [ ] Visual/gameplay changes: genuine screenrecord footage (label
      speed-ups and joins; emulator = function, not performance)
- [ ] GLB changes: parser JVM tests (normal / over-cap / corrupt)
- [ ] Build log entry in `docs/ANDROID_APP.md`; bible + Fists of Rage
      space updated if state changed
- [ ] Delivery message states honest limits; target art labelled target;
      no ARCore/Fold7 claims beyond evidence

## 9. Babylon web game / WebXR / target quality (added 2026-12-26)

Done: Babylon.js game (vendored, zero CDN), visual bible
(`docs/VISUAL_BIBLE.md`), Claude Code handoff
(`docs/CLAUDE_CODE_HANDOFF.md`), WebXR tabletop mode + test script
(`docs/WEBXR_TEST_SCRIPT.md`), target renders (`docs/target-refs/`,
labelled target, never screenshots). Tests: combat 151/151,
WebXR 61/61, logic 25/25 — independent verification PASS.

Next, in order: (1) Tor device run — Fold7/PC browser visual check +
WebXR walk-around footage (HTTPS required); (2) afternoon Claude Code
polish phase per handoff Phase 0–5; (3) Meshy/TRELLIS hero models from
sheets + Blender rig to close the target-render gap; (4) native
Material Maker/Effekseer/Jolt swap-ins; (5) GitHub push on Tor's
explicit go (ready-to-push list in handoff; last card declined).
