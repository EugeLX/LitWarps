<div align="center">

<h1><b>LITWARPS</b></h1>
<a href="https://www.spigotmc.org/resources/litwarps.142097/"><img src="https://img.shields.io/badge/SpigotMC-Download-ED8106?logo=spigotmc&logoColor=white" alt="SpigotMC"></a>
<img src="https://img.shields.io/badge/Minecraft-26.3-brightgreen" alt="Minecraft">
<a href="https://discord.gg/dJsYMw6htS"><img src="https://img.shields.io/badge/Discord-Support-5865F2?logo=discord&logoColor=white" alt="Discord"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-yellow" alt="License"></a>

<br>

<i>Fully configurable Spawn/Lobby &amp; Warp System with customizable animations</i>

<br>
<img src="https://i.imgur.com/59z4pNA.png" alt="LitWarps Banner">

<br><br>

<img src="https://i.imgur.com/gZCuiD7.png" alt="Divider">

</div>

## What is LitWarps?

**LitWarps** is a plugin specialized in **spawn and warp management**, combining essential teleportation features with advanced customization options.

Each destination can be configured independently, allowing you to define cooldowns, titles, sounds, and choose your own transition animations using **.GIF** files.

All of this is provided through an ultra-customizable and easy-to-configure system, designed to adapt to the needs of any server.

<div align="center">

<img src="https://i.imgur.com/gZCuiD7.png" alt="Divider">

</div>

## Features

- **First Spawn** - Optional teleportation when joining the server for the first time. Ideal for setting the starting point for new players.
- **Spawn** - Configure whether players should be teleported to spawn every time they join the server and/or respawn after dying, ignoring beds and other respawn points.
- **Warp System** - Create, manage, and delete destinations directly in-game.
- **GIF Animations** - Add animated transitions using your own GIFs. Supports automatic or manual duration and remains visible even with F1 or F5 enabled. Animations can be disabled globally or for specific destinations.
- **Titles and Subtitles** - Fully customize the messages displayed during teleportation.
- **Countdown** - Enable an optional delay before teleporting. Automatically canceled if the player moves or takes damage.
- **Damage Protection** - Protect players during teleportation and for a configurable number of ticks afterward.
- **Custom Sounds** - Assign a different sound to each destination, use the default sound configured in `config.yml`, or disable sounds entirely.
- **MiniMessage Support** - Customize messages using MiniMessage formatting, including colors, gradients, and text styles.
- **Flexible Configuration** - Adjust every feature to your liking through the `config.yml`, `warps.yml`, and `messages.yml` files.
- **Automatic Resource Pack** - Automatically generates the resource pack required for animations, with customization options and the ability to disable generation.
- **Hot Reload** - Apply configuration changes using `/litwarps reload`, without restarting the server.

## Example Preview

<div align="center">
  <img src="https://i.imgur.com/HUCm1xw.gif" alt="Example Preview">
</div>

<div align="center">

<img src="https://i.imgur.com/gZCuiD7.png" alt="Divider">

</div>

## Commands and Permissions

| Command | Description | Permission |
| :--- | :--- | :--- |
| `/spawn` | Teleports you to spawn | None |
| `/warp <name>`<br>`/warps <name>` | Teleports you to the warp `<name>` | None |
| `/warp`<br>`/warps` | Displays the list of warps | None |
| `/firstspawn` | Teleports you to the first spawn | `litwarps.admin` |
| `/setspawn` | Sets the spawn location | `litwarps.admin` |
| `/setfirstspawn` | Sets the spawn location for first-time players | `litwarps.admin` |
| `/setwarp <name>` | Creates the warp `<name>` or updates its location | `litwarps.admin` |
| `/delwarp <name>` | Deletes the warp `<name>` | `litwarps.admin` |
| `/litwarps animation-duration <gif>` | Displays the duration and frame count of a GIF | `litwarps.admin` |
| `/litwarps reload` | Reloads configuration, messages, warps, and animations | `litwarps.admin` |

<div align="center">

<img src="https://i.imgur.com/gZCuiD7.png" alt="Divider">

</div>

## Quick Start

1. Download LitWarps from this page.
2. Place the `.jar` file in your server's `plugins` folder.
3. Start/restart your server.
4. Configure the plugin in `plugins/litwarps/config.yml`.

<div align="center">

<img src="https://i.imgur.com/gZCuiD7.png" alt="Divider">

</div>

## Configuration

<details>
<summary><b>config.yml</b></summary>

```yaml
#     __   _ __ _      __
#    / /  (_) /| | /| / /__ __________ ___
#   / /_/ / __/ |/ |/ / _ `/ __/ _ \(_-<
#  /____/_/\__/|__/|__/\_,_/_/ / .__/___/
#                             /_/

spawn:
  # Name used for %spawn-name% in /spawn
  display-name: "Spawn"
  # Name used for %spawn-name% in /firstspawn
  first-spawn-display-name: "Tutorial"
  # Teleports to /setfirstspawn the first time a player joins
  teleport-on-first-join: true
  # Teleports to the spawn every time a player joins
  teleport-on-join: true
  # Respawns at the spawn when dying without a respawn point
  teleport-on-respawn: true
  # Ignores beds and respawn anchors; always respawns at the spawn
  ignore-respawn-point: true
  # Settings for /spawn and /firstspawn
  teleport:
    # Seconds to wait before teleporting (0 = no wait)
    delay-seconds: 3
    # Cancels the teleport if the player moves or takes damage (jumping does not cancel)
    cancel-on-move: true
    # Put the GIF in ./LitWarps/animaciones/
    # Set "animation: []" to disable
    animation: fenix-warp-transition.gif
    # Duration in ms or "auto" (uses the GIF duration)
    animation-duration: auto

    title-delay: "<gold>Taking you to %spawn-name%"
    subtitle-delay: "<red>Don't move: <white>%seconds%</white>s"
    title-finish: "<red><bold>Zone</bold>: <green>%spawn-name%"
    subtitle-finish: "<green>Teleported!"
    # Sound heard only by the teleporting player
    # Set "name: []" to disable
    sound:
      # Vanilla sound or one from your texture pack (ns:sound)
      name: entity.enderman.teleport
      volume: 1.0
      pitch: 1.0
      # Delay in ms before the sound plays, counted from the start of the animation
      delay-ms: 0

warps:
  # Default values for every warp
  # You can override these values per warp in warps.yml
  defaults:
    delay-seconds: 3
    cancel-on-move: true
    animation: fenix-warp-transition.gif
    animation-duration: auto
    title-delay: "<gold>Taking you to %warp-name%"
    subtitle-delay: "<red>Don't move: <white>%seconds%</white>s"
    title-finish: "<green><gold>%warp-name%"
    subtitle-finish: []
    sound:
      name: entity.enderman.teleport
      volume: 1.0
      pitch: 1.0
      delay-ms: 0

animations:
  # screen-type: screen used for the transition ("chest" or "dialog")
  # - dialog: better quality, only on 1.21.6+ clients
  # - chest: works on 1.20+, but the slot highlight slightly lowers the quality
  # REQUIRES THE TEXTURE PACK TO BE VISIBLE
  screen-type: chest
  # Enables or disables the screen (set in screen-type) shown during the transition
  menu-screen: true
  # Enables or disables a full-screen transition drawn with a text entity (stays visible with F1 and F5)
  # Requires fullscreen-shader: true
  # REQUIRES THE TEXTURE PACK TO BE VISIBLE
  world-text: true
  # Moment of the teleport inside the transition animation (percent)
  teleport-at-percent: 50
  # fullscreen-fit: how the image fits the screen.
  # - cover: fills the screen without deforming (crops the edges that overflow).
  # - stretch: stretches the image to fit (it may look deformed).
  fullscreen-fit: cover
  # hide-inventory-label: hides the word "Inventory" only in the plugin's menu
  # REQUIRES THE TEXTURE PACK TO BE VISIBLE
  hide-inventory-label: true
  # lock-player: fixes the camera and blocks the player's movement while the transition plays
  lock-player: true
  # protect-during-teleport: the player takes no damage from the moment the teleport starts
  # (while the animation plays) until it finishes
  protect-during-teleport: true
  # protect-after-teleport-ticks: extra protection against any damage after being teleported
  # In ticks (20 ticks = 1 second). 0 = disabled
  protect-after-teleport-ticks: 40

resource-pack:
  # Generates ./texturepack/litwarps-pack.zip
  generate: true
  # menu-gui-width: width of the menu on screen.
  # If the menu looks cut off at the edges, raise this number.
  # ONLY NEEDED IF YOU DISABLE THE FULL-SCREEN TRANSITION; OTHERWISE LEAVE IT AS IT IS.
  menu-gui-width: 480
  # Keeps pixel-art pixels sharp (false = smooth scaling).
  pixel-art-scaling: true
  # fullscreen-shader: makes the menu cover the whole screen (works on 1.20+ through overlays).
  fullscreen-shader: true
  # hide-slot-highlight: hides the highlight when hovering over slots in every menu (1.21.6+ only).
  # Note: it affects all menus; it cannot be hidden only in this one.
  hide-slot-highlight: false

# Prints plugin warnings and errors to the console. When false the plugin prints nothing.
debug: false

# Configuration version. Do not edit it: it changes when an update modifies this file.
config-ver: 1
```

</details>

<br>

**warps.yml**  
Each warp can override any option from `config.yml` individually. Any option not specified will use the default value defined in `config.yml`.

<details>
<summary><b>warps.yml</b></summary>

```yaml
config-ver: 1

# This is how a warp is saved when created using /setwarp example
# (position only, default animation, and automatic duration)
example:
  world: world
  x: 0.5
  y: 64.0
  z: 0.5
  yaw: 0.0
  pitch: 0.0
  animation: fenix-warp-transition.gif
  animation-duration: auto

# Warp with fully customized settings
pvp:
  world: world
  x: 120.5
  y: 70.0
  z: -45.5
  yaw: 90.0
  pitch: 0.0
  animation: pvp-arena.gif
  animation-duration: 2500
  delay-seconds: 5
  cancel-on-move: false
  title-delay: "<red>Entering the arena %warp-name%"
  subtitle-delay: "<gray>Get ready: <white>%seconds%</white>s"
  title-finish: "<dark_red><bold>LET'S FIGHT!"
  subtitle-finish: "<gray>You are now at <white>%warp-name%"
  sound:
    name: entity.wither.spawn
    volume: 0.8
    pitch: 1.2
    delay-ms: 500

# Instant warp, without animations or waiting titles
mines:
  world: world_mines
  x: -300.5
  y: 65.0
  z: 210.5
  yaw: 180.0
  pitch: 10.0
  animation: []
  delay-seconds: 0
  title-delay: []
  subtitle-delay: []
  title-finish: "<gold>%warp-name%"
  subtitle-finish: []
  sound:
    name: block.note_block.bell
    volume: 1.0
    pitch: 2.0
    delay-ms: 0

# Warp to another dimension, with its own animation and no sound
nether:
  world: world_nether
  x: 10.5
  y: 80.0
  z: 10.5
  yaw: 0.0
  pitch: 0.0
  animation: nether-portal.gif
  animation-duration: 1800
  delay-seconds: 2
  cancel-on-move: true
  title-delay: "<light_purple>Traveling to %warp-name%"
  subtitle-delay: []
  title-finish: "<dark_purple>%warp-name%"
  subtitle-finish: "<gray>Watch out for ghasts"
  sound: []
```

</details>

<div align="center">

<img src="https://i.imgur.com/gZCuiD7.png" alt="Divider">

</div>

## Requirements

| Requirement | Details |
| :--- | :--- |
| Server | Paper 26.3 |
| Java | Java 25 |
| Clients | Minecraft 1.20 – 1.21.11 &amp; 26.x (via ViaVersion / ViaBackwards) |
| Resource Pack | (Optional) Automatically generated in the plugin folder |

<div align="center">

<img src="https://i.imgur.com/gZCuiD7.png" alt="Divider">

<br><br>

<a href="https://discord.gg/dJsYMw6htS">
  <img src="https://i.imgur.com/n5kVnwV.png" alt="Join Discord">
</a>

<i>The ultimate spawn, warp, and lobby management system for your Minecraft server</i>

</div>

## Support

- [Discord Community](https://discord.gg/dJsYMw6htS)

## License

- LitWarps is licensed under the GNU General Public License v3.0 (GPL-3.0).

<br>

<sub>The best experience for both administrators and players.<br>
Suggestions and bug reports on <a href="https://discord.gg/dJsYMw6htS">Discord</a>.<br>
Developed by <b>Litzux Creations</b> 🐦‍🔥</sub>
