# Firma Fins 1.1.2 (NeoForge 1.21.1)

## New

- EMI and JEI support (both optional). The repair recipe `firmafins:flipper_repair` is a special recipe the viewers cannot list, so each pair gets a worked crafting example (worn flippers plus two lumber gives the mended pair, using the live `repairPerLumber` value) and an info page on wear and repair. Pairs of woods whose mod is missing (AFC, Beneath) are left out. The JEI plugin registers nothing when EMI is installed, so EMI does not show everything twice through JEMI.

# Firma Fins 1.1.1 (NeoForge 1.21.1)

## Changed

- New footstep sounds. Hard ground (stone, tiles, wood) now gets a wet slap; soft ground (dirt, grass, sand, gravel) a soft, low flap. The 1.1.0 sounds were built from ringing tones and gentle filters and came out bright and jingly. The new ones are filtered noise only, with 24 dB per octave filters, so nothing rings or hisses.
- Sound event `firmafins:step.clack` is replaced by `firmafins:step.flap`; `firmafins:step.slap` now belongs to hard ground. Subtitles "Flippers slap" and "Flippers flap".

# Firma Fins 1.1.0 (NeoForge 1.21.1)

## New

- Flipper footsteps: walking in flippers plays a slap on soft ground and a clack on hard ground, after the block's own step sound. Soft is anything in `#minecraft:mineable/shovel` (dirt, grass, sand, gravel, snow); hard is `#minecraft:mineable/pickaxe` or `#minecraft:mineable/axe` (stone, wood). Other blocks, water, sneaking and spectators get no extra sound. Hooked at the end of `Player#playStepSound` (the existing `PlayerMixin`), so it plays for the walker and is sent to other players like a normal step.
- Sound events `firmafins:step.slap` and `firmafins:step.clack`, three variants each, original sounds synthesised by `tools/gen_sounds.py`. Subtitles "Flippers slap" and "Flippers clack". Players sound category.
- Config `stepSounds` (default true).

# Firma Fins 1.0.1 (NeoForge 1.21.1)

## New

- TFC river currents no longer push a player wearing flippers. A mixin on `Player` overrides NeoForge's `isPushedByFluid(FluidType)` and returns false while flippers are worn (boots or Curios slot) and the player touches `tfc:river_water`. Pushing of the local player runs on the client, so the check runs on both sides. Other flowing water still pushes as normal.
- Config `ignoreRiverCurrent` (default true). Tooltip line "River currents do not push you" while it is on.
- GameTest `riverCurrentIgnored`: a flowing river pushes a mock player without flippers and not one wearing them.

## Fixes

- Showcase world: signs with fewer than four lines loaded blank. The build script now pads every sign to four lines.

# Firma Fins 1.0.0 (NeoForge 1.21.1)

First release.

## New

- Wooden flippers for every TerraFirmaCraft wood (20 items), ArborFirmaCraft wood (14) and Beneath wood (2): `firmafins:<wood>_flippers`. AFC and Beneath pairs are always registered but only shown in the creative tab, and only craftable, when their mod is loaded (`neoforge:mod_loaded` recipe conditions).
- Recipe per wood, `tfc:advanced_shaped_crafting`: four lumber of the wood, two leather, one `tfc:glue` and a knife (`#c:tools/knife`, takes 1 damage).
- Worn in the boots slot or, with Curios 9.x, in a Curios feet slot (`#curios:feet`). Curios 9 has no feet slot of its own, so the mod defines one (`data/firmafins/curios/slots/feet.json`, with its own empty-slot icon) and gives it to players (`data/firmafins/curios/entities/flippers.json`); other mods' `feet.json` files merge with it. Worn in both, only the boots pair counts.
- Swim speed: transient modifier `firmafins:swim_speed` on `neoforge:swim_speed`, `add_multiplied_base`: `swimSpeedBonus` (default +0.75) in the swimming pose (`Player#isSwimming`, sprinting in water), `wadeSpeedBonus` (default +0.2) when walking along the bottom or paddling. Works in every swimmable fluid except lava, including TFC salt, spring and river water. Measured in game over 5 seconds from a standstill: sprint-swimming 18.7 to 32.1 blocks (the swimming pose takes a moment to start); over 3 seconds, walking under water 5.8 to 7.1 blocks.
- Land penalty: transient modifier `firmafins:land_speed` on `minecraft:movement_speed`, `add_multiplied_total`, default -0.15, only while out of water.
- Modifiers are set on the server each player tick and only rewritten when the value changes, so steady ticks send no attribute packets.
- Durability 360. One point of wear every `wearInterval` ticks (default 200) of use: a tick counts while the player swims or moves at least 0.01 blocks through water. No wear standing still in water, on land or in creative. The use counter is kept in memory per player. Breaking empties the slot with the normal break effect (Curios break event for the Curios slot).
- Repair recipe `firmafins:flipper_repair` (crafting grid): one damaged pair plus one to eight `#firmafins:flipper_repair` items (`#tfc:lumber` by default), each restoring `repairPerLumber` (default 90). The armour material's repair ingredient is the same tag, for packs with an anvil.
- Worn model: per foot an ankle strap, a sole and a forward blade, on the leg parts of a humanoid model so it follows the wearer's animation. Sole and blade pivot at the foot and swing in line with the leg by the wearer's swim amount, so they trail behind in the swimming pose. One 64 x 32 texture per wood. Same model for the Curios slot through a Curios renderer; it is skipped when the boots slot also has flippers.
- TFC item size: large, light (`data/firmafins/tfc/item_size/flippers.json`, by `#firmafins:flippers`).
- Field guide entry "Wooden Flippers" in TFC's Crafting category.

## Config (server, synced)

`swimSpeedBonus` (0.75), `wadeSpeedBonus` (0.2), `landSpeedPenalty` (0.15), `wearInterval` (200), `repairPerLumber` (90), `allowBootsSlot` (true), `allowCuriosSlot` (true). From 1.0.1: `ignoreRiverCurrent` (true).

## Tags

- `#firmafins:flippers`: items that act as flippers on the feet.
- `#firmafins:flipper_repair`: repair items.
- `#curios:feet`: all flipper items.

## KubeJS

Optional. `dev.travelboy.firmafins.api.FlipperSpeedEvent` is posted on the NeoForge bus every server tick for each player wearing flippers, with `player`, `stack`, `inWater`, `swimming`, and settable `swimBonus` and `landPenalty`. Listen with `NativeEvents.onEvent`. Recipes, tags and item durability use the normal KubeJS events.
