#!/usr/bin/env python3
"""Records and reads CPU profiles of the catalog on iOS. See docs/ios-performance.md.

Usage:
  python3 tools/profile_ios.py record --device <simulator name or UDID> [--seconds 15] [--out build/profiles/run.trace]
      Attaches the Time Profiler to the running catalog on a simulator, then prints the summary. Use the app while it records.
  python3 tools/profile_ios.py summary <file.trace> [--find WORD ...]
      Prints where the time went: CPU per thread, the busiest functions and who called them, and the total time of the
      stacks that contain each WORD (for example DropShadowPainter or Recomposer).

On an iPhone, record with Xcode instead: Product > Profile, Time Profiler, then pass the saved .trace to `summary`.
"""
import argparse
import pathlib
import re
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from collections import Counter

ROOT = pathlib.Path(__file__).resolve().parent.parent
BUNDLE = "io.baseui.catalog"


def run(*args):
    return subprocess.run(args, check=True, capture_output=True, text=True).stdout


def simulator_pid(device):
    listing = run("xcrun", "simctl", "spawn", device, "launchctl", "list")
    for line in listing.splitlines():
        if f"UIKitApplication:{BUNDLE}[" in line:
            return line.split()[0]
    sys.exit(f"The catalog does not run on {device}. Start it first, for example: xcrun simctl launch {device} {BUNDLE}")


def record(device, seconds, out):
    out.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["rm", "-rf", str(out)], check=True)
    pid = simulator_pid(device)
    print(f"Recording {seconds} s of pid {pid} on {device}. Use the app now.", flush=True)
    subprocess.run(
        ["xcrun", "xctrace", "record", "--template", "Time Profiler", "--device", device, "--attach", pid,
         "--time-limit", f"{seconds}s", "--output", str(out)],
        check=True, stdout=subprocess.DEVNULL,
    )
    print(f"Saved {out}\n")
    return out


def rows(trace):
    with tempfile.NamedTemporaryFile(suffix=".xml") as xml:
        subprocess.run(
            ["xcrun", "xctrace", "export", "--input", str(trace), "--xpath",
             '/trace-toc/run[@number="1"]/data/table[@schema="time-profile"]'],
            check=True, stdout=xml, stderr=subprocess.DEVNULL,
        )
        root = ET.parse(xml.name).getroot()
    # The export writes each thread, frame and weight once with an id, and refers to it later with ref.
    known = {el.get("id"): el for el in root.iter() if el.get("id") is not None and el.get("ref") is None}

    def resolve(el):
        return known.get(el.get("ref"), el) if el is not None and el.get("ref") else el

    for row in root.iter("row"):
        stack = resolve(row.find("tagged-backtrace"))
        if stack is None:
            stack = resolve(row.find("backtrace"))
        if stack is None:
            continue
        frames = [resolve(f).get("name", "?") for f in stack.findall("frame")]
        thread = resolve(row.find("thread")).get("fmt", "?")
        weight = resolve(row.find("weight"))
        nanos = int(weight.text) if weight is not None and weight.text else 1_000_000
        yield ("Main Thread" if "Main Thread" in thread else re.sub(r" \(.*", "", thread)), frames, nanos


def summary(trace, words):
    threads, own, callers, found = Counter(), Counter(), {}, Counter()
    for thread, frames, nanos in rows(trace):
        if not frames:
            continue
        threads[thread] += nanos
        own[(thread, frames[0])] += nanos
        # The nearest Kotlin function that led there, and the nearest one of this library, say who asked for the work.
        kotlin = next((f for f in frames if f.startswith("kfun:")), None)
        ours = next((f for f in frames if f.startswith("kfun:io.baseui.")), None)
        if kotlin:
            path = kotlin if ours in (None, kotlin) else f"{ours[:60]} … {kotlin}"
            callers.setdefault((thread, frames[0]), Counter())[path] += nanos
        for word in words:
            if any(word in f for f in frames):
                found[(thread, word)] += nanos
    ms = lambda n: f"{n / 1e6:8.0f} ms"
    print(f"CPU time sampled: {sum(threads.values()) / 1e6:.0f} ms\n\nBy thread")
    for thread, n in threads.most_common(6):
        print(f"{ms(n)}  {thread}")
    print("\nBusiest functions, and the Kotlin code that led there")
    for (thread, frame), n in own.most_common(12):
        print(f"{ms(n)}  [{thread[:20]}] {frame[:100]}")
        best = callers.get((thread, frame))
        if best:
            print(f"{'':13}via {best.most_common(1)[0][0][:110]}")
    if words:
        print("\nStacks that contain")
        for word in words:
            for thread in threads:
                if found[(thread, word)]:
                    print(f"{ms(found[(thread, word)])}  [{thread[:20]}] {word}")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest="command", required=True)
    rec = commands.add_parser("record")
    rec.add_argument("--device", required=True)
    rec.add_argument("--seconds", type=int, default=15)
    rec.add_argument("--out", type=pathlib.Path, default=ROOT / "build/profiles/run.trace")
    rec.add_argument("--find", nargs="*", default=[])
    read = commands.add_parser("summary")
    read.add_argument("trace", type=pathlib.Path)
    read.add_argument("--find", nargs="*", default=[])
    args = parser.parse_args()
    trace = record(args.device, args.seconds, args.out) if args.command == "record" else args.trace
    summary(trace, args.find)


if __name__ == "__main__":
    main()
