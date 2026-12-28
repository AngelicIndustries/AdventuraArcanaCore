package industries.angelic.adventuraarcanacore.core.rfb;

import java.util.jar.Manifest;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbPlugin;

/** Angelica can load Configuration before Forge installs Carbon's transformer or any early mixins. */
public final class CarbonConfigPlugin implements RfbPlugin, RfbClassTransformer {

    private static final String BRIDGE = "industries/angelic/adventuraarcanacore/core/rfb/CarbonRegistration";

    @Override
    public RfbClassTransformer[] makeEarlyTransformers() {
        return new RfbClassTransformer[] { this };
    }

    @Override
    public String id() {
        return "carbon-config";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
        ClassNodeHandle handle) {
        return "net.minecraftforge.common.config.Configuration".equals(name) && handle.isPresent();
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
        ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (patch(node)) handle.setNode(node);
    }

    static boolean patch(ClassNode node) {
        for (MethodNode method : node.methods) {
            if (!"<init>".equals(method.name) || !"(Ljava/io/File;Ljava/lang/String;)V".equals(method.desc)) continue;
            AbstractInsnNode end = null;
            for (AbstractInsnNode insn : method.instructions.toArray()) {
                if (insn instanceof MethodInsnNode call && "registerConfig".equals(call.name)
                    && (BRIDGE.equals(call.owner) || "carbonconfiglib/impl/internal/EventHandler".equals(call.owner)))
                    return false;
                if (insn.getOpcode() == Opcodes.RETURN) end = insn;
            }
            if (end == null) return false;
            InsnList hook = new InsnList();
            hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
            hook.add(
                new MethodInsnNode(Opcodes.INVOKESTATIC, BRIDGE, "registerConfig", "(Ljava/lang/Object;)V", false));
            method.instructions.insertBefore(end, hook);
            return true;
        }
        return false;
    }
}
