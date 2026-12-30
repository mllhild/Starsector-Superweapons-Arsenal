# December 2026 brainstorm prototypes

Fourteen weapons from mllhild's weapon brainstorm (Phase Shear Lance, Carrion Cascade, Flux Bleed Autocannon, Gravitic Anchor, Thermal Lance, Decoy Launcher, Ricochet gun and six Shrouded Dweller movement weapons). All of them are **playable prototypes**: weapon data, projectiles, in-game descriptions and effect scripts are in the mod, so they can be tried in a simulator battle. Every number is a first guess for testing, and every sprite and sound is borrowed from vanilla (each `.wpn` / `.proj` says what it borrows).

Where the brainstorm had a refined version (the recursive missile in sections 2 and 3), the prototype follows the refinement.

They follow the mod's [design rules](../content/superweapons/design-suggestions.md): OP is not the balance lever (small 4 to 5, medium 8 to 10, large 14 to 18), each weapon is better than vanilla at its job, and each has a downside you feel in combat, usually friendly fire, positioning or timing rather than a stat penalty.

## Summary

| Weapon | Id | Mount | OP | Tier | Hook | Main downside |
|---|---|---|---|---|---|---|
| Phase Shear Lance | `sw_phaseshear` | Large energy beam | 16 | Syndicate Refit | Hard flux plus bleed-through damage on raised shields | 1,400 flux/s, turns very slowly, 30% damage off shields and on stations |
| Carrion Cascade Torpedo | `sw_carrion` | Large missile | 18 | Secret Service Relic | Kills burst into a swarm sized by the wreck's max hull | Swarm hits anyone, only triggers on a kill, frag vs armor, 4 shots |
| Flux Bleed Autocannon | `sw_fluxbleed` | Medium ballistic | 8 | Restricted | Shield hits lock soft flux as hard flux | Low damage, high flux per damage |
| Gravitic Anchor Projector | `sw_anchor` | Medium energy | 8 | Restricted | Field: -70% acceleration, +20% kinetic/HE damage taken | Slow bolt, 3 charges, anchors your ships too |
| Thermal Lance / Thermal Lance Array | `sw_thermallance_s` / `_m` | Small / medium energy beam | 5 / 9 | Restricted | Heat stacks raise shield damage taken and weapon flux cost | 350 / 450 range, hot |
| Mirror-Image Decoy Launcher | `sw_decoy` | Small missile | 4 | Restricted | Decoy pulls enemy missiles and PD, looks like your ship | No damage, 2 decoys |
| Rebound Driver | `sw_rebound` | Medium ballistic | 9 | Restricted | Slugs ricochet off shields up to 3 times | Ricochets hit allies; weaker per hit |
| Abyssal Tether | `sw_tether` | Medium energy beam | 10 | Syndicate Refit | Pull and slow a ship toward you | You get pulled too; light ships get dragged |
| Convulsive Pulse Cannon | `sw_convulsive` | Medium ballistic | 8 | Syndicate Refit | Throws the target along the shot | 6 s refire, can throw enemies into you |
| Rift Wake Projector | `sw_riftwake` | Small energy | 5 | Restricted | Bolt leaves a slowing trail | Almost no damage, slows allies |
| Hungering Anchor | `sw_hungeringanchor` | Large missile | 14 | Syndicate Refit | Rift that pulls everything in and feeds you | Pulls your ships in too, slow and shootable |
| Phase-Shear Dash Cannon | `sw_dashcannon` | Medium energy | 10 | Syndicate Refit | Forced lunge along the target's facing, hits phased ships | 1 s charge, 7 s refire, lunge can help the enemy |
| Abyssal Current Projector | `sw_current` | Large energy beam | 14 | Syndicate Refit | Cone that holds ships at a set distance | Low DPS, high flux, moves allies, weak on capitals |

All are in the mod's salvage tiers like the others (drop rarity, `sw_techmining` tag for Restricted and Secret Service Relic) and on the Prism Freeport blacklist.

## Skipped or overlapping ideas

- **Singularity Seed (skipped).** A slow shot that becomes a pulling, damaging singularity is what the GR-890 Black Hole Generator already does, and the Hungering Anchor covers the smaller "pull everything into a clump" version. Not built.
- **Abyssal Tether** overlaps the unbuilt draft **D3 Convulsive Harpoon** ([threat-and-dweller-superweapons.md](threat-and-dweller-superweapons.md)). The Tether is the continuous version (hold, pull, slow); the Harpoon is a one-shot yank. If both feel too similar in testing, keep one.
- **Convulsive Pulse** and **Phase-Shear Dash Cannon** both shove the target. They are kept apart on purpose: the Pulse throws along your shot (you choose the direction), the Dash Cannon makes the target lunge along its own facing (the target's heading chooses). Both overlap the unbuilt draft **T3 XD-4 Displacement Driver**, which teleports instead.
- **Mirror-Image Decoy** overlaps the unbuilt draft **D4 Abyssal Lure** (missile and fighter bait that explodes). The Decoy is the pure defensive version with no damage.
- **Gravitic Anchor** and **Rift Wake** are cousins of the Mire Field Missile. The Anchor adds the kinetic/HE vulnerability and hits one spot; the Wake is a line instead of a circle.

## How each one works

Common: "friend or foe" means it. Every movement effect scales with mass, so fighters and frigates are thrown around and capitals barely move. Stations and modules are never moved.

### Phase Shear Lance

Against a raised shield the beam's shield damage counts as hard flux, and 40% of its listed damage per second also bleeds through as energy damage to the armor and hull behind the shield (applied every 0.5 s, so armor still reduces it). Against armor, hull, unshielded ships and stations the beam deals only 30% damage. Script: `PhaseShearBeamEffect`.

**Stats:** 900 range, 700 energy DPS, 1,400 flux/s, turn rate 5, 16 OP.

**Tooltip:** Against a raised shield the beam deals hard flux, and 40% of its damage per second also bleeds through the shield as energy damage to armor and hull. Against armor, hull, unshielded ships and stations it deals only 30% of its damage. Armor still reduces the bleed-through, so it hurts lightly armored shield tanks most.

> **In-game description**
>
> A lance built around a phase coil that was never meant to be pointed at anyone. Where the beam meets a shield, part of it slips sideways through phase space and arrives on the far side, still hot, still burning, and entirely unconcerned with the shield's opinion. The rest of the beam stays in realspace and turns the shield's own field against it, loading the emitters with flux they cannot bleed off. Against bare plating the phase coil loses its grip and the lance becomes an expensive, slow-turning laser.
>
> *Tri-Tachyon field memo: "Point it at the bubble, not the ship. The bubble is the ship's problem. The ship is yours."*

### Carrion Cascade Torpedo (Threadspawner)

Follows the refined brainstorm. A guided torpedo with 2,500 fragmentation damage. If a torpedo hit destroys a ship (the ship dies within 0.35 s of the hit), the wreck pulses for 1.5 s and then ruptures, launching one swarm missile per 1,500 of the ship's **maximum hull** (minimum 3, maximum 12). The swarm erupts evenly in all directions; each missile hunts the nearest ship within 50 degrees of its launch direction (falling back to the nearest ship anywhere), friend or foe, and turns three times faster for its first 1.5 s so the swarm fans out. Swarm missiles deal 300 fragmentation and can hit your own ships. A kill by a swarm missile ruptures once more with half as many missiles; that second swarm does not rupture again. Fighters and stations don't rupture. Scripts: `CarrionOnHit`, `SW_CarrionCascade`, `SW_CarrionSpawnAI`; the swarm is the hidden weapon `sw_carrion_spawn`.

**Stats:** 2,000 range, 2,500 fragmentation, 4 torpedoes (no regeneration), 6 s refire, speed 350, 18 OP. Swarm: 300 fragmentation, speed 550, 5 s flight.

**Tooltip:** If a torpedo hit destroys a ship, the wreck ruptures after 1.5 seconds and launches one swarm missile per 1,500 of that ship's maximum hull (at least 3, at most 12), each dealing 300 fragmentation damage. Swarm missiles erupt in every direction and each hunts the nearest ship roughly ahead of it, friend or foe. A kill by a swarm missile ruptures once more, with half as many.

> **In-game description**
>
> Recovered from a Threat fabrication hull, the Carrion Cascade is less a torpedo than a seed. Its fragmentation warhead is ordinary enough. What it leaves inside a dead ship is not: a tangle of thread-like fabricators that strip the wreck for feedstock and, a moment later, burst out of it as a swarm of hunter-killers. The swarm does not distinguish between sides. It distinguishes only between near and far, and it is always closer to someone.
>
> *Hegemony incident report: "Kill confirmed. Second kill confirmed. Third kill was the escort. Ours."*

### Flux Bleed Autocannon

Each shell that hits a shield converts up to 60 of the target's soft flux into hard flux. Nothing extra on armor or hull, and nothing on a ship that is overloaded or venting. Script: `FluxBleedOnHit`.

**Stats:** 700 range, 35 kinetic per shell, about 6 shells per second, 45 flux per shell, 8 OP.

**Tooltip:** Every shell that hits a shield turns up to 60 of the target's soft flux into hard flux, which can't be dissipated while the shield is up.

> **In-game description**
>
> An autocannon whose shells carry a crude induction lattice. On contact with a shield the lattice locks part of the field's soft flux in place, so the emitters cannot shed it while the shield stays up. The shells themselves are light and the gun runs hot for what it hits, but a target under sustained fire finds its flux climbing far faster than its shield should allow.
>
> *Gunnery sergeant, ISS Small Mercies: "It doesn't kill them. It makes everything else kill them."*

### Gravitic Anchor Projector

A slow bolt that opens a 300-unit field for 6 s where it hits, or where it runs out of range. Every ship and fighter inside, friend or foe: acceleration and deceleration -70%, turning -60%, top speed -20%, and +20% kinetic and high explosive damage taken. Scripts: `AnchorOnFire`, `SW_AnchorField`.

**Stats:** 900 range, 150 energy, 3 charges (1 per 12 s), 2 s refire, 250 flux, speed 450, 8 OP.

**Tooltip:** Opens a 300-unit gravitic anchor where the bolt hits, or where it runs out of range. The anchor lasts 6 seconds. Every ship and fighter inside, friend or foe, has -70% acceleration, -60% turn rate and -20% top speed, and takes 20% more kinetic and high explosive damage. One charge regenerates every 12 seconds.

> **In-game description**
>
> The Gravitic Anchor fires a slow, dense bolt of compressed graviton field that unpacks on impact into a short-lived well. Ships caught in it find their drives fighting the local geometry: they turn like barges, accelerate like stations, and present a steadier target to every kinetic and high explosive gun in range. The well does not care whose ship it holds.
>
> *Fleet doctrine note: "Anchor first. Then everything with a barrel."*

### Thermal Lance (small) and Thermal Lance Array (medium)

Short-range beams that build heat on the ship they touch: 3 stacks per second (small) or 6 (medium), up to 20, shared between all thermal beams on that ship. Each stack: +1.5% shield damage taken and +1.5% flux cost for all of the ship's weapons (so +30% each at 20 stacks). Heat fades at 3 stacks per second once no thermal beam has touched the ship for 1.5 s. The hot ship glows orange; the player sees a status line. Scripts: `ThermalLanceBeamEffect`, `SW_HeatManager`.

**Stats:** small 350 range, 250 DPS, 300 flux/s, 5 OP. Medium 450 range, 500 DPS, 600 flux/s, 9 OP.

**Tooltip:** Builds heat on the ship it touches: 3 (medium: 6) stacks per second, up to 20. Each stack adds 1.5% shield damage taken and 1.5% flux cost to all of that ship's weapons. Heat fades by 3 stacks per second once no thermal beam has touched the ship for 1.5 seconds. Small and medium Thermal Lances heat the same ship together.

> **In-game description (small)**
>
> A short focal-length lance that pours heat into a hull faster than its radiators can shed it. A ship under the beam runs hot: its shield emitters lose efficiency and its weapons cost more flux to fire. The lance itself runs hot too, and its reach is pitiful. It is a weapon for captains who intend to be very close.
>
> *Safety placard, Thermal Lance mount: "Do not fire at targets you cannot see the windows of. You will not hit them."*

> **In-game description (medium)**
>
> A paired array of short focal-length lances. Its reach is still poor, but at knife-fighting range it cooks shield emitters and weapon capacitors alike, and every thermal lance on the same target adds to the heat.

### Mirror-Image Decoy Launcher

The decoy flies straight for 1.2 s, then matches your ship's velocity and facing, so it keeps formation beside you. It is drawn as a faint, flickering copy of your hull. Every enemy guided missile that comes within 1,200 units rolls once: 60% chance to retarget onto the decoy. The decoy has 800 hit points, so point defense spends time on it. No damage. Scripts: `DecoyOnFire`, `SW_DecoyPlugin`.

**Stats:** 2 decoys (1 per 40 s), 5 s refire, 10 s life, 4 OP.

**Tooltip:** Launches a decoy that flies ahead, then keeps pace with your ship, looking like a faint copy of it. Every enemy guided missile that comes within 1,200 units of it has a 60% chance to switch its target to the decoy. The decoy has 800 hit points, draws point defense fire, and does no damage. It lasts 10 seconds. One decoy regenerates every 40 seconds.

> **In-game description**
>
> The decoy carries a sensor emitter tuned to the launching ship's own signature, and a holographic shell that paints a faint copy of the hull around it. Missile seekers, which are not paid to think, frequently believe it. Point defense, which is not paid to think either, shoots at it. It does no damage. It is not supposed to.
>
> *Missile technician's notes: "Load two. The first one is for their missiles. The second one is for when they figure out the first one."*

Not done: drawing enemy ship autofire (non-PD guns) onto the decoy. The API can't redirect another ship's weapon targeting cleanly; that would need the decoy to be a real drone ship.

### Rebound Driver

"True ricochet" from the brainstorm. A slug that hits a shield bounces off at the mirror angle (reflected about the shield's surface normal) with 70% of its damage, up to 3 times. If any ship, friend or foe, lies within 20 degrees of the new heading (and within 900 units) the bounce bends straight at it, so in a crowd one slug often finds a second and third target. Armor and hull hits end the slug normally. Script: `ReboundOnHit`.

**Stats:** 800 range, 180 kinetic, 0.6 s refire, 180 flux, speed 1,000, 9 OP. A bounced slug gets a fresh range.

**Tooltip:** Slugs that hit a shield ricochet off it at the mirror angle instead of being destroyed, up to 3 times, keeping 70% of their damage each time. A ricochet bends toward any ship within 20 degrees of its new heading, friend or foe.

> **In-game description**
>
> The Rebound Driver fires a dense, spin-stabilised slug with a deformable cap. Against armor it behaves like any other mass driver round. Against a shield the cap flattens, the slug skips off the field like a stone off water, and keeps going. Where it goes next is a matter of angles, and gunners who understand angles can make one round do the work of three. Gunners who don't sometimes hit their own escorts.
>
> *Fleet range officer: "Aim at the shield you can see. Hit the shield you can't."*

### Abyssal Tether

While the beam holds a ship (any side), the target is pulled toward you at 60,000 / its mass units/s² (capped at 300) and its top speed and turning are cut by 40%. You are pulled toward it with 35% of the force. A frigate tethering a capital mostly drags itself in, which is a gap closer. The beam breaks like any beam (overload, vent, phase, range). Script: `TetherBeamEffect`; the slow uses the new `SW_Refresh` helper so it ends cleanly when the beam stops.

**Stats:** 800 range, 100 energy DPS, 350 flux/s, 10 OP.

**Tooltip:** While the beam holds a ship, friend or foe, it pulls that ship toward you and cuts its top speed and turn rate by 40%. You are pulled toward it with 35% of the force, so a light ship tethering a heavy one is dragged in instead. Heavier ships resist the pull. Stations and modules are slowed but never moved.

> **In-game description**
>
> Recovered tissue from a Shrouded Tendril, held in a containment lattice and fed just enough flux to keep it hungry. When it touches a hull it holds on and pulls, and whatever it holds slows down to be pulled. The tendril does not distinguish between the ship it is attached to and the ship it is attached from, so the lighter of the two moves.
>
> *Deck officer, ISS Long Patience: "We tethered a Dominator. The Dominator did not move. We did."*

### Convulsive Pulse Cannon

The hit ship (any side) is thrown along the line of the shot: +500 speed for a frigate, 350 destroyer, 220 cruiser, 120 capital, 600 fighter, half on shields. For 1 s it can't accelerate, brake or strafe. Script: `ConvulsiveOnHit`. This is the "aimed" version from the brainstorm; a scatter version could come later.

**Stats:** 900 range, 200 kinetic, 6 s refire, 300 flux, speed 600, 8 OP.

**Tooltip:** Throws the ship it hits along the line of the shot: 500 speed to a frigate, 350 to a destroyer, 220 to a cruiser, 120 to a capital, half on shields. For 1 second the ship can't use its engines to stop. Works on allies too; no effect on stations.

> **In-game description**
>
> When a Shrouded Tendril lunges, space around it convulses. The Convulsive Pulse packs a fraction of that convulsion into a shell. The damage is incidental. The ship that takes the hit is thrown, hard, along the line of the shot, and its engines seize for a moment before they can fight the motion. Into a friend's broadside, out of a formation, or past the point where it could do anything useful.
>
> *Gunnery manual, unofficial annotation: "Check what is behind the target. Then check again."*

### Rift Wake Projector

A fast bolt that drops a 100-unit wake node every 70 units of its path. Nodes last 6 s. Any ship or fighter in a node, friend or foe: top speed -50%, acceleration and deceleration -70%. Overlapping wakes don't stack. Scripts: `RiftWakeOnFire`, `SW_RiftWakeManager`.

**Stats:** 900 range, 30 energy, 2.5 s refire, 120 flux, 5 OP.

**Tooltip:** The bolt leaves a wake along its whole path that lasts 6 seconds. Every ship and fighter in the wake, friend or foe, has -50% top speed and -70% acceleration.

> **In-game description**
>
> A small bolt that drags a seam of abyssal space behind it as it flies. The seam lingers for a few seconds, and anything that passes through it finds its engines grasping at nothing. It does almost no damage. Laid across an enemy's approach, it does not need to.
>
> *Pirate captain's advice: "Draw a line. Make them cross it."*

### Hungering Anchor

A slow, tough missile that bursts at your aim point (cursor when you fly, ship target for the AI), on impact, or when shot down. The rift lasts 8 s and pulls every ship and fighter within 900 units toward its center (full strength near the center, 30% at the edge; 60,000 / mass, capped at 300). Ships within 300 units of the center take 150 energy and 75 EMP damage per second, ignoring shields, and your ship is repaired by 20% of the damage dealt to enemy ships (not fighters). Scripts: `HungeringAnchorOnFire`, `SW_HungeringAnchor`.

**Stats:** 1,800 range, 3 missiles (1 per 45 s), 5 s refire, speed 250, 1,500 missile HP, 14 OP.

**Tooltip:** Bursts into an abyssal rift at the point you aim at, on impact, or when shot down. For 8 seconds it pulls every ship and fighter within 900 units toward its center, friend or foe. Light ships are pulled hardest. Ships within 300 units of the center take 150 energy and 75 EMP damage per second, ignoring shields. Your ship is repaired by 20% of the damage dealt to enemy ships. One missile regenerates every 45 seconds.

> **In-game description**
>
> A slow, heavy missile that carries a cultured rift in a containment shell. When the shell fails, the rift opens and begins to feed. Everything nearby is drawn toward it, friend and foe and fighter alike, and anything that drifts close enough to the center is eaten a little at a time. Some of what it eats finds its way back to the launching ship. Nobody has asked the rift where the rest goes.
>
> *Survivor's account: "We were half a grid away. Then we weren't."*

### Phase-Shear Dash Cannon

A charged bolt (1 s charge). The hit ship lunges along **its own facing**: +450 speed for a frigate, 350 destroyer, 250 cruiser, 150 capital, 500 fighter, and it can't steer or throttle for 1 s. A ship flying at you lunges into you; a ship turning away lunges away. Each hit has a 25% chance to jam a phase cloak for 3 s. The bolt also hits phased enemy ships (normal shots pass through them): they are pulled out of phase, take the damage, are always jammed, and get the lunge. Scripts: `DashCannonOnHit`, `DashCannonOnFire`.

**Stats:** 900 range, 500 energy, 7 s refire, 600 flux, speed 1,100, 10 OP.

**Tooltip:** The ship it hits lunges uncontrollably along its own facing, from 450 speed for a frigate to 150 for a capital, and can't steer or throttle for 1 second. Each hit has a 25% chance to jam a phase cloak for 3 seconds. The bolt also hits phased ships, which are knocked out of phase and always jammed.

> **In-game description**
>
> The Dash Cannon fires a bolt charged with sheared phase energy. A ship that takes the hit has its drive field yanked forward in a single uncontrolled lunge, wherever the ship happens to be pointing, and its helm locks until the field settles. The bolt also refuses to pass through phased ships, which is to say that it finds them in phase space and drags them back out.
>
> *Tri-Tachyon phase pilot: "It doesn't matter where you go. It matters where you were facing."*

### Abyssal Current Projector

The brainstorm asked for push or pull, "selectable or dual-mode". A weapon can't have a mode switch, so the prototype does both at once: while the beam fires, every ship and fighter in a 50-degree cone along it (out to its range), friend or foe, is moved toward a hold point 55% of the way out. Beyond it they're pulled in; inside it they're pushed out. Close swarmers are kept off, far kiters are fed into your guns. Force is 80,000 / mass, capped at 500, and grows with distance from the hold point. Script: `CurrentEveryFrame`.

**Stats:** 700 range, 150 energy DPS, 700 flux/s, 14 OP.

**Tooltip:** While firing, every ship and fighter in a 50-degree cone along the beam, friend or foe, is moved toward a point 55% of the way out: pulled in from beyond it, pushed out from inside it. Fighters and frigates are flung; capitals barely drift. Stations and modules are not moved.

> **In-game description**
>
> A wide projector that sets up a standing current in local space, flowing toward a point partway along its beam. Ships beyond that point are drawn in; ships inside it are thrown back out. Small craft are tossed about like leaves. Capitals barely notice, which is the only reason anyone was willing to test it near one.
>
> *Abyssal survey log: "We followed the current. It followed us back."*

## What to check in game

- **All of it is untested in game.** The Java compiles against the 0.98.5a API with LazyLib, MagicLib and GraphicsLib; nothing has run yet.
- **Thrown ships (Convulsive, Dash Cannon, Tether, Current, Hungering Anchor):** how quickly the game bleeds off speed above a ship's top speed decides how far a throw really goes. Tune the speeds and forces after a first try.
- **Carrion Cascade:** whether the swarm missiles collide with your own ships (they use `MISSILE_FF`), whether the custom steering is smooth, and whether 12 missiles off a capital is too much or too little.
- **Rebound Driver:** whether a bounced slug can catch the same shield again on very large ships.
- **Phase Shear Lance:** whether 40% bleed-through feels strong enough through armor at 0.5 s ticks.
- **AI use:** the Decoy, Anchor and Current will be used crudely by the AI.
- **Own art and sounds** later.
