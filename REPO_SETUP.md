# REPO_SETUP.md — wilzon409/fists-of-rage blueprint

Exact setup plan for the Fists of Rage GitHub repo. **Status: approved by
Tor 2026-12-25 ("Yes, run those steps — create the private repo and
push"), blocked only on repo creation.** The Muse GitHub App cannot
create repositories under `wilzon409` (GitHub returned `403 Resource not
accessible by integration` after Tor approved the card), and Tor has not
created it yet — `github.com/wilzon409/fists-of-rage` still returns 404.
Everything else is done: tree staged at `~/workspace/fists-of-rage/repo/`,
D4/D5 rebrand built as v1.2.1, D6 dedupe applied and rebuild-verified.
The one remaining step is Tor creating the private repo (github.com/new,
name `fists-of-rage`, Private, no README/.gitignore/license auto-init) and
selecting it for the Muse GitHub App; then the push runs immediately.
Project rules: `AGENTS.md`. Full record: `docs/FISTS_OF_RAGE_PRODUCTION.md`.

## Repo settings

- **Name:** `fists-of-rage` · **Owner:** `wilzon409` · **Visibility:**
  private (D2 settled). Stays private until Tor explicitly says flip —
  no automatic trigger (D3 settled).
- **Description (suggested):** "Fists of Rage — original-fighter tabletop
  AR fighting game for Galaxy Z Fold7. Camera set points, solid slab
  arena, best-of-3. Not ARCore yet."
- **Default branch:** `main`. No README/.gitignore/license auto-init —
  the first commit brings our own.
- **License:** none (D8 settled; private repo, all rights reserved by
  default). Don't add one unilaterally. Note: a repo that goes public
  without a license still permits viewing and forking under GitHub's
  terms — if "all rights reserved" is meant to be stricter than that, the
  license decision has to land before any public flip, not after.

## Proposed tree

```
fists-of-rage/
├── AGENTS.md                  agent instructions (repo root, read first)
├── README.md                  public-facing readme
├── BUILD_BRIEF.md             next-build work queue + acceptance criteria
├── REPO_SETUP.md              this file (keep for history)
├── .gitignore
├── android-app/               the game (dependency-free Java, no Gradle)
│   ├── AndroidManifest.xml    v1.2.1, versionCode 4, label "Fists of Rage"
│   ├── build.sh               stages GLBs from ../assets/fighters (D6)
│   ├── res/drawable/ic_launcher.xml
│   └── src/com/tor/tabletopfighter/
│       ├── MainActivity.java  whole app (1,068 lines)
│       └── GlbModel.java      GLB parser (477 lines)
├── assets/
│   └── fighters/
│       ├── kairo-production-sheet.webp    four-angle target sheets
│       ├── vexa-production-sheet.webp
│       ├── kairo.glb / vexa.glb           source models (single copy, D6)
│       ├── kairo-model-turnaround.png
│       ├── vexa-model-turnaround.png
│       └── versus-model-proof.png         offscreen render of the GLBs
├── docs/
│   ├── FISTS_OF_RAGE_PRODUCTION.md   production bible (source of truth)
│   ├── ANDROID_APP.md                build log / app notes
│   ├── FIGHTER_PRODUCTION.md         fighter production report
│   ├── EMULATOR_TEST.md              emulator test report
│   ├── PHONE_AR_SPEC.md              D11 export — see status note below
│   └── media/                        proof images for README (4 screenshots)
│       ├── 01-v12-launch.png
│       ├── 03-placement.png
│       ├── 04-fight.png
│       └── 05-after-record.png
└── tools/
    ├── build_fighters.py      procedural fighter builder + proof renderer
    ├── make_test_fighter.py   test GLB generator
    └── test-fighter.glb       import-test model (12,484 B)
```

**GLB dedup (D6 settled, applied 2026-12-25):** `android-app/assets/` no
longer exists. `build.sh` stages `assets/fighters/kairo.glb` and
`vexa.glb` into `build/assets-staged/` at packaging time, so there is one
canonical copy and no "keep both identical" discipline. Verified: rebuild
from the staged tree produced a 156,248 B APK with both GLBs packaged,
apksigner v2+v3 OK, badging `com.tor.tabletopfighter` versionCode 4 /
versionName 1.2.1, CAMERA-only, label "Fists of Rage".

**Phone AR spec (D11 settled = yes, export pending):** the spec lives as
static UI content inside the vr-game-production space; it is NOT in that
space's data state (checked via its `getstate` action 2026-12-25 — notes
empty), so it cannot be exported through artifact actions.
`docs/PHONE_AR_SPEC.md` in the staged tree is a clearly-labelled stub
pointing at the implemented behaviour in the production bible §3 until the
spec text is pulled from the space UI by hand or the space gains an export
action. Do not present the stub as the exported spec.

Later additions (only when built): `quest/` for the Quest 3 lane,
`assets/fighters/` entries for BRAM/SOLA/NYX/ORIN.

## Commit vs Release — what goes where

**Commit to git** (source + docs + small assets; staged tree measured
2026-12-25 at 2,751,778 B excluding `build/` and `debug.keystore` — sheets
837 KB, GLBs 676 KB, screenshots ~570 KB, before source/docs/turnarounds/
versus proof; expect ~3 MB class, not 2.5 MB):

- All of `android-app/` except `build/` and `debug.keystore`
- `assets/fighters/` sheets (452,200 + 384,922 B), GLBs (356,824 +
  319,624 B), turnarounds, versus proof — the game's source art and the
  only copy of the models (D6). If a model passes ~10 MB, Git LFS is the
  default (D9 settled: decide at the time, default LFS).
- `docs/` including the four README screenshots. `02-cpu-select.png` is
  dropped (D12 settled) — README doesn't reference it; the file stays on
  disk in the emulator-test folder, not in git.
- `tools/` scripts + `test-fighter.glb` (`record_*.sh` emulator scripts
  stay out, D10 settled; the working emulator combo is in `AGENTS.md`)
- Root `.md` files + `.gitignore`

**GitHub Releases, never git history:**

- APKs, one Release per version, notes = build log entry (size, **full
  64-hex SHA-256**, what changed, verified how, honest limits):
  - `v1.0` — 29,149 B · `8165967432adc9dc8569a1a2e9b2585f0a3aa7dfcd883359e551c3c9d219ad93`
  - `v1.1` — 37,341 B · `ee8866da55daa2f717fd6553cc56058b70bf004de53fe388769f180504999577`
    (+ `test-fighter.glb` 12,484 B · `4eb939e5f24e148cfc9ca9dc0301367ed83c6a3110da0640a94778092f76e2ec`)
  - `v1.2` — 156,248 B · `8a8dd701a2752c046b51ab0bbb26d27d682e7583d2f5fc8b2fd2b05057c88479`
  - `v1.2.1` — 156,248 B · `8445591b0f0e1dbf5d5eca197fc525cf59ea78d50c7e3df54e3f45568957e999`
    (D4/D5 title rebrand: "FISTS OF RAGE v1.2.1", launcher "Fists of
    Rage", versionCode 4, package unchanged, installs over v1.2)
- Gameplay footage: `gameplay.mp4` (1,177,344 B),
  `gameplay-6x-speed.mp4` (722,669 B), `gameplay-select-placement.mp4`,
  `fight.mp4` — attach to the v1.2 Release as proof. Extracted frames
  stay out (regenerable).
- Target render webp (623,470 B) — Release asset labelled "target art,
  not a screenshot" (D7 settled). Never in `docs/media/`, never presented
  as gameplay.

**Hash the stored artifacts, not rebuilds.** Rebuilding from the staged
tree produces different APK bytes (timestamps): the 2026-12-25 D6
verification rebuild hashed
`5a59ffb5c309aecec1e439080ad21bba1224d8a0f0bcc72c68f7a71c732113b3`, which
correctly does not match the stored v1.2.1 file above. Release notes carry
the SHA-256 of the actual APK file being attached; the rebuild is a
separate "it still builds" gate.

**Never commit, anywhere:**

- `debug.keystore` (signing key; regenerating it breaks Tor's
  install-over path — keep the working copy backed up outside git). A
  fresh clone that runs `build.sh` generates a new keystore, which is a
  **different app identity** and will not install over Tor's build.
- `android-app/build/` (classes, dex, staged assets, unsigned/aligned APKs)
- Emulator files: AVD, `emu.log`, `record*.log`, `config-arm64.ini.bak`,
  frame extracts
- Anything from Nightglass / Pokémon / BayBlocks; the uploaded Street
  Fighter II APK; Tor's ROMs or other uploads

## .gitignore (initial, in staged tree)

```gitignore
# Android build output
android-app/build/
*.apk
*.aab
*.dex
*.class

# Signing — never commit keys
*.keystore
*.jks

# Footage — Release-only, never git
*.mp4
*.webm

# Emulator / local test artifacts
*.avd/
*.log
emu.log
record*.log
frame-*.png
fight-frame-*.png

# OS / editor
.DS_Store
.idea/
*.iml
.vscode/
```

`*.mp4` / `*.webm` / `*.log` are the enforcement for "footage never in
git" — without them the only guard is eyeballing `git status`.

## Branch strategy

- `main` = current shippable state; every version Tor receives is a
  commit on `main` + tag + Release.
- Feature branches per pipeline item: `fix/slab-bounds`,
  `feat/bram-model`, `feat/arcore-lock`, `feat/textures`, etc. Merge to
  `main` only after emulator verification (screenshots + logcat clean;
  footage for anything visual/gameplay).
- No force-push to `main`. No direct commits to `main` for untested work.
- Agents work on branches and report; Tor approves merges that change
  what he installs.

## Initial commit — file mapping checklist

Every current on-disk file → repo path. The staged tree at
`~/workspace/fists-of-rage/repo/` already matches this mapping (verified
2026-12-25); hash the stored APK artifacts (not rebuilds) for release
notes.

| On disk now | Repo path | In git? |
|---|---|---|
| `~/workspace/fists-of-rage/repo-pack/AGENTS.md` | `AGENTS.md` | ✅ |
| `~/workspace/fists-of-rage/repo-pack/README.md` | `README.md` | ✅ |
| `~/workspace/fists-of-rage/repo-pack/BUILD_BRIEF.md` | `BUILD_BRIEF.md` | ✅ |
| `~/workspace/fists-of-rage/repo-pack/REPO_SETUP.md` | `REPO_SETUP.md` | ✅ |
| `~/workspace/fists-of-rage/FISTS_OF_RAGE_PRODUCTION.md` | `docs/FISTS_OF_RAGE_PRODUCTION.md` | ✅ |
| `~/workspace/goals/vr-game-production-space/ANDROID_APP.md` | `docs/ANDROID_APP.md` | ✅ |
| `~/workspace/goals/vr-game-production-space/fighter-production/FIGHTER_PRODUCTION.md` | `docs/FIGHTER_PRODUCTION.md` | ✅ |
| `~/workspace/goals/vr-game-production-space/emulator-test/EMULATOR_TEST.md` | `docs/EMULATOR_TEST.md` | ✅ |
| Phone AR spec (vr-game-production space UI) | `docs/PHONE_AR_SPEC.md` | ⚠️ stub only — spec trapped in space UI, D11 export pending |
| `…/android-app/AndroidManifest.xml` | `android-app/AndroidManifest.xml` | ✅ |
| `…/android-app/build.sh` (D6 staging) | `android-app/build.sh` | ✅ |
| `…/android-app/res/drawable/ic_launcher.xml` | `android-app/res/drawable/ic_launcher.xml` | ✅ |
| `…/android-app/src/com/tor/tabletopfighter/MainActivity.java` | same path | ✅ |
| `…/android-app/src/com/tor/tabletopfighter/GlbModel.java` | same path | ✅ |
| `…/fighter-production/kairo-production-sheet.webp` | `assets/fighters/` | ✅ |
| `…/fighter-production/vexa-production-sheet.webp` | `assets/fighters/` | ✅ |
| `…/fighter-production/kairo.glb`, `vexa.glb` | `assets/fighters/` (single copy, D6) | ✅ |
| `…/fighter-production/*-model-turnaround.png`, `versus-model-proof.png` | `assets/fighters/` | ✅ |
| `…/fighter-production/build_fighters.py` | `tools/build_fighters.py` | ✅ |
| `~/workspace/proactivity/tabletop-v11/make_test_fighter.py` | `tools/make_test_fighter.py` | ✅ |
| `~/workspace/proactivity/tabletop-v11/test-fighter.glb` | `tools/test-fighter.glb` | ✅ |
| `…/emulator-test/01-v12-launch.png`, `03-placement.png`, `04-fight.png`, `05-after-record.png` | `docs/media/` | ✅ |
| `…/emulator-test/02-cpu-select.png` | — dropped (D12) | ❌ |
| `~/workspace/your_files/tabletop-ar-fighter.apk` (v1.0) | Release `v1.0` asset | ❌ Release |
| `~/workspace/proactivity/tabletop-v11/tabletop-ar-fighter-v1.1.apk` | Release `v1.1` asset | ❌ Release |
| `…/fighter-production/tabletop-ar-fighter-v1.2.apk` | Release `v1.2` asset | ❌ Release |
| `~/workspace/fists-of-rage/fists-of-rage-v1.2.1.apk` | Release `v1.2.1` asset | ❌ Release |
| `…/emulator-test/gameplay.mp4`, `gameplay-6x-speed.mp4`, `gameplay-select-placement.mp4`, `fight.mp4` | Release `v1.2` assets | ❌ Release |
| `~/workspace/imagine_media/media-generation-polished-aaa-quality-…webp` (target render) | Release asset, labelled target (D7) | ❌ Release |
| `…/android-app/debug.keystore` | — | ❌ never |
| `…/android-app/build/` | — | ❌ never |
| `…/emulator-test/frame-*.png`, `fight-frame-*.png`, logs, `record_*.sh` | — (D10: scripts stay out) | ❌ |

Pre-commit checks:

- [x] `.gitignore` in place before first `git add` (incl. `*.mp4`/`*.webm`/`*.log`)
- [ ] `git status` shows no `.apk`, `.keystore`, `build/`, footage
- [x] D4/D5 done: title-only rebrand + stale v1.1 label fixed in v1.2.1,
      so source version string matches the build
- [x] D6 applied: `build.sh` stages GLBs from `assets/fighters/`;
      duplicate `android-app/assets/` removed; rebuild verified
- [x] `bash android-app/build.sh` from the staged tree reproduces a
      working APK (156,248 B, v2+v3 signed, badging verified 2026-12-25;
      toolchain path documented in README; parametrize `AB` before
      outside contributors build)
- [x] Release-note hashes computed from the stored APK files, not a rebuild
- [ ] Phone AR spec exported → `docs/PHONE_AR_SPEC.md` (D11; blocked —
      spec is static space UI, not in space data state; stub in place)

## Step-by-step — Tor approved 2026-12-25; step 3a is his click

```bash
# 0. Tree already staged at ~/workspace/fists-of-rage/repo/
#    (zip snapshot: ~/workspace/fists-of-rage/fists-of-rage-repo.zip,
#     keystore excluded). D4/D5/D6 already applied.

# 1. Verify the staged build before any commit (done 2026-12-25; rerun
#    after any change)
cd ~/workspace/fists-of-rage/repo/android-app && bash build.sh
# expect: apksigner verify OK (v2+v3), badging com.tor.tabletopfighter
# versionCode 4 / versionName 1.2.1, label "Fists of Rage", SHA-256 printed.
# Emulator smoke test per AGENTS.md if anything changed.

# 2. Init + first commit (local only)
cd ~/workspace/fists-of-rage/repo
git init -b main
git add -A
git status            # eyeball: no apk/keystore/build/footage
git commit -m "Fists of Rage v1.2.1 state: tabletop AR fighter, KAIRO/VEXA models, emulator-verified"
git tag v1.2.1

# 3a. Tor creates the repo (the GitHub App cannot): github.com/new →
#     wilzon409/fists-of-rage, Private, NO README/.gitignore/license.
#     Then select fists-of-rage for the Muse GitHub App.
# 3b. Push (Tor's PC with gh, or Muse via connector for text files —
#     connector push is UTF-8 only, binaries need Tor's push/web upload):
git remote add origin https://github.com/wilzon409/fists-of-rage.git
git push -u origin main
git push origin --tags
#     Alternative if creating from a machine with gh and no repo yet:
#     gh repo create wilzon409/fists-of-rage --private --source . --push \
#       --description "Fists of Rage — original-fighter tabletop AR fighting game for Galaxy Z Fold7"
#     git push origin --tags

# 4. Releases with APKs + proof footage (full 64-hex SHA-256 of the
#    attached file, from the table above — never a rebuild hash)
gh release create v1.2.1 \
  ~/workspace/fists-of-rage/fists-of-rage-v1.2.1.apk \
  --title "v1.2.1 — Fists of Rage title rebrand" \
  --notes "156,248 B · SHA-256 8445591b0f0e1dbf5d5eca197fc525cf59ea78d50c7e3df54e3f45568957e999 · title-only rebrand, package unchanged, installs over v1.2 · build-verified, not emulator/Fold7 re-verified (title-only change) · not ARCore yet"
gh release create v1.2 \
  ~/workspace/goals/vr-game-production-space/fighter-production/tabletop-ar-fighter-v1.2.apk \
  ~/workspace/goals/vr-game-production-space/emulator-test/gameplay-6x-speed.mp4 \
  ~/workspace/goals/vr-game-production-space/emulator-test/gameplay.mp4 \
  --title "v1.2 — bundled KAIRO/VEXA 3D models" \
  --notes "156,248 B · SHA-256 8a8dd701a2752c046b51ab0bbb26d27d682e7583d2f5fc8b2fd2b05057c88479 · emulator-verified (install/launch/play, footage attached; slow-motion emulator capture, function not performance) · not ARCore yet · untested on Fold7"
# repeat for v1.1 / v1.0 with their APKs + hashes above
# (tag v1.1/v1.0 on the same initial commit if no per-version source
#  history exists — say so in the release notes; don't fabricate history)
# attach target render to a Release labelled "target art, not a screenshot" (D7)

# 5. Aftercare
# - Repo stays private until Tor explicitly says flip (D3). If it ever
#   goes public: Releases must exist first (README references the v1.2
#   Release footage), and the license decision (D8) lands before the flip.
# - Tick the 7 repo steps in the Fists of Rage space; update bible §6.
# - Back up debug.keystore outside git (losing it breaks install-over).
```

## Decisions — all settled 2026-12-25

Tor approved creation and asked for solid calls; every decision below is
answered, not defaulted. D4/D5/D6 are already executed in the staged tree.

**Blocking go-day set:**

| # | Decision | Settled answer | Status |
|---|---|---|---|
| D1 | Create now or wait for Fold7 test? | **Now** — Tor: "Yes, run those steps — create the private repo and push" | Blocked only on Tor creating the repo (App 403) |
| D4 | App identity | **(a) title-only rebrand** to Fists of Rage; package stays `com.tor.tabletopfighter` (install-over preserved; README already matches) | Done — v1.2.1 |
| D5 | Fix stale v1.1 title label? | **Yes**, same edit as D4 | Done — title reads "FISTS OF RAGE v1.2.1" |
| D6 | Duplicate GLB copies | **Dedupe** — `build.sh` stages from `assets/fighters/` | Done — rebuild verified 2026-12-25 |

**Non-blocking set:**

| # | Decision | Settled answer |
|---|---|---|
| D2 | Visibility at creation | **Private** |
| D3 | What flips it public | **Nothing automatic** — stays private until Tor explicitly says flip |
| D7 | Target render webp | **Release asset**, labelled "target art, not a screenshot"; never in docs/media |
| D8 | License | **None** while private; decide before any public flip |
| D9 | Git LFS if a model passes ~10 MB | **Decide at the time; default LFS** |
| D10 | `record_*.sh` emulator scripts | **Leave out**; combo documented in AGENTS.md |
| D11 | Export Phone AR spec to `docs/` | **Yes** — pending: spec trapped in vr-game-production space UI (not in data state); stub in place |
| D12 | `02-cpu-select.png` | **Drop** from commit; stays on disk in emulator-test/ |

Notes:

- **D3** is the one that gets decided by accident; settled answer removes
  the drift risk: no trigger, Tor's explicit word only.
- **D8** — no license is correct for a private repo, but going public
  without one still permits viewing and forking under GitHub's terms.
- **D11** — export was attempted via the space's data actions 2026-12-25;
  the spec is static page content, not state, so it needs a manual pull
  from the space UI or a future export action.
