# NSFW|Addon

[**Latest release**](https://github.com/Nekaiversy/nsfwaddon/releases/latest) · [Download 0.1.0 (JAR)](https://github.com/Nekaiversy/nsfwaddon/releases/download/v0.1.0/nsfwaddon-0.1.0.jar)

An official addon by Nekaiversy that adds 18+ content to Abjection.

**Project status** — Version 0.1.0 is available for Minecraft 26.4.1 with Abjection 0.4.90 or newer.

**Content warning** — This addon depicts suicide and self-harm. It is intended for adults. To play without these features, install only the compatible version of Abjection.

## Installation

1. Set up **Minecraft 26.4.1** with **Java 25**, **Fabric Loader 0.20.1 or newer** and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Put [Abjection](https://github.com/Nekaiversy/abjection/releases/latest) and [NSFW|Addon](https://github.com/Nekaiversy/nsfwaddon/releases/latest) in `mods/`. Remove older copies of both mods.
3. For multiplayer, use matching builds on the server and on each participating client.

**Abjection is required.** Fabric Loader stops before the game starts if Abjection is missing or too old. Abjection works without this addon.

## Build

With JDK 25, run `./gradlew build` or `.\gradlew.bat build` on Windows. Gradle downloads the pinned Abjection build and verifies its SHA-256 checksum. The addon JAR is in `build/libs/`.

[Abjection](https://github.com/Nekaiversy/abjection) · [MIT license](LICENSE)
