package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;

import org.blockartistry.mod.DynSurround.client.gui.DynSurroundConfigGui;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import carbonconfiglib.gui.impl.forge.ForgeConfig;
import industries.angelic.adventuraarcanacore.compat.config.SoundPage;

@Mixin(value = DynSurroundConfigGui.class, remap = false)
public abstract class MixinSoundEditor implements SoundPage.Editor {

    @Shadow
    @Final
    private Configuration config;
    @Shadow
    @Final
    private ConfigCategory soundCategory;
    @Shadow
    @Final
    private ConfigCategory soundVolumeCategory;

    @Shadow
    protected abstract void saveSoundList();

    @Shadow
    protected abstract void saveSoundVolumeList();

    @Override
    public ForgeConfig aac$soundPage(boolean volumes) {
        return volumes
            ? new SoundPage(
                config,
                soundVolumeCategory,
                this::saveSoundVolumeList,
                "adventuraarcanacore.gui.soundVolumes")
            : new SoundPage(config, soundCategory, this::saveSoundList, "adventuraarcanacore.gui.blockedSounds");
    }
}
