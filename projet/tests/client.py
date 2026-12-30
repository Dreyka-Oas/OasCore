"""In-game check of one demo jar in mcweb: client.py <version> <loader> [--single | --join] [--keep].

--single: a single player world, the pause menu button, the screen, every type of control.
--join: the dedicated server of server.py with this client on it, rules sent by the server, rights, sync both ways.
Both when none is given. Pictures go to $OASCORE_SHOTS, to be looked at."""
import json, os, re, shutil, socket, subprocess, sys, time
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
V, L = sys.argv[1:3]
JAR = ROOT / f"build/demo/oascore-demo-{L}-{V}.jar"
SHOTS = Path(os.environ.get("OASCORE_SHOTS", "/tmp/oascore-shots"))
SHOTS.mkdir(parents=True, exist_ok=True)
SERVER = Path(os.environ.get("OASCORE_SERVERS", "/tmp/oascore-servers")) / f"{V}-{L}"
INSTANCES = Path.home() / ".local/share/mcweb/instances"
# Measured on a 1280x720 window with the interface size mcweb gives (guiScale 2).
TOGGLE, SLIDER_END, CHOICE, DONE = (1017, 211), (1145, 259), (1017, 355), (640, 687)
LIMITS, WAYS, DISPLAY, MACHINE = (66, 199), (120, 239), (83, 279), (72, 319)
# The button "Nature" of the first line.
FIRST_WAY = (828, 211)
res = {}


def free_port():
    # Other checks may run on the same computer.
    with socket.socket() as probe:
        probe.bind(("", 0))
        return str(probe.getsockname()[1])


PORT = free_port()


def mc(*words):
    return subprocess.run(["mcweb", *map(str, words)], capture_output=True, text=True, stdin=subprocess.DEVNULL)


def shot(name):
    # The first picture can show the frame before: the second one replaces it.
    time.sleep(.5)
    for _ in range(2):
        mc("shot", SHOTS / f"{V}-{L}-{name}.png")


def click(at):
    mc("click", *at)
    time.sleep(.5)


def key(code):
    mc("key", code)
    time.sleep(.5)


def say(text):
    key("KeyT")
    mc("type", text)
    time.sleep(.2)
    key("Enter")


def until(check, limit=6):
    end = time.time() + limit
    while time.time() < end:
        if check():
            return True
        time.sleep(.1)
    return False


def played_by_others():
    """Folders of the game some running process works in: another test may play the same version."""
    used = set()
    for cwd in Path("/proc").glob("[0-9]*/cwd"):
        try:
            used.add(cwd.resolve())
        except OSError:
            pass
    return used


def own_folder(log):
    """Folder of the game this test started: mcweb writes there the slot it gave, which also names the log."""
    slot = log.parent.name.removeprefix("slot")
    return next(m.parent for m in INSTANCES.glob(f"{V}-{L}*/.mcweb-slot") if m.read_text() == slot)


def play(*options):
    """Starts the game and returns its log and its config folder."""
    said = SHOTS / f"{V}-{L}-play.txt"
    for _ in range(2):
        mc("stop")
        # With a fixed MCWEB_SLOT, the page of the game just stopped still holds the port for a moment.
        time.sleep(5)
        for folder in set(INSTANCES.glob(f"{V}-{L}*")) - played_by_others():
            for mod in ("oascore_demo", "oascore"):
                shutil.rmtree(folder / "config/oas" / mod, ignore_errors=True)
        # A file, not a pipe: the game keeps the pipe open and reading it would never end.
        with said.open("w") as f:
            subprocess.run(["mcweb", "play", V, L, str(JAR), "--lock", "--cores", "2", "--wait", "200", *options], stdout=f, stderr=f, stdin=subprocess.DEVNULL, timeout=500)
        if "in the world" in said.read_text():
            break
    else:
        sys.exit(f"{V} {L} START FAIL {said.read_text()[-400:]}")
    time.sleep(1.5)
    log = Path(json.loads(re.search(r"\{.*\}", mc("status").stdout)[0])["log"])
    return log, own_folder(log) / "config/oas/oascore_demo"


def values(file):
    return {k: v for group in json.loads(file.read_text()).values() for k, v in group.items()}


def open_screen(done):
    """The first key after a world opens can be lost: tries again until a click on the first switch does its effect."""
    for _ in range(4):
        say("/oas oascore_demo")
        time.sleep(.8)
        click(TOGGLE)
        if until(done, 3):
            return True
        key("Escape")
    return False


def hint_said(log):
    return len(re.findall(r"(?m)\[CHAT\].* /oas, ", log.read_text(errors="replace")))


def follow_hint(log, config):
    """The message of the first world: said once, and a click on it opens the settings."""
    told = config.parent / "oascore/oascore-client.json"
    res["hint said once"] = until(lambda: hint_said(log) == 1, 15) and until(lambda: values(told)["settingsHint"] is False)
    key("KeyT")
    shot("hint")
    clicked = mc("click", "--on", "clique ici")
    time.sleep(.8)
    shot("from-hint")
    res["hint opens the settings"] = clicked.returncode == 0 and mc("click", "--on", "Terminé").returncode == 0
    time.sleep(.5)


def complaints(log):
    # The address of the update notice answers once the site is online: a test of its own (see suite.md).
    return [l[:240] for l in log.read_text(errors="replace").splitlines()
            if re.search(r"(?i)oascore|oas[./]dreyka", l) and "Assets URL" not in l and "Failed to process update information" not in l and re.search(r"ERROR|FATAL|Exception|WARN|^\s+at ", l)]


def single():
    log, config = play("--new", "--world", "flat")
    rules, client, local = (config / f"oascore_demo{end}.json" for end in ("", "-client", "-local"))
    res["three files"] = until(lambda: rules.exists() and client.exists() and local.exists(), 10)
    follow_hint(log, config)
    key("Escape")
    shot("pause")
    click((410, 352))
    shot("from-pause")
    key("Escape")
    key("Escape")
    res["command and switch"] = open_screen(lambda: values(rules)["enabled"] is False)
    res["switch read by the mod"] = until(lambda: "demo enabled = false" in log.read_text(errors="replace"))
    click(SLIDER_END)
    res["slider"] = until(lambda: values(rules)["sleepDistance"] > 200)
    shot("general")
    click(CHOICE)
    shot("choice")
    click((930, 424))
    res["choice"] = until(lambda: values(rules)["sendMode"] == "one_by_one")
    click(LIMITS)
    click((1145, 259))
    for _ in range(8):
        mc("key", "Backspace")
    mc("type", "Zzz")
    key("Enter")
    res["text"] = until(lambda: "Zzz" in values(rules)["nameTag"])
    click((1017, 307))
    shot("list")
    key("Escape")
    click(WAYS)
    shot("ways")
    click(FIRST_WAY)
    res["way blocked for everything"] = until(lambda: values(rules)["mobWays"] == {"everything": ["natural"]})
    res["way read by the mod"] = until(lambda: "demo mobWays = {everything=[NATURAL]}" in log.read_text(errors="replace"))
    shot("ways-blocked")
    click(DISPLAY)
    click(TOGGLE)
    res["display switch"] = until(lambda: values(client)["showParticles"] is False)
    shot("display")
    click(MACHINE)
    click((1145, 540))
    res["machine slider"] = until(lambda: values(local)["workerThreads"] > 10)
    shot("machine")
    click((640, 57))
    mc("type", "son")
    time.sleep(.4)
    shot("search")
    click(DONE)
    time.sleep(.4)
    rules.write_text(rules.read_text().replace('"enabled": false', '"enabled": true'))
    res["hand edit in game"] = until(lambda: "demo enabled = true" in log.read_text(errors="replace"), 15)
    say("/oas nothing_here")
    shot("unknown")
    res["hint not repeated"] = hint_said(log) == 1
    res["no complaint"] = complaints(log) or True


def join(server):
    text = lambda file: file.read_text(errors="replace")
    console = SERVER / "out.txt"
    if "SERVER UP" not in server.stdout.readline():
        sys.exit(f"{V} {L} SERVER FAIL")
    log, config = play("--join", f"localhost:{PORT}")
    rules = SERVER / "config/oas/oascore_demo/oascore_demo.json"
    own = config / "oascore_demo.json"
    res["rules of the server"] = until(lambda: "demo sleepDistance = 256" in text(log))
    res["own file untouched"] = values(own)["sleepDistance"] == 48
    res["hint said on a server"] = until(lambda: hint_said(log) == 1, 15)
    say("/oas oascore_demo")
    time.sleep(1)
    click(TOGGLE)
    shot("not-op")
    key("Escape")
    key("Escape")
    key("Escape")
    res["refused without rights"] = values(rules)["enabled"] is False
    with (SERVER / "commands").open("a") as f:
        f.write("op Testeur\n")
    until(lambda: re.search("(?i)made testeur a server operator", text(console)))
    time.sleep(.5)
    res["operator changes a rule"] = open_screen(lambda: values(rules)["enabled"] is True)
    res["heard by the server"] = until(lambda: "demo enabled = true" in text(console))
    res["sent back to the client"] = until(lambda: "demo enabled = true" in text(log))
    shot("op")
    key("Escape")
    rules.write_text(rules.read_text().replace('"sleepDistance": 256', '"sleepDistance": 33'))
    res["hand edit sent to the client"] = until(lambda: "demo sleepDistance = 33" in text(log), 15)
    res["own file still untouched"] = values(own)["sleepDistance"] == 48 and values(own)["enabled"] is True
    # The server tells operators about the files it repaired: normal here. A packet refused is not.
    res["no complaint, joined"] = complaints(log) or True
    # On a busy start netty's missing macOS part is logged as a failed log line: the cause is on the next line.
    lines = re.sub(r"[^\n]*An exception occurred processing Appender[^\n]*\n(?=[^\n]*netty\.channel\.kqueue)", "", text(console))
    bad = [l[:240] for l in lines.splitlines() if re.search(r"(?i)lost connection|disconnect|Exception", l) and "kqueue" not in l and "Only supported" not in l and "SystemInfoProvider" not in l]
    res["no complaint, server"] = bad or True


# The server starts while the first game is being tested.
server = None
if "--single" not in sys.argv:
    server = subprocess.Popen([sys.executable, "-I", str(HERE / "server.py"), V, L, "--stay", "--port", PORT], stdout=subprocess.PIPE, text=True)
try:
    if "--join" not in sys.argv:
        single()
    if server:
        join(server)
finally:
    if server and server.poll() is None:
        (SERVER / "stop").write_text("")
        server.wait(90)
if "--keep" not in sys.argv:
    mc("stop")
good = sum(v is True for v in res.values())
print(V, L, "PASS" if good == len(res) else "CHECK", good, "/", len(res), {k: v for k, v in res.items() if v is not True}, flush=True)
