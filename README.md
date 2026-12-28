# Adventura Arcana Core

Gameplay changes and mod integration patches for the Adventura Arcana modpack.

<!-- ![logo](images/logo_small.png) -->

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/AdventuraArcanaCore/releases)
![forge](images/badges/forge.png)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!--
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/adventura-arcana-core)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/adventura-arcana-core)
[![mcmodcn](images/badges/mcmodcn.png)](https://www.mcmod.cn/)
[![67](images/badges/67.png)](https://67minecraft.com/mod/adventura-arcana-core)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/adventuraarcanacore/AdventuraArcanaCore)
-->

<!-- ## Features -->

## Dependencies

* [UniMixins 0.3.1 or later](https://modrinth.com/mod/unimixins)
  [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins)
  [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions)
  [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

Optional, for the giraffe (`mobs.giraffe` in the config):
[Behavioral](https://github.com/AngelicIndustries/Behavioral),
[Salamander](https://github.com/AngelicIndustries/Salamander) and
[Dep Ensurer](https://github.com/AngelicIndustries/DepEnsurer) (with an older one than b3f11c6-snapshot, Naturalist's
jar is downloaded even while the giraffe is off).

With Behavioral's [natural spawn rules](https://github.com/AngelicIndustries/Behavioral/wiki/Natural-Spawning),
enable the giraffe and start once to generate `config/adventuraarcanacore/spawning.cfg`.
In `spawning.giraffe`, set `mode` to `builtin` for savanna herds with optional inclusive `minY` and `maxY`
limits, `external` for JAS or RiftFlux, or `disabled` to stop natural spawning.
External mode needs a rule for `adventuraarcanacore.giraffe` in the other spawner and works
with `giraffeSpawnWeight=0`. Restart after changes.

## Building

```sh
VERSION=version ./gradlew build
```

## Credits

* [Binnie](https://github.com/GTNewHorizons/Binnie), for the compartments.
* [Forestry](https://github.com/GTNewHorizons/ForestryMC), for the worktable.
* [Naturalist](https://modrinth.com/mod/naturalist) by Starfish Studios, for the giraffe: its behaviour, and its model,
  animations, textures and sounds, which Dep Ensurer fetches from Naturalist's own jar. None of them ship with AAC.
* [Rhapsodia](https://github.com/makamys/rhapsodia) by Sarys, for the wolf howls.
* [Twilight Forest](https://github.com/GTNewHorizons/twilightforest), whose firefly jar the placed pixie jars are.

* [GTNH buildscript and ExampleMod](https://github.com/GTNewHorizons/ExampleMod1.7.10).

## License

[LGPLv3](LICENSE).

![LGPLv3](images/license_small.png)
