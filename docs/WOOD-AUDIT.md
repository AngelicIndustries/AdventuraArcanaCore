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

## 1. Fix existing variants first

| Finding | Cause and next check |
| --- | --- |
| Growthcraft rope loses Natura fence species | In Growthcraft 2.7.3, `GrcCoreBlocks` registers the Natura fence with a wildcard. `ItemRope` copies the placed metadata, but `BlockFenceRope.onBlockActivated` restores a fixed `BlockKey` with metadata 0. Its `getDrops` also constructs a plain stack. Preserve the placed metadata on both paths. Attach rope to Sakura (`Natura:Natura.fence@1`), then remove the rope or break the block. Both should return Sakura. The default is Eucalyptus. |
| Mahogany slab missing from the item list | BoP 2.1.0.2308's `BlockBOPSlab.getSubBlocks` lists five `WOOD2` entries. `BOPCrafting` already turns three `BiomesOPlenty:planks@14` into six `woodenSingleSlab2@5`. Include the sixth subtype and verify its NEI uses. Keep the native recipe. |
| Indistinguishable sticks and bookshelves | Natura 2.9.2 exposes 13 metadata variants each of `natura.stick` and `Natura.bookshelf` with generic English names. Give them species labels using the reviewed wood names, including Shadowwood. Preserve `stickWood` and `bookshelfWood`. |

## 2. Expand the building sets

| Family | Existing coverage and useful additions |
| --- | --- |
| Vanilla, BoP and Et Futurum | Et Futurum fills the five non-oak vanilla sets and extends BoP with fences, gates, buttons, plates, doors, trapdoors, signs and boats. Reuse these. Keep the [bamboo decisions](WOOD.md) and the two Nether woods' fire behavior. |
| Natura | All 13 have slabs, stairs, fences, gates, trapdoors, buttons and plates. `redwoodDoorItem` has six species plus redwood bark. After resolving duplicates, the missing doors are **Silverbell, Amaranth, Tigerwood, Shadowwood and Fusewood**. Reuse Biomic maple and BoP willow. Check Biomic eucalyptus before adding signs. |
| Biomic | `BiomicWoods.Wood` defines 23 sets with slabs and stairs, 22 with door and redstone pieces, and 16 with boats. Respect `Kit.NONE` and `Kit.NO_BOAT`. Dimensional Doors already has 19 warp doors, three Nether dungeon doors and 22 trapdoors for these woods. Keep those roles. |
| Twilight Forest | The eight tree woods have slabs, stairs, doors, trapdoors and paired normal/trapped chest variants. Reuse the mangrove chests with Et Futurum planks. Fill fences, gates, buttons and plates for the other seven. Treat Towerwood and Encased Towerwood as separate finishes. Exclude the cracked, mossy and infested states. |
| Aether and Fether | All six Aether sets have stairs, slabs, fences and gates. Golden Oak's gate is `golden_oak_gate`. Check Divine Oak's missing trapdoor and doors beyond Skyroot. Keep the Skyroot stick recipes in `AetherRegistries`. All three Fether woods already have stairs, slabs, fences, gates, buttons, plates and trapdoors. Start with doors and signs. |
| Mo' Creatures | Start with matching stairs and slabs for Wyvern Lair (`MoCreatures:MoCWoodPlank@0`). The review excludes Ogre Lair. |

## 3. Add furniture without duplicating existing sets

**Antiquities 0.2.53** registers ten products per wood for six vanilla and fourteen BoP woods. These are
chairs, tables, tool racks, jars, three shelves and three shelf cases. Keep all 200 variants. Reuse the
BoP cherry and mangrove furniture with the preferred Et Futurum inputs. This leaves 51 potential families.
Test one Biomic wood first.

- `net.pufferlab.antiquities.recipes.RecipesBOP` and `RecipesHelper.getModItem` use separate plank and
  product indices. Pine uses plank 11, slab group 2 metadata 2 and chair 10. Check the exact stacks in
  `WoodFamilies` before registering recipes. Allocate stable block groups for new variants.
- `blocks.BlockMetaContainer.registerBlockIcons` also loads model sheets from
  `assets/antiquities/textures/blocks/`. Each wood needs five sheets. Chairs and shelves use 64 x 64,
  tables 128 x 128, jars and racks 32 x 32. All six shelf designs share a sheet. Check glass, fittings,
  seat mounts, table connections and stored items before expanding. Couch colors and globes are separate.
- **Podiums** are a simpler first test. Mob Rewind Ice and Fire's `Podium.java` hardcodes six vanilla
  plank/slab pairs and samples the plank icon directly. Accept optional pairs there. Preserve stored items,
  rotation and existing IDs. Keep occupied pixie hovels and mushroom designs separate.

## 4. Other products in order of effort

- **Bookshelves and ladders.** Reuse Netherlicious' three shelves and Aether's Skyroot shelf. Aether's
  `BlockAmplifier` requires Golden Oak shelves specifically. Preserve that recipe and test enchantment
  power and Silk Touch separately. Skyroot and nine Plant Mega Pack bamboos already have ladders.
  Stick-only recipes need an identifiable wood before they can choose a finish.
- **Growthcraft.** After fixing rope removal, use `FenceRopeRegistry.addEntry(BlockKey, BlockKey)` for
  uncovered fences. Bee boxes have 35 native variants across vanilla, BoP, Natura and bamboo.
  Respect existing redirects and all four faces, including the honey state. See `WoodFinishes.eucalyptus`.
- **Chests and barrels.** Reuse Twilight Forest, Skyroot and Netherlicious variants. Only vanilla's chest
  appeared under `chestWood`. Test pairing, trapped output and inventory retention before sharing recipes.
- **Special equipment.** Plant Mega Pack's `PMPWallBracket` has six wooden and nine bamboo designs.
  Cooking for Blockheads cabinets, counters and racks need hardware and kitchen connections preserved.
  Psychedelicraft's `ItemWineGrapes` checks the exact lattice block. Add support there before adding IDs.
  Keep fluid barrels, crop crates and processing machines separate from decorative storage.
