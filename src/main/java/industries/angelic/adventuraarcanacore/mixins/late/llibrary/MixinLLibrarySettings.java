package industries.angelic.adventuraarcanacore.mixins.late.llibrary;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.config.LLibrarySettings;

@Pseudo
@Mixin(targets = "net.ilexiconn.llibrary.server.config.LLibraryConfig", remap = false)
public abstract class MixinLLibrarySettings implements LLibrarySettings.Source {

    @Invoker("serializeNBT")
    public abstract NBTTagCompound aac$serialize();

    @Invoker("deserializeNBT")
    public abstract void aac$deserialize(NBTTagCompound data);

    @Invoker("load")
    public abstract void aac$load();

    @Invoker("save")
    public abstract void aac$save();

    @Inject(method = { "load", "save" }, at = @At("RETURN"))
    private void aac$syncPreferences(CallbackInfo ci) {
        LLibrarySettings.sync(this);
    }
}
