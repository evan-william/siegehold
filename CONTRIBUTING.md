# Reporting an issue

Open a [GitHub issue](https://github.com/evan-william/siegehold/issues/new) with the Play Pack version, client or server, expected behavior, and steps to reproduce. For crashes, include the relevant excerpt from the Forge log with player details, IP addresses, and tokens removed.

## Building a Play Pack

Run this from the repository root.

```shell
python tools/build_release.py v1.0.0
```

The builder validates bundled files and produces the ZIP and SHA-256 file in `dist/`. The release workflow runs when a version tag such as `v1.0.0` is pushed. Update `CHANGELOG.md` before tagging a new version.
