#!/usr/bin/env python3
"""Invent bounded, synthetic indexed-object headers."""
import pathlib
import struct
import sys

dest = pathlib.Path(sys.argv[1])
dest.mkdir()
def write(name, count, length):
    data = bytearray(12 + count * 4)
    struct.pack_into("<IIHBB", data, 0, 0, len(data), len(data), count, 0)
    with (dest / name).open("xb") as out:
        out.write(data[:length])
write("valid", 1, 16)
write("short-header", 0, 11)
write("short-table", 1, 15)
write("unsigned", 128, 524)
