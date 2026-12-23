"""Create tiny synthetic message segment structures in a new directory."""
from pathlib import Path
import struct
import sys

root = Path(sys.argv[1])
root.mkdir()

def write(name, parts):
    data = bytearray(96)
    for offset, payload, next_offset in parts:
        struct.pack_into("<iiii", data, offset, offset, 16 + len(payload),
                         len(payload), next_offset)
        data[offset + 16:offset + 16 + len(payload)] = payload
    (root / name).write_bytes(data)

write("single", [(8, b"hello", 0)])
write("chain", [(8, b"hello", 40), (40, b" world", 0)])
write("short-next", [(8, b"hello", 92)])
write("cycle", [(8, b"hello", 40), (40, b" world", 8)])
write("invalid-length", [(8, b"", 0)])
