package industries.angelic.adventuraarcanacore.compat.config;

import java.util.Locale;
import java.util.regex.Pattern;

public enum ColorFormat {

    ARGB(true),
    MODULAR_ARGB(true),
    HASH_RGB(false),
    ARROW_RGB(false),
    HOTBAR_RGB(false),
    BARE_RGB(false),
    HEX_RGB(false),
    DECIMAL_RGB(false),
    DECIMAL_ARGB(true);

    private static final Pattern RGB_LITERAL = Pattern.compile("#[0-9a-fA-F]{6}");

    private static final Pattern MODULAR_LITERAL = Pattern.compile("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?");

    public final boolean alpha;

    ColorFormat(boolean alpha) {
        this.alpha = alpha;
    }

    // Leave rainbow expressions and named colors in the full-width text editor.
    public boolean canPick(String value) {
        return switch (this) {
            case ARROW_RGB -> RGB_LITERAL.matcher(value)
                .matches();
            case MODULAR_ARGB -> MODULAR_LITERAL.matcher(value)
                .matches();
            default -> true;
        };
    }

    public int parse(String value) {
        String s = value.trim();
        try {
            return switch (this) {
                case DECIMAL_RGB -> rgb(Integer.parseInt(s));
                case DECIMAL_ARGB -> Integer.parseInt(s);
                case HEX_RGB -> rgb(Integer.decode(s));
                case BARE_RGB -> rgb(Integer.parseInt(s, 16));
                case HASH_RGB, ARROW_RGB, HOTBAR_RGB -> rgb(
                    Integer.parseInt(s.startsWith("#") ? s.substring(1) : s, 16));
                case MODULAR_ARGB -> {
                    if (!canPick(s)) yield 0xFF000000;
                    int color = Integer.parseUnsignedInt(s.substring(1), 16);
                    // Modular UI treats zero alpha as opaque except for the all-zero value.
                    yield color != 0 && (color >>> 24) == 0 ? rgb(color) : color;
                }
                case ARGB -> {
                    String hex = s.replaceFirst("^(#|0[xX])", "");
                    yield hex.length() == 8 ? Integer.parseUnsignedInt(hex, 16) : 0xFF000000;
                }
            };
        } catch (NumberFormatException incomplete) {
            // The swatch is also drawn while a number is being typed.
            return 0xFF000000;
        }
    }

    private static int rgb(int value) {
        return value < 0 || value > 0xFFFFFF ? 0xFF000000 : value | 0xFF000000;
    }

    public String format(int value) {
        return switch (this) {
            case MODULAR_ARGB -> String.format(Locale.ROOT, "#%08X", (value >>> 24) == 0 ? 0 : value);
            case ARGB -> String.format(Locale.ROOT, "%08X", value);
            case DECIMAL_ARGB -> Integer.toString(value);
            case DECIMAL_RGB -> Integer.toString(value & 0xFFFFFF);
            case HEX_RGB -> String.format(Locale.ROOT, "0x%06X", value & 0xFFFFFF);
            case BARE_RGB -> String.format(Locale.ROOT, "%06X", value & 0xFFFFFF);
            case HASH_RGB, ARROW_RGB, HOTBAR_RGB -> String.format(Locale.ROOT, "#%06X", value & 0xFFFFFF);
        };
    }
}
