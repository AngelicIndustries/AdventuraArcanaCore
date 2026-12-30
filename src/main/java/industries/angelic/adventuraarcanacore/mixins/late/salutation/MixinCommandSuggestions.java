package industries.angelic.adventuraarcanacore.mixins.late.salutation;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;

import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorTextScroll;
import speiger.src.salutation.client.gui.chat.AdvancedTabCompleter;
import speiger.src.salutation.client.gui.chat.TabCompleter;

@Mixin(value = AdvancedTabCompleter.class, remap = false, priority = 1100)
public abstract class MixinCommandSuggestions extends TabCompleter {

    private MixinCommandSuggestions(GuiTextField field, boolean hasTargetBlock) {
        super(field, hasTargetBlock);
    }

    @Shadow
    public abstract int getWordIndex(String text);

    // The first use of x follows the width loop, including any extra space from TabFaces.
    @ModifyVariable(method = "render", at = @At(value = "LOAD", ordinal = 0), index = 6, require = 1)
    private int aac$positionList(int x, int mouseX, int mouseY, FontRenderer font, @Local(index = 7) int width) {
        String prefix = textField.getText()
            .substring(0, textField.getCursorPosition());
        int start = getWordIndex(prefix);
        if (start == 0 && prefix.startsWith("/")) start = 1;
        int visible = ((AccessorTextScroll) textField).aac$lineScrollOffset();
        int offset = start <= visible ? 0 : font.getStringWidth(prefix.substring(visible, start));
        return textField.xPosition + Math.max(0, Math.min(offset, textField.getWidth() - width - 4));
    }

    // updateWord reuses its argument for the rebuilt line before computing the cursor position.
    @Inject(method = "updateWord", at = @At("HEAD"), require = 1)
    private void aac$rememberWord(String word, CallbackInfo ci, @Share("wordLength") LocalIntRef length) {
        length.set(
            EnumChatFormatting.getTextWithoutFormattingCodes(word)
                .length());
    }

    @ModifyExpressionValue(
        method = "updateWord",
        at = @At(value = "INVOKE", target = "Ljava/lang/String;length()I", ordinal = 1),
        require = 1)
    private int aac$wordLength(int lineLength, @Share("wordLength") LocalIntRef length) {
        return length.get();
    }
}
