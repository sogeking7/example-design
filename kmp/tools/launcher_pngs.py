"""Draws the catalog's Android launcher PNGs (mipmap-*/ic_launcher*.png, used on Android 7) again from the mark.

Run it after a change to catalog/brand/ushu-mark.svg:  python3 tools/launcher_pngs.py
It needs Pillow. The mark goes on the orange #FA873F of ic_launcher_background.xml, laid out as the adaptive icon has it
(the 300 box at 717 of a 1024 side, moved 7 left and 53 down). Each PNG keeps its own outline: the new picture takes
the alpha of the file it replaces, so the rounded square and the circle stay as they are.
"""
import re
from pathlib import Path

from PIL import Image, ImageDraw

KMP = Path(__file__).resolve().parent.parent
MARK = KMP / "catalog/brand/ushu-mark.svg"
RES = KMP / "catalog/androidApp/src/main/res"
ORANGE = (0xFA, 0x87, 0x3F)
SUPERSAMPLE = 8


def subpaths(d):
    """The subpaths of an SVG path in absolute M, L, H, V, C and Z commands, the curves cut into 32 lines each."""
    tokens = re.findall(r"[MLHVCZ]|-?\d*\.?\d+", d)
    out, i, x, y = [], 0, 0.0, 0.0
    while i < len(tokens):
        t = tokens[i]
        i += 1
        if t == "M":
            x, y = float(tokens[i]), float(tokens[i + 1])
            i += 2
            out.append([(x, y)])
        elif t == "L":
            x, y = float(tokens[i]), float(tokens[i + 1])
            i += 2
            out[-1].append((x, y))
        elif t == "H":
            x = float(tokens[i])
            i += 1
            out[-1].append((x, y))
        elif t == "V":
            y = float(tokens[i])
            i += 1
            out[-1].append((x, y))
        elif t == "C":
            c = [float(v) for v in tokens[i:i + 6]]
            i += 6
            for k in range(1, 33):
                s = k / 32
                w = ((1 - s) ** 3, 3 * (1 - s) ** 2 * s, 3 * (1 - s) * s * s, s ** 3)
                out[-1].append((w[0] * x + w[1] * c[0] + w[2] * c[2] + w[3] * c[4],
                                w[0] * y + w[1] * c[1] + w[2] * c[3] + w[3] * c[5]))
            x, y = c[4], c[5]
        elif t != "Z":
            raise ValueError(f"unsupported path command {t}")
    return out


def draw(size, paths):
    big = size * SUPERSAMPLE
    scale = big / 1024
    place = lambda pts: [((146.5 + 2.39 * px) * scale, (206.5 + 2.39 * py) * scale) for px, py in pts]
    mark = Image.new("L", (big, big), 0)
    pen = ImageDraw.Draw(mark)
    for d, even_odd in paths:
        parts = subpaths(d)
        pen.polygon(place(parts[0]), fill=255)
        # In the mark, the later subpaths of an even-odd path are holes inside the first one.
        for part in parts[1:]:
            pen.polygon(place(part), fill=0 if even_odd else 255)
    picture = Image.new("RGB", (big, big), ORANGE)
    picture.paste((0, 0, 0), (0, 0), mark)
    return picture.resize((size, size), Image.BOX)


def main():
    svg = MARK.read_text()
    paths = [(m.group(1), 'fill-rule="evenodd"' in m.group(0)) for m in re.finditer(r'<path d="([^"]+)"[^>]*>', svg)]
    for png in sorted(RES.glob("mipmap-*/ic_launcher*.png")):
        old = Image.open(png).convert("RGBA")
        new = draw(old.size[0], paths)
        new.putalpha(old.getchannel("A"))
        new.save(png, optimize=True)
        print(png.relative_to(KMP))


if __name__ == "__main__":
    main()
