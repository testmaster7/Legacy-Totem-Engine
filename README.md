# Legacy Totem Engine

Made by testmaster7 · [Discord](https://discord.gg/1989xcpvp) · [Latest release](https://github.com/testmaster7/Legacy-Totem-Engine/releases/tag/v0.1.2)

## Fabric downloads

Choose one JAR for your exact Minecraft version. Remove any older copy from your mods folder. Install the matching [Fabric API](https://modrinth.com/mod/fabric-api). Use Java 21 for 1.21.x or Java 25 for 26.x.

[Mod Menu](https://modrinth.com/mod/modmenu) is optional. Open **Mods → Legacy Totem Engine → Configure** to change settings. The interface follows Minecraft’s language setting for Spanish, French, German and Japanese, with English as the fallback.

Version 0.1.2 fixes the particle atlas lookup for white totem pops. Press **U** to open settings.

| Minecraft | Download |
| --- | --- |
| 26.4 | [Download 26.4](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B26.4.jar) |
| 26.3 | [Download 26.3](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B26.3.jar) |
| 26.2 | [Download 26.2](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B26.2.jar) |
| 26.1.2 | [Download 26.1.2](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B26.1.2.jar) |
| 26.1.1 | [Download 26.1.1](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B26.1.1.jar) |
| 26.1 | [Download 26.1](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B26.1.jar) |
| 1.21.11 | [Download 1.21.11](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.11.jar) |
| 1.21.10 | [Download 1.21.10](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.10.jar) |
| 1.21.9 | [Download 1.21.9](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.9.jar) |
| 1.21.8 | [Download 1.21.8](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.8.jar) |
| 1.21.7 | [Download 1.21.7](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.7.jar) |
| 1.21.6 | [Download 1.21.6](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.6.jar) |
| 1.21.5 | [Download 1.21.5](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.5.jar) |
| 1.21.4 | [Download 1.21.4](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.4.jar) |
| 1.21.3 | [Download 1.21.3](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.3.jar) |
| 1.21.2 | [Download 1.21.2](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.2.jar) |
| 1.21.1 | [Download 1.21.1](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.1.jar) |
| 1.21 | [Download 1.21](https://github.com/testmaster7/Legacy-Totem-Engine/releases/download/v0.1.2/legacy-totem-engine-0.1.2%2B1.21.jar) |

An all-in-one client-side totem customization mod featuring adjustable totem size, pop animations, particle effects and inventory highlighting.

## Controls

Press U again or Esc to return. Change the shortcut under Controls → Key Binds → Miscellaneous. Scroll over labels to move through long pages. Scroll over a slider for precise single steps. Drag it for larger changes. The scale slider applies on release.

- **General** controls each module. Restore vanilla disables all effects while preserving values. Reset all replaces seven profiles after confirmation. Expand Advanced for text, background, borders and scale.
- **Totem** controls first-person size and position. Turn off Sync hands for independent sizes. Position is always separate. Advanced rotations affect both hands. Skip equip suppresses the lowering transform on the totem, leaving other items alone.
- **Pop** controls the on-screen item. Test Pop closes the menu and shows the local animation, sound and particles in a loaded world. It does not consume a totem. Time in seconds equals 2 × duration ÷ speed, rounded to ticks with a one-tick minimum. Lock position removes sideways drift. Turning off translation also stops depth movement. Setting size to zero hides only the item. The searchable item selector changes the display only.
- **Particles** controls visible bursts. Negative gravity pulls upward. Speed, outward velocity and axis multipliers affect initial motion. Multiple and gradient use up to six slots. Click a swatch's value to open the picker. Alpha comes last in #RRGGBBAA. The color box and the opacity slider multiply. Select Presets to cycle and edit themes. Disabling all swatches yields white.
- **Highlight** starts off. Enable it to see a sample behind the item. Location switches distinguish inventory, HUD, offhand, creative, containers, ender chests and shulkers. Creative takes precedence inside its screen.
- **Profiles** cycles through seven auto-saving slots. Select a destination before duplicating. Export copies JSON to the clipboard. Import reads JSON from the clipboard after confirmation. Reset profile clears the active slot.

The client stores settings in `config/legacy-totem-engine.json` after 350 ms of inactivity or when leaving the main menu. A malformed configuration is backed up with a .broken timestamp. An unknown schema version disables saving to protect newer data.

## Performance and compatibility

The engine uses vanilla item models and existing particle updates. It skips custom model work at normal pop defaults. A static model is reused for the current activation. Animated models are resolved per frame. Color textures are created only for the picker. Slider labels are cached. The client checks visible slots directly without searching inventories or the world. While particle customization is enabled, player bursts share 96 emission attempts per world tick, with at most 32 per emitter. At high load this can reduce overlapping effects. The game's particle settings can reduce them further.

See [TESTING.md](TESTING.md) for tested combinations and limitations. Avoid stacking mods that alter the same effects until you have checked compatibility.

## Build

For version-specific builds see [ports](ports/README.md). The root project targets 1.21.11. Use JDK 21. Run `gradlew.bat clean build` on Windows or `./gradlew clean build` on Linux or macOS. Use the remapped JAR under build/libs. The Gradle check task includes the standalone configuration and color tests. Dependencies require internet access. The source uses official 1.21.11 names. The rendering mixins are version-specific.

[Reference feature checklist](PARITY.md)
