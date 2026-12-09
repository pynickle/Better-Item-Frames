# Better Item Frames

[![CurseForge](https://img.shields.io/badge/CurseForge-f16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/better-item-frames)
[![Modrinth](https://img.shields.io/badge/Modrinth-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/mod/better-invisible-item-frames)

**Better Item Frames** is a lightweight **client-and-server** Minecraft mod for **Fabric** and **NeoForge** that lets survival players toggle invisible item frames with splash potions — with zero Fabric API runtime dependency.

## Features

- **Make Item Frames Invisible**: Throw a **Splash Potion of Invisibility** near item frames to mark them as invisible.
  - Frames become invisible whenever they hold an item and automatically show again when emptied so you never lose track of them.
  - Placing a new item into a marked frame makes it invisible again; state is persisted across world reloads.
- **Restore Visibility**: Throw a **Splash Water Bottle** near invisible item frames to return them to normal.
- **Singleplayer & Dedicated Servers**: Works in both singleplayer and multiplayer environments on Fabric and NeoForge.

## Configuration

Configuration is stored in `config/better_item_frames-config.toml` and is generated automatically on first launch:

```toml
[gameplay]
# Available options:
#   "vanilla" - Vanilla splash potion range (4x2x4 inflation)
#   "half"    - Half of vanilla splash potion range (2x1x2 inflation)
splash_potion_range = "vanilla"
```

## Supported Versions & Branches

| Minecraft Version | Branch | Java | Loaders | Status |
| --- | --- | --- | --- | --- |
| `26.4` | `master` | Java 25 | Fabric, NeoForge | Active (Primary) |

> Older release branches (`26.3`, `26.2`, `26.1.2`, `1.21.11`, etc.) remain archived in repository history.

## Development & Building

This branch (`master`) targets **Minecraft 26.4** on **Java 25** using an Architectury multi-loader layout (`common`, `fabric`, `neoforge`).

Compile all modules and run unit tests:

```bash
./gradlew :common:compileJava :fabric:compileJava :neoforge:compileJava :common:test
```

Build production Fabric and NeoForge JARs:

```bash
./gradlew :fabric:build :neoforge:build
```

## License

Licensed under the [MIT License](LICENSE).
