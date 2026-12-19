"""Reject generated village starts in saved chunks of the two regional courts."""
import io
import re
import zlib

from smp_verify_shire import BASE, nb


def check_villages(directory, islands):
    if directory.parent.resolve() != BASE.resolve() or not re.fullmatch(r"mqdk-client-[a-z0-9_]{8}", directory.name):
        raise ValueError("Expected a disposable island run")
    game = directory / "leve"
    log = (game / "logs/latest.log").read_text("utf8", errors="replace")
    report = []
    failures = []
    for key in ("ilha_real_larimar", "ilha_real_heliotropio"):
        if key not in islands:
            continue
        match = re.search(rf"SMP island {key} x=(-?\d+) z=(-?\d+) radius=(\d+)", log)
        if not match:
            raise ValueError(f"Missing position for {key}")
        x, z, radius = map(int, match.groups())
        # Regression q33fxrfs. A partial survey can miss one of the two starts.
        control = {(-15, -506), (15, -541)} if (
            key == "ilha_real_larimar" and (x, z, radius) == (45, -8912, 1051)) else set()
        chunks = 0
        for path in (game / "saves/qa-smp-naval/region").glob("r.*.mca"):
            rx, rz = map(int, path.name.split(".")[1:3])
            if abs(rx * 512 + 256 - x) > radius + 436 or abs(rz * 512 + 256 - z) > radius + 436:
                continue
            with path.open("rb") as region:
                table = region.read(4096)
                for index in range(1024):
                    cx = rx * 32 + index % 32
                    cz = rz * 32 + index // 32
                    if max(abs(cx * 16 + 8 - x), abs(cz * 16 + 8 - z)) > radius + 180:
                        continue
                    offset = int.from_bytes(table[index*4:index*4+3], "big")
                    if not offset:
                        continue
                    region.seek(offset * 4096)
                    size = int.from_bytes(region.read(4), "big")
                    if region.read(1) != b"\x02":
                        raise ValueError(f"Unexpected chunk codec at {cx},{cz}")
                    raw = zlib.decompress(region.read(size - 1))
                    chunks += 1
                    probe = (cx, cz) in control
                    if not probe and b"village" not in raw:
                        continue
                    saved = nb.File.parse(io.BytesIO(raw))
                    if probe:
                        status = str(saved.get("Status", "unknown"))
                        report.append(f"{key} q33fxrfs control {cx} {cz} {status}")
                        if status not in ("unknown", "minecraft:empty", "empty"):
                            control.remove((cx, cz))
                    starts = saved["structures"]["starts"]
                    for name, start in starts.items():
                        if "village" in name and start.get("id") != "INVALID":
                            failures.append(f"{key} {name} {cx} {cz}")
        report.append(f"{key} saved chunks inspected {chunks}")
        for cx, cz in sorted(control):
            failures.append(f"{key} missing q33fxrfs control {cx} {cz}")
        if not chunks:
            failures.append(f"{key} no saved terrain")
    (directory / "evidence/royal-villages.txt").write_text("\n".join(report + failures) + "\n", "utf8")
    if failures:
        raise ValueError(f"Regional court verification failed: {failures}")
