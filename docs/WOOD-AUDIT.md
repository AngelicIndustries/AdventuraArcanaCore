# Wood product audit

The [pack choices](wood-coverage.csv) resolve 91 candidate stacks to **71 distinct preferred planks**.
Count each preferred ID and metadata once. Check [wood rules](../src/main/resources/assets/adventuraarcanacore/wood_products.txt)
before adding a product. A retired plank may have a unique accessory that still belongs to the preferred family.

Findings use the pack's registry snapshot, installed mod jars and local sources. Counts describe registrations
before AAC redirects. The [wood module](WOOD.md) now covers some of the gaps listed below.

## Verified in the pack

The client and a dedicated server returned identical recipe outputs for all 71 preferred woods.
Each wood had a distinct slab, crafting table, BiblioCraft bookcase and fancy workbench, full drawer,
half drawer and trim. Of the crafting tables, 53 use AAC blocks. Of the bookcases, 40 use framed furniture with a material tag.

Representative blocks retained their finishes and drops across a server restart. These checks sampled
placed blocks. The other product lines below still need individual checks.

## 1. Existing variants

| Finding | Cause and next check |
| --- | --- |
| Growthcraft rope on Natura fences | Fixed. Tested tying, untying and break drops for all 13 metadata values, including Sakura at 1. |
| BoP mahogany slab | Fixed. The second wooden slab group now lists metadata 0 through 5. Three planks at 14 still use the original recipe. |
| Indistinguishable sticks and bookshelves | Natura 2.9.2 exposes 13 metadata variants each of `natura.stick` and `Natura.bookshelf` with generic English names. Fixed with `naturaWoodNames`. All 26 stacks have species labels, including Shadowwood. Custom names and ore tags stay intact. |

## Woodworking checks

The scratch client and dedicated server crafted doors and Plant Mega Pack brackets for all 71 finishes.
All nine Twilight Forest fences and gates matched on both sides. The creative tab
contained 24 BiblioCraft pieces, six Storage Drawers products and ten Antiquities pieces per wood.
The hanging bamboo survived a save and reload on a Shadowwood bracket. After reopening a Baobab
crafting table its four inputs and Visual Workbench Legacy recipe preview were intact.

### Open issue in Mo' Creatures

The Wyvern Lair plank and vanilla stick recipe makes a vanilla fence on the client but gives no
result on the dedicated server. `MoCBlockPlanks.getSubBlocks` registers `plankWood` while filling
the client item list. The server never calls it. Move the registration to common initialization in
Mo' Creatures and check the same pattern in `MoCBlockLog`, `MoCBlockLeaves` and `MoCBlockStone`.
The exact AAC recipes for this plank work on both sides.

## 2. Expand the building sets

| Family | Existing coverage and useful additions |
| --- | --- |
| Vanilla, BoP and Et Futurum | Et Futurum fills the five non-oak vanilla sets and extends BoP with fences, gates, buttons, plates, doors, trapdoors, signs and boats. Reuse these. Keep the [bamboo decisions](WOOD.md) and the two Nether woods' fire behavior. |
| Natura | All 13 have slabs, stairs, fences, gates, trapdoors, buttons and plates. `redwoodDoorItem` has six species plus redwood bark. AAC supplies doors for **Silverbell, Amaranth, Tigerwood, Shadowwood and Fusewood**. Reuse Biomic maple and BoP willow. Check Biomic eucalyptus before adding signs. |
| Biomic | `BiomicWoods.Wood` defines 23 sets with slabs and stairs, 22 with door and redstone pieces, and 16 with boats. AAC supplies an Alpha door. Keep the other kit limits. Dimensional Doors already has 19 warp doors, three Nether dungeon doors and 22 trapdoors for these woods. Keep those roles. |
| Twilight Forest | The eight tree woods have slabs, stairs, doors, trapdoors and paired normal/trapped chest variants. Reuse the mangrove chests with Et Futurum planks. AAC adds fences and gates for the other seven and both Towerwood finishes. Buttons and plates remain open. Treat Towerwood and Encased Towerwood as separate finishes. Exclude the cracked, mossy and infested states. |
| Aether and Fether | All six Aether sets have stairs, slabs, fences and gates. Golden Oak's gate is `golden_oak_gate`. AAC prioritizes the Skyroot door and adds the other five doors. Check Divine Oak's missing trapdoor. Keep the Skyroot stick recipes in `AetherRegistries`. All three Fether woods already have stairs, slabs, fences, gates, buttons, plates and trapdoors. AAC adds all three doors. Signs remain open. |
| Mo' Creatures | AAC supplies the slab and door. Add matching stairs for Wyvern Lair (`MoCreatures:MoCWoodPlank@0`). The review excludes Ogre Lair. |

## 3. Add furniture without duplicating existing sets

**Antiquities 0.2.53** registers ten products per wood for six vanilla and fourteen BoP woods. These are
chairs, tables, tool racks, jars, three shelves and three shelf cases. AAC keeps those 200 variants
and adds 510 across 51 more woods. The pack's 710 crafting grids all produced distinct expected
outputs on both the client and a dedicated server. A Baobab chair and paired tables survived
a world reload. A test player sat on the chair. The saved chunk held an apple in a Baobab jar,
an iron axe on a Sakura rack and a book on a Dead Wood shelf. The client closed during the
second reload, so retrieval of those three items after restart remains unverified.
See [the implementation notes](WOOD.md#antiquities) for IDs and textures.

- **Podiums** are a simpler first test. Mob Rewind Ice and Fire's `Podium.java` hardcodes six vanilla
  plank/slab pairs and samples the plank icon directly. Accept optional pairs there. Preserve stored items,
  rotation and existing IDs. Keep occupied pixie hovels and mushroom designs separate.

## 4. Other products in order of effort

- **Bookshelves and ladders.** Reuse Netherlicious' three shelves and Aether's Skyroot shelf. Aether's
  `BlockAmplifier` requires Golden Oak shelves specifically. Preserve that recipe and test enchantment
  power and Silk Touch separately. Skyroot and nine Plant Mega Pack bamboos already have ladders.
  Stick-only recipes need an identifiable wood before they can choose a finish.
- **Growthcraft.** Use `FenceRopeRegistry.addEntry(BlockKey, BlockKey)` for
  uncovered fences. Bee boxes have 35 native variants across vanilla, BoP, Natura and bamboo.
  Respect existing redirects and all four faces, including the honey state. See `WoodFinishes.eucalyptus`.
- **Chests and barrels.** Reuse Twilight Forest, Skyroot and Netherlicious variants. Only vanilla's chest
  appeared under `chestWood`. Test pairing, trapped output and inventory retention before sharing recipes.
- **Special equipment.** Plant Mega Pack's `PMPWallBracket` has six wooden and nine bamboo designs. AAC adds brackets for the other 65 catalog woods.
  Cooking for Blockheads cabinets, counters and racks need hardware and kitchen connections preserved.
  Psychedelicraft's `ItemWineGrapes` checks the exact lattice block. Add support there before adding IDs.
  Keep fluid barrels, crop crates and processing machines separate from decorative storage.
