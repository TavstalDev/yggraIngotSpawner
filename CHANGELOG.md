# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.2] - 2026-12-15

### Added
- Hungarian (`hun`) locale file.
- Descriptive comments in generated `config.yml` and `locations.yml`.

## [1.1.1] - 2026-12-15

### Added
- Logged a successful unload message when the plugin disables.

### Changed
- Bumped yggraLib to `0.1.4`.

### Fixed
- Corrected MainGUI pagination and refresh behavior.
- Limited stored NBT values to serializable types only.

### Documentation
- Updated README.

## [1.1.0] - 2026-12-10

### Added
- GUI for managing ingot spawn locations (`/ingot gui`) with teleport and remove actions.
- NBT-based item tagging for spawned ingots to reliably identify plugin-managed pickups.
- Redis cache configuration support.

### Changed
- Migrated the plugin to the yggraLib framework (bootstrap, commands, configuration, scheduling, listeners, and services).
- Replaced the legacy economy utility with a Vault-backed economy service abstraction.
- Restructured configuration and language file formats.
- Updated plugin metadata and build setup for the 1.1.0 release (Spigot 1.8.8 API target, dependency refresh, Gradle wrapper update).
- Bumped yggraLib to `0.1.3`.

### Fixed
- Cleared nearby dropped items at configured spawn points before respawning to prevent item buildup.

### Documentation
- Added and expanded Javadoc coverage across plugin, GUI, command, configuration, and service classes.

## [1.0.3] - 2025-10-29

### Added
- Metrics integration for usage tracking.

## [1.0.2] - 2025-10-23

### Fixed
- Handled potential null data in ingot location loading/removal.

## [1.0.1] - 2025-10-18

### Changed
- Updated plugin documentation and metadata.

## [1.0.0] - 2025-10-17

### Added
- Initial release.
- Configurable ingot spawn locations and rewards.
- Commands for adding/removing spawn locations, reload, version, and help.

[1.1.2]: https://github.com/TavstalDev/yggraIngotSpawner/compare/v1.1.1...v1.1.2
[1.1.1]: https://github.com/TavstalDev/yggraIngotSpawner/compare/v1.1.0...v1.1.1
[1.1.0]: https://github.com/TavstalDev/yggraIngotSpawner/compare/v1.0.3...v1.1.0
[1.0.3]: https://github.com/TavstalDev/yggraIngotSpawner/compare/v1.0.2...v1.0.3
[1.0.2]: https://github.com/TavstalDev/yggraIngotSpawner/compare/v1.0.1...v1.0.2
[1.0.1]: https://github.com/TavstalDev/yggraIngotSpawner/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/TavstalDev/yggraIngotSpawner/releases/tag/v1.0.0
