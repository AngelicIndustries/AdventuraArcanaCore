# Wood products in Adventura Arcana

## Pack survey, 2026-12-30

[Wood coverage](wood-coverage.csv) records the source block, metadata, existing bookcase and single full drawer,
and Biomic sprite where applicable. It is a survey of the installed pack. No recipes depend on this file.

The client registry exposed 84 distinct stacks tagged `plankWood`. Searching item names for "plank" found
six more from the Aether and Dreadwood from Mob Rewind Ice and Fire. These 91 candidates include decorative
blocks. A blank product column means no dedicated variant was identified in the installed BiblioCraft,
BiblioWoods or Storage Drawers sets. It says nothing about custom finishes the player can apply.

## Pack choices

The Decision column records the review of 27 Review and eight Special stacks, including the three bamboo
choices. For Existing and Biomic it records whether we use that source as a base. Preferred plank resolves
duplicates even for included woods such as Twilight Forest mangrove. A blank means no planned family.
Skipping a decorative block for furniture leaves its original gameplay alone.

| Wood | Preferred source |
| --- | --- |
| Redwood, willow, pine, palm | Biomes O' Plenty |
| Mangrove, cherry, crimson, warped | Et Futurum |
| Maple | Biomic |
| Bamboo | Growthcraft |
| Eucalyptus | Natura grain with Biomic colors |
| Darkwood | Twilight Forest keeps the name. Natura becomes Shadowwood in English. |

The Blocks switch `woodFamilies` reads `wood_products.txt` at load completion. Each line gives an action,
a target and old stacks by registry ID and damage. Plank rules keep the log recipes and counts. Part rules
keep the native target recipe or transfer a recipe if needed. Retire rules remove the specified bamboo
recipes. A dash means no replacement drop. Exact ingredients in surviving recipes follow the replacement,
so a unique accessory can still be made. Forge ore lists stay shared. NEI hides the old variants. Registry
IDs and saved blocks stay intact. Breaking untagged blocks yields the replacement where one is listed.
The existing Netherlicious patch handles crimson and warped.

The pack disables Et Futurum bamboo generation. Its block registrations stay enabled for existing worlds.
Biomic can still use bamboo in terrain. Old BoP and Et Futurum bamboo stalks yield Growthcraft bamboo.
The independent client switch `woodFinishes` supplies default textures and English names. It samples the
bundled plank palettes and recolors matching shades on Natura accessories. Resource packs can override it.

## How BiblioWoods works

BiblioCraft 1.11.7 has two addons here. Their `WoodsLoader` classes map materials, blocks and recipes explicitly.
Each exposes 18 furniture blocks and five seat backs per wood. Most renderers reuse the source plank PNG.
Desks and tables use dedicated model sheets at 256 x 128 and 64 x 64 respectively.

| Addon | Woods in game | Desk and table pairs in the jar | Under assets/bibliocraft/textures |
| --- | ---: | ---: | --- |
| Biomes O' Plenty 1.9 | 14 | 15 | `bopwoods/` |
| Natura 1.5 | 13 | 16 | `naturawoods/` |

Keep the addons. Their registered blocks can already be in saves. New woods can use BiblioCraft's own framed
furniture, including desks and tables, without another set of sheets. The Furniture Paneler copies the stack
and writes the `renderTexture` string. For example, a framed bookcase is `BiblioCraft:Bibliotheca@6`. With
`renderTexture="biomic:ru/pine_planks"`, the renderer looks for `biomic:textures/blocks/ru/pine_planks.png`.
Use the framed form specific to each product. Framed chests have their own block.

## Crafting with the preferred planks

The [wood catalog](../src/main/resources/assets/adventuraarcanacore/wood_catalog.txt) assigns 71 finishes.
Keep these indices stable. A crafting table uses page `index / 16` and metadata `index % 16`. Append new
woods at the end. Resolve the item stacks after registration so a missing mod leaves a gap. A tilde marks
a native recipe transferred to its new plank by `woodFamilies`. Cherry and mangrove keep BoP furniture and
maple keeps Natura furniture when those recipes are active.

Use the same switches in AAC's Blocks group on the server and clients.

| Switch | Effect |
| --- | --- |
| `woodCraftingTables` | Four identical planks craft a matching table. Oak or mixed ordinary planks still make a vanilla table. Existing Natura, Netherlicious and Skyroot tables take priority. |
| `woodSlabs` | Three Wyvern Lair, Towerwood or Encased Towerwood planks yield six matching slabs. Stack two matching halves for a double slab. |
| `woodFurniture` | Matching planks and slabs craft BiblioCraft furniture in the selected finish. Framed furniture uses the same texture tag as the Furniture Paneler. The Paneler still works. |
| `woodDrawers` | Restore missing recipes for native drawer packs. Other planks and slabs craft framed full or half drawers and trim. Reapply material IDs on Forge registry remapping. |

Turning off the table or slab recipes keeps block IDs registered for existing saves. Framed products use
the original mods' blocks and store their material in the crafted stack. BiblioCraft's fancy workbenches
accept the crafting tables tagged `craftingTableWood`. Their bookcase and slabs determine the finish. A custom name takes priority
over the wood tooltip. New tables use Natura's Hopseed template for its iron tools and sample installed wood on resource reload.
The client switch `naturaWorkbenchTools` also restores vanilla iron shades on Natura's Bloodwood,
Ghostwood, Shadowwood and Fusewood tables. User resource packs take priority.

## Dimensional Doors

The pack pins the door list in `config/DimDoors.cfg`. A client with older defaults can lack the
Netherlicious crimson and warped dungeon doors that fresh servers register. Keep both pairs of IDs.
The two Netherlicious recipes have the same inputs as the Et Futurum versions after ingredient
replacement, so `woodFamilies` keeps only the Et Futurum recipes. Check the list again when adding
a new door type to the pack.

The [other wood products audit](WOOD-AUDIT.md) covers Antiquities, missing building pieces and metadata
handling. Its inventory counts describe the pack before the additions above.
