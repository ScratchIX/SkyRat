# SkyRat Development Roadmap

**Last updated:** 2026-10-14  
**Project:** SkyRat — client-side Hypixel SkyBlock QoL mod  
**Current target:** Minecraft 1.26.2 / Fabric / Java 25  
**Purpose:** Private development tracker for the project owner. This is a plan, not a promise that every feature will ship.

## Status key
- **DONE** — implemented and reported working, or documented in project history.
- **IN PROGRESS** — implementation exists but is incomplete, needs refinement, or needs more verification.
- **NEXT** — highest-priority upcoming work.
- **PLANNED** — agreed future work not yet implemented.
- **VERIFY** — recorded in project history, but should be retested before release.

Dates are recorded only where supported by the available history. Older PR summaries did not expose exact merge dates, so PR numbers are used as traceable milestones instead of inventing dates. Add confirmed commit/merge dates and test dates when available.

## 1. Current status at a glance

| Area | Status | Notes |
|---|---|---|
| Minecraft 1.26.2 migration | DONE / VERIFY | Migration documented in PR #8; run a clean build and in-game regression pass before release. |
| Core module framework | DONE / VERIFY | Module lifecycle, categories, registration and failure handling. PRs #2 and #5. |
| Persistent config and keybinds | DONE / VERIFY | Versioned config, safe saves/recovery, module states, keybinds and presets. PRs #4 and #5. |
| Toggle Sprint | DONE | Implemented and reported working. |
| No Fire overlay | DONE | Implemented and reported working; vanilla full-screen fire overlay is suppressed while enabled. Migrated from the earlier Low Fire implementation during 1.26.2 work. |
| Main SkyRat GUI / module toggles | DONE / VERIFY | GUI is connected to module state and toggles. Preserve the existing appearance unless a separate UI task is approved. |
| Widget editor and saved positions | DONE / VERIFY | Overlay/widget framework and drag-to-position editor exist; positions persist. |
| Stats HUD/widgets | IN PROGRESS | Foundation and settings exist, but stat mapping/availability, layout, design and display conditions need work. |
| Action-bar parser | IN PROGRESS | Live resource parsing exists; harden and validate edge cases. |
| Tab-list parser | IN PROGRESS | Live stat/context parsing exists; broaden supported data and improve reliability. |
| Island recognition | DONE / VERIFY | The mod can identify the island/area. This is distinct from activity/floor recognition. |
| Scoreboard parser | PREPARING | Empty `SkyblockScoreboardParser.java` and `SkyblockScoreboardData.java` placeholders added directly to the existing Core skyblock package on 2026-10-14. No parser, reader, model or runtime integration exists yet. |
| Dungeon floor recognition | NEXT AFTER SCOREBOARD | Owner has a proposed fix/approach. Recognition belongs in optional Combat/Dungeons, not Core. |
| Waypoint framework | DONE FOUNDATION / PLANNED EXPANSION | Shared model/manager exists; coordinate, island context, rendering/editing/persistence and route features need development. |
| Notifications | DONE FOUNDATION / VERIFY | Central API and startup/module-load reporting are documented in PR #5. |
| Pets, pet level/XP, SkyBlock level/XP, Museum progress | PLANNED | Collect and normalize data where available; do not claim support until implemented and tested. |
| Optional category modules | PLANNED | Develop General, Combat, Mining, Fishing, Farming and other categories independently. |

## 2. Architecture rules — preserve these

These are explicit project requirements.

1. **Core contains shared infrastructure, not every gameplay feature.** Core owns reusable systems such as parsers, normalized data/state, event and lifecycle infrastructure, configuration, keybinds, notifications, overlays/widgets and the shared waypoint foundation.
2. **Core parsers collect generic information.** The scoreboard parser belongs in Core because scoreboard data can support multiple categories. Apply the same principle to reusable tab-list and action-bar parsing.
3. **Optional modules interpret shared data for their own activities.** Combat interprets shared data for dungeon floors, Kuudra encounters/floors, Slayer bosses, Voidgloom encounters and dungeon-specific party/role information.
4. **Keep dependencies one-way.** Core must not depend on optional modules. Optional modules may consume Core services and data.
5. **Users should install only the categories they want.** Installing Mining must not enable or require Dungeon, Slayer, Kuudra or other Combat-only features. Avoid pulling category-specific logic, data handling, assets or storage into unrelated modules without a genuine shared requirement.
6. **Separate collection, interpretation and presentation.** Collect raw signals, normalize them into shared data models, interpret them in the relevant module, then decide what to display based on context and user settings.
7. **Be context-aware.** Data being available does not automatically mean it should be shown everywhere. Use island/activity context and data availability to decide which stats/widgets are relevant.
8. **Quality over speed.** Prefer maintainable implementations, clear boundaries, regression checks and in-game verification. Do not mark work DONE merely because it compiles.

## 3. Completed foundation and user-visible features

### Core and developer infrastructure
- **DONE — Initial core/module architecture.** Core initialization, module abstraction, categories, manager, and initial config/event/keybind scaffolding. Historical reference: PR #2.
- **DONE — Module lifecycle hardening.** Metadata validation, safer enable/disable lifecycle, failure tracking and module count/failure accessors. PR #5.
- **DONE — Persistent configuration foundation.** Config versioning, atomic temporary-file saves with fallback, safe handling of missing/corrupt config, module states, keybinds and presets. PRs #4 and #5.
- **DONE — Event foundation.** Reusable event abstraction and central client-tick event; Toggle Sprint and Keybind Manager use it. PR #5.
- **DONE — Command foundation.** /sr and /skyrat command families, GUI/help/update/failure commands, category commands and aliases. PR #5.
- **DONE — Notifications foundation.** Central info/success/warning API, startup summary, module-load summary, failure warning and an extensible destination design. PR #5.
- **DONE — Overlay/widget foundation.** Reusable overlay and widget interfaces/managers, persisted widget positions, rendering integration and drag-to-position widget editor. PR #5.
- **DONE — Waypoint foundation.** Shared waypoint model and manager exist. This is not the complete waypoint/route feature set. PR #5.
- **DONE — Minecraft 1.26.2 migration baseline.** Client initialization, command/screen API adjustments, No Fire implementation, screen-effect invoker, project metadata and README changes documented in PR #8. Revalidate current build/runtime before release.
- **DONE — No Fire.** User-visible toggle suppresses the standard full-screen fire overlay while enabled. Originated as Low Fire and carried forward through migration. PRs #3, #4 and #8.
- **DONE — Toggle Sprint.** User-visible toggle sprint functionality is implemented and reported working. PRs #4 and #5.
- **DONE — Main feature-toggle GUI.** GUI toggles registered features and is connected to the module system. Preserve the established interface.
- **DONE — Stats settings/visibility foundation.** Stats settings UI, category scrolling, settings button, widget visibility configuration and persistence are documented in PR #7. This does not mean every stat/display rule is complete.
- **DONE — Action-bar resource collection foundation.** Health, defense, mana, overflow mana and vitality are supported in the current documented implementation.
- **DONE — Tab-list statistic collection foundation.** Current implementation maps supported tab labels into the shared SkyBlock stats model and extracts current area/player-count information. PR #9.
- **DONE — Context-aware stat availability foundation.** A Stats widget can be hidden when its particular stat is unavailable instead of always displaying an empty placeholder. PR #9.
- **DONE — Island/area recognition.** Owner confirms island/area recognition currently works. Do not confuse this with dungeon-floor or activity recognition.

## 4. Active work and immediate priorities

The order below reflects the latest project discussion as of **2026-10-14**.

### NEXT 1 — Generic scoreboard parser in Core
**Status:** PREPARING (directories only; implementation is NEXT)  
**Target date:** Not scheduled; prioritize next.

- [x] Inspect the current 1.26.2 parser/data package layout to place the scaffold alongside existing Skyblock parsers. (2026-10-14)
- [x] Create two empty Java placeholder files (`SkyblockScoreboardParser.java` and `SkyblockScoreboardData.java`) alongside existing Skyblock parsers; no Java implementation. (2026-10-14)
- [ ] Inspect the relevant runtime APIs and complete a design review before implementing scoreboard parsing.
- [ ] Add a generic scoreboard reader/parser in Core that exposes current lines and parsed structured entries.
- [ ] Separate raw scoreboard capture from interpretation so multiple modules can reuse it.
- [ ] Handle formatting/color codes, changing lines, missing lines and partial/temporary scoreboard states.
- [ ] Expose normalized data through a shared API without hard-coding dungeon-only assumptions into Core.
- [ ] Identify useful shared values where present: profile, purse, bank, area/activity text and other scoreboard-provided fields. Treat fields as optional and context-dependent.
- [ ] Add useful diagnostic logging/inspection without spamming normal gameplay.
- [ ] Verify updates and clearing when scoreboard content changes, disappears or the player changes location.
- [ ] Document supported fields and limitations.

**Acceptance criteria:** Core provides reliable generic scoreboard data to any installed module. No dungeon/Slayer/Kuudra interpretation is added to Core.

### NEXT 2 — Dungeon-floor recognition in Combat/Dungeons
**Status:** NEXT AFTER SCOREBOARD  
**Target date:** After scoreboard parser integration; not scheduled.

The owner has a proposed fix/approach. Retrieve that exact approach from the relevant project conversation before implementing; do not substitute a guess.

- [ ] Use generic Core scoreboard data as an input.
- [ ] Implement floor/activity interpretation in Combat/Dungeons, not Core.
- [ ] Recognize the current floor where signals support it.
- [ ] Keep “on an island,” “in a dungeon” and “on dungeon floor X” as distinct states.
- [ ] Handle transitions, loading delays, absent/ambiguous text and leaving the dungeon without stale floor values.
- [ ] Add diagnostics for unknown layouts.
- [ ] Test in-game and record which floors/states have been verified.

**Acceptance criteria:** Core stays generic; floor recognition is only available when the relevant optional Combat/Dungeons functionality is installed.

### IN PROGRESS — Continue action-bar and tab-list parser work
- [ ] Audit supported labels, glyph/formatting variants, numeric formats and parser failure cases.
- [ ] Keep action-bar and tab-list sources separate while mapping them into a common normalized data model.
- [ ] Establish precedence/conflict rules when a value appears in multiple sources.
- [ ] Track freshness/availability so old values do not remain visible after a source stops reporting them.
- [ ] Expand collection only when data can be interpreted with reasonable confidence.
- [ ] Keep diagnostics useful during development and quiet during normal play.

### IN PROGRESS — Identify and map useful stats/data
The goal is to collect as much relevant information as can be reliably obtained, then decide what to display based on meaning and context.

- [ ] Health, max health, defense, mana, overflow mana, vitality and other exposed stats.
- [ ] Current island/area and activity context.
- [ ] Current profile, purse and bank where exposed by reliable sources.
- [ ] Party members and party metadata where available.
- [ ] Dungeon floor/state through Combat/Dungeons interpretation.
- [ ] Pets: active pet, pet type, level, XP and related data where exposed.
- [ ] SkyBlock level and SkyBlock XP/progress where exposed.
- [ ] Museum completion/progress where exposed.
- [ ] Other useful SkyBlock stats/progression discovered during investigation.

For each field, document source, parser, confidence, update behavior, context where it appears and test coverage. Do not fabricate missing values or assume every source exposes every field.

### IN PROGRESS — Rework Stats HUD widgets
This is both a data/functionality task and a UI design task.

- [ ] Investigate the reported Health widget displaying -- when a usable value should be available.
- [ ] Verify each widget against live game data and confirm source and availability state.
- [ ] Redesign widget appearance for consistency, readability, spacing, alignment and a cleaner presentation.
- [ ] Define display rules: which stats appear on which islands/activities and only when data is available.
- [ ] Hide irrelevant/empty widgets when the current context cannot provide their values.
- [ ] Preserve configured visibility and positions.
- [ ] Check GUI scaling, resizing, overlap and long/large values.
- [ ] Keep user customization separate from automatic context-aware visibility.

### PLANNED — Structured vanilla/Hypixel GUI suppression
Build a maintainable system for identifying and selectively suppressing standard GUI elements, rather than unrelated one-off removals.

- [ ] Investigate reliable interception points for individual vanilla/Hypixel GUI elements.
- [ ] Define a maintainable registry/configuration for suppressible elements.
- [ ] Start with standard hearts and other requested standard SkyBlock HUD elements.
- [ ] Ensure suppression is selective, reversible and independent of unrelated rendering.
- [ ] Test different GUI scales, contexts and screen states.
- [ ] Keep custom SkyRat widgets independent of the elements being hidden.

## 5. Alpha roadmap: unique SkyRat features before broad category coverage

**Goal:** Finish the core infrastructure and distinctive SkyRat features that make the mod useful on its own. Avoid building a large catalogue of category-specific features before shared data, UI and context foundations are reliable.

### Alpha foundation
- [ ] Finish and validate shared data collection across scoreboard, tab list, action bar, chat and client state where appropriate.
- [ ] Add normalized game/context state recording known values, source, freshness and confidence.
- [ ] Keep generic collection separate from module-specific interpretation.
- [ ] Finish stat identification, widget availability rules and widget redesign.
- [ ] Implement structured GUI suppression.
- [ ] Build diagnostics for inspecting parsed data and context during testing.
- [ ] Confirm config migration, persistence and safe recovery as settings grow.
- [ ] Maintain a verified feature inventory and regression checklist.

### Party and activity awareness
- [ ] Recognize party members and available party state from reliable signals.
- [ ] Keep general party data reusable where appropriate, but put dungeon role recognition and dungeon-specific party interpretation in Combat/Dungeons.
- [ ] Establish shared activity/context signals without moving activity-specific feature logic into Core.
- [ ] Clear old activity data on transitions.

### Pets, progression and account data
- [ ] Active pet, pet level and pet XP.
- [ ] SkyBlock level and SkyBlock XP/progress.
- [ ] Museum progress.
- [ ] Profile, purse and bank where supported by trustworthy in-game data.
- [ ] Determine whether each field comes from scoreboard, tab list, chat, client state or a permitted API; document limitations.

### Waypoints and coordinate infrastructure
This is an early architectural priority because multiple future categories will depend on it.

- [ ] Define a shared coordinate/waypoint representation with clear world/island context.
- [ ] Define island/activity association so coordinates are not interpreted in the wrong context.
- [ ] Support waypoint creation, display, editing, deletion and persistence.
- [ ] Handle world/dimension transitions and unavailable context safely.
- [ ] Add shared route/path primitives only where useful across multiple modules.
- [ ] Keep route definitions and behavior in the relevant optional module when activity-specific.
- [ ] Plan route data versioning and maintainable route updates.

### Quality and release readiness
- [ ] Test fresh, existing, missing, corrupt and upgraded config files.
- [ ] Test enable/disable lifecycle, keybinds, GUI, notifications and widget-position persistence.
- [ ] Test parser behavior when sources are missing, change rapidly or use unfamiliar formatting.
- [ ] Test island/activity transitions for stale-data regressions.
- [ ] Run a clean Minecraft 1.26.2 build and in-game smoke test before marking milestones DONE.
- [ ] Keep README aligned with actual tested behavior.

## 6. Optional category modules — develop one category at a time

Begin broad category development once the Alpha foundation is stable. The proposed order is General, Combat, Mining, then Fishing/Farming and other categories. Reorder only deliberately; do not blur category boundaries.

### General
**Status:** PLANNED — first category after Alpha foundation.
- [ ] General island/activity helpers and event awareness.
- [ ] Chocolate Factory features.
- [ ] Diana / Mythological Ritual assistance.
- [ ] Fishing Festival and other shared event support where appropriate.
- [ ] Other general-purpose features that do not belong exclusively to Combat, Mining, Fishing or Farming.

A feature used by multiple categories may use shared Core data, but user-facing behavior should live in the narrowest appropriate module. For example, shared event data can be generic, while Mining Fiesta tools belong in Mining.

### Combat / Dungeons
**Status:** PLANNED — dungeon-floor recognition is an immediate prerequisite task.
- [ ] Dungeon state and floor recognition.
- [ ] Dungeon party and role recognition.
- [ ] Dungeon-specific overlays, indicators and notifications.
- [ ] Dungeon routes using shared waypoint/coordinate infrastructure.
- [ ] Kuudra encounter/floor recognition and related features.
- [ ] Slayer boss recognition and related features.
- [ ] Voidgloom and other boss-specific recognition/features.
- [ ] Combat-specific context-aware HUD elements.

Dungeon, Kuudra, Slayer and boss interpretation must stay in optional Combat (or a submodule installed only with it). Generic data sources remain in Core.

### Mining
**Status:** PLANNED — after Combat in the proposed sequence.
- [ ] Mining Fiesta features.
- [ ] Gemstone mining assistance.
- [ ] Etherwarp/etherium-related mining helpers; clarify exact intended scope before implementation.
- [ ] Crystal Hollows and Crystal Nucleus tracking/assistance.
- [ ] Mining routes and route guidance.
- [ ] Mining-specific waypoint sets and coordinate/context logic.
- [ ] Mining-specific event recognition and overlays.

Mining must not include or activate Combat/Dungeons features merely because some input data is shared.

### Fishing
**Status:** PLANNED.
- [ ] Fishing-specific progression, event and activity features.
- [ ] Fishing Festival assistance where not better handled as shared General event infrastructure.
- [ ] Fishing-specific interpretation, overlays and notifications.

### Farming
**Status:** PLANNED.
- [ ] Farming-specific features and progression/activity helpers.
- [ ] Farming-specific context, overlays and notifications.

### Further categories
**Status:** PLANNED.
- [ ] Add categories only when they provide a clear benefit as separately installable modules.
- [ ] Keep category dependencies explicit and minimal.
- [ ] Avoid duplicating a feature across categories unless shared behavior genuinely requires it.

## 7. Suggested implementation sequence

1. **Scoreboard parser in Core.**
2. **Dungeon-floor recognition in Combat/Dungeons**, using the owner's proposed fix.
3. **Parser hardening and diagnostics** for scoreboard, tab list and action bar.
4. **Finish stat mapping and availability/freshness behavior.**
5. **Rework Stats HUD design and context-aware visibility.**
6. **Structured GUI suppression** for standard vanilla/Hypixel HUD elements.
7. **Shared normalized context/data state**, if inspection shows existing infrastructure does not already provide it.
8. **Party recognition and Alpha progression data** (pets, pet level/XP, SkyBlock level/XP, Museum progress, profile/purse/bank where available).
9. **Island-aware waypoint and coordinate infrastructure.**
10. **Complete Alpha-specific features and regression pass.**
11. **General module.**
12. **Combat module expansion** (Dungeons, Kuudra, Slayer, bosses).
13. **Mining module** (Fiestas, gemstone mining, Crystal Hollows/Nucleus, routes).
14. **Fishing, Farming and further optional modules.**

If inspection shows a prerequisite already exists, verify and document it instead of reimplementing it.

## 8. Data-source and parser checklist

For every data field, record:
- **Source:** scoreboard, tab list, action bar, chat, client state or permitted API.
- **Ownership:** generic Core collection or module-specific interpretation.
- **Availability:** always present, context-dependent, delayed or sometimes unavailable.
- **Freshness:** how stale data is detected and cleared.
- **Confidence:** can a real value be distinguished from a partial/ambiguous match?
- **Presentation:** which module/widget uses it and under what visibility rules?
- **Testing:** which locations, activities, transitions and edge cases were verified?
- **Storage:** does it need persistence? Avoid storing transient data unnecessarily.

Collecting data does not mean displaying every field. First determine what a signal means and how reliable it is in each context; then choose its consumer and visibility rule.

## 9. Known bugs, limitations and verification tasks

- [ ] Investigate the reported Health widget -- display and verify the full path from source parsing to normalized state to rendering.
- [ ] Dedicated generic scoreboard parsing is not yet available.
- [ ] Dungeon floor information is not currently parsed; this is separate from working island recognition.
- [ ] Contextual statistics depend on what Hypixel exposes in the current tab layout.
- [ ] Some areas expose only a subset of stats; unavailable stats should be hidden rather than shown misleadingly.
- [ ] Stats widget visual design and context/visibility behavior need further work.
- [ ] Verify parser behavior when changing island/activity, when a source temporarily disappears, and with unfamiliar formatting.
- [ ] Re-run a clean build and in-game regression tests after changes to the Minecraft 1.26.2 codebase.

A fix is not complete until the relevant in-game behavior has been tested.

## 10. Historical project milestones

Exact calendar dates for older milestones were not available in the repository-history summary used to create this roadmap. PR numbers provide traceable history; fill in exact merge/commit dates after checking GitHub.

| Milestone | Recorded work | Reference |
|---|---|---|
| Initial GUI / project work | Initial feature GUI work | PR #1 |
| Core foundation | Core initializer, module/category framework, config/event/keybind scaffolding and category structure | PR #2 |
| First user-visible overlay feature | Low Fire module and GUI toggle | PR #3 |
| Keybind/config foundation | Toggle Sprint, RShift GUI keybind, module keybinds, presets and persistent config | PR #4 |
| Core framework polish | Module lifecycle, config hardening, events, commands, notifications, overlays/widgets and waypoint foundation | PR #5 |
| Alpha baseline / migration preparation | Alpha 0.8.0 baseline preparation and Minecraft 1.26.2 migration plan | PR #6 |
| Stats UI recovery | Stats registration/lifecycle, HUD visibility settings, widgets, settings screen/button and persistent visibility | PR #7 |
| Minecraft 1.26.2 migration | Migration work, No Fire implementation and updated project metadata/docs | PR #8 |
| Live SkyBlock data foundation | Action-bar/tab-list stat parsing, context-aware availability, area/player-count extraction | PR #9 |

### Roadmap change log
- **2026-10-14:** Began scoreboard-parser preparation. Added empty `SkyblockScoreboardParser.java` and `SkyblockScoreboardData.java` files directly under the existing Core skyblock package. No Java implementation, parsing, data reading, registration or runtime behavior was added; implementation and testing remain pending.
- **2026-10-12:** Created this consolidated roadmap from available SkyRat conversation context, repository README and recorded PR summaries. Captured completed user-visible features, active parser/widget work, scoreboard-first priority, Combat-owned dungeon-floor recognition, modular distribution rules, and future Alpha/category plans.

When changing status, include the date, evidence (PR/commit/test), and whether the result was build-verified and/or tested in-game. Keep this as the single high-level planning reference; implementation-specific technical notes may live in code comments or separate docs.
