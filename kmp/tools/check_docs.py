#!/usr/bin/env python3
"""Checks docs/: compiles every Kotlin sample against :base-ui and looks for dead links and unknown names.

Usage: python3 tools/check_docs.py [docs/components/button.md ...]      (no arguments: all guides)

A sample is the body of a @Composable function. Put the comment `// top level` in it when it declares functions instead. Icons and common packages are imported for you. Mark a block that is
not meant to compile as ```kotlin no-check.
"""
import fcntl
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "build/doc-samples"
IMPORTS = """import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.composables.icons.materialsymbols.MaterialSymbols
import io.baseui.components.*
import io.baseui.components.Text
import io.baseui.theme.*
import kotlinx.coroutines.*
import kotlinx.datetime.*
"""


def samples(path):
    text = path.read_text()
    for match in re.finditer(r"^```kotlin([^\n]*)\n(.*?)^```", text, re.M | re.S):
        if "no-check" not in match[1]:
            yield text[: match.start()].count("\n") + 2, match[2]


def main():
    guides = [pathlib.Path(a).resolve() for a in sys.argv[1:]] or sorted((ROOT / "docs").rglob("*.md"))
    problems = []
    OUT.mkdir(parents=True, exist_ok=True)
    tag = "all" if len(sys.argv) == 1 else re.sub(r"\W+", "_", "_".join(g.stem for g in guides))[:60]
    folder = OUT / tag
    folder.mkdir(exist_ok=True)
    for old in folder.glob("*.kt"):
        old.unlink()
    count = 0
    for guide in guides:
        text = guide.read_text()
        for link in re.findall(r"\]\((?!https?:|#|mailto:)([^)#\s]+)", text):
            if not (guide.parent / link).exists():
                problems.append(f"{guide.relative_to(ROOT)}: dead link {link}")
        for line, code in samples(guide):
            count += 1
            name = f"{re.sub(r'[^A-Za-z0-9]', '_', guide.parent.name + '_' + guide.stem)}_{line}"
            icons = "".join(
                f"import com.composables.icons.materialsymbols.{'roundedfilled' if style == 'RoundedFilled' else 'rounded'}.{icon}\n"
                for style, icon in sorted(set(re.findall(r"MaterialSymbols\.(RoundedFilled|Rounded)\.(\w+)", code)))
            )
            own = "".join(re.findall(r"^import [^\n]+\n", code, re.M))
            code = re.sub(r"^import [^\n]+\n", "", code, flags=re.M)
            body = code if "// top level" in code else f"@Composable\nprivate fun Sample() {{\n{code}}}\n"
            (folder / f"{name}.kt").write_text(
                f'@file:Suppress("ALL")\n// {guide.relative_to(ROOT)}:{line}\npackage docs.{name}\n\n{IMPORTS}{icons}{own}\n{body}'
            )
    if count:
        lock = open(OUT / ".lock", "w")
        fcntl.flock(lock, fcntl.LOCK_EX)  # one Gradle build at a time
        run = subprocess.run(
            ["./gradlew", ":catalog:shared:compileTestKotlinJvm", f"-PdocSamples={folder}", "-q", "--console=plain"],
            cwd=ROOT, capture_output=True, text=True,
        )
        errors = [l for l in (run.stdout + run.stderr).splitlines() if l.startswith("e:")]
        problems += [re.sub(r"file://\S*/", "", e) for e in errors]
        if run.returncode and not errors:
            problems.append((run.stdout + run.stderr)[-1500:])
    print("\n".join(problems) or "No problems", f"\n{len(guides)} guides, {count} samples, {len(problems)} problems")
    sys.exit(bool(problems))


if __name__ == "__main__":
    main()
