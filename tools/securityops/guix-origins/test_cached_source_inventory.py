"""Check local metadata without contacting Maven or loading binaries."""
import importlib.util
from pathlib import Path
import tempfile
import unittest
SCRIPT = Path(__file__).with_name("cached_source_inventory.py")
if SCRIPT.exists():
    spec = importlib.util.spec_from_file_location("cached", SCRIPT)
    cached = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(cached)
else:
    cached = None

class CacheTests(unittest.TestCase):
    def setUp(self):
        self.assertIsNotNone(cached, "cache audit not implemented")
        self.root = Path(tempfile.mkdtemp(prefix="iped-cache-metadata."))
        self.a = self.root/"a"; self.b = self.root/"b"
        self.a.mkdir(); self.b.mkdir()
    @staticmethod
    def row(group="example", artifact="dep", version="1.0", **kwargs):
        return dict(kind="direct", group=group, artifact=artifact, version=version,
                    type="jar", classifier="", scope="compile", review="unreviewed", **kwargs)
    def create(self, cache, name, content=b"placeholder"):
        directory = cache/"example/dep/1.0"
        directory.mkdir(parents=True, exist_ok=True)
        (directory/name).write_bytes(content)
    def test_present_artifacts_are_not_license_approval(self):
        self.create(self.a,"dep-1.0.jar")
        self.create(self.a,"dep-1.0-sources.jar")
        self.create(self.a,"dep-1.0.pom",b'<project><licenses><license><name>Example</name></license></licenses></project>')
        entry = cached.audit([self.row()], [self.a,self.b])[0]
        self.assertTrue(entry["binary_present"])
        self.assertTrue(entry["source_present"])
        self.assertEqual(entry["declared_licenses"], ["Example"])
        self.assertEqual(entry["review"], "unreviewed")
    def test_conflicting_pom_metadata_is_reported(self):
        self.create(self.a,"dep-1.0.pom",b"<project/>")
        self.create(self.b,"dep-1.0.pom",b"<project>different</project>")
        entry = cached.audit([self.row()], [self.a,self.b])[0]
        self.assertEqual(entry["pom_status"], "conflict")
    def test_restricted_and_unsafe_coordinates_are_not_accessed(self):
        restricted = self.row("br.dpf","photodna-api")
        unsafe = self.row("../outside")
        rows = cached.audit([restricted,unsafe], [self.a])
        by_group = {r["group"]:r for r in rows}
        self.assertEqual(by_group["br.dpf"]["pom_status"], "manual-license-gate")
        self.assertEqual(by_group["../outside"]["pom_status"], "invalid-coordinate")
    def test_legacy_hyphenated_maven_groups_are_valid(self):
        row = self.row("commons-codec", "commons-codec", "1.19.0")
        self.assertEqual(cached.audit([row], [self.a])[0]["pom_status"], "missing")
    def test_duplicate_coordinates_preserve_all_scopes(self):
        first=self.row(); second=self.row(); second["scope"]="test"
        rows=cached.audit([first,second],[self.a])
        self.assertEqual(len(rows),1)
        self.assertEqual(rows[0]["scopes"],["compile","test"])

if __name__=="__main__":
    unittest.main()
