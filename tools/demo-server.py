#!/usr/bin/env python3
"""A tiny fake TradeWars 2002 server for trying J-TWAT without a real game.

It is not a game: on connect it replays a short flight through a dozen
sectors (so J-TWAT's database, map and analyses have something to show),
then answers the few commands J-TWAT sends by itself (`/` quick stats,
`I` player info) plus `D` to redisplay the sector. Other keys are ignored.

    python3 tools/demo-server.py [port]      # default port 2002

then in J-TWAT use File > Connect to localhost on that port.
"""
import socket
import sys

E = "\x1b["
G, BG, Y, C, M, W, B, R = (E + c for c in
                            ("0;32m", "1;32m", "1;33m", "1;36m", "1;35m", "1;37m", "1;34m", "1;31m"))
RESET = E + "0m"

# sector: (area, port or None, fighters or None, warps)
UNIVERSE = {
    2142: ("uncharted space", ("Corvus Exchange", 2, "BSB"), None, [3328, 4987, 1255]),
    3328: ("uncharted space", ("Halcyon Depot", 3, "SBB"), None, [2142, 4987, 618, 9031]),
    4987: ("uncharted space", ("Tarsis Mart", 4, "SSB"), (250, "yours", "Defensive"), [2142, 3328, 777]),
    1255: ("The Northern Reach", None, None, [2142, 618, 5502]),
    618: ("The Northern Reach", ("Ilmari Station", 1, "BBS"), None, [3328, 1255, 8820]),
    777: ("uncharted space", None, None, [4987, 9031, 4410]),
    9031: ("uncharted space", ("Peregrine Post", 6, "BSS"), None, [3328, 777, 6144]),
    5502: ("The Northern Reach", ("Old Kessel Yard", 2, "BSB"), None, [1255, 8820]),
    8820: ("The Northern Reach", None, (1000, "Rylos Corp", "Toll"), [618, 5502, 6144]),
    6144: ("uncharted space", ("Vantage Hub", 3, "SBB"), None, [9031, 8820, 4410]),
    4410: ("uncharted space", None, None, [777, 6144, 3093]),
}
FLIGHT = [618, 1255, 5502, 8820, 6144, 9031, 777, 4410, 4987, 3328, 2142]
HOME = FLIGHT[-1]

PROMPT = (f"{M}Command [{Y}TL={W}00:00:00{M}]{Y}:{M}[{Y}{HOME}{M}] ({Y}?=Help{M})? : ")


def sector(num: int) -> str:
    area, port, figs, warps = UNIVERSE[num]
    lines = [f"\r\n{BG}Sector  {Y}: {C}{num} {G}in {B}{area}.{RESET}"]
    if port:
        name, cls, kind = port
        lines.append(f"{M}Ports   {Y}: {C}{name}{Y}, {G}Class {C}{cls} {G}({BG}{kind}{G}){RESET}")
    if figs:
        n, owner, mode = figs
        lines.append(f"{M}Fighters{Y}: {C}{n:,} {G}({Y}{owner}{G}) {G}[{C}{mode}{G}]{RESET}")
    warps_txt = f" {G}- ".join(f"{C}{w}" for w in warps)
    lines.append(f"{BG}Warps to Sector(s) {Y}:  {warps_txt}{RESET}\r\n")
    return "\r\n".join(lines)


def quick_stats() -> str:
    bar = f"{G}|{W}"
    return (f"\r\n{W} Sect {HOME}{bar}Turns 412{bar}Creds 184,250{bar}Figs 1,500{bar}"
            f"Shlds 400{bar}Hlds 75{bar}Ore 20{bar}Org 10\r\n"
            f"{W} Equ 0{bar}Col 0{bar}Phot 0{bar}Armd 0{bar}Lmpt 0{bar}GTorp 0{bar}TWarp No{bar}"
            f"Clks 0{bar}Beacns 2{bar}AtmDt 0\r\n"
            f"{W} Crbo 0{bar}EPrb 5{bar}MDis 0{bar}PsPrb No{bar}PlScn No{bar}LRS Dens{bar}"
            f"Aln 214{bar}Exp 3,180{bar}Ship 1 MerCru{RESET}\r\n")


def info() -> str:
    rows = [
        ("Trader Name", "Lieutenant Mara Quill"),
        ("Rank and Exp", "3,180 points, Alignment=214 Good"),
        ("Ship Name", "Wandering Ledger"),
        ("Ship Info", "Merchant Cruiser Ported=41 Kills=0"),
        ("Turns to Warp", "3"),
        ("Current Sector", str(HOME)),
        ("Turns left", "412"),
        ("Total Holds", "75 - Fuel Ore=20 Organics=10 Empty=45"),
        ("Fighters", "1,500"),
        ("Shield points", "400"),
        ("Credits", "184,250"),
    ]
    return "\r\n" + "".join(f"{M}{k:<15}{Y}: {C}{v}{RESET}\r\n" for k, v in rows)


def banner() -> str:
    out = [f"{R}==-- Trade Wars 2002 --=={RESET}  {Y}(J-TWAT demo server, not a real game){RESET}\r\n"]
    for num in FLIGHT:
        out.append(f"\r\n{M}<{W}Move{M}>{RESET}  {G}Warping to Sector {C}{num}{RESET}\r\n")
        out.append(sector(num))
    out.append("\r\n" + PROMPT)
    return "".join(out)


IAC, SB, SE = 255, 250, 240


def serve(conn: socket.socket) -> None:
    def send(text: str) -> None:
        conn.sendall(text.encode("latin-1"))

    send(banner())
    skip = 0          # bytes left in an IAC WILL/WONT/DO/DONT <option>
    in_sb = False     # inside IAC SB ... IAC SE
    after_iac = False
    while True:
        data = conn.recv(1024)
        if not data:
            return
        for b in data:
            if skip:
                skip -= 1
                continue
            if after_iac:
                after_iac = False
                if b == SB:
                    in_sb = True
                elif b == SE:
                    in_sb = False
                elif b in (251, 252, 253, 254):  # WILL, WONT, DO, DONT
                    skip = 1
                if b != IAC:  # IAC IAC is a literal 255, never a command key
                    continue
            elif b == IAC:
                after_iac = True
                continue
            if in_sb:
                continue
            ch = chr(b).upper()
            if ch == "/":
                send(quick_stats() + PROMPT)
            elif ch == "I":
                send(info() + PROMPT)
            elif ch == "D":
                send(sector(HOME) + "\r\n" + PROMPT)
            # anything else (including keys J-TWAT sends by itself) is ignored


def main() -> None:
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 2002
    srv = socket.socket()
    srv.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    srv.bind(("127.0.0.1", port))
    srv.listen(1)
    print(f"Demo server on localhost:{port}")
    while True:
        conn, _ = srv.accept()
        try:
            serve(conn)
        except OSError:
            pass
        finally:
            conn.close()


if __name__ == "__main__":
    main()
