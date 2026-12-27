# World loading in Adventura Arcana

This is a map of the 1.7.10 pack's singleplayer loading path and a design guide for the AAC overlay.
See [MIXINS.md](MIXINS.md) for installed patches and switches. The observations below cover an existing
save with Et Futurum Requiem 2.7.10-GTNH, FluxLoading 0.0.10, Angelica 2.2.56, ArchaicFix 0.8.2,
Panoramaxxing and Distant Horizons. Recheck the optional hooks when updating those mods.

## Current AAC implementation

The main bar counts six completed stages. Each gets the same width regardless of duration.

| Completed | Milestone | Next task |
| --- | --- | --- |
| 0 | The player selected an existing save | Start the integrated server and open dimensions |
| 1 | Spawn preparation started | Prepare the 25 by 25 area |
| 2 | The spawn loop returned | Finish server mod callbacks |
| 3 | The server accepted the login handoff | Join the world |
| 4 | The client received the join packet | Set up the client world and shader pipeline |
| 5 | The first in-world HUD pass ran | Wait for visible terrain |
| 6 | FluxLoading can start its transition | Hand the window back and fade |

For a standalone mod, start with `compat/loading/WorldProgress` and `LoadingView`. The former owns the
session and task counters. Its Forge adapter reads the current mod. The latter defines the layout in GUI
pixels. Minecraft renders it normally, while `PreviewText` uses a copy of the active ASCII font on the
presentation thread. The platform-specific context handoff lives in `compat/fluxloading/PanoramaPreview`.
Keep its SDL and lwjgl3ify dependencies optional. The normal display does not require either one.

The preview covers a limited interval. It interpolates samples of the stock menu camera collected
during server startup. It can cover up to about 12 seconds with a full buffer. It ends on the first
frame ready to fade, a resize, a screen change or buffer exhaustion. A shorter startup can yield fewer
samples. Initial save access, garbage collection and the fade itself can still stall on the client.

## Reading the loading screen

The bar advances once per completed stage. Each stage can take a different
amount of time. The last step marks the handoff to the world. A timeout can release the loading
screen before all chunks are ready.

The line above the bar names the mod and the current action, for example "Angelica: Mapping shader
passes". The right end shows completed work and the total when known. During server startup, Forge
counts completed mod callbacks. The optional Just Another Spawner hooks refine the action while it
loads spawn rules, loads biome spawn lists and saves settings. They keep Forge's count.

With F3 and `worldLoadingMemory` enabled, the top right shows used and maximum JVM heap in MiB.
Used heap is `Runtime.totalMemory() - Runtime.freeMemory()`. Maximum heap is `Runtime.maxMemory()`.
This excludes native allocations, video memory and other processes.

## World loading widget

Open Adventura Arcana Core's **World loading widget** page or edit `loadingwidget` in
`config/adventuraarcanacore.cfg`. The game and panorama use the same layout. The default green
is halfway between #9AD952 and Et Futurum's #00FF00 in RGB.

| Setting | Default | Meaning |
| --- | --- | --- |
| `barColor` | `#4DEC29` | Filled bar color. Use six hex digits with an optional leading #. |
| `centerX` | 50 | Horizontal center in percent from the left edge. |
| `centerY` | 90 | Vertical center in percent from the top edge. |
| `width` | 87.5 | Bar width in percent of screen width, from 25 to 100. |
| `scale` | 100 | Text size and bar thickness in percent of Minecraft's GUI scale, from 50 to 300. |

The widget moves inward if it would cross a screen edge. On narrow screens the scale can shrink
to keep the label and count readable. The existing `worldLoadingInfo` and `worldLoadingMemory`
switches remain under Patches.

## World entry in order

| Stage | Source of truth | What the player can see |
| --- | --- | --- |
| Select a save | Forge's `FMLClientHandler.tryLoadExistingWorld` reads level.dat, falls back to level.dat_old and can ask about a legacy save. FluxLoading wraps the call to `Minecraft.launchIntegratedServer` and initializes its texture and counters. | Start only after accepting the save. Panoramaxxing can replace the saved screenshot. Fresh worlds and remote servers can bypass this path. |
| Open the save | `Minecraft.launchIntegratedServer` clears the previous world, requests garbage collection, reads world settings, creates the integrated server and starts its thread. | Opening world. The early `loadWorld(null)` is part of startup. |
| Initialize server | `IntegratedServer.startServer` dispatches Forge's ServerAboutToStart. `loadAllWorlds` checks save conversion, reads world data and creates the Overworld. | Preparing server, or the current Forge task. |
| Open dimensions | `IntegratedServer.loadAllWorlds` iterates `DimensionManager.getStaticDimensionIDs()` and posts one `WorldEvent.Load` per world. Distant Horizons can open per-level databases here. | Count completed event dispatches against the actual array length. Count only this loop. Other mods can load extra dimensions. |
| Prepare spawn | `MinecraftServer.initialWorldChunkLoad` visits the Overworld spawn square, including when the saved player is in another dimension. | Preparing spawn, with completed loads out of 625. |
| Start server mods | `FMLCommonHandler.handleServerStarting` dispatches ServerStarting. `MinecraftServer.run` dispatches ServerStarted before entering the server loop. | Show the active Forge mod and task counter. This can take seconds after the spawn counter fills. |
| Connect locally | The client waits for `serverIsInRunLoop()`, switches to Et Futurum's bridge, opens a local endpoint and begins the login handshake. `NetHandlerLoginClient.handleLoginSuccess` switches to the play handler. | Joining world. Keep prompts, disconnects and errors visible. |
| Install client world | `NetHandlerPlayClient.handleJoinGame` receives S01, creates a WorldClient and calls `Minecraft.loadWorld` with that world. This sets up renderers, effects and the player. The first S08 in `handlePlayerPosLook` supplies position. | Setting up the client world. Receiving a position does not prove that terrain has drawn. |
| Prepare rendering | When enabled, Angelica loads shader resources and builds one or more pipelines. The first render can also initialize mod classes and renderers. | Preparing shaders, with a lower bar only while a measured batch is active. Resume the parent stage after each build. |
| Show terrain | S21 and S26 supply chunks. Angelica builds sections and draws the scene. AAC checks main-view terrain and optionally Distant Horizons in the first HUD frames. | Drawing nearby terrain, then waiting for distant terrain when applicable. |
| Fade into play | FluxLoading draws its overlay on the ALL post-HUD event and disposes its texture at the end of the fade. | Complete the overall bar at handoff, then remove the loading UI with the fade. Leave mouse release and HUD visibility to FluxLoading and the existing AAC fixes. |

These callbacks span several threads. Chunks can arrive during setup and pipelines can be rebuilt.
Track entry by session and allow a subtask to repeat without resetting the overall bar.

## Counters and pitfalls

### Forge server events

Forge 1.7.10 already publishes the same counters its splash screen uses. In this build
`cpw.mods.fml.common.ProgressManager.barIterator()` iterates a copy-on-write list. Each bar has
`getTitle()`, `getMessage()`, `getStep()` and `getSteps()`. The message and step are volatile.
`LoadController.propogateStateMessage` calls `bar.step(mod.getName())` **before** dispatching the event.
During dispatch the completed count is therefore `max(0, getStep() - 1)`. The message identifies the
current item. A bar disappears when Forge pops it. Allow for an empty list and zero steps.

Look for `ServerAboutToStart`, `ModIdMapping`, `ServerStarting` and `ServerStarted` during this entry.
A short-lived event may pass between two draws, so polling a bar is useful for detail but should never
block the next stage. Keep access to this deprecated Forge API in one adapter.

In two pack joins on 2026-12-27, FML debug timings put Just Another Spawner at 3.627 of 3.750 seconds
and 4.493 of 4.503 seconds in ServerStarting. The second join logged 20,784 "Adding SpawnListEntry"
messages. Its `jas.common.JustAnotherSpawner.serverStart` calls the current profile to load and save
spawn data. The setting `SETUP_SPAWNLISTENTRY.isEnabled` in
`config/JustAnotherSpawner/LoggingProperties.cfg` controls this verbose setup logging. Check timings
again after changing it. The log volume alone cannot tell us how much time logging took.

### Spawn and Et Futurum

Count after the specific call to `ChunkProviderServer.loadChunk(II)Lnet/minecraft/world/chunk/Chunk;`
in `MinecraftServer.initialWorldChunkLoad`. Both offsets run from -192 to 192 inclusive in steps of 16.
That gives 25 x 25 requests. The outer call returns after any nested generation. Counting all chunk loads
would include neighboring chunks, unrelated dimensions and recursive generation. The pack keeps
ArchaicFix's `disableSpawnChunks` off. If a mod changes or skips this loop, fall back to a status line.

Et Futurum's `SpawnChunkProgress` counts distinct X/Z keys for loaded or populated terrain while active.
Its map accepts out-of-square keys. Only the color display limits the square. Et Futurum also folds in
vanilla's roughly once-per-second `percentDone`. `LoadingScreenStateTracker.markDone()` sets the
session progress to 1 at spawn return. This happens before the expensive Forge mod dispatch and login.
`ChunkLoadingProgress.getRawProgress()` divides loaded chunks by the client view square, which can
differ from the actual server distance and says nothing about rendered sections.

The client render hook is `ganymedes01.etfuturum.client.loading.LoadingScreenRenderer.render`.
Et Futurum draws the background first, then a 200 x 2 green bar and text. Preserve the background,
including AAC's FluxLoading replacement. Draw the status line and bar once. ArchaicFix's
`hideDownloadingTerrainScreen=true` passes null instead of displaying GuiDownloadTerrain on join and
respawn. This also bypasses Et Futurum's usual download-screen handoff callback. Track the client's join
and final fade independently of that GUI and Et Futurum's active flag.

### Angelica shader work

Check the installed jar's multi-release classes for the pack JVM. In Angelica 2.2.56,
`net.coderbot.iris.Iris.createPipeline(String)` can return a fixed-function pipeline.
`net.coderbot.iris.pipeline.DeferredWorldRenderingPipeline(ProgramSet)` indicates a shader build.
Two BSL 10.1.8 pipelines in one Limbo join took 1,121 ms and 684 ms. Cached joins can skip this work.
Never assume a fixed number of pipelines or a universal program count.

- In the installed deferred pipeline constructor, the first `Map.entrySet()` loop joins the attribute
  transform futures. The set size gives the batch total. Count completed joins, or copy the futures and
  count `isDone()` without blocking. Later loops handle other variants. The first two measured attribute
  join phases took 507 ms and 331 ms. This hook depends on constructor layout and needs a version check.
- `net.coderbot.iris.gbuffer_overrides.matching.ProgramTable(BiFunction)` appends one result to its
  list for each render condition and each of eight packed input combinations. Count after `List.add`
  against `RenderCondition.values().length * 8` for this build. Label this "Mapping shader passes".
  Multiple entries can reuse a program or represent an absent pass. The two measured table builds
  took 409 ms and 281 ms.
- Scope shader detail to the active entry. Clear it on success, fallback or failure. Later shader reloads
  during play should leave the world loading UI closed. An optional hook that no longer matches should
  degrade to the broader rendering stage.

### Terrain and presentation

FluxLoading's `onChunkRendered` resets its counter at the target. The pack's coefficient of zero still
gives a minimum target of one. Empty and shadow passes can trigger it. AAC's `MixinInitialTerrain`
checks the camera section and visible layers outside shadow passes. `MixinLoadingTerrain` reports whether
Distant Horizons has returned any column buffers. `InitialTerrain.ready` allows 1.5 seconds after nearby
terrain for an observed empty distant pass and five seconds overall starting at the first HUD frame.
These are safety limits. Never derive a chunk percentage from either timer.

Keep status data independent of the renderer so a future standalone mod can reuse it. Publish small
immutable snapshots from server, login and rendering callbacks. Read Minecraft state and measure text
on the client thread. If a preview thread is active during shader compilation, it can use prepared text
and bar geometry with its own graphics context. Keep Minecraft's framebuffer, font renderer and GUI
objects on the client thread. A stage update alone cannot redraw a blocked client.

Use the same state for the Et Futurum bridge and the opaque FluxLoading overlay after world entry.
During the HUD stage draw on top of FluxLoading's image. Respect the fade and release all state on
cancellation, unload, error, texture disposal or a new launch. Test repeated joins, shader fallback,
an empty or slow terrain pass, resizing, a world without a saved screenshot and an aborted launch.
Check that creating a world, respawning and joining a remote server keep their usual loading paths.
