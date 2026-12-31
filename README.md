<p align="center">
  <img src="docs/fuyuki-icon.png" alt="Fuyuki Client" width="160" />
</p>

<h1 align="center">Fuyuki Client</h1>

<p align="center">
  Lightweight, zero-bloat optimization client for Minecraft Java Edition.<br/>
  Built for both PC and mobile launchers (PojavLauncher / MojoLauncher).
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Loader-Fabric-7dd3fc?style=flat-square&labelColor=0f172a" alt="Fabric" />
  <img src="https://img.shields.io/badge/MC-1.21%20–%201.21.11-7dd3fc?style=flat-square&labelColor=0f172a" alt="Minecraft 1.21 - 1.21.11" />
  <img src="https://img.shields.io/badge/26.x-Planned-94a3b8?style=flat-square&labelColor=0f172a" alt="26.x planned" />
  <img src="https://img.shields.io/badge/Side-Client%20Only-7dd3fc?style=flat-square&labelColor=0f172a" alt="Client only" />
  <img src="https://img.shields.io/badge/License-MIT-e2e8f0?style=flat-square&labelColor=0f172a" alt="MIT License" />
</p>

---

## Why Fuyuki?

Most "FPS boost" mods either hide behind fake numbers, drag in five dependencies, or ignore how badly mobile GPUs (GL4ES / LTW / Zink on Pojav & MojoLauncher) suffer from particle spam, distant block entities, shadows, and overdraw.

**Fuyuki Client** is a single, standalone client-side Fabric JAR — **no Fabric API required**. Drop it into `mods/`, press **Right Shift** (or open `Options → Video Settings → Fuyuki...`), and tune exactly what you want gone.

- **Real performance gains:** distance culling for entities & block entities (with player/boss exemptions), fast sin/cos lookup table, interior leaf face culling, entity shadow toggle, and idle/unfocused FPS throttling.
- **Trash filter:** hard particle budget plus toggles for rain splashes, smoke, ambient swirls, block break debris, explosions, clouds, rain/snow rendering, sky extras, terrain fog (keeps lava, powder snow, blindness, and darkness fair!), Mojang telemetry, and tutorial/recipe toast spam.
- **Offline & premium friendly:** pure client-side optimization mod — doesn't touch authentication, accounts, or server protocols.
- **Plays nicely with others:** automatically yields overlapping patches if Sodium/Embeddium, Lithium, EntityCulling, or NoFog are already installed.
- **Real metrics HUD:** shows live FPS, **1% low FPS**, average frametime (ms), RAM usage, and live entity/block-entity cull counts with zero per-frame string churn.
- **Pojav / Mojo aware:** detects mobile launcher environments and defaults to the cooler, lower-draw-call `Pojav / Potato` preset on first launch.

---

## Supported Minecraft Versions

| Build Target | Minecraft Releases | Status |
| --- | --- | --- |
| `1.21.1` | `1.21`, `1.21.1` | Phase 1 (current) |
| `1.21.3` | `1.21.2`, `1.21.3` | Phase 1 (current) |
| `1.21.4` | `1.21.4` | Phase 1 (current) |
| `1.21.5` | `1.21.5` | Phase 1 (current) |
| `1.21.8` | `1.21.6`, `1.21.7`, `1.21.8` | Phase 1 (current) |
| `1.21.10` | `1.21.9`, `1.21.10` | Phase 1 (current) |
| `1.21.11` | `1.21.11` | Phase 1 (current) |
| `26.1` – `26.4.1` | Year-based unobfuscated releases (Java 25) | Phase 2 (next) |

---

## Presets

| Preset | Best For | What Changes |
| --- | --- | --- |
| **Vanilla** | A/B FPS testing | Turns optimizations & filters off (telemetry stays off). |
| **Balanced** | Daily desktop play | Fast math, leaf/distance culling, fog off, junk particles trimmed, shadows off. |
| **Competitive** | PvP / minigames | Tighter cull caps, low particles, no weather/clouds/sky extras, clean visibility. |
| **Pojav / Potato** | Android / low-end PCs | Aggressive culling, minimal particles, zero extra sky/weather draw calls, cool thermals. |

All settings live in `config/fuyuki.json` and update immediately in-game.

---

## Install

1. Install **Fabric Loader** `0.16.0+` for your Minecraft version (PC Launcher, Prism, PojavLauncher, or MojoLauncher).
2. Download the matching `fuyuki-client-<version>+mc<mc>.jar`.
3. Put it in your `.minecraft/mods` folder. *(No Fabric API needed.)*
4. Launch the game and press **Right Shift** or click **Fuyuki...** inside Video Settings.

---

## Building From Source

Requires **JDK 25** to run Gradle / Stonecutter `0.10.2` and **JDK 21** toolchain for compiling Minecraft `1.21` – `1.21.11` jars (managed with [Stonecutter](https://stonecutter.kikugie.dev/)).

```bash
# Build a single version
./gradlew :1.21.1:buildAndCollect

# Build and collect all 1.21.x targets
./gradlew :1.21.1:buildAndCollect :1.21.3:buildAndCollect :1.21.4:buildAndCollect \
  :1.21.5:buildAndCollect :1.21.8:buildAndCollect :1.21.10:buildAndCollect \
  :1.21.11:buildAndCollect
```

Compiled jars appear under `build/libs/<mod_version>/`.

---

## Fair Play

Fuyuki Client only strips cosmetic clutter and redundant rendering overhead. It **never** disables gameplay-critical hazards like blindness, darkness, lava fog, or powder snow fog, and it **never** culls players, Ender Dragons, or Withers early.

## License

Released under the [MIT License](LICENSE).
