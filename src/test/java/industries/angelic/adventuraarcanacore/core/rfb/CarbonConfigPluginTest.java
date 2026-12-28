package industries.angelic.adventuraarcanacore.core.rfb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class CarbonConfigPluginTest {

    private static MethodNode constructor(ClassNode node, String descriptor) {
        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, "<init>", descriptor, null, null);
        method.instructions.add(new InsnNode(Opcodes.RETURN));
        node.methods.add(method);
        return method;
    }

    @Test
    public void hooksOnlyTheCommonConstructorOnce() {
        ClassNode node = new ClassNode();
        MethodNode overload = constructor(node, "(Ljava/io/File;)V");
        MethodNode common = constructor(node, "(Ljava/io/File;Ljava/lang/String;)V");
        assertTrue(CarbonConfigPlugin.patch(node));
        assertFalse(CarbonConfigPlugin.patch(node));
        assertEquals(1, overload.instructions.size());
        assertEquals(3, common.instructions.size());
        assertEquals(
            Opcodes.INVOKESTATIC,
            common.instructions.get(1)
                .getOpcode());
    }

    @Test
    public void leavesCarbonsOwnHookAlone() {
        ClassNode node = new ClassNode();
        MethodNode common = constructor(node, "(Ljava/io/File;Ljava/lang/String;)V");
        common.instructions.insert(
            new MethodInsnNode(
                Opcodes.INVOKESTATIC,
                "carbonconfiglib/impl/internal/EventHandler",
                "registerConfig",
                "(Lnet/minecraftforge/common/config/Configuration;)V",
                false));
        assertFalse(CarbonConfigPlugin.patch(node));
        assertEquals(2, common.instructions.size());
    }
}
