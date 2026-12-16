# Firma Fins

Wooden swim fins for TerraFirmaCraft. Carve a pair of flippers from the lumber of any wood, bind them with leather and glue, and swim faster through lakes, rivers and the sea. They are clumsy on land, so you walk slower until you take them off.

## Features

- **Flippers for every wood.** One pair per TerraFirmaCraft wood (20), plus the ArborFirmaCraft (14) and Beneath (2) woods when those mods are installed. Each pair is coloured like its wood.
- **Faster swimming.** 75 percent faster when you really swim (sprint in water, the swimming pose), 20 percent faster walking along the bottom or paddling. Works in any water you can swim in: vanilla water and TFC salt, spring and river water.
- **Rivers don't push you.** TFC river currents don't push you while you wear flippers, so you can float or swim across a river where you want to go.
- **Slap and flap.** Walking in flippers makes a wet slap on hard ground (stone, tiles, wood floors) and a soft flap on soft ground (dirt, grass, sand, gravel), on top of the normal footsteps. Subtitles "Flippers slap" and "Flippers flap".
- **Slower walking.** 15 percent slower while worn out of the water.
- **Two ways to wear them.** In the boots armour slot, or in a Curios feet slot when Curios is installed. Worn in both, they count once.
- **Worn on the body.** A wooden blade reaches forward from each foot, strapped on at the ankle, and moves with your legs. When you swim the blades swing back in line with your legs, like pointed toes.
- **Wear and repair.** Flippers lose durability slowly while you use them, that is while you swim or move through water, and break when worn out. Standing still or walking on land costs nothing. Repair them with lumber in a crafting grid.
- **Field guide page.** A "Wooden Flippers" entry in the Crafting chapter of the TFC field guide.

## Getting started

1. Make two pieces of leather (TFC leather making), some glue and four lumber of one wood. Have a knife of any kind.
2. Craft the flippers in a crafting grid:

   ```
   L K L
   H G H
   L   L
   ```
   L: lumber of one wood, K: knife (takes 1 damage), H: leather, G: glue.
3. Put them on in the boots slot (or the Curios feet slot), jump in the water and sprint (Ctrl + W) to swim.
4. Mend worn flippers in a crafting grid: flippers plus one to eight lumber of any wood.

## Items

| Item | Id |
| --- | --- |
| Acacia Flippers ... Willow Flippers (TFC woods) | `firmafins:<wood>_flippers` |
| Araucaria Flippers ... Tualang Flippers (ArborFirmaCraft woods) | `firmafins:<wood>_flippers` |
| Crimson Flippers, Warped Flippers (Beneath woods) | `firmafins:crimson_flippers`, `firmafins:warped_flippers` |

TFC woods: acacia, ash, aspen, birch, blackwood, chestnut, douglas_fir, hickory, kapok, mangrove, maple, oak, palm, pine, rosewood, sequoia, spruce, sycamore, white_cedar, willow.
ArborFirmaCraft woods: araucaria, baobab, beech, cypress, eucalyptus, fig, ginkgo, hevea, ipe, ironwood, mahoe, mahogany, teak, tualang.

The AFC and Beneath items always exist, so a world keeps them if the mod is removed, but they only appear in the creative tab and get recipes when their mod is installed.

All pairs have 360 durability and no armour value. At the default wear rate (one point per 10 seconds of swimming) a pair lasts about an hour of swimming.

## Recipe viewers

With EMI or JEI installed, each pair shows a worked repair example in the crafting category and an info page on wear and repair.

## For modpack makers

### Config

`<world>/serverconfig/firmafins-server.toml`, synced to clients. Values are read live.

| Option | Default | Range | What it does |
| --- | --- | --- | --- |
| `flippers.swimSpeedBonus` | 0.75 | 0.0 to 4.0 | Extra speed while really swimming (the swimming pose), as a fraction of normal (0.75 = 75 percent faster). |
| `flippers.wadeSpeedBonus` | 0.2 | 0.0 to 4.0 | Extra speed in water without the swimming pose: walking along the bottom or paddling. |
| `flippers.landSpeedPenalty` | 0.15 | 0.0 to 0.9 | Walking speed lost out of the water as a fraction. 0 turns it off. |
| `flippers.wearInterval` | 200 | 0 to 72000 | Ticks of use (swimming, or moving through water) per point of durability lost. 0 means no wear. |
| `flippers.repairPerLumber` | 90 | 1 to 10000 | Durability one lumber restores in the repair recipe. |
| `flippers.ignoreRiverCurrent` | true | | TFC river currents do not push a player wearing flippers. |
| `flippers.stepSounds` | true | | Slap (hard ground) and flap (soft ground) footsteps while walking in flippers. |
| `flippers.allowBootsSlot` | true | | Flippers work (and can be put) in the boots slot. |
| `flippers.allowCuriosSlot` | true | | Flippers work in a Curios feet slot. |

### How the speed works

Two transient attribute modifiers, set once per player tick on the server and only touched when their value changes:

- `firmafins:swim_speed` on `neoforge:swim_speed`, operation `add_multiplied_base`, amount `swimSpeedBonus` in the swimming pose, `wadeSpeedBonus` otherwise.
- `firmafins:land_speed` on `minecraft:movement_speed`, operation `add_multiplied_total`, amount `-landSpeedPenalty`, only out of water.

"In water" means any fluid the player can swim in except lava, so TFC salt, spring and river water count.

### Tags

| Tag | Default | Use |
| --- | --- | --- |
| `#firmafins:flippers` | all flipper items | Items that act as flippers when worn on the feet. Add any boots or Curios item to make it work as flippers. |
| `#firmafins:flipper_repair` | `#tfc:lumber` | Items that repair flippers in the crafting grid (and in an anvil, if your pack has one). |
| `#curios:feet` | all flipper items | Lets the flippers into the Curios feet slot. |

### Data files

- Crafting recipes: `data/firmafins/recipe/<wood>_flippers.json`, type `tfc:advanced_shaped_crafting` (the knife takes damage). AFC and Beneath recipes carry a `neoforge:mod_loaded` condition.
- Repair recipe: `data/firmafins/recipe/flipper_repair.json`, type `firmafins:flipper_repair`. Remove it with a datapack or KubeJS to turn grid repair off.
- TFC item size: `data/firmafins/tfc/item_size/flippers.json` (large, light).
- Curios slot: `data/firmafins/curios/slots/feet.json` defines the feet slot (Curios 9 has none of its own) and `data/firmafins/curios/entities/flippers.json` gives it to players. Remove the entities file with a datapack to take the slot away.

### KubeJS

KubeJS is not needed; nothing in the mod depends on it. With KubeJS installed:

Change a recipe:

```js
ServerEvents.recipes(event => {
  event.remove({ id: 'firmafins:oak_flippers' })
  event.shaped('firmafins:oak_flippers', ['LSL', 'L L'], {
    L: 'tfc:wood/lumber/oak',
    S: 'tfc:jute_fiber'
  })
})
```

Let more items work as flippers:

```js
ServerEvents.tags('item', event => {
  event.add('firmafins:flippers', 'minecraft:leather_boots')
})
```

Change the speed per player, item or place with the `FlipperSpeedEvent` (fired every tick for each player wearing flippers, server side):

```js
// server_scripts/flippers.js
NativeEvents.onEvent('dev.travelboy.firmafins.api.FlipperSpeedEvent', e => {
  // ironwood flippers are stiffer and faster
  if (e.stack.id == 'firmafins:ironwood_flippers' && e.swimming) e.swimBonus = e.swimBonus * 1.5
  // no land penalty while sneaking
  if (e.player.crouching) e.landPenalty = 0
})
```

The event has `player`, `stack`, `inWater`, `swimming` (read only), and `swimBonus` and `landPenalty` (read and write). Setting both to 0 turns the flippers off for that tick.

Change durability per item:

```js
ItemEvents.modification(event => {
  event.modify('firmafins:oak_flippers', item => { item.maxDamage = 600 })
})
```

## Compatibility

- **TerraFirmaCraft 4.2.16 or later:** required.
- **Curios API 9.x:** optional. Adds the feet slot and draws flippers worn there.
- **ArborFirmaCraft, Beneath:** optional. Their woods get flippers.
- **Cold Sweat:** flippers in the boots slot replace your boots, and their insulation. Wear them in the Curios feet slot to keep boots on.

## Requirements

| | |
| --- | --- |
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1 |
| Required | TerraFirmaCraft 4.2.16+, Patchouli (needed by TFC) |
| Optional | Curios API 9.x, ArborFirmaCraft, Beneath, KubeJS |

## Building from source

```
gradlew build
```

The jar is in `build/libs`. Java 21 is needed (Gradle downloads one if none is installed).

- `gradlew runClient` starts a dev client with TFC, Patchouli and Curios. Add `-PnoCurios` to test without Curios, `-PwithKubeJS` to add KubeJS.
- `gradlew runGameTestServer` runs the GameTests in `src/gametest`.
- `python tools/gen_resources.py <tfc.jar> <afc.jar> <beneath.jar>` regenerates the per-wood models, recipes, tags, lang and textures. Colours come from each wood's planks texture; the art is drawn by the script.
- `python tools/gen_logo.py <out.png>` draws the logo.

## Branches

- `1.21.1`: NeoForge 1.21.1 (this branch).

## License

MIT. Made by Travelboy22.
