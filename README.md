# AI-Visyals — Minecraft 1.21.4

Client-side Minecraft mod project. The implementation targets Fabric Loader and should also run on Quilt Loader with a compatible QFAPI/Fabric API layer.

## Controls

- **Right Shift** — open/close the AI-Visyals menu.
- **PVP / VISUAL / BOOST** — switch feature categories.
- **PREV / NEXT** — browse 10 features per page (3 pages per category).
- Click a feature to toggle it. States are saved in `config/ai-visyals.properties`.

## 90 implemented entries

### PVP — 30 informational modules

Target name, target health, target distance, target type, target armor, player health, absorption, armor, held item, attack cooldown, target status, target block position, player coordinates, facing, yaw/pitch, total/horizontal/vertical movement speed, ground/air state, sprint/sneak state, food, saturation, active effects, effect timer, loaded entity/player counts, combat state and summary.

These are client-side readouts only. They do not automate aiming, attacks, clicks, movement, or target selection.

### VISUAL — 30 HUD modules

Coordinates, FPS, local clock, biome, facing, status panel, health, armor, food, effects, effect timers, velocity, speed, XYZ, chunk coordinates, block/sky light, weather, world time, dimension, day counter, crosshair dot/frame, minimal/compact layouts, cyberpunk palette, HUD background, module list, session timer and version watermark.

### BOOST — 30 client settings / profiles

Render and simulation distance presets, particle modes, clouds, entity shadows, view bobbing, graphics mode, biome blending, mipmaps, ambient occlusion, entity distance, rain particles, FOV presets, FPS caps, auto-jump, VSync, fullscreen option, low-detail/memory-safe/low-render/balanced profiles, vanilla-default restore, FPS monitor and optimization status.

Boost options use Minecraft's `GameOptions` through guarded option access. If several presets that control the same setting are enabled, the last enabled entry in the registry order wins. The original option values are captured before applying Boost changes and restored after all setting-changing Boost entries are disabled. Some options may be unavailable or clamped by a particular game runtime, graphics backend, or launcher.

## Build

Requirements: JDK 21 and Gradle 8.10+.

```bash
gradle build
```

The mod JAR is produced in `build/libs/`.

## Compatibility and verification

- Minecraft 1.21.4
- Yarn mappings `1.21.4+build.8`
- Fabric Loader 0.16.10
- Fabric API `0.119.2+1.21.4`
- Java 21
- Quilt requires a compatible QFAPI release for Minecraft 1.21.4.

**Build status:** source package assembled; compilation and in-game launch have not been verified in this environment because Gradle/dependency downloads are unavailable here. Android launch depends on the specific Minecraft Java launcher, Java 21 runtime and renderer. Redmi A5 compatibility and actual FPS gains are not guaranteed without device testing.
