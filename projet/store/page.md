# OasCore

Settings of mods are often scattered over files you have to find and edit by hand. OasCore puts those of my mods on one
screen, in the game, for the player and for the server.

**You do not need to download it to play:** the mods that use it, such as
[Custom Clear Lag](https://modrinth.com/mod/custom-clear-lag), carry it inside their jar. Installed on its own, it has
nothing to set. This page is for mod makers, and for anyone who wants a newer copy than the one in their mods: the
game keeps the newest.

**Required:** [Fabric API](https://modrinth.com/mod/fabric-api) on Fabric, nothing on NeoForge and Forge.

## One screen

Click the square OAS button of the pause menu, to the left of Options. Your mods are on the left, their settings on the
right. Each one has the control that fits: a switch, a slider, a text field, a list, or a grid of icons to click for
items, blocks and creatures.

Hover a name to read what it changes. The arrow puts the default back, and the search looks through every mod at once. A
change applies right away, with no restart.

![The settings screen](https://oascore.persodreykaoas.workers.dev/assets/img/screen-en-with-pc.webp)

![Creatures picked in a grid of icons](https://oascore.persodreykaoas.workers.dev/assets/img/grid-en-with-pc.webp)

## Commands

| Command | What it does |
|---|---|
| `/oas` | opens the settings screen |
| `/oas <modid>` | opens it on one mod |

The first time you enter a world, a message in the chat tells you so, with a link to click. It comes only once.

## Who changes what

| Kind of setting | Who changes it | Where it stays |
|---|---|---|
| Rule of the game | operators on a server, you in your own world | on the server, sent to every player |
| Display | each player | on your computer |
| Machine, such as a number of threads | each player, and the server owner | on the computer that runs the game |

## Files

Everything is also in `config/oas/<modid>/`, with a page that explains each setting. Edit a file while the game runs and
the change applies. A wrong value is repaired, and a damaged file found at startup is kept aside in `backup/`.

## Something missing on Fabric

When an API or the Java version one of these mods needs is missing, a screen names it before the main menu, with the
version needed and a download button. Without Fabric API, it is Fabric itself that says so.

## For mod makers

You declare your settings in one class, and OasCore makes the screen, the files, the checks and the sending to players.
The code, how to add it to your build and the examples are in the
[README on GitHub](https://github.com/Dreyka-Oas/OasCore#using-oascore-in-a-mod). MIT licence.

## Good to know

It runs on Fabric, NeoForge and Forge, from Minecraft 1.20.1 to 26.4.1 (no NeoForge on 1.20.1).
[Mod Menu](https://modrinth.com/mod/modmenu) is optional: its settings button then opens this screen. English and French.

Guide and pictures: [the mod's site](https://oascore.persodreykaoas.workers.dev/en).

Found a bug? [Tell me on GitHub](https://github.com/Dreyka-Oas/OasCore/issues).
