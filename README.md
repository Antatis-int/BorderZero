# Border Zero

Between the cracks of the world...

Border Zero is a Minecraft Forge mod for 1.20.1. It adds new items, equipment,
entities, effects, world content, and Origins-related gameplay built around the
Border Zero setting.

## Features

- Custom items, equipment, syringes, enchantments, and Curios accessories.
- Dustlight equipment and related fuel or charging mechanics.
- Shining crystal materials, arrows, ore, particles, sounds, and recipes.
- Custom entities such as the Micro Vespar Star.
- Custom effects, damage types, loot tables, advancements, and world generation.
- Optional Origins Forge origin data and powers.

## Requirements

- Minecraft 1.20.1
- Minecraft Forge 47.x
- GeckoLib 4.4.9 or newer
- Curios API for Forge 1.20.1
- Origins Forge 1.20.1-1.10.0.9 or compatible version, optional but required for
  the Origins content

## Installation

1. Install Minecraft Forge for Minecraft 1.20.1.
2. Install the required dependencies.
3. Place the Border Zero mod jar in the `mods` folder.
4. Start the game with the matching Forge profile.

Client and server should use matching Border Zero versions.

## Building

This project uses Gradle and ForgeGradle.

On Windows:

```powershell
.\gradlew build
```

On Linux or macOS:

```bash
./gradlew build
```

The built jar is generated under `build/libs`.

## Development

Useful Gradle tasks:

```powershell
.\gradlew compileJava
.\gradlew processResources
.\gradlew runClient
.\gradlew runServer
```

The mod id is `border_zero`.

## License

Border Zero uses separate licenses for code and assets:

- Source code: GPL-3.0-only
- Assets: CC BY-SA 4.0

Assets include textures, models, sounds, language files, data files, and other
non-code resources unless otherwise stated.

## Credits

Created by EsKaler-Ori/Planner Saiba Momoi and Lyra-IX.
