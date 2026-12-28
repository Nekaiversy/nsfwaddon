# NSFW|Addon

An official addon by Nekaiversy that adds 18+ content to Abjection.

**Project status** — The first playable version moves the suicide and self-harm mechanics out of Abjection. The addon includes their commands, screens, sounds and English and Russian translations.

**Content warning** — This addon depicts suicide and self-harm. It is intended for adults. To play without these features, install only the compatible version of Abjection.

## Installation

1. Set up **Minecraft 26.4.1** with **Java 25**, **Fabric Loader 0.20.1 or newer** and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Put [Abjection 0.4.90](https://github.com/Nekaiversy/abjection/releases/download/raiver/v0.4.90-8884bf62a3804a2810ddfe9c624c11e693c334d6/abjection-0.4.90-raiver-8884bf62a380.jar) and the [NSFW|Addon JAR](https://github.com/Nekaiversy/nsfwaddon/releases) in `mods/`. Remove older copies of both mods.
3. For multiplayer, use matching builds on the server and on each participating client.

**Abjection is required.** Fabric Loader stops before the game starts if Abjection is missing or too old. Abjection works without this addon.

## Build

With JDK 25, run `./gradlew build` or `.\gradlew.bat build` on Windows. Gradle downloads the pinned Abjection build and verifies its SHA-256 checksum. The addon JAR is in `build/libs/`.

[Abjection](https://github.com/Nekaiversy/abjection/tree/raiver) · [MIT license](LICENSE)
