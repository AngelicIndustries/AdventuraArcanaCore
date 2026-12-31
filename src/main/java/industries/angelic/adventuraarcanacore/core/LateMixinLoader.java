package industries.angelic.adventuraarcanacore.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import com.gtnewhorizon.gtnhmixins.builders.IMixins;

@LateMixin
public class LateMixinLoader implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.adventuraarcanacore.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = IMixins.getLateMixins(Mixins.class, loadedMods);
        if (mixins.contains("nei.MixinPotionCreator") && !NeiPotionCheck.needsPatch()) {
            mixins = new ArrayList<>(mixins);
            mixins.remove("nei.MixinPotionCreator");
            mixins.remove("nei.MixinPotionList");
        }
        return mixins;
    }
}
