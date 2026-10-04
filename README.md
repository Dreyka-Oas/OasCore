# OasCore

OasCore is the library that every OAS mod for Fabric carries inside its jar. It does two jobs. It
gives all OAS mods one settings screen, with one folder of files per mod, and it checks at startup
that the APIs and the Java version those mods need are there, so a player reads a clear message
instead of a crash.

Players never install it on its own. Each OAS mod embeds a copy, and when several of them do,
Fabric loads the newest. It runs on Minecraft 26.1.2 with Fabric Loader 0.19.5 or newer and needs
Java 27. Fabric API 0.155.3 or newer is expected, and Mod Menu is optional.

## Changing settings

The pause menu has a square OAS button to the left of Options. It opens the settings screen, and so
does `/oas` in chat, while `/oas <modid>` opens it on one mod. With Mod Menu installed, the config
button of each OAS mod leads to the same screen, on that mod's tab.

The mods are listed in a column on the left, with the categories of the selected mod under its
name. Each setting gets the control that fits it: a switch, a slider next to the exact number, a
text field, or a list of choices. Hovering a setting's name shows what it changes, its default and
its limits. The arrow at the end of a row puts the default back, and the search field at the top
looks through every mod at once.

A change applies the moment it is made, with no restart. A value the setting cannot take is
refused, and the line at the bottom of the screen says why.

## Rules, display settings and machine settings

Every setting is one of three kinds. A rule decides how the game plays, so it belongs to the server:
the server keeps the file, checks every change and sends the new value to all players. A display
setting only changes what one player sees, and it stays on that player's computer whichever server
they join. A machine setting fits the computer that runs the game, such as how many threads a mod
may use. A player and a server owner each keep their own, and no server sends or replaces it.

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

Fabric refuses to start when a mod's required dependency is missing, and says so in an error window
in English. OasCore takes over that check for the APIs and the Java version OAS mods need. It looks
at all of them before the game starts, then lists every problem on one screen before the main menu,
in French when the game is set to French and in English otherwise.

Each missing or outdated API gets one line, with the version needed and the mods asking for it.
When two mods ask for different versions of the same API, the line keeps the higher one. A mod that
needs a newer Java than the one running the game gets its own line, pointing to Adoptium. Every line
has a button that opens a download page, and a Quit button closes the game.

The code of the mods concerned never runs, so nothing crashes on the way to that screen. On a
dedicated server the same report goes to the log, in English, and the server stops cleanly.

## Using OasCore in a mod

### Declaring settings

A mod declares its settings as static fields of one class, then registers them from
`onInitialize`. This class gives a mod three rules, one display setting and one machine setting:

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
client. A player changes them in the settings screen, a server owner in the file. `local` arrived
in OasCore 1.1.0: a mod that uses it asks for `"oascore": ">=1.1.0"` in `depends`. The types are
`bool`, then `integer` and `decimal` with or without limits, `text` with a maximum length, and
`choice` over any enum. Lists arrived in OasCore 1.2.0: `textList`, `integerList`, `decimalList`
and `idList`, on rules, display and local alike. A list is stored as a JSON array, and the settings
screen edits it from a field that opens a panel with suggestions. An `idList` takes an `IdKind`
(`BLOCK`, `ITEM`, `ENTITY`, `DIMENSION` or `BIOME`), and every list takes an optional maximum
number of entries as its last argument. A mod that uses lists asks for `"oascore": ">=1.2.0"` in
`depends`. A 1.1.0 client connected to a server simply does not show the list rules. Keys and category names are camelCase. A default outside its limits, a key
declared twice or a key that is not camelCase throws while the class loads, so the first launch
fails on the mistake before it can reach a player's file.

```java
public static final ListOption<String> IGNORED_BLOCKS =
    GENERAL.idList("ignoredBlocks", IdKind.BLOCK, List.of("minecraft:bedrock"), 32);
public static final ListOption<Integer> LEVELS =
    GENERAL.integerList("levels", List.of(1, 5, 10), 1, 100);
```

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

The tab takes the mod's `name` and `icon` from its `fabric.mod.json`. Everything else on the screen
comes from the mod's own lang files:

```
<modid>.config.<key>             the setting's name
<modid>.config.<key>.tooltip     what it changes, shown on hover
<modid>.category.<category>      the category title
<modid>.config.<key>.<choice>    one value of a choice setting, the enum constant in lowercase
```

The English file also feeds the `<modid>.md` explanation, which is why a dedicated server writes it
in English too.

### Declaring dependencies

Fabric checks every entry of `depends` on its own, before OasCore can say anything. So an OAS mod
keeps in `depends` what Fabric has to check itself, `minecraft` and `fabricloader` as in any Fabric
mod plus `oascore`, and lists in `recommends` everything OasCore checks for it: Java, Fabric API and
any other API, each with the minimum the mod was built against. In an OAS mod, `recommends` means
required. A mod that is only nice to have goes in `suggests`.

Entry points go through OasCore's `oas` language adapter. When the check fails, the adapter hands
Fabric an empty entry point instead of the mod's class, and none of the mod's code runs:

```json
"depends": {
  "oascore": ">=1.0.0"
},
"recommends": {
  "java": ">=<Java release>",
  "fabric-api": ">=<Fabric API version>"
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

OasCore reaches the other builds through the local Maven repository. Publish it from its own Gradle
project, `versions/fabric/<version>/`, with `./gradlew publishToMavenLocal`, once and again after
each change. The OAS mod then embeds it, with `oascore_version` set in its own `gradle.properties`:

```kotlin
repositories {
    mavenLocal()
}

dependencies {
    implementation("oas.dreyka.oascore:oascore:${project.property("oascore_version")}")
    include("oas.dreyka.oascore:oascore:${project.property("oascore_version")}")
}
```

`include` puts the OasCore jar inside the mod's jar, which is why players never install it.

## Building and testing

Building needs Java 27. The Gradle project sits in `versions/fabric/<version>/` and its wrapper
downloads Gradle 9.8.0. From there:

```
./gradlew build                 compiles, runs the unit tests, builds the jar in build/libs/
./gradlew test                  unit tests only
./gradlew runGameTest           server game tests
./gradlew runClientGameTest     client game tests in a game window, screenshots in
                                build/run/clientGameTest/screenshots/
./gradlew publishToMavenLocal   makes OasCore available to the other OAS mods' builds
```

The `fixtures/` subproject builds the small test mods that trigger each case of the startup check.
They never ship.

## Reporting a problem

Bugs and questions go to the public tracker,
[oascore-support](https://github.com/Dreyka-Oas/oascore-support), which has a form in English and
one in French. Say which Minecraft version and which OAS mods you run, and attach `latest.log`.

## License

OasCore is under the MIT license, in `LICENSE`. A mention of OasCore when you reuse its code is
welcome, never a condition.
