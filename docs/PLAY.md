# Install and play Siegehold

## Requirements

- Minecraft Java Edition **1.20.1**
- Forge **47.4.20**, Java **17**, and Python **3.11+**
- A fresh Forge client instance or dedicated server folder
- The matching third-party JARs in [MODS.md](../MODS.md)

## Install

Download the Play Pack from [GitHub Releases](https://github.com/evan-william/siegehold/releases/latest) and extract it. Run the installer from the extracted folder. Replace the example paths with your actual Forge folders.

```powershell
python install.py client "C:/Minecraft/Siegehold"
python install.py server "C:/Minecraft/Siegehold Server"
```

Run only the command for the instance you are setting up. The installer lists missing JARs and checks SHA-256 against `mods.lock.json`. Place the exact versions in the instance's `mods` directory and rerun the installer. With all dependencies present, it copies the world, datapack, custom JARs, and required settings.

For solo play, select the **MC Siege** world under **Singleplayer**. For LAN, teammates need the client mod set. For a dedicated server, accept Mojang's EULA in your Forge server folder and start the Forge-generated `run.bat` or `run.sh`. Keep `level-name=world` and online authentication enabled.

## First wave

Run `/reload`, then `/function rb:setup`, then `/function rb:start_game`. On a dedicated server, run as an operator or omit the slash in the server console.

1. Press **L** and claim a starting gearbox. Place the box and take its contents.
2. Use emeralds at arena merchants to recruit defenders and place buildings or traps.
3. Check the siege sidebar for wave and gate status. Press **Y** for the Character Ledger or **F7** for companions.

Check Minecraft's **Controls** menu for ability bindings and conflicts.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Installer reports a missing or wrong JAR | Compare the exact filename and SHA-256 in the lockfile. Use the column for your instance type. |
| Installer reports an existing world | Point it at a fresh Forge instance. Existing worlds are preserved. |
| Siege sidebar is hidden | Run `/function rb:pve/status`. |
| Need map setup commands or difficulty options | Run `/function rb:start_game_guide`. |
