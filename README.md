# NSFW|Addon

[**Latest release**](https://github.com/Nekaiversy/nsfwaddon/releases/latest) · [Download 0.3.1 (JAR)](https://github.com/Nekaiversy/nsfwaddon/releases/download/v0.3.1/nsfwaddon-0.3.1.jar)

An official addon by Nekaiversy that adds 18+ content to Abjection.

**Project status** — Version 0.3.0 for Minecraft 26.4.1 requires Abjection 0.4.93 or newer.

**Content warning** — This addon depicts graphic injuries, suicide and self-harm. It is intended for adults. To play without these features, install only the compatible version of Abjection.

## Installation

1. Set up **Minecraft 26.4.1** with **Java 25**, **Fabric Loader 0.20.1 or newer** and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Put [Abjection](https://github.com/Nekaiversy/abjection/releases/latest) and [NSFW|Addon](https://github.com/Nekaiversy/nsfwaddon/releases/latest) in `mods/`. Remove older copies of both mods.
3. For multiplayer, use matching builds on the server and on each participating client.

**Abjection is required.** Fabric Loader stops before the game starts if Abjection is missing or too old. Abjection works without this addon.

## Gameplay

Open `/nsfw gui` to view the current setting. The singleplayer owner and server operators can change it there or with `/nsfw setGoreLvL <level>`. Each world starts on **Medium**. Changes apply immediately and persist when you reopen the world.

| Level | What changes | Totem of Undying |
| --- | --- | --- |
| `low` | Blood appears at 25% opacity. Injuries still affect gameplay. | Normal |
| `medium` | Standard Abjection injuries and movement. | Normal |
| `hard` | Visible wounds, partial loss of balance from 8 blocks and a limited camera roll. | Prevents this death but leaves you unconscious and injured, without the usual potion effects. |
| `realistic` | Ten 3D organs, tissue damage, torso separation and decay. Loss of balance begins at 6 blocks. After at least 16 blocks and one second of falling, you lose control and the camera follows your head. | Breaks halfway through the animation. The item is consumed and you still die. |
| `extreme` | Everything in Realistic, with visible wound detail, earlier loss of balance from 4 blocks, stronger impact rotation, and a sixth fall stage. | Breaks halfway through the animation. The item is consumed and you still die. |

The heart in the medical view follows the patient's pulse on all five levels. The interface is available in English and Russian. See the [changelog](CHANGELOG.md) for upgrade notes.

## Build

With JDK 25, run `./gradlew build` or `.\gradlew.bat build` on Windows. Gradle downloads the pinned Abjection build and verifies its SHA-256 checksum. The addon JAR is in `build/libs/`.

[Abjection](https://github.com/Nekaiversy/abjection) · [MIT license](LICENSE)
