"""Made-up players on the dedicated 1.21.1 server of each loader: forged.py [fabric|neoforge|forge]...

No game is started. A player written here sends the packets of OasCore by hand, to see who the server listens to, and what
it does with a player who never announced the channels of OasCore. The demo mod asks for operator level 3 here.
Run `./gradlew :<loader>-1.21.1:demoJar` first. It shares the server folders of server.py: never run both at once."""
import hashlib, json, os, re, socket, struct, subprocess, sys, threading, time, uuid, zlib
from pathlib import Path

HERE = Path(__file__).resolve().parent
SERVERS = Path(os.environ.get("OASCORE_SERVERS", "/tmp/oascore-servers"))
PORT = 25690
MOD = "oascore_demo"
KINDS = ("rule_values", "rules_schema", "edit_result", "open_screen", "edit_rule")
SYSTEM_CHAT = 0x6C


def varint(n):
    out = b""
    while n > 127:
        out += bytes([n & 127 | 128])
        n >>= 7
    return out + bytes([n])


def text(t):
    t = t.encode()
    return varint(len(t)) + t


class Reader:
    def __init__(self, data):
        self.data, self.at = data, 0

    def varint(self):
        n = shift = 0
        while True:
            c = self.data[self.at]
            self.at += 1
            n |= (c & 127) << shift
            shift += 7
            if c < 128:
                return n

    def text(self):
        n = self.varint()
        self.at += n
        return self.data[self.at - n:self.at].decode()

    def rest(self):
        return self.data[self.at:]


class Player:
    """A player of 1.21.1 (protocol 767) made of bare packets. A silent one announces no channel."""

    def __init__(self, name, forge, silent=False):
        self.forge, self.silent = forge, silent
        self.socket = socket.create_connection(("127.0.0.1", PORT), timeout=60)
        self.lock, self.ready = threading.Lock(), threading.Event()
        self.packed, self.state, self.alive = False, "login", True
        self.got, self.chat = [], []
        self.send(0, varint(767) + text("127.0.0.1") + struct.pack(">H", PORT) + varint(2))
        self.send(0, text(name) + bytes(16))
        threading.Thread(target=self.listen, daemon=True).start()
        if not self.ready.wait(60):
            raise RuntimeError(f"{name} could not join: {self.state}")
        time.sleep(2)

    def send(self, kind, data=b""):
        body = varint(kind) + data
        if self.packed:
            body = varint(len(body)) + zlib.compress(body) if len(body) >= 256 else b"\0" + body
        with self.lock:
            self.socket.sendall(varint(len(body)) + body)

    def payload(self, name, data):
        self.send(0x12 if self.state == "play" else 2, text(name) + data)

    def announce(self):
        if not self.silent:
            names = ["oascore:main"] if self.forge else [f"oascore:{kind}_v1" for kind in KINDS[:3]]
            self.payload("minecraft:register", "\0".join(names).encode())

    def oas(self, kind, data=b""):
        if self.forge:
            self.payload("oascore:main", varint(KINDS.index(kind)) + data)
        else:
            self.payload(f"oascore:{kind}_v1", data)

    def listen(self):
        stream = self.socket.makefile("rb")

        def size():
            n = shift = 0
            while True:
                c = stream.read(1)[0]
                n |= (c & 127) << shift
                shift += 7
                if c < 128:
                    return n
        try:
            while True:
                packet = Reader(stream.read(size()))
                if self.packed and packet.varint():
                    packet = Reader(zlib.decompress(packet.rest()))
                self.on(packet.varint(), packet)
        except (OSError, IndexError, zlib.error):
            self.alive = False

    def on(self, kind, packet):
        rest = packet.rest()
        if self.state == "login":
            if kind == 3:
                self.packed = True
            elif kind == 4:
                self.send(2, varint(packet.varint()) + b"\0")
            elif kind == 2:
                self.send(3)
                self.state = "configuration"
                self.send(0, text("en_us") + b"\2\0\1\0\1\0\1")
                self.announce()
        elif self.state == "configuration":
            if kind in (4, 5):
                self.send(kind, rest)
            elif kind == 14:
                self.send(7, b"\0")
            elif kind == 3:
                self.send(3)
                self.state = "play"
                self.announce()
                self.ready.set()
        elif kind == 0x26:
            self.send(0x18, rest)
        elif kind == 0x35:
            self.send(0x27, rest)
        elif kind == 0x40:
            self.send(0, varint(Reader(rest[33:]).varint()))
        elif kind == SYSTEM_CHAT:
            self.chat.append(rest)
        elif kind == 0x19:
            name = packet.text()
            if name.startswith("oascore:"):
                kind = KINDS[packet.varint()] if self.forge else name[8:-3]
                self.got.append((kind, packet.rest()))

    def answer(self, kind, wanted, data=b""):
        """The first packet of the wanted kind that comes back, or None."""
        before = len(self.got)
        self.oas(kind, data)
        end = time.time() + 5
        while time.time() < end:
            for name, body in self.got[before:]:
                if name == wanted:
                    return body
            time.sleep(.05)
        return None

    def edit(self, key, value):
        body = self.answer("edit_rule", "edit_result", text(MOD) + text(key) + text(value))
        if body is None:
            return "silence"
        packet = Reader(body)
        return [packet.text() for _ in range(4)][3] or "ACCEPTED"

    def told_of_faults(self):
        return any(b"load_problems" in line for line in self.chat)

    def close(self):
        self.socket.close()


def offline_id(name):
    return str(uuid.UUID(bytes=hashlib.md5(f"OfflinePlayer:{name}".encode()).digest(), version=3))


def check(loader):
    folder = SERVERS / f"1.21.1-{loader}"
    ops = [{"uuid": offline_id(name), "name": name, "level": level, "bypassesPlayerLimit": False}
           for name, level in (("Two", 2), ("Three", 3), ("Mute", 3))]
    server = subprocess.Popen([sys.executable, "-I", HERE / "server.py", "1.21.1", loader, "--port", str(PORT), "--stay"],
        env=os.environ | {"OASCORE_JAVA": "-Doascore.demo.rulesLevel=3", "OASCORE_OPS": json.dumps(ops)}, stdout=subprocess.PIPE, text=True)
    res = {}
    try:
        up = server.stdout.readline()
        if "SERVER UP" not in up:
            return {"start": up or "no answer"}
        rules, log = folder / f"config/oas/{MOD}/{MOD}.json", folder / "out.txt"
        forge = loader == "forge"
        rules.write_text(re.sub(r'"maxSleepers": \d+', '"maxSleepers": 9000', rules.read_text()))
        time.sleep(4)
        start = len(log.read_text(errors="replace"))
        players = {name: Player(name, forge) for name in ("Nobody", "Two", "Three")}
        before = rules.read_text()
        for name in ("Nobody", "Two"):
            player = players[name]
            res[f"{name}: edit refused"] = player.edit("maxSleepers", "7") == "NOT_ALLOWED" and rules.read_text() == before
            res[f"{name}: empty screen"] = player.answer("open_screen", "rules_schema") == b"\0\0"
            res[f"{name}: not told of the faults"] = not player.told_of_faults()
        three = players["Three"]
        res["Three: edit accepted"] = three.edit("maxSleepers", "7") == "ACCEPTED" and '"maxSleepers": 7' in rules.read_text()
        schema = three.answer("open_screen", "rules_schema") or b""
        res["Three: full screen"] = schema[:2] == b"\1\1" and b"maxSleepers" in schema
        res["Three: told of the faults"] = three.told_of_faults()
        mute = Player("Mute", forge, silent=True)
        for _ in range(100):
            mute.oas("edit_rule", text(MOD) + text("maxSleepers") + text("nope"))
            mute.oas("open_screen")
            time.sleep(.03)
        time.sleep(2)
        res["Mute: nothing sent back"] = not mute.got or f"{len(mute.got)} packets"
        res["Mute: still connected"] = mute.alive
        for player in (*players.values(), mute):
            player.close()
        time.sleep(1)
        said = log.read_text(errors="replace")[start:]
        bad = [line[:200] for line in said.splitlines() if re.search(r"/ERROR|Exception", line)]
        res["log clean"] = not bad or f"{len(bad)} errors, {len(said)} characters: {bad[0]}"
    finally:
        if server.poll() is None:
            (folder / "stop").touch()
            server.wait(90)
    return res


failed = False
for loader in sys.argv[1:] or ("fabric", "neoforge", "forge"):
    res = check(loader)
    good = sum(value is True for value in res.values())
    failed |= good != len(res)
    print("1.21.1", loader, "PASS" if good == len(res) else "CHECK", good, "/", len(res),
          {key: value for key, value in res.items() if value is not True}, flush=True)
sys.exit(failed)
