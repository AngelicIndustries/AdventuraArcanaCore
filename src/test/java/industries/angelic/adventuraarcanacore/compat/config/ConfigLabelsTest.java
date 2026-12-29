package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class ConfigLabelsTest {

    @Test
    public void soundNamesKeepTheEventWithoutSoundscapeFolders() {
        assertEquals(
            "Flame thrower fire hit",
            ConfigLabels.soundName("minecraft:aamix.defaulthl.matmos_hl.atmosphere.flame_thrower_fire_hit"));
        assertEquals(
            "Forest morning",
            ConfigLabels.soundName("minecraft:aamix.rhapsodia.biomes.forest.forest_morning"));
        assertEquals("Giraffe ambient baby", ConfigLabels.soundName("adventuraarcanacore:giraffe.ambient.baby"));
        assertEquals(
            "Pickup sentry boots",
            ConfigLabels.soundName("anextratouch:item.pickup.aether_legacy.sentry_boots"));
        assertEquals(
            "Pickup Meef Stroganoff",
            ConfigLabels.soundName("anextratouch:item.pickup.TwilightForest.item.MeefStroganoff"));
        assertEquals("Pickup bamboo", ConfigLabels.soundName("anextratouch:item.pickup.harvestcraft.bambooItem"));
        assertEquals("harvestcraft", ConfigLabels.pickupMod("anextratouch:item.pickup.harvestcraft.bambooItem"));
        assertEquals("Wolf growl", ConfigLabels.soundName("minecraft:mob.wolf.growl"));
    }

    @Test
    public void translationsAreScopedAndKeepTheirPunctuation() {
        Map<String, String> translations = new HashMap<>();
        translations.put("test.config.netherScale", "Nether (100%)");
        translations.put("custom/title", "AAC's title");
        ConfigLabels labels = new ConfigLabels(translations);
        assertEquals("AAC's title", labels.label("custom/title", "test.config.netherScale", "netherScale"));
        assertEquals("Nether (100%)", labels.label("other/title", "test.config.netherscale", "netherScale"));
        assertEquals("Render HUD", labels.label("other/title", "test.config.absent", "renderHUD"));
        assertEquals("World height", labels.label("other/title", null, "world_height"));
    }

    @Test
    public void ambiguousAliasNeedsExactCase() {
        Map<String, String> translations = new HashMap<>();
        translations.put("test.config.showHUD", "A");
        translations.put("test.config.showHud", "B");
        ConfigLabels labels = new ConfigLabels(translations);
        assertNull(labels.lookup("test.config.showhud"));
        assertEquals("A", labels.lookup("test.config.showHUD"));
    }

    @Test
    public void creatureGroupsRetainEveryOriginalKeyOnce() {
        List<String> input = Arrays.asList(
            "enableSealSpawning",
            "sealSpawnRolls",
            "sealSpawnWeight",
            "enableCachalotWhaleSpawning",
            "beachedCachalotWhales",
            "futureProperty");
        Map<String, List<String>> groups = MobGroups.byCreature(input);
        assertEquals(Arrays.asList("enableSealSpawning", "sealSpawnWeight", "sealSpawnRolls"), groups.get("Seal"));
        assertEquals(
            3,
            groups.get("Seal")
                .size());
        assertTrue(
            groups.get("Cachalot Whale")
                .contains("beachedCachalotWhales"));
        assertTrue(
            groups.get("Other")
                .contains("futureProperty"));
        assertEquals(
            input.size(),
            groups.values()
                .stream()
                .mapToInt(List::size)
                .sum());
    }

    @Test
    public void reloadingReplacesTheCaseIndex() {
        try {
            ConfigLabels.reload(Collections.singletonMap("mod.config.myKey", "First"));
            assertEquals(
                "First",
                ConfigLabels.current()
                    .lookup("mod.config.mykey"));
            ConfigLabels.reload(Collections.singletonMap("mod.config.MyKey", "Second"));
            assertEquals(
                "Second",
                ConfigLabels.current()
                    .lookup("mod.config.mykey"));
        } finally {
            ConfigLabels.reload(Collections.emptyMap());
        }
    }

    @Test
    public void onlyKnownForeignFilesChangeOwners() {
        assertEquals("BiomesOPlenty", CarbonConfigs.owner("netherlicious", new File("config/biomesoplenty/ids.cfg")));
        assertEquals("netherlicious", CarbonConfigs.owner("netherlicious", new File("config/netherlicious/ids.cfg")));
        assertEquals("mowziesmobs", CarbonConfigs.owner("llibrary", new File("config/mowziesmobs.cfg")));
        assertNull(CarbonConfigs.owner("carbonconfig", new File("config/UpdateCheckLib.cfg")));
        assertEquals("other", CarbonConfigs.owner("other", new File("config/UpdateCheckLib.cfg")));
    }

    @Test
    public void onlySharedSpawnFieldsGetShortNames() {
        assertEquals("mobrewind.config.mobgroup.weight", MobGroups.shortKey("anacondaSpawnWeight"));
        assertEquals("mobrewind.config.mobgroup.enabled", MobGroups.shortKey("enableAnacondaSpawning"));
        assertNull(MobGroups.shortKey("beachedCachalotWhaleSpawnDelay"));
    }
}
