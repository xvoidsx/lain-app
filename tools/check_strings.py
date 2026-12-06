#!/usr/bin/env python3
"""check_strings.py — verify the English-only string resources.

Lain is English-only: every user-facing string lives in
`src/main/res/values/strings.xml` (the default locale) and there are no
other locale directories. This script checks that:

- every module that ships string resources has a `values/strings.xml`
  that declares at least one resource, and
- no `values-<locale>/` directory with a strings.xml remains anywhere
  (a leftover locale would silently win over the default on phones
  set to that language).

Exit codes:
    0  all checks pass
    1  a missing/empty default strings.xml, or a leftover locale dir

Run from the repo root:  python3 tools/check_strings.py
"""
from __future__ import annotations

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
# Android resource entries use the *unprefixed* name attribute
# (<string name="...">); aapt2 silently drops android:name on <string>.
NAME_ATTR = "name"
# <string name="..."> and <plurals name="...">, nothing else carries a name.
RESOURCE_TAGS = {"string", "plurals"}
EXCLUDED_DIRS = {"build", "third_party"}


def module_dirs() -> list[Path]:
    """All Gradle module directories (a module has a build.gradle or build.gradle.kts)."""
    modules = []
    for gradle_file in REPO_ROOT.rglob("build.gradle*"):
        if any(part in EXCLUDED_DIRS for part in gradle_file.parts):
            continue
        modules.append(gradle_file.parent)
    return sorted(set(modules))


def extract_names(path: Path) -> set[str]:
    """Parse a strings.xml and return the set of resource names it declares."""
    try:
        tree = ET.parse(path)
    except ET.ParseError as exc:
        raise SystemExit(f"ERROR: malformed XML: {path}: {exc}") from None
    names = set()
    for element in tree.getroot():
        if element.tag in RESOURCE_TAGS:
            name = element.get(NAME_ATTR)
            if not name:
                raise SystemExit(f"ERROR: {element.tag} without name in {path}")
            names.add(name)
    return names


def locale_values_dirs(module: Path) -> dict[str, Path]:
    """Map locale dir name -> values dir for every dir that has a strings.xml."""
    result = {}
    res_dir = module / "src" / "main" / "res"
    if not res_dir.is_dir():
        return result
    for values_dir in res_dir.glob("values*"):
        if (values_dir / "strings.xml").is_file():
            result[values_dir.name] = values_dir
    return result


def main() -> int:
    problems: list[str] = []
    modules_checked = 0

    for module in module_dirs():
        locales = locale_values_dirs(module)
        if not locales:
            continue
        if "values" not in locales:
            problems.append(f"{module.name}: has locale strings but no default values/strings.xml")
            continue
        modules_checked += 1
        default_names = extract_names(locales["values"] / "strings.xml")
        if not default_names:
            problems.append(f"{module.name}/values: strings.xml declares no resources")
        for locale in sorted(locales):
            if locale == "values":
                continue
            problems.append(
                f"{module.name}/{locale}: locale strings.xml must not exist (English-only app)"
            )

    if problems:
        for problem in problems:
            print(f"FAIL: {problem}")
        print(f"check_strings: {len(problems)} problem(s) in {modules_checked} module(s)")
        return 1

    print(f"check_strings: OK ({modules_checked} module(s) checked, English-only)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
