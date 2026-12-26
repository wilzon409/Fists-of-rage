# Fists of Rage — WebXR AR/XR device test script (Fold7 + Quest 3)

For Tor. This is the first build with an **ENTER AR / ENTER VR (XR)** button.
It has **never run on a real device** — the build VM has no WebGL/WebXR, so
only the logic is tested (61 Node tests). Your run below is the proof.
Original fighters only; no Capcom content. Nothing here pushes to GitHub.

What the mode is supposed to do: the arena becomes a ~1.2 m tabletop slab
(fighters ~17 cm tall). On the Fold7 it should sit on your real table in
passthrough AR; on Quest 3 it should appear as a tabletop arena in VR
(or passthrough AR if the Quest browser offers it). The flat game must keep
working exactly as before when you don't touch the XR button.

---

## Step 0 — Serve it over HTTPS (required, ~5 min)

WebXR only works in a *secure context*: `https://…` or `localhost`.
Opening `http://192.168.x.x:8931` from the phone will show
**"AR/XR NOT AVAILABLE — needs HTTPS"**. That message working is itself
test #1. Pick one:

- **Tunnel (easiest):** on TORO, in the `babylon` folder:
  `python3 -m http.server 8931`, then in a second terminal
  `cloudflared tunnel --url http://localhost:8931`
  (or `ngrok http 8931`). Open the `https://…` URL it prints, on the
  phone/Quest. Note: tunnel = your folder is reachable from the internet
  while it runs; close it when done.
- **Local cert:** `mkcert -install` then `mkcert <TORO-LAN-IP>`, serve the
  folder with that cert (any static HTTPS server), accept the cert warning
  once on the phone. Chrome may still refuse WebXR with a self-signed cert
  you clicked through — if so, use the tunnel.
- **Static host:** upload the `babylon` folder to any HTTPS static host
  and open that URL. (Your call where; nothing is uploaded for you.)

Sanity first on TORO desktop Chrome at `http://localhost:8931`: select
screen loads, button reads **AR/XR NOT AVAILABLE** with a plain-English
reason (desktop has no immersive session — correct), and a flat match
plays. If the flat game broke, stop and report that first.

---

## Test A — Fold7 Chrome (AR tabletop, ~10 min)

1. Open the **HTTPS** URL in Chrome on the Fold7 (unfolded). Wait for the
   select screen. Read the pill under the XR button:
   - ✅ **ENTER AR** + "AR available…" → continue.
   - ⚠️ "needs HTTPS" → you're on an http:// URL; redo Step 0.
   - ⚠️ "no immersive AR/VR session" → Chrome/ARCore isn't offering AR on
     this phone (check Google Play Services for AR is installed/enabled,
     Chrome is current). Screenshot the exact text and report it — that
     decides whether we go native ARCore next. Flat game should still play.
2. Pick a fighter, start a match (so fighters exist), then tap **ENTER AR**.
   Accept Chrome's AR/camera permission prompt.
   - ✅ Camera passthrough fills the screen; you see your room/table, not
     the dark sky. A red ring (reticle) appears where the phone points at
     a flat surface, and the arena slab previews there, ~1.2 m wide,
     fighters standing on it, audience side facing you.
   - Move the phone: preview follows the reticle. Point at the floor:
     arena preview drops to the floor — expected.
   - ⚠️ No reticle ever, arena just floats in front of you: hit-test
     isn't available; it's using the fallback spot. Still tap to place,
     note it in your report (it matters).
3. Tap the screen once to lock placement.
   - ✅ Arena stays put. Walk 360° around the table: slab stays locked to
     the table, fighters keep fighting (CPU vs your idle fighter), you can
     see their backs from behind. This walk-around is the big one —
     record video if you can.
   - Tap again: your fighter punches. (Tap = punch is the only phone-AR
     control; health bars/touch buttons are DOM and don't exist inside
     AR. Full controls need a Bluetooth gamepad paired to the phone:
     stick/d-pad move, X punch, Y special, B kick, A jump, bumpers block.)
4. Exit: Android back gesture (or the AR session's close button).
   - ✅ You're back in the flat game, same match, arena/sky normal,
     touch buttons work, button reads ENTER AR again.
   - Re-enter AR once: placement flow repeats cleanly, no doubled arena,
     no giant fighters.
5. Note: fps feel (smooth/choppy), phone heat after ~3 min, any drift
   (arena slowly sliding/rotating off the table), shadows looking wrong,
   particles (hit sparks) appearing in the wrong place or huge.

## Test B — Quest 3 browser (VR tabletop, ~10 min)

1. Open the same **HTTPS** URL in the Quest Browser. Read the button:
   - ✅ **ENTER AR** (passthrough offered) or **ENTER VR (XR)** — either is
     a pass; note which one you got.
   - ⚠️ NOT AVAILABLE + reason text → screenshot/report exact wording.
2. Start a match flat first (laser-pointer click a fighter card), then
   click **ENTER AR / ENTER VR (XR)**.
   - AR: same reticle + trigger-to-place as the phone, on a real table.
   - VR: arena appears ~1.4 m in front of you at table height, dark void
     around it, backdrop pillars/shards shrunk around the slab. Pull
     trigger once to lock it there.
   - ✅ Arena ~1.2 m wide, fighters ~17 cm, stays put when you walk/lean
     around it (guardian permitting). No face-glued arena, no giant slab.
3. Play with controllers: **trigger punch · squeeze block · thumbstick
   move · A/X jump · B/Y kick · thumbstick-click special.** Try each once;
   note any that don't respond or feel swapped. Controller models are
   deliberately not loaded (they'd come from a CDN) — laser pointers only.
4. Exit via the Quest menu / long-press Meta button to leave the session,
   or the browser's exit. ✅ Back to flat game, match intact, re-enter
   works. Note comfort (any nausea), fps feel, passthrough quality if AR.

---

## What to report back (copy/paste, fill in)

```
Device: Fold7 Chrome / Quest 3 browser (version if shown)
URL type: tunnel / mkcert / static host (https?)
Button said: ENTER AR / ENTER VR (XR) / NOT AVAILABLE + exact status text
Reticle appeared: yes / no
Placed on table: yes / fallback-float / failed (exact error text)
Walk-around lock: solid / drifts (how much, how fast) / glued to face
Tap/trigger punch: works / no
Controllers/gamepad: each input works? which don't
Exit + re-enter: clean / broken (what happened)
Flat game after: normal / broken (what changed)
fps feel + heat:
Video/screenshots attached: yes/no
Verdict: close enough / fix list
```

Exact error/status wording beats a summary — it maps straight to code.

## Known limits (by design or unverified — don't report these as bugs)

- **Unverified on device.** All of the above is intended behaviour from
  code + Node logic tests, not observed behaviour.
- No DOM HUD inside XR: no health bars, timer, banners, or touch buttons
  in immersive mode. In-scene HUD is future work.
- Phone AR controls = tap to place, tap to punch. Full move set needs a
  Bluetooth gamepad (phone) or Quest controllers.
- No re-place without exiting and re-entering XR.
- Placement uses hit-test + anchors when the browser grants them;
  otherwise a fixed fallback spot in front of you. Anchor success is
  silent — drift (or none) in your report is how we find out.
- AR reference space is `local`, VR is `local-floor`; room-scale /
  `unbounded` is not used yet. Arena is tabletop-only (1.2 m), no
  room-scale 10 m mode, no pinch-resize/rotate yet.
- Bloom post-processing is desktop-camera only; XR may look flatter.
  Projectile glow light and shadows are not repositioned for tabletop
  scale and may look off. Particle bursts are rescaled best-effort.
- Fighters are still baked-pose GLBs with procedural whole-body motion
  (no skeleton), same as flat. VEXA stats still assigned, not locked.
- Entering XR mid-match is supported; starting a *new* match (fighter
  select) still happens on the flat screen.
