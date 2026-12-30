package industries.angelic.adventuraarcanacore.compat.catalogue;

import java.util.Locale;
import java.util.regex.Pattern;

import net.minecraft.util.ResourceLocation;

import org.apache.commons.lang3.StringUtils;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.minemoticon.api.MinemoticonApi;

public final class LicenseIcons {

    private static final String PREFIX = "aaclicenses";
    private static final Pattern GPL_VERSION = Pattern.compile("^([al]?gpl)v?(\\d)(?:\\.0)?(?=only|orlater|\\+|$)");
    private static boolean registered;

    private LicenseIcons() {}

    public static void register() {
        if (!registered && Loader.isModLoaded("minemoticon")) {
            Registration.register();
            registered = true;
        }
    }

    // Keep the optional API out of Catalogue's class loading path.
    private static final class Registration {

        private static void register() {
            for (Icon icon : Icon.values()) {
                MinemoticonApi.registerResourceEmoji(
                    PREFIX,
                    icon.name,
                    "Licenses",
                    new ResourceLocation(AdventuraArcanaCore.MODID, icon.path()),
                    true);
            }
        }
    }

    public static String decorate(String license, String icon) {
        return registered ? withToken(license, icon) : license;
    }

    static String withToken(String license, String icon) {
        if (StringUtils.isBlank(license) || license.trim()
            .startsWith(":")) return license;
        if ("minemoticon".equals(icon)) return ":minemoticon/license: " + license;
        return ":" + PREFIX + "/" + select(license, icon).name + ": " + license;
    }

    // A newer jar may declare a different license than the pack metadata. Never change the displayed text.
    public static boolean matches(String first, String second) {
        return StringUtils.isNotBlank(first) && StringUtils.isNotBlank(second)
            && normalized(first).equals(normalized(second));
    }

    private static String normalized(String license) {
        String id = license.trim()
            .toLowerCase(Locale.ROOT)
            .replace("-", "")
            .replace("_", "")
            .replace(" ", "");
        if (id.startsWith("gpl") || id.startsWith("lgpl") || id.startsWith("agpl")) {
            id = GPL_VERSION.matcher(id)
                .replaceFirst("$1$2");
            if (id.endsWith("only")) return id.substring(0, id.length() - 4);
            if (id.endsWith("orlater")) return id.substring(0, id.length() - 7) + "+";
        }
        return id;
    }

    static Icon select(String license, String icon) {
        for (Icon value : Icon.values()) {
            if (value.name.equals(icon)) return value;
        }
        String id = normalized(license);
        if (id.startsWith("lgpl2") || id.startsWith("lgplv2") || id.startsWith("gnulibrary")) return Icon.LGPL_LEGACY;
        if (id.startsWith("lgpl") || id.startsWith("gnulesser")) return Icon.LGPL;
        if (id.startsWith("agpl") || id.startsWith("gnuaffero")) return Icon.AGPL;
        if (id.startsWith("gpl2") || id.startsWith("gplv2")) return Icon.GNU_GENERIC;
        if (id.startsWith("gpl") || id.startsWith("gnugeneral")) return Icon.GPL;
        if (id.startsWith("apache")) return Icon.APACHE;
        if (id.startsWith("mpl") || id.startsWith("mozillapublic")) return Icon.MPL;
        if (id.startsWith("mit")) return Icon.MIT;
        if (id.startsWith("bsd") || id.startsWith("2clausebsd") || id.startsWith("3clausebsd")) return Icon.BSD;
        if (id.startsWith("cc0") || id.startsWith("creativecommonszero")) return Icon.CC0;
        if (id.startsWith("ccby") || id.startsWith("creativecommons")) return Icon.CC;
        if (id.startsWith("unlicense") || id.startsWith("theunlicense") || id.startsWith("publicdomain"))
            return Icon.UNLICENSE;
        if (id.startsWith("wtfpl")) return Icon.WTFPL;
        if (id.startsWith("allrightsreserved") || id.equals("arr") || id.startsWith("proprietary"))
            return Icon.COPYRIGHT;
        return Icon.SCROLL;
    }

    public static boolean hasBadge(String text) {
        return registered && text.startsWith(":" + PREFIX + "/");
    }

    enum Icon {

        MIT(1280, 662),
        GPL(300, 122),
        LGPL(823, 284, 358),
        LGPL_LEGACY,
        AGPL(694, 230, 288),
        GNU_GENERIC,
        BSD,
        APACHE(73, 128),
        MPL,
        WTFPL(128, 93),
        CC,
        CC0,
        UNLICENSE,
        COPYRIGHT,
        SCROLL,
        ANGELIC_MIT(260, 96),
        ANGELIC_GPL(260, 146),
        ANGELIC_WTFPL(88, 31);

        final float aspect;
        final float[] uv;

        Icon() {
            this(1, 1);
        }

        Icon(int width, int height) {
            this(width, height, height);
        }

        // The LGPL and AGPL source images include a separate tagline below the badge.
        Icon(int width, int height, int fullHeight) {
            aspect = (float) width / height;
            uv = new float[] { 0, 0, 1, (float) height / fullHeight };
        }

        final String name = name().toLowerCase(Locale.ROOT);

        String path() {
            String directory = name.startsWith("angelic_") ? "angelic" : "licenses";
            return "textures/catalogue/" + directory + "/" + name + ".png";
        }
    }
}
