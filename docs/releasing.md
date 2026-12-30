# Releasing a new version

Release archives live on [GitHub Releases](https://github.com/mllhild/Starsector-Superweapons-Arsenal/releases), never in the repository (`.gitignore` blocks `*.rar`, `*.zip` and `*.7z`).

The repository holds two mods, **Superweapons Arsenal** and **Weird and Wicked Arsenal**. They have their own version numbers and are released separately. The examples below use Superweapons Arsenal.

## Version numbers

Versions are `MAJOR.MINOR.PATCH`, for example `2.7.0`.

- **MAJOR:** save-breaking changes, such as removing or renaming a weapon or hullmod id, or a full overhaul.
- **MINOR:** new content or rebalances that keep old saves loading (adding weapons).
- **PATCH:** bug fixes only.

Say in the changelog whether a release is save compatible. Removing or renaming any `sw_` id breaks saves that contain it.

The version appears in three places, and they must match:

| File | Field |
|---|---|
| `Superweapons Arsenal/mod_info.json` | `"version": "2.7.0"` |
| `Superweapons Arsenal/superweapons.version` | `modVersion` `major` / `minor` / `patch` |
| Git tag and GitHub Release | `superweapons-2.7.0` |

For Weird and Wicked Arsenal the files are `Weird and Wicked Arsenal/mod_info.json` and `Weird and Wicked Arsenal/weirdandwicked.version`, and the tag is `weird-and-wicked-0.1.0`. Tags from before the split (`2.2.0` to `3.0.0`) have no prefix.

Superweapons Arsenal went from 3.0.0 back to 2.6.0 when the mod was split. Version Checker only announces higher numbers, so players on 3.0.0 have to be told in the forum thread.

If the release targets a new game version, also update `"gameVersion"` in `mod_info.json` and the compatibility table in the README.

## Checklist

1. **Finish the changelog.** Rename the mod's `Unreleased` section in `CHANGELOG.md` to the version number and date, for example `## 2.7.0 (2027-01-15)`, and add a fresh empty `Unreleased` section above it. See [Keeping the changelog](#keeping-the-changelog).
2. **Bump the version** in `mod_info.json` and `superweapons.version` (see the table above).
3. **Regenerate the content docs** if any weapon, hullmod, ship or bounty data changed: run `python3 tools/gen_content_docs.py`, then `python3 tools/gen_content_docs.py --check` should pass.
4. **Rebuild the jar** if anything in `src/` changed since the last release (see [building.md](building.md)), and commit the new jar.
5. **Test** on a clean install of the target game version with only the required libraries: start a new game, load an existing save from the previous release, and fire a few weapons in the simulator. Check `starsector.log` for errors.
6. **Merge** the release changes into `main`.
7. **Package** the mod folder as a zip whose top level is the `Superweapons Arsenal` folder:

   ```bash
   zip -r "Superweapons Arsenal 2.7.0.zip" "Superweapons Arsenal"
   ```

   On Windows, right-click the `Superweapons Arsenal` folder and choose *Compress to ZIP file*. Use zip rather than rar so every player can open it without extra tools. Open the archive and check that `Superweapons Arsenal/mod_info.json` is one level deep.
8. **Publish the release** on GitHub: *Releases > Draft a new release*, create tag `superweapons-2.7.0` on `main`, title `Superweapons Arsenal 2.7.0`, paste that version's changelog section as the description, attach the zip, and publish.
9. **Announce** it where the mod is posted (forum thread, Discord) with a link to the release.

## How update notifications work

`superweapons.version` is read by Version Checker (bundled with MagicLib). Its `masterVersionFile` points at the copy of that file **on the `main` branch** of this repo, and players get a notification when that copy has a higher version than their installed one. Its `directDownloadURL` sends them to the GitHub Releases page, where both mods are listed.

That means the version bump reaches players as soon as it is merged to `main`. Merge the bump and publish the GitHub Release close together, so the notification never points at a release that isn't up yet. If you need to merge early, do the version bump as the last commit, right before publishing.

The file `data/config/version/version_files.csv` registers `superweapons.version` with Version Checker. Don't rename the `.version` file without updating it.

## Keeping the changelog

`CHANGELOG.md` is the single history of both mods, one part per mod. Players read it, and the release description is copied from it.

- **Add an entry in the same pull request as the change**, under `## Unreleased` in that mod's part. Don't leave it for release day.
- Write for players: what changed in game, not which file. "Plasma Storm missiles now track faster" rather than "edited sw_plasmastorm.wpn".
- Group entries when a release has several kinds of change:
  - **Added:** new weapons, hullmods, bounties.
  - **Changed:** rebalances, new sprites or sounds, behaviour changes.
  - **Fixed:** bugs.
  - **Removed:** anything taken out (and say it breaks saves).
- Name weapons by their in-game name, and give before and after numbers for balance changes when they matter.
- Note save compatibility on any release where it isn't obvious, and any action players must take (as 2.5b did for the last bounty).
- Credit the contributor when someone other than the maintainer did the work.
- Repository-only changes (docs, build scripts) can go in one short line; players don't need detail on them.
- Newest version first. Never rewrite the entries of a published version, except to fix a mistake.
