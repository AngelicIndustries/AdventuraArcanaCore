package industries.angelic.adventuraarcanacore.compat.jars;

import net.minecraft.entity.EntityList;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Also covers saved spawner rosters, spawn eggs and entities read back from chunks. */
public final class DisableBopPixies {

    private final Class<?> pixie = (Class<?>) EntityList.stringToClassMapping.get("BiomesOPlenty.Pixie");

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void check(LivingSpawnEvent.CheckSpawn event) {
        if (event.entity.getClass() == pixie) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void join(EntityJoinWorldEvent event) {
        if (event.entity.getClass() == pixie) event.setCanceled(true);
    }
}
