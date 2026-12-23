#!/usr/bin/env python3
"""Tiny synthetic DBX header rejection fixtures; no real mail data."""
import hashlib
from pathlib import Path
import sys
MAGIC = bytes.fromhex("cfad12fec5fd746f66e3d1119a4e00c04fa309d4")
out = Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
for name, data in [("magic-only.dbx", MAGIC+b"\0"*8), ("header-no-info.dbx", MAGIC+b"\0"*(0x24bc-len(MAGIC))), ("message-info-truncated.dbx", MAGIC+b"\0"*(0x24bc-len(MAGIC))+b"\x01\0\0\0"), ("wrong-magic.dbx", b"\0"*0x2500)]:
    with (out/name).open("xb") as f: f.write(data)
    print(hashlib.sha256(data).hexdigest(),name)
