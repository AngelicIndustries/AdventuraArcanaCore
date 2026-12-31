# Adding pack patches

All registrations live in `core/Mixins.java`, which implements GTNHMixins' `IMixins`.
`core/TargetMod.java` implements `ITargetMod` for optional targets.
The builders and loader interfaces come from UniMixins; no separate GTNHMixins or AngelLib jar is needed.

## Vanilla patches

Put the class in `mixins/early/minecraft/`. Add an enum entry before the semicolon in `Mixins`:

```java
VANILLA_PATCH(new MixinBuilder("Describe the pack change")
    .setPhase(Phase.EARLY)
    .addCommonMixins("minecraft.MixinSomeClass")),
```

Names are relative to the JSON package (`industries.angelic.adventuraarcanacore.mixins.early`).
Replace the illustrative names with real mixin classes. Use `addClientMixins` for client classes,
`addServerMixins` for dedicated-server classes, and `addCommonMixins` for both physical sides.
Gameplay server logic also runs on the integrated server, so it normally belongs in common mixins.

## Optional mod patches

Add a target to `TargetMod` using the exact, case-sensitive Forge mod ID:

```java
SOME_MOD(new TargetModBuilder().setModId("SomeMod")),
```

Put its classes in `mixins/late/somemod/` and register them in `Mixins`:

```java
SOME_MOD_PATCH(new MixinBuilder("Describe the integration")
    .setPhase(Phase.LATE)
    .addRequiredMod(TargetMod.SOME_MOD)
    .addCommonMixins("somemod.MixinSomeClass")),
```

Use `compileOnly("group:artifact:version:dev")` in `dependencies.gradle` if the source imports target
classes. Optional local runtime jars can go in the ignored `run/client/mods/` and `run/server/mods/`
directories. Do not add the target as a required mod or published runtime dependency.

Use `remap = false` on mixins/injections targeting unobfuscated mod members, while keeping remapping
for Minecraft members. Prefer `@Accessor` and `@Invoker` over access transformers.

For a target coremod that must be patched early, use
`new TargetModBuilder().setCoreModClass("some.mod.LoadingPlugin")` and `Phase.EARLY`.
The early loader uses the supplied coremod set; the late loader uses the supplied mod-ID set.
Do not call `Loader.isModLoaded` or load target classes during early discovery.

## Conditions and exclusions

A builder can use `.addExcludedMod(TargetMod.CONFLICTING_MOD)` or
`.setApplyIf(() -> yourBootstrapFlag)`. Conditions run before Forge `preInit`, including for late
mixins. The normal `Config` class is loaded in `preInit`, so it is too late to decide which mixins load.
Every patch has a switch in the `patches` category of `config/adventuraarcanacore.cfg`. `Config` declares it (so it
is written to the file and shown in the config screen), and `core.PatchSwitches` reads it before `preInit`, when the
mixins are chosen: add `.setApplyIf(() -> PatchSwitches.enabled("someKey"))` to the builder and a `patch("someKey",
"...")` line to `Config.sync`. A missing file or key means on. Mixin selection requires a restart.
Add the key to the appropriate group in `gui.PatchGroup` and give it an English label.
The Forge and Carbon screens use those groups without changing file or backup paths. Keys
without a group appear under Other patches.
Ordinary runtime settings can use `Config` and its GUI reload event.

## Config files

* `mixins.adventuraarcanacore.early.json`: queued by `EarlyMixinLoader`, registered in the jar manifest.
* `mixins.adventuraarcanacore.late.json`: queued by the `@LateMixin` loader after mod discovery.
* `mixins.adventuraarcanacore.json`: the empty base config expected by the GTNH buildscript.

Keep the JSON mixin lists empty when registering through the builder; otherwise a class can be
loaded twice or bypass its side/mod guards. All three configs share the generated refmap.

## Shader pack screen

With Angelica and Minemoticon, `angelicaShaderLogo` replaces the shader screen footer
with a hidden `:aacui/angelica:` emoji. Hover for the name and running version.
If emoji rendering is unavailable, the original text stays in place.
The [Angelica logo](https://github.com/GTNewHorizons/Angelica/blob/91120d335435141796bc23bffb8ebba038c40075/img/logo-1x.png)
is the unmodified work of the Angelica contributors, licensed under LGPL-3.0.

## HUD behind menus

* `menuHud` hides the gameplay overlay behind Options, Controls, video and shader settings,
  the mod list, Catalogue, NEI options and editors, Salamander's expression editor, Forge config screens
  Carbon and the AngelLib color picker. It leaves chat, inventories,
  HUD editors and the loading overlay alone. With this off, `carbonDashboardWidgets`
  can still hide just the two Dashboard widgets in Carbon.
* `creativeHotbar` skips only Forge's hotbar in Creative inventory. The inventory
  slots and the rest of the HUD keep working.
* `salutationSuggestions` positions Salutation's list over the current argument in the visible
  part of the input. Tab and mouse clicks leave the cursor after the completed word.
* Patches > HUD and inventory > Inventory chat uses `S:inventoryChat=wrap` by default.
  Wrap fits messages beside the inventory, below any potion cards. Fade keeps the original
  line breaks and fades the right edge. Off skips both chat mixins. The previous boolean
  values true and false migrate to wrap and off. All three modes leave open chat and its
  history, scroll position and message timers alone.
* `inventoryVitals` shows health, absorption and armor points on one line when
  the inventory would cover extra rows. A mount's health switches to current and
  maximum points independently. If the inventory leaves less than 37 pixels below it,
  hide the extra hotbar. Keep health and hunger ahead of XP when fewer than 15 pixels
  remain above search or the screen edge. Hide the row if fewer than 10 pixels remain.
* `inventoryPotionIcons` hides Adventure Backpack's Dashboard row on screens
  with detailed potion cards. The gameplay row keeps its saved position.
* `inventoryPotionSidebar` places ServerUtilities shortcuts above the player
  inventory if they would cover an effect card. Hit testing uses the same positions.
  ServerUtilities restores the usual layout when the effects are gone.
* `neiColorPicker` adds AngelLib swatches beside the six NEI color fields. Hex input stays
  available. Only Done writes a changed color. Without AngelLib, NEI keeps its original fields.
* `neiOptionRows` gives NEI settings more room on narrow screens so labels and utility
  buttons fit. Long labels wrap to two lines. Tooltips use the same scroll offset as clicks.
* `neiOptionsBackground` replaces the dirt strips in NEI settings, sorting and presets with
  translucent shading when Clear My Background is present. Scrolled rows stay inside the list.
* `neiPresetControls` reserves space for the Enabled label and gives the mode buttons a
  second row if the localized labels would overlap. The item grid starts below the last row.
* `neiBookmarkPanel` fits the page count and list controls inside the bookmark panel. The pull button
  stays with the list controls on inventories that support it.
* `neiRecipeCounter` reserves space for three-digit page numbers during recipe and usage searches.
* `neiSubsetMenu` limits each submenu to the wider side of its parent. Long labels keep the full tooltip.
* `neiSearchHint` brightens empty search fields in NEI without changing typed text or search highlighting.
* `neiItemPanel` centers the page count between NEI's controls or gives it a separate row.
  Narrow quantity fields stack the plus and minus buttons and shorten the hint when needed.
  Side search gets its own row if sharing with quantity would cut off its hint.
* `neiInventoryHud` hides the hotbar behind NEI's centered search field outside
  Creative inventory. It reserves room for search when fitting the bars. Hiding
  NEI or moving search to the side frees that space.
* `neiInventoryWidgets` hides Uralte Zauber debug numbers, the stats panel and the Better Sleeping bar through
  Dashboard while NEI shows its item panel. The saved positions stay intact.

## Controls

* `controlCategories` groups Waila's enchanting shortcut with Waila and NoHotbarNeeded
  with Miscellaneous. Controlling omits the repeated Waila prefix and shows
  Battlegear's Special as Shield Bash / Cycle Arrows in the list and on the
  visual keyboard. Only Shoulder Surfing's separate action becomes Toggle
  Shoulder View. Without AE2, Bogo Sorter's terminal search uses Controlling's
  hidden category. Binding IDs and saved assignments stay intact.
* `controlHints` marks Freecam, NEI and Dashboard shortcuts in Controlling.
  Hover over the action or key to see extra combinations with the current
  bindings in a standard tooltip. With Minemoticon, a hidden info emoji
  follows the visible label. Action search includes the localized hint text.
  Key search includes the current combinations and individual tripod numbers.
  Category search and the visual keyboard are unchanged.
* `neiKeyModifiers` moves the required modifier from nine NEI action labels to
  their key buttons. Controlling's key search matches the same text. NEI reads
  the base code and checks its own modifiers, so the patch leaves saved combos
  and key dispatch alone. The visual keyboard keeps NEI's original hints.
* `controlConflicts` filters Controlling's row markers and Show Conflicts list
  with the same rules. Only reviewed default pairs qualify. Other pairs and
  reassigned keys retain Controlling's verdict. The Item Zoom exception depends
  on `neiItemZoomKey`. Hidden terminal search never competes for input.
  NEI uses T for crafting groups and FindIt uses T for item stacks. Shift+F
  targets a cycling recipe ingredient or an item panel favorite. Focused
  searches consume Up and Down before recipe machine navigation.
  Dashboard uses Left Alt with the wheel to resize HUD elements. An Extra
  Touch can still read Alt in an unpaused editor, but camera rotation needs
  gameplay focus. Neither patch changes key dispatch.
* `creativeSearchKey` lets FindIt handle the chat key over a stack and NEI
  handle it over a crafting group in Creative. Elsewhere the key still opens
  the search tab. Disabling this patch restores the chat conflict warnings.

## NEI Item Zoom

The client patch `neiItemZoomHint` colors the current binding gold and the surrounding
text light gray. NEI handles translation, line wrapping and the shadow. The first
successful toggle turns off Display Help Text and records `inventory.itemzoom.aacToggled`
in NEI's client config. Holding or resizing the preview leaves the hint alone.
Players can turn Display Help Text back on in NEI's Item Zoom options.

The client patch `neiItemZoomKey` gives the Item Zoom toggle priority when it shares
a key with NEI or Chromatic Tooltips paging. Both handlers use the current NEI
binding and its Shift modifier. Chromatic Tooltips still records the key press so
releasing Shift before the page key does not turn a page.

## NEI potion editor

Enable `neiPotionIds` on both sides for effect IDs above 255. NEI keeps its original packets for smaller IDs.
The server announces support when the editor opens. Until then, the client skips edits above 255 to avoid
changing a different effect. The editor ignores unreadable entries and keeps their tags on the bottle.

At startup, `NeiPotionCheck` checks the packet reads and writes in NEI's `ContainerPotionCreator`.
AAC patches the byte-sized IDs in GTNH 2.9.32 and 2.9.35. It skips both mixins for the native integer
format in 2.9.42. An unknown format stops startup for review. Set `B:neiPotionIds=false` under `patches`
in `config/adventuraarcanacore.cfg` on both sides and restart to skip the check and both mixins.

## Wood variants

* `naturaWoodNames` supplies wood-specific display names for the two Natura items with shared
  translation keys. Only unnamed sticks and bookshelves with known metadata are affected.

* `growthcraftNaturaFences` preserves Natura fence metadata in Growthcraft 2.7.3's
  `BlockFenceRope.onBlockActivated` and `getDrops`. The original rope drop stays untouched.
* `bopMahoganySlab` raises the second wood group's item count in BoP 2.1.0.2308's
  `BlockBOPSlab.getSubBlocks` from five to six on the client.

## Growthcraft Forestry dependency

`fml.MixinFMLModContainer` runs after Forge binds mod metadata and before dependency validation.
It removes Forestry from Growthcraft's required mods while preserving its load order and version
constraint. Releases that use `mcmod.info` also receive the Forestry ordering rule declared in their
annotation. Other requirements and other mods are unchanged.

This patch runs early on both sides because late mixins load after dependency validation.
It targets Forge and checks the exact `Growthcraft` mod ID, so Growthcraft itself is optional.
Switch: `growthcraftWithoutForestry`.

## Forge splash screen

`fml.MixinSplashProgressKeepEnabled` cancels `SplashProgress.disableSplash`, which `SplashProgress.finish` calls when
it fails during a loading crash, writing `enabled=false` to `config/splash.properties`. With the write skipped,
`finish` throws the same loading error with Forge's "try disabling the splash screen" message. Turning the splash off
by hand still works. Client only, early. Switch: `keepForgeSplash`.

## Sea Naga

With `mobRewindSeaNaga`, Mob Rewind MM's English names are Sea Naga and Spawn Sea Naga.
`minecraft.MixinSeaNagaNames` changes MM's two stock translations on every language or resource reload.
Forge's LanguageRegistry only fills missing keys. This runs before Minecraft copies the loaded names
to StringTranslate, so WAILA, Vintage Damage Indicators and NEI use the same names. WAILA still hides
living mobs when `wailaHideLiving` applies. Enable the switch on dedicated servers too for death messages.
Twilight Forest's Naga, name tags and custom translations keep their names.

## Project Zulu RipperFins

`projectZuluRipperFinDepth` makes `projectzulu.MixinRipperFinSpawn` measure depth from the first
non-water block above the fish. Project Zulu 1.4b4 uses strict bounds. At a surface of 63 the fish
must be above 45 and below 63. At 190 it must be above 172 and below 190. The same entity collision
check applies. The search stops at 18 blocks of depth.

## Bat, squid, firefly and jellyfish spawns

Each switch defaults to on and takes effect after a restart.

* `batSpawnHeight` makes `minecraft.MixinBatSpawn` use the column height map as the upper limit for
  vanilla bats. A cave under high ground qualifies. The first open block at the surface does not.
  Vanilla still checks light, including its Halloween rules, and space.
* `squidSpawnDepth` makes `minecraft.MixinSquidSpawn` use the same water and collision checks as
  RipperFins, independently of Project Zulu. Vanilla squid must be in water less than 18 blocks
  below its surface. Both vanilla patches leave subclasses alone.
* `twilightForestFireflySpawnHeight` makes `twilightforest.MixinMobileFireflySpawn` use the same
  height map limit as bats in the Overworld. Mobile fireflies keep their own light and space
  checks and their original upper limit in the Twilight Forest and other dimensions.
* `wildMobsJellyfishDepth` makes `wildmobs.MixinJellyfishSpawn` require more than eight blocks of
  water above the spawn position. With a surface at 63, jellyfish spawn below 55. With a surface
  at 190, they spawn below 182. Wild Mobs still checks for collisions and handles Nether lava spawns.

## Vanilla slime spawns

* `swampSlimeSurface` replaces the swamp height limits with the open block at the column's height
  map in `minecraft.MixinSwampSlimeSpawn`. This includes Forge SWAMP biomes such as Biomic's
  Murky Marshlands. Vanilla still checks world type, difficulty, chance, moon phase, light and space.
  `biomesoplenty.MixinSlimeSpawnEvent` leaves vanilla slimes to that check so Biomes O' Plenty
  cannot grant a second chance in a covered swamp at the old heights.
* `disableSlimeChunks` disables the separate underground spawn rule in `minecraft.MixinDisableSlimeChunks`.
  Turn it off to restore vanilla slime chunk spawns below 40 independently of the swamp rule.

Both switches default to on and leave slime subclasses alone. Neither affects slime blocks or splitting.

## Project Zulu plants

`projectZuluCreeperBlossomTint` tints only the green stem and leaves with the local grass color.
The renderer blends 90% grayscale shading with 10% of the original green before applying the biome tint.
The petals and inventory icon keep their original colors.
`projectZuluHammerPalmSlabs` lets the hammer skip absent palm slabs when checking which drops to give.
Project Zulu 1.4b4 otherwise looks up both slabs even when breaking unrelated blocks.

## Project Zulu potions

With `projectZuluUniquePotions` on, the vanilla brewing stand makes the standard potions. Project
Zulu's stands no longer make copies, including their splash, prolonged and stronger variants.
The creative list and NEI omit them. Keep both Project Zulu potion items enabled so bottles already
in saves still work. Use the same AAC setting on clients and servers.

The eleven families on `PZVanillaPotion` overlap vanilla. On `PZCustomPotion`, Water Breathing
also overlaps. Jump Boost overlaps when Et Futurum supplies vanilla Leaping. The other families
keep their original IDs and base ingredients. Use these vanilla bottles in either Project Zulu stand.

| Vanilla bottle | Ingredient | Project Zulu result |
| --- | --- | --- |
| Night Vision | Antennae | Blindness |
| Fire Resistance | Fermented Spider Eye | Incendiary |
| Leaping | Feather | Slow Fall |

Redstone extends a potion. Glowstone dust makes level II. Each replaces the other upgrade.
Gunpowder makes a splash potion. As in vanilla 1.7.10, a direct splash hit lasts about three
quarters as long as a drink. Vanilla duration and strength bits do not carry over as Zulu upgrades.

| Potion | Normal | Redstone | Glowstone |
| --- | --- | --- | --- |
| Haste, Resistance, Thorns, Cleansing | 3:00 | 8:00 | 1:30 |
| Slow Falling, Mining Fatigue | 1:30 | 4:00 | 0:45 |
| Cursing | 0:45 | 2:00 | 0:22 |
| Blindness | 0:45 | 2:00 | None |
| Ignition (Incendiary) | Instant splash | None | Instant splash II |

Bubbling remains the brewing base. There are 49 entries in the pack including splash bottles.
Existing bottles use the new timings when their metadata matches a standard variant. Older
nonstandard bottles retain their original effects but no longer appear in brewing or item lists.

`projectzulu.MixinPotionInputs` and `MixinPotionRecipes` share the recipe rules for both stands.
`MixinPotionDuration` applies the timings to the actual effects. `MixinPotionList` handles creative
entries and tooltips. `NEIZuluPotionsConfig` stops NEI from adding variants back when scanning
an empty item list.

## Project Zulu gamerules

`projectzulu.MixinDeathGamerulesKeep` replaces Project Zulu's world load handler, which set `keepInventory` and its own
`dropInventory`, `dropHotbar`, `dropArmor` and `dropXP` gamerules to its config defaults on every world load, so a
`/gamerule` change lasted only until the next one. It now adds its own gamerules, with those defaults, only to a world
that lacks them, and leaves `keepInventory` alone. Switch: `projectZuluGamerules`.

## Project Zulu beetles

`projectzulu.MixinBeetleLegGait` replaces the leg angles of Project Zulu's two beetle models after their own pass. They
swung their legs a few degrees at a large mob's pace, so a walking beetle slid along. Its legs now step in a tripod
gait (rear and front leg of one side with the middle leg of the other), lifting while they swing forward, four times
as fast as a vanilla limb swing and at full stride from a slow walk. Client only. Switch: `projectZuluBeetleGait`.

AAC also ships Past Footsteps profiles for them (`assets/pastfootsteps/config/entities.json`): a six-legged
`aac_insect` gait in `gaits.json`, very quiet (volume 0.08) and pitched up for their size. They match the beetles by
class, so they need no setting.

## Project Zulu haunted armor

`projectzulu.MixinHauntedArmorSets` takes over `EntityHauntedArmor.setRandomArmor`, which always chose iron or gold.
It picks one of the `hauntedArmorSets` (general category) listed for the mob's dimension: in the overworld iron, gold,
chainmail and Battlegear 2's knight armor with its maces, war axes and spears; in the Nether gold, Fether's quartz and
Netherlicious' Efrine; in the Twilight Forest ironwood, steeleaf and knightmetal; in the Aether zanite and gravitite. A
suit with an unregistered item is skipped, and in a dimension without a suit Project Zulu's own choice stands. Switch:
`projectZuluHauntedArmorSets`.

## Project Zulu pharaoh

`projectzulu.MixinMummyPharaohWizard` makes the mummy pharaoh an evil Uralte Zauber wizard when Uralte Zauber is
loaded; without it nothing changes. `getHeldItem` returns a pyromancer's wand (Eldorn crystal, amethyst rod, gold
pommel) with Firebolt, Summon Mummy, Life Drain and Wither bound, instead of the ankh, which it still drops. Its
spells go through `UralteZauberAPI.castNpcSpell` (`compat/uraltezauber/PharaohSpells`):

* Firebolt (potency x1.5) at a target 3 to 14 blocks away, every 2 seconds, in every stage.
* Summon Mummy replaces `spawnMummy` in stages 3 and 4: two Project Zulu mummies around the pharaoh, set on its
  target, counted against its limit as before.
* Wither replaces `shootFireballAtTarget`, the ghast fireballs from the sky, in stages 2 and 4, at a target within 10
  blocks.
* Life Drain (potency x3) below 60% health: a 3 second channel at most every 15 seconds, through
  `castNpcSpellTick`.

Its stages and teleports are Project Zulu's. Summon Mummy is AAC's spell (`assets/adventuraarcanacore/spells`), for
NPCs and commands only, since its mummies serve no one. It needs Uralte Zauber's `registerSpellDomain`; without it
the pharaoh raises mummies Project Zulu's way. The wand needs `createModularWand`, without which it holds the plain
apprentice pyromancer's wand, and Life Drain needs `castNpcSpellTick`, without which it drains in single hits. All
three are reached by reflection until an Uralte Zauber with them is released. Switch: `projectZuluPharaohWizard`.

## Barako attack sound

Mowzie's Mobs 1.2.99 requests `barakoAttack2` but ships `BarakoAttack2.ogg`.
`minecraft.MixinBarakoAttackSound` tries the capitalized filename only when the requested file
is missing from the client resources for `mowziesmobs:barakoAttack`. Switch: `barakoAttackSound`.

## Project Zulu lizard sounds

`projectzulu.MixinLizardSounds` gives the lizard AAC's `mob.lizard.hurt`, `mob.lizard.death` and `mob.lizard.idle`
(CC0 hisses and a gecko chirp, every 240 ticks or so). It had Project Zulu's own hurt sound, vanilla's
`game.neutral.die` (the player's) on death and no idle sound. Its steps play the block's step sound as vanilla mobs'
do, instead of the iron golem's walk, so Past Footsteps' `aac_projectzulu_lizard` profile (a small paw quadruped)
takes them over. Switch: `projectZuluLizardSounds`.

## Creative Sword

The `creativeSword` switch registers `adventuraarcanacore:creative_sword` in the Combat tab and enables
`minecraft.AccessorCreativeSwordKill` on both sides. There is no recipe. Only creative players get the
one-hit effect. Mob hits go straight to the owner's death handling, including hits on dragon parts, Hydra
heads and Naga segments. The accessor gives the wielder credit for drops and XP. Hits on players go through
normal player damage checks so server PvP and team rules still apply.

## Special Mobs in the Alpha Grove

`specialmobs.MixinReplacementKeepBiomes` returns early from Special Mobs' `ReplacementEntry.replace()` for a mob
standing in a biome named in `specialMobsVanillaBiomes` (default: Alpha Grove), and marks it with Special Mobs' `smi`
flag as already handled, so it stays vanilla where it walks later. Switch: `specialMobsVanillaBiomes`.

## GaiaTweaks and Biomic

GaiaTweaks 1.0.6 uses the mod ID `gaiablossom`. The pack enables faster ladder climbing, eight item frame
rotations and underground biomes in `config/gaiablossom.cfg`. Keep the autumn forest ID clear of Twilight Lake
even with forest generation off. GaiaTweaks constructs the biome during preInit.

* `gaiaSkipIntegrations` filters only GaiaTweaks' late loader from Forge's annotation lookup. Its late mixins
  change other mods, including Aether ore placement and Battle Tower loot, even with their config options off.
  The early item frame mixins still load. Keep the same setting on both sides.
* `gaiaKeepWolfCoats` leaves the coat and collar of wolves named Alfredo alone.
* `gaiaUnbindAchievements` clears the default L shortcut on the client. The player can bind it in Controls.
* `gaiaBiomicCaves` runs the enabled cave decorators after ore generation in the Biomic overworld. Biomic skips
  the dirt vein event that normally triggers them. Keep cave heights in GaiaTweaks' usual coordinates. AAC
  adds 128 to both bounds in 512-block worlds. Icy stone coats exposed surfaces and leaves the stone behind
  them alone. Test changes in newly generated chunks.

## Et Futurum sticky blocks

`etFuturumStickyBlocks` gives EFR slime its full collision height and a slipperiness of 0.8. A full cube does not receive the overlap callback EFR uses for bouncing. The early entity mixin reflects the vertical speed on landing only when the block below carries the slime marker supplied by the late mixin. Sneaking suppresses the bounce. The honey box extends to the bottom of the block. Sliding checks the player's feet on both sides. Keep this setting the same on client and server.

The same switch protects the ascent after bouncing on an EFR bed. In singleplayer, the client can pick up the integrated server's cached bounce for the same entity ID. The client lets the bed consume that entry and keeps its upward speed if it was already rising. The first impact still uses EFR's bounce.

## Golem Tweaks and Et Futurum

The `golemTweaksHealing` patch lets players right-click Et Futurum snow golems with a snowball or throw one at
them. Healing uses Golem Tweaks' `snowGolemHealAmount` (zero disables it) and extinguishes the golem. A right-click
only consumes a snowball when the golem gains health and the player is outside creative mode.

With both mods loaded, the `golemTweaksShearing` patch disables `isShearable` and `onSheared` on Golem Tweaks'
`EntitySnowGolemExtension` while Et Futurum's `enableShearableSnowGolems` is on. Match the settings on both sides.
Golem Tweaks 1.3.4 has no shearing switch. Et Futurum replaces vanilla snowmen on world join, before Golem Tweaks
checks for vanilla snowmen on their first tick. Ordinary snowmen therefore use Et Futurum's behavior. The patch
covers Golem Tweaks snowmen spawned directly or loaded from a save. Iron golems are unaffected.

## Arctic wolves

The pack leaves wolves to vanilla and turns Wild Mobs' own wolf off, so `minecraft.MixinWolfArcticCoat` carries over
its arctic coat. A plain `EntityWolf` that spawns in a biome with snow (natural spawn, world generation or spawn egg)
gets a coat flag in DataWatcher slot 23, saved as `AdventuraArcanaArctic`; a pup takes one parent's flag at random.
Slot 21 is taken by Wild Mobs', Twilight Forest's and Uralte Zauber's wolves. `MixinRenderWolfArcticCoat` draws a
flagged wolf with `wildmobsmod:textures/entity/wolf/wolf_arctic.png`, tame or not, only when Wild Mobs is loaded.
Wild Mobs' mice need nothing: its own handler already sets every vanilla ocelot and cat hunting them. Switch:
`arcticWolves`.

The pack also takes vanilla horses out of natural spawning for Mo' Creatures' horses with the general option
`removedSpawns` (default `EntityHorse`), applied in init, before JustAnotherSpawner copies the biome spawn lists in
its postInit.

## OpenBlocks graves in tall worlds

`openblocks.MixinGraveHeight` raises the top of OpenBlocks' grave search by however much the world reaches above
Y=256. OpenBlocks clamps a grave's height to its `maximalPosY` (249 by default, just under a 256-block world's top), so
with Hohenangst's 512 blocks a player who died above Y=249 got a grave there, often in the air far below where they
died. The configured margin now holds below the world's real top (Y=505 with Hohenangst). Switch:
`openBlocksGraveHeight`.

## Natura clouds

`natura.MixinNaturaNoClouds` stops Natura's cloud generator in every dimension: its clouds float as flat slabs. It
loads for Natura 2.8.19 and 2.8.24 only (`TargetMod.NATURA`, which reads the version from `mods.natura.Natura`).
Switch: `noNaturaClouds`.

## Torches

`realistictorches.MixinTorchLighting` lets every lighter light Realistic Torches' torches through
`compat.realistictorches.TorchLighting`, each into its own flame: Realistic Torches otherwise takes only the vanilla
flint and steel. Switch: `realisticTorchesLighters`.

`realistictorches.MixinTorchClock` and `MixinTorchTileIdle` put Realistic Torches' lit and smoldering torches on
`compat.realistictorches.TorchClock`: placing one starts its time, its own scheduled updates do nothing and its tile
entity, which looked for rain every tick, no longer ticks. `netherlicious.MixinTorchClock` (the soul, foxfire and shadow
torches, whose own burnout removes them) and `netherlicious.MixinBoneTorchClock` (the bone torches, which have none) do
the same for Netherlicious' torches, and let lighters relight them. Switch: `torchClock`, which also registers AAC's
smoldering torches and unlit bone torch. `aether.MixinAetherTorchClock` puts the Aether's ambrosium, hellfire and
ethereal torches, which burn forever, on the clock and lets lighters relight them, and `aether.MixinAetherTorchLook`
(client) draws them as vanilla's torch with their flame. With the Aether, `torchClock` also registers AAC's bone torches
of its flames. See [TORCHES.md](TORCHES.md).

`harvestcraft.MixinCandleClock` starts the clock when a HarvestCraft candle is placed and lets lighters change
its flame. Requires HarvestCraft, Realistic Torches, `torchClock` and `harvestCraftCandles`. AAC registers the
other flames, smoldering and unlit candles, and permanent creative candles for structures under the same switches.

## Chests

Twilight Forest 2.8.9 replaced `TileEntityTFChest.func_145977_a` with `getAdjacentChest`. AdjaChest beta10
still shadows the old method. With both mods installed, `core.TwilightChestTransformer` supplies that method
before Mixin resolves the shadow. It asks Twilight Forest for the adjacent chest and returns true if it found
one. Older versions keep their own check. Use `adjaChestTwilightForest` on both client and server.

AdjaChest pairs a chest with one neighbor of its kind facing the same way, so any number of chests can stand side by
side. `minecraft.MixinBlockChestSneakPlace` and `MixinTileEntityChestPairs` (early, with AdjaChest) make a chest placed
while sneaking pair only on purpose: placed against the side of a single chest of its kind, it pairs with that one and
takes its facing; placed anywhere else, it stays single. `MixinItemStackPlaceClick` notes the face it went against. Such
a manual chest never pairs on its own later and no neighbor takes it; it keeps and sends that in its tile entity. Both
mixins run after AdjaChest's (priority 1100) to reach the methods it adds to vanilla's chest. Switch:
`chestSneakPlacing`.

`aether.MixinAetherChestPairs` and `MixinAetherChestBlocks` pair the Aether's Skyroot, Elysian and breakable treasure
chests, copies of the old vanilla chest that join every neighbor, as AdjaChest pairs vanilla's, sneaking included. The
server picks each pair (`compat.chests.ChestPairs`) and sends it; mimics pair with nothing. Switch: `aetherChestPairs`.

## Button appearance

`minecraft.MixinButtonTextures` runs on the client when Minecraft uploads `minecraft:textures/gui/widgets.png`.
It tiles a resource over the disabled, normal and hovered button rows. The two language sprites keep their globe.
Vanilla, Forge and Custom Main Menu share this sheet. The same hook replaces the backgrounds baked
into the Panoramaxxing and Vintage Resourcify gears and the Waystones menu controls. It checks the
ARGB pixels of each shipped sprite before drawing so resource pack replacements stay intact.
Pin and removal actions keep their colors. The floating pin and atlas markers are separate artwork.

The `buttons` category of `config/adventuraarcanacore.cfg` controls this at runtime. Saving the AAC config
reloads the loaded sheets. Resource pack reloads also pick up changes to the source PNG.

* `enabled` turns the style on or off. An unreadable texture also leaves the original sheet intact.
* `catalogue` and `serverUtilities` apply the same style to each mod's stock buttons.
  ServerUtilities keeps the rest of its widget sheet, icons and colored status overlays.
  Resource packs can replace individual faces. Both switches default to true.
* `nei` applies the selected texture to NEI navigation and recipe buttons, keeping NEI icons and custom faces.
* `neiDisabledContrast` matches disabled NEI labels and neutral icons to vanilla's gray and lightens
  the disabled favorite and error icons. It requires `enabled` and `nei` and only changes NEI's stock colors.
* `cookingForBlockheads` styles the four stock cookbook sorting buttons and brightens the
  letter and graph axes. Custom sprites keep their own artwork. Defaults to true.
* `stoneWaystoneEntries` defaults to true. For destination rows, `minecraft.MixinWaystoneEntryTexture`
  binds an unmodified copy of the current resource pack's widget sheet. Turn this off to use the shared style.
* `texture` defaults to `minecraft:textures/blocks/planks_spruce.png`. Use a full resource path including the extension.
* `hoverColor` defaults to `#F5AB42`. `hoverOpacity` defaults to 30 percent and accepts 0 through 100.

## Video settings and menu input

* `angelicaWheel` delivers wheel notches consumed by the input tick to Angelica's video
  settings and Iris lists on their next draw. Events already processed during drawing
  stay on Angelica's own path. This works independently of Scrolling Extras.
* `angelicaScrollbar` tracks the video settings scrollbar every frame. The point
  grabbed on the thumb stays under the pointer.
* `angelicaSliderDrag` keeps the video slider visible and active outside its track
  until the left button is released.
* `angelicaSliderPrecision` uses physical pixels for slider input. Hold Shift before
  clicking or during a drag to move one option step per two physical pixels.
  Fine adjustment lasts until mouse-up. Max Framerate moves in steps of 1 FPS.
* `resourcePackHeader` clips both resource pack list headings to their list bounds
  when Clear My Background removes the opaque strip behind the toolbar.

## Scrolling Extras

When Scrolling Extras is installed and enabled, these client patches use its wheel
duration, easing and step multiplier. Each switch is under Patches and takes effect
after a restart. The target mod and Scrolling Extras are both optional. Without the
public API, each list keeps its original wheel handling.

| Switch | Lists |
| --- | --- |
| `scrollCarbon` | Carbon's fixed and variable height lists. Child widgets handle wheel input first. |
| `scrollCatalogue` | Catalogue mod list and description pane. |
| `scrollIris` | Angelica shader packs, shader options, atlas packs and dynamic lights. |
| `scrollCodeChickenCore` | NEI option panes. Slots with row snapping keep it. |
| `scrollServerUtilities` | ServerUtilities panel scrollbars. |
| `scrollStructureMemory` | Filtered structure records. |
| `scrollAtlas` | Antique Atlas scrollbars, including the horizontal marker picker. |
| `scrollBattlegear` | Battlegear config text lists. |
| `scrollProjectZulu` | Project Zulu spawner lists. |
| `scrollWaila` | Waila tables, including enchantments. |
| `scrollShaderTuning` | AAC's own `/shadertune` slider list. |

Scrolling Extras handles Hodgepodge lists, Angelica's Reese options and NEI
`ScrollContainer` itself. Leave ModularUI 2 and LLibrary on their own animations.
Catalogue, Carbon and the shader tuning screen follow the physical pointer each frame
while their scrollbar is held. Grabbing a thumb stops wheel motion immediately.

## Spectator command completion

`spectatorCompletion` adds `spectator` to the first argument of `/gamemode` and its
subclass `/defaultgamemode` when Et Futurum registers spectator mode as game type 3.
Salutation requests completions from the server, so `minecraft.MixinSpectatorCompletion`
runs on integrated and dedicated servers without requiring Salutation. Vanilla checks
permissions before asking the command for matches. Player names and the `sp` alias
keep their existing behavior.

## Catalogue Vintage

`catalogueIcons` loads list images as their rows become visible. A spinner occupies
the icon slot while a worker decodes and scales the image. The client owns the
resource manager, texture uploads and Catalogue's cache. Only rows without an image
look up a fallback item in the creative tabs and item registry. The first registry
lookup indexes the first item for each mod so later rows skip the scan.

`catalogueMetadata` fills gaps in Catalogue Vintage 1.0.8 on the client. The
`catalogue` mixins leave Forge metadata and the mod jars alone. Catalogue's own overrides
and the installed mod's values take priority. AAC strips formatting codes from links,
adds a missing scheme and falls back when the result is unusable. It also handles null
custom properties from coremods. Only the retired Plant Mega Pack homepage is redirected
to the archive. Salutation's `version` override applies to the unresolved placeholder
in its 1.0.2 jar. Both versions change in Catalogue only.

The tables in `assets/adventuraarcanacore/catalogue/` use exact Forge mod IDs. Add
`website`, `issues` and `license` to `angelic.json` or the relevant third-party file.
See [A through L](catalogue/third-party-a-l.md) and [M through Z](catalogue/third-party-m-z.md)
for sources. Omit unverified licenses and disabled trackers. AAC makes no network requests.

`logos.json` supplies `logo` for a banner and `imageIcon` for a square list icon.
Use `domain:path` for a Minecraft resource or `/path` for a file inside that mod's jar.
Use `@modid/path` to read a parent mod's jar for a synthetic child without its own
source file. Use only published project artwork. Existing item icons take priority.
AAC retries missing images and non-square list icons before Catalogue
validates and caches them. List icons use transparent padding to keep the original proportions.
The source images retain their original resolution. AAC limits the uploaded textures to
64 pixels for list icons and 512 pixels for banners.

With Minemoticon installed, AAC registers the hidden `aaclicenses` pack and prefixes
the displayed license with one emoji. Existing emoji prefixes survive. The optional
`icon` field selects a shared Angelic footer badge or Minemoticon's LGPLv3 badge when
the license matches. Other entries use standard icons by license family. The license row
passes wide badges to Minemoticon's renderer with their original proportions and reserves
space for the text. LGPLv2.1 keeps a version-neutral badge. See the
`Catalogue-*-NOTICE.txt` files in `assets/adventuraarcanacore/licenses/` for art credits.

`catalogueLayout` adjusts the mod details header independently. Long names scale down,
then use an ellipsis. The mod ID moves above the version when the two strings cannot
share a line. If any action label would overflow, all three buttons show just their
icons. Hover over a compact button or truncated text for the full label.

## Carbon Config

`carbonConfig` lets Carbon handle Forge settings on the client. Angelica loads Forge configuration
before Carbon installs its transformer. The RetroFuturaBootstrap plugin fills in the missing constructor
hook and leaves an existing Carbon hook alone. Registration starts at Minecraft startup, after FML
installs the remapper. AAC adds early GTNHLib configs under their declared mod IDs when Carbon
builds the menu. Carbon still applies its own Forge support switches and blacklist.

The client patches live in `compat/config`. Each has its own restart switch under Patches.

* `catalogueDistantHorizons` enables the Config button for Distant Horizons in Catalogue Vintage.
  It opens the same screen as the Distant Horizons button in Options, even without Carbon.
* `scrollPlantMegaPack` adds wheel input to Plant Mega Pack's string lists, with easing
  when Scrolling Extras is enabled. `pmpListBackground` clips the rows and uses Clear
  My Background's list texture. Both also apply in the original menu without Carbon.
* `carbonArchaicFix` shares ArchaicFix 0.8.2's early Forge configuration with Carbon.
  With `carbonReload`, its native listener updates fields after saves and restores.
  Restart requirements and limits come from the original configuration.
* `carbonNEI` exposes inventory, search, tooltips, Item Zoom, bookmarks and history from GTNH NEI's
  `config/NEI/client.cfg`. With `carbonColorPicker`, AngelLib swatches cover the recipe marker,
  Item Zoom name, history and craftables dividers and both item group states. Carbon backups restore the exposed preferences. NEI owns the bookmark and history
  files. Changing storage in a world saves and reloads the affected panel through NEI. From the main
  menu, NEI picks up the setting when a world opens.
  With `carbonTools`, the in-game footer opens panel layout, item sorting, presets or the full NEI
  Options screen. The editors use NEI's registered options and return to Carbon. Shortcuts stay in
  Minecraft Controls.
* `carbonLLibrary` exposes LLibrary 1.5.2's six preferences in Carbon. LLibrary still
  owns `llibrary/config.dat`. Native saves and backup restores refresh the same
  properties. The accent uses the AngelLib picker when `carbonColorPicker` is on.
* `carbonPlantMegaPack` edits the 37 options in Plant Mega Pack 4.33's `settings.cfg`.
  Content changes need a restart. The anvil opens the original menu. With `carbonTools`,
  Customize Plants and Decorators open the native editors for their separate files.
  `pmpOptionNames` also works without Carbon on clients and servers. It lets the loader
  read the Sky rate and healing salve percentage under both the old and saved names.
* `carbonDistantHorizons` opens that screen in Carbon. The quick settings and advanced categories
  share the same entries. Saving runs Distant Horizons' UI callbacks and writes its own TOML file.
  With `carbonOriginalSettings` enabled, the anvil opens the original Distant Horizons screen.
* `carbonFileIcons` clears the previous tint before Carbon draws a file icon at the top of a scrolled list.
* `configColorPicker` adds RGB swatches for the hover and loading bar colors in the Forge settings.
  Both keep their six-digit hex format. Hover opacity stays separate.
* `carbonColorPicker` adds the AngelLib picker beside Forge fields registered with AngelLib ColorEntry.
  Clicking a swatch opens the picker directly. Accepting a changed colour enables that row for editing.
  Waila and AET use decimal RGB, Bogo Sorter uses signed ARGB, and FindIt uses eight hex digits.
  Older Ping Display keeps the 0x prefix. BetterAchievements arrow colors show swatches for
  `#RRGGBB` values and leave the full field available for `rainbow` expressions.
  Netherlicious fog and sky colors keep their decimal RGB values. The translation keys
  use the biome name before the comma because the original keys include an equals sign.
  Carbon shows the default in hex and decimal and marks these colors for a game restart.
  Angelica menu blur gradients keep all eight ARGB digits, including opacity.
  BiblioCraft reading glasses use decimal RGB. Modular UI debug colors accept #RRGGBB and
  #AARRGGBB. Named colors keep the text editor. Fully transparent picks save as #00000000
  because Modular UI treats other zero-alpha values as opaque.
  Carbon still owns undo and saving.
* `dashboardHotbarRGB` adds `hotbarNumberRGB` to Dashboard's editor.cfg. A blank value uses
  the existing chat color. Carbon and Dashboard's hotbar editor open AngelLib's RGB picker.
  Shift-click the color in Dashboard to reset it. The preview and the HUD share the same draw call.
* `carbonSlotGrids` opens a 3x3 grid for Dashboard hotbar keys and DuraDisplay text.
  Dashboard counts from the top left at 0. DuraDisplay follows the number pad.
  Escape or Cancel leaves the setting alone.
  With `carbonLabels`, DuraDisplay text, bar and color folders include the module name.
* `carbonFiles` selects one populated instance per file and owner, corrects known temporary
  readers, and includes early Et Futurum, Gaia Blossom and lwjgl3ify settings.
* `carbonOriginalSettings` keeps Forge's original settings screen available from the
  anvil button next to Carbon's import and export buttons. The shortcut appears for a
  single mod with a usable Forge screen. Mods registered with GTNHLib that have no GUI
  factory get the same generated screen as in Catalogue. Forge's chunk override editor
  and lwjgl3ify's scroll test remain available on the original screens.
* `carbonBackupReturn` closes the backup selector on Back or Escape. Carbon normally
  pushes the file list on top, keeping both screens active and obscuring the panorama.
* `carbonWheel` counts wheel steps as reported by lwjgl3ify. Carbon otherwise divides
  each step by 120 and drops the fraction. On screen initialization the patch also
  clears wheel movement left over from the previous menu. LWJGL 2 keeps its original conversion.
* `carbonListHover` uses Carbon's hovered row to collect tooltips. A wheel event uses
  the current pointer position to find its target. Both avoid asking every row to scan
  the preceding rows to figure out whether it is under the cursor.
* `carbonHideLogo` removes the top left Carbon mod page button and its click target.
* `carbonBackground` keeps Clear My Background visible under the settings list, toolbar and dropdowns
  when both mods are loaded. Carbon still draws its list shadows and controls.
* `carbonPrompts` uses white text with a shadow for restart and confirmation messages.
* `carbonColumns` gives nested folders more room while reserving space for value editors.
  Below 660 scaled pixels it uses Carbon's two-column navigation. Wider screens
  keep the user's layout preference.
* `carbonDashboardWidgets` hides Dashboard's `uraltezauber:magic_stats` and
  `bettersleeping:sleep_bar` on Carbon screens. Closing settings restores their usual
  visibility without changing the HUD layout. The sleep bar uses `betterSleepingDashboard`.
* `carbonWrapLabels` wraps long setting and folder labels across two lines, with an
  ellipsis for longer names. Search and tooltips still use the complete label.
* `carbonTooltips` puts a space before a different raw key, hides case-only repeats and
  moves long keys and resource IDs to the wrapped description. Descriptions start at
  normal font size. Long text loses blank lines before shrinking in whole screen pixels.
  Extra pages appear every seven seconds when even the smaller text would overflow.
* `carbonTools` adds direct shortcuts beside Back. VDI supplies HUD positioning, mob
  overrides and logo previews. Minemoticon supplies fonts, emoji packs and server cache.
  Wawel Auth supplies a Carbon page for its local JSON settings. AAC displays Dynamic
  Surroundings' sound categories with short names for AA Soundscape and An Extra Touch
  pickups. Pickup labels include the mod ID when names collide. Search matches the full
  sound ID. On save, the mod writes the edited list, Carbon saves the Forge file and
  Dynamic Surroundings refreshes its sound registry. These shortcuts work independently
  of the Forge button. Salamander and Dashboard require a world for the expression and
  HUD editors. `carbonExpressionFace` uses Salamander's animated face beside the label.
  Even Mo' Bends opens its animation editor. Waila opens its HUD and module
  screens. Battlegear opens its screen customizer.
* `carbonVisibility` skips properties and category trees hidden by Forge's `showInGui`.
  This keeps internal data such as Dynamic Surroundings' sound lists out of the generic
  editor. Resetting a file also skips hidden settings.
* `carbonValidation` keeps numeric bounds, allowed values, text patterns, sliders and
  list length limits. Decimal sliders display the closest tick to the stored value.
  Empty text is accepted where valid. A new blank placeholder that
  fails validation is discarded on save. Existing values and mod defaults remain usable.
* `carbonArrayIndex` saves the row being edited, including after moving it. When a row
  has no corresponding default, its reset button restores its starting value.
* `carbonBattlegear` updates the renderer switches and HUD offsets on save and restore,
  so the native editor cannot write stale values back on close.
* `carbonConfigKeys` makes the Waila and Better Foliage config keys open the same
  settings as Catalogue when Carbon owns the mod's factory. The original handlers
  still check the key and screen context. Disabling the override or blacklisting
  the mod keeps its original menu. Carbon's anvil still opens the native editor.
* `carbonWaila` updates the HUD and shows server-controlled modules as read-only with
  their effective values. File resets skip those modules.
* `carbonOlderPing` keeps Older Ping Display 1.1.0 on the same configuration object and
  reloads its display options. `carbonVrap` calls VRAP 1.0.3's normal setting handler.
  Both releases otherwise apply changes only through their Forge screens.
* `carbonReload` routes saves and backup restores through the same FML bus as Forge's
  `GuiConfig`. Carbon still sends one change event, checks for a veto and sends its post
  event. Backup restores match values by category and key, preserving defaults, ranges
  and restart flags. For GTNHLib, AAC uses the registered configuration and the field parser to apply
  changed local options. Synced fields apply at the main menu. In a world, server values
  and options requiring a world restart stay unchanged. Game restart settings never apply
  live. Forge gets its own general and chunk loading IDs for saves and backup restores.
* `carbonRestarts` copies restart requirements from parent categories to their properties
  when Carbon opens a file or restores a backup. Game restart takes priority over world
  restart. Carbon reads these flags for both row icons and its save prompt. OpenMods,
  OpenBlocks, Wild Mobs, Recurrent Complex and Village Names also set restart requirements
  in their original screens. AAC applies those rules to the corresponding categories.
* `carbonLabels` reads the merged language table on resource reload. A scoped label takes
  priority over a native key. If Forge supplies only the raw name, AAC tries
  `<mod>.config.<category>.<property>`. A case-insensitive match must be unique.
  Missing labels fall back to the category or property name split into words.
  Descriptions fall back to the Forge comment. The saved keys and enum values stay unchanged.
* `carbonMobGroups` requires `carbonLabels`. It groups Mob Rewind's Mobs options by creature
  and shortens common spawn labels. Hover for the full name. These folders exist only in the menu.

To add a tool to a mod we maintain, send one Forge IMC string message from its client
init handler when both `adventuraarcanacore` and `carbonconfig` are loaded. Target
`adventuraarcanacore`, use `carbonScreen.<translation key>` as the message key and pass
`MyScreen.class.getName()` as the value. Use `carbonScreenInGame.<translation key>` for
tools such as Server Cache that should stay visible but disabled outside a world.
AAC uses the sending mod ID. The screen needs
a public constructor taking the parent `GuiScreen`. Save edits in the tool and return to
that parent on Done or Cancel. Keep the label in the mod's own language file. Neither
Carbon nor AAC needs to be a build dependency of the mod.

For settings stored outside Forge, send `carbonPage.<translation key>` instead. Supply
the class name of a public `Configuration` subclass with a public no-argument constructor.
Populate its properties from the current settings, return the source file from
`getConfigFile()` and override `save()` to write and reload the mod's own format. Keep
the Forge parser away from non-Forge files. AAC opens a single category directly.
See Wawel Auth's `GuiFactory.LocalSettings` for an example.

For a local mod with a named Done handler, listen for file-wide
`ConfigChangedEvent.PostConfigChangedEvent` on the client FML bus. Match the mod ID and a
null config ID. Share the same apply method between the native Done handler and this
listener. Keep the registered Forge configuration instance in both paths. Replacing it on
Done leaves Carbon editing a stale copy. Refresh caches and preserve server overrides
on remote connections.

Keep all translations for mods we maintain in each mod's own language files, including labels
used only by AAC's menus. Mob Rewind supplies its compact labels under `mobrewind.config.mobgroup.*`.
Use the keys supplied by Forge, including GTNHLib's lowercase property keys.
For third-party settings, add a line to AAC's language files or a resource pack.
Use the exact mod ID, path relative to `config/`, qualified category and optional property.
Use forward slashes. For example, these keys change one Waila label and a Dashboard choice.

```properties
adventuraarcanacore.settings/Waila/Waila.cfg/general/waila.cfg.fontcolor/title=Text color
adventuraarcanacore.settings/dashboard/dashboard/editor.cfg/editor/armorDurabilityStyle/value/PERCENT=Percentage
```

End a category or property key with `/title` or `/description`. Use `/value/<stored value>`
for a choice in the suggestion list.

## Main menu info button

`mainMenuInfo` draws a pixel info icon in place of the `aacInfo` button's text. The tooltip lists
Forge's current branding lines followed by the tooltip text from Custom Main Menu. The pack sets the
position, copyright line and separate pack version label in `config/CustomMainMenu/mainmenu.json`.
Other buttons and menus without `aacInfo` keep their normal behavior.

## Singleplayer world list

`minecraft.MixinWorldListScrollbar` (early client, with Wawel Auth) moves the scrollbar and its drag target
four pixels to the right, leaving a five-pixel gap after the account faces. Switch: `worldListScrollbar`.

`minecraft.MixinWorldListText` (early client, with Wawel Auth) shortens each line to end five pixels before
the face. It measures from the text position after Et Futurum shifts it for the thumbnail and keeps the
last-played date on the folder line when it fits. Switch: `worldListText`.

## FluxLoading backgrounds and progress

With Et Futurum's `modernLoadingScreen` enabled, `etfuturum.MixinLoadingScreenRenderer` uses FluxLoading's
background under Et Futurum's title, progress bar and subtitle. The chunk grid stays hidden while the image
is available. `etfuturum.MixinLoadingScreenHooks` starts the bar with the integrated server and preserves its
progress through login. Without a FluxLoading image, Et Futurum draws its usual screen. Switch: `fluxLoadingProgress`.

`minecraft.MixinPanoramaFrameRate` (early client) checks Panoramaxxing's active background during the
integrated server wait loop. Each frame sleeps only for the time left at the configured frame limit, targeting
up to 60 FPS. Switch: `panoramaFrameRate`.

`panoramaxxing.AccessorPanoramaRenderer` checks the renderer's active camera, including pack overrides.
With `panoramaPreview`, AAC samples the stock moving menu camera ahead of time while waiting for the
server. The client draws each sample with Panoramaxxing. A second lwjgl3ify context interpolates the
captured skybox slices while the client sets up its world and terrain offscreen. The presenter owns the
window until the handoff. It never touches Minecraft's framebuffer, renderer or textures in use by the
game. Capture is capped at 48 frames spanning 12 seconds, at most 320 pixels along the longer edge.
Other camera clocks, custom camera settings, missing SDL support and unavailable shared contexts keep
the normal render path. Resize, running out of samples and the start of the fade return the display
to Minecraft.

With `worldLoadingInfo`, the Et Futurum bridge and FluxLoading HUD use the same six-stage view.
A thin bar counts completed stages. Set its color, position, width and scale in `loadingwidget`. The line above it names the mod and its
current action. Known counts appear at the right. Just Another Spawner reports spawn rules, biome
spawn lists and saving separately. `worldLoadingMemory` shows heap use when F3 is enabled. See [World loading](WORLD_LOADING.md) for the event
order and timing sources. These options require `fluxLoadingProgress`.

## FluxLoading screenshots

FluxLoading 0.0.10 crops the last screenshot to the window size at world selection. Resizing during loading
then stretches that crop. `fluxloading.MixinWorldLoadingScreenOverhaul` (client) uploads the full screenshot
once and centers it over the current viewport on each draw, including the fade. The world list keeps its
square thumbnails. Switch: `fluxLoadingResize`.

Angelica's `RenderChunkEvent` fires on empty passes and shadow passes too. `fluxloading.MixinInitialTerrain`
(client) keeps FluxLoading's normal chunk count, but waits until the camera section is built and the main view
contains terrain. `distanthorizons.MixinLoadingTerrain` checks the buffers Distant Horizons submits for that view.
If its list is empty, it gets up to 1.5 seconds after nearby terrain appears. A dimension without a distant
render pass skips that wait. The whole check times out five seconds after the first in-world HUD frame, then
FluxLoading applies its usual delay and fade. Switch: `fluxLoadingTerrain`.

With `fluxLoadingPause`, AAC holds the camera from texture installation until FluxLoading disposes
the overlay. Without a screenshot or panorama, there is no pause. F1 still allows the loading HUD
to draw. Disconnecting or losing HUD callbacks for ten seconds releases the controls.

In private single-player, AAC discards gameplay input and protects the host from damage.
`minecraft.MixinLoadingWorld` and `minecraft.MixinLoadingWorldClient` hold both clocks. Scheduled
block updates stay in the queue. The server skips random ticks, weather and entity and tile updates.
It still prepares queued chunks for delivery and runs PlayerManager and Supernova lighting.
Once terrain is ready, the integrated server pauses through the extra wait and fade.

With `fluxLoadingAudio` enabled, private worlds fade in at the same rate as the picture.
The live mixer stays just above zero under the opaque overlay so Minecraft keeps its ambient
loops. The saved sound settings stay unchanged. This option requires `fluxLoadingPause`.

On dedicated servers and in LAN worlds, only the camera is held. Gameplay input, sound and the
server simulation continue. These mixins load on the client only.

FluxLoading starts its fade after chunks render, but only finishes it if a screenshot exists. On the first
visit to a save this can lock the mouse indefinitely. `fluxloading.MixinLoadingTransition` (client) checks
that the current save supplied a texture before starting the fade. It keeps hotbar items hidden while the
screenshot is opaque and releases the mouse on disconnect. Switch: `fluxLoadingTransition`.

Disabling FluxLoading thumbnails only disables their display. `fluxloading.MixinWorldThumbnails` and
`AccessorFluxLoadingConfig` (client) also skip making the square image in that case, leaving Et Futurum
to write `icon.png`. FluxLoading still saves `last_screenshot.png`. Switch: `fluxLoadingThumbnails`.

## Better Foliage short grass with shaders

Better Foliage 2 draws its short grass while rendering the block underneath. Angelica gives both the ground
block's shader material, so Complementary shades the upright blades like the sides of a solid block.
With a shader pack active, `betterfoliage.v2.MixinGrassRenderer` gives the crossed squares the material of
vanilla tall grass (metadata 1). It clears the override after each draw, including on failure. Both the
single and mixed texture paths use this hook. The client switch is `betterFoliageShortGrass`.

## Salt grass color

SaltyMod renders a biome-tinted `grass_top` overlay on its untinted `salt_grass` block. Better Foliage 2
sees a white multiplier and falls back to the average color of the underlying texture. With
`betterFoliageSaltGrass` enabled, `betterfoliage.v2.MixinSaltGrassTint` uses the overlay's color at the same
coordinates for salt grass tufts. This works independently of shaders and leaves snow-covered tufts alone.

## Better Foliage across threads

`betterfoliage.MixinBlockFilterCache` (client) gives Better Foliage's `BlockFilterSet` a `ConcurrentHashMap` for the
answers it caches per block and metadata, in place of a `HashMap`. Angelica builds chunk meshes on several threads, each
asking the filters about the blocks it draws; a lookup during another thread's put could see the key and then read
null, which crashed the game with a NullPointerException in `BlockFilterSet.matches`. Switch: `betterFoliageFilterCache`.

## Structure Memory scans

`structurememory.MixinStructureMemoryMarkKey` (client) unbinds the hidden N shortcut for marking a spot.
Structure Memory registers only the screen key in Controls. The screen still has its Mark here button.
Switch: `structureMemoryUnbindMark`.

`structurememory.MixinStructureKindTracked` (client) overwrites `StructureKind.isTracked`, which Structure Memory asks
about every block of the two chunks it scans each tick. It walked every rule of every structure kind and copied the
kinds' array (`values()`) on each call, a fifth of the client thread's time in the pack. The rules are fixed and name
vanilla blocks only, so the blocks they name and their metadata are gathered once, through the `AccessorStructure*`
accessors, into an identity map of metadata bits. Switch: `structureMemoryTrackedBlocks`.

`structurememory.MixinMemoryStoreWorldKey` (client) adds the save folder, or the server address, to the key Structure
Memory files a world's memory under, which was the seed or the spawn point alone. Switch: `structureMemoryPerSave`.

## Distant Horizons chunk scans

For GTNH 3.4.1.1, `distantHorizonsBlockStates` compares adjacent blocks by block and metadata, treats air
independently of metadata and checks DH's shared wrapper cache. DH still handles every cache miss and fires
its wrapper creation event. `distantHorizonsChunkHash` computes the same hash as `Objects.hash(x, z)` with
primitive integers. Each switch controls one common mixin. Recheck both overwrites and the three-argument
cache lookup when updating DH.

`distantHorizonsChunkTasks` schedules each neighboring chunk separately and checks the generator and level
before each load. GTNH 3.4.1.1 excludes the ticket from simulation when it is created. See the
[Biomic preview investigation](BIOMIC_LOD.md) for the separate generator API.

## Supernova compatibility

Supernova 0.1.3 handles server light updates and empty-section skylight itself. The old server readiness
and skylight patches only applied to 0.1.2.

## Supernova color strength

`supernova.MixinSupernovaColorStrength` (client) replaces Supernova's `TintBlendMode.hueConfidence`, which fades a
light's color toward white the dimmer it is (level / (60 - 3 level): 18% at level 7, half at 12, all only at 15), with
the curve in the general option `coloredLightStrength`: `supernova` (unchanged), `linear` (level / 15), `strong`
(its square root) or `full`. The option is read per call, so a change shows once chunks rebuild. Switch:
`supernovaColorStrength`.

## Colored dynamic lights and /lightcolor

`minecraft.MixinEntityLightColor` (early, client, with Angelica) gives `Entity` an `angelica$getLuminanceRGB`, which
Angelica's dynamic lights otherwise leave white (the interface's default). `compat.angelica.DynamicLightColor` works it
out: held, worn (armor and bauble slots) and Backhand off-hand block items, and dropped ones, take the color
Supernova gives their block (`compat.supernova.SupernovaColors`, by reflection); other items the general option
`itemLightColors` (`compat.ItemLightColors`); lava buckets lava's; burning entities fire's. Several lit items mix by
their brightest channels. Switch: `coloredDynamicLights`.

`/lightcolor [hand]` (`compat.supernova.GuiLightColor`) has red, green and blue sliders for the block under the crosshair,
or the held item. A block's Apply writes `config/supernova-colors.cfg`, registers the color with Supernova and relights
the chunks within two of the player (the client's copy and the integrated server's), so placed and held ones change
together; on a multiplayer server its own file decides. An item that isn't a block goes to `itemLightColors`. Reset
takes the entry out and puts back the color the block had when first opened that game (Supernova's reload only adds
entries, so a removed line's built-in color comes back otherwise only on restart).

## Colored light debugging

Two client commands (`compat.angelica.BlockLightDebug`, `HandLightDebug`, sharing `ColoredLightDebug`) trace colored
light from the light engine to the vertex colors. `/lightdebugblock [x y z]` traces the block under the crosshair: the
vanilla, R/G/B block and R/G/B sky light at it and in front of the face looked at, on the client and the integrated
server, as Angelica's `BlockLightProvider` reports them, with the tint mode and the time-of-day sky reduction; then it
rebuilds the block's section. `/lightdebughand` reports the held item's dynamic light (Angelica's luminance, its color,
the player's light) and why Angelica's dynamic lights are on or off (mode, forced with shaders, shader pack in use), then
traces the block under the player. `angelica.MixinChunkBuildTintDebug` hooks
`AngelicaChunkBuildContext.applyBlockLightTint` for the traced block: per face, whether colored light is on, whether the
quad's R/G/B and sky light are valid (the tint is skipped when neither is), the light it tints with, the tint, and the
vertex colors before and after. Chat gets a line per face; the log (`[lightdebug]`) gets every corner.

Either takes `emit [0-15]` (`compat.angelica.EmissionOverrides`), for the game only: `/lightdebugblock emit` sets the
block type's light value, so every block of it emits, re-registers its Supernova color at that level and relights nearby
chunks; `/lightdebughand emit` replaces the luminance Angelica's dynamic lights give the held item (by item and damage),
held or dropped (`angelica.MixinDynamicLightsEmission`, early). Without a level, emit toggles between full and the
subject's own. Switch: `coloredLightDebug`.

## Netherlicious lanterns

Netherlicious registers most of its lanterns with a plain ItemBlock. `netherlicious.MixinLanternBaubleItems` (common,
with Baubles Expanded) redirects `ModBlocks.registerBlock(Block)` so every `LanternBase` gets
`compat.netherlicious.LanternBaubleItem` instead, under the same name: the same item, worn in a belt slot like Et
Futurum's lanterns. Redstone lanterns are left out: a lit one drops as the unlit block, so worn it would never light. `netherlicious.MixinEfrineLanternBauble` makes the shared `ItemBlockEfrine` a belt bauble that only
its lanterns can be equipped as. `compat.netherlicious.NetherliciousLanterns` registers `LanternBase`, hanging at
metadata 1, with Even Mo' Bends' `net.gobbob.mobends.api.WornLanterns` by reflection, so worn ones hang from the belt.
Switch: `netherliciousLanternBaubles`, the same on client and server.

`supernova.MixinNetherliciousLanternColors` (common, with Supernova) sets lantern colors at the end of Supernova's
`NetherliciousColors.register`, before `supernova-colors.cfg` is read, so the file still overrides them: the fire
lanterns (plain, gold and Efrine) 15, 12, 5 like Et Futurum's lantern instead of white, and the lit redstone lanterns
15, 3, 3, the hue of Supernova's redstone torch, instead of none (white). Switch: `netherliciousLanternColors`.

## Twilight Forest firefly glow

Twilight Forest draws its fireflies' glow in the solid pass, before water: the firefly blocks (`TileEntityTFFireflyRenderer`,
an additive glow over the body) and the glowing tiny and ambient fireflies (`RenderTFTinyFirefly`, for
`EntityTFTinyFirefly` and `EntityTFMobileFirefly`). The glow wrote depth, so the water behind it was skipped and the
glow showed over the bare background: a dark halo cut into the water, with and without shaders. The blocks now render
in both passes (`twilightforest.MixinFireflyRenderPasses`), the body in the solid pass and the glow in the translucent
pass after water without depth and with full block light and no sky light, so shaders don't tint it the sky's blue
(`MixinFireflyRendererGlow`); the fireflies render in the translucent pass only
(`MixinTinyFireflyPass`), with depth writes off (`MixinTinyFireflyDepth`). The switch is `twilightForestFireflyGlow`.

With that patch and `twilightForestFireflyShader` enabled, an active Angelica shader pack replaces the flat glow
on each firefly and the flashes around fireflies and placed jars. The same mixins send the positions, sizes and
pulse levels to `compat.twilightforest.FireflyGlow`. It follows the tail as a mounted firefly turns, skips shadow
passes and draws all visible lights in one batch at the end of world rendering. A small yellow-green core fades
into a soft green halo. Solid blocks still hide the lights. Switching shaders off or a shader compilation failure
restores Twilight Forest's glow.

The separate `twilightForestFireflyColors` switch works with or without a shader pack. With Supernova installed,
`supernova.MixinTwilightFireflyColors` gives both `TwilightForest:tile.TFFirefly` and `TwilightForest:tile.TFFireflyJar`
green block light (10, 15, 7) at the end of `TwilightForestColors.register`. Entries in `supernova-colors.cfg` still
take precedence. Use the same switch on client and server.

## WAILA with Chromatic Tooltips

Chromatic Tooltips Compat overwrites WAILA's `OverlayRenderer.doRenderOverlay` to draw the box in its own style, without
the `glPushAttrib`/`glPopAttrib` WAILA wraps it in. The block's icon goes through `RenderItem`, which leaves blend and
alpha test off after a flat icon (plants, doors) and blend off after a block one (fences). `RenderGameOverlayEvent.Post`
handlers that run after WAILA's and count on vanilla's HUD state then draw their transparent pixels black: Better
Sleeping's sleep bar and bed, whose handler is registered for the event's base class and so runs after every NORMAL
`Post` handler. `waila.MixinOverlayRendererGlState` saves and restores WAILA's mask around the method again. Client only;
loads with both mods. Switch: `wailaChromaticGlState`.

## WAILA and Vintage Damage Indicators

Vintage Damage Indicators shows the mob under the crosshair, so WAILA's box for it repeats it.
`waila.MixinRayTracingHideLiving` clears WAILA's target in `RayTracing.fire` when the crosshair is on an
`EntityLivingBase`, as if looking at nothing: no tooltip is built and no box drawn. It does the same for the parts of a
living multipart mob, which WAILA showed as "unknown": an `EntityDragonPart` whose `entityDragonObj` is living
(MobRewind's and the Colossoteus' parts), or an entity that a living entity's `getParts()` returns (Twilight Forest's
Naga segments, the Aether's dragon parts). The second is a search of the loaded entities, done once per entity looked
at. Other entities keep their box. Client only; loads with both mods. Switch: `wailaHideLiving`.

## WAILA details while sneaking

The mod name at the bottom of WAILA's box and Wawla's light level only show while the player sneaks, as Waila
Harvestability's `sneakingonly` settings do for its lines. `waila.MixinHUDHandlerBlocksModName` and
`waila.MixinHUDHandlerEntitiesModName` wrap the `List.add` calls in `getWailaTail` (one for blocks, two for entities:
the name and its "Unknown" fallback) and skip them when not sneaking. Client only; loads with WAILA. Switch:
`wailaModNameSneaking`. `wawla.MixinAddonGenericTilesLightLevel` wraps the `IWailaConfigHandler.getConfig` calls in
`AddonGenericTiles.getWailaBody` and reads `wawla.light.lightLevel` as off when not sneaking; the setting itself is
untouched. Client only; loads with WAILA and Wawla. Switch: `wawlaLightLevelSneaking`.

## Wild food

`minecraft.MixinBlockBushWildCrops` (early) lets HarvestCraft's and Harvest the Nether's crops stay where they grow
wild: natural ground for HarvestCraft's, nether ground for Harvest the Nether's. Sowing still needs farmland. Switch:
`wildCropsStay`.

`plantmegapack.MixinPmpBerryLinks` gives HarvestCraft's berries from PMP's berry bushes (`food_links.json`). Switch:
`pmpHarvestCraftBerries`.

`saltymod.MixinSaltyBeeNestSeed` seeds SaltyMod's bee nests per chunk from the world seed, so a seed gives the same
nests (they came from one clock-seeded random). In Biomic's overworld it places none while `beeNestsInBiomic` is on.
Switch: `saltyModBeeNests`.

`saltymod.MixinSaltyEtFuturumSounds` (SaltyMod 2.1.3 only, with Et Futurum) swaps the sound domain in SaltyMod's Salt Grass flattening and
Bee Burrow stripping sounds. SaltyMod 2.1.3 names them `minecraft_1.21:item.shovel.flatten` and
`minecraft_1.21:item.axe.strip`, a domain no Asset Director config registers; Et Futurum registers both under its
`Reference.MCAssetVer`, read at run time. Switch: `saltyModEtFuturumSounds`.

`natura.MixinNaturaBerryOwnership` keeps Natura's wild berry bushes out of Biomic's overworld while `wildFoodInBiomic`
is on, so HarvestCraft's berries are the only wild ones there. Switch: `naturaBerriesStandDown`.

These moved here from Biomic, which keeps only what a player with Biomic and that mod alone would expect.

Keep future integration helpers in `compat/`, event handlers in `handlers/client/` or
`handlers/server/`, and add `network/`, `util/`, `varinstances/` and `commands/` as needed.

## HarvestCraft meats

The Food switch `pamMeats` gates the three late HarvestCraft mixins. MixinPamTrap uses Et Futurum
mutton. MixinPamFishing redirects the normal calamari catch to SaltyMod after item registration.
MixinPamOven adds both cooking pairs. PamMeats registers the raw and cooked fish tags separately,
excluding salted calamari. The pack disables Pam's sheep and squid handlers and Wild Mobs' squid handler
independently. The separate Food switch `projectZuluMutton` skips Project Zulu's raw mutton drop
when both Et Futurum items exist. This keeps old Project Zulu stacks usable.
See [wood choices](WOOD.md) for the recipe and client resource switches.

## Preferred items and plants

Use the same switches on the client and server. They appear under Food, Terrain and Blocks.
The [stack table](../src/main/resources/assets/adventuraarcanacore/preferred_stacks.txt) lists
a family, the preferred item and each item it replaces. Metadata is significant. A missing target
leaves its alternatives alone. Registry IDs and placed blocks stay intact. The drop and loot
handlers skip items with NBT. Existing trades are normalized when read.

- `preferredFood` covers meats and prepared food. One cooked venison and one pinch of salt
  make the Wild Mobs dish. Two of each make two of the Twilight Forest dish.
- `preferredHarvests` shares produce across farms. One barley makes Natura seed. Two barley
  make two HarvestCraft seeds. Both onions work in the same recipes, even mixed in a crate.
  Plant Pam's rice on Growthcraft paddies as usual. Sneak when planting rice or peanuts
  elsewhere to choose Plant Mega Pack. Pam's tomato seeds grow the PMP plant. The market
  offers a gooseberry bush in place of the tree.
- `preferredPlants` selects wild vegetation during population. Wild alliums drop ordinary
  flowers and a Wild Onion. The ordinary flowers never regain bulbs when replanted.
  Wild rice uses BoP in new terrain. The PMP farm crop stays plantable. Hanging lavender
  takes its flowers from the active BoP texture during atlas stitching.
- `preferredMaterials` covers ore, storage and building variants, including Myrmex loot.
  The pack turns off the second copper and salt generators separately. Snowy sapphire
  deposits use the BoP ore.

`PreferredStacks` shares ore tags in post-init. `PreferredRecipes` updates the crafting table,
furnace and HarvestCraft workstations after loading. For new entries, check both seed and food
recipes for collisions. Generation replacements require Biomic API 3. Check the placed block
metadata separately from item damage, especially for stems, flowers, slabs and stairs.
