# Gigachad FPS HUD

A simple client-side Fabric mod for Minecraft 1.21.1 that adds an FPS counter to the top-left corner of your screen with a configurable multiplier.

Note: This mod does not boost your actual game performance. It just multiplies the displayed FPS number for memes, screenshots, or videos.

## Usage

By default, the counter multiplies your real FPS by a random value between 2.0x and 3.0x every 0.5 seconds. The HUD automatically hides when you press F1.

You can change the multiplier range in-game using the client command:

`/gfhud <min> <max>`

Examples:
- `/gfhud 3 4` — sets the multiplier between 3x and 4x
- `/gfhud 10 10` — locks the multiplier to exactly 10x
- `/gfhud 0.5 1` — lowers the displayed FPS if you want to fake lag

Allowed values range from `0.1` to `100.0`.

## Installation

1. Install Fabric Loader and Fabric API for Minecraft 1.21.1.
2. Drop the mod `.jar` file into your `.minecraft/mods` folder.

## License

MIT
MI
MIT
