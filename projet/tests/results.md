# Results

Checks of the last full run, for 1.4.0, 2026-12-20, on a computer shared with other work.

| Test | Cells | Result |
|---|---|---|
| Unit tests, demo and fixture jars | 9 on Fabric, 26 builds | passed |
| Startup check | 9 | `PASS` each |
| Dedicated server | 26 | `PASS 14 / 14` each |
| Game tests from Gradle (`runGameTest`, `runClientGameTest`) | Fabric 26.1.2 to 26.4.1 | passed |
| In the game, alone then joined | 26 | `PASS 22 / 22` each, pictures looked at |

Seen on the way, none from OasCore:

- The double click test missed its 250 ms once on an overloaded computer; passed again when replayed.
- Two sessions playing the same version share no folder: the test reads only the folder of its own game.
- From 26.3 a new server writes `white-list=true`: the test server now writes `false`.
- `No SystemInfoProvider found` on Forge 26.4.1 servers comes from the game itself on this system.
