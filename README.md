# IngotSpawner

![Workflow](https://img.shields.io/github/actions/workflow/status/TavstalDev/yggraIngotSpawner/release.yml?branch=stable&label=build&style=plastic-square)
![CodeFactor](https://www.codefactor.io/repository/github/TavstalDev/yggraIngotSpawner/badge)
![Release](https://img.shields.io/github/v/release/TavstalDev/yggraIngotSpawner?style=plastic-square)
![Downloads](https://img.shields.io/github/downloads/TavstalDev/yggraIngotSpawner/total?style=plastic-square)
![Issues](https://img.shields.io/github/issues/TavstalDev/yggraIngotSpawner?style=plastic-square)
![Code Size](https://img.shields.io/github/languages/code-size/TavstalDev/yggraIngotSpawner)
![License](https://img.shields.io/github/license/TavstalDev/yggraIngotSpawner)

## Description
A lightweight SkyPvP plugin that periodically spawns random items at set locations, rewarding players with either physical items or currency upon pickup.

## Features
- Periodically spawns a randomly chosen, weighted ingot at every configured location.
- Rewards players with currency through Vault when they pick up a spawned ingot.
- NBT-tagged spawn items, so only plugin-managed ingots trigger rewards.
- Clears leftover dropped items at spawn points before spawning new ones.
- In-game GUI to browse, teleport to, and remove spawn locations.
- Fully configurable spawn interval, ingot types, weights, and money rewards.
- Localized messages with per-player locale support.
- Optional Redis cache support for multi-server setups.
- Automatic update checks on startup.

## Requirements
- **Java 8** or newer.
- A Spigot/Paper-based server running **Minecraft 1.8.8** or newer.
- **[Vault](https://www.spigotmc.org/resources/vault.34315/)** - required for economy compatibility.
- **[NBT API](https://www.spigotmc.org/resources/nbt-api.7939/)** - required for tagging spawned ingots. The plugin will disable itself if it is missing.

## Installation
1. Download the latest release and place the JAR in your server's `plugins` folder.
2. Install **Vault**, **NBT API**, and an economy plugin that Vault can hook into.
3. Start the server to generate the default configuration files.
4. Configure the plugin in `plugins/YggraIngotSpawner/config.yml` and add spawn locations with `/ingot add`.
5. Run `/ingot reload` after changing the configuration.

## Commands
The main command is `/ingot`, with the aliases `/ispa` and `/ingotspawner`.

| Command | Description |
| --- | --- |
| `/ingot help [page]` | Shows command information. |
| `/ingot version` | Shows the current plugin version and checks for updates. |
| `/ingot reload` | Reloads the configuration and messages. |
| `/ingot add` | Adds a spawn point at your current location. |
| `/ingot remove` | Removes the spawn point closest to you. |
| `/ingot gui` | Opens a GUI listing all spawn locations. Left-click teleports, right-click removes. |

> Commands can only be used by players.

## Permissions
| Permission | Description | Default |
| --- | --- | --- |
| `ingotspawner.commands.ingot` | Access to the base `/ingot` command, help, and version. | OP |
| `ingotspawner.commands.ingot.reload` | Access to `/ingot reload`. | OP |
| `ingotspawner.commands.ingot.add` | Access to `/ingot add`. | OP |
| `ingotspawner.commands.ingot.remove` | Access to `/ingot remove` and `/ingot gui`. | OP |

## Configuration
The plugin uses the following files in `plugins/YggraIngotSpawner/`:

- `config.yml` - general settings, spawn interval, ingot definitions, and Redis settings.
- `locations.yml` - the saved spawn locations (managed through commands or the GUI).
- `lang/<locale>.yml` - localized messages.

### Example `config.yml`
```yaml
general:
  locale: eng
  use-player-locale: true
  check-updates: true
  debug-mode: false
  prefix: "&bingot&3Spawner &8»&7"

redis:
  enable: false
  host: localhost
  port: 6379
  username: root
  password: ascent

ingots:
  spawn-interval: 300 # seconds
  data:
    gold:
      material: GOLD_INGOT
      weight: 70
      moneyReward: 25
    diamond:
      material: DIAMOND
      weight: 20
      moneyReward: 50
    emerald:
      material: EMERALD
      weight: 10
      moneyReward: 100
```

Higher `weight` values make an ingot more likely to be selected. An ingot with a `moneyReward` of `0` or less is kept as a physical item instead of being converted to currency.

## Building
This project uses the Gradle wrapper and targets Java 8.

```bash
./gradlew build
```

The compiled plugin JAR will be available in `build/libs/`.

## Contributing

I welcome contributions! If you have ideas for features, bug fixes, or improvements, please consider contributing to the project.

1.  **Fork** the repository on GitHub.
2.  **Create a new branch** for your feature or bug fix (e.g., `feature/add-category` or `fix/gui-bug`).
3.  **Commit** your changes with clear, concise, and descriptive commit messages.
4.  **Push** your branch to your forked repository.
5.  **Open a Pull Request** to the `main` branch of this repository, describing your changes.

## License

This project is licensed under the **GNU General Public License v3.0**. You can find the full license text in the `LICENSE` file within this repository.

## Contact

For any questions, bug reports, or feature requests, please use the [GitHub issue tracker](https://github.com/TavstalDev/yggraIngotSpawner/issues).
