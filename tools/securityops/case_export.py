#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
"""Offline, optional sealing of a closed analysis export. Linux only."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import stat
import subprocess
import sys
import tempfile

SCHEMA = "securityops-forensic-export/v1"
MANIFEST = "securityops-manifest.json"
LIMIT = 512 * 1024 * 1024
MAX_FILES = 4096
CHUNK = 1024 * 1024


def snapshot(source, copy_to=None, reserved=True):
    rows = []
    total = 0

    def raise_walk(error):
        raise error

    for current, directories, files, fd in os.fwalk(source, follow_symlinks=False, onerror=raise_walk):
        relative = Path(current).relative_to(source)
        for name in sorted(directories + files):
            s = os.stat(name, dir_fd=fd, follow_symlinks=False)
            rel = (relative / name).as_posix()
            if stat.S_ISLNK(s.st_mode):
                raise ValueError(f"symlink rejected: {rel}")
            if any(ord(c) < 32 or ord(c) == 127 or c == "\\" for c in rel):
                raise ValueError("nonportable filename")
            if name in directories:
                if not stat.S_ISDIR(s.st_mode):
                    raise ValueError("directory changed while scanning")
                continue
            if rel == MANIFEST and not reserved:
                continue
            if rel == MANIFEST:
                raise ValueError("manifest filename is reserved")
            if not stat.S_ISREG(s.st_mode) or s.st_nlink != 1:
                raise ValueError(f"non-regular or hard-linked input: {rel}")
            if len(rows) >= MAX_FILES or total + s.st_size > LIMIT:
                raise ValueError("case exceeds the local pilot limit")
            H = hashlib.sha256()
            destination = None
            raw = os.open(name, os.O_RDONLY | os.O_NOFOLLOW | os.O_NONBLOCK, dir_fd=fd)
            with os.fdopen(raw, "rb") as item:
                initial = os.fstat(item.fileno())
                if signature(initial) != signature(s):
                    raise ValueError("file changed before reading")
                if copy_to is not None:
                    target = copy_to / rel
                    target.parent.mkdir(parents=True, exist_ok=True)
                    destination = target.open("xb")
                size = 0
                try:
                    while data := item.read(CHUNK):
                        size += len(data)
                        if size > s.st_size:
                            raise ValueError("file grew during export")
                        H.update(data)
                        if destination is not None:
                            destination.write(data)
                finally:
                    if destination is not None:
                        destination.close()
                if size != s.st_size or signature(os.fstat(item.fileno())) != signature(s):
                    raise ValueError("file changed during export")
            rows.append({"path": rel, "size": size, "sha256": H.hexdigest()})
            total += size
    return sorted(rows, key=lambda row: row["path"])


def signature(s):
    return s.st_dev, s.st_ino, s.st_mode, s.st_nlink, s.st_size, s.st_mtime_ns, s.st_ctime_ns


class IsolationUnavailable(ValueError):
    pass


def sandbox(program, args, binds=(), work=None, *, probe=False):
    operation = "probe" if probe else args[0]
    bwrap = shutil.which("bwrap")
    if not bwrap:
        raise ValueError("Bubblewrap is required; refusing to run outside isolation")
    cmd = [bwrap, "--unshare-all", "--die-with-parent", "--clearenv",
           "--tmpfs", "/tmp", "--proc", "/proc", "--dev", "/dev",
           "--setenv", "HOME", "/tmp", "--setenv", "LC_ALL", "C"]
    for p in ("/gnu/store", "/usr", "/lib", "/lib64"):
        if Path(p).exists():
            cmd += ["--ro-bind", p, p]
    executable = Path(program).resolve(strict=True)
    if not executable.is_relative_to("/gnu/store") and not executable.is_relative_to("/usr"):
        cmd += ["--ro-bind", os.fspath(executable), "/export-tool"]
        executable = Path("/export-tool")
    for src, target in binds:
        cmd += ["--ro-bind", os.fspath(src), target]
    if work is not None:
        cmd += ["--bind", os.fspath(work), "/work", "--chdir", "/work"]
    result = subprocess.run(
        cmd + [os.fspath(executable), *args],
        check=False, capture_output=True, timeout=10 if probe else 180, text=True, errors="replace",
    )
    if result.returncode:
        raise ValueError(f"isolated Zupt {operation} failed (exit {result.returncode})")
    return result.stdout


def require_isolation():
    try:
        probe = shutil.which("true")
        if not probe:
            raise ValueError("isolation probe missing")
        sandbox(probe, [], probe=True)
    except (ValueError, OSError, subprocess.SubprocessError) as exc:
        raise IsolationUnavailable("Bubblewrap isolation unavailable; export cancelled") from exc


def hybrid(info):
    if (not re.search(r"(?m)^\s*Format:\s+v1\.7\s*$", info)
            or not re.search(r"(?m)^\s*Encrypted:\s+YES\s*$", info)
            or not re.search(r"(?m)^\s*Top-MAC:\s+YES\b", info)
            or "ML-KEM-1024 + X25519, hybrid" not in info):
        raise ValueError("archive does not identify authenticated hybrid encryption")


def public_receipt(path, status, producer, files):
    with path.open("rb") as f:
        digest = hashlib.file_digest(f, "sha256").hexdigest()
    return {"schema": SCHEMA, "status": status, "archive": path.name,
            "sha256": digest, "producer": producer, "files": files}


def pack(args):
    arg_source = Path(args.source).absolute()
    if arg_source.is_symlink():
        raise ValueError("source symlink rejected")
    source = arg_source.resolve(strict=True)
    if not source.is_dir():
        raise ValueError("source must be a finished export directory")
    out_arg = Path(args.output)
    output = out_arg.parent.resolve(strict=True) / out_arg.name
    recipient = Path(args.recipient).resolve(strict=True)
    if (not recipient.is_file() or recipient.is_relative_to(source)
            or output.suffix != ".zupt" or output.is_relative_to(source)
            or os.path.lexists(output)):
        raise ValueError("use an external recipient key and a new .zupt path outside the source")
    require_isolation()
    if shutil.disk_usage(output.parent).free < 3 * LIMIT:
        raise ValueError("insufficient space for safe staging")
    with tempfile.TemporaryDirectory(prefix=".securityops-export-", dir=output.parent) as name:
        stage = Path(name)
        payload = stage / "case"
        payload.mkdir(mode=0o700)
        rows = snapshot(source, payload)
        if not rows or snapshot(source) != rows:
            raise ValueError("source is empty or changed before sealing")
        (payload / MANIFEST).write_text(json.dumps(
            {"schema": SCHEMA, "producer": args.producer, "files": rows},
            ensure_ascii=True, sort_keys=True) + "\n", encoding="utf-8")
        sandbox(args.zupt, ["compress", "-t", "1", "--pq", "/recipient",
                            "sealed.zupt", "case"],
                [(recipient, "/recipient")], stage)
        sealed = stage / "sealed.zupt"
        hybrid(sandbox(args.zupt, ["info", "/archive.zupt"], [(sealed, "/archive.zupt")]))
        sealed.chmod(0o600)
        os.link(sealed, output)
    return public_receipt(output, "sealed", args.producer, len(rows))


def verify(args):
    archive = Path(args.archive).resolve(strict=True)
    identity = Path(args.identity).resolve(strict=True)
    if (archive.suffix != ".zupt" or not archive.is_file() or not identity.is_file()
            or archive.stat().st_size > LIMIT * 2):
        raise ValueError("invalid input or archive above pilot limit")
    # Pin a private copy so verification and the receipt refer to the same bytes.
    with tempfile.TemporaryDirectory(prefix=".securityops-verify-", dir=archive.parent) as name:
        stage = Path(name)
        pinned = stage / archive.name
        shutil.copyfile(archive, pinned)
        pinned.chmod(0o400)
        extracted = stage / "restored"
        extracted.mkdir(mode=0o700)
        hybrid(sandbox(args.zupt, ["info", "/archive.zupt"], [(pinned, "/archive.zupt")]))
        sandbox(args.zupt, ["extract", "-t", "1", "--pq", "/identity",
                            "-o", "/work", "/archive.zupt"],
                [(pinned, "/archive.zupt"), (identity, "/identity")], extracted)
        if sorted(x.name for x in extracted.iterdir()) != ["case"]:
            raise ValueError("unexpected restored archive layout")
        case = extracted / "case"
        manifest = case / MANIFEST
        if not case.is_dir() or case.is_symlink() or manifest.is_symlink():
            raise ValueError("unsafe restored layout")
        if not manifest.is_file() or manifest.stat().st_size > 4 * 1024 * 1024:
            raise ValueError("invalid restored manifest")
        expected = json.loads(manifest.read_text(encoding="utf-8"))
        rows = snapshot(case, reserved=False)
        if (expected.get("schema") != SCHEMA or expected.get("producer") not in PRODUCERS
                or not rows or rows != expected.get("files")):
            raise ValueError("restored files do not match the manifest")
        return public_receipt(pinned, "verified", expected["producer"], len(rows))


PRODUCERS = ("iped", "avilla", "plaso", "tshark", "autopsy", "guymager")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)
    seal = sub.add_parser("pack")
    seal.add_argument("--source", required=True)
    seal.add_argument("--output", required=True)
    seal.add_argument("--producer", required=True, choices=PRODUCERS)
    seal.add_argument("--recipient", required=True)
    opened = sub.add_parser("verify")
    opened.add_argument("--archive", required=True)
    opened.add_argument("--identity", required=True)
    for p in (seal, opened):
        p.add_argument("--zupt", default=shutil.which("zupt"))
    args = parser.parse_args()
    os.umask(0o077)
    try:
        if not args.zupt:
            raise ValueError("Zupt not found")
        print(json.dumps(pack(args) if args.command == "pack" else verify(args), sort_keys=True))
    except IsolationUnavailable as exc:
        print(f"case-export: {exc}", file=sys.stderr)
        return 4
    except (ValueError, OSError, subprocess.SubprocessError, AttributeError) as exc:
        print(f"case-export: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
