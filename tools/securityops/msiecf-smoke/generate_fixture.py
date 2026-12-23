#!/usr/bin/env python3
"""Generate invented IE cache files; never read or overwrite evidence."""
import hashlib
import pathlib
import struct
import sys


def cache(with_url):
    blocks = 34 if with_url else 32
    data = bytearray(0x4000 + blocks * 128)
    data[:28] = b"Client UrlCache MMF Ver 5.2\0"
    struct.pack_into("<IIII", data, 28, len(data), 0x4000, blocks, blocks)
    for i in range(blocks):
        data[0x250 + i // 8] |= 1 << (i % 8)
    data[0x4000:0x4004] = b"HASH"
    struct.pack_into("<III", data, 0x4004, 32, 0, 0)
    if with_url:
        struct.pack_into("<II", data, 0x4010, 0x10, 0x5000)
        r = 0x5000
        data[r:r+4] = b"URL "
        struct.pack_into("<I", data, r+4, 2)
        struct.pack_into("<I", data, r+48, 96)
        struct.pack_into("<I", data, r+52, 104)
        data[r+56] = 0xff
        data[r+58:r+60] = b"\x10\x10"
        struct.pack_into("<I", data, r+64, 1)
        struct.pack_into("<I", data, r+84, 1)
        location = b"http://synthetic.invalid/iped-cache-marker\0"
        data[r+104:r+104+len(location)] = location
    return bytes(data)


def main():
    dest = pathlib.Path(sys.argv[1])
    dest.mkdir(parents=True, exist_ok=True)
    for name, payload in [
        ("synthetic-empty.dat", cache(False)),
        ("synthetic-url.dat", cache(True)),
        ("synthetic-truncated.dat", cache(True)[:71]),
    ]:
        with (dest / name).open("xb") as output:
            output.write(payload)
        print(hashlib.sha256(payload).hexdigest(), name)


if __name__ == "__main__":
    main()
