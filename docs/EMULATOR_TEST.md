# Tabletop AR Fighter — Emulator Test (2026-12-24/25)

## Verdict
The app **installs, launches, and plays** in an Android emulator. Fighter select → CPU select → fight-area placement → locked arena → live fight with health bars, timer, and touch controls all worked, with no app crashes in logcat. Genuine screenrecord footage of the running app is in `gameplay.mp4` (raw) and `gameplay-6x-speed.mp4` (same footage sped up 6x, labelled as such).

## What was tested
- **v1.1** (`tabletop-ar-fighter-v1.1.apk`, 37,341 B, versionCode 2): `adb install -r` → **Success**. Launched (first launch screenshot was truncated by a runtime restart and deleted; launch itself confirmed by process + later screens).
- **v1.2** (`fighter-production/tabletop-ar-fighter-v1.2.apk`, 156,248 B, versionCode 3, versionName 1.2) installed over v1.1 → **Success**. All screenshots and footage below are **v1.2**, even though the in-app title still reads "TABLETOP AR FIGHTER v1.1" — the UI label was not bumped.
- Camera permission granted via `pm grant`; emulator fake-camera scene shows behind the arena.

## Screenshots (all read and verified)
- `01-v12-launch.png` — "Choose YOUR fighter", KAIRO selected; KAIRO and VEXA cards show detailed 3D-model renders, BRAM/SOLA/NYX/ORIN are simple placeholder figures. "Import my Meshy/Krypto GLB" button and "NEXT: CPU FIGHTER" present.
- `02-cpu-select.png` — "Choose the CPU fighter", VEXA selected, "SELECT FIGHT AREA".
- `03-placement.png` — "SELECT THE FIGHT AREA", default A-B-C-D slab over the fake camera, "Corners set: 0/4 (or just lock the default arena)", "LOCK ARENA & FIGHT". Minor UI overlap: BACK button covers the "S" of SELECT; instruction line runs off both edges at 720px width.
- `04-fight.png` — Fight start: KAIRO vs VEXA (CPU), full health bars, timer 99, "FIGHT!", both 3D models on the slab, controls ◀ JMP ▶ BLK PUN KCK SPC.
- `05-after-record.png` — Mid-fight: timer 83, KAIRO health ~35%, VEXA ~70%, energy bars full, VEXA mid-kick with hit-flash. Inputs (move/punch/kick/block/jump/special) landed and health/timer visibly changed.

## Gameplay footage (real screenrecord, not generated, not a slideshow)
- `gameplay.mp4` — 339.5 s, 720x1280, H.264, 212 frames, 1,177,344 B. Concatenation of two genuine `adb shell screenrecord` captures from the running app: `gameplay-select-placement.mp4` (fighter select → CPU select → placement) and `fight.mp4` (live fight, timer 80→75, KAIRO health draining to near-empty, VEXA health dropping). Extracted frames `frame-*.png` and `fight-frame-*.png` confirm the content.
- `gameplay-6x-speed.mp4` — same footage at 6x speed, 57.0 s, for watchability. The raw capture is slow because the emulator ran under software CPU emulation (no KVM on this VM), so guest time ran ~3x slower than wall time and screenrecord captured ~0.6 fps. On Tor's Fold7 the game will run at full speed; this footage proves function, not performance.
- Honest limitation of the footage: the first recording hit screenrecord's 170 s guest-time limit during placement, so the fight segment is a second recording started mid-match. The join is at the placement→fight transition. Nothing was generated or staged; every frame is the actual app.

## Crashes / errors
- No `FATAL` / app crash in logcat; app process alive at end of test.
- Emulator environment problems (not app problems): no `/dev/kvm` and no vmx/svm on this VM; current emulator (37.x) refuses x86_64 without KVM and refuses ARM64 images on x86 hosts; emulator 30.7.3 + API 28 x86_64 image under TCG (`-no-accel -icount shift=2`) was the working combination. API 30 image boot-looped system_server under TCG watchdog. sdkmanager could not download through the proxy (Java tunneling failure); emulator/system images were fetched with curl from dl.google.com and unpacked manually.

## Not proven / not tested
- Real camera, real table placement, gyro parallax, Fold7 hardware, fold/unfold behaviour, performance/FPS on a real phone.
- GLB import flow: not exercised — the system file picker under this slow emulator was impractical; the button is present on the select screens. Bundled KAIRO/VEXA 3D models in v1.2 do render in select cards and in the fight.
- Fighters drifted toward the left edge of the slab during the recorded fight (partly off-arena in `fight-frame-*.png`) — worth checking on-device whether that's CPU/player movement or a bounds issue.
- Sound, two-player, best-of-3 round flow beyond round 1 not verified.

## Emulator setup left on disk
- SDK: `~/workspace/android-build/sdk/` (emulator 37.4.5, plus 30.7.3 in `emulator-old/` which is the one that worked; API 28/29/30 system images).
- AVD: `~/.android/avd/tabletop.avd` (API 28 x86_64 default, 720x1280, 1536 MB RAM). Working boot command:
  `emulator-old/emulator/emulator -avd tabletop -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect -memory 1536 -cores 2 -no-accel -qemu -icount shift=2,sleep=off`
- Emulator was shut down cleanly (`adb emu kill`) after the test.
