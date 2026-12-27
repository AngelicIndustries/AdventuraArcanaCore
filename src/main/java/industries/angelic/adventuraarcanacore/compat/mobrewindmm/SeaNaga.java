package industries.angelic.adventuraarcanacore.compat.mobrewindmm;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import net.minecraft.util.StringTranslate;

public final class SeaNaga {

    private static final String ENTITY = "entity.mobrewindmm.naga.name";
    private static final String EGG = "item.mobrewindmm.spawn_egg_naga.name";
    private static final String NAME = "Sea Naga";
    private static final String SPAWN = "Spawn Sea Naga";

    private SeaNaga() {}

    public static void rename(Map<String, String> translations, String language) {
        if (!language.startsWith("en_")) return;
        translations.replace(ENTITY, "Naga", NAME);
        translations.replace(EGG, "Spawn Naga", SPAWN);
    }

    /** Dedicated servers build death messages from their own English table. */
    public static void installServerNames() {
        String names = ENTITY + "=" + NAME + "\n" + EGG + "=" + SPAWN;
        StringTranslate.inject(new ByteArrayInputStream(names.getBytes(StandardCharsets.UTF_8)));
    }
}
