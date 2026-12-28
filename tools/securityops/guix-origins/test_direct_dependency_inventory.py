"""Offline fixtures for the source-only Maven inventory."""
import importlib.util
from pathlib import Path
import tempfile
import unittest

SCRIPT = Path(__file__).with_name("direct_dependency_inventory.py")
if SCRIPT.is_file():
    spec = importlib.util.spec_from_file_location("inventory", SCRIPT)
    inventory = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(inventory)
else:
    inventory = None

P = 'xmlns="http://maven.apache.org/POM/4.0.0"'
class InventoryTests(unittest.TestCase):
    def setUp(self):
        self.assertIsNotNone(inventory, "source inventory is not implemented")
        self.root = Path(tempfile.mkdtemp(prefix="iped-pom-inventory."))
        (self.root / "child").mkdir()
        (self.root / "pom.xml").write_text(f"""<project {P}><modelVersion>4.0.0</modelVersion>
        <groupId>example</groupId><artifactId>parent</artifactId><version>1</version>
        <properties><dep.version>2.3</dep.version></properties><modules><module>child</module></modules>
        <dependencyManagement><dependencies>
        <dependency><groupId>example</groupId><artifactId>managed</artifactId><version>${{dep.version}}</version></dependency>
        <dependency><groupId>example</groupId><artifactId>bom</artifactId><version>3</version><type>pom</type><scope>import</scope></dependency>
        </dependencies></dependencyManagement></project>""")
        (self.root / "child/pom.xml").write_text(f"""<project {P}><modelVersion>4.0.0</modelVersion>
        <parent><groupId>example</groupId><artifactId>parent</artifactId><version>1</version></parent>
        <artifactId>child</artifactId><dependencies>
        <dependency><groupId>example</groupId><artifactId>managed</artifactId></dependency>
        <dependency><groupId>example</groupId><artifactId>unknown</artifactId></dependency>
        <dependency><groupId>br.dpf</groupId><artifactId>photodna-api</artifactId><version>1.0</version></dependency>
        <dependency><groupId>example</groupId><artifactId>test</artifactId><version>${{project.version}}</version><scope>test</scope><optional>true</optional></dependency>
        </dependencies><profiles><profile><id>extra</id><dependencies>
        <dependency><groupId>example</groupId><artifactId>profile</artifactId><version>4</version></dependency>
        </dependencies></profile></profiles></project>""")

    def test_inherited_management_and_no_fake_import_resolution(self):
        rows = inventory.scan(self.root)
        by_name = {r["artifact"]:r for r in rows if r["kind"] == "direct"}
        self.assertEqual(by_name["managed"]["version"], "2.3")
        self.assertEqual(by_name["managed"]["version_source"], "local-management")
        self.assertEqual(by_name["unknown"]["version_source"], "unresolved")
        self.assertEqual(next(r for r in rows if r["artifact"] == "bom")["kind"], "managed")
        self.assertEqual(by_name["test"]["version"], "1")

    def test_explicit_scope_and_restricted_gate(self):
        rows = inventory.scan(self.root)
        by_name = {r["artifact"]:r for r in rows}
        self.assertEqual(by_name["test"]["scope"], "test")
        self.assertTrue(by_name["test"]["optional"])
        self.assertEqual(by_name["profile"]["profile"], "extra")
        self.assertEqual(by_name["photodna-api"]["review"], "manual-license-required")
        self.assertNotEqual(by_name["unknown"]["review"], "approved")

if __name__ == "__main__":
    unittest.main()
