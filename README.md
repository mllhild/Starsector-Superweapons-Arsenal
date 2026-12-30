# Superweapons Arsenal / Weird and Wicked Arsenal

Two [Starsector](https://fractalsoftworks.com/) mods that add rare, powerful weapons, balanced above the vanilla arsenal, so that finding one actually feels like a reward. You can't buy them, you can't learn their blueprints, and no regular faction fields them: you have to dig them out of ruins or take them from bounty targets.

| | **Superweapons Arsenal** | **Weird and Wicked Arsenal** |
|---|---|---|
| Content | The weapons of the original mod (2.5b), fixed and rebalanced: 23 weapons, 3 hullmods, the Titanium, 5 bounties | Everything new: 39 strange weapons in all sizes, many with Threat or Shrouded Dweller themes |
| Version | 2.6.0 | 0.1.0 |
| Mod id | `superweapons` | `weird_and_wicked_arsenal` |
| Folder | `Superweapons Arsenal/` | `Weird and Wicked Arsenal/` |

The two work on their own or together; neither needs the other. See [CHANGELOG.md](CHANGELOG.md) for the history of both.

> Superweapons Arsenal 2.6.0 continues from 2.5b and is **newer than 3.0.0**, despite the lower number.

- **Game version:** 0.98.5a (see [Compatibility](#compatibility))
- **License:** public domain ([Unlicense](LICENSE))

## Contents

- [What's in the mods](#whats-in-the-mods)
- [Requirements](#requirements)
- [Installing](#installing)
- [Compatibility](#compatibility)
- [How to get the weapons](#how-to-get-the-weapons)
- [Credits and permissions](#credits-and-permissions)
- [For developers](#for-developers)

## What's in the mods

**Superweapons Arsenal** has 23 weapons and 3 hullmods. Five unique bounties (with Vayra's Sector, see [Requirements](#requirements)) put several of the weapons on named enemy flagships.

**Weird and Wicked Arsenal** has 39 weapons: drop pods, phase torpedoes, rift wakes, guns that eat your own hull, drives that throw your ship through the enemy line, and other bad ideas. It is an early version: most sprites and sounds are borrowed from the game or from Superweapons Arsenal, and the numbers are still being tuned.

Both use the same three rarity tiers, Restricted, Syndicate Refit and Secret Service Relic, each with its own design-type color in the codex.

The full lists, with stats and how each weapon behaves, are in [docs/content/](docs/content/).

## Requirements

Install these into your `Starsector/mods` folder and enable them in the launcher:

| Mod | Why |
|---|---|
| [LazyLib](https://github.com/LazyWizard/lazylib/releases) | Utility library used by the weapon scripts |
| [MagicLib](https://github.com/MagicLibStarsector/MagicLib/releases/) | Trails, effects, and the bundled Version Checker |
| [GraphicsLib](https://bitbucket.org/DarkRevenant/graphicslib/downloads/) | Lighting and distortion effects |

Optional:

| Mod | What it adds |
|---|---|
| Vayra's Sector | Unique bounties whose flagships carry superweapons (Superweapons Arsenal only) |
| Nexerelin | Nothing new; the mods blacklist their items from the Prism Freeport so they stay rare |

## Installing

1. Download the archive of each mod you want from [Releases](https://github.com/mllhild/Starsector-Superweapons-Arsenal/releases). The older versions of Superweapons Arsenal, from 1.7 on, are there too.
2. Extract it into `Starsector/mods`, so you end up with `Starsector/mods/Superweapons Arsenal/mod_info.json` or `Starsector/mods/Weird and Wicked Arsenal/mod_info.json`. If you see a folder inside a folder, move the inner one up.
3. Enable the mods and the three required libraries in the launcher.

**Updating:** delete the mod's old folder first, then extract the new one. Extracting over an old version can leave stale files behind.

**Installing from the repository:** copy the `Superweapons Arsenal` and `Weird and Wicked Arsenal` folders from this repo into `Starsector/mods`. They already contain compiled jars, so you don't need to build anything.

**Update notifications:** both mods ship a Version Checker file, so MagicLib tells you in-game when a newer release is out. Superweapons Arsenal 3.0.0 will not announce 2.6.0, because its number is higher.

## Compatibility

Weird and Wicked Arsenal is made for 0.98.5a only. For Superweapons Arsenal:

| Game version | Status |
|---|---|
| 0.98.5a | Supported (the version `mod_info.json` targets; load-tested on 0.98.5a-RC9) |
| 0.98a | Works |
| 0.97a | Works |
| 0.96a | Works with the jar in 3.0 and earlier releases. A jar rebuilt with the current build scripts targets Java 17 and will not load on 0.96a |

**Saves:** like most content mods, it should be fine to add to an existing campaign, but don't remove either mod from a save that has any of its weapons or hullmods; the save will fail to load. The 2.5b fix for the last bounty is save compatible, but if you had already accepted that bounty you must reset it (see the changelog). A save made with a development build from before the split needs both mods enabled.

**Other mods:** they add no markets or ships for sale, and the only faction is a hidden one used for the bounty fleets of Superweapons Arsenal, so conflicts are unlikely. All ids start with `sw_`.

## How to get the weapons

- **Exploration:** weapon caches, mining stations and research stations in the outer systems.
- **Tech-mining:** ruins can yield Restricted and Secret Service Relic weapons, but not Syndicate Refit ones. Vast Ruins are the best bet.
- **Bounties (Superweapons Arsenal, needs Vayra's Sector):** unique bounty fleets with superweapon flagships. Beat them for a chance to recover the weapons.
- **Not available:** shops, blueprints, and faction fleets. None of the weapons can be learned.
- Tip: the [Slightly Better Techmining](https://www.patreon.com/posts/0-98a-mod-125459046) mod makes tech-mining finds more common.

## Console commands (testing)

With the [Console Commands](https://fractalsoftworks.com/forum/index.php?topic=4106.0) mod enabled, these extra commands are available in the campaign (they do nothing and need nothing when Console Commands is not installed):

- `sw_AllWeapons [amount]`: adds 20 (or `amount`) of every Superweapons Arsenal weapon to your fleet's cargo.
- `wwa_AllWeapons [amount]`: the same for every Weird and Wicked Arsenal weapon.
- `sw_AllShips`: adds every Superweapons Arsenal ship to your fleet with its default loadout.
- `sw_AllVariants`: adds one ship of every fitted variant Superweapons Arsenal ships, including its loadouts on vanilla hulls.

The lists are read from the game at runtime, so new weapons, hulls and variants show up without editing the commands.

## Credits and permissions

| Who | Versions | What |
|---|---|---|
| **Mira Lendin** | 1.0 to 2.5 | Original author: design, weapons, scripts, sprites |
| **KindaStrange** | 2.5b | Bug fixes (EM Railgun and Lightning Gun hits, last-bounty save error). Discord: `kindastrange_gg` |
| **mllhild** | 2.6 and 3.0, Weird and Wicked Arsenal | Current maintainer: new weapons, new sprites, repository, releases |

Mira stopped appearing in 2022. Before that, she publicly gave general permission to reupload and reuse the mod. Screenshots of that permission, and of the follow-up messages with the forum moderators, are kept in [docs/permissions/](docs/permissions/). On that basis the mod is released into the public domain under the [Unlicense](LICENSE): you may use, modify and redistribute any part of it.

Original description by Mira:

> After playing Starsector for a while I noticed that there is not much excitement over finding weapons in this game (with the exception of end game missions), so I went ahead and created a subset of weapons that are balanced above the level of base weapons, hopefully to give a sense of satisfaction when found.

## For developers

| Path | What it is |
|---|---|
| `Superweapons Arsenal/`, `Weird and Wicked Arsenal/` | The two mods, exactly as they go into the game's `mods` folder (`mod_info.json`, `data/`, `graphics/`, `sounds/`, `jars/`) |
| `<mod>/data/console/` | Console Commands commands (`commands.csv` plus loose `.java` scripts the console compiles itself; keep them out of `data/scripts` and in plain Java 1.4 style, since the game's Janino 2.7 has no generics) |
| `src/superweapons/`, `src/weird-and-wicked/` | Java sources of each mod: weapon effects, plugins and hullmods. Not loaded by the game; compiled into the mod's jar |
| `build.sh`, `build.ps1` | Compile both mods |
| `tools/` | Helper scripts, such as `gen_content_docs.py`, which regenerates the stat tables in `docs/content/` from the data files |
| `docs/` | Developer docs, content reference, design ideas, permission records and art. Not shipped |
| `CHANGELOG.md` | Version history |

- [Building from source](docs/building.md): JDK setup, running the build scripts, testing in game.
- [Releasing a new version](docs/releasing.md): version bumps, packaging, GitHub Releases, and keeping the changelog.
- [Content reference](docs/content/): every weapon, hullmod and bounty.
- [docs/README.md](docs/README.md): what else is in `docs/`.

Bug reports and suggestions are welcome as [GitHub issues](https://github.com/mllhild/Starsector-Superweapons-Arsenal/issues).
