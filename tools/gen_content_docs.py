#!/usr/bin/env python3
"""Regenerate the data-driven parts of docs/content/ from the mod's data files.

Usage (from the repository root):
    python3 tools/gen_content_docs.py          # rewrite the generated blocks
    python3 tools/gen_content_docs.py --check  # exit 1 if any doc is out of date

Each doc in docs/content/ keeps hand-written text outside of these markers:
    <!-- BEGIN GENERATED: <name> -->
    ...
    <!-- END GENERATED: <name> -->
Only the text between the markers is replaced. Standard library only.
"""

import argparse
import csv
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD = ROOT / "Superweapons Arsenal"
DATA = MOD / "data"
DOCS = ROOT / "docs" / "content"

# Weapons that exist only as sub-munitions or decoration. They have no OP cost,
# can't be mounted by the player, and are documented under their parent weapon.
SUPPORT_PARENT = {
    "sw_clustermine_fast": "sw_clustertorpedo",
    "sw_clustermine_slow": "sw_clustertorpedo",
    "sw_lightsplinter": "sw_lightspear",
    "sw_phalanx_single": "sw_supernova",
    "sw_titanium_glow": "sw_titanium",
}

FACTION_NAMES = {
    "tritachyon": "Tri-Tachyon", "hegemony": "Hegemony", "independent": "Independent",
    "sindrian_diktat": "Sindrian Diktat", "remnant": "Remnant",
    "high_priority_targets": "High Priority Targets",
}

TIER_ORDER = ["Rare", "Ultra Rare", "Exceptional", "Mythic", "Legendary", "Syndicate Refit"]


# ---------------------------------------------------------------- readers

def read_csv(path):
    with open(path, newline="", encoding="utf-8") as f:
        rows = list(csv.DictReader(f))
    # Drop spacer rows, section labels ("Rare (Tier 5)") and #comments.
    def key(r):
        return (r.get("id") or r.get("bounty_id") or "").strip()
    return [r for r in rows if key(r) and not key(r).startswith("#")
            and not (r.get("name") or "").startswith("#")]


def read_loose_json(path):
    """Return the raw text of a Starsector 'loose JSON' file with # comments removed."""
    out = []
    for line in Path(path).read_text(encoding="utf-8").splitlines():
        in_str = False
        for i, ch in enumerate(line):
            if ch == '"':
                in_str = not in_str
            elif ch == "#" and not in_str:
                line = line[:i]
                break
        out.append(line)
    return "\n".join(out)


def json_str(text, key):
    m = re.search(r'"%s"\s*:\s*"([^"]*)"' % re.escape(key), text)
    return m.group(1) if m else ""


def read_wpn(weapon_id):
    path = DATA / "weapons" / f"{weapon_id}.wpn"
    if not path.exists():
        return {}
    t = read_loose_json(path)
    # Prefixed so they don't clash with weapon_data.csv's "type" (the damage type).
    return {"wpn_" + k: json_str(t, k) for k in ("size", "type", "mountTypeOverride", "specClass")}


def bounty_variants(b):
    ids = [b["flagshipVariantId"]] + b["fleetVariantIds"].split(",")
    return [v.strip() for v in ids if v.strip()]


def read_variant(variant_id):
    t = read_loose_json(DATA / "variants" / f"{variant_id}.variant")
    hull = json_str(t, "hullId")
    weapons = re.findall(r'"WS ?\d+"\s*:\s*"([^"]+)"', t)
    mods = re.search(r'"hullMods"\s*:\s*\[([^\]]*)\]', t)
    hullmods = re.findall(r'"([^"]+)"', mods.group(1)) if mods else []
    return {"hull": hull, "name": json_str(t, "displayName"), "weapons": weapons, "hullmods": hullmods}


def descriptions():
    return {r["id"]: r for r in read_csv(DATA / "strings" / "descriptions.csv")}


# ---------------------------------------------------------------- helpers

def num(v):
    """Format a CSV number: drop trailing .0, add thousands separators."""
    v = (v or "").strip()
    if not v:
        return ""
    try:
        f = float(v)
    except ValueError:
        return v
    if f == int(f):
        return f"{int(f):,}"
    return f"{f:,.2f}".rstrip("0").rstrip(".")


def fill(template, highlights):
    """Substitute %s placeholders the way the game's tooltip does."""
    if not template:
        return ""
    parts = [p.strip() for p in (highlights or "").split("|")]
    out, i = [], 0
    for chunk in re.split(r"(%s)", template):
        if chunk == "%s":
            out.append(f"**{parts[i]}**" if i < len(parts) else "%s")
            i += 1
        else:
            out.append(chunk)
    return "".join(out)


def md_text(s):
    """Turn a multi-line CSV cell into Markdown paragraphs."""
    lines = [ln.strip() for ln in (s or "").splitlines() if ln.strip()]
    return "\n\n".join(lines)


def cell(s):
    return (s or "").replace("|", "\\|").replace("\n", " ")


def anchor(name):
    a = re.sub(r"[^\w\- ]", "", name.lower()).strip().replace(" ", "-")
    return a


def title_case(s):
    return s.replace("_", " ").title() if s else ""


def mount(wpn):
    size = title_case(wpn.get("wpn_size", ""))
    slot = title_case(wpn.get("wpn_type", ""))
    override = wpn.get("wpn_mountTypeOverride")
    if override:
        return f"{size} {slot} (fits {title_case(override)} slots)"
    return f"{size} {slot}"


def damage_line(w):
    dtype = title_case(w["type"])
    if w["wpn_specClass"] == "beam" or (w["damage/second"] and not w["damage/shot"]):
        return f"{num(w['damage/second'])} {dtype} DPS (beam)"
    s = f"{num(w['damage/shot'])} {dtype} per shot"
    if w["burst size"] and w["burst size"] not in ("0", "1"):
        s += f", {num(w['burst size'])}-shot burst"
    return s


def flux_line(w):
    if w["energy/shot"] and w["energy/shot"] != "0":
        return f"{num(w['energy/shot'])} per shot"
    if w["energy/second"] and w["energy/second"] != "0":
        return f"{num(w['energy/second'])} per second"
    return "none"


def tags(w):
    return [t.strip() for t in w["tags"].split(",") if t.strip()]


def acquisition(w):
    t = tags(w)
    notes = []
    if "sw_techmining" in t:
        notes.append("salvage and tech-mining")
    else:
        notes.append("salvage only (not from tech-mining)")
    if "no_bp_drop" in t:
        notes.append("no blueprint")
    if "no_sell" not in t:
        notes.append("not tagged `no_sell`")
    return ", ".join(notes)


# ---------------------------------------------------------------- generators

def gen_weapons():
    weapons = read_csv(DATA / "weapons" / "weapon_data.csv")
    desc = descriptions()
    main = [w for w in weapons if w["id"] not in SUPPORT_PARENT]
    for w in main:
        w.update(read_wpn(w["id"]))
    main.sort(key=lambda w: (TIER_ORDER.index(w["tech/manufacturer"]) if w["tech/manufacturer"] in TIER_ORDER else 99))

    bounties = read_csv(DATA / "config" / "vayraBounties" / "unique_bounty_data.csv")
    carried_by = {}
    for b in bounties:
        for vid in bounty_variants(b):
            for wid in read_variant(vid)["weapons"]:
                carried_by.setdefault(wid, [])
                label = f"{b['fleetName'].replace('  ', ' ')} (`{b['bounty_id']}`)"
                if label not in carried_by[wid]:
                    carried_by[wid].append(label)

    out = ["## Summary", ""]
    out.append("| Weapon | Tier | Mount | OP | Range | Damage | EMP | Flux | Drop rarity |")
    out.append("|---|---|---|---|---|---|---|---|---|")
    for w in main:
        out.append("| [{}](#{}) | {} | {} | {} | {} | {} | {} | {} | {} |".format(
            w["name"], anchor(w["name"]), w["tech/manufacturer"], mount(w), num(w["OPs"]),
            num(w["range"]), cell(damage_line(w)), num(w["emp"]) or "", cell(flux_line(w)), w["rarity"]))
    out.append("")

    tier = None
    for w in main:
        if w["tech/manufacturer"] != tier:
            tier = w["tech/manufacturer"]
            out += [f"## {tier}", ""]
        d = desc.get(w["id"], {})
        out += [f"### {w['name']}", ""]
        out.append(f"`{w['id']}` · {mount(w)} · {num(w['OPs'])} OP · role: {w['primaryRoleStr'] or 'n/a'}")
        out.append("")
        if d.get("text1"):
            out += [md_text(d["text1"]), ""]
        effect = fill(w["customPrimary"], w["customPrimaryHL"])
        ancillary = fill(w["customAncillary"], w["customAncillaryHL"])
        if effect or ancillary:
            out += ["**In-game effect text:**", ""]
            for para in (md_text(effect) + "\n\n" + md_text(ancillary)).strip().split("\n\n"):
                out.append(f"> {para}")
                out.append(">")
            out.pop()
            out.append("")
        stats = [
            ("Damage", damage_line(w)),
            ("EMP", num(w["emp"])),
            ("Range", num(w["range"])),
            ("Flux", flux_line(w)),
            ("Charge up / cooldown (s)", f"{num(w['chargeup']) or 0} / {num(w['chargedown']) or 0}"),
            ("Ammo", num(w["ammo"])),
            ("Projectile speed", num(w["proj speed"])),
            ("Turn rate", num(w["turn rate"])),
            ("Spread (min / max)", f"{num(w['min spread']) or 0} / {num(w['max spread']) or 0}"),
            ("AI hints", w["hints"].replace(" ", "")),
            ("Base value", f"{num(w['base value'])} credits"),
            ("Drop rarity", w["rarity"]),
            ("How to get", acquisition(w)),
        ]
        if w["id"] in carried_by:
            stats.append(("Carried by bounty", ", ".join(carried_by[w["id"]])))
        subs = [k for k, p in SUPPORT_PARENT.items() if p == w["id"]]
        if subs:
            stats.append(("Spawns", ", ".join(f"`{s}`" for s in subs)))
        out += ["| Stat | Value |", "|---|---|"]
        out += [f"| {k} | {cell(v)} |" for k, v in stats if v and v.strip() not in ("0 / 0",)]
        out.append("")
        if d.get("text2"):
            out += [f"*{d['text2'].strip()}*", ""]
        out += [f"Design ideas for this weapon: [suggestions](design-suggestions.md#{anchor(w['name'])}).", ""]

    out += ["## Support weapons", "",
            "These have no OP cost and can't be mounted. Scripts spawn them as sub-munitions or decoration.", "",
            "| ID | Name | Used by | Damage | Range |", "|---|---|---|---|---|"]
    for w in weapons:
        if w["id"] in SUPPORT_PARENT:
            out.append(f"| `{w['id']}` | {w['name']} | `{SUPPORT_PARENT[w['id']]}` | "
                       f"{num(w['damage/shot']) or '-'} | {num(w['range'])} |")
    out.append("")
    return "\n".join(out)


def gen_hullmods():
    mods = read_csv(DATA / "hullmods" / "hull_mods.csv")
    out = ["| Hullmod | ID | Design type | Hidden | Script |", "|---|---|---|---|---|"]
    for m in mods:
        out.append(f"| {m['name']} | `{m['id']}` | {m['tech/manufacturer']} | "
                   f"{'yes' if m['hidden'].upper() == 'TRUE' else 'no'} | `{m['script']}` |")
    out += ["", "In-game description templates (the `%s` values come from the Java class):", ""]
    for m in mods:
        out += [f"- **{m['name']}**: {cell(m['desc'])}"]
    out.append("")
    return "\n".join(out)


def gen_ships():
    ships = read_csv(DATA / "hulls" / "ship_data.csv")
    desc = descriptions()
    out = []
    for s in ships:
        t = read_loose_json(DATA / "hulls" / f"{s['id']}.ship")
        size = json_str(t, "hullSize")
        slots = re.findall(r'\{[^{}]*"id"\s*:\s*"(WS ?\d+)"[^{}]*\}', t)
        slot_kinds = {}
        for m in re.finditer(r'\{[^{}]*"id"\s*:\s*"WS ?\d+"[^{}]*\}', t):
            b = m.group(0)
            key = f"{title_case(json_str(b, 'size'))} {title_case(json_str(b, 'type'))}"
            slot_kinds[key] = slot_kinds.get(key, 0) + 1
        builtin = re.search(r'"builtInMods"\s*:\s*\[([^\]]*)\]', t)
        builtin = re.findall(r'"([^"]+)"', builtin.group(1)) if builtin else []
        out += [f"### {s['name']} ({s['designation']})", "", f"`{s['id']}` · {title_case(size)} · {s['tech/manufacturer']}", ""]
        if s["id"] in desc:
            out += [md_text(desc[s["id"]]["text1"]), ""]
        rows = [
            ("Hull", num(s["hitpoints"])), ("Armor", num(s["armor rating"])),
            ("Flux capacity / dissipation", f"{num(s['max flux'])} / {num(s['flux dissipation'])}"),
            ("Shield", s["shield type"]), ("Ordnance points", num(s["ordnance points"])),
            ("Ship system", f"`{s['system id']}`"), ("Max speed", num(s["max speed"])),
            ("Turn rate", num(s["max turn rate"])), ("Mass", num(s["mass"])),
            ("Deployment points", num(s["supplies/rec"])), ("Fleet points", num(s["fleet pts"])),
            ("Peak CR time (s)", num(s["peak CR sec"])),
            ("Crew", f"{num(s['min crew'])} / {num(s['max crew'])}"),
            ("Cargo / fuel", f"{num(s['cargo'])} / {num(s['fuel'])}"),
            ("Base value", f"{num(s['base value'])} credits"),
            ("Weapon slots", ", ".join(f"{n}× {k}" for k, n in sorted(slot_kinds.items()))),
            ("Built-in hullmods", ", ".join(f"`{b}`" for b in builtin)),
            ("Hints", s["hints"]), ("Tags", s["tags"]),
        ]
        out += ["| Stat | Value |", "|---|---|"] + [f"| {k} | {cell(v)} |" for k, v in rows if v]
        out.append("")
    return "\n".join(out)


def gen_bounties():
    bounties = read_csv(DATA / "config" / "vayraBounties" / "unique_bounty_data.csv")
    ids = {b["bounty_id"]: b for b in bounties}
    out = ["## Summary", "",
           "| Bounty | Fleet | Posted by | Reward | Rep | Earliest cycle | Min. player level | Requires | Superweapons carried |",
           "|---|---|---|---|---|---|---|---|---|"]
    detail = []
    for b in bounties:
        variants = bounty_variants(b)
        sw = []
        for v in variants:
            for wid in read_variant(v)["weapons"]:
                if wid.startswith("sw_") and wid not in sw:
                    sw.append(wid)
        req = b["neverSpawnUnlessBountiesCompleted"]
        fleet = b["fleetName"].replace("  ", " ")
        out.append(f"| [`{b['bounty_id']}`](#{anchor(b['bounty_id'] + ' ' + fleet)}) | {fleet} | {FACTION_NAMES.get(b['postedByFaction'], b['postedByFaction'])} | "
                   f"{num(b['creditReward'])} | {b['repReward']} | {b['neverSpawnBeforeCycle']} | "
                   f"{b['neverSpawnBeforeLevel']} | {f'`{req}`' if req else '-'} | {', '.join(f'`{s}`' for s in sw)} |")

        detail += [f"### {b['bounty_id']}: {fleet}", ""]
        detail += [f"**Target:** {b['firstName']} {b['lastName']} ({b['rank']}, {b['captainPersonality']}), "
                   f"flagship *{b['flagshipName']}*, flying for `{b['faction']}`.", ""]
        detail += [f"**Intel text:** {md_text(b['intelText'])}", ""]
        detail += [f"**Spawn conditions:** not before cycle {b['neverSpawnBeforeCycle']}, player level "
                   f"{b['neverSpawnBeforeLevel']}, player fleet {b['neverSpawnBeforeFleetPoints']} FP"
                   + (f", and only after `{req}` is completed" if req else "") + ". "
                   f"Fleet size {b['minimumFleetFP']} to {b['maximumFleetFP']} FP, scaled by player FP ×{b['playerFPScalingFactor']}.", ""]
        detail += ["| Ship | Variant | Hull | Superweapons | Hullmods |", "|---|---|---|---|---|"]
        for i, v in enumerate(variants):
            info = read_variant(v)
            role = "Flagship" if i == 0 else "Escort"
            sws = ", ".join(sorted({f"`{w}`" for w in info["weapons"] if w.startswith("sw_")})) or "-"
            detail.append(f"| {role} | `{v}` ({info['name']}) | `{info['hull']}` | {sws} | {', '.join(info['hullmods'])} |")
        detail.append("")
    out.append("")
    return "\n".join(out + detail)


GENERATORS = {
    "weapons.md": {"weapons": gen_weapons},
    "hullmods.md": {"hullmods": gen_hullmods},
    "ships.md": {"ships": gen_ships},
    "bounties.md": {"bounties": gen_bounties},
}


def apply(text, name, body):
    pat = re.compile(r"(<!-- BEGIN GENERATED: %s -->\n).*?(<!-- END GENERATED: %s -->)" % (name, name), re.S)
    if not pat.search(text):
        raise SystemExit(f"missing markers for '{name}'")
    note = "<!-- This block is generated by tools/gen_content_docs.py. Edit the data files, not this text. -->\n\n"
    return pat.sub(lambda m: m.group(1) + note + body.rstrip() + "\n\n" + m.group(2), text)


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("--check", action="store_true", help="fail if docs are out of date instead of writing")
    args = ap.parse_args()
    stale = []
    for fname, blocks in GENERATORS.items():
        path = DOCS / fname
        old = path.read_text(encoding="utf-8")
        new = old
        for name, fn in blocks.items():
            new = apply(new, name, fn())
        if new != old:
            stale.append(fname)
            if not args.check:
                path.write_text(new, encoding="utf-8")
    if args.check:
        if stale:
            print("Out of date: " + ", ".join(stale) + ". Run python3 tools/gen_content_docs.py")
            return 1
        print("docs/content is up to date")
    else:
        print("Updated: " + (", ".join(stale) if stale else "nothing"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
