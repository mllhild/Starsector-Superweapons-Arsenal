# Threat and Shrouded Dweller superweapons (drafts)

Draft weapons inspired by the two abyssal factions added in Starsector 0.98a: the **Threat** (self-replicating Domain war machines with fragment swarms, Fabricator Units and the Displacer) and the **Shrouded Dweller** (the predator in abyssal hyperspace: Tendrils, Eyes, Maelstroms, the Maw, rifts and Shrouded hullmods). Three of them are now real weapons for 3.1: **T2 Neoferric Octocoil**, **T6 Autophagic Mass Driver** and **D6 Tenebrous Expulsor** (marked *Implemented* below, with mllhild's design notes worked in). The rest have no weapon data or code yet. Every number is a starting point for testing, not a final value.

The drafts follow the mod's [design rules](../content/superweapons/design-suggestions.md):

1. OP is not the balancing lever. Every large weapon here sits between 16 and 28 OP.
2. Each weapon beats its vanilla counterpart at something, and each has a downside the player feels in combat.
3. They are made for the player. Several have effects the AI will use badly, and that's fine.

Each entry has an in-game description (the `text1` field in `descriptions.csv`) written in the style of vanilla codex entries, plus a one-line tooltip summary for the stat card.

## Summary

| # | Name | Faction | Size / mount | OP | Tone | Hook |
|---|---|---|---|---|---|---|
| T1 | DF-0 Unfabricator Lance | Threat | Large energy beam | 26 | Thematic | Eats armor, turns it into PD fragments |
| T2 | Neoferric Octocoil (*implemented*) | Threat | Large ballistic | 24 | Silly | So much recoil it moves your ship |
| T3 | XD-4 Displacement Driver | Threat | Medium energy | 14 | Agency | Teleports whatever it hits |
| T4 | Denyance Projector | Threat | Large energy | 20 | Silly | The target stops believing you exist |
| T5 | Reificator Swarm Bay | Threat | Large missile | 22 | Thematic | Builds temporary drones out of wrecks |
| T6 | Autophagic Mass Driver (*implemented*) | Threat | Large ballistic | 18 | Thematic | Infinite ammo, paid for in your own hull |
| D1 | Unblinking Gaze | Dweller | Large energy beam | 28 | Thematic | Damage ramps the longer it stares |
| D2 | Hungering Maw Launcher | Dweller | Large missile | 22 | Thematic / silly | Heals you, but it's hungry |
| D3 | Convulsive Harpoon | Dweller | Medium energy | 12 | Agency | Grab and yank, ship to ship |
| D4 | Abyssal Lure | Dweller | Medium missile | 10 | Agency / silly | A light that eats what comes to look |
| D5 | Mantle Capacitor | Dweller | Large energy | 20 | Agency | Stores damage you take, fires it back |
| D6 | Tenebrous Expulsor (*implemented*) | Dweller | Large missile | 16 | Thematic | A cloud that dims sensors and shortens guns for everyone inside |
| X1 | Irreconcilable Differences Cannon | Both | Medium ballistic | 12 | Silly | Threat fragment + Shrouded sliver = boom, usually |

---

## Source material

A short reference of what exists in vanilla, so the drafts can be checked against it. Numbers are from the Starsector wiki for 0.98a (the wiki pages are not yet verified for 0.98.5a).

### Threat

Domain-era autonomous war machines found around rogue bodies deep in abyssal hyperspace. Their minds are described in game as "impossibly solipsistic": many non-sapient units that seem to believe only their own processes are real. They talk in broken compound words: the player is "DELUSE" and "MISGOT", they try to "ALICIT REIFICATE", and their answer to everything is "INTERDICTORATE PROACT: UNFABRICATE".

- **Ships:** Skirmish Unit (frigate), Overseer Unit and Assault Unit (destroyers), Line Unit and Hive Unit (cruisers), Fabricator Unit (capital, builds new Threat ships mid-battle and turns its own wrecks into Reclamation Swarms).
- **Systems:** Displacer (short forward teleport), Incursion Mode, Energy Lash (voltaic arc that powers allied systems, EMPs enemies, can hit phased ships), Extraction Protocol, Fragment Volley, Construction Swarm.
- **Weapons:** Light and Heavy Mass Driver (kinetic), Neoferric Quadcoil (large ballistic, 8 x 200 HE, 900 range, 5 s refire), Voltaic Cannon, Voltaic Discharge (small PD, EMP arcs that always hit, 360-degree), Voidblaster (medium energy, 300 HE per shot, soft flux on shields, 12 charges), Swarm Launcher (medium missile, spends 50 fragments to launch an Attack Swarm wing, can't be fired manually), fragment missiles: Defabrication Swarm (armor-ignoring damage over time that sends fragments back to the launcher), Seeker Fragment, Kinetic Fragments, Unstable Fragment, Neutron Torpedo.
- **Fighters:** Attack Swarm, Construction Swarm, Reclamation Swarm.
- **Hullmods:** Threat Hull (built in), Fragment Swarm (a regenerating cloud of 20/40/60/100 fragments by hull size, needed by fragment weapons), Fragment Coordinator (more fragments), Secondary Fabricator (faster fragment regeneration).

### Shrouded Dweller

Something not human, living in abyssal hyperspace. It behaves like a deep-sea predator, uses the Abyssal Lights as lures, answers fleets in proportion to their sensor and comms emissions, leaves no wrecks, and reaches through "N-space fissures". Its ships are "Stunned" instead of overloaded. The Luddic Church knows of it and treats Shrouded tech as heresy.

- **Ships:** Shrouded Tendril (destroyer, Convulsive Lunge), Shrouded Eye (cruiser, Darkened Gaze), Shrouded Maelstrom (cruiser, Tenebrous Expulsion: a cloud of energy and mass that scrambles targeting), Shrouded Maw (capital, Convulsive Lunge). Fighters: Shrouded Ejecta, Shrouded Vortex.
- **Weapons:** Inimical Emanation (small PD, EMP arc that can hit phased ships and doubles repair time), Rift Lightning (medium, EMP arc plus a rift explosion), Abyssal Glare (large beam with random rift explosions), Pseudoparticle Jet (medium, Cryoflamer-like kinetic stream), Hungering Rift (medium synergy, flux-fed slow missile that heals a Dweller for 1,000 on hull hit), Churning Locus (large, launches a Shrouded Vortex that batters nearby targets and explodes for up to 2,000).
- **Hullmods (from Shroud items):** Shrouded Lens (auto-fires 75 energy area hits, 1 to 4 per second by hull size, can't be turned off, +50% crew losses), Shrouded Mantle ("the ship recoils away from damage"), Shrouded Thunderhead (follows your weapon hits with Rift Lightning). Shrouded hullmods destroy Threat fragments, so the two techs can't share a ship.

---

## Threat

### T1. DF-0 Unfabricator Lance

**Large energy beam · 26 OP · Thematic**

> **In-game description**
>
> Recovered from the cooling wreck of a Threat Line Unit, the Unfabricator does not cut and it does not burn. It instructs. Matter under the beam is persuaded, one lattice bond at a time, that it would be more useful somewhere else, and it leaves for the firing ship in a glittering stream of fragments that then hang about the hull like flies around a carcass. Shield fields, being nothing but energy, have no matter to argue with, and remain wholly unpersuaded.
>
> *Sealed holo report: "The beam's targeting heuristics tag every non-Threat hull as UNFABRICATE-PENDING. That includes ours. Do not leave it running in the hangar."*

**Tooltip:** Deals no damage to shields. Damage to armor and hull is reclaimed as fragments that orbit the ship and intercept missiles and fighters.

**Stats (rough)**
- Range 900, beam DPS 450, flux 450/s.
- Deals no damage to shields at all, like the Defabrication Swarm.
- Each hit on armor or hull also applies a "defabrication" damage-over-time stack: 50% of the damage dealt, ignoring armor, over the next 8 seconds.
- Compared to vanilla: about the range of a High Intensity Laser, with far better sustained damage against armor and hull, but no shield pressure at all.

**Mechanics**
- Every 400 damage dealt to armor or hull creates one fragment around the firing ship (max 30).
- Fragments orbit the ship and act as point defense: each one flies into a missile or fighter within 400 units and explodes for 60 fragmentation damage.
- When the fragment cap is full, new fragments repair the firing ship's armor instead (10 armor per fragment, most damaged cell first).

**Downside**
- Useless until shields are down: it needs a partner or a flux-heavy second weapon.
- Shrouded hullmods destroy fragments, so a ship with Shrouded Lens, Mantle or Thunderhead gets no fragments (a nice lore nod; say so in the tooltip).

**Visual and sound ideas**
- The beam flows backwards: grey-green motes stream from the target to the firing ship. The target's hull sprite gets a faint "eaten" jitter where the beam lands.
- Fragments are tiny grey shards with a green glint, orbiting loosely.
- Sound: a low hum with metallic grinding and chewing on hit.

---

### T2. Neoferric Octocoil

**Large ballistic · 24 OP · Silly · Implemented** (`sw_octocoil`, Exceptional tier)

> **In-game description**
>
> When Stencor's procurement office was asked whether its quad-mounted mass driver could be improved, the reply came back within the hour and consisted of a single word: "Eight." The Octocoil is two Neoferric Quadcoils welded breech to breech around a shared capacitor bank. The engineer who signed off on the design noted, in the margin, that no provision had been made for recoil. Ship captains have since made their own provisions, most of which involve standing well clear of the aft bulkhead.
>
> *Fleet-issue operating manual, section 4: "The Octocoil is not a propulsion system. Stop using the Octocoil as a propulsion system."*

**Tooltip:** Each shell pushes the firing ship backwards with the same force on every hull, so light ships are thrown much further. Off-centre mounts make the ship spin. Turn rate is halved while firing.

**Design note (mllhild):** the recoil strength is a flat value, so the recoil is larger for smaller ships.

**Stats**
- Range 1,000, 16 x 250 HE per burst over 1.6 seconds, refire 6 seconds (4,000 damage per burst).
- Flux 250 per shot, 4,000 per burst.
- Compared to vanilla: the vanilla Quadcoil does 8 x 200 in a 5-second cycle. This is roughly double the alpha and about 2.5 times the damage per burst.

**Mechanics** (`OctocoilEveryFrame`)
- Every shell gives the firing ship a fixed impulse of 12,000 opposite to the barrel's facing. The speed change is impulse divided by ship mass: about 20 su/s per shell at mass 600 (a destroyer), 10 at mass 1,200 (a cruiser), 4 at mass 3,000 (a capital). Over a full burst that is 320, 160 and 64 su/s before the engines fight back.
- A mount off the ship's centre line also adds spin (torque from the mount's offset, capped at 6 degrees per second per shell). Two of them pointing sideways will spin a light ship. This is a feature.
- Turn rate and turn acceleration are halved while the burst is firing.
- Station modules are not pushed.

**Player agency**
- Fire it while backing off and it becomes a retreat engine.
- On a capital it is just a big gun. On a destroyer or light cruiser it is a big gun that you steer with.

**Downside**
- The recoil pulls your aim off target on small hulls, so later shots in the burst spread out (the weapon's own spread also grows with each shot).
- It can push you into asteroids, allies, or the enemy behind you.
- Very heavy flux per burst.

**Visual and sound ideas**
- Eight barrels firing in a rolling ripple, big muzzle flash, visible shell casings ejecting. The placeholder uses the Gauss Cannon sprite with eight barrel offsets, and puffs of exhaust at the breech on each shot.
- Sound: deep double thump per shot, with a metal groan at the end of the burst. The placeholder uses the Gauss Cannon sound.

---

### T3. XD-4 Displacement Driver

**Medium energy · 14 OP · Player agency**

> **In-game description**
>
> The Threat's Displacer moves a hull a short distance in the direction it was already travelling, and does so without visible exertion, without explanation, and without any obvious regard for the laws that ought to forbid it. Some enterprising soul in the Persean Sector cut the system out of a wrecked Skirmish Unit, turned it around, and pointed it outwards. The result moves other people's ships instead. Whether it moves them somewhere useful is a matter for the gunner.
>
> *Comm log, Hegemony patrol 7-Kestrel: "Fired it at a pirate Buffalo. It's in front of our Onslaught now. Well. It was."*

**Tooltip:** Teleports the target a short distance in the direction the bolt was travelling. Works on allies.

**Stats (rough)**
- Range 800, 300 energy per hit, 2 charges, 1 charge per 8 seconds, flux 300 per shot.
- Compared to vanilla: weak damage for a medium energy weapon. The teleport is the weapon.

**Mechanics**
- On hit, the target is teleported along the bolt's line of travel: 500 units for a frigate, 350 for a destroyer, 200 for a cruiser, 100 for a capital. Half distance on shields.
- It also works on fighters, missiles and allied ships.
- No effect on stations or ship modules.

**Player agency**
- Push an enemy frigate into your capital's broadside, or into your own Black Hole.
- Knock a capital out of its escort formation.
- Shoot your own overloaded ally out of a crossfire.
- Bounce a torpedo back the way it came (shooting a missile from the front teleports it backwards along your bolt's path, which is away from you).

**Downside**
- Low damage, and it is easy to teleport an enemy closer to you or behind your own line.
- Teleported ships keep their velocity, so a charging enemy arrives faster.

**Visual and sound ideas**
- Grey-green bolt. On hit, the target leaves a fading silhouette and reappears with a ring of glittering fragments.
- Sound: the Displacer's "zip", played through a short echo.

---

### T4. Denyance Projector

**Large energy · 20 OP · Silly**

> **In-game description**
>
> The Threat's minds, so far as anyone can tell, have concluded after long and lonely reasoning that nothing exists outside their own processes. Anything that insists otherwise is a fault, and faults are corrected. The Denyance Projector is a salvaged Threat comms node wired into a targeting array. It does not transmit power. It transmits an opinion. Targeting computers that receive it become briefly but sincerely convinced that your ship is a clerical error.
>
> Unfortunately, the opinion is persuasive in both directions.
>
> *Intercepted transmission, abyssal hyperspace: "???? DENYANCE. *** FRAUDULITY ***. INTERDICTORATE PROACT: UNFABRICATE."*

**Tooltip:** The target's weapons and AI ignore your ship for 8 seconds. Sometimes your own ship catches the idea.

**Stats (rough)**
- Range 1,200, hitscan pulse, 2-second charge-up, 20-second cooldown, 1,000 flux per shot.
- No damage.

**Mechanics**
- A hit ship suffers **Denyance** for 8 seconds (4 seconds if it has an officer, since officers are harder to argue with). During Denyance, the target's AI, autofire weapons and missiles treat your ship as if it were not there: they won't target you, won't dodge your shots, and its missiles in flight retarget to something else.
- Floating text pops over the target: "DELUSE", "MISGOT", "???? DENYANCE", "*** FRAUDULITY ***".

**Player agency**
- Fly your flagship up to a ship that refuses to believe in you and unload into it.
- Use it to make a ship ignore your fragile carrier for a few seconds.

**Downside**
- **Concept drift is contagious.** Each use has a 25% chance that your own ship catches it: for 4 seconds your autofire weapons and point defense refuse to fire at anything, and the floating text over you reads "ALICIT REIFICATE: FAILED".
- No damage, long cooldown, and it uses a large slot.

**Visual and sound ideas**
- A dull grey wave with stuttering, glitched glyph noise along its edge.
- Sound: a distorted, garbled synthetic voice, as if reading the floating text aloud.

---

### T5. Reificator Swarm Bay

**Large missile · 22 OP · Thematic**

> **In-game description**
>
> Threat Fabricator Units never leave a battlefield poorer than they found it. Wrecks, theirs and anyone else's, are only raw stock that has not yet been told what to be. This bay carries a single Construction Swarm, prised whole from a Fabricator's dorsal hive, together with a command lattice that has been taught, at great expense, to recognise its new owner. Point it at a wreck and it will build you something. What it builds is loyal, in the sense that a hammer is loyal.
>
> *Sealed holo report: "Fabricated units refer to our fleet as PROVISIONAL. We are choosing not to ask what happens when the provision expires."*

**Tooltip:** Builds temporary drones from wrecks. Each construction costs the firing ship combat readiness.

**Stats (rough)**
- Range 1,500, 2 ammo, reloads 1 per 90 seconds.
- The swarm is a slow (speed 150) cloud with 1,500 hit points that point defense can shoot down.

**Mechanics**
- **Fired at a wreck** (any side): the swarm builds a "Reified Unit" on your side, a fast drone frigate with two small mass drivers, or two of them from a cruiser or capital wreck. They last 60 seconds and then fall apart.
- **Fired at a live ship:** the swarm eats it for 1,000 armor-ignoring damage over 10 seconds. If the ship dies during that time, the swarm builds from the wreck straight away.

**Downside**
- Each construction costs the firing ship 5% CR, the same way the Fabricator Unit pays for its builds.
- The swarm is slow and dies to flak.
- Built drones are reckless (aggressive AI, ignore orders) and now and then broadcast Threat gibberish in your fleet's floating text.

**Visual and sound ideas**
- A grey-green swarm cloud. On a wreck, the pieces shudder, drift together and knit into the drone over 2 seconds.
- When the drone expires it doesn't explode, it just loosens and drifts apart.
- Sound: insect-like chittering, then rapid ratchet clicks while building.

---

### T6. Autophagic Mass Driver

**Large ballistic · 18 OP · Thematic · Implemented** (`sw_autophagic`, Ultra Rare tier)

> **In-game description**
>
> Threat hulls do not carry magazines in any sense a quartermaster would recognise. Their mass drivers draw feedstock from the fragment cloud, and the cloud, when pressed, draws its feedstock from the ship. This example was adapted for human service by removing the fragment cloud and leaving everything else exactly as it was. It will never run dry. It will simply, and without apology, start on the walls. Every reload takes the same weight of plating, which a capital ship can spare and a destroyer cannot.
>
> *Chief engineer, ISS Unpaid Invoice: "Pull a shell, lose a bulkhead. Pull a hundred shells, lose a lot of bulkheads."*

**Tooltip:** Carries no spare ammunition. When the magazine is empty it reloads instantly by tearing 500 hull off the firing ship, the same on every hull size. No safety cutoff: keep firing and it will eat the ship.

**Design note (mllhild):** the hull cost is a flat amount, so it's better to put on larger ships.

**Stats**
- Range 900, 300 kinetic per shot, 2 shots per second, magazine of 30 (9,000 damage per magazine).
- Flux 240 per shot (0.8 per damage), which is efficient for a large kinetic weapon.

**Mechanics** (`AutophagicEveryFrame`)
- When the magazine empties, it refills instantly by taking a flat 500 hull from the firing ship, with sparks drawn into the mount and a "-500 hull" floating number.
- 500 hull is about 12% of a 4,000-hull destroyer, 6% of an 8,000-hull cruiser and 2.5% of a 20,000-hull capital.
- There is no safety cutoff (mllhild: "If the player keeps shooting it's his own fault"). If a reload costs more hull than the ship has left, the ship is destroyed.

**Player agency**
- Hull becomes a resource. Capitals, Reinforced Bulkheads and hull repair keep it going for a long time.
- The player decides when a fight is worth eating the ship for.

**Downside**
- It is literally damaging your ship, and the hull loss stays after the battle and needs repairs.

**Visual and sound ideas**
- On reload, strips of plating peel off the ring around the turret and are sucked into the breech. The placeholder uses the Railgun sprite.
- Sound: a sharp crack per shot, and a wet metallic crunch on reload. The placeholder uses the Railgun and Gauss sounds.

---

## Shrouded Dweller

### D1. Unblinking Gaze

**Large energy beam · 28 OP · Thematic**

> **In-game description**
>
> It is not a laser, although it is easier to call it one. It does not illuminate its target. It attends to it, and the longer its attention rests on a single hull, the less that hull seems to be there at all. The emitter was grown, not built, from Shrouded substrate taken from the remains of an Eye, and it resists being turned away from anything it has begun to look at.
>
> Crews report the feeling of being watched from the inside of the gunnery deck. The rate of transfer requests from that deck is the highest in the fleet.
>
> *Gunnery directive 12: "Do not look at the beam. Do not look at the target. If the beam looks at you, report to medical."*

**Tooltip:** Damage rises the longer the beam stays on one target. Hits phased ships. The ship can barely turn while it fires.

**Stats (rough)**
- Range 1,000, beam DPS ramps from 250 to 1,500 over 6 seconds on the same target, plus 500 EMP per second.
- Flux 800 per second.
- Compared to vanilla: at full ramp it outdamages a Tachyon Lance, but it needs 6 seconds of uninterrupted focus.

**Mechanics**
- The ramp resets when the beam leaves the target or the target dies.
- Like Inimical Emanation, it can hit phased ships.

**Downside**
- **You cannot look away:** while firing, the ship's turn rate drops by 70%, and once started the beam fires for at least 3 seconds.
- The crew of the firing ship takes extra casualties while the beam fires.
- Heavy sustained flux.

**Visual and sound ideas**
- Starts as a faint violet thread and grows to a black core with a red rim as it ramps up.
- At high ramp the target's sprite slowly darkens, and for the player's ship the screen edges darken a little.
- Sound: a rising whisper-like choir over a slow, low heartbeat.

---

### D2. Hungering Maw Launcher

**Large missile · 22 OP · Thematic, with a silly edge**

> **In-game description**
>
> The Hungering Rift is a small wound in the world that closes around whatever it touches. The Maw is a larger wound, carried in a larger launcher and aimed with marginally more care. What it takes from its victim it brings home, and the firing ship's hull knits shut in places it has no business knitting. The difficulty is that a rift which has learned to feed does not readily unlearn it, and it is not particular about the menu.
>
> *"He hunts in the dark and comes home gorged, and the house that keeps him grows fat, and does not ask what was eaten." (Archives of the Holy Inquisition, fragment)*

**Tooltip:** Hull hits repair the firing ship. If it can't find a target, it bites the nearest ship of any side.

**Stats (rough)**
- Range 2,000, 1,000 energy per hit, slow (speed 200) with excellent tracking, 1,200 hit points.
- Uses flux instead of ammo, 800 flux per shot, refire 4 seconds, max 4 in flight.
- Compared to vanilla: Hungering Rift does 600 and heals only Dwellers. This is bigger and heals you.

**Mechanics**
- A hit on armor or hull repairs 400 hull on the firing ship.
- If the Maw loses its target, or 6 seconds pass with no valid target in front of it, it turns to the nearest ship, **friend or foe, including you**.

**Player agency**
- A real self-healing build for a brawler, if you keep feeding it targets.
- If it does come back for you, it still heals you for 400 on the bite. You only lose 600 net. Bon appétit.

**Downside**
- Missiles that miss come home hungry.
- Slow, and big enough for point defense to shoot down.

**Visual and sound ideas**
- A dark tear with ragged red edges that opens and closes like a jaw as it flies.
- On a hit, a thin red thread runs back to the firing ship and its hull glows faintly.
- Sound: a wet low growl in flight, and a gulp on hit.

---

### D3. Convulsive Harpoon

**Medium energy · 12 OP · Player agency**

> **In-game description**
>
> Shrouded Tendrils do not so much manoeuvre as convulse, closing distance in a single violent clench that no reaction drive could produce and no inertial dampener was ever designed to survive. A severed tendril, sealed in a containment sleeve and wired to a trigger, keeps the habit. It grips. It pulls. It does not much care which of the two things it is holding is meant to move.
>
> *Fleet medical advisory: "Personnel are reminded to remain strapped in at all times while the harpoon is armed. This is not a suggestion. Look at Deck Four."*

**Tooltip:** Tethers to the target, then yanks the lighter ship toward the heavier one.

**Stats (rough)**
- Range 900, 200 energy on hit, refire 10 seconds, flux 400 per shot.

**Mechanics**
- On hit, a tendril holds both ships for up to 4 seconds. After a 0.5-second tension, the lighter ship (by mass) is yanked toward the heavier one. Firing again releases early.
- Fighters and missiles are pulled in and crushed against the firing ship's shield.

**Player agency**
- A gap closer for close-range builds: harpoon a cruiser and arrive in its face.
- Pull a fleeing frigate into your broadside, or drag a destroyer away from its escort.

**Downside**
- Once the lunge starts it can't be steered or stopped.
- Arriving fast means collision damage, on both ships.
- The tether breaks if the firing ship overloads or vents.

**Visual and sound ideas**
- A black-violet tendril that ripples along its length and goes taut before the pull.
- Sound: a wet crack on hit, then an elastic snap on the yank.

---

### D4. Abyssal Lure

**Medium missile · 10 OP · Player agency, with an optional silly extra**

> **In-game description**
>
> Navigators in the Abyss learn early not to fly toward the lights. There is nothing out there that wants to be found by a lost ship except the thing that waits behind the light. The Lure is a cultured fragment of that arrangement: a lamp, a bait, and the hunger behind it, packed into a missile casing. Missiles turn toward it. Pilots turn toward it. Then it closes.
>
> *Recovered log, ISS Patience in Shadow: "Sometimes we got something else as well. It didn't stay long. We didn't ask it to."*

**Tooltip:** Places a lure that draws enemy missiles and fighters, then detonates. The detonation hits everything nearby.

**Stats (rough)**
- Range 1,500, 3 ammo, reloads 1 per 30 seconds.
- Detonation: 1,500 energy in a 400 radius.

**Mechanics**
- The missile flies to the target point and hangs there as a glowing lure for 10 seconds.
- Enemy missiles within 1,500 retarget to it, a much stronger flare. Enemy fighters attack it.
- After 10 seconds, or after it soaks 1,500 damage, the lure "bites": a rift explosion that hits everything in range, friend or foe.

**Player agency**
- Drop it between your fleet and an incoming missile salvo or a bomber wave.
- Bait the enemy's fighters into a kill zone.

**Downside**
- The bite hits allies.
- Your own fighters are attracted to it too. They're curious.
- **Optional silly extra:** a 2% chance per use that something answers the lure: a single Shrouded Tendril emerges from the bite and attacks everything, on both sides, until it's killed or 30 seconds pass.

**Visual and sound ideas**
- A soft blue-white light pulsing slowly, like an anglerfish lure.
- The bite is a black, jaw-shaped rift that snaps shut.
- Sound: a faint music-box chime while it hangs, then a crunch.

---

### D5. Mantle Capacitor

**Large energy · 20 OP · Player agency**

> **In-game description**
>
> The Shrouded Mantle teaches a ship to flinch away from harm, which is useful, and to keep the harm somewhere, which is less so. This device skips the flinching. Energy that should have broken the hull is caught in a kind of theoretical plasma, a substance that does not quite exist and therefore cannot quite be destroyed, and is held there until the gunner decides where it ought to go.
>
> Theoretical plasma does not keep. If the gunner does not decide, the plasma will.
>
> *Bridge recording, ISS Second Opinion: "We can't hold it much longer, sir." "Then point it at someone."*

**Tooltip:** Stores 30% of the damage your ship takes. Firing releases it at 150%. If the store overflows, it releases on you.

**Stats (rough)**
- Range 1,200. Bank capacity 6,000.
- Flux 500 per shot.

**Mechanics**
- While installed, 30% of incoming armor and hull damage is diverted into the bank instead of hitting the ship.
- Firing releases the whole bank as one slow black sphere that deals 150% of the stored amount as energy damage (up to 9,000).
- The bank slowly leaks, 2% per second.
- If the bank is full and the ship takes more damage, it discharges on its own: a rift explosion centered on your ship, 2,000 energy in a 500 radius, which hits you at half strength.

**Player agency**
- Tank, then dump. A brawler that wants to be hit, with a timing game on when to fire.

**Downside**
- No damage unless you've been taking hits.
- Overflow blows up in your face, and at the worst possible moment, since you were already taking heavy damage.

**Visual and sound ideas**
- A dark violet shimmer builds around the ship's hull as the bank fills, and the weapon's glow fills like a gauge.
- The shot is a black sphere with a lightning rim.
- Sound: a hum that rises in pitch as the bank fills, and a release like reversed thunder.

---

### D6. Tenebrous Expulsor

**Large missile · 16 OP · Thematic · Implemented** (`sw_expulsor`, Exceptional tier)

> **In-game description**
>
> When a Shrouded Maelstrom is pressed, it exhales. What comes out is part energy and part mass and part something the instruments decline to name, and inside it sensors go dim and every targeting solution falls short. The Expulsor is a pressure vessel full of that exhalation and a crude valve for letting it out. The valve is the part that was built by human hands, and it shows.
>
> *Tri-Tachyon field report: "Inside the cloud the gunnery computer is not wrong, exactly. It simply refuses to believe anything is further away than it can see."*

**Tooltip:** Bursts into a cloud where you aim. Every ship inside, friend or foe, has shorter weapon range and sensor range and takes slow damage.

**Design note (mllhild):** blinding is hard to code, so the cloud reduces sensor range and weapon range instead. That replaces the first draft's "can't be targeted from outside", extra spread and lost missile locks.

**Stats**
- Range 1,500 (unguided canister, 450 speed, 4 s of fuel), 2 ammo, no reload. 200 energy if the canister hits something directly.
- Cloud radius 700, lasts 15 seconds, deals 50 energy per second to everything inside.

**Mechanics** (`ExpulsorEveryFrame`, `SW_TenebrousCloudPlugin`)
- The canister bursts at the mouse cursor when the player flies the ship, at the current target's position for the AI, or earlier if it hits something, is shot down or runs out of fuel.
- Ships and fighters inside the cloud: ballistic and energy weapon range -30% (beams included), sensor (sight) range -50%. The player's status bar shows "Tenebrous cloud" while inside.
- Everything inside takes 50 energy damage per second as soft flux on shields. Missiles inside take it too, so the cloud slowly thins out missile volleys.
- Overlapping clouds don't stack: a ship is either inside a cloud or not.

**Player agency**
- Cover a retreat, or hide a crippled ally: enemies in the cloud can't reach far out of it.
- Drop it on a long-range gunline to drag their range down to yours.
- Set an ambush: park your brawlers inside, where range matters less, and wait.

**Downside**
- It affects your own ships just as much, and the damage hits everyone inside.
- Missile range isn't reduced, so missile boats ignore most of it.
- Only 2 per battle.

**Visual and sound ideas**
- A churning black ink cloud with faint red lightning flickering inside it. The placeholder uses dark smoke particles with red flickers, the Cluster Torpedo sprite and the Tartarus launcher.
- Sound: a deep, slow churning roar, muffled for the player's ship while inside. The placeholder uses the Black Hole implosion sound when the cloud bursts.

---

## Crossover

### X1. Irreconcilable Differences Cannon

**Medium ballistic · 12 OP · Silly**

> **In-game description**
>
> Threat fragments do not survive near Shrouded technology. Nobody knows why, but everyone who has tried mounting both on a single hull knows that it is so, and has the repair bills to prove it. An ordnance engineer, since promoted, reasoned that a reaction this reliable ought to be a weapon. Each shell carries one of each, kept apart by a thin ceramic wall and the fervent hopes of the loading crew.
>
> Most of the time, the wall breaks when the shell hits the target. Most of the time.

**Tooltip:** Big explosion on impact. Small chance to detonate in the breech, higher after taking EMP damage.

**Stats (rough)**
- Range 800, 1 shot every 3 seconds, 800 HE plus 800 energy in a 250 radius.
- Flux 600 per shot.
- Compared to vanilla: much more burst than a Heavy Mortar or a Heavy Blaster, with area damage.

**Mechanics and downside**
- Each shot has a 3% chance to detonate in the breech: the weapon is disabled and the firing ship takes 500 energy damage at the mount.
- EMP damage to the weapon raises that chance to 10% for the next 5 seconds.
- The explosion hits allies.

**Visual and sound ideas**
- The shell has two glowing halves, grey-green and black-violet, that visibly strain toward each other in flight.
- The impact is a two-color shockwave that collapses inward before it blows outward.
- Sound: a high whine as the two halves strain, then a deep, dissonant blast.

---

## Open questions

- **How players get them.** The mod's other weapons come from markets, bounties and rarity tiers. These could fit naturally as rare drops from Threat and Dweller fleets, or as bounties against new abyssal special fleets.
- **Silly vs. serious.** Some drafts are jokes on purpose (Octocoil, Denyance Projector, Irreconcilable Differences Cannon, the Lure's optional Tendril). Pick which ones to keep as they are, which to tone down, and which to drop.
- **Luddic reaction.** The vanilla Shrouded hullmods cost reputation with the Luddic Church and Path. The Dweller weapons could carry the same penalty, which would be a downside that lives outside combat.
- **Friendly fire.** Several drafts hit allies. That ties into the open friendly-fire question in [design suggestions](../content/superweapons/design-suggestions.md#bugs-fixed-for-26); whichever way it goes, the tooltip should say it.
- **Rarity tiers.** A first guess: T3, T6, D3, D4 and X1 as Rare or Ultra Rare; T1, T2, T4, T5, D2, D5 and D6 as Exceptional or Mythic; D1 as Legendary.

## Sources

Starsector wiki pages for 0.98a, read on 2026-12-09:
[Threat](https://starsector.wiki.gg/wiki/Threat),
[Shrouded Dweller](https://starsector.wiki.gg/wiki/Shrouded_Dweller),
[Voltaic Discharge](https://starsector.wiki.gg/wiki/Voltaic_Discharge),
[Swarm Launcher](https://starsector.wiki.gg/wiki/Swarm_Launcher),
[Neoferric Quadcoil](https://starsector.wiki.gg/wiki/Neoferric_Quadcoil),
[Voidblaster](https://starsector.wiki.gg/wiki/Voidblaster),
[Defabrication Swarm](https://starsector.wiki.gg/wiki/Defabrication_Swarm),
[Fragment Swarm](https://starsector.wiki.gg/wiki/Fragment_Swarm),
[Fabricator Unit](https://starsector.wiki.gg/wiki/Fabricator_Unit),
[Pseudoparticle Jet](https://starsector.wiki.gg/wiki/Pseudoparticle_Jet),
[Rift Lightning](https://starsector.wiki.gg/wiki/Rift_Lightning),
[Inimical Emanation](https://starsector.wiki.gg/wiki/Inimical_Emanation),
[Abyssal Glare](https://starsector.wiki.gg/wiki/Abyssal_Glare),
[Hungering Rift](https://starsector.wiki.gg/wiki/Hungering_Rift),
[Churning Locus](https://starsector.wiki.gg/wiki/Churning_Locus),
[Shrouded Lens (hullmod)](https://starsector.wiki.gg/wiki/Shrouded_Lens_(hullmod)),
[Shrouded Mantle](https://starsector.wiki.gg/wiki/Shrouded_Mantle),
[Hullmod list](https://starsector.wiki.gg/wiki/Hullmod).
