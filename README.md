<p align="center">
  <img src="docs/media/siegehold.png" alt="Siegehold castle gate crest" width="144">
</p>

<h1 align="center">Siegehold</h1>

<p align="center">Defend the castle through 100 waves of monsters and faction raids in Minecraft Java.</p>

<p align="center">
  <strong><a href="https://github.com/evan-william/siegehold/releases/latest">Download the latest release</a></strong>
  &nbsp;·&nbsp; <a href="docs/PLAY.md">Setup and controls</a>
  &nbsp;·&nbsp; <a href="MODS.md">Required mods</a>
  &nbsp;·&nbsp; <a href="CHANGELOG.md">Changelog</a>
  &nbsp;·&nbsp; <a href="LICENSE">MIT License</a>
</p>

<p align="center"><strong>Minecraft Java 1.20.1</strong> · Forge 47.4.20 · Solo, LAN, or dedicated server</p>

## The siege

| | |
| --- | --- |
| **Hold the castle** | Protect the King and keep the gate standing through waves, faction raids, and siege events. Spend emeralds on recruits, traps, and towers. |
| **Build your class** | Start as a Warrior, Archer, Mage, Rogue, or Creature. Unlock subclasses, equip skills, and claim tiered gearboxes. |
| **Bring reinforcements** | Play with friends or deploy AI companions in F7. Inspect their gear, skill tree, and shopping goals. |

## Get into the game

1. Download the **Play Pack ZIP** from [Releases](https://github.com/evan-william/siegehold/releases/latest) and extract it.
2. Set up **Minecraft Java 1.20.1, Forge 47.4.20, Java 17, and Python 3.11+**. Download the exact third-party mods listed in [MODS.md](MODS.md). The Play Pack includes the arena, datapack, and Siegehold custom mods.
3. Follow the [installation guide](docs/PLAY.md#install). Open **Singleplayer → MC Siege** or launch the dedicated server, then run these in order with operator permissions.

```mcfunction
/reload
/function rb:setup
/function rb:start_game
```

| Key | Action |
| --- | --- |
| **L** | Choose a class and claim gear |
| **Y** | Open the Character Ledger |
| **F7** | Manage companions |

## Repository

| Path | Contents |
| --- | --- |
| [map](map), [datapack](datapack) | Arena and gameplay rules |
| [runtime](runtime), [mods.lock.json](mods.lock.json) | Custom JARs, configuration, and exact dependency checksums |
| [mods-source](mods-source) | Forge module source snapshots |
| [install.py](install.py), [tools](tools) | Installer and Play Pack builder |

Optional music and external skin packs are distributed separately when available from their respective creators. The public datapack substitutes vanilla enemies for Ancient Golems, Creatures of Petrichor, and Opposing Force. See [release notes](CHANGELOG.md) for the public build scope.

## License

Original Siegehold code and documentation are licensed under the [MIT License](LICENSE). Minecraft and third-party mods and assets remain under their respective terms.
