# 0.1.1 white particle update

These JARs use the checksum-verified 0.1.0 releases with a targeted ASM update to Sparks, eight white alpha masks and a version bump. All other existing entries are byte-identical. The source includes the corresponding Java changes. The configuration and palette assertions passed, including white, partial alpha and mixed colors. ASM data-flow verification passed for Sparks in all 18 archives.

No in-game or Fabric launch test has been run on 0.1.1. Test in a loaded world with U → Particles → Presets → White, then Pop → Test Pop. Check single #FFFFFF, Purple + White, opacity, and Vanilla with the same resource packs. Shader lighting or other mods can still modify final screen colors.

## Historical 0.1.0 results

# Fabric port checks

The 18 release JARs were loaded separately on their exact game versions with Fabric Loader 0.20.1 and matching Fabric API. A separate pre-launch test entry point requested class loading of every Mixin target and the main menu, picker, item selector and client initializer. All 18 runs reached the end without a transformation or class loading failure. The entry point exits before opening a window. It is excluded from the mod.

All 17 new ports compiled and passed the standalone assertions in Checks.java. The 1.21 family uses Java 21 bytecode remapped to intermediary. The 26.x family uses Java 25 with unobfuscated names. Each archive passed a ZIP integrity check and contains the matching game dependency, client environment, required Mixin classes and original project icon.

Only the 1.21.11 build has been played in a world. All other versions remain pre-releases. Input, rendering, profile persistence in-game, Mod Menu integration, multiplayer and performance on these versions remain unverified. The 1.21.11 limitations below also apply to the ports.

# Legacy Totem Engine 0.1.0 • test report

**Status** — Single-player test build, Minecraft Java 1.21.11. The exhaustive release checklist is still open.

## Build and package

The environment could download the published dependencies but Gradle could not resolve its Loom plugin. The included Gradle wrapper was generated with Gradle 9.2.1. The distributed build was compiled directly with JDK 21 against the 1.21.11 client mapped with official Mojang names, then remapped to Fabric intermediary with Tiny Remapper 0.12.2 and its Mixin extension. Fabric Loader 0.18.4, Fabric API 0.141.3+1.21.11 and optional Mod Menu 17.0.0 were used. A clean Gradle build remains unverified.

## Evidence

- Assertions exercised 93 option bounds and defaults, seven different profile values across a disk reload, profile copying, malformed JSON recovery, six-slot ordering, editable presets, invalid codes and 10,000 color round trips.
- The shared budget test requested 100 bursts of 32 attempts on each of 10,000 simulated ticks. The per-tick total was 96 every time. This measures the limiter, not FPS.
- A first single-player run used a 1000 × 680 window at GUI scale 2 without Mod Menu. U opened and closed settings. The highlight preview and picker rendered. Changing opacity updated the eight-digit color. Test Pop showed the vanilla item at 35% opacity with independent particles. A physical totem in the test world changed size to 37% and retained the scale when moved to the offhand. Hotbar and offhand marks were visible.
- The optimized JAR was launched with Mod Menu in an 840 × 520 window at GUI scale 2. The same local world loaded again. The supplied icon appeared on black in Mod Menu. Its settings button opened the custom screen and Esc returned to the parent. The previous hand scale, highlight toggle and opacity persisted. Additional particle parameters were supplied in the test config. The second run showed a 60% pop at 35% opacity, six-color sequential particles at 200% requested amount, negative gravity, variable spread, rotation and fade-in. Screenshots are in docs.
- Repeated Test Pop activations completed. Switching profiles restored the default hand size. Searching for diamond and clicking its icon rendered a diamond in the pop while the held totem stayed in the offhand.
- Tests used software OpenGL, a local offline test identity, a partial asset set and no physical audio output. Unavailable network services and missing auxiliary sounds generated warnings. No real account or multiplayer server was used.

## Remaining checks and limitations

- No competitive FPS or hardware performance claim. No multiplayer, Sodium, Sodium Extra, Iris, ImmediatelyFast, Entity Culling, Lithium, Exordium, HUD, crosshair or custom resource pack matrix was run.
- Sound audibility, real damage-triggered pops, every combination of sliders and toggles, mouse remapping, all GUI scales remain unverified.
- Opacity is applied to normal baked item quads. Special renderers, glint, unusual atlas layouts and third-party model systems may not respect full alpha or render identically. Custom server titles can make an ender chest appear as a regular container. Visibility filtering uses player tracking emitters. Standalone particles sent without an owner cannot be split by player.
- Spawn-time options affect new particles. Existing particles can finish with their previous tint, velocity and scale. Timing and replacement item are selected at activation. Use Test Pop after changing them.
- Reference projects were reviewed via their published descriptions and galleries. Totem Tweaks lists all rights reserved. Totem Highlight and Totem Party Popper did not list source URLs in the project metadata. No third-party implementation was bundled.
