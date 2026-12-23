#!/usr/bin/env python3
"""Generate small, entirely synthetic, literal-only SuperFetch databases."""
import hashlib
import pathlib
import struct
import sys


def encode(signature, inner):
    header = bytearray(60)
    size = 100 if inner == 14 else 60
    struct.pack_into("<I", header, 12, size)
    struct.pack_into("<I", header, 52, 1)
    entry = bytearray(size)
    if inner == 14:
        entry[44:59] = b"SYNTH-TEST.EXE\0"
    payload = struct.pack("<III", inner, 72 + size, 72) + header + entry
    length = struct.pack("<I", len(payload))
    if signature == b"MEMO":
        # LZNT1 compressed chunk with eight literal tokens per flag byte.
        tokens = b"".join(b"\0" + payload[i:i+8]
                          for i in range(0, len(payload), 8))
        return signature + length + struct.pack("<H", 0xb000 | (len(tokens)-1)) + tokens
    # XPRESS Huffman: all 256 literals have an eight-bit code, no matches.
    # Words are stored little endian; the decoder consumes high bits first.
    bits = payload + b"\0" * ((len(payload) % 2) + 4)
    stream = b"\x88" * 128 + b"\0" * 128 + b"".join(
        bits[i:i+2][::-1] for i in range(0, len(bits), 2))
    extra = b"\0" * 4 if inner == 3 else b""
    block_size = struct.pack("<I", len(stream)) if signature != b"MAM\x84" else b""
    return signature + length + extra + block_size + stream


def main():
    dest = pathlib.Path(sys.argv[1])
    dest.mkdir(parents=True, exist_ok=True)
    for name, sig, inner in [
        ("AgMemo", b"MEMO", 14), ("AgMem0", b"MEM0", 14),
        ("AgMemB0", b"MEM\xb0", 3), ("AgMam", b"MAM\x84", 3),
    ]:
        blob = encode(sig, inner)
        for suffix, content in [(".db", blob), ("-truncated.db", blob[:14])]:
            filename = name + suffix
            with (dest / filename).open("xb") as output:
                output.write(content)
            print(hashlib.sha256(content).hexdigest(), filename)


if __name__ == "__main__":
    main()
