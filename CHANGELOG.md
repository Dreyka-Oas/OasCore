# Changelog

## 1.5.0

This version tells players how to open the settings.

- The first time you enter a world with an OAS mod, a message in the chat says how to open the settings, with a link to
  click. It comes once. A modpack can turn it off: `settingsHint` in `config/oas/oascore/oascore-client.json`.

## 1.4.3

This version closes a way around the rights of a server.

- A mod can ask for a higher operator level than 2 before its rules are seen or changed: `OasConfig.define(id).rulesLevel(4)`.
  Operators under that level, 2 or 3, no longer get the rules of that mod in the settings screen, nor its messages about
  a damaged file. Mods that ask for nothing keep level 2.
- Fixed: a player whose game never announced OasCore could fill the log of a NeoForge server with errors. Such a player
  gets no answer any more.

## 1.4.2

This version makes the pick windows of the settings screen easier to use.

- New icon: a command block, on the mod pages, in the mod list and on the pause menu button.
- The window that picks items or mobs darkens the screen behind it and has a close cross.
- Fixed: the scrollbar of a pick window or list could not be held and dragged.
- Fixed: a slow server could send one rules screen more than the limit of two a second.

## 1.4.1

This version fixes the settings screen and holds up better against damaged files and players flooding a server.

- Fixed: pressing Enter in the settings screen with no control selected raised an error.
- Fixed: a small settings file with thousands of nested braces crashed the game. It is now treated as a broken file.
- Fixed: a player flooding the server with rule changes got an answer to each one. Only the first refusal of each second
  is answered, and the settings screen stops waiting after ten seconds.
- Fixed: a player asking for the rules screen over and over made the server build it each time. It is sent at most twice
  a second.
- Fixed: a text setting or a settings file could add false lines to the log. Control characters are now written as codes.
- NeoForge 26.4.1 is built with NeoForge 26.4.1.5-beta.
- On Fabric, the Mod Menu page of OasCore links to Modrinth and CurseForge.

## 1.4.0

This version lets a mod offer grouped on and off rules, and change its settings from its own code.

- New kind of setting, `flags`: rules given name by name and group by group, one line each with a button per rule. A name
  without rules of its own follows its group.
- New icon, and a clearer white gear on the button of the pause menu.
- On Fabric, Fabric API is now a required dependency: without it Fabric itself says what is missing.
- A mod can change its own settings from its code with `OasOptions.set`, with the same checks as the screen.
- Fixed: a settings file moved from its old place was announced to operators as a problem. It is only noted in the log.
- Fixed: on Fabric, a mod whose mixins go through OasCore crashed at startup with the oldest accepted loaders, on
  Minecraft 1.20.1 to 1.21.11.

## 1.3.0

This version brings OasCore to every major version of the game, on three loaders.

- OasCore now runs on Minecraft 1.20.1, 1.21.1, 1.21.4, 1.21.8, 1.21.11, 26.1.2, 26.2, 26.3 and 26.4.1, on Fabric,
  NeoForge (from 1.21.1) and Forge. It was Fabric 26.1.2 only.
- It needs the Java version of the game and nothing newer: 17 on 1.20.1, 21 on 1.21, 25 on 26. It asked for Java 27.
- Fixed: after scrolling the settings, a button that had left the screen could still take the click meant for another
  setting.
- A list of items, blocks or creatures opens as a grid of icons, like the creative inventory: click one to add or
  remove it, or search it by name.
- On Fabric the oldest loader accepted is the one Fabric API itself asks for, from 0.15.11 on 1.21.1 to 0.20.0 on 26.4.1.
- There is one artifact per loader and version, `oas.dreyka.oascore:oascore-<loader>-<minecraft>`.
- Names, commands and files did not change: existing settings are kept.
