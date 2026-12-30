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

# The repository holds two mods. Each one: docs folder in docs/content/, mod folder, source folder.
MODS = [
    ("superweapons", "Superweapons Arsenal", "src/superweapons"),
    ("weird-and-wicked", "Weird and Wicked Arsenal", "src/weird-and-wicked"),
]

# Paths of the mod being processed; select_mod() sets them.
MOD = DATA = DOCS = SRC = WEAPON_DOCS = None


def select_mod(docs, mod, src):
    global MOD, DATA, DOCS, SRC, WEAPON_DOCS
    MOD = ROOT / mod
    DATA = MOD / "data"
    DOCS = ROOT / "docs" / "content" / docs
    SRC = ROOT / src
    WEAPON_DOCS = DOCS / "weapons"


# Weapons that exist only as sub-munitions or decoration. They have no OP cost,
# can't be mounted by the player, and are documented under their parent weapon.
SUPPORT_PARENT = {
    "sw_lightsplinter": "sw_lightspear",
    "sw_phalanx_single": "sw_supernova",
    "sw_carrion_spawn": "sw_carrion",
    "sw_titanium_glow": "sw_titanium",
}

FACTION_NAMES = {
    "tritachyon": "Tri-Tachyon", "hegemony": "Hegemony", "independent": "Independent",
    "sindrian_diktat": "Sindrian Diktat", "remnant": "Remnant",
    "high_priority_targets": "High Priority Targets",
}

TIER_ORDER = ["Restricted", "Syndicate Refit", "Secret Service Relic"]


# ---------------------------------------------------------------- readers

def read_csv(path):
    if not path.exists():  # a mod without ships, bounties, trails...
        return []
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

def load_weapons():
    """Mountable weapons (sorted by tier) plus everything the weapon docs need about them."""
    weapons = read_csv(DATA / "weapons" / "weapon_data.csv")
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
    return weapons, main, carried_by


# Weapons whose section in design-suggestions.md still has an older name.
DESIGN_HEADING = {"sw_supernova": "XC-T45 Supernova Launcher"}


def weapon_doc_link(w):
    return f"weapons/{w['id']}.md"


def weapon_overview(w, desc, carried_by):
    """The data-driven top of a weapon's own page (docs/content/weapons/<id>.md)."""
    d = desc.get(w["id"], {})
    out = [f"# {w['name']}", ""]
    heads = {anchor(h) for h in re.findall(r"^#+ (.*)$", (DOCS / "design-suggestions.md").read_text(encoding="utf-8"), re.M)}
    design = anchor(DESIGN_HEADING.get(w["id"], w["name"]))
    line = f"[All weapons](../weapons.md) · tier: {w['tech/manufacturer']}"
    if design in heads:
        line += f" · [design ideas](../design-suggestions.md#{design})"
    out.append(line)
    out.append("")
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
    return "\n".join(out)


# ---------------------------------------------------------------- scripts and assets

# Keys in .wpn/.proj files that name a Java class the game calls.
HOOK_KEYS = ("onHitEffect", "onFireEffect", "everyFrameEffect", "beamEffect")

SPRITE_USE = {
    "turretSprite": "Turret", "hardpointSprite": "Hardpoint",
    "turretGlowSprite": "Turret glow", "hardpointGlowSprite": "Hardpoint glow",
    "turretUnderSprite": "Turret under", "hardpointUnderSprite": "Hardpoint under",
    "turretGunSprite": "Turret barrel (recoils)", "hardpointGunSprite": "Hardpoint barrel (recoils)",
    "bulletSprite": "Projectile", "sprite": "Projectile / missile", "glowSprite": "Projectile glow",
}
SOUND_USE = {"fireSoundOne": "Fire (charge-up / start)", "fireSoundTwo": "Fire"}

# Engine calls that draw something without a sprite file from the mod.
EFFECT_CALLS = (
    "addHitParticle", "addSmoothParticle", "addSmokeParticle", "addNebulaParticle", "addNebulaSmokeParticle",
    "addNegativeParticle", "addNegativeNebulaParticle", "addSwirlyNebulaParticle", "addNegativeSwirlyNebulaParticle",
    "spawnExplosion", "spawnDamagingExplosion", "spawnEmpArc", "spawnEmpArcPierceShields", "spawnEmpArcVisual",
    "setJitter", "setJitterUnder", "addFloatingText", "addFloatingDamageText",
)
EFFECT_CLASSES = (
    "MagicLensFlare", "MagicRender", "MagicTrailPlugin", "RippleDistortion", "WaveDistortion",
    "StandardLight", "DistortionShader", "LightShader", "RoilingSwarmEffect",
)
# Classes that read another weapon's id but belong to one weapon. Other pages list them without their assets.
CLASS_HOME = {
    "LightningStormEveryFrame": "sw_lightning_storm",  # counts Tesla Coils on the ship
    "SW_LightningStormScript": "sw_lightning_storm",
}
CONTENT_CONST = re.compile(r'String(?:\[\])?\s+(\w*(?:WEAPON|WING|DERELICT|REMNANT|VARIANT)\w*)\s*=\s*\{?\s*([^;]*)')

JAVA_TOKEN = re.compile(r'"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'|//[^\n]*|/\*.*?\*/', re.S)


def strip_java_comments(text):
    return JAVA_TOKEN.sub(lambda m: m.group(0) if m.group(0)[0] in "\"'" else " ", text)


def literals(text):
    return re.findall(r'"((?:\\.|[^"\\\n])*)"', text)


def mod_path(path):
    return MOD / path


def owner(path):
    return "mod" if mod_path(path).is_file() else "vanilla"


class ModIndex:
    """Everything in the mod that weapon pages link to: data files, Java classes, sounds, sprites."""

    def __init__(self):
        self.wpn = {}
        for p in sorted((DATA / "weapons").glob("*.wpn")):
            t = read_loose_json(p)
            self.wpn[json_str(t, "id") or p.stem] = (p, t)
        self.proj = {}
        for p in sorted((DATA / "weapons" / "proj").glob("*.proj")):
            t = read_loose_json(p)
            self.proj[json_str(t, "id") or p.stem] = (p, t)
        self.java = {}
        for p in sorted(SRC.rglob("*.java")):
            self.java[p.stem] = (p, strip_java_comments(p.read_text(encoding="utf-8", errors="replace")))
        self.java_literals = {n: set(literals(t)) for n, (p, t) in self.java.items()}

        sounds = read_loose_json(DATA / "config" / "sounds.json")
        self.sounds = {}
        for m in re.finditer(r'"(\w+)"\s*:\s*\[(.*?)\]', sounds, re.S):
            files = []
            for entry in re.findall(r"\{[^{}]*\}", m.group(2)):
                f = json_str(entry, "file")
                src = json_str(entry, "source")
                if f:
                    files.append(f"{src}/{f}" if src else f)
            self.sounds[m.group(1)] = files

        settings = read_loose_json(DATA / "config" / "settings.json")
        self.settings_sprites = {}
        g = settings.find('"graphics"')
        if g >= 0:
            for m in re.finditer(r'"(\w+)"\s*:\s*\{([^{}]*)\}', settings[g + len('"graphics"'):]):
                for k, v in re.findall(r'"(\w+)"\s*:\s*"([^"]+)"', m.group(2)):
                    self.settings_sprites[(m.group(1), k)] = v

        self.trails = []
        trails = DATA / "trails" / "trail_data.csv"
        if trails.exists():
            with open(trails, newline="", encoding="utf-8") as f:
                self.trails = [r for r in csv.DictReader(f) if (r.get("trail") or "").strip()]

    def rel(self, p):
        return p.relative_to(ROOT).as_posix()

    def class_assets(self, name):
        """Sounds, sprites, effects and spawned game content named in one Java class."""
        text = self.java[name][1]
        found = {"sounds": [], "sprites": [], "effects": [], "content": []}
        for m in re.finditer(r"play(Sound|Loop|UISound|UILoop)\s*\(([^;]*)", text):
            kind = {"Sound": "Played in combat", "Loop": "Loop", "UISound": "Played as UI sound",
                    "UILoop": "Loop (UI)"}[m.group(1)]
            for lit in literals(m.group(2)):
                found["sounds"].append((kind, lit))
        for m in re.finditer(r'getSprite\s*\(\s*"([^"]+)"\s*(?:,\s*"([^"]+)")?', text):
            if m.group(2):
                found["sprites"].append(("Drawn by script", ("settings", m.group(1), m.group(2))))
            else:
                found["sprites"].append(("Drawn by script", m.group(1)))
        cat = re.search(r'spriteCat\s*=\s*"([^"]+)"', text)
        key = re.search(r'spriteKey\s*=\s*"([^"]+)"', text)
        if cat and key:
            found["sprites"].append(("Swarm pieces (RoilingSwarmEffect)", ("settings", cat.group(1), key.group(1))))
        for lit in literals(text):
            if lit.startswith("graphics/") and lit.endswith(".png"):
                use = "Status icon" if "/icons/" in lit else "Drawn by script"
                found["sprites"].append((use, lit))
        for c in EFFECT_CALLS:
            n = len(re.findall(r"\." + c + r"\s*\(", text))
            if n:
                found["effects"].append(f"{c} ×{n}")
        for c in EFFECT_CLASSES:
            if re.search(r"\b" + c + r"\b", text):
                found["effects"].append(c)
        content = set()
        for m in re.finditer(r"(spawnProjectile|spawnShipOrWing)\s*\(([^;]*)", text):
            content.update(literals(m.group(2)))
        for m in CONTENT_CONST.finditer(text):
            content.update(literals(m.group(2)))
        found["content"] = sorted(content)
        return found

    def referenced_classes(self, name):
        text = self.java[name][1]
        return [n for n in self.java if n != name and re.search(r"\b" + re.escape(n) + r"\b", text)]


def collect_weapon(idx, wid):
    """Walk from a weapon's .wpn to its projectiles, scripts and sub-munitions; gather every asset."""
    r = {"data": [], "classes": {}, "sprites": [], "sounds": [], "effects": {}, "content": [], "subweapons": []}
    seen_wpn, seen_proj = set(), set()
    ids = set()

    def add(kind, item):
        if item not in r[kind]:
            r[kind].append(item)

    def scan_data(text, src):
        for key, val in re.findall(r'"(\w+)"\s*:\s*"([^"]*)"', text):
            if val.endswith(".png"):
                add("sprites", (SPRITE_USE.get(key, key), val, src))
            elif "sound" in key.lower() and val:
                add("sounds", (SOUND_USE.get(key, key), val, src))
            elif key in HOOK_KEYS:
                name = val.split(".")[-1] if val.startswith("data.") else val
                r["classes"].setdefault(name, f"`{key}` in `{src}`")
            elif key != "id" and val in idx.proj:
                visit_proj(val, src)
        tex = re.search(r'"textureType"\s*:\s*(\[[^\]]*\]|[A-Z_]+)', text)
        if tex:
            if tex.group(1).startswith("["):
                for path in re.findall(r'"([^"]+)"', tex.group(1)):
                    add("sprites", ("Beam texture", path, src))
            else:
                add("sprites", ("Beam texture", f"built-in `{tex.group(1)}`", src))

    def visit_wpn(w, via=None):
        if w in seen_wpn or w not in idx.wpn:
            return
        seen_wpn.add(w)
        ids.add(w)
        path, text = idx.wpn[w]
        add("data", idx.rel(path))
        if via:
            add("subweapons", (w, via))
        scan_data(text, path.name)

    def visit_proj(pid, via):
        if pid in seen_proj:
            return
        seen_proj.add(pid)
        ids.add(pid)
        path, text = idx.proj[pid]
        add("data", idx.rel(path))
        scan_data(text, path.name)
        for t in idx.trails:
            if t["projectile"] == pid:
                add("sprites", ("Trail (MagicLib)", ("settings", "fx", t["sprite"]), f"trail_data.csv `{t['trail']}`"))

    visit_wpn(wid)
    for sub, parent in SUPPORT_PARENT.items():
        if parent == wid:
            visit_wpn(sub, "support weapon of this one")

    done = set()
    while True:
        todo = [n for n in r["classes"] if n not in done and n in idx.java]
        if not todo:
            # Classes that look for this weapon's (or its projectiles') id, e.g. combat plugins and hullmods.
            for name, lits in idx.java_literals.items():
                if name not in r["classes"] and lits & ids:
                    r["classes"][name] = f"checks for `{sorted(lits & ids)[0]}`"
                    todo.append(name)
            if not todo:
                break
        for name in todo:
            done.add(name)
            home = CLASS_HOME.get(name)
            if home and home != wid:
                r["classes"][name] += f" (its assets are listed under `{home}`)"
                continue
            for ref in idx.referenced_classes(name):
                r["classes"].setdefault(ref, f"used by `{name}`")
            a = idx.class_assets(name)
            for use, s in a["sounds"]:
                add("sounds", (use, s, name))
            for use, s in a["sprites"]:
                add("sprites", (use, s, name))
            if a["effects"]:
                r["effects"][name] = a["effects"]
            for c in a["content"]:
                if c in idx.wpn:
                    visit_wpn(c, f"spawned by `{name}`")
                elif c not in ids:
                    add("content", (c, name))
    return r


def sprite_row(idx, use, ref, src):
    """(use, file, owner, source) for a sprite reference."""
    if isinstance(ref, tuple):
        _, cat, key = ref
        path = idx.settings_sprites.get((cat, key))
        if path:
            return use, f"`{path}` (settings.json `{cat}`/`{key}`)", owner(path), src
        return use, f"settings `{cat}`/`{key}`", "vanilla", src
    if ref.startswith("built-in"):
        return use, ref, "vanilla", src
    return use, f"`{ref}`", owner(ref), src


def sound_row(idx, use, sid, src):
    if sid in idx.sounds:
        files = idx.sounds[sid]
        missing = [f for f in files if not mod_path(f).is_file()]
        shown = ", ".join(f"`{f}`" for f in files) or "-"
        if missing:
            shown += " (missing: " + ", ".join(f"`{f}`" for f in missing) + ")"
        return use, f"`{sid}`", shown, "mod", src
    return use, f"`{sid}`", "game's own sound", "vanilla", src


def merge_rows(rows, key_len):
    """Merge rows that differ only in their last column (the source)."""
    merged = {}
    for row in rows:
        k = row[:key_len]
        merged.setdefault(k, [])
        if row[-1] not in merged[k]:
            merged[k].append(row[-1])
    return [k + (", ".join(f"`{s}`" if "`" not in s else s for s in srcs),) for k, srcs in merged.items()]


def weapon_assets(idx, w):
    r = collect_weapon(idx, w["id"])
    out = ["## Scripts and assets", "",
           "Generated from the `.wpn` and `.proj` files, `trail_data.csv` and the Java sources in "
           f"`{SRC.relative_to(ROOT).as_posix()}/`. **Mod** files are in `{MOD.name}/`; **vanilla** ones are not in the mod and come from the game "
           "(`starsector-core/`). Classes shared by several weapons are listed on each of them with all their assets, "
           "even where the class picks one asset per weapon.", ""]

    out += ["### Data files", ""] + [f"- `{d}`" for d in r["data"]] + [""]
    if r["subweapons"]:
        out += ["Sub-munitions: " + ", ".join(f"`{s}` ({via})" for s, via in r["subweapons"]) + ".", ""]

    if r["classes"]:
        out += ["### Java classes", "", "| Class | Source | Why it's here |", "|---|---|---|"]
        for name, why in r["classes"].items():
            if name in idx.java:
                out.append(f"| `{name}` | `{idx.rel(idx.java[name][0])}` | {why} |")
            else:
                out.append(f"| `{name.split('.')[-1]}` | vanilla class `{name}` | {why} |")
        out.append("")

    rows = merge_rows([sprite_row(idx, *s) for s in r["sprites"]], 3)
    out += ["### Sprites", ""]
    if rows:
        out += ["| Use | File | Owner | Referenced from |", "|---|---|---|---|"]
        out += [f"| {u} | {f} | {o} | {s} |" for u, f, o, s in rows]
    else:
        out.append("None.")
    out.append("")

    rows = merge_rows([sound_row(idx, *s) for s in r["sounds"]], 4)
    out += ["### Sounds", ""]
    if rows:
        out += ["| Use | Sound id | File | Owner | Referenced from |", "|---|---|---|---|---|"]
        out += [f"| {u} | {i} | {f} | {o} | {s} |" for u, i, f, o, s in rows]
        out += ["", "Hit and explosion sounds that no file or script names are picked by the game from the damage type and size."]
    else:
        out.append("None named. The game picks default hit and explosion sounds from the damage type and size.")
    out.append("")

    if r["effects"]:
        out += ["### Engine-drawn effects", "",
                "Particles, arcs, explosions and similar visuals the scripts draw with the game's own textures. "
                "They have no sprite file in the mod; restyling them means changing the Java code.", ""]
        for name, effects in r["effects"].items():
            out.append(f"- `{name}`: {', '.join(effects)}")
        out.append("")

    if r["content"]:
        out += ["### Other game content it spawns", "",
                "Vanilla weapons, wings or variants the scripts create; their art and sounds come with them.", "",
                "| Id | Spawned by |", "|---|---|"]
        for c, src in merge_rows(r["content"], 1):
            out.append(f"| `{c}` | {src} |")
        out.append("")
    return "\n".join(out), r


def gen_weapons():
    weapons, main, carried_by = load_weapons()
    idx = ModIndex()

    out = ["## Summary", ""]
    out.append("| Weapon | Tier | Mount | OP | Range | Damage | EMP | Flux | Drop rarity |")
    out.append("|---|---|---|---|---|---|---|---|---|")
    for w in main:
        out.append("| [{}]({}) | {} | {} | {} | {} | {} | {} | {} | {} |".format(
            w["name"], weapon_doc_link(w), w["tech/manufacturer"], mount(w), num(w["OPs"]),
            num(w["range"]), cell(damage_line(w)), num(w["emp"]) or "", cell(flux_line(w)), w["rarity"]))
    out.append("")

    out += ["## Asset status", "",
            "How many of each weapon's sprites and sounds are the mod's own and how many are borrowed from the game. "
            "Each weapon's page lists the files.", "",
            "| Weapon | Mod sprites | Vanilla sprites | Mod sounds | Vanilla sounds | Scripts |",
            "|---|---|---|---|---|---|"]
    usage = {}
    all_assets = []
    for w in main:
        _, r = weapon_assets(idx, w)
        all_assets.append((w, r))
        sprites = merge_rows([sprite_row(idx, *s) for s in r["sprites"]], 3)
        sounds = merge_rows([sound_row(idx, *s) for s in r["sounds"]], 4)
        files_s = {f for _, f, o, _ in sprites}
        ms = len({f for _, f, o, _ in sprites if o == "mod"})
        vs = len({f for _, f, o, _ in sprites if o == "vanilla"})
        md = len({i for _, i, _, o, _ in sounds if o == "mod"})
        vd = len({i for _, i, _, o, _ in sounds if o == "vanilla"})
        out.append(f"| [{w['name']}]({weapon_doc_link(w)}) | {ms} | {vs} | {md} | {vd} | {len(r['classes'])} |")
        for f in files_s:
            if f.startswith("built-in"):
                continue
            usage.setdefault(("sprite", f), []).append(w)
        for i in {i for _, i, _, _, _ in sounds}:
            usage.setdefault(("sound", i), []).append(w)
    out.append("")

    shared = sorted(((k, v) for k, v in usage.items() if len(v) > 1), key=lambda kv: (kv[0][0], -len(kv[1]), kv[0][1]))
    out += ["## Shared assets", "",
            "Sprites and sounds used by more than one weapon. Replacing one of these changes every weapon listed.", "",
            "| Kind | Asset | Weapons |", "|---|---|---|"]
    for (kind, asset), ws in shared:
        links = ", ".join("[{}]({})".format(w["name"], weapon_doc_link(w)) for w in ws)
        out.append(f"| {kind} | {asset} | {links} |")
    out.append("")

    out += ["## Mod files no weapon uses", "",
            "Sprites and sounds in the mod folder that no weapon page lists. Some belong to the ship, hullmods, "
            "factions or portraits; the rest are left over from older versions.", "",
            "| File | Used elsewhere in the mod |", "|---|---|"]
    weapon_files = set()
    for (kind, asset), ws in usage.items():
        weapon_files.update(re.findall(r"`((?:graphics|sounds)/[^`]+)`", asset))
    for sid in [a for (k, a) in usage if k == "sound"]:
        weapon_files.update(idx.sounds.get(sid.strip("`"), []))
    for _, r in all_assets:
        for _, sid, _ in r["sounds"]:
            weapon_files.update(idx.sounds.get(sid, []))
        for _, ref, _ in r["sprites"]:
            if isinstance(ref, tuple):
                path = idx.settings_sprites.get((ref[1], ref[2]))
                if path:
                    weapon_files.add(path)
            else:
                weapon_files.add(ref)
    texts = []
    for p in sorted(MOD.rglob("*")):
        if p.is_file() and p.suffix in (".csv", ".json", ".faction", ".ship", ".variant", ".wpn", ".proj", ".skin", ".java"):
            if p.name != "sounds.json":
                texts.append(p.read_text(encoding="utf-8", errors="replace") if p.suffix in (".csv", ".java")
                             else read_loose_json(p))
    texts += [t for _, t in idx.java.values()]
    blob = "\n".join(texts)
    for p in sorted(list((MOD / "graphics").rglob("*.png")) + list((MOD / "sounds").rglob("*.ogg"))):
        rel = p.relative_to(MOD).as_posix()
        if rel in weapon_files:
            continue
        if rel.startswith("sounds/"):
            ids = [sid for sid, files in idx.sounds.items() if rel in files]
            used = any(re.search(r'"%s"' % re.escape(sid), blob) for sid in ids)
            label = f"sound id {', '.join(f'`{i}`' for i in ids)}" if ids else "not in sounds.json"
        else:
            frame = re.match(r"(.*_)\d\d\.png$", rel)
            used = rel in blob or bool(frame and f"{frame.group(1)}00.png" in blob)
            label = "animation frame" if frame and used else ""
        out.append(f"| `{rel}` | {'yes' if used else 'no'}{(' (' + label + ')') if label else ''} |")
    out.append("")

    out += ["## Support weapons", "",
            "These have no OP cost and can't be mounted. Scripts spawn them as sub-munitions or decoration; "
            "their files are listed on the parent weapon's page.", "",
            "| ID | Name | Used by | Damage | Range |", "|---|---|---|---|---|"]
    names = {w["id"]: w for w in main}
    for w in weapons:
        if w["id"] in SUPPORT_PARENT:
            parent = SUPPORT_PARENT[w["id"]]
            used = f"[{names[parent]['name']}]({weapon_doc_link(names[parent])})" if parent in names else f"`{parent}`"
            out.append(f"| `{w['id']}` | {w['name']} | {used} | "
                       f"{num(w['damage/shot']) or '-'} | {num(w['range'])} |")
    out.append("")
    return "\n".join(out)


WEAPON_PAGE_TEMPLATE = """<!-- BEGIN GENERATED: overview -->
<!-- END GENERATED: overview -->

## Notes from the code

{notes}

<!-- BEGIN GENERATED: assets -->
<!-- END GENERATED: assets -->
"""


def weapon_pages():
    """{path: {block name: text}} for every per-weapon page."""
    weapons, main, carried_by = load_weapons()
    desc = descriptions()
    idx = ModIndex()
    pages = {}
    for w in main:
        assets, _ = weapon_assets(idx, w)
        pages[WEAPON_DOCS / f"{w['id']}.md"] = {"overview": weapon_overview(w, desc, carried_by), "assets": assets}
    return pages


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
    stale, orphans = [], []

    def update(path, blocks, default=None):
        old = path.read_text(encoding="utf-8") if path.exists() else None
        new = old if old is not None else default
        for name, body in blocks.items():
            new = apply(new, name, body)
        if new != old:
            stale.append(path.relative_to(DOCS.parent).as_posix())
            if not args.check:
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(new, encoding="utf-8")

    for mod in MODS:
        select_mod(*mod)
        for fname, blocks in GENERATORS.items():
            if (DOCS / fname).exists():  # Weird and Wicked has weapons only
                update(DOCS / fname, {name: fn() for name, fn in blocks.items()})
        pages = weapon_pages()
        for path, blocks in pages.items():
            update(path, blocks, WEAPON_PAGE_TEMPLATE.format(notes="No notes yet."))
        orphans += sorted(p.relative_to(DOCS.parent).as_posix() for p in WEAPON_DOCS.glob("*.md") if p not in pages)
    if orphans:
        print("No weapon in weapon_data.csv for: " + ", ".join(orphans) + " (rename or delete these pages)")

    if args.check:
        if stale or orphans:
            if stale:
                print("Out of date: " + ", ".join(stale) + ". Run python3 tools/gen_content_docs.py")
            return 1
        print("docs/content is up to date")
    else:
        print("Updated: " + (", ".join(stale) if stale else "nothing"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
