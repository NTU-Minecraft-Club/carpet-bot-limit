# CarpetBotLimit

A very simple server-side Fabric mod that limits what non-OP players can do with Carpet's `/player` command.

## What it does (For non-OP players)

* **Spawn**: You can only spawn bots named `1_<your_name>`, `2_<your_name>`, ... up to the configured limit.
* **Shadow**: You can only target yourself.
* **Control**: You can only control yourself or your own bots.

If `<your_name>` is longer than 13 characters, it is cut to its first 13 characters so that every bot name (up to `99_`) fits Minecraft's 16-character limit. For example, `abcdefghijklmnop` gets bots named `1_abcdefghijklm`, `2_abcdefghijklm`, ...

The checks hook Carpet's `/player` command directly, so they also apply to `/carpet:player`, aliases or redirects added by other mods, and `/execute ... run player ...`.

## Configuration

`config/carpetbotlimit.properties` is created on first start:

```properties
# How many fake players each non-OP player may spawn, 0-99.
max-bots-per-player=3
```

Changes are picked up automatically, no restart needed. `0` means non-OP players cannot spawn fake players at all. Players can still control and kill their own bots numbered above the limit (for example, bots left over after the limit was lowered).

## Requirements

* Minecraft 26.3
* **Server-side only**
* Requires **Carpet Mod** 26.3 or later

## License
[MIT](LICENSE)
