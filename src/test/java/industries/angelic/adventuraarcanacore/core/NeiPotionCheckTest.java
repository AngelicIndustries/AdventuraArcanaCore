package industries.angelic.adventuraarcanacore.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;

import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class NeiPotionCheckTest {

    @Test
    public void recognizesNativeAndLegacyIdsButRejectsPartialChanges() throws Exception {
        ClassNode container = new ClassNode();
        try (InputStream in = getClass().getResourceAsStream("/codechicken/nei/ContainerPotionCreator.class")) {
            new ClassReader(in).accept(container, 0);
        }
        assertFalse(NeiPotionCheck.needsPatch(container));
        int changed = 0;
        for (MethodNode method : container.methods) {
            for (AbstractInsnNode node : method.instructions.toArray()) {
                if (!(node instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) node;
                if (!call.owner.equals("codechicken/lib/packet/PacketCustom")) continue;
                if (method.name.equals("setPotionEffect") || method.name.equals("removePotionEffect")) {
                    if (!call.name.equals("writeInt")) continue;
                    call.name = "writeByte";
                } else if (method.name.equals("handleServerPacket") && call.name.equals("readInt")) {
                    call.name = "readUByte";
                } else continue;
                if (++changed < 3)
                    assertThrows(IllegalStateException.class, () -> NeiPotionCheck.needsPatch(container));
                break;
            }
        }
        assertTrue(changed == 3);
        assertTrue(NeiPotionCheck.needsPatch(container));
    }
}
