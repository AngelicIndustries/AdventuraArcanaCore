package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandGameMode;
import net.minecraft.command.ICommandSender;
import net.minecraft.world.WorldSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import cpw.mods.fml.common.Loader;

@Mixin(CommandGameMode.class)
public abstract class MixinSpectatorCompletion {

    // Salutation asks the server for completions. EFR adds the parser and game type, but vanilla lists three names.
    @ModifyReturnValue(method = "addTabCompletionOptions", at = @At("RETURN"), require = 1)
    private List<String> aac$spectator(List<String> suggestions, ICommandSender sender, String[] args) {
        if (args.length != 1 || suggestions == null
            || !CommandBase.doesStringStartWith(args[0], "spectator")
            || !Loader.isModLoaded("etfuturum")
            || !"spectator".equalsIgnoreCase(
                WorldSettings.GameType.getByID(3)
                    .getName()))
            return suggestions;
        for (String entry : suggestions) {
            if ("spectator".equalsIgnoreCase(entry)) return suggestions;
        }
        List<String> result = new ArrayList<>(suggestions);
        result.add("spectator");
        return result;
    }
}
