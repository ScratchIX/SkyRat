# SkyRat

General QoL for Hypixel SkyBlock. Bringing together my most loved features from different mods from 1.8, and features that feel barebones on 1.21 mods.

This is 100% a passion project with no future guarantee, and no promise for updates and fixes. It might not even work as intended.

## Current status

SkyRat currently has a working client-side baseline with its core framework, GUI, configuration, keybinds, notifications, widgets, commands, waypoints, Stats HUD, Low Fire, and Toggle Sprint.

The current working baseline targets Minecraft 1.21.10 and is intended to be preserved as the first public alpha milestone.

## Alpha 0.8.0

Alpha 0.8.0 represents the current working baseline before the Minecraft version migration. The corresponding JAR is intended to be kept as a stable reference build while development moves forward.

This alpha is client-side only and is intended for use with Fabric.

## Minecraft 1.26.2 migration

SkyRat is being migrated to Minecraft 1.26.2 to match the current Hypixel SkyBlock environment and the newer Fabric mod ecosystem.

The migration is being done from a clean Fabric example project. The existing working SkyRat code will be brought over and adapted one issue at a time rather than rewriting the mod from scratch.

The 1.21.10 baseline will remain available as a reference while the 1.26.2 branch is developed.

### Migration goals

- Preserve the existing SkyRat GUI and visual layout.
- Preserve the current module, config, keybind, widget, notification, command, and event architecture.
- Port existing features without changing their intended behavior.
- Update Minecraft, Yarn mappings, Fabric Loader, Fabric API, and related APIs.
- Resolve changed Minecraft/Fabric APIs systematically.
- Verify the migrated build in-game and on Hypixel SkyBlock.
- Keep the migration separate from new feature development where possible.

## Planned development

SkyRat is intended to grow into a modular all-in-one Hypixel SkyBlock client-side mod. Larger feature groups will be developed independently where practical, while the core framework provides shared systems for modules, configuration, GUI, HUD elements, commands, and other utilities.

More features will be added as the project develops.

## Project philosophy

SkyRat is a personal project focused on useful quality-of-life features, a clean interface, and a modular structure. The goal is to combine the features I actually want from existing mods with new features that are missing or feel too barebones elsewhere.

There are no guarantees regarding future updates, compatibility, or support.
