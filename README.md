# crzv client

Fabric visual client for **Minecraft 1.20.1** (client-side only).

Open the menu with **Right Shift**. Right-click a module card (or press the three-line button) for its options and a live preview.
Click the key chip on a module to bind a key (Backspace clears, Esc cancels).

## Modules
Block Overlay, Custom Sky (Dark Lightning / Sakura / Space / Nebula), Fullbright, Clear Weather,
Clear Liquids, Freelook (default key: Left Alt, hold), HUD.

## Build
**GitHub (easiest):** push this folder to a repo, open the *Actions* tab, run *Build crzv client*, download the `crzv-client` artifact.

**Locally:** install JDK 17 and Gradle 8.5, then run `gradle build`. The jar is in `build/libs/crzv-client-1.0.0.jar`.

## Install
Install Fabric Loader for 1.20.1 and Fabric API, then drop the jar in `.minecraft/mods`.
