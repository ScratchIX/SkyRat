
# SkyRat

SkyRat is a client-side Minecraft mod for Hypixel SkyBlock, focused on quality-of-life features, modular architecture, and a clean interface.

The project is developed as a personal passion project. Its goal is to provide useful tools and improvements while maintaining a lightweight and modular structure.

**Current release:** 0.1.0 Alpha
**Minecraft version:** 26.3
**Mod loader:** Fabric

This is an early development release. Features, configuration formats, and compatibility may change as development continues.

## Features

SkyRat currently includes:

- Modular feature system with categories
- Persistent module configuration
- Keybind management
- Custom SkyRat GUI
- Widget editor with saved positions
- Configurable Stats HUD
- Live SkyBlock data parsing
- Client commands and command aliases
- Notifications and initialization error reporting
- Waypoint framework
- Toggle Sprint
- No Fire
- No Chat Spam
- Auto GG

Features and compatibility may change as development continues.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API 0.166.0+26.3
- Java 25

## Installation

1. Install Fabric for Minecraft 26.3.
2. Install the required Fabric API version.
3. Download the SkyRat `.jar` file from the [Releases page](https://github.com/ScratchIX/SkyRat/releases).
4. Place the file in your Minecraft `mods` folder.
5. Launch Minecraft using your Fabric installation.

## Building from Source

Clone the repository and use the included Gradle wrapper.

**Windows:**

```bash
gradlew.bat build
```

**Linux/macOS:**

```bash
./gradlew build
```

The resulting mod file will be located in `build/libs/`.

For development environment setup, refer to the [Fabric Documentation](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up).

## Contributions and Redistribution

You are welcome to explore the source code, learn from it, modify it, and create your own versions of SkyRat.

You may redistribute the original or modified versions free of charge, provided that you follow the terms of the [SkyRat Free Access License](LICENSE).

Websites, mod platforms, and other services may host and advertise SkyRat. General website donations and advertising revenue are permitted, provided that access to the mod itself is never sold or restricted behind payment.

## License

SkyRat is distributed under the **SkyRat Free Access License v1.0**.

You are free to use, modify, and redistribute the project, subject to the license conditions.

See [SkyRat Free Access License](LICENSE) for the complete terms.

This is a custom source-available license and is not an OSI-approved open-source license.

## Disclaimer

SkyRat is an unofficial, third-party, client-side Minecraft modification. It is not affiliated with, endorsed by, or associated with Hypixel Studios, Hypixel, Mojang Studios, or Microsoft.

Minecraft and Hypixel SkyBlock are trademarks and properties of their respective owners.

SkyRat is provided as-is, without warranty. Use it at your own discretion. Users are responsible for ensuring that their use of the mod complies with the applicable Minecraft, Fabric, and Hypixel rules and terms.
