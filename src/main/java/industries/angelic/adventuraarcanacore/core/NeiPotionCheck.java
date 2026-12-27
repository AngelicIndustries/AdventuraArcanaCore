package industries.angelic.adventuraarcanacore.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.launchwrapper.Launch;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Inspect NEI before applying the workaround, without loading its container during mixin selection. */
final class NeiPotionCheck {

    private static final String MESSAGE = "Adventura Arcana Core could not verify NEI's old byte-sized potion IDs. "
        + "GTNH may have fixed the potion editor. Set B:neiPotionIds=false under patches in "
        + "config/adventuraarcanacore.cfg on client and server, then restart.";

    private NeiPotionCheck() {}

    static void verify() {
        try (InputStream in = Launch.classLoader.getResourceAsStream("codechicken/nei/ContainerPotionCreator.class")) {
            ClassNode container = new ClassNode();
            new ClassReader(in).accept(container, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            if (!usesByteIds(container)) throw new IllegalStateException(MESSAGE);
        } catch (IOException e) {
            throw new IllegalStateException(MESSAGE, e);
        }
    }

    static boolean usesByteIds(ClassNode container) {
        return fields(container, "setPotionEffect").equals(Arrays.asList("writeByte", "writeInt", "writeByte"))
            && fields(container, "removePotionEffect").equals(Arrays.asList("writeByte"))
            && fields(container, "handleServerPacket").equals(Arrays.asList("readUByte", "readInt", "readUByte"));
    }

    // Check the complete sequence. A newer NEI may still write a byte for the amplifier or for legacy peers.
    private static List<String> fields(ClassNode container, String method) {
        List<String> fields = new ArrayList<>();
        for (MethodNode m : container.methods) {
            if (!method.equals(m.name)) continue;
            for (AbstractInsnNode node : m.instructions.toArray()) {
                if (!(node instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) node;
                if ("codechicken/lib/packet/PacketCustom".equals(call.owner)
                    && (call.name.startsWith("read") || call.name.startsWith("write"))) fields.add(call.name);
            }
        }
        return fields;
    }
}
