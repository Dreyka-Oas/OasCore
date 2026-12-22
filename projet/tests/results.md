# Results

## OasCore 1.4.1, final jars, 2026-12-22, computer shared with other work

| Test | Cells | Result |
|---|---|---|
| Unit tests, demo and fixture jars, game tests | 26 builds, Fabric 26.1.2 to 26.4.1 | passed |
| Dedicated server, newest and oldest accepted Fabric loader | 26 and 9 | `PASS 14 / 14` each |
| Startup check | 9, twice | `PASS 7 / 7` each |
| In the game, alone then joined | 26 | `PASS 22 / 22` each, pictures looked at (French and English) |

Forge 1.21.1 missed 9 points on the first run, with the processor full; `PASS 22 / 22` when replayed.

## Replay before changes, 2026-12-22, master 09c3ca5 (1.4.0), computer shared with other work

| Test | Cells | Result |
|---|---|---|
| Unit tests, demo and fixture jars, game tests | 26 builds, Fabric 26.1.2 to 26.4.1 | passed |
| Dedicated server, newest and oldest accepted Fabric loader | 26 and 9 | `PASS 14 / 14` each (Forge 26.4.1 on the second run) |
| Startup check | 9, twice | `PASS 7 / 7` each |
| In the game, alone then joined | 26 | `PASS 22 / 22` each: 23 on the first run, 3 on the second (two could not start on the busy computer) |

Found: Enter in the settings screen with no control focused raises a NullPointerException in `OptionList.focusedRow`
(seen once on Fabric 26.4.1). `OptionListTest` fails on it.

Checks of the last full run, on the final jars of 1.4.0, 2026-12-21, on a computer shared with other work.

| Test | Cells | Result |
|---|---|---|
| Unit tests, demo and fixture jars | 9 on Fabric, 26 builds | passed |
| Startup check, newest and oldest accepted loader | 9, twice | `PASS 7 / 7` each |
| Dedicated server | 26 | `PASS 14 / 14` each |
| Dedicated server, oldest accepted Fabric loader | 9 | `PASS 14 / 14` each |
| Game tests from Gradle (`runGameTest`, `runClientGameTest`) | Fabric 26.1.2 to 26.4.1 | passed |
| In the game, alone then joined | 26 | `PASS 22 / 22` each, pictures looked at |

Found by this run and fixed before the release:

- On Minecraft 1.20.1 to 1.21.11 with the oldest accepted loaders, a mod naming `GatedMixinPlugin` crashed at startup.

Seen on the way, none from OasCore:

- One click of the test was lost on Forge 1.21.1 on an overloaded computer; passed when replayed.
- 1.20.1 took over a minute to save its spawn on a busy disk: the test servers no longer force each chunk to the disk.
- The NeoForge 1.21.11 installer ran out of threads when the test announced one processor; it announces two now.
