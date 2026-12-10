# Changelog

Newest first. Add entries under **Unreleased** in the same pull request as the change; see [docs/releasing.md](docs/releasing.md#keeping-the-changelog) for the rules.

## Unreleased (3.1, planned)
- Bring back the original (2.5b) sprites and expand the weapon roster.
- New weapons from the Threat and Shrouded Dweller drafts (placeholder sprites and sounds, needs in-game testing):
  - Neoferric Octocoil (large ballistic, Exceptional): 16-shell HE burst whose recoil shoves the firing ship backwards, much harder on light hulls.
  - Autophagic Mass Driver (large ballistic, Ultra Rare): reloads by eating a flat 500 hull, so it suits larger ships. No safety cutoff: firing on an empty hull destroys the ship.
  - Tenebrous Expulsor (large missile, Exceptional): a cloud that cuts weapon and sensor range for every ship inside it, friend or foe.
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
