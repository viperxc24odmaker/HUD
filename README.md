# ForgeHUD 1.1.0 (MakeForge)

Fabric 1.21.11 client-side HUD mod. VulkanMod-safe: everything is drawn through
`GuiGraphics` via Fabric's `HudElementRegistry` - no raw GL, no custom framebuffers.
Every render and tick path is wrapped in try/catch so a HUD error can never crash the game.

## Modules (13)
- Info: XYZ, facing, biome, FPS, day + real clock
- Nether <-> Overworld coordinate conversion (off by default)
- Ping & TPS (TPS estimated client-side)
- Speed in blocks/sec (+ vertical when falling/flying)
- Light level + "MOBS CAN SPAWN" warning
- Stats: armor points, saturation, air
- Armor + mainhand + offhand durability with icons and %
- Potion effect timers
- Target health bar under the crosshair (+ target armor)
- Keystrokes: WASD, LMB, RMB, shift, space
- CPS counter (left | right)
- Session timer (off by default)
- Last death point with live distance, remembered between sessions

## Controls
- **Right Shift** - settings screen (toggle every module, text colour, shadow, clear death point)
- **Right Ctrl** - toggle the whole HUD on/off
- "Move HUD elements..." - drag every module anywhere, with a reset button

Config lives at `config/forgehud.json`. Positions are stored as screen fractions so they
survive resolution and GUI scale changes.

## Build
Push to GitHub - Actions builds the jar and uploads it as an artifact.
`.github/workflows/build.yml` must be created manually in the GitHub web editor.
