"""Generate only synthetic metadata snippets in a new directory."""
import sys
from pathlib import Path

root = Path(sys.argv[1])
root.mkdir()
samples = {
    "terminated": b"ABC\x00",
    "cp1252": b"\x80\x00",
    "empty": b"\x00",
    "unterminated": b"AB",
    "over-limit": b"X" * (1024 * 1024) + b"\x00",
}
for name, value in samples.items():
    (root / name).write_bytes(value)
