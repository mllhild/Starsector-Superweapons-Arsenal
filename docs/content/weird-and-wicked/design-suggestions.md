# Design suggestions

Testing notes and visual ideas for the first three weapons of the mod. The three design rules (OP is not the balance lever, stronger than vanilla but with a real downside, made for the player) are in the [Superweapons Arsenal suggestions](../superweapons/design-suggestions.md). Some numbers below have changed since; the current ones are in [Weapons](weapons.md).

### Autophagic Mass Driver

**Where it stands:** From the [Threat and Dweller drafts](../../ideas/threat-and-dweller-superweapons.md#t6-autophagic-mass-driver). 300 kinetic twice a second at 900 range, 18 OP. It carries a 30-round magazine and no reserve: an empty magazine refills at once by taking a flat 500 hull from the firing ship. There is no safety cutoff: a player who keeps firing can destroy their own ship. A flat cost means it hurts a destroyer far more than a capital, so it belongs on big hulls.

**Things to watch in testing**
- Whether 500 hull per magazine is felt on a cruiser, and whether it is a non-issue on a capital with hull repair.
- Expanded Magazines raises the magazine size but not the cost, which makes each reload cheaper per shot. That's fine as a build choice.

**Visuals**
- Own sprite: a turret ringed with plating strips that peel into the breech on reload. Placeholder now uses the Railgun sprite.

### Neoferric Octocoil

**Where it stands:** From the [Threat and Dweller drafts](../../ideas/threat-and-dweller-superweapons.md#t2-neoferric-octocoil). A 16-shell burst of 250 HE over 1.6 s, refire 6 s, 1,000 range, 24 OP. Each shell pushes the firing ship backwards with a flat impulse (12,000, that is, speed change = 12,000 / ship mass), so the recoil is large on small ships and small on capitals. Off-centre mounts spin the ship. Turn rate is halved while it fires.

**Things to watch in testing**
- Whether a destroyer flying backwards at full burst is fun or just annoying. The single number to tune is `IMPULSE_PER_SHOT` in `OctocoilEveryFrame`.
- How the AI copes with being shoved around.

**Visuals**
- Own sprite with eight barrels in a rolling ripple. Placeholder uses the Gauss Cannon sprite.

### Tenebrous Expulsor

**Where it stands:** From the [Threat and Dweller drafts](../../ideas/threat-and-dweller-superweapons.md#d6-tenebrous-expulsor). 2 canisters, 16 OP. Each bursts into a 700-unit cloud for 15 s: at the cursor for the player, at the target for the AI, or earlier on a hit or when shot down. Every ship inside, friend or foe, gets -30% ballistic and energy weapon range and -50% sensor range and takes 50 energy damage per second (soft flux on shields). Missiles inside take the damage too. Overlapping clouds don't stack.

**Things to watch in testing**
- Missile weapon range isn't reduced. Missiles fired from inside are unaffected, which may be fine for a missile weapon.
- Whether 50 damage per second is worth keeping. Against armor it barely scratches; it mostly pressures shields, fighters and missiles.

**Visuals**
- A darker, churning cloud with real lightning arcs; the placeholder uses dark smoke particles and red flickers.
