"""Startup check on a dedicated server: boot.py <version> [--port 25571] [--oldest]. Fabric only, the one
loader that needs it. --oldest takes the oldest Fabric loader the mod accepts.

Each scenario starts the real server with the small mods of fixtures/ and reads its log. Run `./gradlew fixtureJars`
first. It shares the server folders of server.py: never run both at once on the same version."""
import json, os, re, shutil, subprocess, sys, time, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path.home() / "projets/oas/outils/mcweb"))
import launcher

V = sys.argv[1]
PORT = sys.argv[sys.argv.index("--port") + 1] if "--port" in sys.argv else "25571"
OLDEST = "--oldest" in sys.argv
FIX = ROOT / "build/fixtures"
# The number of this version: jars of older ones may still lie in the same folder.
NUMBER = re.search(r"mod_version=(.*)", (ROOT / "gradle.properties").read_text())[1]
OASCORE = ROOT / f"build/jars/oascore-fabric-{V}-{NUMBER}.jar"
D = Path(os.environ.get("OASCORE_SERVERS", "/tmp/oascore-servers")) / (f"{V}-fabric" + "-oldest" * OLDEST)
t = tuple(map(int, V.split(".")))
JAVA = "/usr/lib/jvm/java-%s-openjdk/bin/java" % (25 if t >= (26,) else 21 if t >= (1, 20, 5) else 17)
CAP = ["taskset", "-c", subprocess.run(["mcweb", "cores"], capture_output=True, text=True, check=True).stdout.strip(), "nice", "-n", "10"]
LIGHT = ["-XX:TieredStopAtLevel=1", "-XX:ReservedCodeCacheSize=240m"]
env = {k: v for k, v in os.environ.items() if k not in ("LD_LIBRARY_PATH", "_JAVA_OPTIONS", "JAVA_TOOL_OPTIONS")}
MADE = D / "fixtures"
shutil.rmtree(MADE, ignore_errors=True)
MADE.mkdir()


def renumbered(version):
    """The same OasCore under another number, to see that the newest one wins."""
    path = MADE / f"oascore-{version}.jar"
    with zipfile.ZipFile(OASCORE) as old, zipfile.ZipFile(path, "w") as new:
        for entry in old.namelist():
            data = old.read(entry)
            if entry == "fabric.mod.json":
                data = json.dumps({**json.loads(data), "version": version}).encode()
            new.writestr(entry, data)
    return path


def carrying(fixture, oascore):
    path = MADE / f"{fixture}.jar"
    shutil.copy(FIX / f"{fixture}.jar", path)
    with zipfile.ZipFile(path, "a") as jar:
        jar.write(oascore, "META-INF/jars/oascore.jar")
    return path


api1, api2, a, b, java = (FIX / f"{name}.jar" for name in ("api-1.0.0", "api-2.0.0", "a", "b", "javaneed"))
nested, newer = carrying("nested", OASCORE), carrying("newer", renumbered("9.0.0"))
STOPPED = "OasCore stopped the game before it loaded"
# Without Fabric API the loader itself refuses, before any mod runs.
REFUSED = "of fabric-api, which is missing"
# name: mods, Fabric API present, expected lines, lines that must not appear
SCENARIOS = {
    "absent": ([OASCORE, a], False, [REFUSED], [STOPPED, "test A started"]),
    "too old": ([OASCORE, api1, b], True, [STOPPED, r"OasCore Test API: version too old\. Installed version: 1\.0\.0, minimum version: 2\.0\.0\. Needed by: OasCore Test B"], ["test B started", "Fabric API:"]),
    "two minimums": ([OASCORE, api1, a, b], True, [STOPPED, r"minimum version: 2\.0\.0\. Needed by: OasCore Test A.*OasCore Test B"], ["test A started", "test B started", "minimum version: 1.5.0"]),
    "java": ([OASCORE, java], True, [STOPPED, r"Java: version too old\. Installed version: \d+, minimum version: 99\. Needed by: OasCore Test Java.*adoptium\.net"], ["test Java started"]),
    "all good": ([OASCORE, api2, a, b], True, [r"test A started, fixture api answered A through the fixture mixin", r"test B started, fixture api answered B", r"Done \("], [STOPPED]),
    "nested": ([nested], True, [STOPPED, r"GeckoLib: not installed\. Minimum version: 4\.0\.0\. Needed by: OasCore Test Nested"], ["test Nested started"]),
    "nested, newest kept": ([nested, newer], True, [STOPPED, r"oascore 9\.0\.0", r"GeckoLib: not installed\. Minimum version: 5\.0\.0\. Needed by: OasCore Test Nested.*OasCore Test Newer"], ["test Nested started", "test Newer started"]),
}
(D / "eula.txt").write_text("eula=true\n")
(D / "server.properties").write_text(f"online-mode=false\nserver-port={PORT}\nlevel-type=minecraft\\:flat\nview-distance=3\nmax-tick-time=-1\nsync-chunk-writes=false\n")
res = {}
for name, (mods, api, expected, unwanted) in SCENARIOS.items():
    shutil.rmtree(D / "config", ignore_errors=True)
    launcher.fill_mods(D, list(map(str, mods)), V, "fabric")
    if not api:
        for jar in (D / "mods").glob("fabric-api*"):
            jar.unlink()
    out = D / "boot.txt"
    with out.open("w") as log:
        p = subprocess.Popen(CAP + [JAVA, "-XX:ActiveProcessorCount=1", *LIGHT, "-Xmx1G", "-jar", "server.jar", "nogui"], cwd=D, env=env,
            stdin=subprocess.PIPE, stdout=log, stderr=subprocess.STDOUT, text=True)
    end = time.time() + 240
    while p.poll() is None and time.time() < end and "Done (" not in out.read_text(errors="replace"):
        time.sleep(.2)
    if p.poll() is None:
        p.communicate("stop\n", 60)
    text = out.read_text(errors="replace")
    stopped = STOPPED in expected or REFUSED in expected
    wrong = [e for e in expected if not re.search(e, text)] + [u for u in unwanted if u in text]
    if p.returncode != (1 if stopped else 0):
        wrong.append(f"exit {p.returncode}")
    res[name] = wrong or True
ok = all(v is True for v in res.values())
print(V, "fabric boot" + " oldest loader" * OLDEST, "PASS" if ok else "CHECK", sum(v is True for v in res.values()), "/", len(res), {k: v for k, v in res.items() if v is not True}, flush=True)
sys.exit(not ok)
