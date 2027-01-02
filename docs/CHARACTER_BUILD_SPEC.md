# Character build spec

Exact settings for whoever models, skins, rigs and animates the fighters. Written 2027-01-01.

`docs/ART_PROMPTS.md` has the step prompts. `docs/GRAPHICS_UPGRADE.md` has the terms and the finished standard. This file has the numbers. They are starting points to test on the real phone and headset, not measured results.

## 1. Mesh

| Part | Triangles (25,000 total) | Shape rules |
|---|---|---|
| Head and face | 5,000 | Rings around eyes and mouth, real eyelid thickness, separate eyeballs |
| Hands, both | 4,000 | Three rings per finger joint, separate thumb muscle, closes into a fist |
| Body and outfit | 10,000 | Delete skin hidden under clothes |
| Hair | 3,500 | Big shapes first, then a few loose strands |
| Shoes, straps, buckles | 2,500 | Bevel edges that catch light |

- Quads while modeling. Triangulate only on export.
- Three rings at each elbow and knee, closer together on the inside of the bend.
- Shoulder rings follow the muscle, not a straight cut.
- Every sleeve, hem and collar needs visible thickness.
- Mirror the base body, then break the symmetry in hair, folds, straps and scars.
- LOD1 at 50% and LOD2 at 25%. Keep the outline and the hands.
- 25,000 is the safe start. Test a heavier KAIRO on both devices before raising the budget for all six.

## 2. UVs and textures

- One 2048 set per fighter on the phone, 1024 on Quest.
- Give the face about 25% of the space and the hands about 10%.
- Hide seams behind ears, inside arms and along real stitching.
- Leave 8 pixels between pieces at 2048.
- Bake from the high-poly model: normal, ambient occlusion, curvature, thickness.
- Normal maps use the OpenGL direction, which Unity expects. If dents look like bumps, flip green.
- Unity packing: metallic in red, smoothness in alpha. Smoothness is roughness inverted.
- Only base color is sRGB. All other maps are linear data.
- Compress with ASTC: 4x4 for face and normals, 6x6 for the rest.

## 3. Material starting values

| Surface | Roughness | Metallic | Makes it real |
|---|---|---|---|
| Skin, cheeks and arms | 0.50 to 0.60 | 0 | Pores, faint veins, redder knuckles, elbows and ears |
| Skin, nose and forehead | 0.35 to 0.45 | 0 | Slight oil shine |
| Sweaty skin | 0.20 to 0.30 | 0 | Fades in as health drops |
| Lips | 0.30 to 0.40 | 0 | Fine vertical lines |
| Eyes | 0.05 to 0.10 | 0 | Clear front layer, darker under the lid, never pure white |
| Cotton | 0.80 to 0.95 | 0 | Visible weave, soft edge sheen |
| Technical fabric | 0.55 to 0.70 | 0 | Tight weave, clean seams |
| Leather | 0.40 to 0.60 | 0 | Creases at bends, lighter worn edges |
| Rubber soles | 0.75 to 0.90 | 0 | Scuffs and dust |
| Bare metal | 0.20 to 0.45 | 1 | Scratches in roughness only |

Nothing is pure black or pure white. Base color holds no shadows or highlights.

## 4. Skeleton and skin weights

- One shared humanoid skeleton for all six. BRAM needs his own adjusted clips because of his size.
- Four bone influences per vertex at most.
- Two twist bones in each forearm and one in each upper arm and thigh.
- Hips and shoulders blend over a wide area. Fingers and head blend over a narrow one.
- Corrective shapes for: elbow bent 130 degrees, knee bent 130 degrees, arm straight up, leg kicked to head height, full fist.
- Spring bones for hair, straps and capes. Give each a collision capsule so nothing passes through the body.

Test poses. Every one must pass before animating: guard, straight punch, head-height kick, deep squat, arms up, full twist, lying flat.

## 5. Building a move that feels real

Use the frame counts in `design/fighters.json`. Example, KAIRO's Side Kick: startup 8, active 4, recovery 15.

| Frames | What the body does |
|---|---|
| 1 to 3 | Weight shifts to the support leg, hips turn away, guard stays up |
| 4 to 6 | Knee lifts and points at the target, support foot pivots |
| 7 to 8 | Hips snap over, leg drives out. Almost all the speed is here |
| 9 to 12 | Full reach, heel lands, pose holds. Impact effect on first contact |
| 13 to 18 | Leg pulls back the way it came, hair and straps catch up |
| 19 to 27 | Foot lands with a small knee bend, back to stance |

Rules for every move:

- Head and eyes reach the target before the strike does.
- Curved paths for hooks and kicks, straight paths for jabs.
- Uneven speed. Slow start, very fast middle, soft end.
- The opposite arm balances every kick.
- Show one smear or trail for 2 or 3 frames, never longer.
- Film yourself or a friend doing the move and use it as timing reference.

Each fighter also needs: idle, tired idle, walk both ways, dash both ways, jump, block high and low, light and heavy hit for head and body, knockdown, get up, dizzy, win, lose, intro.

## 6. Making hits feel strong

Everything below starts on the same step.

| Piece | Light | Heavy | Special |
|---|---|---|---|
| Freeze, current design | 4 | 7 | 12 |
| Freeze, test against it | 6 | 10 | 14 |
| Struck body shake | Tiny | Small | Medium |
| Sparks | 8 | 14 | 20 |
| Sound layers | Slap | Slap and thud | Slap, thud, power sound |
| Vibration | 20 ms | 40 ms | 80 ms |
| Arena shake | None | Tiny | Small |

Projectiles freeze only the fighter who is hit. Never shake the camera.

## 7. Better gameplay

1. **Input buffer:** accept a button pressed up to 6 steps early.
2. **Cancel windows:** a clean light hit can flow into a heavy or special.
3. **Clear warning:** every heavy and ultimate has a sound and glow before it lands.
4. **Short losses of control:** the player can act again quickly after being hit.
5. **Combo limit:** damage already drops with each hit. Also end a combo after too many hits.
6. **Comeback choice:** spend energy to escape a combo once per round.
7. **AI levels:** easy reacts slowly and misses. Hard blocks well but still makes mistakes.
8. **Balance:** computer tests found ORIN far too strong and SOLA far too weak. Torrey decides on any number change.

Items 2, 5 and 6 are new rules. Ask Torrey before adding them.

## 8. Mistakes that make it look cheap

- Smooth plastic skin with one even shine
- Wide staring eyes with no eyelid shadow
- Paper-thin clothes
- Every joint moving at the same time and speed
- Feet sliding or hovering
- Effects so bright they hide the hit
- Six fighters sharing one set of moves

## 9. Prompt for the 3D tool or agent

> You are a senior fighting-game character artist. Build KAIRO only, from the attached character sheet. Follow docs/CHARACTER_BUILD_SPEC.md for mesh, UVs, textures, materials, skeleton and weights. Never build the body from cylinders, spheres or cubes. Work in this order and stop for approval after each: sculpted body, low-poly mesh, textures and skin, skeleton with all seven test poses, fighting stance, then one punch and one kick. At each stop show front, side, back and face close-up renders in soft daylight, plus triangle count and texture sizes. List everything that does not match the sheet. Use free tools first and ask before spending money or credits.
