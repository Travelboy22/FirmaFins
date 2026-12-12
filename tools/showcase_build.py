"""Writes data/firmafins_showcase/function/build.mcfunction for the Firma Fins showcase world.

Usage: python showcase_build.py <out.mcfunction> [x0 y0 z0]
x0, z0 is the north-west corner of the site and y0 the ground level players stand on.
The showcase world (a superflat world) uses the default, 0 -50 0. Rebuild in game with /function firmafins_showcase:build.
"""
import json, sys, pathlib

out = pathlib.Path(sys.argv[1])
X0, Y0, Z0 = (int(v) for v in sys.argv[2:5]) if len(sys.argv) >= 5 else (0, -50, 0)

FRESH = "minecraft:water"
SALT = "tfc:fluid/salt_water"
RIVER = "tfc:fluid/river_water"

L = []
def c(cmd):
    L.append(cmd)

def P(x, y, z):
    return f"{X0 + x} {Y0 + y} {Z0 + z}"

def fill(x1, y1, z1, x2, y2, z2, block):
    c(f"fill {P(x1, y1, z1)} {P(x2, y2, z2)} {block}")

def snbt_json(text):
    j = json.dumps(text)
    return '"' + j.replace('\\', '\\\\').replace('"', '\\"') + '"'

def sign(x, z, lines, rot=8):
    lines = (list(lines) + ["", "", "", ""])[:4]  # a sign needs exactly four lines or it loads blank
    msgs = ",".join(snbt_json(t) for t in lines)
    c(f"setblock {P(x, 0, z)} minecraft:oak_sign[rotation={rot}]{{front_text:{{messages:[{msgs}]}}}}")

# Site: x -4..40, z -16..70. Ground is y-1, players stand on y 0.
W0, W1, N0, N1 = -4, 40, -16, 70
c("# Firma Fins showcase. Rebuild with /function firmafins_showcase:build")
c(f"kill @e[type=!minecraft:player,x={X0 + W0},y={Y0 - 10},z={Z0 + N0},dx={W1 - W0},dy=40,dz={N1 - N0}]")
for z in range(N0, N1 + 1, 20):
    z2 = min(z + 19, N1)
    for y in range(0, 21, 10):
        fill(W0, y, z, W1, y + 9, z2, "minecraft:air")
    fill(W0, -10, z, W1, -6, z2, "tfc:rock/raw/granite")
    fill(W0, -5, z, W1, -2, z2, "tfc:dirt/mollisol")
    fill(W0, -1, z, W1, -1, z2, "tfc:grass/mollisol")

def lane(x1, x2, water, bed, z1=0, z2=60):
    """A long swimming lane, four deep, its surface one block below the bank."""
    fill(x1, -6, z1, x2, -6, z2, bed)
    for z in range(z1, z2 + 1, 30):
        fill(x1, -5, z, x2, -2, min(z + 29, z2), water)
        fill(x1, -1, z, x2, -1, min(z + 29, z2), "minecraft:air")

# Three race lanes side by side: fresh, salt and river water.
lane(0, 4, FRESH, "tfc:sand/brown")
lane(10, 14, SALT, "tfc:sand/yellow")
lane(20, 24, RIVER + "[flow=s]", "tfc:rock/gravel/granite")
# Distance markers every 10 blocks along the lanes.
for z in range(0, 61, 10):
    for x in (-1, 5, 9, 15, 19, 25):
        c(f"setblock {P(x, -1, z)} tfc:wood/planks/oak")
# A dry running track beside them for the land penalty.
fill(30, -1, 0, 34, -1, 60, "tfc:rock/smooth/granite")

sign(2, -2, ["Fresh water", "Ctrl + W to", "swim: flippers", "help most"])
sign(12, -2, ["Salt water", "Flippers work", "in the sea too"])
sign(22, -2, ["River water", "With flippers", "the current", "won't push you"])
sign(32, -2, ["Dry track", "Flippers are", "clumsy on land"])

# Spawn corner: a chest of flippers for every TFC wood, materials, a workbench and the field guide.
woods = ["acacia", "ash", "aspen", "birch", "blackwood", "chestnut", "douglas_fir", "hickory", "kapok", "mangrove",
         "maple", "oak", "palm", "pine", "rosewood", "sequoia", "spruce", "sycamore", "white_cedar", "willow"]
items = [(f"firmafins:{w}_flippers", 1, "") for w in woods]
parts = [f'{{Slot:{i}b,id:"{id_}",count:{n}{extra}}}' for i, (id_, n, extra) in enumerate(items)]
c(f"setblock {P(14, 0, -14)} minecraft:chest[facing=south]{{Items:[{','.join(parts)}]}}")
mats = [
    ("tfc:wood/lumber/oak", 16, ""),
    ("minecraft:leather", 8, ""),
    ("tfc:glue", 4, ""),
    ("tfc:metal/knife/copper", 1, ""),
    ("firmafins:oak_flippers", 1, ',components:{"minecraft:damage":250}'),
    ("tfc:wood/lumber/birch", 8, ""),
]
parts = [f'{{Slot:{i}b,id:"{id_}",count:{n}{extra}}}' for i, (id_, n, extra) in enumerate(mats)]
c(f"setblock {P(18, 0, -14)} minecraft:chest[facing=south]{{Items:[{','.join(parts)}]}}")
guide = '{id:"patchouli:guide_book",count:1,components:{"patchouli:book":"tfc:field_guide"}}'
c(f"setblock {P(20, 0, -14)} minecraft:lectern[facing=south,has_book=true]{{Book:{guide}}}")
c(f"setblock {P(16, 0, -14)} tfc:wood/workbench/oak")
sign(14, -13, ["Flippers", "One pair for", "every wood"], rot=0)
sign(18, -13, ["Make and mend", "Worn pair: add", "lumber in a grid"], rot=0)
sign(20, -13, ["Field guide:", "Crafting,", "Wooden Flippers"], rot=0)

# No water breathing: flippers do not let you breathe, so the lanes show normal drowning.
c("effect clear @a minecraft:water_breathing")
c("gamerule doMobSpawning false")
c("gamerule doWeatherCycle false")
c("weather clear")
c(f"setworldspawn {P(16, 0, -10)}")
c(f"tp @a {P(16, 0, -10)} 0 10")
c('tellraw @a {"text":"Firma Fins showcase built. Flippers in the chest; swim the lanes with and without them."}')

out.parent.mkdir(parents=True, exist_ok=True)
out.write_text("\n".join(L) + "\n", encoding="utf-8")
print(len(L), "commands")
