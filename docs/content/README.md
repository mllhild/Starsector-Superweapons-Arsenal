# Superweapons Arsenal content

Reference for everything the mod adds to the game, built from the data files in `Superweapons Arsenal/data/` and the scripts in `src/`. It describes the current repository version (3.0).

| Page | What's in it |
|---|---|
| [Weapons](weapons.md) | All 21 weapons: stats, in-game effects, descriptions, plus the sub-munitions they spawn |
| [Design suggestions](design-suggestions.md) | Ideas per weapon for balance, player agency and visuals (not implemented) |
| [Hullmods](hullmods.md) | The three hidden hullmods the weapons and the Titanium grant |
| [Ships](ships.md) | The Titanium battlecruiser |
| [Bounties](bounties.md) | The five Vayra's Sector bounties, their fleets and the weapons they carry |
| [How to obtain](obtaining.md) | Salvage, tech-mining and bounty drops |

The mod adds no items (no special items, commodities or industries), no fighters and no factions other than the hidden bounty faction described in [Bounties](bounties.md#the-high-priority-targets-faction).

## Keeping these docs up to date

The tables and per-weapon sections are generated from the data files. After changing `weapon_data.csv`, a `.wpn` file, `descriptions.csv`, `hull_mods.csv`, `ship_data.csv`, a variant or the bounty CSV, run from the repository root:

```
python3 tools/gen_content_docs.py
```

It needs Python 3 and nothing else. It only rewrites the text between `<!-- BEGIN GENERATED -->` and `<!-- END GENERATED -->` markers, so the hand-written parts of each page are kept. `python3 tools/gen_content_docs.py --check` exits with an error if any page is out of date, which is useful in CI.

Behavior that lives in Java (hullmod numbers, how the effects actually work) is written by hand in the "Notes" and "Known issues" sections. Update those when you change `src/`.
