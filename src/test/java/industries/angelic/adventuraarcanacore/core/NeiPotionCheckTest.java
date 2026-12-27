package industries.angelic.adventuraarcanacore.core;

import static org.junit.Assert.assertFalse;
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
    public void detectsAChangeToAnyOfTheThreeIdFields() throws Exception {
        ClassNode container = new ClassNode();
        try (InputStream in = getClass().getResourceAsStream("/codechicken/nei/ContainerPotionCreator.class")) {
            new ClassReader(in).accept(container, 0);
        }
        assertTrue(NeiPotionCheck.usesByteIds(container));
        for (MethodNode method : container.methods) {
            for (AbstractInsnNode node : method.instructions.toArray()) {
                if (!(node instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) node;
                if (!call.owner.equals("codechicken/lib/packet/PacketCustom")) continue;
                String old = call.name;
                if (old.equals("writeByte")) call.name = "writeInt";
                else if (old.equals("readUByte")) call.name = "readInt";
                else continue;
                assertFalse(method.name, NeiPotionCheck.usesByteIds(container));
                call.name = old;
                break;
            }
        }
    }
}
