# Fists of Rage — Babylon build: independent verification

Verifier: Worker D (did not build this). Date: 2026-12-26 (America/Phoenix).
Scope: `~/workspace/fists-of-rage/babylon/` as found on disk. No code was
fixed; bugs/gaps are reported below, not patched.

## Verdict in one line

Logic, modules, assets and HTTP serving **pass** exactly as claimed
(25/25, 13/13, 9/9, plus both Babylon smoke tests under a shim).
**Visual/WebGL rendering is unverified** — this VM has no GL driver, so
nobody has yet seen this build render. First real visual check must be
Tor's Fold7/PC browser. Do not call it visually proven or production-ready.

## Pass/fail per check

| # | Check | Result | Evidence (re-run by verifier) |
|---|---|---|---|
| 1 | File inventory + sizes | PASS | 38 files, ~18 MB total. See inventory below. All claimed paths exist: `index.html`, `js/{core,game,hooks}.js`, `modules/{materials,effects,physics,audio,combo}.js` + `MODULES.md`/`AUDIO.md`, `vendor/` Babylon, `assets/fighters/*.glb`, `tests/` |
| 2 | `node --check` every JS | PASS | Node v24.22.1; all 14 non-vendor `.js`/`.cjs` files OK (core, game, hooks, audio, combo, combo.test, effects, materials, physics, 4 module tests, logic.test) |
| 3 | Logic tests | PASS 25/25 | `node tests/logic.test.js` → `25 passed, 0 failed`, exit 0. Includes locked stats, punch/block/chip, whiff, meter gating, projectile, NYX teleport, jump/land, arena clamp, best-of-3 vs CPU (KAIRO 2-0 in 68.0s sim), CPU-vs-CPU soak ×6 |
| 4 | Physics + modules tests | PASS 13/13 | `node modules/tests/physics.test.cjs` 9/9; `node modules/tests/modules.test.cjs` 4/4. Claim "13/13" reproduced |
| 5 | Combo tests | PASS 9/9 | `node modules/combo.test.js` → `All 9 checks passed`, exit 0 |
| 6 | Babylon smoke tests | PASS (with shim, see Bug 3) | Plain run: both `SKIP: @babylonjs/core not resolvable`, exit 0. With a `NODE_PATH` shim mapping `@babylonjs/core` → vendored `vendor/babylon.js`: `BABYLON SMOKE OK` and `ADAPTER SMOKE OK`, Babylon.js v9.40.0 NullEngine |
| 7 | HTTP serving | PASS | `python3 -m http.server 8939`, curl: `/` 200 (10,107 B), `vendor/babylon.js` 200 (9,118,086 B), `vendor/babylonjs.loaders.min.js` 200 (904,159 B), `js/core.js`/`game.js`/`hooks.js` 200, all 5 `modules/*.js` 200, `assets/fighters/kairo.glb` 200 `model/gltf-binary` (1,144,780 B), `bram.glb` 200, `assets/sfx/punch.wav` 200 `audio/x-wav`, `assets/cards/kairo.png` 200. Control: `/nonexistent` 404 |
| 8 | Locked stats in `js/core.js` | PASS | Lines 11–21: KAIRO 100/1.00/1.00 `locked:true`, BRAM 130/0.70/1.40 locked, SOLA 80/1.40/0.80 locked, NYX 95/1.20/1.00 locked, ORIN 100/1.00/1.05 locked. VEXA 90/1.25/1.00 `locked:false`, header comment + select-card warning in `js/game.js:259` ("⚠ stats assigned, not locked by Tor yet"). Same values in `modules/physics.js` roster. Matches Tor's 2026-12-25 lock; VEXA still Tor's decision |
| 9 | No Capcom content | PASS | Grep (excluding vendor) for capcom / street fighter / ryu / chun-li / guile / zangief / dhalsim / blanka / hadouken / shoryuken / tatsumaki / sonic boom / akuma / bison / sagat / balrog: only hits are the two disclaimer lines (`index.html:138`, `README.md:5`). One binary false-positive substring in `assets/cards/vexa.png`. Roster/specials are the six originals |
| 10 | GLB parse / integrity | PASS (binary parse); PARTIAL (Babylon loader in Node) | Python glTF-binary parse of all six: magic `0x46546c67`, version 2, declared length == file size, 0 skins, 0 animations in every file. Tris: sola 9,044 · nyx 10,280 · vexa 12,504 · kairo 12,764 · orin 12,948 · bram 13,632 (matches claimed 9,044–13,632). SHA-256 of each GLB is byte-identical to `~/workspace/fists-of-rage/repo/assets/fighters/*.glb`. Babylon-loader-in-Node via the vendored UMD loaders did **not** register a `.glb` plugin in a CommonJS context (`Unable to find a plugin to load .glb files`) — the loaders UMD expects the browser global / `require("babylonjs")`. That is a Node-harness limitation, not evidence the browser path (`<script>` tags, `SceneLoader.ImportMeshAsync` in `js/game.js:191`) is broken; but the workers' "GLBs parse through Babylon loader" claim was **not reproduced by me in Node** and the browser path is unverified until check 11 passes on a real device |
| 11 | WebGL screenshot (headless) | **FAIL / BLOCKED in VM** | Playwright Firefox (`~/.cache/ms-playwright/firefox-1509`) headless against the HTTP server, twice (default, and with `webgl.force-enabled` + software-WebRender prefs + `LIBGL_ALWAYS_SOFTWARE=1`). Both: `Failed to create WebGL context … Exhausted GL driver options. (FEATURE_FAILURE_WEBGL_EXHAUSTED_DRIVERS)`. Screenshot saved (1280×720 PNG) shows only the game's error path: "LOADING FIGHTERS… / Something went wrong / WebGL could not start in this browser: WebGL not supported" — error handling works, rendering unproven. No Chromium/Chrome binary exists in this VM to try instead |
| 12 | WAV / PNG assets | PASS | All 10 `assets/sfx/*.wav` have `RIFF/WAVE` headers; all 6 `assets/cards/*.png` have PNG magic. Playback itself not live-tested (no browser audio in VM) |

## Inventory (bytes)

```
README.md 4840 · index.html 10107
js/core.js 17459 · js/game.js 27422 · js/hooks.js 11745
modules/materials.js 24140 · effects.js 22058 · physics.js 19198
modules/audio.js 14224 · combo.js 7886 · combo.test.js 4638
modules/MODULES.md 14710 · AUDIO.md 9830 · README.md 2961
modules/tests/{physics 5386, modules 3774, adapter-smoke 4826, babylon-smoke 4174}.cjs
tests/logic.test.js 6685
vendor/babylon.js 9118086 · vendor/babylonjs.loaders.min.js 904159
  (version string 9.40.0 present in babylon.js; loaders header is the
   matching UMD build — no version string found in the minified loaders)
assets/fighters/ bram 1215772 · kairo 1144780 · nyx 910900
                 orin 1147872 · sola 819880 · vexa 1114396   (6.1 MB)
assets/cards/    6 PNGs, 177810–232082 each                  (1.3 MB)
assets/sfx/      10 WAVs, 14156–159686 each                  (444 KB)
Total ≈ 18 MB, of which vendor ≈ 9.6 MB
```

## Bugs / gaps found (reported, not fixed)

1. **[Blocker for visual sign-off] Rendering never seen.** No WebGL in
   this VM (check 11). Arena, materials, effects, bloom, shadows, HUD
   layout, touch controls and GLB appearance in-scene are all unproven.
   The select screen is also behind the loading overlay, so even DOM UI
   could not be eyeballed headlessly here.
2. **`modules/combo.js` is not wired into the game.** `js/hooks.js`
   loads only effects/physics/materials/audio; `index.html` never loads
   combo.js. In-game combo counting is core.js's simple counter
   (1.1 s timer, no damage scaling, no callouts, blocked hit does not
   end the combo). combo.js's scaling table (100%→30%), callouts and
   1200 ms window pass their own 9 tests but do nothing in play.
   Documented in `modules/README.md`, but anyone reading `AUDIO.md`'s
   integration example could assume it is live. Decide: wire it into
   core.js (single source of truth) or delete the duplicate.
3. **Smoke tests false-green.** `babylon-smoke.cjs` / `adapter-smoke.cjs`
   print SKIP and exit 0 when `@babylonjs/core` is unresolvable, and
   there is no `package.json`/shim in the build to resolve it. A CI run
   would report success while running nothing. They do pass for real
   with the vendored-Babylon shim (check 6). Fix: commit the shim or a
   `package.json` devDependency and make SKIP exit non-zero in CI.
4. **Physics impulse model is cosmetic-only in game.** `modules/physics.js`
   launch/tumble/wall-splat model is tested standalone, but in game only
   debris spawns; fighter roots are moved by core.js knockback
   (`knockbackScale()` returns `null`, per contract). Numbers also
   diverge: chip damage 12% in core.js vs 8% in physics.js. If the
   impulse model is ever made authoritative, reconcile tuning first or
   gameplay will silently change.
5. **No XR/AR code at all.** No WebXR, ARCore or camera code in
   `js/game.js`/`index.html`. This build is a flat browser arena; the
   tabletop/AR path in `CLAUDE_CODE_HANDOFF.md` is all future work.
6. **Animation is procedural whole-body only** (confirmed: 0 skins,
   0 animations in every GLB). No limb movement, no skeletal rig.
   Honestly documented in README; still the biggest quality gap vs the
   production sheets.
7. **Doc staleness (minor):** `modules/MODULES.md` says smoke tests ran
   on "Babylon 7.54 NullEngine"; vendored Babylon is 9.40.0 and the
   smokes pass on 9.40.0 via shim. README's "template clone +
   per-instance material clone + shadow casters OK" has no test file in
   the build to re-run (clone code exists at `js/game.js:223-230`).
8. **Payload:** ~18 MB uncompressed, Babylon vendor alone 9.6 MB, all
   six GLBs (~6.1 MB) presumably fetched at load. Fine on LAN/desktop;
   on Fold7 mobile data / slow Wi-Fi first load will be noticeable.
   No gzip/brotli, no lazy per-fighter loading verified.
9. **SFX/announcer are placeholders** (flagged in `AUDIO.md` and
   hooks.js): synthesized WAV pack Tor said to "tweak first",
   `speechSynthesis` announcer, no whiff sound, no music, no voices.
   Not final sound design — do not ship as-is.
10. **VEXA stats unlocked** (90/1.25/1.00 assigned). Correctly flagged
    in code, README and select card; still needs Tor's decision.

## Limits of this verification

- No live browser with WebGL, no Fold7, no Quest: frame rate, touch
  feel, audio unlock, TTS voice, and visual quality are all untested.
- Tests are the workers' own suites re-run, plus my inventory/HTTP/
  grep/GLB-binary checks. I did not fuzz core.js or audit game.js
  line-by-line for gameplay bugs (e.g. input buffering, CPU AI balance
  beyond the soak test, mirror-match tint correctness).
- Babylon version in loaders file could not be string-verified
  (minified); only `babylon.js` self-reports 9.40.0.

## What would close verification

Tor (or Claude Code on Tor's PC) serves the folder, opens it on
Fold7 Chrome + desktop, plays a full best-of-3, and reports: renders
or error text, fps feel, touch controls, sound on first tap, any
visual glitches (materials seams, glow, shadows). See
`CLAUDE_CODE_HANDOFF.md` § Tor device test script.
