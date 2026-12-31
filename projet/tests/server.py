"""Dedicated server check of one demo jar: server.py <version> <loader> [--port 25571] [--stay] [--oldest].

Starts the server of that version and loader with the demo mod, which carries OasCore, and checks every file rule.
--stay leaves it running until the file <server folder>/stop exists, for a client to join. Lines added meanwhile to
<server folder>/commands are typed in its console. --oldest takes the oldest Fabric loader the mod accepts.
OASCORE_JAVA adds options to Java, OASCORE_OPS is written in ops.json."""
import json, os, re, shutil, subprocess, sys, time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MCWEB = Path.home() / "projets/oas/outils/mcweb"
sys.path.insert(0, str(MCWEB))
import launcher

V, L = sys.argv[1:3]
STAY = "--stay" in sys.argv
OLDEST = "--oldest" in sys.argv
PORT = sys.argv[sys.argv.index("--port") + 1] if "--port" in sys.argv else "25571"
JAR = ROOT / f"build/demo/oascore-demo-{L}-{V}.jar"
D = Path(os.environ.get("OASCORE_SERVERS", "/tmp/oascore-servers")) / (f"{V}-{L}" + "-oldest" * OLDEST)
D.mkdir(parents=True, exist_ok=True)
t = tuple(map(int, V.split(".")))
JAVA = "/usr/lib/jvm/java-%s-openjdk/bin/java" % (25 if t >= (26,) else 21 if t >= (1, 20, 5) else 17)
# One core is enough for these small worlds: mcweb names the least busy one.
CAP = ["taskset", "-c", subprocess.run(["mcweb", "cores"], capture_output=True, text=True, check=True).stdout.strip(), "nice", "-n", "10"]
LIGHT = ["-XX:TieredStopAtLevel=1", "-XX:ReservedCodeCacheSize=240m"]
env = {k: v for k, v in os.environ.items() if k not in ("LD_LIBRARY_PATH", "_JAVA_OPTIONS", "JAVA_TOOL_OPTIONS")}


def install():
    if L == "fabric":
        if not (D / "server.jar").exists():
            meta = "https://meta.fabricmc.net/v2/versions"
            loader = launcher.fetch_json(f"{meta}/loader/{V}")[0]["loader"]["version"]
            if OLDEST:
                loader = re.search(r"loader_minimum=(.*)", (ROOT / f"versions/fabric/{V}/gradle.properties").read_text())[1]
            installer = launcher.fetch_json(f"{meta}/installer")[0]["version"]
            launcher.download(f"{meta}/loader/{V}/{loader}/{installer}/server/jar", D / "server.jar")
        return ["-jar", "server.jar", "nogui"]
    if not list(D.glob("libraries/**/unix_args.txt")) and not list(D.glob("forge-*shim.jar")):
        name = f"forge-{V}-*" if L == "forge" else "neoforge-" + (V if t >= (26, 1, 1) else V + ".0" if t >= (26,) else V[2:]) + ".*"
        jar = sorted((Path.home() / ".local/share/mcweb/installers").glob(name + "-installer.jar"))[-1]
        # Two, or Java starts one thread per task and the NeoForge installer runs out of them.
        done = subprocess.run(CAP + [JAVA, "-XX:ActiveProcessorCount=2", "-Xmx1G", "-Djava.io.tmpdir=.", "-jar", str(jar), "--installServer"], cwd=D, env=env, capture_output=True, text=True)
        if done.returncode:
            sys.exit(f"{V} {L} INSTALL FAIL {done.stdout[-400:]}")
    args = list(D.glob("libraries/**/unix_args.txt"))
    return [f"@{args[0].relative_to(D)}", "nogui"] if args else ["-jar", next(D.glob("forge-*shim.jar")).name, "nogui"]


run = install()
for folder in ("mods", "config", "world"):
    shutil.rmtree(D / folder, ignore_errors=True)
(D / "mods").mkdir()
if L != "fabric":
    # The update notice reads the site of the mod, which is checked by its own test once online.
    (D / "config").mkdir()
    (D / "config/fml.toml").write_text("versionCheck = false\n")
(D / "stop").unlink(missing_ok=True)
(D / "commands").write_text("")
(D / "ops.json").write_text(os.environ.get("OASCORE_OPS", "[]"))
shutil.copy(JAR, D / "mods")
if L == "fabric":
    launcher.fill_mods(D, [str(JAR)], V, L)
(D / "eula.txt").write_text("eula=true\n")
# Chunks are not forced to the disk one by one: 1.20.1 keeps 441 of them at spawn, over a minute to stop on a busy disk.
(D / "server.properties").write_text(f"online-mode=false\nwhite-list=false\nserver-port={PORT}\nlevel-type=minecraft\\:flat\nview-distance=5\n"
    "simulation-distance=5\nspawn-protection=0\ndifficulty=peaceful\ngamemode=creative\nmax-tick-time=-1\nenforce-secure-profile=false\nsync-chunk-writes=false\n")
oas = D / "config/oas"
own = oas / "oascore_demo"
own.mkdir(parents=True, exist_ok=True)
(oas / "oascore_demo.json").write_text('{"sleepDistance": 70, "enabled": "yes please", "maxSleeperz": 9000}')
(own / "oascore_demo-local.json").write_text('{"workerThreads": oops')
out = D / "out.txt"
with out.open("w") as log:
    p = subprocess.Popen(CAP + [JAVA, "-XX:ActiveProcessorCount=1", *LIGHT, "-Xmx1G", *os.environ.get("OASCORE_JAVA", "").split(), *run], cwd=D, env=env, stdin=subprocess.PIPE, stdout=log, stderr=subprocess.STDOUT, text=True)


def text():
    return out.read_text(errors="replace")


def wait(pattern, limit, start=0):
    end = time.time() + limit
    while time.time() < end and p.poll() is None:
        if m := re.search(pattern, text()[start:]):
            return m
        time.sleep(.2)
    return None


def edit(old, new, expected):
    s = len(text())
    rules.write_text(rules.read_text().replace(old, new))
    return bool(wait(expected, 15, s))


res = {"start": bool(wait(r"Done \(", 300))}
if res["start"]:
    rules = own / "oascore_demo.json"
    wait("demo sleepDistance = 70", 5)
    try:
        got = {k: v for group in json.loads(rules.read_text()).values() for k, v in group.items()}
        res["old file moved in"] = got["sleepDistance"] == 70 and not (oas / "oascore_demo.json").exists()
        res["wrong type repaired"] = got["enabled"] is True
        res["typo matched and limited"] = got["maxSleepers"] == 512
        res["list kept"] = got["calmMobs"][0].endswith("zombie")
        res["broken file rewritten"] = json.loads((own / "oascore_demo-local.json").read_text())["machine"]["workerThreads"] == 2
        res["broken file kept"] = any((own / "backup").iterdir())
        res["explanation written"] = "How far, in blocks" in (own / "oascore_demo.md").read_text()
        res["no display file"] = not (own / "oascore_demo-client.json").exists()
        res["hand edit"] = edit('"sleepDistance": 70', '"sleepDistance": 99', "demo sleepDistance = 99")
        res["hand edit limited"] = edit('"sleepDistance": 99', '"sleepDistance": 9999', "demo sleepDistance = 256")
        # The log comes before the corrected file is written back.
        end = time.time() + 10
        while '"sleepDistance": 256' not in rules.read_text() and time.time() < end:
            time.sleep(.1)
        good = rules.read_text()
        res["broken hand edit ignored"] = edit("{", "{{", "(?i)oascore_demo.json") and not wait("demo enabled = false", 2) and "{{" in rules.read_text()
        rules.write_text(good)
        s = len(text())
        time.sleep(2)
        res["hand edit after a broken one"] = edit('"enabled": true', '"enabled": false', "demo enabled = false")
    except Exception as e:
        res["files"] = repr(e)
if STAY and res["start"]:
    print(V, L, "SERVER UP", res, flush=True)
    done = 0
    while not (D / "stop").exists() and p.poll() is None:
        lines = (D / "commands").read_text().splitlines()
        for line in lines[done:]:
            p.stdin.write(line + "\n")
            p.stdin.flush()
        done = len(lines)
        time.sleep(.2)
if p.poll() is None:
    p.stdin.write("stop\n")
    p.stdin.flush()
    try:
        res["stop"] = p.wait(60) == 0
    except subprocess.TimeoutExpired:
        p.kill()
        res["stop"] = False
if STAY:
    sys.exit()
# The game and its libraries say these on Alpine Linux with or without the mod.
NOISE = re.compile("No key layers|Appender DebugFile|kqueue|Only supported on OSX|SystemInfoProvider")
bad = [l[:260] for l in text().splitlines() if re.search(r"ERROR|FATAL|Exception|Mixin.*(?:fail|warn)", l) and not NOISE.search(l)]
ok = all(v is True for v in res.values()) and not bad
print(V, L, "PASS" if ok else "CHECK", sum(v is True for v in res.values()), "/", len(res), {k: v for k, v in res.items() if v is not True}, bad[:4], flush=True)
