# AI team brief: make the best version of Fists of Rage

For Codex, OpenCode, Claude Code and any other AI tool that opens this repo. Written 2026-12-31.

**Your first job is to research and advise, not to build.** Read the design, look for better free tools and repos, and save your suggestions here. Torrey picks the plan before anyone builds.

## 1. The game in one minute

Two fighters about 15 cm tall battle on a small arena that sits on your real counter. You see it through a Galaxy Z Fold7 or a Quest 3. The arena stays locked in place while you walk around it, and you can resize it mid-fight.

There are six original fighters. Each has a real fighting style, nine moves, one passive ability and an arena.

| Fighter | Fighting style | Main special | Arena |
|---|---|---|---|
| KAIRO | Kickboxing | Pulse Shot | Skyline Relay, a night rooftop |
| VEXA | Taekwondo and capoeira | Crescent Wheel | Crimson Stage, an old theater |
| BRAM | Wrestling and sumo | Quarry Slam | The Foundry, a working forge |
| SOLA | Boxing and Muay Thai | Sunburst Rush | Sunrise Court, a desert court |
| NYX | Ninjutsu and aikido | Shadow-Step | Moonwell Ruins, a glowing well |
| ORIN | Full-contact karate | Long Gale | Windwater Dojo, a bamboo garden |

## 2. Read in this order

1. `docs/GAME_DESIGN.md`: how it looks, plays and works in AR
2. `design/fighters.json`: every damage, speed and reach number
3. `docs/ART_PROMPTS.md`: correct terms and ready-made prompts
4. `docs/REBUILD_BRIEF.md`: what exists, what is missing, what was wrong before
5. `docs/GRAPHICS_UPGRADE.md`: advanced graphics terms, prompts and the finished standard
6. `docs/CHARACTER_BUILD_SPEC.md`: exact mesh, skin, skeleton and move settings

## 3. Already decided

- Unity with URP and AR Foundation, one project for both devices
- Clean rebuild. The Java app in `android-app/` is reference only
- Image-to-3D for the bodies. Never build people from cylinders, spheres and boxes
- Ragdoll for knockouts only
- Free tools first. Ask Torrey before anything that costs money or credits

You may argue against a decision, but only with evidence from a test or an official page.

## 4. Quality standard

The character art is the target. The live game will sit a step below it, and that step should be small.

| Area | Must have | Send back if |
|---|---|---|
| Body | One continuous sculpted surface, clear outline | Any limb looks like a tube |
| Face | Matches the sheet, clear eyes, blinks and reacts | Blank, melted or doll-like |
| Hands | Five fingers, proper fist | Mittens or fused fingers |
| Surfaces | Color, roughness, normal and metallic maps | Everything shines like plastic |
| Hair and cloth | Hair cards, moving cape, ribbons and belts | Solid lumps |
| Animation | Hips drive hits, feet stay planted, own style | Floating, sliding, or all six move alike |
| Impact | Freeze on hit, sparks, reaction, sound | Hits pass through with no weight |
| AR | Locked arena, real shadow on the counter | Slides or floats |
| Speed | 60 on Fold7, 72 on Quest 3 | Drops during specials |

Starting limits: 25,000 triangles per fighter on phone, 15,000 on Quest. Textures 2048 on phone, 1024 on Quest.

## 5. Pictures to make before building

Concept pictures set the look. Label every one "concept". Never present one as gameplay.

| # | Picture | Purpose |
|---|---|---|
| 1 | KAIRO against VEXA on a real kitchen counter | Overall look |
| 2 | The same fight seen on an open Fold7 held in two hands | Screen layout and scale |
| 3 | The same fight in a living room, as seen in Quest 3 | Headset look |
| 4-9 | Each arena alone, front and back | Arena models |
| 10-15 | Each fighter in their fighting stance | Pose and attitude |
| 16-21 | Each fighter's main special at the moment of contact | Effects |
| 22 | BRAM turnaround sheet | His art is missing |
| 23 | A knockout tumbling off the counter edge | Ragdoll look |

Do number 1 first and get Torrey's approval. The rest must match it.

## 6. Free tools to check

These are leads, checked on the web only. Nobody has run them for this project. Confirm the license, cost and hardware needs on the official page before you recommend one.

TORO, the build PC, has an RTX 5070 Ti with 16 GB of video memory.

| Job | Lead | What we know | Open question |
|---|---|---|---|
| Picture to 3D | [TRELLIS.2](https://github.com/microsoft/TRELLIS.2) | MIT license. Makes PBR models from one picture. Its README asks for 24 GB of video memory and Linux | Does a reduced version run well on 16 GB? Is the free online demo good enough? |
| Picture to 3D | [Hunyuan3D 2.1](https://github.com/Tencent-Hunyuan/Hunyuan3D-2.1) | Shape needs about 10 GB, textures about 21 GB. Has a low-memory mode | Custom license with country limits. Is it OK for a released game? |
| Picture to 3D | Meshy | Multi-view and A-pose tools. Few free tries | Who may use models made on the free plan? |
| Clean-up, rig, test pictures | Blender with its official MCP server | Free. The official server needs Blender 5.1 or newer | Which harness controls it best? |
| Starter moves | [Universal Animation Library 1 and 2](https://quaternius.com) | CC0, with combat clips and combos | Which clips suit each fighter? |
| Starter moves and rigging | Mixamo | Free with an Adobe ID. Raw files may not be shared, so never commit them here | Which clips are close enough to edit? |
| Knockout ragdoll | [PhysAnim](https://github.com/lenoctambule/PhysAnim-Unity), [Active Ragdoll Character](https://github.com/matieme/Active-Ragdoll-Character) | Unity projects. The second is MIT | Do they work in current Unity, on a phone, and at small scale? |
| AR base | Unity's AR Foundation samples | Official examples for placing and anchoring | Which samples cover both devices? |
| Engine | Unity Personal | Free under $200,000 a year in revenue and funding | None |

Also look for: hand and fist pose sets, cloth and hair movement that runs on a phone, hit-effect libraries for URP, free sound effects, and open fighting-game code that handles inputs and hit timing well.

## 7. Who looks at what

| Harness | Focus | Save to |
|---|---|---|
| Codex | Unity setup, AR lock, fight code, build plan | `docs/suggestions/codex.md` |
| OpenCode | Free tools and repos from section 6, tested where possible | `docs/suggestions/opencode.md` |
| Claude Code | Review the others, find conflicts, write the final pick | `docs/suggestions/claude-code.md` |
| Any other | Pictures, art direction, second opinions | `docs/suggestions/<name>.md` |

Write only in your own file. Use `docs/suggestions/TEMPLATE.md`.

## 8. Rules

- Everything in the game is original. Study other fighting games for ideas about feel, never for characters, moves, art or sound.
- Record the license of every tool, model and clip. If it is unclear, say so and do not use it.
- Never commit signing keys, passwords, or files whose license forbids sharing.
- This repo is public. Do not add character art or 3D models until Torrey decides whether to make it private.
- Say what you tested and what you only read. A test means you ran it and saw the result.
- Do not install large tools, spend credits or start building without Torrey's yes.
- TORO can freeze under heavy load. Run one large AI model at a time, and save work first.

## 9. Prompt for Codex

> Pull this repo. Read AGENTS.md and docs/AI_TEAM_BRIEF.md, then the six files it lists. Do not build anything yet. Research better free tools and open repos for each job in section 6, checking licenses and whether they run on an RTX 5070 Ti with 16 GB. Write your findings in docs/suggestions/codex.md using the template. End with your top pick for each job, the first three build steps, and anything in the design you think is wrong. Then show me a short plain-English summary and wait for my yes.
