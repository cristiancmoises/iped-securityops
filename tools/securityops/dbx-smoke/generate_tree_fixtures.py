#!/usr/bin/env python3
"""Small invented DBX tree fixtures based on the existing synthetic mailbox."""
from pathlib import Path
import struct, sys
source=Path(sys.argv[1]).read_bytes()
dest=Path(sys.argv[2]); dest.mkdir(exist_ok=True)
def write(name,data):
    with (dest/name).open("xb") as f: f.write(data)
write("positive.dbx",source)
x=bytearray(source)
x[0x35e0+17]=1
write("truncated-node.dbx",x)
x=bytearray(source)
struct.pack_into("<I",x,196,2)
struct.pack_into("<I",x,0x3000+8,0x3100)
struct.pack_into("<I",x,0x3100,0x3100)
x[0x3100+17]=1
struct.pack_into("<I",x,0x3100+24,0x3280)
x[0x3280:0x32c0]=x[0x3200:0x3240]
struct.pack_into("<I",x,0x3280,0x3280)
write("two-nodes.dbx",x)

y=bytearray(x)
# A malformed tree shares the same child in two slots.
struct.pack_into("<I",y,0x3000+28,0x3100)
write("duplicate-node.dbx",y)
y=bytearray(source)
struct.pack_into("<I",y,0x3000+8,len(y))
write("invalid-child.dbx",y)
