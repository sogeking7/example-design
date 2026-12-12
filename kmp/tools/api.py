#!/usr/bin/env python3
"""Prints the public API of :base-ui, one block per source file. Used to keep docs/ in step with the code.

Usage: python3 tools/api.py [File ...]     e.g. python3 tools/api.py Button Sheet
"""
import pathlib
import re
import sys

SRC = pathlib.Path(__file__).resolve().parent.parent / "base-ui/src/commonMain/kotlin/io/baseui"
DECL = re.compile(r"^( *)public (?:(?:abstract|sealed|data|enum|value|inline|open|override|const|operator|infix|expect|actual|fun|annotation|suspend|lateinit) )*(?:class|interface|object|fun|val|var|typealias)\b")


def declarations(text):
    """Yields (indent, kdoc, signature) of each public declaration."""
    lines = text.split("\n")
    for i, line in enumerate(lines):
        match = DECL.match(line)
        if not match:
            continue
        signature, depth, j = "", 0, i
        while j < len(lines):
            signature += lines[j] + "\n"
            depth += lines[j].count("(") - lines[j].count(")")
            if depth <= 0:
                break
            j += 1
        # Without the body: everything after the closing parenthesis and the return type.
        signature = re.sub(r"\s*(\{\s*|=\s*.*)?$", "", signature.rstrip())
        k = i - 1
        while k >= 0 and lines[k].strip().startswith("@"):
            k -= 1
        doc = []
        if k >= 0 and lines[k].strip().endswith("*/"):
            while k >= 0:
                doc.insert(0, lines[k].strip())
                if lines[k].strip().startswith("/**"):
                    break
                k -= 1
        yield len(match[1]), doc, signature


def main():
    wanted = {name.removesuffix(".kt").lower() for name in sys.argv[1:]}
    for path in sorted(SRC.rglob("*.kt")):
        if wanted and path.stem.lower() not in wanted:
            continue
        found = list(declarations(path.read_text()))
        if not found:
            continue
        print(f"\n===== {path.relative_to(SRC)} =====")
        for indent, doc, signature in found:
            for line in doc:
                print(" " * indent + line)
            print(signature)


if __name__ == "__main__":
    main()
