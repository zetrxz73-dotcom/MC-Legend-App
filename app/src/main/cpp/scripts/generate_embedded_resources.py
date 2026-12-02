#!/usr/bin/env python3
"""Build Bridger's host-side bin2cpp utility and generate embedded data sources."""
from __future__ import annotations

import argparse
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

RESOURCES = [
    ("data/java-26.3_bedrock-26.50.brmap", "brmap_java_26_3_bedrock_26_50"),
    ("data/bedrock-upgrade.nbt", "bedrock_upgrade_nbt"),
    ("data/java-targets.nbt", "java_targets_nbt"),
    ("data/bedrock-targets.nbt", "bedrock_targets_nbt"),
    ("data/bedrock-entities.nbt", "bedrock_entities_nbt"),
]


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--bridger-root", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()

    root = args.bridger_root.resolve()
    output = args.output.resolve()
    tool_candidates = list(root.rglob("bin2cpp.cpp"))
    if len(tool_candidates) != 1:
        print(f"Expected exactly one bin2cpp.cpp, found {len(tool_candidates)}", file=sys.stderr)
        return 2
    tool_source = tool_candidates[0]

    for relative, _symbol in RESOURCES:
        if not (root / "src/translate" / relative).is_file():
            print(f"Missing Bridger resource: {relative}", file=sys.stderr)
            return 2

    cxx = os.environ.get("CXX", "c++")
    output.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="minehub-bin2cpp-") as temp_dir:
        tool = Path(temp_dir) / "bin2cpp-host"
        command = [cxx, "-std=c++20", "-O2", "-I", str(root / "src/core/include"), str(tool_source), "-o", str(tool)]
        subprocess.run(command, check=True)
        for relative, symbol in RESOURCES:
            source = root / "src/translate" / relative
            destination = output / f"{symbol}.cpp"
            subprocess.run([str(tool), str(source), str(destination), symbol], check=True)
            print(f"Generated {destination.name}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
