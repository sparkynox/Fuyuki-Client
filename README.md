<p align="center">
  <img src="docs/fuyuki-icon.png" alt="Fuyuki Client" width="180" />
</p>

<h1 align="center">Fuyuki Client</h1>

<p align="center">
  All-in-one lightweight optimization & clutter-removal client for Minecraft Java Edition.<br/>
  Built for both PC and mobile launchers (PojavLauncher / MojoLauncher).
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Loader-Fabric-fb7185?style=flat-square&labelColor=140e1a" alt="Fabric" />
  <img src="https://img.shields.io/badge/MC-1.21%20–%201.21.11-fb7185?style=flat-square&labelColor=140e1a" alt="Minecraft 1.21 - 1.21.11" />
  <img src="https://img.shields.io/badge/Fabric%20API-Not%20Required-e11d48?style=flat-square&labelColor=140e1a" alt="No Fabric API required" />
  <img src="https://img.shields.io/badge/Side-Client%20Only-fb7185?style=flat-square&labelColor=140e1a" alt="Client only" />
  <img src="https://img.shields.io/badge/License-MIT-fce7f3?style=flat-square&labelColor=140e1a" alt="MIT License" />
</p>

---

## Why Fuyuki?

Fuyuki Client packs real FPS optimizations, wall occlusion culling, heavy clutter removal, a Sakura-styled PNG menu, and a **draggable real-time FPS HUD** into a single standalone Fabric JAR — **no Fabric API required**.

- **Camera-Pan Stability Engine:** `ChunkPanThrottleMixin` prevents chunk-section compile bursts while turning the camera or sprinting, paired with `DynamicStabilizer` (smoothly tightens optional distance/particle budgets during heavy frame spikes and relaxes back automatically) so FPS stays stable instead of tanking on camera movement.
- **1-Click Video & RAM Boost:** **Max Boost Video** tunes the heaviest vanilla RAM & movement bottlenecks (`biomeBlendRadius = 0`, `mipmapLevels = 0`, `ambientOcclusion = false`, `prioritizeChunkUpdates = NONE`, `clouds = OFF`, `Unlimited FPS`, `cutoutLeaves/improvedTransparency/fadeIn = 0` on `1.21.11`), plus **Trim RAM** cache clearing & GC.
- **Wall Occlusion Culling (Budgeted):** zero-allocation voxel ray-march capped at 4 fresh rays/frame with staggered caching — skips entities and block entities hidden behind solid walls *without* causing movement lag spikes.
- **Distance & Render Culling:** separate distance caps for mobs, **Display entities** (hub holograms), dropped items/XP orbs, armor stands/item frames, block entities, **banners**, **sign text glyphs**, and **floating nametags** (exempts Ender Dragons, Withers, Beacons, and players by default).
- **Real GPU & CPU Trimmers:** O(1) tracked particle counter + pre-allocation junk particle filtering, interior leaf face culling, entity shadow toggle, enchantment/armor glint toggle, beacon beam toggle, no view-bob toggle, idle `MusicManager` tick skip, random `doAnimateTick` throttling, fast `sin`/`cos`/`atan2` math, lock-free direct-mapped `Font.width(String)` cache, and **Unlimited FPS** support.
- **Trash Filter:** drop rain/snow splashes, smoke, ambient swirls, block break debris, explosions, clouds, rain/snow rendering, sky extras, cosmetic terrain fog (preserves lava, powder snow, blindness, and darkness!), Mojang telemetry, and tutorial/recipe toast spam.
- **Real-Time FPS + Ping/MS HUD:** shows live EMA real-time FPS, **color-coded real-time Ping (`XXms` / `SP`)**, 1% low FPS, frame time (ms), RAM usage, and live cull/occlusion counts with a bundled Sakura cat PNG loaded directly via `DynamicTexture` (**no Fabric API needed**). Press **Esc** (*Disconnect* / *Save and Quit*) to drag-and-drop the HUD (or use 1-tap corner buttons in `HUD`).
- **Custom Glass / Transparent UI:** 100% custom frosted smoked-glass menu (zero vanilla stone buttons!), glowing toggle switches, draggable glass sliders, 5 tabs (`Perf`, `Render`, `Cull`, `Trash`, `HUD`), live `FPS • Ping • RAM` header, and bundled Sakura mascot PNGs — zero blur shader overhead.
- **Pojav / Mojo Aware:** detects mobile/ARM launcher environments and defaults to `Pojav / Potato` with Android focus-safe Unlimited FPS.
- **Offline & Premium Friendly:** pure client-side optimization mod — never touches authentication, accounts, or server protocols.
- **Companion Mod Safe:** automatically yields overlapping hooks when Sodium/Embeddium, Lithium, EntityCulling, or NoFog are installed.

---

## Real-Device PojavLauncher Screenshots

Tested on Android (PojavLauncher, ~1.1 GB allocated heap):

| Fuyuki Client (Standalone, `Pojav / Potato`) | Sodium + Fabric API + Sodium Extra |
| :---: | :---: |
| ![Fuyuki Client 137 FPS](docs/benchmark-fuyuki.png) | ![Sodium 15 FPS](docs/benchmark-sodium.png) |
| **137 FPS** (`7.1ms`, `1% Low: 63`, `506 / 1144 MB` RAM) — standalone, zero Fabric API *(v1.1.0 capture, close floor view; v1.2–v1.3 fixed the missing HUD icon, camera-turn drops, and added Real-Time Ping + Glass UI)*. | **15 FPS** in the FireMC lobby *(wider hub view with more visible geometry and players)*. |

---

## Supported Minecraft Versions

| Build Target | Minecraft Releases | Status |
| --- | --- | --- |
| `1.21.1` | `1.21`, `1.21.1` | Built & verified (`v1.3.0`) |
| `1.21.3` | `1.21.2`, `1.21.3` | Built & verified (`v1.3.0`) |
| `1.21.4` | `1.21.4` | Built & verified (`v1.3.0`) |
| `1.21.5` | `1.21.5` | Built & verified (`v1.3.0`) |
| `1.21.8` | `1.21.6`, `1.21.7`, `1.21.8` | Built & verified (`v1.3.0`) |
| `1.21.10` | `1.21.9`, `1.21.10` | Built & verified (`v1.3.0`) |
| `1.21.11` | `1.21.11` | Built & verified (`v1.3.0`) |

---

## Presets

| Preset | Best For | Highlights |
| --- | --- | --- |
| **Vanilla** | A/B FPS testing | Turns optimizations & filters off (telemetry stays off). |
| **Balanced** | Daily desktop play | Occlusion + distance + display + nametag + sign text + leaf culling, fog off, animate-tick throttle, font cache, shadows off. |
| **Competitive** | PvP / minigames | Tighter caps, glint & beacon beams off, no weather/clouds/sky extras, clean visibility. |
| **Pojav / Potato** | Android / low-end PCs | Aggressive culling, minimal particles, low sign/display distance, idle FPS cap disabled for Android focus safety. |

All settings live in `config/fuyuki.json` and update immediately in-game.

---

## Install

1. Install **Fabric Loader** `0.16.0+` for your Minecraft version (PC Launcher, Prism, PojavLauncher, or MojoLauncher).
2. Grab the matching `fuyuki-client-<version>+mc<mc>.jar`.
3. Drop it into `.minecraft/mods`. *(No Fabric API needed.)*
4. Launch the game:
   - Press **Esc** (*Disconnect* / *Save and Quit*) and click **Fuyuki Client** in the top-right (or press **Right Shift** in-game).
   - Drag the FPS counter right on the **Pause menu**, or use the 1-tap corner buttons inside the `HUD` tab.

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

Fuyuki Client only strips cosmetic clutter and redundant rendering overhead. It **never** disables gameplay-critical hazards like blindness, darkness, lava fog, or powder snow fog, and it **never** culls players behind walls or early unless you explicitly toggle `Occlude Players`.

## License

Released under the [MIT License](LICENSE).
