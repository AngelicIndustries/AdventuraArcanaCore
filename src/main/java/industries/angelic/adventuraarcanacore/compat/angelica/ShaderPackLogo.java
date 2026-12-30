package industries.angelic.adventuraarcanacore.compat.angelica;

import net.minecraft.util.ResourceLocation;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.minemoticon.api.MinemoticonApi;

public final class ShaderPackLogo {

    private static final String PREFIX = "aacui";
    private static final String NAME = "angelica";
    public static final String TOKEN = ":" + PREFIX + "/" + NAME + ":";

    private ShaderPackLogo() {}

    public static void register() {
        MinemoticonApi.registerResourceEmoji(
            PREFIX,
            NAME,
            "Menus",
            new ResourceLocation(AdventuraArcanaCore.MODID, "textures/catalogue/logos/angelica.png"),
            true);
    }
}
