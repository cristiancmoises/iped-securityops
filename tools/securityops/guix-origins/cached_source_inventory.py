#!/usr/bin/env python3
"""Report exact declared Maven coordinates found in local cache roots.

Presence or a license label does not prove source integrity or redistribution
rights. No artifact, plugin or binary is loaded; no network requests are made.
"""
import argparse
import collections
import hashlib
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET

COMPONENT = re.compile(r"[A-Za-z0-9][A-Za-z0-9_.+-]*\Z")
GROUP = re.compile(r"[A-Za-z0-9_+-]+(?:\.[A-Za-z0-9_+-]+)*\Z")
FIELDS = ("group", "artifact", "version", "type", "classifier")
MAX_POM_BYTES = 2 * 1024 * 1024


def file_at(root, relative):
    path = root / relative
    if not path.is_file() or path.is_symlink():
        return None
    # Never follow an intermediate symlink out of an authorized cache root.
    if not path.resolve().is_relative_to(root):
        return None
    return path


def pom_metadata(path):
    data = path.read_bytes()
    if len(data) > MAX_POM_BYTES or b"<!DOCTYPE" in data.upper():
        raise ValueError("POM too large or unsupported document type")
    root = ET.fromstring(data)
    namespace = root.tag.partition("}")[0] + "}" if root.tag.startswith("{") else ""
    licenses = []
    for license_node in root.findall(f"{namespace}licenses/{namespace}license"):
        name = license_node.find(f"{namespace}name")
        if name is not None and (name.text or "").strip():
            licenses.append(name.text.strip())
    return hashlib.sha256(data).hexdigest(), licenses


def audit(rows, roots):
    roots = [Path(root).resolve(strict=True) for root in roots]
    grouped = collections.defaultdict(list)
    for row in rows:
        if row["kind"] == "direct" and row["review"] != "reactor-source":
            grouped[tuple(row[f] for f in FIELDS)].append(row)
    result = []
    for coordinates, declarations in sorted(grouped.items()):
        group, artifact, version, dtype, classifier = coordinates
        entry = dict(zip(FIELDS, coordinates))
        entry.update(scopes=sorted({r["scope"] for r in declarations}),
                     review="unreviewed", pom_status="missing",
                     binary_present=False, source_present=False, declared_licenses=[])
        if (group, artifact) == ("br.dpf", "photodna-api"):
            entry.update(pom_status="manual-license-gate", review="manual-license-required")
        elif (not GROUP.fullmatch(group) or not all(COMPONENT.fullmatch(x) for x in (artifact,version,dtype))
              or (classifier and not COMPONENT.fullmatch(classifier))):
            entry.update(pom_status="invalid-coordinate")
        else:
            rel = Path(*group.split(".")) / artifact / version
            basename = f"{artifact}-{version}"
            artifact_name = basename + ("-" + classifier if classifier else "") + "." + dtype
            metadata = {}
            invalid = False
            for root in roots:
                pom = file_at(root, rel / (basename + ".pom"))
                if pom is not None:
                    try:
                        if pom.stat().st_size > MAX_POM_BYTES:
                            raise ValueError("POM exceeds bound")
                        digest, licenses = pom_metadata(pom)
                        metadata[digest] = licenses
                    except (OSError, ValueError, ET.ParseError):
                        invalid = True
                entry["binary_present"] |= file_at(root, rel / artifact_name) is not None
                entry["source_present"] |= file_at(root, rel / (basename + "-sources.jar")) is not None
            entry["pom_sha256"] = sorted(metadata)
            if len(metadata) > 1:
                entry["pom_status"] = "conflict"
            elif invalid:
                entry["pom_status"] = "invalid"
            elif metadata:
                entry["pom_status"] = "present"
                entry["declared_licenses"] = sorted(set(next(iter(metadata.values()))))
        result.append(entry)
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("inventory", type=Path)
    parser.add_argument("cache", nargs="+", type=Path)
    args = parser.parse_args()
    document = json.loads(args.inventory.read_text())
    if document.get("scope") != "declared-local-poms-only":
        raise ValueError("Expected the declared Maven source inventory")
    print(json.dumps({"schema": 1, "scope": "local-cache-presence-only",
                      "dependencies": audit(document["dependencies"], args.cache)},
                     ensure_ascii=False, indent=2, sort_keys=True))


if __name__ == "__main__":
    main()
