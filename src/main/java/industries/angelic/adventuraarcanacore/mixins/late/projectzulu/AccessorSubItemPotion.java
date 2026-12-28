package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.potion.subitem.SubItemPotion", remap = false)
public interface AccessorSubItemPotion {

    @Accessor("item")
    Item adventuraarcanacore$getBottle();
}
