"""Generates the per-wood resources of Firma Fins: item models, recipes, lang, tags and all textures.

Usage: python tools/gen_resources.py <tfc.jar> <afc.jar> <beneath.jar>

Only the colours of each wood are read from the three jars (the planks texture's shades, sorted by brightness);
every texture is drawn here from scratch: the item icon (a pair of flippers seen from above) and the worn texture
(64 x 32, laid out for client/FlipperModel).
"""
import io, json, pathlib, sys, zipfile

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
A = RES / "assets/firmafins"
D = RES / "data/firmafins"

TFC = ["acacia", "ash", "aspen", "birch", "blackwood", "chestnut", "douglas_fir", "hickory", "kapok", "mangrove", "maple",
       "oak", "palm", "pine", "rosewood", "sequoia", "spruce", "sycamore", "white_cedar", "willow"]
AFC = ["araucaria", "baobab", "beech", "cypress", "eucalyptus", "fig", "ginkgo", "hevea", "ipe", "ironwood", "mahoe",
       "mahogany", "teak", "tualang"]
BENEATH = ["crimson", "warped"]
WOODS = [(w, "tfc") for w in TFC] + [(w, "afc") for w in AFC] + [(w, "beneath") for w in BENEATH]

# Leather and glue colours (drawn, not sampled).
LEATHER = [(62, 38, 22), (92, 58, 33), (122, 80, 46), (150, 104, 62)]
STITCH = (196, 170, 120)


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def palette(jars, mod, wood):
    """Five shades, dark to light, from the wood's planks texture."""
    z = jars[mod]
    img = Image.open(io.BytesIO(z.read(f"assets/{mod}/textures/block/wood/planks/{wood}.png"))).convert("RGBA")
    px = [p[:3] for p in img.getdata() if p[3] > 200]
    px.sort(key=lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2])
    n = len(px)
    # skip the outline pixels at the very dark end
    picks = [px[int(n * f)] for f in (0.12, 0.3, 0.5, 0.7, 0.9)]
    return picks


def grain(x, y, seed):
    """0..1 grain value: streaks along y, wobbling a little."""
    h = (x * 7349 + (y // 3) * 131 + seed * 977) & 0xFFFF
    streak = ((x + (h % 3 == 0)) % 3)
    return [0.35, 0.6, 0.85][streak]


def shade(pal, v):
    i = max(0, min(len(pal) - 1, int(v * (len(pal) - 1) + 0.5)))
    return pal[i] + (255,)


FIN = [
    # toe at the top: a long wooden blade with raised ribs, flared at the toe, ending in a small leather foot pocket
    "OO O OO",
    "OLWLWLO",
    "OWLWLWO",
    "OLWRWLO",
    "OWLRLWO",
    " OWRWO ",
    " OLRLO ",
    " OWRWO ",
    " OLRLO ",
    " OWRWO ",
    " SsssS ",
    " sDDDs ",
    " sDDDs ",
    " SsTsS ",
    "  SSS  ",
]


def item_icon(pal, seed):
    """16 x 16: a pair of flippers side by side, toes up. Drawn from the FIN template, the right one a row lower."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = img.load()
    colours = {
        "O": shade(pal, 0.0), "W": shade(pal, 0.5), "L": shade(pal, 0.75), "R": shade(pal, 1.0),
        "S": LEATHER[0] + (255,), "s": LEATHER[2] + (255,), "D": (34, 22, 14, 255), "T": STITCH + (255,),
    }
    for x0, y0 in ((0, 0), (9, 1)):
        for y, row in enumerate(FIN):
            for x, ch in enumerate(row):
                if ch != " ":
                    p[x0 + x, y0 + y] = colours[ch]
    return img


def slot_icon():
    """16 x 16 empty-slot icon in Curios' style: a flat grey silhouette of one flipper."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = img.load()
    for y, row in enumerate(FIN):
        for x, ch in enumerate(row):
            if ch != " " and ch != "D":
                p[4 + x, y] = (85, 85, 85, 255)
    return img


def cube_faces(u, v, w, h, d):
    """Texture rectangles (x0, y0, x1, y1) of a model cube, by face name."""
    return {
        "top": (u + d, v, u + d + w, v + d),
        "bottom": (u + d + w, v, u + d + 2 * w, v + d),
        "east": (u, v + d, u + d, v + d + h),
        "north": (u + d, v + d, u + d + w, v + d + h),
        "west": (u + d + w, v + d, u + 2 * d + w, v + d + h),
        "south": (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
    }


def worn_texture(pal, seed):
    """64 x 32 armour texture for FlipperModel: blade at 0,0 (7x1x6), sole at 0,8 (5x1x8), strap at 32,0 (4x2x4)."""
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    p = img.load()

    def wood_rect(r, darker=0.0, outline=True):
        x0, y0, x1, y1 = r
        for x in range(x0, x1):
            for y in range(y0, y1):
                edge = outline and (x in (x0, x1 - 1) or y in (y0, y1 - 1))
                v = 0.15 if edge else grain(x, y, seed) - darker
                p[x, y] = shade(pal, max(0.0, v))

    for (u, v, w, h, d) in ((0, 0, 7, 1, 6), (0, 8, 5, 1, 8)):
        f = cube_faces(u, v, w, h, d)
        wood_rect(f["top"])
        wood_rect(f["bottom"], darker=0.25)
        for side in ("east", "north", "west", "south"):
            wood_rect(f[side], darker=0.3, outline=False)
    # blade top: a carved ridge down the middle (toe at the low v rows since -z is the toe)
    fx0, fy0, fx1, fy1 = cube_faces(0, 0, 7, 1, 6)["top"]
    for y in range(fy0 + 1, fy1 - 1):
        p[fx0 + 3, y] = shade(pal, 1.0)
    # sole top: leather pad where the foot rests (back half of the sole)
    sx0, sy0, sx1, sy1 = cube_faces(0, 8, 5, 1, 8)["top"]
    for x in range(sx0 + 1, sx1 - 1):
        for y in range(sy0 + 4, sy1 - 1):
            p[x, y] = LEATHER[1] + (255,)
    # strap: leather all round, with a stitch line and a darker lower edge
    f = cube_faces(32, 0, 4, 2, 4)
    for name, (x0, y0, x1, y1) in f.items():
        for x in range(x0, x1):
            for y in range(y0, y1):
                c = LEATHER[2] if y == y0 else LEATHER[1]
                if name in ("top", "bottom"):
                    c = LEATHER[0]
                p[x, y] = c + (255,)
        if name in ("north", "south", "east", "west"):
            for x in range(x0, x1, 2):
                p[x, y0] = STITCH + (255,)
    return img


def title(w):
    return " ".join(s.capitalize() for s in w.split("_"))


def main():
    jars = {m: zipfile.ZipFile(j) for m, j in zip(("tfc", "afc", "beneath"), sys.argv[1:4])}
    lang = {
        "itemGroup.firmafins": "Firma Fins",
        "tooltip.firmafins.swim": "Swimming +%s%%",
        "tooltip.firmafins.wade": "Walking or paddling in water +%s%%",
        "subtitles.firmafins.step.slap": "Flippers slap",
        "subtitles.firmafins.step.flap": "Flippers flap",
        "firmafins.info.flippers.wear": "Flippers wear slowly while you swim, and break when worn out.",
        "firmafins.info.flippers.repair": "Mend them in a crafting grid with lumber. Each lumber restores %s durability.",
        "tag.item.firmafins.flippers": "Flippers",
        "tag.item.firmafins.flipper_repair": "Flipper Repair Materials",
        "tooltip.firmafins.river": "River currents do not push you",
        "tooltip.firmafins.land": "Walking on land -%s%%",
        "tooltip.firmafins.worn.boots": "Worn in the boots slot",
        "tooltip.firmafins.worn.curios": "Worn in the feet slot",
        "tooltip.firmafins.worn.both": "Worn in the boots or feet slot",
        "curios.identifier.feet": "Feet",
    }
    all_items = []
    for seed, (wood, mod) in enumerate(WOODS):
        item = f"{wood}_flippers"
        all_items.append(f"firmafins:{item}")
        lang[f"item.firmafins.{item}"] = f"{title(wood)} Flippers"
        write(A / f"models/item/{item}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"firmafins:item/{item}"}})
        pal = palette(jars, mod, wood)
        (A / "textures/item").mkdir(parents=True, exist_ok=True)
        (A / "textures/models/armor").mkdir(parents=True, exist_ok=True)
        (A / "textures/slot").mkdir(parents=True, exist_ok=True)
        item_icon(pal, seed).save(A / f"textures/item/{item}.png")
        worn_texture(pal, seed).save(A / f"textures/models/armor/{item}.png")

        recipe = {}
        if mod != "tfc":
            recipe["neoforge:conditions"] = [{"type": "neoforge:mod_loaded", "modid": mod}]
        recipe.update({
            "type": "tfc:advanced_shaped_crafting",
            "category": "equipment",
            "pattern": ["LKL", "HGH", "L L"],
            "key": {
                "L": {"item": f"{mod}:wood/lumber/{wood}"},
                "K": {"tag": "c:tools/knife"},
                "H": {"item": "minecraft:leather"},
                "G": {"item": "tfc:glue"},
            },
            "input_row": 0,
            "input_column": 1,
            "remainder": {"modifiers": [{"type": "tfc:damage_crafting_remainder"}]},
            "result": {"count": 1, "id": f"firmafins:{item}"},
        })
        write(D / f"recipe/{item}.json", recipe)

    write(RES / "assets/firmafins/lang/en_us.json", lang)
    write(D / "tags/item/flippers.json", {"values": all_items})
    write(D / "tags/item/flipper_repair.json", {"values": ["#tfc:lumber"]})
    write(RES / "data/curios/tags/item/feet.json", {"values": all_items})
    # Curios 9 has no feet slot of its own: define it (other mods' feet.json files merge with this one) and give it to players
    write(D / "curios/slots/feet.json", {"order": 190, "icon": "firmafins:slot/empty_feet_slot", "validators": ["curios:tag"]})
    write(D / "curios/entities/flippers.json", {"entities": ["player"], "slots": ["feet"]})
    slot_icon().save(A / "textures/slot/empty_feet_slot.png")
    write(D / "recipe/flipper_repair.json", {"type": "firmafins:flipper_repair", "category": "equipment"})
    write(D / "tfc/item_size/flippers.json", {"ingredient": {"tag": "firmafins:flippers"}, "size": "large", "weight": "light"})
    print(len(WOODS), "woods")


if __name__ == "__main__":
    main()
