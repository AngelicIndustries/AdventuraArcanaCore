# Biomic terrain previews for Distant Horizons

Inspected the pack's GTNH 3.4.1.1 release. Keep the existing chunk generator active. Direct previews are
feasible through a per-level generator, but a preview made from a seed cannot represent player edits.
Test on a disposable new world first.

## What the GTNH build actually does

* `AbstractModInitializer` disables surface generation. `WorldGenPlanConfigEventHandler` enforces that
  setting, and `WrapperFactory.createRoughGenerator` returns null. Selecting a surface plan cannot enable
  a fast path on 1.7.10. Leave the global capability flag alone.
* `ServerLevelModule.LodRequestState.createRetrievalQueue` asks `WorldGeneratorInjector` for a generator
  bound to this level before constructing the default `DhWorldGenerator`. Register through
  `registerWorldGeneratorOverride` on the server level before queue creation. Check the registration
  result, respect existing overrides and close pending work on unload.
* `WorldGenerationQueue.startApiDataSourceGenerationEvent` dispatches `API_DATA_SOURCES` to
  `IDhApiWorldGenerator.generateLod`. The first two coordinates are the minimum chunk X and Z, the next two
  are section coordinates. Relative detail is section detail minus six. Fill the supplied data source before
  completing the future. The consumer is a no-op in this build. DH owns the supplied buffer.
* At detail zero a section is 64 by 64 columns, or 16 chunks. `FullDataSourceV2.setApiDataPointColumn`
  uses `LodDataBuilder` to order, validate and pack the spans. Use non-overlapping, contiguous intervals
  with explicit air, including gaps beneath floating islands. The validator requires point detail zero.
  Include biome, block state, sky and block light. Mark previews `SURFACE`.

## First experiment

1. Restrict an opt-in AAC adapter to a new Biomic shifted-512 overworld. Keep DH optional. Preflight
   that the normal update path actually replaces a surface preview when the player reaches it. The override
   owns the entire level's generation queue. There is no per-section fallback just by returning an empty result.
2. Give Biomic a read-only, bounded sampler tied to the saved worldgen policy. Start from the composition
   used by `ChunkProviderBiomicTall.computePureTerrain`. It includes the biome volume and cave mask.
   `provideChunk` paints skins and prepares structures later, so the raw material palette alone will miss
   visible details. Avoid consuming the player prefetch queue or retaining a mutable terrain payload.
3. Start at detail zero. Prepare palette and biome mappings on the server thread and use the supplied
   executor for sampling. No world loads, chunk tickets, light-engine calls or feature population on workers.
   Reject the experiment if it creates region files or delays nearby generation.
4. Compare identical completed sections and backlog against the stock generator. Count server chunk loads,
   worker CPU, allocation per section and server tick p95. Check negative coordinates, ocean floors, marshes,
   cliffs and islands. Load, edit, unload and revisit a section, then reopen the save with DH's database intact.
   Existing saves need a reliable way to honor disk chunks and builds before enabling the override.
