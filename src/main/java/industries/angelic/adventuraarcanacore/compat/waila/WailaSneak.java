package industries.angelic.adventuraarcanacore.compat.waila;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

/** Whether the player is sneaking, for the WAILA lines that only show then. Client only. */
public final class WailaSneak {

    private WailaSneak() {}

    public static boolean sneaking() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return player != null && player.isSneaking();
    }
}
