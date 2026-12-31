# Fists of Rage: art and animation prompts

Copy-and-paste prompts for making the fighters, arenas, effects and knockouts look finished. Use them in order. Moves and timings come from the game design document.

## 1. Read this first

**Why the old fighters look blocky.** An AI was asked to build people from code, so it stacked tubes and balls. No wording fixes that. The body has to come from an image-to-3D tool using your character art. Blender is then used to clean it, add the skeleton and check it.

**What "matches the picture" means.** A still made in Blender can get close to your sheets. The live game on a phone or Quest will be a step below, because it draws the fighters 60 times or more a second. Judge the model by the phone version.

**Nothing comes out perfect the first time.** Expect several tries per fighter. Hands, faces and hair usually need the most fixing.

## 2. Tools for each job

| Job | Tool | Notes |
|---|---|---|
| Clean character art | Your image AI | Fix the sheets before making 3D |
| Picture to 3D body | Meshy | Use Multi-view and A-Pose. Both can need a paid plan |
| Clean-up, skeleton, test pictures | Blender with the Claude Blender connector | Runs on the PC through Claude Desktop |
| First set of moves | Mixamo or Meshy's animation library | Good starting clips, not final |
| Custom fight moves | Cascadeur | Made for physical action. The free version cannot export to Unity |
| Effects, knockouts, lighting, game | Unity | Ragdoll and effects belong here, not in Blender |

Free options for these jobs are listed in `docs/AI_TEAM_BRIEF.md`, section 6. Try those before paying.

## 3. Words to use

| Say this | It means |
|---|---|
| **Character turnaround sheet** | Same character from front, three-quarter, side and back |
| **A-pose** | Standing straight, arms 45 degrees out. Needed for a clean skeleton |
| **Watertight single mesh** | One closed body, no gaps or stuck-together parts |
| **Retopology, edge loops** | Rebuilding the surface so elbows and knees bend cleanly |
| **Normal map baking** | Copying fine detail onto a lighter model |
| **PBR textures** | Color, roughness, metallic and normal maps. Makes skin look like skin |
| **Subsurface scattering** | Light glowing softly through skin |
| **Hair cards** | Flat strips that look like real hair and run fast |
| **Rig, weight painting** | The skeleton, and how the skin follows it |
| **Silhouette** | The outline. Each fighter should be known from this alone |
| **Line of action** | One strong curve through the body in a pose |
| **Anticipation, contact, follow-through, recovery** | The four parts of every hit |
| **Weight shift, hip rotation** | Power comes from the legs and hips, not the arm |
| **Smear, motion trail** | Blur that makes a fast hit readable |
| **Hit-stop** | A tiny freeze when a hit lands |
| **Root motion, in place** | Whether a clip moves the character. Use in place here |
| **Active ragdoll** | The body goes limp but keeps some muscle. Best for knockouts |
| **Rim light** | A bright edge that separates the fighter from the background |
| **Diorama** | A small complete scene, like a model set. This is what each arena is |

## 4. Step one: clean the character art

Attach the fighter's sheet, then paste this with that fighter's line from section 5.

> Redraw this exact character as a clean character turnaround sheet for 3D modeling. Four full-body views at the same scale and height: front, three-quarter, true side, and back. Neutral A-pose, arms 45 degrees away from the body, fingers slightly apart, feet shoulder-width apart. Keep the same face, hair, body, outfit and colors in every view. Orthographic view, flat even studio light, plain light grey background. Stylized realism, sharp material detail: fabric weave, stitching, leather grain, skin texture. No logos, no lettering, no patches, no props, no effects, no shadows on the body.
>
> Character: [paste the fighter line]

Check that all four views match before moving on. If one is different, redo that view only.

## 5. Fighter lines

**KAIRO:** Athletic young man, short messy dark brown hair. Open teal and black sleeveless hooded vest over a teal shirt, black cargo trousers with teal straps, black forearm wraps and fingerless gloves, black and teal sneakers.

**VEXA:** Athletic adult woman, very long straight silver hair in a high ponytail. Crimson and black strapped fighting top, black leggings with crimson side panels, crimson sash ribbons at the hip, black fingerless gloves, white and crimson sneakers.

**BRAM:** Massive muscular man, bald, thick dark beard, olive skin, wide neck and shoulders. Sleeveless dark olive wrestling singlet, off-white tape on both forearms, heavy black boots. A head taller than the others.

**SOLA:** Lean athletic adult woman, warm brown skin, cropped white-blonde hair. Cropped yellow jacket worn open over a white sports top, yellow athletic shorts with white trim, white hand wraps, white socks and training shoes. Jacket on in every view.

**NYX:** Tall slender adult woman, dark purple hood and short shoulder cape that ends above the elbows, black lower-face mask, glowing violet eyes. Fitted black suit with violet lines, silver forearm wraps, black fingerless gloves, flat black knee boots. No long cape, no heels.

**ORIN:** Muscular athletic adult man, short dark hair. Sleeveless white martial arts jacket with green trim, green cloth belt tied at the front, loose black trousers, black fingerless gloves, white ankle wraps, bare feet.

## 6. Step two: make the 3D body

In Meshy, choose Image to 3D and set:

- **Multi-view:** on. Front first, then side, back and three-quarter
- **Pose:** A-Pose
- **Textures:** on, with PBR maps
- **Detail:** highest available. It gets reduced later in Blender

Make three versions. Pick the best face and hands, and export it.

## 7. Step three: clean it in Blender

Open the model in Blender, attach the character sheet, then paste:

> You are a senior game character artist working in my open Blender scene. The imported model is [NAME]. The attached sheet is the quality target.
>
> Rules: do not build body parts from primitives such as cylinders, spheres or cubes. Do not replace the model. Save a new numbered copy before each stage. After each stage, render front, side and back, compare them with the sheet, list what does not match, and fix it before going on.
>
> 1. Inspect: report triangle count, loose parts, holes, flipped normals, overlapping faces and texture sizes.
> 2. Clean: make a watertight mesh, fix normals, remove hidden faces, set height to [HEIGHT] m, feet at zero, facing -Y, transforms applied.
> 3. Separate hair, jacket or cape, sash or belt, and eyes into named objects.
> 4. Retopologize the body for animation, with clean edge loops at shoulders, elbows, wrists, knuckles, hips, knees, ankles, eyes and mouth. Phone version 25,000 triangles in total, headset version 15,000.
> 5. UV unwrap without visible stretching. Bake normal and ambient occlusion maps from the detailed model.
> 6. Materials: Principled BSDF with base color, roughness, metallic and normal at 2048. Skin has light subsurface scattering and pores. Cloth shows weave, leather shows grain, metal shows small scratches.
> 7. Hands: five separate fingers with correct thickness, able to close into a proper fist.
> 8. Face: match the sheet's eyes, brows, nose, mouth and jaw. Clear eyes with a small highlight.
>
> Stop and show me the renders. Do not start rigging until I approve.

Heights: KAIRO 1.80, VEXA 1.73, BRAM 2.05, SOLA 1.68, NYX 1.78, ORIN 1.82.

## 8. Step four: add the skeleton

> Rig [NAME] for Unity Humanoid. Use a standard humanoid skeleton with three spine bones, neck, head, clavicles, twist bones in upper arms and forearms, all finger bones, and toes. Add extra chains for [EXTRA BONES]. Limit each vertex to four bone influences and normalize the weights.
>
> Test these poses and show me each one: closed fists in a guard, straight punch, high kick, deep squat, arms overhead, and full torso twist. Fix any collapsing elbows, pinched shoulders, or clothing going through the body. Add face shapes for blink, angry, hurt, shout and smile. Export FBX with a clean A-pose.

Extra bones: KAIRO hood and trouser straps. VEXA ponytail with eight bones, two ribbons. BRAM beard. SOLA jacket hem and collar. NYX cape with four chains, hood. ORIN belt tails, jacket hem.

## 9. Step five: fighting styles and moves

Each fighter has a real martial arts base. That is what makes them feel different while the numbers keep them fair.

| Fighter | Base style | Fighting stance |
|---|---|---|
| **KAIRO** | Kickboxing | Left foot forward, knees soft, fists at cheek height, elbows in, chin down. Light bounce on the front foot |
| **VEXA** | Taekwondo with capoeira | Side-on, weight on the back leg, front heel up. Lead hand low, rear hand at the chin. Constant sway |
| **BRAM** | Wrestling with sumo | Wide and low, hips back, back flat. Hands open in front of the chest, ready to grab. Slow heavy breathing |
| **SOLA** | Boxing with Muay Thai | Right foot forward, narrow and upright, on her toes. Hands high and moving. Quick small steps |
| **NYX** | Ninjutsu with aikido | Low cat stance, almost all weight on the back leg. Lead palm open and forward, rear hand hidden by the cape. Nearly still |
| **ORIN** | Full-contact karate | Long front stance, back straight, hips square. Lead fist out, rear fist at the ribs. Calm, slow breathing |

**Stance prompt**

> Create a looping fighting idle for [NAME], in place, 60 frames per second, two seconds, with matching first and last frames. Style: [BASE STYLE]. Pose: [STANCE]. Clear line of action and readable silhouette from the side. Hands form tight, natural fists or the open-hand shape described, thumbs outside the fingers, wrists straight. Feet stay planted with no sliding. Add breathing in the chest and shoulders and a slight weight shift. Eyes stay on the opponent.

**Move prompt**

> Animate [MOVE NAME] for [NAME], in place, 60 frames per second. Start and end in the fighting idle. Style: [BASE STYLE].
>
> Timing: wind-up [A] frames, hit [B] frames, recovery [C] frames.
> Action: [WHAT HAPPENS].
>
> Anticipation: load the weight and turn the hips away first. Contact: hips and shoulders drive the strike, the limb reaches full extension on the first hit frame, and the pose is held for the hit frames. Follow-through: hair and clothing arrive late and overlap. Recovery: return to guard with balance. The other hand protects the face. The support foot pivots on kicks. No floating, no foot sliding, no locked joints, no body parts passing through each other.
>
> Show me the wind-up, contact and recovery poses as pictures before finishing the in-between frames.

Fill in A, B and C from the move tables in the game design document.

**Main specials, ready to paste as the action**

- **Pulse Shot (KAIRO):** he pulls both palms to his right hip, a teal orb forms between the gauntlets, then he steps through and thrusts both palms forward. The recoil slides his shoulders back.
- **Crescent Wheel (VEXA):** she turns her back, spots the target over her shoulder, and whips a rising hook kick at head height, then a second turning kick from the same spin. The ponytail draws a full circle.
- **Quarry Slam (BRAM):** he drops his hips, wraps both arms around the opponent's waist, lifts from the legs, turns, and drives them down. His knees bend deeply on impact.
- **Sunburst Rush (SOLA):** she dashes in low, then throws jab, cross, body hook, elbow and a rising knee without stopping. Her head moves off the center line on every strike.
- **Shadow-Step (NYX):** she sinks and her outline turns to smoke. She reappears behind the opponent already mid-turn and strikes once with a straight palm.
- **Long Gale (ORIN):** he steps across, lifts the knee high, turns his hips fully over, and snaps a spinning side kick to full stretch. He holds the end pose for a moment.

**Shared moves every fighter still needs in their own style:** walk forward, walk back, dash, jump, land, block, blocked hit, light hit, heavy hit, thrown, knocked down, get up, intro, win.

## 10. Arenas

**What they look like:** each arena is a small, detailed model set about as wide as a dinner tray. It rises from your counter with the fighters standing on it.

> Create a highly detailed miniature arena diorama for a tabletop AR fighting game. Rectangular platform, 1.0 by 0.6 units, with a flat clear fighting lane down the middle that is at least 60 percent of the depth. Scenery sits only at the back and the two ends, so the view from the front is never blocked. It must look good from every side, including behind. The base has a finished edge like a museum model.
>
> Setting: [ARENA LINE].
>
> Stylized realism, PBR materials, worn edges, dirt in the corners, small story details, strong silhouette, two or three main colors. Modular parts with shared textures, 30,000 triangles in total for phone and 20,000 for headset. Name every breakable or moving part separately. The fighting floor is calm and darker than the fighters so they stand out. No text, no logos, no people.

- **Skyline Relay (KAIRO):** city rooftop at night, wet concrete with puddles, antenna towers with teal lights, air vents, cables, and small lit windows dropping below the platform edge.
- **Crimson Stage (VEXA):** old theater stage, heavy red velvet curtains, brass footlights, gold trim, polished black floor with soft reflections.
- **The Foundry (BRAM):** iron fighting ring around a working forge, channels of glowing orange metal sunk into the base, hanging chains, anvils, soot and sparks.
- **Sunrise Court (SOLA):** painted street court on a desert cliff, faded yellow lines, bent chain-link fence, low golden sun, dust in the air, dry grass.
- **Moonwell Ruins (NYX):** broken stone pillars around a deep round well that glows violet, moss, old lanterns, thick fog spilling over the edge.
- **Windwater Dojo (ORIN):** raised wooden platform in a bamboo garden, a clear stream crossing the base and falling off one side, paper lanterns, stones, drifting leaves.

## 11. Effects, in Unity

> Create the [EFFECT NAME] effect in Unity URP for mobile AR, using the particle system and simple shaders. Color [COLOR]. Build it in layers: a one-frame bright flash at contact, a fast expanding ring, 12 to 20 directional sparks, a short trail that follows the limb, and a soft fade of smoke or dust. Peak brightness on the first frame, finished within 0.4 seconds. It must read clearly on a bright kitchen counter, so give it a solid shape and a dark edge, not glow alone. Reuse particles, one shared texture sheet, no more than 60 particles at once.

| Fighter | Color | Effect style |
|---|---|---|
| KAIRO | Teal | Electric arcs, hexagon sparks |
| VEXA | Crimson | Ribbon trails, thin slashes |
| BRAM | Orange and stone grey | Rock chips, dust rings, floor cracks |
| SOLA | Gold | Sunbursts, afterimages, streaks |
| NYX | Violet and black | Smoke, broken outlines |
| ORIN | Green and white | Wind curves, leaves |

## 12. Knockout ragdoll, in Unity

> Add an active ragdoll knockout to the fighter prefab. Use rigidbodies, capsule and box colliders, and joints on pelvis, chest, head, upper arms, forearms, thighs, shins and feet. Give joints realistic limits so elbows and knees never bend backward. Set body mass by part, heaviest at the pelvis and chest. Scale gravity, forces and collider sizes with the arena so it behaves the same at any size.
>
> On the final hit: play the heavy-hit animation for 6 frames, copy each bone's current speed into the ragdoll, then add force at the exact contact point in the direction of the strike. Keep 30 percent muscle strength at first and fade it to zero over 0.6 seconds, so the body reacts before going limp. Slow time to 25 percent for 1.5 real seconds. The body lands on the arena, can break props, and may slide off the edge. Hair, cape and belt keep moving. Stop all movement within 3 seconds.
>
> Use ragdoll only for knockouts. Normal knockdowns stay animated so the fight remains fair. No blood or gore.

BRAM falls slowly and shakes the arena. SOLA and VEXA tumble further. NYX's cape settles last.

## 13. Test picture

> Render [NAME] in Blender Cycles as a character showcase. 85 mm lens, camera at chest height, fighting stance. Three-point lighting: large soft key light from the front left, weak fill, strong [COLOR] rim light from behind. Dark neutral background, soft contact shadow, AgX color. 1920 by 1080, 256 samples with denoising. Then render a 120-frame turntable and close-ups of the face, hands and feet. Use only the finished game model, not the detailed version.

## 14. Approve or send back

Every answer must be yes:

- Would you know the fighter from the outline alone?
- Do the face, hair and outfit match the sheet from all sides?
- Are there five clean fingers and a proper fist?
- Do elbows, shoulders and knees bend without collapsing?
- Do the feet stay planted?
- Does each hit look powerful with the sound off?
- Is it still clear at 15 cm tall on the real phone?

**When it is wrong, paste the matching fix**

- **Still blocky:** "This is built from primitives. Discard it. Start again from the image-to-3D model and keep one continuous surface."
- **Looks like plastic:** "Raise skin and cloth roughness, add roughness variation, stronger normal detail and light subsurface scattering on skin."
- **Bad hands:** "Rebuild only the hands. Five separate fingers, correct knuckles and thumb position. Leave everything else unchanged."
- **Weak punches:** "Start the motion from the back foot and hips. Bigger wind-up pose, faster strike, longer hold at contact."
- **Floating or sliding:** "Lock the planted foot to the floor for the whole contact and lower the hips. Show me the foot position on every frame."
- **Everyone moves the same:** "Redo this in [BASE STYLE] using this fighter's stance. Change the rhythm and weight, not only the arms."
