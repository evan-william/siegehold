"""Build and verify a self-contained Siegehold installer bundle."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import stat
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parents[1]
FILES = ("LICENSE", "README.md", "MODS.md", "CHANGELOG.md", "install.py", "mods.lock.json")
DIRS = ("map", "datapack", "runtime", "docs")
REQUIRED = (
    "map/MC Siege/level.dat",
    "datapack/Recruit PVE/pack.mcmeta",
    "datapack/Recruit PVE/data/rb/functions/start_game.mcfunction",
)
EXCLUDED = {"session.lock", "siege-admin.properties", "level.dat_old"}

def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()

def entries():
    candidates = [ROOT / name for name in FILES]
    for directory in DIRS:
        path = ROOT / directory
        if not path.is_dir():
            raise ValueError(f"Missing package directory: {directory}")
        candidates.extend(file for file in path.rglob("*") if file.is_file())
    output = {}
    for path in candidates:
        name = path.relative_to(ROOT).as_posix()
        parts = path.relative_to(ROOT).parts
        if (path.is_symlink() or any(part.startswith(".") for part in parts)
                or {"playerdata", "stats", "logs", "__pycache__"}.intersection(parts)
                or path.name in EXCLUDED):
            raise ValueError(f"Unexpected file in package: {name}")
        output[name] = path
    return output

def verify_payload(payload):
    for name in REQUIRED:
        if name not in payload:
            raise ValueError(f"Missing required payload: {name}")
    lock = json.loads(payload["mods.lock.json"].read_text(encoding="utf-8"))
    bundled = set()
    for profile in ("client", "server"):
        for entry in lock[profile]:
            if not entry["included"]:
                continue
            name = entry["package"]
            path = payload.get(name)
            if path is None or digest(path) != entry["sha256"]:
                raise ValueError(f"{profile} mod missing or corrupted: {name}")
            bundled.add(name)
    unknown = {name for name in payload if name.endswith(".jar")} - bundled
    if unknown:
        raise ValueError(f"Unexpected JARs: {', '.join(sorted(unknown))}")

def notes(tag):
    changelog = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    match = re.search(rf"^## {re.escape(tag[1:])}\s*\n(.*?)(?=^## |\Z)", changelog, flags=re.M | re.S)
    if not match:
        raise ValueError(f"Missing changelog entry for {tag}")
    return (match.group(1).strip() + "\n\n"
            "Download the **Play Pack ZIP**, extract it, and follow the "
            "[setup guide](https://github.com/evan-william/siegehold/blob/" + tag + "/docs/PLAY.md). "
            "Third-party mods are listed in MODS.md. The SHA-256 file verifies the download.\n")

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("tag")
    args = parser.parse_args()
    if not re.fullmatch(r"v[0-9]+\.[0-9]+\.[0-9]+", args.tag):
        parser.error("Use a version tag in the form v1.0.0.")
    release_notes = notes(args.tag)
    payload = entries()
    verify_payload(payload)
    dist = ROOT / "dist"
    dist.mkdir(exist_ok=True)
    prefix = f"Siegehold-{args.tag}"
    archive = dist / f"{prefix}-Play-Pack.zip"
    with ZipFile(archive, "w") as bundle:
        for name, file in sorted(payload.items()):
            info = ZipInfo(f"{prefix}/{name}", date_time=(2020, 1, 1, 0, 0, 0))
            info.create_system = 3
            info.external_attr = (stat.S_IFREG | 0o644) << 16
            bundle.writestr(info, file.read_bytes(), compress_type=ZIP_DEFLATED, compresslevel=6)
    with ZipFile(archive) as bundle:
        if bundle.testzip() is not None:
            raise ValueError("Release ZIP integrity check failed")
    archive.with_suffix(".sha256").write_text(f"{digest(archive)}  {archive.name}\n", encoding="utf-8")
    (dist / "RELEASE-NOTES.md").write_text(release_notes, encoding="utf-8")
    print(f"{archive.name} verified ({len(payload)} files, {archive.stat().st_size:,} bytes).")

if __name__ == "__main__":
    main()
