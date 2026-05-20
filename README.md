# Tank-Wars

A LibGDX desktop tank battle game. The gameplay is organized around domain
objects, rendering, input controls, and a thin LibGDX scene adapter.

## Requirements

- Java 8-compatible source/target settings
- Gradle wrapper configured for Gradle 8.14

## Running

```sh
./gradlew desktop:run
```

Build all classes:

```sh
./gradlew classes
```

## Controls

Menu screens use mouse/touch clicks on the visible buttons.

Gameplay keyboard controls:

- `A` / `Left`: move tank left
- `D` / `Right`: move tank right
- `W` / `Up`: raise barrel angle
- `S` / `Down`: lower barrel angle
- `Q`: decrease shot power
- `E`: increase shot power
- `Space`: fire
- `P`: pause or resume
- `R`: reset match
- `Esc`: return to menu

Gameplay also supports touch/mouse UI buttons for menu, pause, movement, angle,
power, and fire. Tapping the battlefield aims the player tank toward that point
when the player can act.

## Project Structure

- `assets/`: images and map assets loaded by the desktop runtime
- `core/src/com/mygdx/game/TankStars.java`: LibGDX `Game` entry point and shared
  batch lifecycle
- `core/src/com/mygdx/game/*Screen.java`: existing loading, home, menu, and tank
  selection screens
- `core/src/com/mygdx/game/scene`: LibGDX scene adapters, including
  `TankBattleScene`
- `core/src/com/mygdx/game/model`: gameplay state and domain objects
- `core/src/com/mygdx/game/model/weapons`: projectile and weapon physics
- `core/src/com/mygdx/game/view`: gameplay rendering helpers
- `core/src/com/mygdx/game/ui`: gameplay UI helpers
- `desktop/src/com/mygdx/game/DesktopLauncher.java`: desktop launcher

## Build Notes

The Gradle scripts use Java 8 source and target compatibility and Gradle
8.14-compatible task/property APIs. The desktop run task uses `assets/` as its
working directory so LibGDX can resolve texture and map paths.
