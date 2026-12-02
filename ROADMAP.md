# SkyRat Development Roadmap

**Last updated:** 2026-12-02
**Project:** SkyRat — Client-side Hypixel SkyBlock QoL mod
**Current target:** Minecraft 1.26.3 / Fabric / Java 25

This document tracks the development, current state, and future direction of SkyRat. It is a private development roadmap, not a promise that every planned feature will be implemented.

## Status Key

- **DONE** — Implemented and confirmed working.
- **IN PROGRESS** — Implemented partially, actively being developed, or awaiting further refinement.
- **VERIFY** — Implemented but requires additional testing or regression checks.
- **PLANNED** — Potential future development.

---

## 1. Current Project Status

| Area | Status | Notes |
|---|---|---|
| Minecraft 1.26.3 migration | DONE | Successfully migrated from 1.26.2 and tested in-game. |
| Fabric integration | DONE | Client-side Fabric environment. |
| Core module framework | DONE | Module registration, categories, lifecycle and configuration. |
| Keybind management | DONE | Updated for the 1.26.3 input system. |
| SkyBlock data collection | DONE / IN PROGRESS | Multiple data sources implemented; Stats widgets still being developed. |
| Stats HUD and widgets | IN PROGRESS | Data collection and display systems are functional, but further development is needed. |
| Chat processing | DONE | Chat parsing, message history and listener infrastructure. |
| GUI and widget editor | DONE / VERIFY | Main interface and widget editing system migrated. |
| Quality-of-life modules | DONE | Several modules implemented and tested. |
| Future feature expansion | PLANNED | Large backlog of potential features and improvements. |

---

## 2. Core Infrastructure

### Module System
- [x] Modular feature architecture.
- [x] Module categories.
- [x] Module registration and management.
- [x] Module enable/disable lifecycle.
- [x] Persistent module configuration.
- [x] Support for modules without keybinds.

### Keybind System
- [x] Centralized keybind management.
- [x] Keybind registration and handling.
- [x] Minecraft 1.26.3 input API migration.
- [ ] Further input configuration options.

### Configuration
- [x] Persistent configuration framework.
- [x] Module state persistence.
- [x] Keybind configuration.
- [ ] Expanded configuration options.
- [ ] Configuration profiles and presets.
- [ ] Import/export configuration support.

### Commands
- [x] Client-side command framework.
- [x] Command aliases.
- [ ] Additional commands and utilities.

### Notifications
- [x] Notification framework.
- [x] Initialization failure reporting.
- [x] Module-related notifications.
- [ ] Additional notification customization.

---

## 3. SkyBlock Data Systems

SkyRat uses multiple sources of information exposed by Hypixel and Minecraft to collect relevant SkyBlock data.

### Action Bar
- [x] Action bar message parsing.
- [x] Health collection.
- [x] Mana collection.
- [x] Overflow mana collection.
- [x] Defense collection.
- [x] Vitality collection.

### Tab List
- [x] Tab list data collection.
- [x] Tab list parsing.
- [x] Context-dependent statistic availability.
- [x] Collection of additional player statistics when exposed by Hypixel.
- [ ] Expanded statistic coverage.
- [ ] Improved handling of changing tab layouts.

### Scoreboard
- [x] Scoreboard data collection.
- [x] Scoreboard parsing.
- [ ] Expanded scoreboard information support.
- [ ] Improved context detection.

### Boss Bar
- [x] Boss bar data collection.
- [x] Boss bar parsing.
- [ ] Additional boss bar information support.

### Chat
- [x] Chat message collection.
- [x] System message parsing.
- [x] Chat message history.
- [x] Chat listener infrastructure.
- [ ] Expanded message recognition.
- [ ] Additional event detection.

### Data System Improvements
- [ ] More reliable data synchronization.
- [ ] Improved handling of missing or unavailable information.
- [ ] Better detection of SkyBlock locations and activities.
- [ ] Expand the available data sources.
- [ ] Reduce unnecessary processing and improve efficiency.

---

## 4. GUI and Widgets

### Main Interface
- [x] Custom SkyRat screen.
- [x] Module display and controls.
- [x] Module categories.
- [x] Module interaction.
- [ ] Additional interface customization.
- [ ] Further visual refinements.

### Widget Framework
- [x] Widget framework.
- [x] Widget management.
- [x] Saved widget positions.
- [x] Widget editor screen.
- [x] Widget positioning and editing.
- [ ] Expanded widget configuration.
- [ ] More widget types.
- [ ] Improved widget layout options.

### Stats HUD and Stats Widgets

**Status: IN PROGRESS**

The Stats system is one of SkyRat's main development areas. It collects player statistics from multiple sources and makes them available for HUD widgets.

Implemented:
- [x] Action bar resource parsing.
- [x] Tab list statistic parsing.
- [x] Context-aware statistic availability.
- [x] Health, mana and other resource data.
- [x] Support for additional statistics when exposed by Hypixel.

Still in development:
- [ ] Expand the available statistics.
- [ ] Improve widget customization.
- [ ] Improve statistic selection and filtering.
- [ ] Refine widget layouts and presentation.
- [ ] Improve handling of unavailable statistics.
- [ ] Additional Stats widget types.
- [ ] Further in-game testing and refinement.

---

## 5. Existing Features and Modules

### General
- [x] Core module framework.
- [x] Module configuration.
- [x] Keybind management.
- [x] SkyRat GUI.
- [x] Notification system.
- [x] Client commands.

### Quality of Life
- [x] Toggle Sprint.
- [x] No Fire.
- [x] No Chat Spam.

### Dungeons
- [x] Auto GG.
    - Detects the Catacombs completion sequence.
    - Automatically sends GG after a completed dungeon run.

### Other Systems
- [x] Waypoint framework.
- [x] Widget framework.
- [x] Stats HUD infrastructure.

---

## 6. Minecraft and Fabric Compatibility

### Minecraft 1.26.3
- [x] Update project dependencies.
- [x] Update Fabric Loom and Gradle configuration.
- [x] Update Minecraft-related APIs.
- [x] Migrate client input handling.
- [x] Update GUI and screen implementations.
- [x] Update mixins and accessors.
- [x] Update mod metadata.
- [x] Successful compilation.
- [x] In-game functionality testing.

### Future Compatibility
- [ ] Keep dependencies updated.
- [ ] Monitor Minecraft and Fabric changes.
- [ ] Maintain compatibility with future Minecraft versions.
- [ ] Review mixins and accessors after major updates.
- [ ] Perform regression testing after migrations.

---

## 7. Planned Features and Future Development

This section is an open backlog. Items are ideas for future development, not confirmed release commitments.

### General Quality of Life
- Additional automation and convenience modules.
- More configurable player utilities.
- Improved inventory management.
- Additional movement-related features.
- Customizable alerts and notifications.
- More client-side quality-of-life options.

### Dungeons
- Additional dungeon automation and convenience tools.
- Dungeon event detection.
- Improved dungeon information displays.
- More dungeon-related HUD widgets.
- Additional dungeon statistics and tracking.

### Combat
- Combat-related HUD information.
- Additional combat statistics.
- Improved damage and event tracking.
- More configurable combat utilities.

### Mining
- Mining-related HUD widgets.
- Mining event detection.
- Mining statistics and tracking.
- Additional mining convenience features.

### Farming
- Farming statistics.
- Farming event detection.
- Farming-related HUD widgets.
- Additional farming utilities.

### Fishing
- Fishing event detection.
- Fishing statistics and tracking.
- Fishing-related HUD widgets.
- Additional fishing convenience features.

### Fishing, Farming, Mining and Other Activities
- More activity-specific information.
- Better tracking of progress and statistics.
- Customizable activity HUDs.
- Additional context-aware features.

### GUI and Customization
- More widget types.
- Additional HUD customization.
- Custom colors and themes.
- More flexible widget positioning.
- Additional configuration presets.
- Improved user experience and interface design.

### Data and Tracking
- Expanded SkyBlock data collection.
- More advanced event detection.
- Additional player statistics.
- Historical statistics and session tracking.
- Improved data reliability.
- More intelligent context detection.

### Long-Term Ideas
- Larger modular feature ecosystem.
- More advanced automation.
- Additional integrations between modules.
- Expanded customization and personalization.
- Further performance and architecture improvements.

---

## 8. Development Priorities

The following priorities provide general direction for ongoing development.

1. **Stats system:** Continue expanding and refining Stats widgets.
2. **Data collection:** Improve the reliability and coverage of SkyBlock data.
3. **Existing modules:** Maintain and improve current functionality.
4. **New features:** Gradually expand the available module selection.
5. **GUI and widgets:** Improve customization and usability.
6. **Compatibility:** Keep SkyRat updated with Minecraft and Fabric.
7. **Testing:** Verify functionality after significant changes.

---

## 9. Project Philosophy

SkyRat is intended to be a modular, expandable and customizable client-side Hypixel SkyBlock utility mod.

Development should prioritize:

- Useful functionality over unnecessary complexity.
- A clean and maintainable codebase.
- Modular and reusable architecture.
- Reliable data collection.
- Customization and user control.
- Performance and stability.
- Continuous expansion through new features.

The roadmap will evolve as development progresses. Features may be added, changed, postponed or removed as the project develops.