package industries.angelic.adventuraarcanacore.compat.realistictorches;

import net.minecraft.block.Block;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.food.PamFood;

/** Pam uses one block per wax colour. All flames of a colour share its unlit candle. */
final class Candle implements BurningLight {

    private static final String[] COLOURS = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "dark_grey", "light_grey", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    private static boolean enabled;

    final Torches.Kind torch;
    private final Block lit, smoldering, unlit;
    private final String id;

    static void register() {
        for (int i = 0; i < COLOURS.length; i++) {
            Block original = PamFood.block(PamFood.MOD, "pamcandleDeco" + (i + 1));
            if (original == null) continue;
            String name = COLOURS[i] + "_candle";
            String texture = "harvestcraft:candle_" + i;
            Block unlit = new BlockCandle("unlit_" + name, texture, null, false, 0);
            GameRegistry.registerBlock(unlit, "unlit_" + name);
            String creative = "creative_" + name;
            GameRegistry
                .registerBlock(new BlockCreativeCandle(creative, texture, original.getLightValue(), unlit), creative);
            for (Torches.Kind torch : Torches.Kind.values()) {
                if (torch.material != Torches.Material.WOOD || !torch.available()) continue;
                Torches.link(new Candle(torch, name, texture, original, unlit));
            }
            enabled = true;
        }
    }

    static boolean enabled() {
        return enabled;
    }

    private Candle(Torches.Kind torch, String colour, String texture, Block original, Block unlit) {
        this.torch = torch;
        this.id = torch.id()
            .replace("torch", "candle");
        this.unlit = unlit;
        String name = torch.id()
            .replace("torch", colour);
        int light = original.getLightValue();
        if (torch.flame == Torches.Flame.FIRE) lit = original;
        else {
            lit = new BlockCandle(name, texture, this, false, light);
            GameRegistry.registerBlock(lit, name);
        }
        smoldering = new BlockCandle("smoldering_" + name, texture, this, true, light);
        GameRegistry.registerBlock(smoldering, null, "smoldering_" + name);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public Torches.Flame flame() {
        return torch.flame;
    }

    @Override
    public Block lit() {
        return lit;
    }

    @Override
    public Block smoldering() {
        return smoldering;
    }

    @Override
    public Block unlit() {
        return unlit;
    }
}
