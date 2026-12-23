#!/usr/bin/env python3
"""Create three invented AGDB inputs; refuse to overwrite existing files."""
import hashlib
import pathlib
import struct
import sys

def database(with_source):
    header = bytearray(60)
    struct.pack_into("<I", header, 12, 100)  # source information entry size
    struct.pack_into("<I", header, 52, int(with_source))
    entry = bytearray(100) if with_source else bytearray()
    if with_source:
        struct.pack_into("<I", entry, 4, 0x12345678)
        name = b"SYNTH-TEST.EXE\0"
        entry[24:24 + len(name)] = name
    return struct.pack("<III", 0xF, 72 + len(entry), 72) + header + entry

def main():
    dest = pathlib.Path(sys.argv[1])
    dest.mkdir(parents=True, exist_ok=True)
    data = {
        "synthetic-empty.db": database(False),
        "synthetic-source.db": database(True),
        "synthetic-truncated.db": database(True)[:-3],
    }
    for filename, content in data.items():
        with (dest / filename).open("xb") as output:
            output.write(content)
        print(hashlib.sha256(content).hexdigest(), filename)

if __name__ == "__main__":
    main()
