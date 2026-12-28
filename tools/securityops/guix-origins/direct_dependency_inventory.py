#!/usr/bin/env python3
"""Inventory declared Maven dependencies from a local IPED source checkout.

This is not Maven's effective dependency graph or a license decision.
Imported BOMs, external parents, profiles and transitive dependencies still
need separately authenticated source and license review.
"""
import argparse
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET

NS = {"m": "http://maven.apache.org/POM/4.0.0"}
PROPERTY = re.compile(r"\$\{([^{}]+)\}")


def value(element, key, default=""):
    found = element.find("m:" + key, NS)
    return (found.text or "").strip() if found is not None else default


def expand(text, properties):
    for _ in range(32):
        updated = PROPERTY.sub(lambda m: properties.get(m.group(1), m.group(0)), text)
        if updated == text:
            return updated
        text = updated
    return text


def parse(path, root):
    if path.is_symlink() or not path.resolve().is_relative_to(root):
        raise ValueError("POM escapes the source checkout")
    data = path.read_bytes()
    if len(data) > 2 * 1024 * 1024 or b"<!DOCTYPE" in data.upper():
        raise ValueError("Unsupported POM size or DTD")
    return ET.fromstring(data)


def dependency_row(dep, properties, management, relative, profile, kind):
    group = expand(value(dep, "groupId"), properties)
    artifact = expand(value(dep, "artifactId"), properties)
    dtype = expand(value(dep, "type", "jar"), properties)
    classifier = expand(value(dep, "classifier"), properties)
    raw = value(dep, "version")
    version = expand(raw, properties)
    source = "explicit"
    if not raw:
        version = management.get((group, artifact, dtype, classifier), "")
        source = "local-management" if version else "unresolved"
    if not version or PROPERTY.search(version):
        source = "unresolved"
    return {
        "pom": relative, "profile": profile, "kind": kind,
        "group": group, "artifact": artifact, "version": version,
        "version_source": source, "type": dtype, "classifier": classifier,
        "scope": expand(value(dep, "scope", "compile"), properties),
        "optional": value(dep, "optional").lower() == "true",
        "review": "manual-license-required"
        if (group, artifact) == ("br.dpf", "photodna-api") else "unreviewed",
    }


def scan(root):
    root = Path(root).resolve(strict=True)
    rows, models, visiting = [], {}, set()

    def model(path):
        path = path.resolve(strict=True)
        if path in visiting:
            raise ValueError("Cyclic local POM parent")
        if path in models:
            return models[path]
        visiting.add(path)
        pom = parse(path, root)
        parent = pom.find("m:parent", NS)
        properties, management = {}, {}
        if parent is not None:
            relative_node = parent.find("m:relativePath", NS)
            relative = "../pom.xml" if relative_node is None else (relative_node.text or "").strip()
            if relative:
                parent_path = (path.parent / relative).resolve()
                if parent_path.is_dir():
                    parent_path /= "pom.xml"
                if parent_path.is_file() and parent_path.is_relative_to(root):
                    inherited = model(parent_path)
                    expected = tuple(value(parent, k) for k in ("groupId", "artifactId", "version"))
                    if inherited[2] == expected:
                        properties.update(inherited[0])
                        management.update(inherited[1])
        group = value(pom, "groupId", value(parent, "groupId") if parent is not None else "")
        artifact = value(pom, "artifactId")
        version = value(pom, "version", value(parent, "version") if parent is not None else "")
        props = pom.find("m:properties", NS)
        if props is not None:
            properties.update({p.tag.split("}")[-1]: (p.text or "").strip() for p in props})
        properties.update({"project.groupId": group, "project.artifactId": artifact, "project.version": version,
                           "pom.groupId": group, "pom.artifactId": artifact, "pom.version": version})
        group, artifact, version = (expand(v, properties) for v in (group, artifact, version))
        relative = path.relative_to(root).as_posix()
        for dep in pom.findall("m:dependencyManagement/m:dependencies/m:dependency", NS):
            row = dependency_row(dep, properties, management, relative, "", "managed")
            rows.append(row)
            if row["scope"] != "import" and row["version_source"] != "unresolved":
                key = tuple(row[k] for k in ("group", "artifact", "type", "classifier"))
                management[key] = row["version"]
        for dep in pom.findall("m:dependencies/m:dependency", NS):
            rows.append(dependency_row(dep, properties, management, relative, "", "direct"))
        for profile in pom.findall("m:profiles/m:profile", NS):
            profile_id = value(profile, "id")
            local_props, local_management = dict(properties), dict(management)
            pp = profile.find("m:properties", NS)
            if pp is not None:
                local_props.update({p.tag.split("}")[-1]: (p.text or "").strip() for p in pp})
            for kind, query in (("managed", "m:dependencyManagement/m:dependencies/m:dependency"),
                                ("direct", "m:dependencies/m:dependency")):
                for dep in profile.findall(query, NS):
                    row = dependency_row(dep, local_props, local_management, relative, profile_id, kind)
                    rows.append(row)
                    if kind == "managed" and row["scope"] != "import" and row["version_source"] != "unresolved":
                        local_management[tuple(row[k] for k in ("group", "artifact", "type", "classifier"))] = row["version"]
        models[path] = (properties, management, (group, artifact, version), pom)
        visiting.remove(path)
        return models[path]

    queued, visited = [root / "pom.xml"], set()
    while queued:
        path = queued.pop()
        path = path.resolve(strict=True)
        if path in visited:
            continue
        visited.add(path)
        pom = model(path)[3]
        modules = pom.findall("m:modules/m:module", NS) + pom.findall("m:profiles/m:profile/m:modules/m:module", NS)
        for module in modules:
            child = (path.parent / (module.text or "").strip()).resolve(strict=True)
            if child.is_dir():
                child /= "pom.xml"
            if not child.is_relative_to(root):
                raise ValueError("Module escapes the source checkout")
            queued.append(child)
    reactor = {m[2] for path, m in models.items() if path in visited}
    for row in rows:
        if (row["group"], row["artifact"], row["version"]) in reactor:
            row["review"] = "reactor-source"
    return sorted(rows, key=lambda r: tuple(str(r[k]) for k in ("pom", "profile", "kind", "group", "artifact", "version", "scope", "classifier")))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", type=Path)
    args = parser.parse_args()
    rows = scan(args.root)
    print(json.dumps({"schema": 1, "scope": "declared-local-poms-only", "dependencies": rows},
                     indent=2, ensure_ascii=False, sort_keys=True))


if __name__ == "__main__":
    main()
