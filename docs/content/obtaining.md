# How to obtain

None of the superweapons can be bought, and no blueprints exist for them. Factions don't use them either, except the bounty fleets this mod adds.

## Salvage

Every weapon has a drop rarity (see the [weapons summary](weapons.md#summary)), so it can turn up as random loot when you salvage. The best places are in the outer systems: weapon caches, mining stations and research stations.

## Tech-mining

Tech-mining ruins can give every weapon in the Rare, Ultra Rare, Exceptional and Mythic tiers. Legendary and Syndicate Refit weapons don't come from tech-mining. In the data this is the `sw_techmining` tag in `weapon_data.csv`. Vast ruins give the best odds. The [Slightly better Techmining](https://www.patreon.com/posts/0-98a-mod-125459046) mod helps.

## Bounties (needs Vayra's Sector)

Five unique bounties carry superweapons. Destroy or disable the fleet, then loot the weapons or recover the ships that carry them. See [Bounties](bounties.md).

| Weapon | Bounty |
|---|---|
| Plasma Storm, WM-70 Reflective Shield, Devastator Lance | Rogue Tri-Tachyon Fleet (`sw_bounty1`) |
| Tartarus LRM Launcher | Diktat Invasion Fleet (`sw_bounty2`) |
| MX Gauss Cannon | Hegemony Fleet (`sw_bounty3`) |
| GR-890 Black Hole Generator, X9 Prism Driver, Terror MRM Battery | Rogue AI Fleet (`sw_bounty4`) |
| Annihilator Hyperlance, Z950 Flash, Tartarus LRM Launcher, Terror MRM Battery, Xatrix Tesla Coil, WM-70 Reflective Shield | Epsilon Fleet (`sw_bounty5`) |

## Tags that control this

| Tag in `weapon_data.csv` | Meaning |
|---|---|
| `no_bp_drop` | No blueprint can drop. On every weapon. |
| `no_dealer` | Not stocked by markets. On every weapon. |
| `no_sell` | Not sold in markets. On every weapon except the Tartarus LRM Launcher, Photon Lens and Xatrix Tesla Coil; since `no_dealer` is still set and no market faction knows them, they shouldn't show up for sale either. |
| `sw_techmining` | Can come from tech-mining. Missing on Legendary and Syndicate Refit weapons. |
| `omega` | Lets factions that know "omega" weapons field them. In this mod that's the High Priority Targets faction. |

The weapons are also on the Nexerelin Prism Freeport blacklist (`data/config/prism/`), so the Prism market won't sell them, and the Titanium is blacklisted there too.
