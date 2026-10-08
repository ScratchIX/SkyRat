# SkyRat

SkyRat is a client-side Minecraft mod for Hypixel Skyblock, focused on quality-of-life features, a modular architecture, and a clean interface.

## Current status

SkyRat currently targets **Minecraft 1.26.2** with Fabric.

The current working codebase includes the core module/configuration framework, keybinds, commands, notifications, widgets, waypoints, the Stats HUD, Toggle Sprint, and No Fire.

The Stats system now reads live Skyblock data from both the action bar and the player tab list. General resources such as health, mana, overflow mana, defense, and vitality are collected from the action bar, while broader statistics are collected from tab entries when Hypixel exposes them in the current context.

This project is an active passion project. Features, compatibility, and APIs may change as development continues.

## Requirements

- Minecraft 1.26.2
- Fabric Loader 0.19.5 or newer
- Java 25

## Features

- Modular feature system with categories
- Persistent module configuration
- Keybind management and presets
- SkyRat GUI and module controls
- Widget editor with saved positions
- Configurable Stats HUD
- Live action bar resource parsing
- Live tab-list statistic parsing
- Context-aware statistic availability
- Client commands and command aliases
- Notifications and initialization failure reporting
- Waypoint framework
- Toggle Sprint
- No Fire

## Building

Clone the repository and use the included Gradle wrapper.

On Windows:

```text
gradlew.bat build
```

On Linux/macOS:

```text
./gradlew build
```

The Gradle wrapper is included so the project can be built without requiring a separately installed Gradle version.

## Known bugs and limitations

- Dungeon floor information is not currently parsed from the tab list.
- Contextual statistics are only available when Hypixel exposes the corresponding stat in the current tab layout.
- Some Skyblock areas expose only a subset of the player's statistics, so a configured stat may correctly remain hidden until its data is available.
- The Stats HUD and contextual-stat system are still under active development and may receive further layout and filtering improvements.

## License

SkyRat's original source code and original project assets are provided under the terms in [LICENSE](LICENSE).

Third-party software, libraries, game code, and assets remain subject to their respective licenses and terms. SkyRat does not claim ownership of Minecraft, Fabric, or other third-party components.

## Disclaimer

SkyRat is an unofficial client-side project and is not affiliated with or endorsed by Hypixel, Mojang Studios, Microsoft, or FabricMC. Use the mod at your own discretion and follow the rules of the server or platform on which you use it.
