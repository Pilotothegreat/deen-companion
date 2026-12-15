#!/usr/bin/env python3
"""Keeps the licence header on every Kotlin source file.

    scripts/repo/check_headers.py          report files without the header (exit 1)
    scripts/repo/check_headers.py --fix    add it
"""
import subprocess, sys, pathlib

HEADER = (
    "// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.\n"
    "// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.\n"
)
MARK = "Source-available for non-commercial use only."

root = pathlib.Path(subprocess.check_output(["git", "rev-parse", "--show-toplevel"], text=True).strip())
files = [root / f for f in subprocess.check_output(["git", "ls-files", "*.kt", "*.kts"], cwd=root, text=True).split()]
missing = [f for f in files if MARK not in f.read_text(encoding="utf-8")[:400]]

if "--fix" in sys.argv:
    for f in missing:
        f.write_text(HEADER + f.read_text(encoding="utf-8"), encoding="utf-8")
    print(f"added the header to {len(missing)} files")
elif missing:
    print("missing the licence header (run scripts/repo/check_headers.py --fix):")
    print("\n".join(str(f.relative_to(root)) for f in missing))
    sys.exit(1)
else:
    print(f"all {len(files)} Kotlin files carry the licence header")
