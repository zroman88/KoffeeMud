# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

KoffeeMud is a fork of CoffeeMud, a Java-based MUD (Multi-User Dungeon) game engine supporting fantasy and sci-fi game worlds. Version 5.11.0.3, licensed Apache 2.0. The upstream repository is https://github.com/bozimmerman/CoffeeMud.

## Build Commands

The project uses Apache Ant with Java 1.8 target. Source files are compiled in-place (`.class` files alongside `.java` files).

```bash
# Compile all source
ant compile

# Clean all .class files
ant clean

# Generate Javadoc
ant doc

# Build upgrade tool JAR
ant upgrade-jar
```

Classpath: `.:./lib/js.jar:./lib/jzlib.jar`

Dependencies are only two JARs in `lib/`: Rhino JS engine (`js.jar`) and zlib compression (`jzlib.jar`).

## Running the Server

```bash
# Linux - starts the MUD server
./mud.sh "YourMudName"

# Main class
java -classpath ".:./lib/js.jar:./lib/jzlib.jar" -Djava.awt.headless=true com.planet_ink.coffee_mud.application.MUD "MudName"
```

Main configuration: `coffeemud.ini` (default port 5555). Web admin panel and player web interface are configured in `web/admin.ini` and `web/pub.ini`.

## Testing

There is no standard test runner (no JUnit). The test infrastructure is in-game:
- `com/planet_ink/coffee_mud/Tests/` — test classes (StdTest, PropTest, FormationTest, MiniTSONTest)
- `com/planet_ink/coffee_mud/Commands/Test.java` — admin test command run from inside the MUD
- `com/planet_ink/coffee_mud/application/AutoPlayTester.java` — automated bot player

Tests are run within a live server instance, not as standalone unit tests.

## Architecture

### Source Layout

All Java source lives under `com/` with no separate `src/` directory. Classes compile in-place.

```
com/planet_ink/coffee_mud/          # Main game engine
  application/                      # Entry points (MUD.java, UpgradeTool, etc.)
  core/                             # Framework: interfaces, collections, threads, database, exceptions
  Libraries/                        # ~30 service libraries (combat, mapping, chat, etc.)
  Abilities/                        # Spells, skills, chants, properties (~2500 files, largest subsystem)
  Items/                            # Weapons, armor, containers, furniture
  Commands/                         # 300+ player and admin commands
  MOBS/                             # NPC/creature implementations
  Races/                            # Playable race definitions
  CharClasses/                      # Character class definitions
  Locales/                          # Room types (dungeon, forest, city, underwater, etc.)
  Areas/                            # Zone/area types (grids, planets, ships)
  Behaviors/                        # NPC AI behaviors (aggressive, patrol, merchant)
  Exits/                            # Door and passage types
  Common/                           # Shared data structures (effects, tattoos, factions)
  WebMacros/                        # Web interface template macros
  Tests/                            # Test harness

com/planet_ink/coffee_web/          # Built-in HTTP server
com/planet_ink/fakedb/              # Built-in file-based database (default DB)
com/planet_ink/siplet/              # Siplet web MUD client
```

### Core Design Patterns

**Thread-Group-Scoped Singletons:** `CMLib` and `CMClass` maintain separate instances per ThreadGroup, allowing multiple independent MUD hosts in a single JVM. Always access libraries via `CMLib.xyz()` and classes via `CMClass.getXyz()`.

**Tick-Based Game Loop:** The `ServiceEngine` scheduler groups `Tickable` objects into batches and dispatches them to a thread pool. Default tick interval is 4 seconds (configurable). 28 different TICKID constants control what kind of update an object receives.

**Message/Event System:** All game actions flow through `CMMsg` objects. A source MOB creates a message, the containing Room broadcasts it to all occupants via `okMessage()` (validation) then `executeMsg()` (execution). This is the primary extensibility mechanism.

**Reflection-Based Plugin Loading:** `CMClass` scans directories and loads classes by convention. Each game object type (Ability, Item, MOB, Behavior, etc.) has a corresponding directory. Adding new content means adding a new `.java` file in the right directory. Objects are referenced by their `ID()` string (typically the class name).

**Interface Hierarchy:** `CMObject` → `Tickable` → `Environmental` → `Physical` → `PhysicalAgent`. Most game objects implement one of these. Concrete implementations follow naming conventions: `Std*` (standard base implementations like StdMOB, StdRoom) and `Gen*` (generic/builder-customizable variants).

### Key Singletons and Registries

- **`CMLib`** — Central registry for all library services. Access subsystems via `CMLib.combat()`, `CMLib.map()`, `CMLib.threads()`, etc.
- **`CMClass`** — Factory and classloader for all game objects. Use `CMClass.getAbility("ID")`, `CMClass.getMOB("ID")`, etc.
- **`CMProps`** — Server properties from `coffeemud.ini`.
- **`CMSecurity`** — Security and permissions system.
- **`Log`** — Logging system.

### Startup Sequence

Entry point: `MUD.main()` in `application/MUD.java`. Flow: parse args → load INI → create host ThreadGroup → initialize libraries via CMLib → load database → load world (areas, rooms, MOBs, items) → start tick engine → accept connections.

### Data and Resources

- `coffeemud.ini` — Main server configuration (2500+ lines)
- `resources/` — Game data: help files, quest definitions, faction data, random area templates, skill definitions, MobProg scripts
- `web/` — HTTP server document roots and configuration
- `guides/` — HTML documentation (InstallationGuide, GameBuildersGuide, Programming guide)

### Database

Default database is FakeDB (`com/planet_ink/fakedb/`), a built-in file-based database requiring no external setup. SQL databases are also supported via `DBInterface`/`DBConnector`.
