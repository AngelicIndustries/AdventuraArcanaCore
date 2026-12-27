package industries.angelic.adventuraarcanacore.giraffe.client;

import net.minecraft.entity.EntityLivingBase;

import com.geckolib.renderer.GeoEntityRenderer;

import industries.angelic.adventuraarcanacore.giraffe.EntityGiraffe;

/** Naturalist's giraffe renderer: its shadow, half as wide for a calf. */
public final class RenderGiraffe extends GeoEntityRenderer<EntityGiraffe> {

    private final GiraffeModel giraffeModel;

    public RenderGiraffe() {
        this(new GiraffeModel());
    }

    private RenderGiraffe(GiraffeModel model) {
        super(model, 1.1F);
        giraffeModel = model;
    }

    @Override
    public void doRender(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks) {
        if (!giraffeModel.ready()) return;
        shadowSize = entity.isChild() ? 0.55F : 1.1F;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }
}
