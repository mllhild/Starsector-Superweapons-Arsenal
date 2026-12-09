# Currently recommended Version is 2.5b

## Requirements
- [LazyLib](https://github.com/LazyWizard/lazylib/releases)
- [MagicLib](https://github.com/MagicLibStarsector/MagicLib/releases/)
- [GraphicsLib](https://bitbucket.org/DarkRevenant/graphicslib/downloads/)

## Download and install
Get the mod from [Releases](https://github.com/mllhild/Starsector-Superweapons-Arsenal/releases). Older versions (1.7 to 2.5b) are there too.
To install from source, copy the `Superweapons Arsenal` folder into your Starsector `mods` folder.

## Mod description (by Mira)
After playing Starsector for a while I noticed that there is not much excitement over finding weapons in this game (with the exception of end game missions), so I went ahead and created a subset of weapons that are balanced above the level of base weapons, hopefully to give a sense of satisfaction when found.

## Superweapons Arsenal 3.0 (mllhild)
Compatible for 0.98 / 0.97 / 0.96
Update:
- remade ALL sprites so that the mod can return to the forum (weapons, projectiles, trails, fx, shield, ... ), yet the mods werent satisfied, so now Im planning on bringing back the old sprites and expand the roster for 3.1, hence please use 2.5b for the time being.

## Superweapons Arsenal 2.5b Fixes (KindaStrange)
Compatible for 0.98 / 0.97 / 0.96
Fix 002 : fix EM Railgun and Lighting Gun not hitting. Save compatible.
Fix 003 : fix last bounty causing saving error. save compatible but if already you accept bounty you must reset the bounty to fix broken flagship captain personality.
I am on Starsector Discord @kindastrange_gg for bugs

## Superweapons Arsenal 1.0 to 2.5b (Mira)
Reading is for nerds.


## How to get the weapons
- You may find any of these weapons while exploring the outer worlds, mainly in a weapon cache, mining base or a research station.
- Techmining can get you all besides Syndicate and Legendary weapons (Preferebly Vast Ruins)
- You will be offered bounties for a chance to recover Superweapons after beating their current owner in battle (Require Vayra's Sector)
- [Slightly better Techmining](https://www.patreon.com/posts/0-98a-mod-125459046) mod helps with finding weapons
- it's not possible to attain blueprints for any of these weapons, also they won't be used by any faction


## Repository layout
| Path | What it is |
|---|---|
| `Superweapons Arsenal/` | The mod itself, exactly as it goes into the game's `mods` folder (`mod_info.json`, `data/`, `graphics/`, `sounds/`, `jars/`) |
| `src/` | Java sources for the weapon effects, plugins and hullmods. Not loaded by the game; compiled into `jars/Superweapons.jar` |
| `build.sh`, `build.ps1` | Compile `src/` into the jar. Needs a JDK and your Starsector install with LazyLib, MagicLib and GraphicsLib. Example: `STARSECTOR_DIR=/path/to/Starsector ./build.sh` or `.\build.ps1 -StarsectorDir "C:\...\Starsector"` |
| `docs/` | Design ideas, permission records, banners and unused art. Not shipped |
| `CHANGELOG.md` | Version history |

Note: the jar currently in the repo was built in 2023 for Java 7. The build scripts target Java 17 (Starsector 0.97a and later), so a rebuilt jar will not run on 0.96a.

## License
This mod is public domain due to its abandoment by the original author Mira Lendin.
