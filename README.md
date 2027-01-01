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

- **Wall Occlusion Culling:** zero-allocation voxel ray-march with a fixed primitive cache skips entities and block entities hidden behind solid walls (like chests, furnaces, and mobs inside closed rooms).
- **Distance Culling:** separate distance caps for mobs, dropped items/XP orbs, armor stands/item frames, block entities, and **sign text glyphs** (exempts Ender Dragons, Withers, Beacons, and players by default).
- **Real GPU & CPU Trimmers:** O(1) tracked particle counter + pre-allocation junk particle filtering, interior leaf face culling, entity shadow toggle, enchantment/armor glint toggle, beacon beam toggle, random `doAnimateTick` throttling, fast `sin`/`cos`/`atan2` math, bounded `Font.width(String)` cache, and idle/unfocused FPS limiting.
- **Trash Filter:** drop rain/snow splashes, smoke, ambient swirls, block break debris, explosions, clouds, rain/snow rendering, sky extras, cosmetic terrain fog (preserves lava, powder snow, blindness, and darkness!), Mojang telemetry, and tutorial/recipe toast spam.
- **Real-Time FPS HUD + Pause Menu Drag:** shows live EMA real-time FPS (or smoothed 250ms FPS), 1% low FPS, frame time (ms), RAM usage, and live distance-cull / wall-occlusion counts with a custom Sakura cat PNG badge. Press **Esc** (*Disconnect* / *Save and Quit*) to **drag and snap** the FPS counter anywhere on screen — position saves automatically.
- **Sakura-Crimson Dark UI:** custom PNG mascot badge & sakura accents, 4 clean tabs (`Perf`, `Culling`, `Trash`, `HUD`), zero blur shader overhead.
- **Pojav / Mojo Aware:** detects mobile/ARM launcher environments and defaults to the `Pojav / Potato` preset on first launch.
- **Offline & Premium Friendly:** pure client-side optimization mod — never touches authentication, accounts, or server protocols.
- **Companion Mod Safe:** automatically yields overlapping hooks when Sodium/Embeddium, Lithium, EntityCulling, or NoFog are installed. *(Note: Fuyuki cuts draw calls, particles, text/glint overhead, math, and wall-occluded entities/block entities; for extreme chunk-meshing rewrites or full BlockState RAM deduplication, it still stacks cleanly alongside Sodium and FerriteCore.)*

---

## Supported Minecraft Versions

| Build Target | Minecraft Releases | Status |
| --- | --- | --- |
| `1.21.1` | `1.21`, `1.21.1` | Built & verified (`v1.1.0`) |
| `1.21.3` | `1.21.2`, `1.21.3` | Built & verified (`v1.1.0`) |
| `1.21.4` | `1.21.4` | Built & verified (`v1.1.0`) |
| `1.21.5` | `1.21.5` | Built & verified (`v1.1.0`) |
| `1.21.8` | `1.21.6`, `1.21.7`, `1.21.8` | Built & verified (`v1.1.0`) |
| `1.21.10` | `1.21.9`, `1.21.10` | Built & verified (`v1.1.0`) |
| `1.21.11` | `1.21.11` | Built & verified (`v1.1.0`) |

---

## Presets

| Preset | Best For | Highlights |
| --- | --- | --- |
| **Vanilla** | A/B FPS testing | Turns optimizations & filters off (telemetry stays off). |
| **Balanced** | Daily desktop play | Occlusion + distance + sign text + leaf culling, fog off, animate-tick throttle, font cache, shadows off. |
| **Competitive** | PvP / minigames | Tighter caps, glint & beacon beams off, no weather/clouds/sky extras, clean visibility. |
| **Pojav / Potato** | Android / low-end PCs | Aggressive culling, minimal particles, low sign distance, cool thermals. |

All settings live in `config/fuyuki.json` and update immediately in-game.

---

## Install

1. Install **Fabric Loader** `0.16.0+` for your Minecraft version (PC Launcher, Prism, PojavLauncher, or MojoLauncher).
2. Grab the matching `fuyuki-client-<version>+mc<mc>.jar`.
3. Drop it into `.minecraft/mods`. *(No Fabric API needed.)*
4. Launch the game:
   - Press **Right Shift**, or click **Fuyuki** on the Pause menu (`Esc`), or **Fuyuki...** inside `Options → Video Settings`.
   - On the **Pause menu** (`Esc` — *Save and Quit* / *Disconnect*), drag the FPS counter to move it anywhere and release to save.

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
