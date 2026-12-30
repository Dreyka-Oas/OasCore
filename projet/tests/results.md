# Results

## Version 1.5.0, 2026-12-30, computer shared with other work

| Test | Cells | Result |
|---|---|---|
| Unit tests | 26 builds | passed |
| In the game, alone then joined, message of the first world included | 26 cells | `PASS 26 / 26` each |

The link of the message opens the settings on every cell. NeoForge 1.21.11 was replayed: the first run was stopped by the
limit of programs of the test computer, not by the mod. `forged.py` and the server game test were not replayed.

## Version 1.4.3, 2026-12-23, computer shared with other work

| Test | Cells | Result |
|---|---|---|
| Unit tests, demo jars | 9 on Fabric, 26 builds | passed |
| Made-up players, `forged.py` | 1.21.1, every loader | `PASS 12 / 12` each |
| In the game, alone then joined | NeoForge 1.21.1, Fabric 26.4.1, Forge 1.20.1 | `PASS 22 / 22` each |
| Server game test | Fabric 26.4.1 | passed |

Before the fixes `forged.py` failed: an operator of level 2 changed a rule, got the screen and the message about a damaged
file of a mod asking for level 3, and 200 packets of a player who never announced OasCore wrote 404 errors, 730,809
characters, in the log of NeoForge. The other cells, the oldest accepted loaders and the startup check were not replayed.

## Speed and security, step 8, 2026-12-22, fixes of commit 22023d3

Flood of one player, one packet per millisecond for 10 seconds, on a simulated clock with the classes built for Fabric 26.4.1.
"After" is counted by running the limits; "before" is one answer per packet, as the code did. Bytes are the content of the
packets, without their headers, for the test mod `demo`.

| Measure | Before | After |
|---|---|---|
| Answers to the 9,800 edits past the limit of 20 per second | 9,800 packets, 313,600 bytes | 10 packets, 320 bytes |
| Rules screens sent for 10,000 requests | 10,000 packets, 4,140,000 bytes | 20 packets, 8,280 bytes |
| Reads of `en_us.json` for a player in English, per mod | 2 | 1 |
| Start-up, ms per tick, memory | not measured | not measured |

The commit adds nothing to the server tick. The client tick gains one look at the edits still waiting for an answer.

- Security: a file nested deeper than 64 objects is treated as broken instead of overflowing the stack, control characters
  can no longer add lines to the log, and the Forge renamer has an exact version. Rules are public, the README says so.
- Network: past the limit, one refusal per second and per player; about two rules screens per second and per player. A server
  thread running late can send one screen more. Rules sent when they change or when a player joins are as before.
- CPU: no cost per server tick found by reading the code; the screen limit also bounds how often a player makes the server
  build it. Time not measured.
- GPU: no drawing code changed; reading the code found nothing worth changing. Not measured.

In the game, alone then joined, jars holding these fixes: `PASS 22 / 22` on the 26 cells. Forge 26.3 and 26.4.1 needed replays:
the test tool refused to start the second game while it was still closing the first.

## Clean code, step 9, 2026-12-22, commit a04b029, computer shared with other work

| Test | Cells | Result |
|---|---|---|
| Unit tests, demo and fixture jars, game tests | 26 builds, Fabric 26.1.2 to 26.4.1 | passed |
| Dedicated server, newest and oldest accepted Fabric loader | 26 and 9 | `PASS 14 / 14` each |
| Startup check | 9, twice | `PASS 7 / 7` each |
| In the game, alone then joined | 26 | `PASS 22 / 22` each, pictures looked at on NeoForge 1.21.1 only |

The first run in the game stopped early: the test tool refused to start a game while it was still closing the one before.
`client.py` now waits five seconds after closing a game. On that run Fabric 1.21.8 also went past its 15 minutes, for a reason
not found; it passed on the second run.

## OasCore 1.4.1, final jars, 2026-12-22, computer shared with other work

| Test | Cells | Result |
|---|---|---|
| Unit tests, demo and fixture jars, game tests | 26 builds, Fabric 26.1.2 to 26.4.1 | passed |
| Dedicated server, newest and oldest accepted Fabric loader | 26 and 9 | `PASS 14 / 14` each |
| Startup check | 9, twice | `PASS 7 / 7` each |
| In the game, alone then joined | 26 | `PASS 22 / 22` each, pictures looked at (French and English) |

Forge 1.21.1 missed 9 points on the first run, with the processor full; `PASS 22 / 22` when replayed.

Replayed on the jars built from commit 7ee93bb: build, unit and game tests passed, dedicated servers `PASS 14 / 14` on
26 and on the 9 oldest Fabric loaders, startup 18 of 18, in the game `PASS 22 / 22` on 26 of 26 (16 on 2026-12-22, 10 on
2026-12-23; general and list pictures of those 10 looked at).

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

Version 1.4.2 (commit 3b832df): build, unit and game tests passed, dedicated servers `PASS 14 / 14` on 26 and on the
9 oldest Fabric loaders (26.2 failed one check once because another session stopped its server, and passed when run again), startup 18 of
18, in the game `PASS 22 / 22` on 26 of 26 (list pictures looked at). Scrollbars dragged by hand on NeoForge 1.21.1:
item window and word list; the drop-down list only by unit test.
