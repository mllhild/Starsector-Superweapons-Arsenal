# Changelog

Newest first. Add entries under **Unreleased** in the same pull request as the change; see [docs/releasing.md](docs/releasing.md#keeping-the-changelog) for the rules.

## Unreleased (3.1, planned)
- Starsector 0.98.5a: checked against 0.98.5a-RC9 with LazyLib, MagicLib 1.5.6 and GraphicsLib 1.12.1. `gameVersion` is now `0.98.5a-RC9`; the mod loads to the main menu with no errors of its own.
- Fixed a crash on game load: the Titanium's animated glow needs two frames, but `graphics/ships/sw_titanium_glow_01.png` had been moved out to `docs/art/unused-sprites`. It is back in the mod.
- Epsilon Fleet bounty: portrait path pointed at a file that does not exist (`sw_epsilon_ai.png`); it now uses `sw_epsilon.png`.
- Moved four imports off MagicLib's deprecated `data.scripts.util.MagicRender` / `MagicFakeBeam` to `org.magiclib.util`.
- Build scripts compile against the game plus LazyLib, MagicLib and GraphicsLib only, so a class from some other installed mod cannot sneak into the build. `build.sh` now works from Git Bash on Windows.
- Bring back the original (2.5b) sprites and expand the weapon roster.
- Rarity tiers cut from six to three (#12): Rare and Ultra Rare are now **Restricted** (drop rarity 0.6, tech-mining), Exceptional and Mythic are now **Syndicate Refit** (0.4, no tech-mining), Legendary and the old Syndicate Refit are now **Secret Service Relic** (0.2, tech-mining). The old Legendary and Syndicate Refit weapons can now come from tech-mining; the old Exceptional and Mythic ones no longer can.
- Weapon OP cut to two thirds, rounded up, with a hard cap of 30 OP (#13). The XC-T61 Cluster Torpedo (50 OP) would have come out at 34, so it sits at the 30 cap.
- New weapons from the Threat and Shrouded Dweller drafts (placeholder sprites and sounds, needs in-game testing):
  - Neoferric Octocoil (large ballistic, Syndicate Refit): 16-shell HE burst whose recoil shoves the firing ship backwards, much harder on light hulls.
  - Autophagic Mass Driver (large ballistic, Restricted): reloads by eating a flat 500 hull, so it suits larger ships. No safety cutoff: firing on an empty hull destroys the ship.
  - Tenebrous Expulsor (large missile, Syndicate Refit): a cloud that cuts weapon and sensor range for every ship inside it, friend or foe.
- 15 new weapons from the idea notes in `docs/ideas/` (borrowed vanilla sprites and sounds, needs in-game testing; drafts in `docs/ideas/idea-notes-superweapons.md`):
  - Invictus Breaker Torpedo (large missile, Syndicate Refit): no shield damage; damage scales with the target's own armor and hull and its hull size, double against an Invictus. Leaves a small singularity.
  - Static Wake Rocket Pod, Rack and Battery (small, medium, large missile, Restricted): unguided rockets that zap enemy missiles and fighters they pass and scramble enemy ships' targeting.
  - Deep Bore Cannon (large ballistic, Syndicate Refit): bores along the target's length, 250 HE every 50 units; on shields it detonates on the plating behind.
  - Transit Ram Drive (medium energy, Syndicate Refit): dash forward and pass through the first ship you meet, damaging every enemy on the line; 20% self-damage.
  - Squadron Drop Pod (medium missile, Restricted) and Frigate Drop Capsule (large missile, Syndicate Refit): deploy a random fighter wing or frigate for 45 or 60 seconds.
  - Accretion Driver (large ballistic, Restricted): 25% damage at the muzzle up to 200% at 2,000 units.
  - Long Fuse Siege Rocket (large missile, Syndicate Refit): 5,000 HE blast exactly at the aim distance, a dud if it hits anything earlier; hits your own ships.
  - Fanblade Flak Missile (medium missile, Restricted): 700-unit cone of flak, hits fighters of both sides.
  - Phase Exciter (medium energy, Restricted): field that triples phase cooldown and raises phase flux cost, friend or foe.
  - Phase Mine Layer (medium missile, Syndicate Refit): mines in phase space that overload any phase ship nearby when a phased ship sets them off.
  - Skipcharge Torpedo (medium missile, Syndicate Refit): skips in and out of phase; 3,000 HE ignoring shields if it rematerializes inside a hull.
  - Mire Field Missile (medium missile, Restricted): field that halves speed and locks movement systems for everyone inside.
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
