package industries.angelic.adventuraarcanacore.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.io.InputStream;
import java.lang.reflect.Method;

import org.apache.commons.io.IOUtils;
import org.junit.Test;

public class TwilightChestTransformerTest {

    public static class Chest {

        private Chest getAdjacentChest(int x, int y, int z) {
            return x == 1 && y == 2 && z == 3 ? this : null;
        }
    }

    public static class OldChest {

        private boolean func_145977_a(int x, int y, int z) {
            return true;
        }
    }

    private static byte[] bytes(Class<?> type) throws Exception {
        try (InputStream in = type.getResourceAsStream(
            "/" + type.getName()
                .replace('.', '/') + ".class")) {
            return IOUtils.toByteArray(in);
        }
    }

    @Test
    public void forwardsCoordinatesAndTestsTheReturnedChest() throws Exception {
        byte[] patched = TwilightChestTransformer.bridge(bytes(Chest.class));
        Class<?> type = new ClassLoader() {

            Class<?> loadChest() {
                return defineClass(null, patched, 0, patched.length);
            }
        }.loadChest();
        Object chest = type.getConstructor()
            .newInstance();
        Method check = type.getDeclaredMethod("func_145977_a", int.class, int.class, int.class);
        check.setAccessible(true);
        assertEquals(true, check.invoke(chest, 1, 2, 3));
        assertEquals(false, check.invoke(chest, 3, 2, 1));
        assertSame(patched, TwilightChestTransformer.bridge(patched));
    }

    @Test
    public void leavesOldOrUnknownChestsAlone() throws Exception {
        byte[] old = bytes(OldChest.class);
        byte[] unknown = bytes(TwilightChestTransformerTest.class);
        assertSame(old, TwilightChestTransformer.bridge(old));
        assertSame(unknown, TwilightChestTransformer.bridge(unknown));
    }
}
