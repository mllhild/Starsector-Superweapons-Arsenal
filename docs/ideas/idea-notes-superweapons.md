# Idea-note superweapons (drafts, implemented)

Drafts for the twelve one-line ideas in this folder's `.txt` files, worked out into fifteen weapons (one idea became three sizes, one became two launchers). All of them are now in the mod as 3.1 content: weapon data, projectiles, in-game descriptions and effect scripts. Numbers are starting points for play-testing, not final values.

They follow the mod's [design rules](../content/superweapons/design-suggestions.md):

1. **OP is not the balance lever.** Large weapons sit at 16 to 22 OP, medium at 9 to 14, small at 6.
2. **Stronger than vanilla at their job, with a real downside** the player feels in combat (friendly fire, randomness, dead zones, self-damage, no shield damage, and so on).
3. **Made for the player.** Several effects (aim-point bursts, the ram, drop pods) only make full sense with a human at the controls. The AI can still use them; it just won't be clever about it.

Common behaviour: weapons that "burst at a point" use the **mouse cursor** when you fly the ship yourself, the ship's **current target** when the AI does, and otherwise burst on impact, when shot down, or when their fuel runs out. Every effect that says "friend or foe" really means it.

All art and sound is **borrowed** for now (vanilla launcher and missile sprites, mod or vanilla sounds); each `.wpn` and `.proj` file says what it borrows.

## Summary

| Idea note | Weapon(s) | Mount | OP | Tier | Hook | Main downside |
|---|---|---|---|---|---|---|
| Anti Ivictus Missile | Invictus Breaker Torpedo | Large missile | 22 | Mythic | Damage scales with the target's own armor and hull | Nothing vs shields, frigates or fighters; 4 shots |
| Anti fighter and missile missile | Static Wake Rocket Pod / Rack / Battery | Small / medium / large missile | 6 / 10 / 16 | Rare | Rocket zaps missiles and fighters it flies past | Unguided; barely scratches ships |
| Damage in a line on impact | Deep Bore Cannon | Large ballistic | 22 | Exceptional | Bores through the whole length of a ship | 5 s refire, 1,200 flux, weak vs small ships |
| Dash and Pass Ram | Transit Ram Drive | Medium energy | 14 | Exceptional | Dash forward, pass *through* the first ship you hit | You land wherever geometry says; 20% self-damage |
| Gun that fires Fighter or Frigate | Squadron Drop Pod, Frigate Drop Capsule | Medium / large missile | 12 / 22 | Ultra Rare / Mythic | Deploys a random wing or frigate at the aim point | Random roll, temporary, pod can be shot down |
| Longer range means more damage gun | Accretion Driver | Large ballistic | 18 | Ultra Rare | 25% damage at the muzzle, 200% at 2,000 units | Useless up close; kinetic |
| Missile explodes at end of journey | Long Fuse Siege Rocket | Large missile | 20 | Exceptional | 5,000 HE blast exactly at the aim distance | Dud on early contact; hits your own ships |
| Missile with cone like explosion | Fanblade Flak Missile | Medium missile | 9 | Rare | 700-unit cone of flak | Weak vs ships; hits your own fighters |
| Phase Exciter | Phase Exciter | Medium energy | 10 | Ultra Rare | Field that triples phase cooldown and raises phase cost | No damage; hits your phase ships too |
| Phase Mines | Phase Mine Layer | Medium missile | 10 | Exceptional | Mines that only exist for phased ships | Overloads your phase ships too |
| Phase Missile | Skipcharge Torpedo | Medium missile | 12 | Exceptional | 3,000 HE inside the hull if it rematerializes there | Often skips over small ships; 6 shots |
| Slow field | Mire Field Missile | Medium missile | 10 | Rare | Field halves speed and locks movement systems | Slows your ships too; no damage |

---
## Invictus Breaker Torpedo

*From `Anti Ivictus Missile.txt`.*

**How it plays.** A heavy, armored torpedo that flies fast and turns like a brick. It does nothing to shields, so you fire it at a capital whose shield is down, facing away, or overloaded. On armor it eats the plating around the impact and takes a slice of hull; once the armor is gone, the next one takes a much bigger slice. Because the damage is a share of the target's own hull and armor, it is a disaster for capitals (and especially for an Invictus, which gets double) and almost nothing against frigates.

**Compared to vanilla:** four Reapers do more raw damage, but armor eats most of it on a heavy capital. Four Breakers that land on armor strip it in one area and take 4 x 5% of a capital's hull; on bare hull each one takes 12%. Against an Onslaught that is 2,400 hull per hull hit; against an Invictus (40,000 hull, double multiplier) 9,600.

**Downsides:** no shield damage at all, 4 shots and no regeneration, very poor tracking (frigates and destroyers dodge it), useless against small ships.

**Small black holes:** every armor or hull impact leaves a two-second mini singularity that drags nearby fighters and missiles in. It doesn't hurt anything by itself, it just looks like the target is collapsing and pulls the screening fighters into your other guns.

**Stats:** Large Missile, **22 OP**, Mythic (drop rarity 0.3), range 2000, 4 ammo, no regeneration, refire 5 s, projectile speed 600, 1500 missile HP.

**Tooltip:** Does no damage to shields. On armor it strips up to 60% of the local armor and deals 5% of the target's maximum hull as damage. On bare hull it deals 12% of maximum hull. Scaled by hull size: 15% against frigates, 35% against destroyers, 70% against cruisers, full against capitals. Nothing against fighters. Double against an Invictus. Every impact on armor or hull leaves a small singularity that drags fighters and missiles in for 2 seconds.

> **In-game description**
>
> Commissioned during the suppression of a mutinous Domain battle group, the Invictus Breaker was designed to do one thing: kill an Invictus. Its warhead is a shaped gravitic collapse charge that reads the plating it strikes and turns that plating's own density against it, so the heavier the armor, the worse the result. Against a shield it finds nothing to read and does nothing at all. When the Invictus class left front-line service the Breaker was retired with it, on the grounds that nothing else in the fleet was big enough to be worth the paperwork. A few crates were never accounted for.
>
> *Procurement memo: "Field trials against frigates have been cancelled. The frigates kept dodging, and on the occasions they didn't, they were mildly inconvenienced."*

---

## Static Wake Rocket Pod / Rack / Battery

*From `Anti fighter and missle missile.txt`.*

**How it plays.** A straight-flying rocket that you fire *through* a missile swarm or fighter wing rather than at it. Every enemy missile and fighter that comes close to the rocket is zapped once: missiles take a little fragmentation damage and their engines die (they drift and stop guiding), fighters take an EMP arc and flame out. Enemy warships it passes get their targeting scrambled for 3 seconds (weapons turn at half speed, double recoil). Bigger mounts fire rockets with a wider wake: 130 / 200 / 300 units.

| | Pod (small) | Rack (medium) | Battery (large) |
|---|---|---|---|
| OP | 6 | 10 | 16 |
| Wake radius | 130 | 200 | 300 |
| Missile zap | 40 frag + flameout | 60 frag + flameout | 80 frag + flameout |
| Fighter zap | 40 frag, 150 EMP | 60 frag, 250 EMP | 80 frag, 350 EMP |
| Impact | 150 frag | 250 frag | 400 frag |
| Ammo | 6, +1 every 7 s | 12, +1 every 3 s | 20, +1 every 2 s |

**Compared to vanilla:** no vanilla missile shuts down missiles in flight. A well-aimed Battery rocket can kill a whole Salamander or Harpoon volley.

**Downsides:** unguided, so you have to lead the swarm; enemy-only effects but tiny damage against ships; the flameout on fighters is short.

### Static Wake Rocket Pod

**Stats:** Small Missile, **6 OP**, Rare (drop rarity 0.6), range 1600, 150 fragmentation per shot, 6 ammo, +1 every 7 s, refire 1 s, projectile speed 700, 100 missile HP.

**Tooltip:** Unguided. Every enemy missile and fighter that comes within 130 units of the rocket in flight is zapped once: missiles take 40 fragmentation damage and flame out, fighters take an EMP arc for 40 fragmentation and 150 EMP damage and flame out. Enemy ships it passes have scrambled targeting for 3 seconds: weapons turn 50% slower and recoil is doubled.

> **In-game description**
>
> A dumb rocket with a clever tail. The Static Wake carries no warhead worth mentioning and no guidance at all. Instead, a capacitor bank in its body bleeds a continuous discharge into the space around it. Anything with an engine or a seeker head that drifts into that wake gets its electronics scrambled, which for a missile means falling out of the sky and for a fighter means a long, quiet drift. Larger launchers fire larger rockets with wider wakes. Warships are big enough to shrug off the discharge, but their gunnery computers complain about it for some time afterwards.
>
> *Point defense officer's log: "Aim it where the swarm will be, not where it is. The rocket does not care about your feelings and neither does the swarm."*

### Static Wake Rocket Rack

**Stats:** Medium Missile, **10 OP**, Rare (drop rarity 0.6), range 1600, 250 fragmentation per shot, 12 ammo, +1 every 3 s, refire 0.6 s, projectile speed 700, 100 missile HP.

**Tooltip:** Unguided. Every enemy missile and fighter that comes within 200 units of the rocket in flight is zapped once: missiles take 60 fragmentation damage and flame out, fighters take an EMP arc for 60 fragmentation and 250 EMP damage and flame out. Enemy ships it passes have scrambled targeting for 3 seconds: weapons turn 50% slower and recoil is doubled.

### Static Wake Rocket Battery

**Stats:** Large Missile, **16 OP**, Rare (drop rarity 0.6), range 1600, 400 fragmentation per shot, 20 ammo, +1 every 2 s, refire 0.4 s, projectile speed 700, 100 missile HP.

**Tooltip:** Unguided. Every enemy missile and fighter that comes within 300 units of the rocket in flight is zapped once: missiles take 80 fragmentation damage and flame out, fighters take an EMP arc for 80 fragmentation and 350 EMP damage and flame out. Enemy ships it passes have scrambled targeting for 3 seconds: weapons turn 50% slower and recoil is doubled.

---

## Deep Bore Cannon

*From `Damage in a line on impact.txt`.*

**How it plays.** A slow-firing heavy cannon. On armor or hull the slug keeps boring along its line of flight, dealing 250 HE at every 50 units it travels *inside* the target, up to 14 times. Shoot a long ship along its length (bow-on or stern-on) and it takes the full 3,500. Shoot a frigate and it takes one or two hits. On shields, the slug slips the shield and bursts against the plating behind it for 600 HE instead of boring.

**Compared to vanilla:** a Hellbore does 750 HE per shot every 3 s or so. The Deep Bore does 300 + up to 3,500 split across many armor cells, so it spreads damage through a ship's armor instead of punching one cell.

**Downsides:** 5 s refire, 1,200 flux per shot, weak against small ships and against ships hit side-on.

**Stats:** Large Ballistic, **22 OP**, Exceptional (drop rarity 0.4), range 1100, 300 high explosive per shot, 1200 flux per shot, refire 5 s, projectile speed 900.

**Tooltip:** On armor or hull the slug bores on along its line of flight, dealing 250 high explosive damage every 50 units it travels inside the target, up to 14 times. Long ships take many hits, frigates one or two. On shields it slips through and detonates against the plating behind for 600 high explosive damage instead.

> **In-game description**
>
> Originally a mining tool for splitting asteroid cores along their length, the Deep Bore fires a slug of stabilized dense matter that does not stop at the surface. Once inside a hull it keeps going, shedding energy in regular pulses, until it comes out the far side or runs out of momentum. The longer the target, the more of it the slug gets to visit. Shields are not much help either: the slug's leading edge is tuned to slip a shield field and burst against the plating underneath, though then it spends itself at once instead of boring.
>
> *Pather sermon, recorded on Chicomoztoc: "They built a drill to open the rocks of the earth. Of course they pointed it at people."*

---

## Transit Ram Drive

*From `Dash and Pass Ram.txt`.*

**How it plays.** Fire it and the ship is thrown forward along its facing at top speed + 500 for one second. If it meets another ship on the way, it doesn't bounce: it passes straight through to the first open space on the far side. Every enemy on that line takes HE damage that ignores shields, sqrt(your mass) x your speed / 10: about 900 for a Wolf, 1,200 for a Hammerhead, 2,000 for an Eagle, 3,000 for an Onslaught. Allies on the line are passed through harmlessly.

**Downsides:** you take 20% of the damage you dealt to your own bow; where you come out is decided by the shape of what you passed through, usually right behind the enemy facing away from it; the "shot" costs 1,500 soft flux; two charges, one every 20 s. The AI will use it whenever a target is in front of it, which is chaotic.

**Note:** the weapon fires an invisible trigger projectile. The ram is the whole effect.

**Stats:** Medium Energy, **14 OP**, Exceptional (drop rarity 0.4), range 600, 1500 flux per shot, 2 ammo, +1 every 20 s, refire 3 s, projectile speed 3000.

**Tooltip:** Throws the ship forward at its top speed plus 500 for 1 second. If it meets another ship it passes through to the first clear space on the far side. Every enemy ship on that line takes high explosive damage that ignores shields: square root of own mass x speed / 10 (about 1,200 for a destroyer, 3,000 for a capital). The rammer takes 20% of the total to its own bow. Charges regenerate one every 20 seconds. Where you come out is decided by geometry, not by you.

> **In-game description**
>
> Not, strictly speaking, a weapon. The Transit Ram is a hull-mounted pulse drive coupled to a crude spatial displacement field. Firing it throws the ship forward far harder than any engine should, and if the ship meets another vessel on the way, the field shunts it through to the far side instead of letting the two hulls meet. The ships it passes through do not enjoy the experience. Neither, entirely, does the ship doing the passing. Where it comes out is decided by geometry, not by the captain, and it is very often directly behind the enemy, facing the wrong way.
>
> *Last transmission, ISS Shortcut: "Through it? Captain, I'm not sure the manual meant through it."*

---

## Squadron Drop Pod and Frigate Drop Capsule

*From `Gun that fires Fighter or Frigate.txt`.*

**How it plays.** A pod flies to the point you aim at and unfolds into a fighter wing (medium launcher) or a whole frigate (large launcher) for your side. What comes out is rolled at random: Talons, Broadswords, Warthogs, Thunders, Xyphos, Daggers, Piranhas, Gladius, Claws or Wasps for the pod; Lasher, Wolf, Hound, Centurion, Cerberus, Kite, Vigilance, Brawler, Tempest, Scarab, Monitor or Omen for the capsule. The cargo lasts 45 s (wing) or 60 s (frigate) and is then scuttled. It never joins your fleet, so losing it costs nothing after the battle.

**Downsides:** random cargo (a Monitor is not an Omen), temporary, frigates arrive with 60% CR and no officer, the pods are slow and can be shot down (400 and 1,200 HP), the wing pod regenerates every 45 s and the frigate capsule every 90 s.

### Squadron Drop Pod

**Stats:** Medium Missile, **12 OP**, Ultra Rare (drop rarity 0.5), range 1500, 50 kinetic per shot, 2 ammo, +1 every 45 s, refire 3 s, projectile speed 400, 400 missile HP.

**Tooltip:** Unpacks a fighter wing for your side at the point you aim at, or where the pod hits something. The wing is rolled at random from ten common vanilla designs, from Talons to Daggers. The wing lasts 45 seconds, then its crews scuttle it. If the pod is shot down the wing is lost. One pod regenerates every 45 seconds.

> **In-game description**
>
> A heavy capsule packed with a folded fighter wing, its pilots, and roughly enough fuel and ammunition for one short fight. The pod flies to wherever it is pointed and unfolds its cargo there, which lets a ship with no hangar deck field a squadron for a little while. The wing that comes out is whatever the loading crew had on hand. The pods are not built to be recovered and neither, by design, are the fighters: when the fuel runs low the crews scuttle and leave by lifepod.
>
> *Quartermaster, to a captain who asked for Daggers: "You get what's in the pod. The pod gets what's in the warehouse. The warehouse gets what fell off a Hegemony freighter."*

### Frigate Drop Capsule

**Stats:** Large Missile, **22 OP**, Mythic (drop rarity 0.3), range 1500, 50 kinetic per shot, 1 ammo, +1 every 90 s, refire 5 s, projectile speed 300, 1200 missile HP.

**Tooltip:** Unpacks a frigate for your side at the point you aim at, or where the capsule hits something. The frigate is rolled at random from twelve vanilla designs, from a Lasher to an Omen, and arrives with 60% combat readiness and no officer. It lasts 60 seconds, then its crew scuttle it. It never joins your fleet. If the capsule is shot down the frigate is lost. The capsule regenerates every 90 seconds.

> **In-game description**
>
> The same idea as the Squadron Drop Pod, taken much too far. The capsule carries a complete frigate in a transit cradle, its crew sealed in cryo, and delivers it to the point of aim in a flash of shedding plating. Which frigate comes out depends on what was available when the capsule was packed, and it arrives short-staffed with supplies for about a minute of combat, after which the crew scuttle it and leave. Several admiralties have tried to decide whether this counts as a fleet asset. None of them have managed it.
>
> *Hegemony Audit Division: "Combat readiness: unknown. Officer: none. Logistics footprint: technically zero. Please stop sending us these."*

---

## Accretion Driver

*From `Longer range means more damage gun.txt`.*

**How it plays.** A long-range kinetic gun whose slugs grow as they fly: 25% of listed damage at the muzzle, rising linearly to 200% at 2,000 units (150 at point blank, 600 at 800, 1,200 at 2,000). Slugs glow brighter as they grow. Range bonuses (ITU, Ballistic Rangefinder, officer skills) let them fly further and keep growing.

**Compared to vanilla:** a Gauss Cannon does 700 kinetic at 1,200 range. The Accretion Driver is worse inside about 900 units and much better beyond.

**Downsides:** nearly useless up close, kinetic (poor against armor), 700 flux per shot.

**Stats:** Large Ballistic, **18 OP**, Ultra Rare (drop rarity 0.5), range 2000, 600 kinetic per shot, 700 flux per shot, refire 2.5 s, projectile speed 1400.

**Tooltip:** Damage grows with the distance the slug has flown: 25% of listed damage at the muzzle, 200% at 2,000 units. Range bonuses let it fly further and hit harder.

> **In-game description**
>
> A long-barrelled mass driver whose slugs carry a seed of exotic matter that gathers stray particles from the interplanetary medium as it flies. At the muzzle it is a disappointingly light round. Two thousand units later it is a dense, glowing projectile carrying far more energy than the gun ever gave it. Gunnery crews learn quickly that this is a weapon for patience and long distances, and that anyone close enough to see the muzzle has already won the argument.
>
> *Range officer: "Don't shoot that at the thing next to you. Shoot it at the thing next to the thing next to you."*

---

## Long Fuse Siege Rocket

*From `Missile explodes at end of journey.txt`.*

**How it plays.** An unguided rocket whose fuse is set at launch to the distance of the point you aim at (500 units minimum). It arms and detonates only when it has flown exactly that far: 5,000 HE within 250 units, falling to 1,500 at 500 units. The blast hits everything, your ships and your own hull included. If it touches anything before that, it is a dud.

**Compared to vanilla:** far bigger than any vanilla missile blast, but only if you predict where the enemy will be.

**Downsides:** dud on early contact (an enemy frigate stepping into its path saves the cruiser behind it), friendly fire, no guidance, 3 rockets with one back every 45 s.

**Stats:** Large Missile, **20 OP**, Exceptional (drop rarity 0.4), range 2000, 3 ammo, +1 every 45 s, refire 4 s, projectile speed 500, 500 missile HP.

**Tooltip:** The fuse is set to the distance of the point you aim at (at least 500 units). The warhead only detonates once it has flown exactly that far: up to 5,000 high explosive damage within 250 units, falling to 1,500 at 500 units. It hits everything, including your own ships. If it hits anything before then it is a dud and does nothing. One rocket regenerates every 45 seconds.

> **In-game description**
>
> A rocket with a warhead large enough to crack a station's spine and a fuse that understands exactly one thing: distance. At launch the fire control computer sets how far the rocket must fly, and it will not arm until it has flown exactly that far. Then it detonates, wherever it is and whoever is nearby. If anything gets in its way before that, the warhead stays safe and the rocket bounces off as an expensive lump of metal. There is no guidance. There is no override. There is no friend-or-foe check.
>
> *Siege battery chief: "Measure twice. Fire once. Then get out of the way, because so does everything else."*

---

## Fanblade Flak Missile

*From `Missile with cone like explosion upon impact.txt`.*

**How it plays.** A guided flak missile that bursts forward in a 700-unit cone, 60 degrees wide, instead of a circle. It goes off when an enemy comes within 300 units in front of it, on impact, or at the end of its flight. Everything in the cone takes 150 fragmentation damage once: enemy ships and missiles, and fighters of both sides.

**Compared to vanilla:** a single missile can clear a fighter wing or a missile volley over a huge area. Against ships 150 frag is nothing.

**Downsides:** weak against ships, hits your own fighters in the cone.

**Stats:** Medium Missile, **9 OP**, Rare (drop rarity 0.6), range 1400, 150 fragmentation per shot, 10 ammo, +1 every 6 s, refire 1 s, projectile speed 650, 150 missile HP.

**Tooltip:** Detonates in a cone instead of a circle: 700 units long and 60 degrees wide, in the direction it was flying. It goes off on impact, when an enemy comes within 300 units in front of it, or at the end of its flight. Everything in the cone takes 150 fragmentation damage once: enemy ships and missiles, and fighters of both sides.

> **In-game description**
>
> A flak missile that has given up on being clever about where its fragments go and simply throws them all forward. When it detonates the casing splits into a fan of blades that sweeps a wide cone ahead of it. Each blade is too light to bother a warship, but a fighter wing or a missile swarm in that cone has a very bad second. The blades do not ask whose fighters they are hitting.
>
> *Carrier captain: "Tell the gunnery deck to look where our wings are before they fire that thing. Tell them twice."*

---

## Phase Exciter

*From `Phase Exciter.txt`.*

**How it plays.** Fires a slow charge that bursts at the aim point into a 600-unit field for 20 seconds. Every ship inside has its phase cloak cooldown tripled and the flux cost of entering and staying in phase multiplied by 2.5. Phased ships inside shimmer so you can see them paying for it.

**Downsides:** does no damage, affects your own phase ships the same way, 3 charges with one back every 20 s.

**Stats:** Medium Energy, **10 OP**, Ultra Rare (drop rarity 0.5), range 1500, 50 energy per shot, 300 flux per shot, 3 ammo, +1 every 20 s, refire 2 s, projectile speed 500.

**Tooltip:** Bursts into a 600-unit field at the point you aim at, or where it hits something. The field lasts 20 seconds. Every ship inside, friend or foe, has its phase cloak cooldown multiplied by 3 and the flux cost to enter and stay in phase multiplied by 2.5. One charge regenerates every 20 seconds.

> **In-game description**
>
> A projector that floods a region of space with resonant noise in the same p-space band that phase coils use to step out of normal space. Inside the field, phase coils have to work far harder to hold a ship in phase, and need far longer to cool down afterwards. It does nothing at all to a ship without phase coils. It does not distinguish between the enemy's phase coils and your own, which Tri-Tachyon captains find either very funny or not funny at all, depending on which side of the field they are on.
>
> *Tri-Tachyon internal memo: "The Exciter is not to be deployed within ten thousand units of any company asset. This includes the asset that is firing it."*

---

## Phase Mine Layer

*From `Phase Mines.txt`.*

**How it plays.** Fires a pod that seeds seven mines in phase space around the aim point (one in the middle, six on a 250-unit ring). Ships in normal space fly through them without effect and nothing can shoot them. When a *phased* ship of any side comes within 200 units of a mine, it goes off: every phase ship within 350 units is pulled out of phase and overloaded for 4 seconds. Mines last 60 s and glow brighter when a phased ship is near.

**Downsides:** your own phase ships trigger and suffer from them too; useless against fleets without phase ships.

**Stats:** Medium Missile, **10 OP**, Exceptional (drop rarity 0.4), range 1500, 10 energy per shot, 2 ammo, +1 every 30 s, refire 3 s, projectile speed 450, 300 missile HP.

**Tooltip:** Seeds 7 mines in phase space around the point you aim at. Ships in normal space can't touch or see them. When any phased ship comes within 200 units of a mine, it goes off: every phase ship within 350 units, friend or foe, is knocked out of phase and overloaded for 4 seconds. The mines last 60 seconds. One pod regenerates every 30 seconds.

> **In-game description**
>
> A mine that exists entirely in phase space. Ordinary ships fly straight through the minefield without noticing, and nothing in normal space can touch the mines or reliably detect them. A ship that enters phase space nearby, however, finds itself sharing that space with a primed charge that collapses its phase field and overloads its coils. The mines cannot tell friend from foe, since in phase space there is no transponder signal to read.
>
> *Stencilled on the launcher: "Phase ships: you have been warned. Everyone else: carry on."*

---

## Skipcharge Torpedo

*From `Phase Missile.txt`.*

**How it plays.** A slow guided torpedo that cycles between phase space (0.5 s, can't hit or be hit) and normal space (0.35 s, can hit and be shot down). If it drops back into normal space while inside an enemy hull, it detonates there for 3,000 HE that ignores shields. In normal space it is an ordinary 1,500 HE torpedo.

**Why big ships:** the bigger the hull, the more likely the torpedo is inside it when it returns. A frigate is usually skipped over entirely.

**Downsides:** unreliable against small ships, slow, 6 shots, no regeneration.

**Stats:** Medium Missile, **12 OP**, Exceptional (drop rarity 0.4), range 1800, 1500 high explosive per shot, 6 ammo, no regeneration, refire 4 s, projectile speed 350, 600 missile HP.

**Tooltip:** Skips in and out of phase space as it flies: 0.5 seconds phased, passing through shields, ships and point defense, then 0.35 seconds in normal space, where it can hit and be shot down. If it drops back into normal space inside an enemy hull it detonates there for 3,000 high explosive damage that ignores shields. Small ships are usually skipped straight over.

> **In-game description**
>
> A torpedo with a crude phase coil that skips it in and out of phase space at a fixed rhythm as it flies. While phased it slips past shields, point defense and the occasional small ship without touching any of them. What matters is where it is when it drops back into normal space: in open space it is just a torpedo, but inside a large hull it detonates with nothing between it and the ship's internals. Small targets are usually skipped over entirely.
>
> *Test report: "Missed a Wolf three times. Went through the Wolf three times. The Wolf has filed a complaint."*

---

## Mire Field Missile

*From `Slow field.txt`.*

**How it plays.** A guided missile that bursts into a 650-unit field for 12 seconds at the aim point or on impact. Every ship and fighter inside, friend or foe, has top speed halved, acceleration cut by 65% and turning by 40%. Ship systems tagged as movement systems (burn drives, plasma jets, phase skimmers, maneuvering jets, lunges, the Threat Displacer and so on) can't be used, and an active one is cut off.

**Downsides:** slows your own ships, does no damage, 4 missiles with one back every 30 s.

**Stats:** Medium Missile, **10 OP**, Rare (drop rarity 0.6), range 1500, 50 kinetic per shot, 4 ammo, +1 every 30 s, refire 3 s, projectile speed 600, 200 missile HP.

**Tooltip:** Bursts into a 650-unit field at the point you aim at, or where it hits something. The field lasts 12 seconds. Every ship and fighter inside, friend or foe, has -50% top speed, -65% acceleration and -40% turn rate, and can't use movement systems (burn drives, plasma jets, phase skimmers and the like). One missile regenerates every 30 seconds.

> **In-game description**
>
> The Mire warhead releases a cloud of charged particulates that cling to engine plumes and drag at a ship's drive field like wet sand. Everything inside slows to a crawl, and drive systems that depend on sudden bursts of thrust refuse to fire at all. It works just as well on the launching fleet's own ships, which makes it best fired where your ships aren't, or where you want them to stay.
>
> *Mercenary saying: "First you fire the Mire. Then you fire everything else."*

---

## What still needs doing

- **Jar rebuild and in-game test.** All effects are Java. The code compiles against the 0.98.5a API, LazyLib and MagicLib jars, but nothing has been run in game yet. Rebuild with `build.sh` or `build.ps1` (see [building](../building.md)).
- **Things most likely to need tuning or fixing in game:** the Transit Ram landing search (very long ships, stations, asteroid fields), drop pod cargo (spawned ships with `spawnShipOrWing` and removed with `removeEntity`: check they don't show up in the post-battle report), Skipcharge phase timing, Static Wake radius against fast missiles, and whether the AI fires the Transit Ram and Long Fuse sensibly.
- **Own art and sounds.** Every weapon borrows vanilla or existing mod sprites and sounds.
