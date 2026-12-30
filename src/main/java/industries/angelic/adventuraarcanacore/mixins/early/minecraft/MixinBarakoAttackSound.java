package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundList;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(SoundHandler.class)
public abstract class MixinBarakoAttackSound {

    @Shadow
    @Final
    private IResourceManager mcResourceManager;

    @ModifyExpressionValue(
        method = "loadSoundResource",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/audio/SoundList$SoundEntry;getSoundEntryName()Ljava/lang/String;"),
        require = 1)
    private String adventuraarcanacore$barakoAttack(String sample, ResourceLocation event, SoundList list) {
        if (!"barakoAttack2".equals(sample) || !"mowziesmobs".equals(event.getResourceDomain())
            || !"barakoAttack".equals(event.getResourcePath())) return sample;

        // Prefer a resource pack or a corrected mod jar over the miscapitalized file in 1.2.99.
        ResourceLocation requested = new ResourceLocation("mowziesmobs", "sounds/barakoAttack2.ogg");
        try (InputStream ignored = mcResourceManager.getResource(requested)
            .getInputStream()) {
            return sample;
        } catch (FileNotFoundException missing) {
            return "BarakoAttack2";
        } catch (IOException error) {
            // Let SoundHandler report the original read failure.
            return sample;
        }
    }
}
