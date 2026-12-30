# OasCore

<img src="media/icon/icon-400.png" width="128" alt="OasCore icon">

OasCore is the library that the OAS mods carry inside their jar. It gives them one shared settings
screen, with one folder of files per mod. On Fabric it also checks at startup that the APIs and the
Java version those mods need are there, so a player reads a clear message instead of a crash.

Players do not need to install it: the mods that use it embed a copy, and when several of them do, the
loader keeps the newest.

![The settings screen, with the mods on the left and the settings of Custom Clear Lag on the right](web/public/assets/img/screen-en-with-pc.webp)

Website: https://oascore.persodreykaoas.workers.dev

| Minecraft | Java | Fabric | NeoForge | Forge |
|---|---|---|---|---|
| 1.20.1 | 17 | yes | no | yes |
| 1.21.1, 1.21.4, 1.21.8, 1.21.11 | 21 | yes | yes | yes |
| 26.1.2, 26.2, 26.3, 26.4.1 | 25 | yes | yes | yes |

Required: [Fabric API](https://modrinth.com/mod/fabric-api) on Fabric, nothing on NeoForge and Forge.

## Changing settings

The pause menu has a square OAS button to the left of Options. It opens the settings screen, and so
does `/oas` in chat, while `/oas <modid>` opens it on one mod. Since 1.5.0, the first time you enter a world with
an OAS mod, a message in the chat says so, with a link to click. It comes once; to never see it, set
`settingsHint` to `false` in `config/oas/oascore/oascore-client.json`.

The mods are listed in a column on the left, with the categories of the selected mod under its
name. Each setting gets the control that fits it: a switch, a slider next to the exact number, a
text field, or a list of choices. Hovering a setting's name shows what it changes, its default and
its limits. The arrow at the end of a row puts the default back, and the search field at the top
looks through every mod at once.

![Creatures picked by clicking them in a grid of icons](web/public/assets/img/grid-en-with-pc.webp)

A change applies the moment it is made, with no restart. A value the setting cannot take is
refused, and the line at the bottom of the screen says why.

## Rules, display settings and machine settings

Every setting is one of three kinds. A rule decides how the game plays, so it belongs to the server:
the server keeps the file, checks every change and sends the new value to all players. A display
setting only changes what one player sees, and it stays on that player's computer whichever server
they join. A machine setting fits the computer that runs the game, such as how many threads a mod
may use. A player and a server owner each keep their own, and no server sends or replaces it.

Rules are public: every player with OasCore receives them, so a password or any other secret belongs in
a machine setting (`local`), never in a rule.

In single player, and on a LAN world you host, every rule is yours to change. On a dedicated
server, rules belong to operators, meaning players allowed to use `/gamerule`, and they change them
from the same screen. Other players open it for their display and machine settings only, which
is also all that can change on a server without OasCore. Opened from the title screen through Mod
Menu, the screen edits the files on your computer, the ones your single player worlds read.

## Where the files are

Each mod gets a folder under `config/oas/`, named after its mod id:

```
config/oas/<modid>/<modid>.json          rules, read by the server
config/oas/<modid>/<modid>-client.json   display settings, kept on the player's computer
config/oas/<modid>/<modid>-local.json    machine settings, kept on the computer that runs the game
config/oas/<modid>/<modid>.md            every setting explained, with its default and its limits
config/oas/<modid>/backup/               damaged files moved aside, the five most recent kept
```

The files can be edited by hand while the game or the server runs: OasCore notices the change and
applies it. A value of the wrong type goes back to its default and a number out of range is brought
back inside its limits. A misspelled setting name is matched to the one it was meant for, when
exactly one is close enough. Each repair writes a line to the log, and operators get a message when
they join, as does the owner of a single player world.

A file that cannot be read at startup is moved to `backup/` and replaced by one holding the
defaults. A hand edit that breaks the file while the game runs changes nothing: the current values
stay and the file is left for you to fix. Operators online get a message about it.

When a mod update adds settings, they are written into the file with their defaults, and what was
already set stays as it was. A mod that kept its config at `config/oas/<modid>.json` before OasCore
has that file moved into its folder the first time its rules load. When the folder already holds a
rules file, the old one goes to `backup/` instead.

## When something is missing

This part is for Fabric only: NeoForge and Forge already list missing mods on a screen of their own.

Fabric refuses to start when a mod's required dependency is missing, and says so in an error window
in English. That is what happens without Fabric API, which OasCore itself requires. For the other APIs
and the Java version OAS mods need, OasCore takes over the check. It looks
at all of them before the game starts, then lists every problem on one screen before the main menu,
in French when the game is set to French and in English otherwise.

Each missing or outdated API gets one line, with the version needed and the mods asking for it.
When two mods ask for different versions of the same API, the line keeps the higher one. A mod that
needs a newer Java than the one running the game gets its own line, pointing to Adoptium. Every line
has a button that opens a download page, and a Quit button closes the game.

![The startup screen naming a missing API, the version needed and the mod asking for it](web/public/assets/img/missing-en-without-pc.webp)

The code of the mods concerned never runs, so nothing crashes on the way to that screen. On a
dedicated server the same report goes to the log, in English, and the server stops cleanly.

## Using OasCore in a mod

### Declaring settings

A mod declares its settings as static fields of one class, then registers them when it starts:
from `onInitialize` on Fabric, from the constructor of the mod class on NeoForge and Forge. This class gives a mod three rules, one display setting and one machine setting:

```java
public final class ExampleOptions {
    public static final OasOptions OPTIONS = OasConfig.define("examplemod");

    private static final OptionGroup GENERAL = OPTIONS.rules("general");
    public static final BoolOption ENABLED = GENERAL.bool("enabled", true);
    public static final IntOption SEARCH_RADIUS = GENERAL.integer("searchRadius", 48, 8, 256);
    public static final ChoiceOption<Mode> MODE = GENERAL.choice("mode", Mode.GROUPED);

    private static final OptionGroup DISPLAY = OPTIONS.display("display");
    public static final BoolOption SHOW_PARTICLES = DISPLAY.bool("showParticles", true);

    private static final OptionGroup MACHINE = OPTIONS.local("machine");
    public static final IntOption WORKER_THREADS = MACHINE.integer("workerThreads", 2, 1, 16);

    private ExampleOptions() {
    }

    public enum Mode {
        GROUPED,
        ONE_BY_ONE
    }
}
```

```java
@Override
public void onInitialize() {
    OasConfig.register(ExampleOptions.OPTIONS);
}
```

`rules` opens a category of rules and `display` a category of display settings. `local` opens a
category of machine settings: a thread count, a graphics card index, anything that belongs to the
computer rather than to the world. They load everywhere, a dedicated server included, from
`<modid>-local.json`, and they never travel: no server sends them, and none replaces them on a
client. A player changes them in the settings screen, a server owner in the file. The types are
`bool`, then `integer` and `decimal` with or without limits, `text` with a maximum length, and
`choice` over any enum, and the lists `textList`, `integerList`, `decimalList` and `idList`. A list is stored as a JSON array, and the settings
screen edits it from a field that opens a panel with suggestions. An `idList` takes an `IdKind`
(`BLOCK`, `ITEM`, `ENTITY`, `DIMENSION` or `BIOME`; the first three open as a
clickable grid of icons with a search field), and every list takes an optional maximum
number of entries as its last argument. Keys and category names are camelCase. A default outside its
limits, a key declared twice or a key that is not camelCase throws while the class loads, so the
first launch fails on the mistake before it can reach a player's file.

```java
public static final ListOption<String> IGNORED_BLOCKS =
    GENERAL.idList("ignoredBlocks", IdKind.BLOCK, List.of("minecraft:bedrock"), 32);
public static final ListOption<Integer> LEVELS =
    GENERAL.integerList("levels", List.of(1, 5, 10), 1, 100);
```

`flags` is for rules given name by name, such as what each mob may not do. Each line of the screen is one id or one
group with a button per constant of an enum, red when blocked and green when let in. A line with no flags of its own
follows its parent and shows its colours paler. The groups come first, then a supplier gives the ids, asked each time
the screen opens because registries are still filling when a mod starts:

```java
public static final FlagsOption<SpawnKind> RULES = GENERAL.flags("rules", SpawnKind.class,
    List.of(new FlagLine("monsters", "", "examplemod.group.monsters", "groups")),
    () -> List.of(new FlagLine("minecraft:zombie", "monsters", "entity.minecraft.zombie", "mobs")));
```

A `FlagLine` holds the key written in the file, the key of its parent or an empty text, the translation key of its name
and its category on the screen. In the file the value is an object, `{"monsters": ["natural"], "minecraft:zombie": []}`:
an empty list lets everything in, `"all"` blocks everything and `"!egg"` everything but eggs. Each click sends one line
only, so two operators never undo each other.

On a server, an operator of level 2, the one of `/gamerule`, may change the rules. A mod whose rules open rights to others,
such as the level one of its commands needs, asks for more, from 2 to 4, with
`OasConfig.define("examplemod").rulesLevel(4)`. Operators under that level neither see nor change the rules of that mod.
The player who hosts the world always can.

`OPTIONS.set(option, value)` changes a setting from the mod's own code, a command for instance, as the screen would: the
limits are checked, the file is saved and the players get the value. Call it on the server thread for a rule.

`get()` returns the current value without allocating, as an `int`, a `double` or a `boolean` for
those types. On a client connected to a server, a rule returns the server's value once it has
arrived. `onChange(listener)` runs after each change, on the server thread for a rule and on the
render thread for a display setting. A machine setting runs it on a client's render thread, and on
a dedicated server on the server thread. A rule whose value comes from a server runs it on the client's
render thread. A setting renamed between two versions keeps the player's value through `renamedFrom`:

```java
public static final IntOption SEARCH_RADIUS =
    GENERAL.integer("searchRadius", 48, 8, 256).renamedFrom("radius");
```

### Names on screen

The tab takes the mod's name and icon from its metadata: `name` and `icon` in `fabric.mod.json`,
`displayName` and `logoFile` in `neoforge.mods.toml` or `mods.toml`. Everything else on the screen
comes from the mod's own lang files:

```
<modid>.config.<key>             the setting's name
<modid>.config.<key>.tooltip     what it changes, shown on hover
<modid>.category.<category>      the category title
<modid>.config.<key>.<choice>    one value of a choice or one flag, the enum constant in lowercase
<modid>.config.<key>.<flag>.tooltip   what a flag blocks, shown on its button
```

The English file also feeds the `<modid>.md` explanation, which is why a dedicated server writes it
in English too.

### Declaring dependencies on Fabric

Fabric checks every entry of `depends` on its own, before OasCore can say anything. So an OAS mod
keeps in `depends` what Fabric has to check itself, `minecraft` and `fabricloader` as in any Fabric
mod plus `oascore` and `fabric-api`, and lists in `recommends` everything OasCore checks for it: Java and
any other API, each with the minimum the mod was built against. In an OAS mod, `recommends` means
required. A mod that is only nice to have goes in `suggests`.

Entry points go through OasCore's `oas` language adapter. When the check fails, the adapter hands
Fabric an empty entry point instead of the mod's class, and none of the mod's code runs:

```json
"depends": {
  "oascore": ">=1.4.0",
  "fabric-api": ">=<Fabric API version>"
},
"recommends": {
  "java": ">=<Java release>"
},
"entrypoints": {
  "main": [{ "adapter": "oas", "value": "oas.dreyka.examplemod.ExampleMod" }],
  "client": [{ "adapter": "oas", "value": "oas.dreyka.examplemod.client.ExampleModClient" }]
}
```

Every mixin config of the mod names OasCore's plugin, which keeps its mixins out when the check
fails:

```json
"plugin": "oas.dreyka.oascore.boot.GatedMixinPlugin"
```

A mixin config that already has a plugin of its own makes it extend `GatedMixinPlugin` and asks
`super.shouldApplyMixin` first.

### Adding OasCore to the build

There is one artifact per loader and Minecraft version, `oas.dreyka.oascore:oascore-<loader>-<minecraft>`.
Publish them to the local Maven repository with `./gradlew publishToMavenLocal`, once and again after
each change, then depend on the one that fits:

```groovy
repositories { mavenLocal() }

// fabric-loom from 26.1
implementation "oas.dreyka.oascore:oascore-fabric-26.4.1:1.4.1"
// fabric-loom-remap before 26.1
modImplementation "oas.dreyka.oascore:oascore-fabric-1.21.1:1.4.1"
// ModDevGradle and ForgeGradle
implementation "oas.dreyka.oascore:oascore-neoforge-1.21.1:1.4.1"
```

The mod's jar then carries OasCore, so players never install it. On Fabric the jar goes in
`META-INF/jars/`, named in `fabric.mod.json` as `"jars": [{ "file": "META-INF/jars/<jar>" }]`, which
`include` does for you. On NeoForge and Forge it goes in `META-INF/jarjar/` next to a `metadata.json`.
`gradle/demo.gradle` writes both with a plain `Jar` task, for every version.

## Building and testing

One Gradle project holds every version and loader. The Java versions it looks for are listed in
`gradle.properties`. Jars land in `build/jars/`.

```
./gradlew build                                  every jar, with the unit tests
./gradlew :neoforge-1.21.1:jar                   one jar, :<loader>-<minecraft>:
./gradlew :fabric-26.4.1:test                    unit tests on one version
./gradlew :fabric-26.4.1:runGameTest             tests inside a server
./gradlew :fabric-26.4.1:runClientGameTest       tests inside a game window
./gradlew demoJar                                the demo mod carrying OasCore, in build/demo/
```

`src/common` holds the behaviour, `src/<loader>` what one loader needs, and `src/compat` the few
classes that change between Minecraft versions: `versions/<loader>/<minecraft>/gradle.properties`
says which of them a version takes. `projet/tests/suite.md` lists every test and how to run it.

## Reporting a problem

Bugs and ideas go to the [issues](https://github.com/Dreyka-Oas/OasCore/issues), in English or in
French. Say which Minecraft version, loader and OAS mods you run, and attach `latest.log`.

## Support

OasCore is free. If it helps you, you can support its author on
[Patreon](https://www.patreon.com/DreykaOas).

## License

OasCore is under the MIT license, in `LICENSE`. A mention of OasCore when you reuse its code is
welcome, never a condition.
