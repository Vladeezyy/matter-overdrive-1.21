#!/usr/bin/env python3
"""Block states and models of the connected blocks (tritanium glass, holo sign).

The 1.7.10 textures are 4x4 sheets of 16x16 tiles (IconConnectedTexture). Column by the left/right neighbours and row by
the above/below ones: 0 = none, 1 = only right/below, 2 = both, 3 = only left/above.
Run after gen_resources.py, which writes the unconnected versions of these files.
"""
import json
from itertools import product
from pathlib import Path

A = Path(__file__).resolve().parent.parent / "common/src/main/resources/assets/matteroverdrive"
MOD = "matteroverdrive"


def w(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tile(before, after):
    return 2 if before and after else 1 if after else 3 if before else 0


def uv(up, down, left, right):
    x, y = tile(left, right) * 4, tile(up, down) * 4
    return [x, y, x + 4, y + 4]


def prop(value):
    return str(value).lower()


# Above, below, left and right of every face as its texture is drawn (vanilla default UVs).
SIDES = {
    "down": ("south", "north", "west", "east"),
    "up": ("north", "south", "west", "east"),
    "north": ("up", "down", "east", "west"),
    "south": ("up", "down", "west", "east"),
    "west": ("up", "down", "north", "south"),
    "east": ("up", "down", "south", "north"),
}
DIRECTIONS = list(SIDES)

variants = {}
for i, bits in enumerate(product((False, True), repeat=6)):
    connected = dict(zip(DIRECTIONS, bits))
    # a face towards another glass is never drawn (skipRendering)
    faces = {face: {"uv": uv(*(connected[s] for s in sides)), "texture": "#all", "cullface": face}
             for face, sides in SIDES.items() if i == 0 or not connected[face]}
    name = "force_glass" if i == 0 else f"force_glass/{i}"
    model = {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
             "textures": {"all": f"{MOD}:block/force_glass", "particle": f"{MOD}:block/force_glass"}}
    if faces:
        model["elements"] = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]
    else:
        model["elements"] = []
    w(A / f"models/block/{name}.json", model)
    variants[",".join(f"{d}={prop(connected[d])}" for d in sorted(DIRECTIONS))] = {"model": f"{MOD}:block/{name}"}
w(A / "blockstates/force_glass.json", {"variants": variants})

variants = {}
for i, (up, down, left, right) in enumerate(product((False, True), repeat=4)):
    name = "holo_sign" if i == 0 else f"holo_sign/{i}"
    w(A / f"models/block/{name}.json", {
        "parent": "minecraft:block/block", "render_type": "minecraft:translucent",
        "textures": {"front": f"{MOD}:block/holo_monitor", "side": f"{MOD}:block/base", "particle": f"{MOD}:block/base"},
        "elements": [{"from": [0, 0, 14], "to": [16, 16, 16], "faces": {
            "north": {"uv": uv(up, down, left, right), "texture": "#front"},
            "south": {"texture": "#side", "cullface": "south"},
            "east": {"uv": [0, 0, 2, 16], "texture": "#side"}, "west": {"uv": [14, 0, 16, 16], "texture": "#side"},
            "up": {"uv": [0, 14, 16, 16], "texture": "#side"}, "down": {"uv": [0, 0, 16, 2], "texture": "#side"}}}]})
    for facing, y in {"north": 0, "east": 90, "south": 180, "west": 270}.items():
        variant = {"model": f"{MOD}:block/{name}"}
        if y:
            variant["y"] = y
        variants[f"down={prop(down)},facing={facing},left={prop(left)},right={prop(right)},up={prop(up)}"] = variant
w(A / "blockstates/holo_sign.json", {"variants": variants})
