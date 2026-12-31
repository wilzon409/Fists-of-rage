# Fists of Rage: rebuild brief

What was found, what to keep, and what to do first. The full game design is in `docs/GAME_DESIGN.md`.

For the agent who builds it (Claude Code, Codex or OpenCode on TORO). Updated 2026-12-31.
Replaces the earlier version of this brief. Nothing has been built or changed yet.

## 1. The game Torrey wants

- One-on-one fighting in the style of classic Street Fighter, with six original fighters.
- You look through the device at your real counter or table, place the arena, and it stays there while you walk around it.
- You can shrink or grow the arena and fighters at any time, including mid-fight.
- It must be playable on a Galaxy Z Fold7 (Android) and a Quest 3.
- Each fighter gets their own fight moves, special effects and arena setting. See `docs/GAME_DESIGN.md`. They are proposals until Torrey approves them.

## 2. Verdict: start the game clean, keep the design

Rebuild the app. Keep the fighters, art, stats, fight rules and screen flow.

Why not patch Muse's version:
- The Android app paints a flat picture over the camera. It cannot lock to a surface, so the main feature needs a different base.
- The fighters are stiff shapes with no skeleton, no textures and no animation. Arms and legs cannot move.
- The web version is not in anything Torrey has. Muse's own notes say its AR mode shows no health bars, timer or buttons, and on a phone you can only tap to punch.

## 3. What was found

Checked: GitHub repo (commit ab56604), the uploads, and the Drive folder "Fists of rage ar/xr".

| Item | Found? | Notes |
|---|---|---|
| Android source v1.5.0 | Yes, GitHub | Newest code available |
| Android app file | Only v1.2.1 | Old. Has 2 real 3D fighters; the other 4 are simple drawn figures |
| Repo zips | 3 uploads, 2 different | Both are v1.2.1 from Dec 25. Older than GitHub |
| KAIRO and VEXA sheets | Yes, in the zips | Good quality, usable |
| SOLA, NYX, ORIN sheets | Yes, uploads and Drive | Need cleanup, see section 5 |
| BRAM sheet | **No** | Get from Muse or redraw |
| Six 3D models | Can be regenerated | GitHub's `tools/upgrade_fighters_v2.py` rebuilds all six once its folder paths are changed. Tested in a scratch copy: triangle counts match the docs. Placeholder quality only |
| v2.0.0 package, web game, target pictures | **No** | The handoff says they are in Muse's workspace. Not in Drive or GitHub |
| Four muse.ai links | Could not open | The site blocks automated reading |

Two of the six extra Drive pictures did not load for review: `JqiGghZrWoj2iV.1.png` and `yNGtdfGNxj8IXA.1.png`. Look at them before starting art.

## 4. What Muse's notes get wrong or leave confusing

- **"Locked arena" is not a real lock.** It slides the picture up to 70 pixels as the phone turns.
- **Documents disagree on version.** Uploaded files say v1.2, the repo says v1.5.0, the handoff says v2.0.0. For anything not in this brief, trust the GitHub code first.
- **The fighter descriptions promise different specials,** but the Android code gives all six the same projectile.
- **ORIN is described as having the longest kick,** but everyone's reach is identical.
- **"Tests pass" does not mean playable.** Muse's own check says nobody had seen the web version draw on a screen. No build is confirmed on a real Fold7 or Quest.
- **Uploaded fighter file says stats are "proposed".** The newer repo file says five are locked by Torrey. Use the newer one.

## 5. Fighters

Values are health / speed / power.

| Fighter | Stats | Special to build | Art status and fix |
|---|---|---|---|
| KAIRO | 100 / 1.00 / 1.00 | Energy projectile | Ready. Build first |
| VEXA | 90 / 1.25 / 1.00 | Spinning high kick | Ready |
| BRAM | 130 / 0.70 / 1.40 | Close-range slam | Sheet missing. Bald, thick beard, dark olive singlet, taped forearms, heavy boots |
| SOLA | 80 / 1.40 / 0.80 | Fast multi-hit dash | Two outfits. Use Drive picture `JqiGghZrWoj2iV.0.png`: jacket and shorts match in every view |
| NYX | 95 / 1.20 / 1.00 | Shadow-step behind the opponent | Cape is long in one sheet, short in others. Footwear changes too. Use the short cape and flat boots |
| ORIN | 100 / 1.00 / 1.05 | Long spinning kick, longest reach | Usable. Written description has no gloves but the art does. Suggested: keep the gloves |

For all sheets: remove fake logos and lettering. SOLA, NYX and ORIN show the front twice, so add a true three-quarter view. For 3D conversion, redraw each fighter in a neutral pose with arms away from the body.

## 6. Recommended build: one Unity project, two versions

Use Unity with AR Foundation.
- Android version: Google ARCore plug-in.
- Quest 3 version: Unity OpenXR Meta plug-in, with the real room visible.
- Unity lists surface detection and anchors as supported on both.
- Torrey already uses Unity for OTON, which was last on 6000.7.1f1. Confirm the installed version and its Android modules first.
- Create a new, separate project. Do not touch OTON, BayBlocks, Nightglass or Rising Saints.

Keep three parts separate:
1. **Fight rules:** plain C# with no graphics. Fixed 60 steps per second. Fully tested.
2. **Arena view:** fighters, effects, sound and health bars. Reads from the rules.
3. **Device layer:** placement, resizing and controls. One for phone, one for Quest.

Suggested folders: `Assets/Fists/Core`, `Arena`, `Phone`, `Quest`, `Fighters/<name>`, `Tests`, plus `docs`.

## 7. How it must behave

**Placement**
- Move the device until a surface is found. A ghost arena follows where you point.
- Tap to place, then LOCK. The arena is anchored to the real surface.
- MOVE ARENA pauses the fight and allows re-placing.
- If tracking is lost, pause and show "Point at the counter". Resume in the same place.

**Shrink and grow**
- Phone: two-finger pinch on the arena, plus small minus and plus buttons.
- Quest: grab with both hands and pull apart or push together, or use a thumbstick.
- Suggested size: 0.6 m wide at the start, from 0.3 m to 2 m. Remember the last size.
- Resize one parent object around its contact point. Never change damage, reach or speed.
- A touch that begins on a fight button is never a pinch.

**Controls**
- Phone: left and right on the left side; punch, kick, block, jump and special on the right. All must work during AR. Health, timer and energy stay on screen.
- Buttons must not overlap. In Muse's v1.2 screenshot JMP covers the right arrow.
- Support the Fold7 folded, unfolded, and changed mid-fight.
- Quest: thumbstick moves, buttons attack. Health bars float above the arena.
- Left and right always match the player's current view, even after walking to the other side.

**Fight rules to carry over from the Android code**
- Best of 3 rounds, 99-second timer, computer opponent.
- Punch 6 damage, kick 9, special 13, each times the fighter's power.
- Blocking lets 12% through. A special costs 50 of 100 energy.
- These are starting numbers. Tune after real play.

## 8. Work order

Follow the build order in section 11 of `docs/GAME_DESIGN.md`. Before step 1, get the v2.0.0 package and BRAM sheet from Muse and check the tools and devices. If the Fold7 cannot lock the box in step 1, stop and report.

## 9. Rules

- Original fighters, names, moves, art and sounds only. Street Fighter is a style reference, never a source.
- "Works" means video from the real Fold7 or Quest. Emulator clips and generated pictures do not count.
- The current GitHub repo is public. The rebuild goes in a new private repo.
- Never commit signing keys such as `debug.keystore`.
- Ask Torrey before any push, release, purchase, or change to locked stats.

## 10. Decisions made by Torrey (2026-12-31)

1. Unity for both Fold7 and Quest 3.
2. VEXA stays 90 / 1.25 / 1.00, now locked, with a spinning high kick special.
3. SOLA wears the jacket and shorts. NYX wears the short cape and flat boots.
4. The rebuild goes in a private repo. It has not been created yet.

## 11. Not confirmed

- Fold7 on Google's ARCore list: could not be read. Stage 1 tests it directly.
- The v2.0.0 package was never seen, so every claim about it comes from Muse's notes.
- v1.5.0 was read, not run.

## First prompt for the building agent

> Read docs/REBUILD_BRIEF.md and docs/GAME_DESIGN.md fully. Gather the missing files, then do step 1 only. Create a new Unity project separate from all my other games, in a new private repo. Do not build fighters yet. Tell me in plain words what to click, and stop when I can test the box on my Fold7.
