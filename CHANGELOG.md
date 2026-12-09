# Changelog

Newest first. Add entries under **Unreleased** in the same pull request as the change; see [docs/releasing.md](docs/releasing.md#keeping-the-changelog) for the rules.

## Unreleased (3.1, planned)
- Bring back the original (2.5b) sprites and expand the weapon roster.
- Epsilon Fleet bounty: the Titanium flagship now has a full loadout (Annihilator Hyperlance, Z950 Flash, Tartarus, Terror, 4 Xatrix Tesla Coils, Heavy Blasters, Heavy Burst Lasers). Before, every slot except the Terror battery was empty.
- Powered Titanium Plates tooltip now shows the real armor regeneration (0.5% of max armor per second, was shown as 0.005%).
- Xatrix Energy Interface hullmod: fixed a string comparison that made it count 0 Tesla Coils outside combat.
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
