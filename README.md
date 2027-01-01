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

- **Auto Max Boost Default + Undo Backup:** on first launch, Fuyuki backs up your original vanilla video settings and automatically applies boosted defaults (`biomeBlendRadius = 0`, `mipmapLevels = 0`, `ambientOcclusion = false`, `prioritizeChunkUpdates = NONE`, `clouds = OFF`, `renderDistance <= 6` on mobile / `<= 8` on PC, `Unlimited FPS`, `disableAnimations = true`). Click **Restore Video** (or switch to `Vanilla`) anytime to restore your exact original settings.
- **LazyLuno Chunk Render Engine** *(100% original MIT scheduling & pacing layer)*: skips redundant `SectionOcclusionGraph` rebuilds on sub-degree touch jitter, paces `compileSections` and `uploadAllPendingUploads` bursts (capped at 1-frame skip so mining stays responsive), and auto-yields when Sodium/Embeddium is loaded.
- **Full Bright (Gamma), Disable Particles & Disable Animations:**
  - **Full Bright (Gamma):** `LightTexture`-scoped gamma boost (`15.0`) that never breaks brightness sliders, paired with lightmap update throttling.
  - **Disable Particles & Global Cap:** enforced on `createParticle`, **`add` (catches block-break debris!)**, `tick`, and `render`/`extract`.
  - **Disable Animations:** cancels `TextureAtlas.cycleAnimationFrames()` (stops per-tick animated water/lava/fire/portal `glTexSubImage2D` GPU uploads!) and random `ClientLevel.animateTick` (fair random sampling, zero parity bias!).
- **Relative Dynamic Stabilizer + Fail-Open Wall Occlusion:** `DynamicStabilizer` adapts to your phone's own baseline frametime (so 30 FPS phones never get stuck at `0.55`!), floored at `0.72`; `OcclusionCuller` samples 5 bounding-box points (`<= 0.85`-block step) and fails open when ray budget is spent.
- **Distance & Render Culling:** mobs, **Display entities**, items/XP orbs, armor stands/item frames, block entities, **banners**, **enchanting table books**, **sign text glyphs**, and **floating nametags** (hooks both `EntityRenderer` and `LivingEntityRenderer`!).
- **Trash Filter & Rain Tick Skip:** drops junk particles, skips rain splash ticks (`tickRain` / `tickRainParticles`), interior leaf culling (auto-rebuilds chunks on toggle!), shadows/glint/beacon beam/view-bob toggles, cosmetic terrain fog off (preserves lava, powder snow, blindness, darkness), telemetry off, and toast spam off. *(Zero counterproductive boxing mixins — removed `FastMath` & `FontWidthCache` after review!)*
- **Real-Time FPS + Ping/MS HUD:** live EMA FPS, **color-coded real-time Ping (`XXms` / `SP`)**, 1% low FPS, frame time (ms), RAM usage, and cull/occlusion counts with bundled Sakura PNG loaded via `DynamicTexture` (**no Fabric API needed**). Press **Esc** (*Disconnect* / *Save and Quit*) to drag-and-drop the HUD.
- **Custom Glass / Transparent UI:** 100% custom frosted smoked-glass menu (zero vanilla stone buttons!), glowing pill switches, draggable glass sliders (including **Render Distance**!), 5 tabs (`Perf`, `Render`, `Cull`, `Trash`, `HUD`), live `FPS • Ping • RAM • LL` header, and bundled Sakura mascot PNGs.
- **Pojav / Mojo Aware & Offline/Premium Friendly:** defaults to **Competitive** (with `Pojav / Potato` available anytime), caps Auto Max Boost render distance to `6` on mobile launchers, never touches authentication, and keeps music ON by default unless muted.

---

## Real-Device PojavLauncher Screenshots

Tested on Android (PojavLauncher, ~1.1 GB allocated heap):

| Fuyuki Client (Standalone, `Pojav / Potato`) | Sodium + Fabric API + Sodium Extra |
| :---: | :---: |
| ![Fuyuki Client 137 FPS](docs/benchmark-fuyuki.png) | ![Sodium 15 FPS](docs/benchmark-sodium.png) |
| **137 FPS** (`7.1ms`, `1% Low: 63`, `506 / 1144 MB` RAM) — standalone, zero Fabric API *(v1.1.0 capture, close floor view; v1.5.x hit **130+ FPS smoothly** moving the camera on `Competitive` and **280+ FPS** idle on Pojav)*. | **15 FPS** in the FireMC lobby *(wider hub view with more visible geometry and players)*. |

---

## Supported Minecraft Versions

| Build Target | Minecraft Releases | Status |
| --- | --- | --- |
| `1.21.1` | `1.21`, `1.21.1` | Built & verified (`v1.5.1`) |
| `1.21.3` | `1.21.2`, `1.21.3` | Built & verified (`v1.5.1`) |
| `1.21.4` | `1.21.4` | Built & verified (`v1.5.1`) |
| `1.21.5` | `1.21.5` | Built & verified (`v1.5.1`) |
| `1.21.8` | `1.21.6`, `1.21.7`, `1.21.8` | Built & verified (`v1.5.1`) |
| `1.21.10` | `1.21.9`, `1.21.10` | Built & verified (`v1.5.1`) |
| `1.21.11` | `1.21.11` | Built & verified (`v1.5.1`) |

---

## Presets

| Preset | Best For | Highlights |
| --- | --- | --- |
| **Vanilla** | A/B FPS testing | Turns optimizations & filters off (telemetry stays off). |
| **Balanced** | Daily desktop play | Occlusion + distance + display + nametag + sign text + leaf culling, fog off, animate-tick & lightmap throttle, shadows off. |
| **Competitive** *(Default)* | Smooth camera pan / PvP / Pojav | Dynamic stabilizer + fullbright lightmap throttle, tighter caps, glint & beacon beams off, no weather/clouds/sky extras, smooth 130+ FPS pan performance. |
| **Pojav / Potato** | Ultra-low-end experiments | Aggressive culling, zero particles, low sign/display distance, idle FPS cap disabled for Android focus safety. |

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
