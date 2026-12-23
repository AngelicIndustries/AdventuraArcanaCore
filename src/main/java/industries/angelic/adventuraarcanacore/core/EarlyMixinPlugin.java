package industries.angelic.adventuraarcanacore.core;

import java.util.List;
import java.util.Set;

import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.lib.tree.InsnNode;
import org.spongepowered.asm.lib.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class EarlyMixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> mine, Set<String> others) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}

    @Override
    public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        if (!mixin.endsWith(".gaiablossom.MixinGaiaWolfSkin")) return;
        // GaiaTweaks hardcodes a coat and collar for wolves named Alfredo. Mixin assigns each handler a
        // generated prefix and excludes merged callbacks from wildcard selectors. Leave other renderers alone.
        for (MethodNode method : node.methods) {
            if (!method.name.endsWith("$gaiablossom$getEntityTextureInject")
                && !method.name.endsWith("$gaiablossom$otherTextures")) continue;
            if (!method.desc.endsWith(")V")) continue;
            method.instructions.clear();
            method.tryCatchBlocks.clear();
            method.localVariables = null;
            method.instructions.add(new InsnNode(Opcodes.RETURN));
        }
    }
}
