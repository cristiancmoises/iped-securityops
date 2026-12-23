#!/usr/bin/env python3
"""Synthetic offline OpenJPEG / Poppler interoperability test."""
import argparse
import hashlib
import pathlib
import re
import subprocess
import tempfile

parser = argparse.ArgumentParser()
parser.add_argument("--openjpeg-bin", required=True, type=pathlib.Path)
parser.add_argument("--poppler-bin", required=True, type=pathlib.Path)
args = parser.parse_args()
work = pathlib.Path(tempfile.mkdtemp(prefix="iped-jpx-smoke."))
print("Test output retained at", work, flush=True)
width, height = 160, 120
pixels = bytes(component for y in range(height) for x in range(width)
               for component in (255 if x < 80 else 0,
                                 255 if y < 60 else 0,
                                 255 if x >= 80 else 0))
source = work / "pattern.ppm"
source.write_bytes(f"P6\n{width} {height}\n255\n".encode() + pixels)
jp2 = work / "pattern.jp2"
raw = work / "pattern.j2k"
doc = work / "pattern.pdf"
def run(binary, *params):
    subprocess.run([str(binary), *map(str, params)], stdin=subprocess.DEVNULL,
                   check=True, timeout=30, cwd=work)
def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()
def read_ppm(path):
    data = path.read_bytes()
    m = re.match(rb"P6\s+(?:#[^\n]*\n\s*)*(\d+)\s+(?:#[^\n]*\n\s*)*(\d+)\s+255\s", data)
    assert m, ("not P6 PPM", path)
    w, h = map(int, m.groups())
    body = data[m.end():]
    assert len(body) == w * h * 3, ("invalid raster length", path)
    return w, h, body

original = {source: sha(source)}
for encoded in (jp2, raw):
    run(args.openjpeg_bin / "opj_compress", "-i", source, "-o", encoded, "-n", 4)
    encoded.chmod(0o444)
    original[encoded] = sha(encoded)
    decoded = work / (encoded.suffix[1:] + "-decoded.ppm")
    run(args.openjpeg_bin / "opj_decompress", "-i", encoded, "-o", decoded)
    assert read_ppm(decoded) == (width, height, pixels), ("lossless decode mismatch", encoded)
assert jp2.read_bytes()[:12] == bytes.fromhex("0000000c6a5020200d0a870a")
assert raw.read_bytes()[:4] == bytes.fromhex("ff4fff51")
print("LOSSLESS_JP2_AND_J2K_PASS", flush=True)

# Make a minimal one-page PDF with a real JPXDecode image stream.
image = jp2.read_bytes()
content = b"q 160 0 0 120 0 0 cm /Im0 Do Q\n"
objects = [
    b"<< /Type /Catalog /Pages 2 0 R >>",
    b"<< /Type /Pages /Count 1 /Kids [3 0 R] >>",
    b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 160 120] /Resources << /XObject << /Im0 4 0 R >> >> /Contents 5 0 R >>",
    f"<< /Type /XObject /Subtype /Image /Width {width} /Height {height} /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /JPXDecode /Length {len(image)} >>\nstream\n".encode()
    + image + b"\nendstream",
    f"<< /Length {len(content)} >>\nstream\n".encode() + content + b"endstream",
]
pdf = bytearray(b"%PDF-1.5\n%\xe2\xe3\xcf\xd3\n")
offsets = []
for i, obj in enumerate(objects, 1):
    offsets.append(len(pdf))
    pdf += f"{i} 0 obj\n".encode() + obj + b"\nendobj\n"
xref = len(pdf)
pdf += f"xref\n0 {len(objects)+1}\n0000000000 65535 f \n".encode()
for off in offsets:
    pdf += f"{off:010d} 00000 n \n".encode()
pdf += f"trailer\n<< /Size {len(objects)+1} /Root 1 0 R >>\nstartxref\n{xref}\n%%EOF\n".encode()
doc.write_bytes(pdf)
doc.chmod(0o444)
source.chmod(0o444)
original[doc] = sha(doc)
run(args.poppler_bin / "pdfimages", "-jp2", doc, work / "extracted")
extracted = work / "extracted-000.jp2"
assert sha(extracted) == sha(jp2), "embedded JP2 extraction mismatch"
run(args.poppler_bin / "pdftoppm", "-r", 72, "-singlefile", doc, work / "render")
rw, rh, rendered = read_ppm(work / "render.ppm")
assert (rw, rh) == (width, height)
for x, y in ((20, 20), (140, 20), (20, 100), (140, 100)):
    at = (y * width + x) * 3
    assert max(abs(a-b) for a,b in zip(rendered[at:at+3], pixels[at:at+3])) <= 8, ("PDF pixel mismatch", x, y)
print("PDF_JPX_EXTRACTION_AND_RENDER_PASS", flush=True)
for p, expected in original.items():
    assert sha(p) == expected, ("original changed", p)
    print(expected, p.name)
