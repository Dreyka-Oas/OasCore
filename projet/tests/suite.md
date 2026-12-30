# Test suite of OasCore

Everything below is replayed on the final jars before a release. One failure: fix it, then replay all. Results are
in `results.md`. A bug found gets a test that fails first.

| Nb | What | Versions | Run | Expected |
|---|---|---|---|---|
| 1 | Unit tests: declared settings and their limits, files read, repaired, moved and saved, packets and their size limits, rights, search, layout, lists, flags per line, startup report | 9 on Fabric | `./gradlew test` | no failure |
| 2 | Jars: the 26 build, metadata filled, icon inside | 26 | `./gradlew build demoJar` | build succeeds |
| 3 | Dedicated server, one demo mod carrying OasCore (14 points) | 26 | `projet/tests/servers.sh`, then `server.py <version> fabric --oldest` | `PASS 14 / 14` |
| 4 | In the game: single player, then joined to the dedicated server (26 points) | 26 | `projet/tests/clients.sh` | `PASS 26 / 26`, pictures looked at |
| 5 | Startup check with missing, old and nested mods (7 scenarios), on the newest and the oldest accepted loader | 9 on Fabric, twice | `./gradlew fixtureJars`, `projet/tests/boot.sh` | `PASS 7 / 7` |
| 6 | Server game tests: a rule edited by an operator, refused to others | 26.1.2 and later, Fabric | `./gradlew runGameTest` | all pass |
| 7 | Client game tests: every control with mouse and keyboard, search, lists, popups, icons, long names, startup screen, leaving a world, French and English | 26.1.2 and later, Fabric | `./gradlew runClientGameTest` | all pass, pictures looked at |
| 8 | Update notice: the address in the jar answers, read by the loader without error | NeoForge, Forge | after the site is online: start one server of each with `versionCheck = true` in `config/fml.toml` | no `Failed to process update information` in the log |
| 9 | Made-up players on a dedicated server whose mod asks for level 3: no rights, level 2, level 3, and one who never announced OasCore (12 points) | 1.21.1, every loader | `projet/tests/forged.py` | `PASS 12 / 12` |

## The 14 points of test 3

Start, old file moved in, wrong type repaired, misspelled name matched and limited, list kept, broken file rewritten,
broken file kept in `backup/`, explanation written, no display file on a server, hand edit applied, hand edit brought
back inside its limits, broken hand edit ignored, hand edit after a broken one, clean stop. No error in the log.

## The 26 points of test 4

Alone: three files, message of the first world said once then clicked, not said again, `/oas` and a switch, change read by the mod, slider, choice, text, a way blocked for every
mob and read by the mod, display switch, machine slider, hand edit in game, no complaint in the log. Joined: rules of the server received, own file untouched, message of the first world, refused without
rights, operator changes a rule, heard by the server, sent back to the client, hand edit of the server sent, own file
still untouched, no complaint in either log.

## What is not covered

The game tests of 6 and 7 need the real names of the game, so they run from 26.1.2 on. Older versions are covered by
1, 3, 4 and 5. Keyboard use of the screen is therefore tried by hand on one older version.

## Traps of the suite

Two things look like faults of the mod and are not to be undone:

- `fabric-api` is in `depends` of OasCore's own `fabric.mod.json`: without it Fabric Loader stops the game with its
  own message, before OasCore's report. The `absent` scenario of test 2 expects that message.
- The test servers run with `sync-chunk-writes=false`: on a busy disk 1.20.1 took over a minute to save its spawn.
