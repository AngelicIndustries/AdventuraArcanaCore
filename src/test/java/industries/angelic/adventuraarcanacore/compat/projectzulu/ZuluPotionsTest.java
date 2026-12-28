package industries.angelic.adventuraarcanacore.compat.projectzulu;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ZuluPotionsTest {

    @Test
    public void filterCustomBottlesByFamilyRegardlessOfUpgradesOrSplash() {
        for (int family = 0; family < 12; family++) {
            for (int upgrades = 0; upgrades < 1024; upgrades += 16) {
                for (int splash : new int[] { 0, 0x4000 }) {
                    int damage = family | upgrades | splash;
                    assertEquals(family == 10, ZuluPotions.duplicateCustom(damage, false));
                    assertEquals(family == 10 || family == 6, ZuluPotions.duplicateCustom(damage, true));
                }
            }
        }
    }
}
