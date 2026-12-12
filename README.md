# Superweapons Arsenal

A [Starsector](https://fractalsoftworks.com/) mod that adds a set of rare, powerful weapons and hullmods, balanced above the vanilla arsenal, so that finding one actually feels like a reward. You can't buy them, you can't learn their blueprints, and no faction fields them: you have to dig them out of ruins or take them from bounty targets.

> **Currently recommended version: 2.5b.** Version 3.0 replaced every sprite; 3.1 is planned to bring the original 2.5b sprites back and expand the weapon roster. Until then, 2.5b is the most polished release.

- **Mod id:** `superweapons`
- **Current version:** 3.0.0 (see [CHANGELOG.md](CHANGELOG.md))
- **Game version:** 0.98.5a (also runs on 0.98a and 0.97a, see [Compatibility](#compatibility))
- **License:** public domain ([Unlicense](LICENSE))

## Contents

- [What's in the mod](#whats-in-the-mod)
- [Requirements](#requirements)
- [Installing](#installing)
- [Compatibility](#compatibility)
- [How to get the weapons](#how-to-get-the-weapons)
- [Credits and permissions](#credits-and-permissions)
- [For developers](#for-developers)

## What's in the mod

More than 20 weapons and 3 hullmods, grouped in three rarity tiers: Restricted, Syndicate Refit and Secret Service Relic. Each tier has its own design-type color in the codex. Five unique bounties (with Vayra's Sector, see [Requirements](#requirements)) put several of the weapons on named enemy flagships.

The full list, with stats and how each weapon behaves, is in [docs/content/](docs/content/).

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
| Vayra's Sector | Unique bounties whose flagships carry superweapons |
| Nexerelin | Nothing new; the mod blacklists its items from the Prism Freeport so they stay rare |

## Installing

1. Download a release archive from [Releases](https://github.com/mllhild/Starsector-Superweapons-Arsenal/releases). All versions from 1.7 to the latest are there.
2. Extract it into `Starsector/mods`, so you end up with `Starsector/mods/Superweapons Arsenal/mod_info.json`. If you see a folder inside a folder, move the inner one up.
3. Enable **Superweapons Arsenal** and the three required libraries in the launcher.

**Updating:** delete the old `Superweapons Arsenal` folder first, then extract the new one. Extracting over an old version can leave stale files behind.

**Installing from the repository:** copy the `Superweapons Arsenal` folder from this repo into `Starsector/mods`. It already contains a compiled jar, so you don't need to build anything.

**Update notifications:** the mod ships a Version Checker file, so MagicLib tells you in-game when a newer release is out.

## Compatibility

| Game version | Status |
|---|---|
| 0.98.5a | Supported (the version `mod_info.json` targets; load-tested on 0.98.5a-RC9) |
| 0.98a | Works |
| 0.97a | Works |
| 0.96a | Works with the jar in 3.0 and earlier releases. A jar rebuilt with the current build scripts targets Java 17 and will not load on 0.96a |

**Saves:** like most content mods, it should be fine to add to an existing campaign, but don't remove it from a save that has any of its weapons or hullmods; the save will fail to load. The 2.5b fix for the last bounty is save compatible, but if you had already accepted that bounty you must reset it (see the changelog).

**Other mods:** it adds no markets or ships for sale, and its only faction is a hidden one used for the bounty fleets, so conflicts are unlikely. All ids start with `sw_`.

## How to get the weapons

- **Exploration:** weapon caches, mining stations and research stations in the outer systems.
- **Tech-mining:** ruins can yield Restricted and Secret Service Relic weapons, but not Syndicate Refit ones. Vast Ruins are the best bet.
- **Bounties (needs Vayra's Sector):** unique bounty fleets with superweapon flagships. Beat them for a chance to recover the weapons.
- **Not available:** shops, blueprints, and faction fleets. None of the weapons can be learned.
- Tip: the [Slightly Better Techmining](https://www.patreon.com/posts/0-98a-mod-125459046) mod makes tech-mining finds more common.

## Console commands (testing)

With the [Console Commands](https://fractalsoftworks.com/forum/index.php?topic=4106.0) mod enabled, three extra commands are available in the campaign (they do nothing and need nothing when Console Commands is not installed):

- `sw_AllWeapons [amount]`: adds 20 (or `amount`) of every Superweapons Arsenal weapon to your fleet's cargo.
- `sw_AllShips`: adds every Superweapons Arsenal ship to your fleet with its default loadout.
- `sw_AllVariants`: adds one ship of every fitted variant the mod ships, including its loadouts on vanilla hulls.

The lists are read from the game at runtime, so new weapons, hulls and variants show up without editing the commands.

## Credits and permissions

| Who | Versions | What |
|---|---|---|
| **Mira Lendin** | 1.0 to 2.5 | Original author: design, weapons, scripts, sprites |
| **KindaStrange** | 2.5b | Bug fixes (EM Railgun and Lightning Gun hits, last-bounty save error). Discord: `kindastrange_gg` |
| **mllhild** | 3.0 and later | Current maintainer: new sprites, repository, releases |

Mira stopped appearing in 2022. Before that, she publicly gave general permission to reupload and reuse the mod. Screenshots of that permission, and of the follow-up messages with the forum moderators, are kept in [docs/permissions/](docs/permissions/). On that basis the mod is released into the public domain under the [Unlicense](LICENSE): you may use, modify and redistribute any part of it.

Original description by Mira:

> After playing Starsector for a while I noticed that there is not much excitement over finding weapons in this game (with the exception of end game missions), so I went ahead and created a subset of weapons that are balanced above the level of base weapons, hopefully to give a sense of satisfaction when found.

## For developers

| Path | What it is |
|---|---|
| `Superweapons Arsenal/` | The mod itself, exactly as it goes into the game's `mods` folder (`mod_info.json`, `data/`, `graphics/`, `sounds/`, `jars/`) |
| `Superweapons Arsenal/data/console/` | Console Commands commands (`commands.csv` plus loose `.java` scripts the console compiles itself; keep them out of `data/scripts` and in plain Java 1.4 style, since the game's Janino 2.7 has no generics) |
| `src/` | Java sources for the weapon effects, plugins and hullmods. Not loaded by the game; compiled into `jars/Superweapons.jar` |
| `build.sh`, `build.ps1` | Compile `src/` into the jar |
| `tools/` | Helper scripts, such as `gen_content_docs.py`, which regenerates the stat tables in `docs/content/` from the data files |
| `docs/` | Developer docs, content reference, design ideas, permission records and art. Not shipped |
| `CHANGELOG.md` | Version history |

- [Building from source](docs/building.md): JDK setup, running the build scripts, testing in game.
- [Releasing a new version](docs/releasing.md): version bumps, packaging, GitHub Releases, and keeping the changelog.
- [Content reference](docs/content/): every weapon, hullmod and bounty.
- [docs/README.md](docs/README.md): what else is in `docs/`.

Bug reports and suggestions are welcome as [GitHub issues](https://github.com/mllhild/Starsector-Superweapons-Arsenal/issues).
