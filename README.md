# MC Siege

Defend a Minecraft castle against 100 waves of monsters and faction raids. Recruit defenders, build siege defenses, and level up a class in solo or co-op play.

- Choose Warrior, Archer, Mage, Rogue, or Creature and unlock subclasses, gearboxes, and skills.
- Hold the gate, protect the King, and spend emeralds on troops, traps, towers, and equipment.
- Open **F7** to deploy an AI companion and inspect its gear, skills, and shopping goals.

## Requirements

- Minecraft Java Edition **1.20.1**
- **Forge 47.4.20** and **Java 17**
- **Python 3.11+** for the setup script
- A fresh modded client instance or a fresh dedicated Forge server folder

## Install and play

1. Download this repository using **Code → Download ZIP** and extract it.
2. Create a Forge 47.4.20 client instance or install the matching Forge dedicated server. Open a terminal in this repository's extracted folder.
3. Run the command for your platform. Replace the last argument with the actual instance or server folder.

   ```text
   python install.py client "C:/Minecraft/MC Siege"
   python install.py server "C:/Minecraft/MC Siege Server"
   ```

4. The script prints any missing or mismatched mod filenames before installing files. Get the exact versions listed in [MODS.md](MODS.md), place them in the instance's `mods` folder, then rerun the command. The **Client** and **Server** columns show which installation needs each mod. Some mods may have been renamed locally. Use the listed SHA-256 to identify the exact JAR.
5. **Solo or LAN:** Launch the Forge instance, open **Singleplayer → MC Siege**. For LAN co-op, teammates need the client mod set.
6. **Dedicated server:** Accept Mojang's EULA in your Forge server folder and run its generated `run.bat` or `run.sh`. The installer uses `level-name=world`. Give operator access only to players who should run setup commands, and keep the default online authentication enabled.

## Start the siege

Run these commands once in the installed world to initialize the arena and start the preparation countdown. On a dedicated server, run them as an operator or omit the leading slash in the server console.

```mcfunction
/reload
/function rb:setup
/function rb:start_game
```

Use **L** to choose a class and claim a starting gearbox. Place and open the box. Buy defenders and supplies from arena merchants, then use the contracts on the ground near the defense. Check the sidebar for the wave counter and gate health. Use **Y** for the Character Ledger and **F7** for companions. Check Minecraft's Controls menu for ability bindings and conflicts.

Run `/function rb:start_game_guide` to show the in-game setup and difficulty guide. Use `/function rb:pve/status` if the siege sidebar is hidden. Existing arena spawn markers and merchants are included. The tools in `/function rb:pve/tools/get_all_tools` are for editing or building a new arena.

## Repository contents

| Path | Contents |
| --- | --- |
| `map/MC Siege` | Arena terrain, merchant and spawn entities, and selected world configuration |
| `datapack/Recruit PVE` | Wave logic, events, merchants, and administration functions |
| `runtime/` | Project JARs and selected mod settings |
| `mods-source/` | Source snapshots for the project's main Forge modules |
| `mods.lock.json` | Exact client and server filenames, checksums, and available publisher links |

The installer copies the datapack into the new world. The source snapshots retain their Forge Gradle setup and depend on the matching local dependencies. The included prebuilt JARs are the easiest way to play.

Third-party mod JARs are obtained separately under their publishers' terms. The optional Extended Battle Music and external skin resource packs from the development setup are not included. The repository includes the project's mod assets packaged inside its custom JARs.

The public datapack uses vanilla substitutes for the Ancient Golems, Creatures of Petrichor, and Opposing Force enemies because those three mods are outside the verified mod set.
