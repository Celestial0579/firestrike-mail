#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""Fails when the lint XML report has any finding in Firestrike's own code.

Upstream modules keep their own lint policy (warnings allowed, see config/lint/lint.xml); the
Firestrike module app-firestrike must stay free of errors and warnings.
Usage: check-own-lint.py LINT_XML [PATH_PREFIX ...]   (default prefix: app-firestrike/)
Exit 0: no own findings; 1: own findings (listed); 2: usage or unreadable report.
"""
import sys
import xml.etree.ElementTree as ET


def main(argv):
    if len(argv) < 2:
        print("usage: check-own-lint.py LINT_XML [PATH_PREFIX ...]", file=sys.stderr)
        return 2
    prefixes = argv[2:] or ["app-firestrike/"]
    try:
        root = ET.parse(argv[1]).getroot()
    except (OSError, ET.ParseError) as exc:
        print(f"own-lint: cannot read {argv[1]}: {exc}", file=sys.stderr)
        return 2
    if root.tag != "issues":
        print(f"own-lint: {argv[1]} is not a lint XML report", file=sys.stderr)
        return 2
    own = []
    total = 0
    for issue in root.iter("issue"):
        total += 1
        loc = issue.find("location")
        path = (loc.get("file", "") if loc is not None else "").replace("\\", "/")
        rel = path
        for p in prefixes:
            i = path.find("/" + p)
            if i >= 0:
                rel = path[i + 1:]
                break
        if any(rel.startswith(p) for p in prefixes):
            line = loc.get("line", "?") if loc is not None else "?"
            own.append(f"{rel}:{line}: {issue.get('severity')} {issue.get('id')}: {issue.get('message')}")
    print(f"own-lint: {total} findings in the report, {len(own)} in {', '.join(prefixes)}")
    for entry in own:
        print(entry)
    return 1 if own else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
