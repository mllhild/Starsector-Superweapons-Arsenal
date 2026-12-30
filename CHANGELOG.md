# Changelog

This repository holds two mods, **Superweapons Arsenal** and **Weird and Wicked Arsenal**, each with its own section and version numbers. Newest first. Add entries under the mod's **Unreleased** heading in the same pull request as the change; see [docs/releasing.md](docs/releasing.md#keeping-the-changelog) for the rules.

# Superweapons Arsenal

## Unreleased

## 2.6.0
- **The mod is split in two.** Superweapons Arsenal is back to the weapons it had in 2.5b (23 mountable weapons, 3 hullmods, the Titanium and the bounties), with the fixes and rebalances below. Everything added since moved to the new mod Weird and Wicked Arsenal. Both can be installed together, and neither needs the other.
- **Version number:** 2.6.0 continues from 2.5b, so it is newer than 3.0.0 even though the number is lower. Version Checker will not announce it to players on 3.0.0.
- **Saves:** the mod id and all weapon ids are the same as in 2.5b and 3.0. A save made with a development build that already had the new weapons also needs Weird and Wicked Arsenal enabled.
- Docs: `docs/content/weapons.md` is now a short summary; every weapon has its own page in `docs/content/weapons/` with its stats, code notes and a generated list of the Java classes, sprites and sounds it uses (mod or vanilla), plus tables of shared and unused assets.
- Fixes and changes from #24 (numbers are first guesses for testing):
  - XC-T45 Supernova Launcher is now the **Dweller's Star** (same id, saves keep it): a captive Shrouded Dweller fragment with the Hungering Anchor's look and a roiling Dweller shroud that swells and pulses as it flies. It leaves the launcher at 700 and slows to 120 at max range, and pulls nearby ships toward it. The blast leaves a 1,000-unit field dealing 500 energy damage per second to enemies for 10 seconds. Your ship is repaired by 10% of all damage it deals to enemies, and Shrouded Dweller ships take no damage from it and are repaired instead.
  - XC-T61 Cluster Torpedo: range 2,000; the first batch drops at 1,000 units and then every 500 (still 3 batches), and each batch is 12 mines spread much wider across the path.
  - Electromagnetic Railgun: 1,000 damage per shot, and it deals 60% of it every 150 units across a target.
- Fixes and changes from #22 (numbers are first guesses for testing):
  - Fixed: XC-T61 Cluster Torpedo ammo was pinned to 1, so Expanded Missile Racks and Missile Specialization did nothing. It now drops a 2 x 3 rectangle of mines every 500 units of flight (3 batches); the mines keep some of the torpedo's momentum. A hit on a ship drops no mines and instead deals double damage in 1.5 times the radius.
  - XC-T45 Supernova: no proximity fuse or arming time, explodes on impact or at max range; slower charge and shards; a shockwave that slowly spreads to 5,000 units dealing energy and EMP damage; 1 round; stations take 50%.
- Console Commands support: `sw_AllWeapons [amount]`, `sw_AllShips` and `sw_AllVariants` add every Superweapons weapon (20 each by default), ship (default loadout) or fitted variant to the player fleet. Campaign only; the lists are built at runtime from the mod's own data. Optional: nothing changes without Console Commands.
- Fixes and changes from #18:
  - XC-T61 Cluster Torpedo: its mines are now the vanilla heavy mines that the Doom and the star fortresses lay (stats and look), and they drift slowly towards the nearest enemy ship. The old Cluster Mine sub-munitions are gone.
  - XC-T45 Supernova Launcher: the charge is unguided and slower (450 instead of 750); it arms after 1.7 s instead of 1 s and flies 10 s instead of 6, so the distances stay the same.
- Fixed (#16): most secondary effects never ran.
  - The combat plugins in `data/scripts/plugins` (Cluster Torpedo mines and Supernova split, NovaX proximity burst, BFG shocks, Black Hole pull, Lightning Storm, Light Spear / Railgun / Z950 Flash piercing damage, Photon and Positron debuffs, Reflective Shield) are compiled into the jar, and the game only picks them up from there if `data/config/settings.json` lists them under `plugins`. They are listed now.
  - Null checks for missiles and projectiles without a source ship, now that these plugins run.
- NovaX launch and explosion sounds are much quieter (#16).
- Starsector 0.98.5a: checked against 0.98.5a-RC9 with LazyLib, MagicLib 1.5.6 and GraphicsLib 1.12.1. `gameVersion` is now `0.98.5a-RC9`; the mod loads to the main menu with no errors of its own.
- Fixed a crash on game load: the Titanium's animated glow needs two frames, but `graphics/ships/sw_titanium_glow_01.png` had been moved out to `docs/art/unused-sprites`. It is back in the mod.
- Epsilon Fleet bounty: portrait path pointed at a file that does not exist (`sw_epsilon_ai.png`); it now uses `sw_epsilon.png`.
- Moved four imports off MagicLib's deprecated `data.scripts.util.MagicRender` / `MagicFakeBeam` to `org.magiclib.util`.
- Build scripts compile against the game plus LazyLib, MagicLib and GraphicsLib only, so a class from some other installed mod cannot sneak into the build. `build.sh` now works from Git Bash on Windows.
- Rarity tiers cut from six to three (#12): Rare and Ultra Rare are now **Restricted** (drop rarity 0.6, tech-mining), Exceptional and Mythic are now **Syndicate Refit** (0.4, no tech-mining), Legendary and the old Syndicate Refit are now **Secret Service Relic** (0.2, tech-mining). The old Legendary and Syndicate Refit weapons can now come from tech-mining; the old Exceptional and Mythic ones no longer can.
- Weapon OP cut to two thirds, rounded up, with a hard cap of 30 OP (#13). The XC-T61 Cluster Torpedo (50 OP) would have come out at 34, so it sits at the 30 cap.
- Build scripts: javac now gets `-sourcepath src`, so it no longer tries to compile the `.java` files that GraphicsLib and LazyLib ship inside their jars.
- Epsilon Fleet bounty: the Titanium flagship now has a full loadout (Annihilator Hyperlance, Z950 Flash, Tartarus, Terror, 4 Xatrix Tesla Coils, Heavy Blasters, Heavy Burst Lasers). Before, every slot except the Terror battery was empty.
- Powered Titanium Plates tooltip now shows the real armor regeneration (0.5% of max armor per second, was shown as 0.005%).
- Xatrix Energy Interface hullmod: fixed a string comparison that made it count 0 Tesla Coils outside combat.
- Phalanx, Supernova, Plasma Storm and Tartarus: splash hits no longer pile up over a battle (each hit used to arc to every ship ever splashed before).
- Railgun, Light Spear shards and Z950 Flash: piercing damage no longer depends on frame rate (100% per 150 units travelled).
- GR-890 Black Hole: singularity timing no longer depends on frame rate, and the firing ship no longer takes damage from its own implosion and singularity.
- Prism Driver, Black Hole and Annihilator: discharge, implosion and blast reset for every shot instead of only the first one of a battle.
- Tesla Coil and Lightning Storm: fixed ally checks; finished lightning storms are cleaned up.
- Tooltips for Prism Driver, Gauss Cannon, Devastator Lance and Black Hole now match the real numbers.
- Design suggestions for every weapon in `docs/content/design-suggestions.md`.
- Line endings normalized to match `.gitattributes`.
- Content documentation in `docs/content/`, generated in part by `tools/gen_content_docs.py`.
- Repository reorganized: fixed mod folder name, Java sources in `src/`, build scripts, docs moved out of the shipped mod, Version Checker support, `gameVersion` set to 0.98a-RC8.
- Documentation: rewritten README, guides for building from source and for releasing.

## 3.0 (mllhild)
- Remade all sprites (weapons, projectiles, trails, fx, shields) so the mod could return to the forum. The forum moderators were not satisfied, so 2.5b remains the recommended version for now.

## 2.5b (KindaStrange)
- Fix 002: EM Railgun and Lightning Gun not hitting. Save compatible.
- Fix 003: last bounty causing a saving error. Save compatible, but if you already accepted the bounty you must reset it to fix the flagship captain's personality.

## 1.0 to 2.5 (Mira)
- Original releases.

# Weird and Wicked Arsenal

## Unreleased

## 0.1.0
- **First version**, split off from Superweapons Arsenal: 39 weapons (17 large, 17 medium, 5 small), in the same three rarity tiers plus two Threat Retrofit weapons. The weapon ids did not change (`sw_...`).
- Works without Superweapons Arsenal. The few sprites and sounds the weapons borrowed from it are now copies of their own (`graphics/wwa/`, `sounds/wwa/`), and the scripts live in their own package (`data.scripts.wwa`).
- Console Commands support: `wwa_AllWeapons [amount]` adds every weapon of this mod (20 each by default) to the player fleet.

The entries below are from development, before the split.

- Fixes and changes from #24 (numbers are first guesses for testing):
  - Fixed: the Transit Ram Drive could stop inside another ship's shield and get stuck. It now keeps going until it is clear of shields too (theirs and its own). The extra speed now shrinks with hull size (500 / 250 / 167 / 125 from frigate to capital), and it needs 20 seconds between dashes, with a charge back every 30 seconds.
  - Fixed: the Phase Skimmer Drives could land the ship inside another ship or wreck. They now land at the farthest free spot along the line: past the obstacle if 450 units is enough, in front of it otherwise.
  - Fixed: Carrion Cascade copies hit the wreck they came out of. Carrion Cascade now hits for 500 high explosive and then bursts into a 7,500 fragmentation blast, turns much faster (and copies turn even faster for longer), and wrecks release one copy per 500 max hull.
  - Static Wake rockets zap within 250 / 320 / 420 units (was 130 / 200 / 300). Rift Wake trail is 50% wider.
  - Hungering Anchor: 100% healing.
  - Deep Bore Cannon and Autophagic Mass Driver are now retrofitted Threat weapons ("Threat Retrofit"), with vanilla Threat art and sounds and new descriptions.
- Fixes and changes from #22 (numbers are first guesses for testing):
  - Fixed: adding the Phase Mine Layer crashed the game (its tooltip had more placeholders than values).
  - Fixed: the Transit Ram Drive snapped to the far side of the first ship it met. It now keeps flying through until it reaches open space where it fits, so it can cross a whole cluster of ships.
  - New: Refitted Phase Skimmer Drive (large energy, Syndicate Refit, 2 charges) and Phase Skimmer Drive Core Gun (large energy, Secret Service Relic, 3 charges): skim the ship 450 units like a Phase Skimmer, along its movement or along the gun's aim. Every use turns all soft flux into hard flux and can knock out the ship's own weapons and engines.
  - New: Fanblade Flak Torpedo (medium missile, Restricted, 600 damage, bigger cone). The Fanblade missile now deals 300.
  - Frigate Drop Capsule is now the Derelict Drop Capsule and always drops a Domain Picket drone. New: Remnant Drop Capsule (large missile, Syndicate Refit) drops a Glimmer for 90 seconds.
  - Rift Wake Projector is now a slow, unguided, tough torpedo: Rift Wake Torpedo Rack (small, 4) and Rift Wake Torpedo Launcher (medium, 12), range 1,000. The wake starts clear of your ship, the torpedo glows while laying it, and a ship hit gets a wake patch and a 1,000 EMP burst from every side.
  - Static Wake rockets: slower (450), and they now leave a short blue slowing wake that zaps enemies with weaker EMP.
  - Skipcharge Torpedo is now a medium Reaper launcher (Typhoon frame, 6 unguided Reapers). Skipcharge and Phase Reaper skip 1 s phased / 1 s real, and the torpedo glows bright when phased and dim when not.
  - Mire Field: bright rim on the edge and a green tint on slowed ships.
  - Rebound Driver is now the Rebound Railgun: large, 1,200 range, 600 kinetic rail slug.
  - Neoferric Octocoil and Recoil Hellbore shells shove the ship they hit with half their recoil.
  - Carrion Cascade: 5,000 damage, 400 hitpoints. Kills release one full copy of the torpedo per 1,000 max hull, uncapped, and kills by copies cascade the same way; wrecks over 10,000 hull release them in waves of 10.
  - Hungering Anchor: double damage, 40% healing, brighter and redder.
  - Phase Exciter: hum and purple lightning, and phased ships inside are 40% slower.
- New prototype weapons from the December 2026 brainstorm (details and descriptions in [docs/ideas/brainstorm-2026-12-prototypes.md](docs/ideas/brainstorm-2026-12-prototypes.md)). Numbers are first guesses for testing; sprites and sounds are borrowed from vanilla.
  - Restricted: Flux Bleed Autocannon (medium ballistic), Gravitic Anchor Projector (medium energy), Thermal Lance and Thermal Lance Array (small and medium energy beams), Mirror-Image Decoy Launcher (small missile), Rebound Driver (medium ballistic), Rift Wake Projector (small energy).
  - Syndicate Refit: Phase Shear Lance (large energy beam), Abyssal Tether (medium energy beam), Convulsive Pulse Cannon (medium ballistic), Hungering Anchor (large missile), Phase-Shear Dash Cannon (medium energy), Abyssal Current Projector (large energy beam).
  - Secret Service Relic: Carrion Cascade Torpedo (large missile).
- Fixes and changes from #18:
  - Long Fuse, drop pods, Mire, Phase Exciter and Phase Mine Layer now use your cursor as the aim point when you fly the ship yourself. They used to ignore it, so the Long Fuse always went off at full range.
  - Phase Mine Layer: the blast now also deals 1,500 energy and 1,500 EMP damage (ignoring shields) to every phase ship it catches, and forces the cloak straight to cooldown.
  - Neoferric Octocoil: recoil is 50% stronger.
  - New: Neoferric Recoil Hellbore (large ballistic, Syndicate Refit): a vanilla Hellbore Cannon whose every shot carries the recoil of a whole Octocoil burst.
  - New: Phase Reaper Torpedo (small missile, Syndicate Refit): a Reaper that skips in and out of phase as it flies; if it rematerializes inside a hull it detonates there, ignoring shields.
  - Autophagic Mass Driver: 600 damage per shot (was 300), 1 s between shots (was 0.5), 20-round magazine (was 30).
  - Deep Bore Cannon: the bore now eats its way through the hull at 200 units per second instead of all at once.
- Fixed (#16): `onFireEffect` moved from the `.wpn` files, where the game ignores it, to the `.proj` files, for the drop pods, Fanblade, Long Fuse, Mire, Phase Exciter, Phase Mine Layer, Skipcharge, Static Wake and Transit Ram.
- Invictus Breaker Torpedo reworked (#16): a medium missile with a single Reaper-style torpedo, 4,000 HE. A hit on armor or hull plants a second charge that goes off after one second for another 2,000 HE and 50% of the target's maximum hull. Double the Reaper's hitpoints, same range, 75% of its speed. Uses the Reaper sprite for now. 10 OP.
- Neoferric Octocoil fires 8 shells per burst instead of 16 (#16).
- Squadron Drop Pod always deploys a Talon wing (#16).
- New weapons from the Threat and Shrouded Dweller drafts (placeholder sprites and sounds, needs in-game testing):
  - Neoferric Octocoil (large ballistic, Syndicate Refit): 8-shell HE burst whose recoil shoves the firing ship backwards, much harder on light hulls.
  - Autophagic Mass Driver (large ballistic, Restricted): reloads by eating a flat 500 hull, so it suits larger ships. No safety cutoff: firing on an empty hull destroys the ship.
  - Tenebrous Expulsor (large missile, Syndicate Refit): a cloud that cuts weapon and sensor range for every ship inside it, friend or foe.
- 15 new weapons from the idea notes in `docs/ideas/` (borrowed vanilla sprites and sounds, needs in-game testing; drafts in `docs/ideas/idea-notes-superweapons.md`):
  - Invictus Breaker Torpedo (medium missile, Syndicate Refit): see the rework above.
  - Static Wake Rocket Pod, Rack and Battery (small, medium, large missile, Restricted): unguided rockets that zap enemy missiles and fighters they pass and scramble enemy ships' targeting.
  - Deep Bore Cannon (large ballistic, Syndicate Refit): bores along the target's length, 250 HE every 50 units; on shields it detonates on the plating behind.
  - Transit Ram Drive (medium energy, Syndicate Refit): dash forward and pass through the first ship you meet, damaging every enemy on the line; 20% self-damage.
  - Squadron Drop Pod (medium missile, Restricted) and Frigate Drop Capsule (large missile, Syndicate Refit): deploy a Talon wing or a random frigate for 45 or 60 seconds.
  - Accretion Driver (large ballistic, Restricted): 25% damage at the muzzle up to 200% at 2,000 units.
  - Long Fuse Siege Rocket (large missile, Syndicate Refit): 5,000 HE blast exactly at the aim distance, a dud if it hits anything earlier; hits your own ships.
  - Fanblade Flak Missile (medium missile, Restricted): 700-unit cone of flak, hits fighters of both sides.
  - Phase Exciter (medium energy, Restricted): field that triples phase cooldown and raises phase flux cost, friend or foe.
  - Phase Mine Layer (medium missile, Syndicate Refit): mines in phase space that overload any phase ship nearby when a phased ship sets them off.
  - Skipcharge Torpedo (medium missile, Syndicate Refit): skips in and out of phase; 3,000 HE ignoring shields if it rematerializes inside a hull.
  - Mire Field Missile (medium missile, Restricted): field that halves speed and locks movement systems for everyone inside.
