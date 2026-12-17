package industries.angelic.adventuraarcanacore.compat.uraltezauber;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.uraltezauber.api.UralteZauberAPI;

/** Spells Adventura Arcana Core adds to Uralte Zauber. */
public final class UralteZauberCompat {

    private UralteZauberCompat() {}

    /** Summon Mummy, for the pharaoh. Its data needs an Uralte Zauber that loads other mods' spells. */
    public static void preInit() {
        try {
            UralteZauberAPI.class.getMethod("registerSpellDomain", String.class)
                .invoke(null, AdventuraArcanaCore.MODID);
        } catch (NoSuchMethodException e) {
            AdventuraArcanaCore.LOG.info("This Uralte Zauber loads no other mod's spells, so Summon Mummy is left out");
            return;
        } catch (ReflectiveOperationException e) {
            AdventuraArcanaCore.LOG.warn("Could not add Summon Mummy to Uralte Zauber", e);
            return;
        }
        UralteZauberAPI.registerSpellBehavior(PharaohSpells.SUMMON_MUMMY, new SummonMummyBehavior());
    }
}
