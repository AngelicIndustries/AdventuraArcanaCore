package industries.angelic.adventuraarcanacore.core;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * AdjaChest beta10 shadows the private boolean neighbor check that Twilight Forest 2.8.9 replaced with a chest
 * lookup. Mixin resolves shadows before it merges any methods, so supply the old signature before Mixin runs.
 */
public final class TwilightChestTransformer implements IClassTransformer {

    private static final String CHEST = "twilightforest.tileentity.TileEntityTFChest";
    private static final String ADJACHEST = "invalid/myask/adjachest/mixins/MixinTETFChest.class";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (!CHEST.equals(transformedName) || bytes == null
            || !PatchSwitches.enabled("adjaChestTwilightForest")
            || Launch.classLoader.getResource(ADJACHEST) == null) return bytes;
        return bridge(bytes);
    }

    static byte[] bridge(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassNode chest = new ClassNode();
        reader.accept(chest, 0);
        String lookup = "(III)L" + chest.name + ";";
        boolean hasLookup = false;
        for (MethodNode method : chest.methods) {
            if ("(III)Z".equals(method.desc)
                && ("func_145977_a".equals(method.name) || "isSameTypeChestAt".equals(method.name))) return bytes;
            if ("getAdjacentChest".equals(method.name) && lookup.equals(method.desc)
                && (method.access & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) == Opcodes.ACC_PRIVATE)
                hasLookup = true;
        }
        if (!hasLookup) return bytes;

        // return getAdjacentChest(x, y, z) != null; leave wood matching and tile validity to Twilight Forest.
        MethodVisitor check = chest.visitMethod(Opcodes.ACC_PRIVATE, "func_145977_a", "(III)Z", null, null);
        check.visitCode();
        check.visitVarInsn(Opcodes.ALOAD, 0);
        check.visitVarInsn(Opcodes.ILOAD, 1);
        check.visitVarInsn(Opcodes.ILOAD, 2);
        check.visitVarInsn(Opcodes.ILOAD, 3);
        check.visitMethodInsn(Opcodes.INVOKESPECIAL, chest.name, "getAdjacentChest", lookup, false);
        check.visitMethodInsn(Opcodes.INVOKESTATIC, "java/util/Objects", "nonNull", "(Ljava/lang/Object;)Z", false);
        check.visitInsn(Opcodes.IRETURN);
        check.visitMaxs(4, 4);
        check.visitEnd();

        ClassWriter writer = new ClassWriter(reader, 0);
        chest.accept(writer);
        return writer.toByteArray();
    }
}
