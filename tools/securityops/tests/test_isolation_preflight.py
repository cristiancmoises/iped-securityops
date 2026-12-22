import contextlib
import hashlib
import io
from pathlib import Path
import runpy
import sys
import tempfile
import unittest
from unittest.mock import Mock, patch

EXPORTER = Path(__file__).resolve().parents[1] / "case_export.py"


class IsolationPreflightTests(unittest.TestCase):
    def test_refuses_before_staging_when_isolation_is_unavailable(self):
        main = runpy.run_path(str(EXPORTER))["main"]
        with tempfile.TemporaryDirectory() as path:
            base = Path(path)
            case = base / "report"
            case.mkdir()
            report = case / "report.htm"
            report.write_bytes(b"synthetic report")
            before = hashlib.sha256(report.read_bytes()).digest()
            recipient = base / "recipient.pub"
            recipient.touch()
            archive = base / "test.zupt"
            denied = Mock(returncode=1, stdout="", stderr="private paths")
            argv = ["case_export.py", "pack", "--source", str(case),
                    "--recipient", str(recipient), "--output", str(archive),
                    "--producer", "iped", "--zupt", "/not-invoked"]
            stderr = io.StringIO()
            with patch("sys.argv", argv), patch("shutil.which", side_effect=lambda name: sys.executable if name == "true" else "/usr/bin/bwrap"), patch("shutil.disk_usage") as disk, patch("subprocess.run", return_value=denied) as cmd, contextlib.redirect_stderr(stderr):
                disk.return_value.free = 10**10
                code = main()
            self.assertEqual(code, 4)
            disk.assert_not_called()
            self.assertEqual(cmd.call_count, 1)
            self.assertIn("--unshare-all", cmd.call_args.args[0])
            self.assertNotIn(str(case), cmd.call_args.args[0])
            self.assertNotIn("private paths", stderr.getvalue())
            self.assertFalse(archive.exists())
            self.assertEqual(hashlib.sha256(report.read_bytes()).digest(), before)


if __name__ == "__main__":
    unittest.main()
