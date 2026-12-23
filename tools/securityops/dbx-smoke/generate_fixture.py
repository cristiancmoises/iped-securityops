#!/usr/bin/env python3
"""Invent minimal Outlook Express DBX containers (not real evidence)."""
import hashlib
import pathlib
import struct
import sys

MESSAGE = (b"From: synthetic-sender@example.invalid\r\nTo: synthetic-recipient@example.invalid\r\n"
           b"Subject: DBX synthetic subject\r\nMIME-Version: 1.0\r\nContent-Type: text/plain; charset=UTF-8\r\n"
           b"\r\nDBX_SYNTHETIC_MARKER_2026 is an invented message.\r\n")


def fixture(positive):
    data = bytearray(0x3600)
    data[:20] = bytes.fromhex("cfad12fec5fd746f66e3d1119a4e00c04fa309d4")
    struct.pack_into("<I", data, 0x24bc, 1)
    if positive:
        t, i, m = 0x3000, 0x3200, 0x3400
        struct.pack_into("<I", data, 196, 1)
        struct.pack_into("<I", data, 228, t)
        struct.pack_into("<I", data, t, t)
        data[t+17] = 1
        struct.pack_into("<I", data, t+24, i)
        struct.pack_into("<IIHBB", data, i, i, 64, 64, 2, 0)
        data[i+12] = 0x84
        data[i+13:i+16] = m.to_bytes(3, "little")
        data[i+16] = 8
        title = b"DBX synthetic subject\0"
        data[i+20:i+20+len(title)] = title
        struct.pack_into("<IIII", data, m, m, len(MESSAGE)+16, len(MESSAGE), 0)
        data[m+16:m+16+len(MESSAGE)] = MESSAGE
    return bytes(data)


def main():
    dest = pathlib.Path(sys.argv[1])
    dest.mkdir(parents=True, exist_ok=True)
    for name, data in [("positive.dbx", fixture(True)), ("empty.dbx", fixture(False))]:
        with (dest / name).open("xb") as output:
            output.write(data)
        print(hashlib.sha256(data).hexdigest(), name)


if __name__ == "__main__":
    main()
