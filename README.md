# Wizard On The Run

A survivors-like game where the player is a wizard that can move and shoot projectiles while constantly being attacked by zombies and skeletons. Includes several levels of increasing difficulty and various upgrades during each level.

## Requirements

- Java Development Kit (JDK) 11 or later — this project was compiled and tested with **Java 27**.
- The JUnit 5 standalone console jar for running the tests, already included in the repo:
  - `lib/junit-platform-console-standalone-6.1.3.jar`
  - (`junit-platform-console-standalone-1.14.3.jar` in the project root is a copy that also works)

## Project Structure

| File | Purpose |
|---|---|
| [`Main.java`](Main.java) | Entry point — builds the JFrame with a title screen, game screen, and end screen |
| [`GamePanel.java`](GamePanel.java) | Core game logic: spawning, movement, collisions, lives, scoring, levels, upgrades |
| [`Sprite.java`](Sprite.java) | Base class for all animated sprites (player, enemies, projectiles, powerups) |
| [`PixelSprite.java`](PixelSprite.java) / individual sprite classes | The wizard, zombie, skeleton, projectile, and powerup sprites |
| [`TitlePanel.java`](TitlePanel.java) | The white title screen shown before each run |
| [`Tests.java`](Tests.java) | JUnit 5 tests covering the non-GUI game logic |
| Image files (`.png`, `.gif`) | Sprites and assets loaded by the game at runtime |

## Compiling

Compile from the project root. All classes are in the default package, so the JUnit jar is only needed on the classpath if you also want to compile the test class.

### Compile the game only

```sh
javac -d out Main.java GamePanel.java TitlePanel.java Sprite.java PixelSprite.java \
      ArrowSprite.java PowerupSprite.java ProjectileSprite.java SkeletonSprite.java \
      TimerSprite.java ZombieSprite.java
```

Or, more conveniently, compile every source file at once (including the tests — this requires the JUnit jar):

```sh
javac -cp "lib/junit-platform-console-standalone-6.1.3.jar" -d out *.java
```

Either command produces `.class` files in the `out/` directory.

## Running the Game

```sh
java -cp out Main
```

A window titled **"Wizard on the Run"** opens on the title screen. Press any of the level buttons to start. Controls:

- **WASD** — move the wizard
- **click** — shoot

Survive the timer to win the level; lose all your lives and the run ends. An upgrade is offered at the 60-second mark of every level.

## Running the Tests

The tests in [`Tests.java`](Tests.java) exercise the game logic without opening any GUI window, so they can be run headless:

```sh
java -jar "lib/junit-platform-console-standalone-6.1.3.jar" \
     --class-path out \
     --select-class Tests
```

Or run every test class found on the classpath:

```sh
java -jar "lib/junit-platform-console-standalone-6.1.3.jar" \
     --class-path out \
     --scan-class-path
```

The console launcher prints a summary (tests found / succeeded / failed) and exits with a non-zero status code if any test fails.

## Quick Reference

```sh
# 1. Compile everything (game + tests)
javac -cp "lib/junit-platform-console-standalone-6.1.3.jar" -d out *.java

# 2. Play
java -cp out Main

# 3. Test
java -jar "lib/junit-platform-console-standalone-6.1.3.jar" --class-path out --select-class Tests
```
