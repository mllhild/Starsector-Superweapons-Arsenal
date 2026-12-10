# Design suggestions

Ideas for making each weapon more fun to use, better balanced and better looking in combat. Apart from the [bug fixes](#bugs-fixed-for-31) and the three new weapons added for 3.1 (Autophagic Mass Driver, Neoferric Octocoil, Tenebrous Expulsor), nothing here is implemented: these are proposals for 3.1 and later, written from the 3.0 data files and the Java scripts in `src/`. Each weapon's entry in [Weapons](weapons.md) links to its section here.

> **Note:** this review was written before the 3.1 tier rename ([#12](https://github.com/mllhild/Starsector-Superweapons-Arsenal/issues/12)) and OP cut ([#13](https://github.com/mllhild/Starsector-Superweapons-Arsenal/issues/13)). The section headings and OP figures below use the old tiers (Rare, Ultra Rare, Exceptional, Mythic, Legendary, Syndicate Refit) and old OP values. Current tiers and OP are in [Weapons](weapons.md).

The suggestions follow three rules for the mod:

1. **Ordnance points are a poor balancing lever.** A 45 or 50 OP weapon mostly makes a ship worse at everything else, which isn't fun. Cost should come from how the weapon plays instead.
2. **Superweapons should beat vanilla weapons, but carry a real downside.** A downside is something the player feels and plays around in combat: heavy flux, a charge-up, self-damage, friendly fire, being locked in place, limited ammo.
3. **These weapons are for the player, not for NPC fleets.** An effect that rewards timing, aim or positioning is worth more than strict balance, even if the AI can't use it well.

## Across all weapons

### OP costs

Vanilla large weapons cost 14 to 30 OP (Pilum 14, Hellbore 16, Locust 18, Squall 20, Tachyon Lance 25, Gauss Cannon 25, Cyclone 26, Storm Needler 28, Plasma Cannon 30). In 3.0 the superweapons cost 30 to 50 OP, and the rarest ones cost the most, so the best finds are also the hardest to fit.

Suggestion: keep every large superweapon between **20 and 30 OP**, at or just above the vanilla weapon it replaces, and stop scaling OP with rarity. The weapon's power should be paid for by the downsides listed below. The suggested values are in this table.

| Weapon | OP now | Suggested | Main downside to lean on instead |
|---|---|---|---|
| Tartarus LRM Launcher | 36 | 22 | Slow missiles that can be shot down, long cooldown |
| Terror MRM Battery | 30 | 24 | Unguided, finite ammo |
| X9 Prism Driver | 32 | 26 | Huge flux per burst |
| Xatrix Tesla Coil (medium) | 20 | 12 | Arcs cost flux (new) |
| Supercharged Fusion Beam | 35 | 26 | Short range, heat build-up (new) |
| MX Gauss Cannon | 30 | 24 | Weak at close range |
| Photon Lens | 38 | 26 | Slow refire, damage needs follow-up |
| Light Spear Accelerator | 40 | 26 | Charge-up, shards can hit friends |
| Devastator Lance | 35 | 26 | Self-damage |
| Electromagnetic Railgun | 30 | 26 | Long refire, overpenetration hits friends (new) |
| Hyperpulse Repeater | 30 | 24 | Heat build-up (new) |
| NovaX Defense System | 30 | 22 | Ammo, flak hits friendly fighters |
| Phalanx Particle Cannon | 40 | 28 | Splash hits everyone, including you |
| Plasma Storm | 45 | 28 | 17,000 flux per volley |
| BFG-Ultra | 40 | 30 | 15,000 flux, 30 s cycle, slow shot |
| GR-890 Black Hole Generator | 45 | 30 | Locked in place while charging, pulls you in too |
| XC-T45 Supernova Launcher | 45 | 30 | Ammo, friendly fire |
| WM-70 Reflective Shield | 30 | 20 | Uses a large slot for no direct damage |
| XC-T61 Cluster Torpedo | 50 | 30 | One shot per battle, huge friendly-fire zone |
| Lightning Storm Generator | 45 | 30 | Ammo, 60 s cycle, storm hits allies |
| Positron Lens | 38 | 26 | Slow refire |
| Z950 Flash | 40 | 28 | Long refire, overpenetration (new) |
| Annihilator Hyperlance | 40 | 30 | Blast hits allies and, at close range, you |

### Bugs fixed for 3.1

These came up while reading the code and are now fixed in `src/` and `weapon_data.csv`. They changed how strong the weapons really were, so the numbers should be retested in game before any tuning. The jar must be rebuilt for the Java fixes to take effect (see [building](../building.md)).

- **Splash lists that were never cleared.** `PhalanxOnHit`, `SupernovaOnHit`, `PlasmaseekerOnHit` and `TartarusOnHitEffect` added every ship caught in a splash to a list field and never cleared it. Starsector shares one on-hit plugin object per projectile type, so each new hit also arced (at unlimited range) to every ship splashed earlier in the battle. The Plasma Storm, with 12 shots per volley, was hit hardest. The lists are now created fresh for each hit (the Prism discharge lists too).
- **Piercing damage depended on frame rate.** `SW_PiercingProjectileBehaviour` dealt a tick of damage every frame, so the Railgun, Light Spear shards and Z950 Flash dealt about 20% more damage at 144 FPS than at 60. Damage is now dealt by distance travelled: 100% of the projectile's damage per 150 units, which is what the tooltips say and what 60 FPS gave before.
- **Black Hole timing depended on frame rate.** The singularity used two nested timers that only lined up every 0.15 s at 60 FPS, so at higher frame rates it lasted longer and ticked slower. It now ticks every 0.15 s of game time, matching the old 60 FPS behavior (about 20 s, up to about 3,300 damage per second at the center).
- **Black Hole hit its own ship.** The beam reaches 1,000 and the implosion radius is 2,000, so the firing ship was always inside its own implosion and gravitational damage. The firing ship now takes no damage from either; it is still pulled. Allies are still hit.
- **One-time flags in beam plugins.** Prism (`triggered`), Black Hole (`Implode`, `fired`) and Annihilator (`blast`, `fullCharge`, `flag`) set a flag on the first shot and never reset it. If the game reuses the beam plugin between shots, the discharge, implosion or blast (and the Black Hole's movement lock) only happened on the first shot of a battle. They now reset at the start of each new charge-up.
- **Tesla Coil and Lightning Storm ally checks** used `!ship.isAlly()` (the firing ship) where the target was meant. Coils on allied ships never zapped anything, and coils on enemy ships ignored your allies. Both now rely on the owner check only.
- **Finished lightning storms** stayed in the storm list until the next battle. They are now removed when they end.
- **Tooltip numbers now match the code:** Black Hole implosion 8,000 (was 5,000) and gravity up to 3,300/s (was 2,000); Prism discharge 24% per target (was 40%); Gauss reaches 150% only after 2,000 units of travel, about 131% at its base range; Devastator's bonus is +30% on every hit once fully charged (was "+25% on shields").

Still open: friendly fire is inconsistent. Phalanx, Plasma Storm, Supernova sub-charges, Tartarus, Black Hole, Annihilator, Lightning Storm and the Cluster Torpedo mines hit allies, while NovaX and Prism filter them out. This is a design choice per weapon; whichever way it goes, say it in the tooltip.

### Visual direction for 3.1

The plan is to bring back the 2.5b sprites. Those sprites are good static art; most of the "in action" improvement can come from effects layered on top, without new sprite work:

- **Charge-up feedback on the weapon itself.** Add a glow sprite on every charge weapon whose alpha follows `weapon.getChargeLevel()` (MagicLib `MagicRender` or a simple decorative glow weapon). The Light Spear, Lightning Storm and Supernova already do muzzle particles; extend that to the Devastator, Black Hole, Annihilator, BFG and Phalanx.
- **GraphicsLib lights.** The mod already depends on GraphicsLib but uses it only for ripple distortion. Attaching a `StandardLight` to projectiles (BFG green, Phalanx orange, Plasma Storm violet, Positron blue) lights up nearby hulls and makes the shots read as dangerous.
- **One color per weapon family.** Photon (violet) and Positron (blue) Lens, Phalanx and Supernova (orange), Tesla Coil and Lightning Storm (pale blue). Debuffs and auras on enemy ships should use the same color, so the player can tell at a glance which effect is active.
- **Telegraph area effects.** A faint ring on the ground showing the radius of the Black Hole, Lightning Storm, Cluster mines and Annihilator blast helps the player avoid hitting their own ships and looks good.

## Rare

### Tartarus LRM Launcher

**Where it stands:** A 3-missile volley of 2,500 energy plus a 400-unit EMP shock (30% energy, 60% EMP to each ship nearby) at 6,000 range. The Pilum, the closest vanilla weapon, costs 14 OP and does a fraction of this. It is far above vanilla, and the 20 s cooldown and slow missiles (330 speed) are real downsides.

**Balance**
- The splash list bug is fixed. The shock still hurts allies within 400 units: add an owner check, or keep it and say so in the tooltip.
- Lower OP to about 22. The slow, shootable missiles and the 20 s cooldown are the cost.
- 48 ammo (16 volleys) is a lot for a long-range weapon; 30 ammo makes the player pick targets.

**Fun / player agency**
- Retargeting: missiles in flight switch to whatever ship the player has currently targeted (the R key). This lets the player "paint" targets from 6,000 units away.
- "Blackout" combo: if the EMP shock fully disables an engine or weapon, show a short status icon on the target so the player sees the payoff.

**Visuals**
- Blue expanding shockwave ring on impact, matching the arc colors already used.
- A long smoke trail with a pale blue tip makes slow missiles easy to follow across the map.

### Terror MRM Battery

**Where it stands:** 8 unguided 1,400 HE torpedoes (11,200 per volley) every 15 s, 80 ammo. A Cyclone Reaper (26 OP) fires 4 guided Reapers. The Terror has no script, so it is a pure stat upgrade with no identity of its own.

**Balance**
- Fine in power. Lower OP to about 24 and keep the cost in the finite ammo and the fact that the torpedoes are unguided.

**Fun / player agency**
- Fire the volley as a fan whose width narrows the longer the player holds the trigger before release: a wide fan for frigate swarms, a tight line for capitals.
- Armor shredding: each torpedo that hits the same armor cell within a second deals +10% more. This rewards close-range point-blank volleys, which matches the "terror" name.

**Visuals**
- Staggered launch flashes from separate tubes on the 2.5b sprite, plus a short screen shake on the first launch.
- Red-orange exhaust and a bright hot-white flash on impact to tell them apart from vanilla Reapers.

### X9 Prism Driver

**Where it stands:** A 0.3 s burst beam at 3,095 DPS with a discharge that arcs to up to 5 nearby enemies. It costs 7,700 flux per second of firing, the worst flux efficiency in the mod, which is already a fitting downside.

**Balance**
- The tooltip now says the true 24% per target. Raising it to 30% would be a reasonable buff.
- Lower OP to about 26; the flux cost does the balancing.

**Fun / player agency**
- Chain refraction: instead of all arcs leaving from the impact point, each arc jumps to the next closest enemy (up to 5 jumps), losing 15% per jump. Positioning the beam inside a cluster of frigates then pays off visibly.
- Overcharge: if the player fires while above 50% hard flux, the discharge hits one extra target, but the weapon jams for a few seconds afterwards.

**Visuals**
- The name begs for a prism split: draw the discharge as 5 thin `MagicFakeBeam` rays in slightly different colors (a spectrum) rather than plain EMP arcs.
- A bright lens flare at the impact point when the discharge triggers.

### Xatrix Tesla Coil

**Where it stands:** Medium, 20 OP. Four 100-damage arcs every 0.3 s (about 1,300 PD DPS) in a full 360° circle, zero flux cost, can't be disabled, works while venting, and also gives +5% flux capacity and dissipation and -25% EMP taken per coil. It is a strong PD weapon with no downside at all, which breaks rule 2. The Lightning Storm synergy is a great build-around idea.

**Balance**
- Give the arcs a cost: each arc generates 25 soft flux. The coil is then still free when idle but costs something when it works hard against a missile swarm.
- Lower OP to about 12. With a flux cost the coil no longer needs a high OP price.

**Fun / player agency**
- Lightning rod: the more flux the ship has, the more arcs per pulse (4 at 0% up to 8 at 100% flux). High flux becomes a moment of strength instead of only danger.
- Vent discharge: when the player vents, every coil releases one big arc at the nearest enemy ship. This rewards actively venting at the right moment.

**Visuals**
- With 2 or more coils on one ship, draw idle arcs between the coils. It shows the Lightning Storm synergy without reading the tooltip.
- A slowly pulsing blue glow on the coil sprite, brighter as flux rises if the lightning-rod idea is used.

## Ultra Rare

### Supercharged Fusion Beam

**Where it stands:** A continuous 1,250 DPS hard-flux beam that uses the vanilla Tachyon Lance arc effect. A Tachyon Lance does 1,500 DPS but only in bursts; this one never stops. It costs 2,000 flux per second and has only 800 range.

**Balance**
- Fine in power. Lower OP to about 26 and let the short range and flux cost be the price.

**Fun / player agency**
- Heat build-up: damage and width ramp up the longer the beam stays on target (up to +50% after 5 s). Above that it overheats: the weapon disables itself for 8 s. The player chooses when to let go.
- Combined with the arcs this makes long, dramatic burns that end with a choice, which fits "without any regard to power consumption".

**Visuals**
- Shift the beam color from pale blue to white-hot as heat builds, and add heat haze (GraphicsLib ripple) at the muzzle.
- When it overheats, a puff of venting gas and sparks from the weapon.

### MX Gauss Cannon

**Where it stands:** 660 HE that gains damage and a kinetic blast as the slug flies. At its real range of 1,250 it reaches about 131% damage (about 865 HE plus about 540 kinetic), not the 150% in the tooltip. Next to the vanilla Gauss Cannon (25 OP) it is only modestly better and is the weakest weapon in the mod.

**Balance**
- Scale bonus damage by distance travelled divided by weapon range instead of by elapsed time, so the tooltip's 150% is reached at max range on every ship and with every range modifier.
- Raise base damage to about 900 and lower OP to about 24. It should feel like the best sniper in the game.

**Fun / player agency**
- Sweet spot: hits in the last 20% of range deal a "perfect shot" crit (ignores 50% of armor) with a distinct sound. That rewards kiting and holding distance, exactly what its description promises.

**Visuals**
- A trail that grows longer and hotter (orange to white) as the slug travels, so the player can see the damage ramp.
- The impact explosion already scales with distance; add a bright flash and a ring for sweet-spot hits.

### Photon Lens

**Where it stands:** 3,200 kinetic plus 1,000 EMP every 7 s, and a 10 s debuff: +30% kinetic damage on shields, +100% kinetic on armor and hull. The debuff makes kinetic weapons good against armor, which is a strong fleet-support identity.

**Balance**
- Power is fine. Lower OP to about 26.
- The 4,200 flux per shot is the main cost; keep it.

**Fun / player agency**
- Let the debuff stack with the Positron Lens: a target with both debuffs gets "Destabilized" (an extra +15% to all damage). Owning both lenses becomes a fun combo for the player.
- Show the debuff on the enemy ship, not only on the player's own status bar, so the player knows when to fire the follow-up.

**Visuals**
- A violet shimmer on the debuffed ship's hull (an overlay with `MagicRender` or jitter), fading as the 10 s run out.
- A short light-bending ripple where the projectile hits a shield.

### Autophagic Mass Driver

**Where it stands:** New in 3.1, from the [Threat and Dweller drafts](../ideas/threat-and-dweller-superweapons.md#t6-autophagic-mass-driver). 300 kinetic twice a second at 900 range, 18 OP. It carries a 30-round magazine and no reserve: an empty magazine refills at once by taking a flat 500 hull from the firing ship. There is no safety cutoff: a player who keeps firing can destroy their own ship. A flat cost means it hurts a destroyer far more than a capital, so it belongs on big hulls.

**Things to watch in testing**
- Whether 500 hull per magazine is felt on a cruiser, and whether it is a non-issue on a capital with hull repair.
- Expanded Magazines raises the magazine size but not the cost, which makes each reload cheaper per shot. That's fine as a build choice.

**Visuals**
- Own sprite: a turret ringed with plating strips that peel into the breech on reload. Placeholder now uses the Railgun sprite.

## Exceptional

### Light Spear Accelerator

**Where it stands:** 3,000 energy after a 1.5 s charge, then 5 piercing shards of 1,500 each. Hitting a big ship from the front sends shards through anything behind it. 6,000 flux per shot. Strong, with a real charge-up downside.

**Balance**
- Lower OP to about 26.
- The shards' pierce damage is spawned with `canDamageSource` set to true, so shards that cross the firing ship hurt it. Keep that as a downside and say so in the tooltip, or turn it off.

**Fun / player agency**
- Aimed shatter: the shard cone points toward the mouse cursor instead of the projectile's direction, so a skilled player can spray shards into a second target behind the first one.

**Visuals**
- Glass-like crystal shards with a short afterimage trail instead of plain projectiles.
- A crack-shaped flash on the hit point, with a bright sound tied to the shatter.

### Devastator Lance

**Where it stands:** A 1.8 s burst beam at about 4,000 DPS at full charge with shield-piercing arcs on shields and heavy EMP on hull, and a 15% self-damage backlash. Self-damage is exactly the kind of downside the mod wants.

**Balance**
- The +30% bonus applies to every hit (the tooltip now says so). Limiting it to shield hits would make the shield-breaker role clearer.
- Lower OP to about 26; the backlash is the price.

**Fun / player agency**
- Backlash control: self-damage goes to the shield (as hard flux) if shields are up and to armor if they are down. The player decides which one pays.
- Cut-off: if the player releases fire early (after charge-up), the backlash is skipped but the shot deals half damage.

**Visuals**
- Self-arcs that crawl back along the ship's hull from the weapon, so the backlash is visible.
- Beam widens in pulses during the 1.5 s charge-up, with the charge sound already in place.

### Electromagnetic Railgun

**Where it stands:** 3,000 energy, piercing through everything in a line at 5,000 speed, every 8 s. A good capital killer. Its only downside is flux (4,000 per shot).

**Balance**
- Add overpenetration friendly fire: the shot doesn't stop, so allies behind the target get hit too. This adds a real positioning downside.
- Lower OP to about 26.

**Fun / player agency**
- Line-up bonus: each ship pierced adds 20% damage to the next one. Lining up an enemy formation becomes the skill shot it already wants to be.

**Visuals**
- A thin ionized trail that stays on screen for a second along the whole path, with small arcs crawling along it.
- A heavy recoil and muzzle shockwave (the ship gets a small push backwards).

### Hyperpulse Repeater

**Where it stands:** 200 energy every 0.2 s (1,000 DPS) at 800 range, 0.9 flux per damage, can't be disabled. Simply much better than the Autopulse Laser (20 OP). It has no downside and no mechanic.

**Balance**
- Add a heat mechanic: fire rate starts at half and spins up to full over 3 s of firing. At full speed it overheats after 6 s and the weapon cools down for 4 s.
- Lower OP to about 24.

**Fun / player agency**
- The spin-up and overheat give the player bursts to manage, instead of a weapon that just runs.

**Visuals**
- A muzzle glow that goes from blue to white as it heats up, and visible vent steam when it overheats.
- Alternating muzzle flashes if the 2.5b sprite has more than one barrel.

### NovaX Defense System

**Where it stands:** Proximity flak missiles that deal 1,250 fragmentation in a 250 radius, 30 ammo that regenerates 1 per second, 0.5 s refire. It erases missiles and fighters. The vanilla Locust (18 OP) is much weaker. It is the strongest PD weapon in the mod and has almost no downside.

**Balance**
- Slow ammo regeneration to 1 every 3 s so a long fight can drain it.
- The flak explosion hits friendly fighters; keep that and say so in the tooltip.
- Lower OP to about 22.

**Fun / player agency**
- Manual mode: when the player aims at a ship themselves (not autofire), the missiles skip proximity and hit the ship for full damage. This gives a choice between PD and anti-ship use.

**Visuals**
- Dark gray flak puffs that stay a second after the explosion, like old flak.
- Small missile trails with a red light so the player can follow the swarm.

### Neoferric Octocoil

**Where it stands:** New in 3.1, from the [Threat and Dweller drafts](../ideas/threat-and-dweller-superweapons.md#t2-neoferric-octocoil). A 16-shell burst of 250 HE over 1.6 s, refire 6 s, 1,000 range, 24 OP. Each shell pushes the firing ship backwards with a flat impulse (12,000, that is, speed change = 12,000 / ship mass), so the recoil is large on small ships and small on capitals. Off-centre mounts spin the ship. Turn rate is halved while it fires.

**Things to watch in testing**
- Whether a destroyer flying backwards at full burst is fun or just annoying. The single number to tune is `IMPULSE_PER_SHOT` in `OctocoilEveryFrame`.
- How the AI copes with being shoved around.

**Visuals**
- Own sprite with eight barrels in a rolling ripple. Placeholder uses the Gauss Cannon sprite.

### Tenebrous Expulsor

**Where it stands:** New in 3.1, from the [Threat and Dweller drafts](../ideas/threat-and-dweller-superweapons.md#d6-tenebrous-expulsor). 2 canisters, 16 OP. Each bursts into a 700-unit cloud for 15 s: at the cursor for the player, at the target for the AI, or earlier on a hit or when shot down. Every ship inside, friend or foe, gets -30% ballistic and energy weapon range and -50% sensor range and takes 50 energy damage per second (soft flux on shields). Missiles inside take the damage too. Overlapping clouds don't stack.

**Things to watch in testing**
- Missile weapon range isn't reduced. Missiles fired from inside are unaffected, which may be fine for a missile weapon.
- Whether 50 damage per second is worth keeping. Against armor it barely scratches; it mostly pressures shields, fighters and missiles.

**Visuals**
- A darker, churning cloud with real lightning arcs; the placeholder uses dark smoke particles and red flickers.

## Mythic

### Phalanx Particle Cannon

**Where it stands:** 2 × 3,300 energy shots, each exploding in a 350 radius for full damage to every ship, missile and fighter, every 10 s. The splash hits allies and the firing ship (the tooltip says "cautious when firing at point blank"), which is a good downside.

**Balance**
- Retest after the splash list fix before changing numbers; it was much stronger than intended before.
- Lower OP to about 28; friendly fire and 4,500 flux per shot do the balancing.

**Fun / player agency**
- Remote detonation: firing again while a charge is in flight detonates it early. The player can burst it next to a fighter swarm or a dodging frigate.

**Visuals**
- A pulsing orange corona on the charged sphere and a GraphicsLib light that lights up hulls as it passes.
- An expanding shockwave ring that matches the 350 radius, so players learn how close is too close.

### Plasma Storm

**Where it stands:** 12 homing plasma charges of 1,430 energy each (17,160 per volley), each with a small splash, every 14 s. It costs 17,160 flux per volley, which is huge.

**Balance**
- Retest after the splash list fix: before it, every hit also arced full damage to each ship splashed earlier, so it got far stronger the longer a battle lasted.
- Lower OP to about 28; the flux cost is the downside.

**Fun / player agency**
- Swarm control: while the player holds the fire button, charges circle the ship as a shield that intercepts missiles; on release they all launch at the target. This turns the weapon into a timing tool.

**Visuals**
- Violet trails that bend visibly when the charges retarget.
- A small violet light on each charge, so a volley lights up the battlefield.

### BFG-Ultra

**Where it stands:** A slow 12,000 energy charge that, while flying, hits every enemy within 1,000 units for about 1,800 energy per second (about 6,500 each during its flight) plus the impact. It costs 15,000 flux per shot and has a 30 s cycle. It is the iconic weapon of the mod; the downsides (flux spike, slow shot, long cycle) fit well.

**Balance**
- Fine as it is. Lower OP to about 30.
- It only hits enemies; that's fine for the "big green ball" fantasy.

**Fun / player agency**
- Remote detonation: refiring makes the charge burst immediately, releasing the remaining aura damage as a single hit. The player chooses between a long-burning aura and a big instant explosion.

**Visuals**
- A strong green GraphicsLib light on the projectile and a short green radiation glow on hulls that get hit.
- A screen-wide flash and a sound that carries across the map at impact; this is the weapon people should remember.

## Legendary

### GR-890 Black Hole Generator

**Where it stands:** After 5.6 s of charging (the ship can't move or turn meanwhile), it implodes for up to 8,000 fragmentation in a 2,000 radius and leaves a singularity that pulls and damages everything within 1,800 for about 20 s. All damage hits every ship including allies; the firing ship is pulled but (since the 3.1 fix) takes no damage.

**Balance**
- Optionally shrink the pull radius to about 1,200 to 1,400, so the firing ship is only dragged in when it fires at close range. That makes the pull a positioning risk instead of a given.
- The tooltip mentions "insufficient energy prevents the black hole from forming", but there is no such check in the code. Either add one (e.g. not enough flux capacity left to fire) or remove the line.
- Lower OP to about 30; being locked in place is a big enough price.

**Fun / player agency**
- Early collapse: firing again while the singularity is active collapses it at once, dealing its remaining damage as one burst and throwing everything outwards. Crowd control turns into a combo finisher.

**Visuals**
- A permanent dark lensing ripple at the center (GraphicsLib distortion) and an accretion disk ring that spins faster as the singularity weakens.
- The radius ring telegraph so allies know where not to fly.

### XC-T45 Supernova Launcher

**Where it stands:** A 16,500 energy torpedo that bursts into 20 Phalanx charges (3,300 each with 350 splash) near an enemy, 12 ammo, 20 s cycle, 1,600 range. It can break a whole formation at the start of a fight. Friendly fire and ammo are the downsides; there is no flux cost.

**Balance**
- Lower ammo to 6 and OP to about 30. Ammo is the natural cost here.

**Fun / player agency**
- Manual burst: refiring detonates the torpedo where it is, so the player can burst it in front of a formation instead of waiting for proximity.

**Visuals**
- The idle muzzle arcs are a nice touch; add a slow-pulsing orange core on the 2.5b sprite.
- On burst, a star-shaped flash and the 20 charges spreading with short trails.

### WM-70 Reflective Shield

**Where it stands:** Takes a large slot to give the ship's shield a reflection: projectiles that touch it are copied and sent back at 120% damage (the original still hits the shield). It only works in turret slots. It is the most fun idea in the mod: a weapon that gets stronger the harder the enemy hits.

**Balance**
- Lower OP to about 20. Giving up a large weapon slot is the real cost.
- Optional downside: each reflection costs 10% of the reflected damage as extra hard flux, so heavy fire still pressures the shield.

**Fun / player agency**
- Reflect toward the cursor: reflected shots aim at the mouse (or the current target) instead of straight back, so the player can redirect a broadside into a different ship.

**Visuals**
- A hexagon ripple on the shield where each projectile is reflected, and reflected shots tinted the shield's color.

### XC-T61 Cluster Torpedo

**Where it stands:** One torpedo per battle (50 OP, the highest in the mod). It splits into 18 mines that each deal 6,000 to 15,000 kinetic in a 750 radius. A capital in the middle can take well over 100,000 damage, and so can any ally or the firing ship. 50 OP for a single shot per battle is the clearest case of rule 1.

**Balance**
- Lower OP to about 30. A single shot per battle with this much friendly fire is already a heavy price.
- Optionally allow 1 reload after 120 s so it isn't dead weight in long fights.

**Fun / player agency**
- The "nuke button" fantasy is great. Add a manual detonation: refire detonates the torpedo where it is instead of waiting 5 s.
- A warning before the mines blow, so the player can still pull their own ships out.

**Visuals**
- Mines blinking faster as they near detonation, with the 750 radius drawn as a faint red ring.
- Staggered detonations with a short screen shake each, building up to the last one.

### Lightning Storm Generator

**Where it stands:** After a 4 s charge it fires a sphere that becomes a 2,000-radius storm for 10 s, striking random ships with 2,000-damage arcs about 10 times per second. Each Tesla Coil on the ship adds 25% radius, duration and strike rate, up to 4 coils (4,000 radius, 20 s). The storm hits allies and the firing ship. 5 ammo, 60 s cycle, 15,000 flux. The Tesla Coil synergy is one of the most fun build-arounds in the mod.

**Balance**
- Lower OP to about 30; the ammo, cycle time and friendly fire are already heavy.

**Fun / player agency**
- Lightning rod: strikes prefer ships with high flux or ships currently venting. The player can set up storms on top of overloaded enemies.
- Ships with Tesla Coils already take less damage; make the firing ship immune if it has 4 coils, as a reward for the full build.

**Visuals**
- A dark, slowly rotating cloud overlay over the storm area (a large `MagicRender` sprite at low alpha), with the radius ring.
- Thunder sounds with a delay that depends on the distance from the camera.

## Syndicate Refit

### Positron Lens

**Where it stands:** 1,750 energy plus a 1,750 HE blast on hit, every 7 s, and a 10 s "ionize" debuff (+20% energy and HE damage taken). It is the energy/HE sister of the Photon Lens. 5,000 flux per shot.

**Balance**
- Fine. Lower OP to about 26.

**Fun / player agency**
- The Photon/Positron combo described under [Photon Lens](#photon-lens).
- Ionize could also slow shield raising speed by 50% while active, giving it a second role.

**Visuals**
- A blue crackle overlay on ionized ships, so the player sees which targets are prepared.

### Z950 Flash

**Where it stands:** A 1,000 energy charge at 5,000 speed that pierces everything and deals each tick as energy, kinetic, HE and fragmentation at once, growing to 130% at max range. It effectively ignores damage-type weaknesses. 5,000 flux per shot, 10 s cycle.

**Balance**
- Add overpenetration friendly fire like the Railgun.
- Lower OP to about 28.

**Fun / player agency**
- Because it scales with distance, add the Gauss "sweet spot" idea: hits in the last 20% of range get a bright flash and +20% damage.

**Visuals**
- The ripple and flash on firing are already strong. Add a rainbow-tinted trail (one color per damage type) that lingers for half a second.

### Annihilator Hyperlance

**Where it stands:** A 2 s burst beam that, while locked on, arcs to random ships within 1,250 units of the hit, and ends with a 10,000 shield-piercing EMP blast in a 1,000 radius. Arcs and blast hit allies and, if the firing ship is closer than 1,000 to the hit point, the firing ship too. 3,500 flux per second.

**Balance**
- Self-hit at close range is a good downside; mention it in the tooltip ("maintaining distance is advised" in the description already hints at it).
- Lower OP to about 30.

**Fun / player agency**
- Hold to overcharge: holding fire after the burst ends (up to 2 s extra) grows the blast radius and damage, but every extra second the firing ship takes some EMP. Risk for reward.

**Visuals**
- The 3,500-size explosion and ripple are already impressive. Add the radius ring telegraph during the beam and a brief white-out flash on the blast.
