package industries.angelic.adventuraarcanacore.compat.config;

import net.minecraftforge.common.config.Property;

import carbonconfiglib.api.IEntrySettings;

/** Carry Forge's list constraints through Carbon's node settings. */
public final class CarbonListLimits implements IEntrySettings {

    private final int maximum;
    public final boolean fixed;

    public CarbonListLimits(Property property) {
        maximum = property.getMaxListLength();
        fixed = property.isListLengthFixed();
    }

    public boolean allowsAddition(int size) {
        return !fixed && (maximum < 0 || size < maximum);
    }
}
