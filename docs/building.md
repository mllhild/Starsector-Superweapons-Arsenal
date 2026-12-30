# Building from source

The repository holds two mods, `Superweapons Arsenal` and `Weird and Wicked Arsenal`. Most changes (weapon stats, descriptions, sprites, sounds, bounties) are plain data files under a mod's `data`, `graphics` and `sounds` folders. The game reads them directly, so **you only need to build when you change Java code in `src/`.**

## What gets built

| Sources | Java packages | Jar |
|---|---|---|
| `src/superweapons/` | `data.scripts.weapons`, `data.scripts.plugins`, `data.hullmods` | `Superweapons Arsenal/jars/Superweapons.jar` |
| `src/weird-and-wicked/` | `data.scripts.wwa.weapons`, `data.scripts.wwa.plugins` | `Weird and Wicked Arsenal/jars/WeirdAndWicked.jar` |

The package names must stay as they are, because the `.wpn`, `.proj` and CSV files refer to the classes by full name. They must also stay different between the two mods: the game loads all jars together, so two classes with the same full name would clash. The mods share no code. `SW_Util` and `SW_BurstTracker` exist once in each.

The compiled jars are committed to the repo on purpose, so players and data-only contributors never need a JDK.

## Prerequisites

1. **A JDK** with `javac` and `jar` on your `PATH`. Starsector 0.98a and 0.97a run on Java 17, so use JDK 17 or newer (the scripts compile with `--release 17`). Any distribution works, for example [Eclipse Temurin](https://adoptium.net/).
2. **Starsector** installed, with **LazyLib**, **MagicLib** and **GraphicsLib** in its `mods` folder. The scripts put the game's jars and the jars of these three libraries on the classpath.

Check the JDK:

```
javac -version
```

## Build

Linux and macOS:

```bash
STARSECTOR_DIR=/path/to/Starsector ./build.sh
```

Windows (PowerShell):

```powershell
.\build.ps1 -StarsectorDir "C:\Program Files (x86)\Fractal Softworks\Starsector"
```

`STARSECTOR_DIR` is the folder that contains `mods`. The shell script finds the game's jars in `starsector-core` (Windows and Linux) or `Contents/Resources/Java` (macOS, point it at `Starsector.app`). The PowerShell script only checks `starsector-core`.

On success the script prints one `Built ...` line per mod. Intermediate files go to `build/`, which git ignores.

### Targeting an older game version

0.96a ran on Java 7. To build a jar for it, set the release level and use a JDK that still supports it (JDK 11 or older for `--release 7`):

```bash
JAVA_RELEASE=7 STARSECTOR_DIR=/path/to/Starsector-0.96a ./build.sh
```

```powershell
.\build.ps1 -StarsectorDir "C:\...\Starsector" -JavaRelease 7
```

Code that uses newer Java language features will not compile this way. Official releases target the current game version only.

## Testing in game

The quickest loop is to point the game at your working copy instead of copying files around (same for `Weird and Wicked Arsenal`):

- **Linux/macOS:** `ln -s "$PWD/Superweapons Arsenal" "/path/to/Starsector/mods/Superweapons Arsenal"`
- **Windows (admin or developer mode):** `mklink /D "C:\...\Starsector\mods\Superweapons Arsenal" "C:\...\repo\Superweapons Arsenal"`

Then:

1. Run the build if you changed Java.
2. Start Starsector and enable the mod.
3. Check `starsector-core/starsector.log` for errors. Load errors for these mods mention `superweapons`, `weird_and_wicked_arsenal`, a `sw_` id or a `data.scripts.wwa` class.
4. Try weapons in a **simulator battle** from the refit screen. To get weapons into your cargo quickly, the [Console Commands](https://fractalsoftworks.com/forum/index.php?topic=4106.0) mod's `addweapon sw_<id>` works well.

Data files are only read at startup, so restart the game after every change.

## Troubleshooting

| Problem | Fix |
|---|---|
| `starfarer.api.jar not found` | `STARSECTOR_DIR` points at the wrong folder. It must contain `starsector-core` (or the macOS equivalent). |
| `package org.lazywizard... does not exist` (or `org.magiclib`, `org.dark.shaders`) | A required library is missing from `mods`. Install LazyLib, MagicLib and GraphicsLib. |
| `invalid target release: 17` | Your JDK is older than 17. Install JDK 17+. |
| Game crashes with `UnsupportedClassVersionError` | The jar was built for a newer Java than the game uses. Rebuild with the matching `JAVA_RELEASE`. |
| Game crashes with `ClassNotFoundException` for a `data.scripts...` class | A class was renamed or moved but a `.wpn`, `.proj` or CSV file still uses the old name. |
