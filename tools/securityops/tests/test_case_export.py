import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest

SCRIPT = Path(__file__).resolve().parents[1] / "case_export.py"
ZUPT = shutil.which("zupt")


@unittest.skipUnless(ZUPT, "Zupt 5.2.11 required")
class ExportTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.base = Path(self.tmp.name)
        self.case = self.base / "case"
        self.case.mkdir()
        self.original = self.case / "report.txt"
        self.original.write_bytes(b"synthetic case\r\n")
        self.archive = self.base / "test.zupt"
        self.key = self.base / "identity"
        self.pub = self.base / "recipient"
        subprocess.run([ZUPT, "keygen", "-o", str(self.key)], check=True, capture_output=True)
        subprocess.run([ZUPT, "keygen", "--pub", "-k", str(self.key), "-o", str(self.pub)], check=True, capture_output=True)

    def cmd(self, *args):
        return subprocess.run([sys.executable, str(SCRIPT), *map(os.fspath, args)], capture_output=True, text=True)

    def pack(self, output=None):
        return self.cmd("pack", "--source", self.case, "--output", output or self.archive,
                        "--producer", "iped", "--recipient", self.pub, "--zupt", ZUPT)

    def verify(self):
        return self.cmd("verify", "--archive", self.archive, "--identity", self.key, "--zupt", ZUPT)

    def test_verified_roundtrip_with_real_hybrid_encryption(self):
        (self.case / "empty.txt").touch()
        seal = self.pack()
        self.assertEqual(seal.returncode, 0, seal.stderr)
        self.assertEqual(json.loads(seal.stdout)["status"], "sealed")
        status = subprocess.check_output([ZUPT, "info", str(self.archive)], text=True)
        self.assertIn("ML-KEM-1024 + X25519", status)
        verified = self.verify()
        self.assertEqual(verified.returncode, 0, verified.stderr)
        receipt = json.loads(verified.stdout)
        self.assertEqual(receipt["status"], "verified")
        self.assertEqual(receipt["files"], 2)
        self.assertNotIn("report.txt", verified.stdout)
        self.assertNotIn(str(self.base), verified.stdout)
        self.assertEqual(self.original.read_bytes(), b"synthetic case\r\n")

    def test_rejects_links_without_creating_archive(self):
        (self.case / "alias").symlink_to(self.original)
        result = self.pack()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("symlink", result.stderr.lower())
        self.assertFalse(self.archive.exists())

    def test_never_overwrites_or_writes_inside_source(self):
        self.archive.write_bytes(b"do not overwrite")
        self.assertNotEqual(self.pack().returncode, 0)
        self.assertEqual(self.archive.read_bytes(), b"do not overwrite")
        self.assertNotEqual(self.pack(self.case / "nested.zupt").returncode, 0)
        self.assertFalse((self.case / "nested.zupt").exists())

    def test_rejects_authentic_archive_with_mismatched_manifest(self):
        self.assertEqual(self.pack().returncode, 0)
        restore = self.base / "changed"
        restore.mkdir()
        subprocess.run([ZUPT, "extract", "--pq", str(self.key), "-o", str(restore),
                        str(self.archive)], check=True, capture_output=True)
        (restore / "case" / "report.txt").write_bytes(b"changed after manifest")
        different = self.base / "different.zupt"
        subprocess.run([ZUPT, "compress", "--pq", str(self.pub), str(different), "case"],
                       cwd=restore, check=True, capture_output=True)
        result = self.cmd("verify", "--archive", different, "--identity", self.key, "--zupt", ZUPT)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("do not match the manifest", result.stderr)

    def test_rejects_plaintext_archive(self):
        archive = self.base / "plaintext.zupt"
        subprocess.run([ZUPT, "compress", str(archive), "case"], cwd=self.base,
                       check=True, capture_output=True)
        result = self.cmd("verify", "--archive", archive, "--identity", self.key, "--zupt", ZUPT)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("hybrid encryption", result.stderr)

    def test_tampered_archive_has_no_verified_receipt(self):
        self.assertEqual(self.pack().returncode, 0)
        payload = bytearray(self.archive.read_bytes())
        payload[-1] ^= 1
        self.archive.write_bytes(payload)
        corrupt = self.verify()
        self.assertNotEqual(corrupt.returncode, 0)
        self.assertNotIn('"verified"', corrupt.stdout)


if __name__ == "__main__":
    unittest.main()
