import argparse
import hashlib
import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent

def checksum(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()

def main():
    parser = argparse.ArgumentParser(description="Verify and install MC Siege into a fresh Forge instance.")
    parser.add_argument("side", choices=["client", "server"])
    parser.add_argument("instance", type=Path)
    args = parser.parse_args()
    instance = args.instance.resolve()
    if instance == ROOT or ROOT in instance.parents:
        parser.error("Choose a separate Minecraft instance or dedicated server directory.")
    mods = instance / "mods"
    world = instance / ("saves/MC Siege" if args.side == "client" else "world")
    config = instance / "config"
    dependencies = json.loads((ROOT / "mods.lock.json").read_text(encoding="utf-8"))[args.side]
    mods.mkdir(parents=True, exist_ok=True)
    if world.exists():
        parser.error(f"{world} already exists. Use a fresh instance so the existing world is safe.")
    if args.side == "server":
        properties = instance / "server.properties"
        if properties.exists():
            expected = [line.partition("=")[2].strip() for line in properties.read_text(encoding="utf-8").splitlines()
                        if line.startswith("level-name=")]
            if expected and expected[-1] != "world":
                parser.error("Use a server instance configured with level-name=world.")
    problems = []
    planned = []
    for dep in dependencies:
        file = dep["file"]
        dest = mods / file
        if dep["included"]:
            source = ROOT / dep["package"]
            if not source.is_file() or checksum(source) != dep["sha256"]:
                problems.append(f"Pack file missing or damaged: {file}")
            elif dest.is_file() and checksum(dest) != dep["sha256"]:
                problems.append(f"Conflicting custom mod: {file}")
            elif not dest.exists():
                planned.append((source, dest))
        elif not dest.is_file():
            problems.append(f"Missing: {file}")
        elif checksum(dest) != dep["sha256"]:
            problems.append(f"Wrong build: {file}")
    supported = {dep["file"] for dep in dependencies}
    problems.extend(f"Unexpected mod in the fresh instance: {path.name}" for path in sorted(mods.glob("*.jar")) if path.name not in supported)
    if problems:
        parser.exit(1, "\n".join(problems) + "\nSee MODS.md for the exact mod list.\n")
    for source, destination in planned:
        shutil.copy2(source, destination)
    for source in (ROOT / "runtime/config").iterdir():
        destination = config / source.name
        if not destination.exists():
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source, destination)
    shutil.copytree(ROOT / "map/MC Siege", world)
    shutil.copytree(ROOT / "datapack/Recruit PVE", world / "datapacks/Recruit PVE")
    print(f"Installed MC Siege into {world}")

if __name__ == "__main__":
    main()
