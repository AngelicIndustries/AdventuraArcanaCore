package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import java.io.File;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.config.PmpSettings;

@Pseudo
@Mixin(targets = "plantmegapack.bin.PMPSettings", remap = false)
public abstract class MixinPmpSettings implements PmpSettings.Source {

    @Override
    @Accessor("optionsFile")
    public abstract File aac$optionsFile();

    @Override
    @Invoker("loadOptions")
    public abstract void aac$loadOptions();

    @Override
    @Invoker("saveOptions")
    public abstract void aac$saveOptions();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void aac$attach(CallbackInfo ci) {
        PmpSettings.attach(this);
    }

    @Inject(method = "saveOptions", at = @At("RETURN"))
    private void aac$refresh(CallbackInfo ci) {
        PmpSettings.refresh(this);
    }
}
