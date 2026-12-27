package industries.angelic.adventuraarcanacore.giraffe.client;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.loader.GeckoLibGsonLoader;
import com.geckolib.model.GeoModel;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.giraffe.EntityGiraffe;

/**
 * Naturalist's adult and calf models, animations and textures, which Dep Ensurer serves from its jar. Salamander only
 * bakes models from folder and zip resource packs, so they are read here through the resource manager.
 */
public final class GiraffeModel extends GeoModel<EntityGiraffe> implements IResourceManagerReloadListener {

    private static final Part ADULT = new Part("giraffe", "giraffe/giraffe", "head");
    private static final Part CALF = new Part("giraffe_baby", "giraffe/giraffe_baby", "skull2");

    private boolean failed;

    public GiraffeModel() {
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(this);
    }

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        ADULT.clear();
        CALF.clear();
        failed = false;
    }

    /** Both models loaded; false, logged once, when Naturalist's jar is missing. */
    public boolean ready() {
        if (failed) return false;
        try {
            ADULT.load();
            CALF.load();
            return true;
        } catch (IOException | RuntimeException failure) {
            failed = true;
            AdventuraArcanaCore.LOG
                .error("Can't load the giraffe from Naturalist's jar; giraffes stay invisible", failure);
            return false;
        }
    }

    private static Part part(EntityGiraffe giraffe) {
        return giraffe.isChild() ? CALF : ADULT;
    }

    @Override
    public ResourceLocation getModelResource(EntityGiraffe giraffe) {
        return part(giraffe).geometry;
    }

    @Override
    public ResourceLocation getAnimationResource(EntityGiraffe giraffe) {
        return part(giraffe).animation;
    }

    @Override
    public ResourceLocation getTextureResource(EntityGiraffe giraffe) {
        return part(giraffe).texture;
    }

    @Override
    public BakedGeoModel getBakedModel(ResourceLocation location) {
        return (location.equals(CALF.geometry) ? CALF : ADULT).model;
    }

    @Override
    public BakedAnimations getBakedAnimations(EntityGiraffe giraffe) {
        BakedAnimations clips = part(giraffe).clips;
        return clips == null ? BakedAnimations.empty() : clips;
    }

    @Override
    public Animation getBakedAnimation(EntityGiraffe giraffe, String name) {
        return getBakedAnimations(giraffe).getAnimation(name);
    }

    /** Naturalist's head turn on top of the animation, and its saddle hidden. */
    @Override
    public void setCustomAnimations(EntityGiraffe giraffe, long instanceId, ModelPose pose, float partialTicks) {
        float yaw = giraffe.prevRotationYawHead
            + partialTicks * MathHelper.wrapAngleTo180_float(giraffe.rotationYawHead - giraffe.prevRotationYawHead);
        float body = giraffe.prevRenderYawOffset
            + partialTicks * MathHelper.wrapAngleTo180_float(giraffe.renderYawOffset - giraffe.prevRenderYawOffset);
        float pitch = giraffe.prevRotationPitch + partialTicks * (giraffe.rotationPitch - giraffe.prevRotationPitch);
        float turn = MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - body), -45, 45);
        pose.get(part(giraffe).head)
            .ifPresent(
                head -> head.setRotX(head.getRotX() + (float) Math.toRadians(pitch))
                    .setRotY(head.getRotY() + (float) Math.toRadians(turn)));
        pose.get("saddle")
            .ifPresent(saddle -> saddle.skipRender(true));
    }

    private static final class Part {

        final ResourceLocation geometry, animation, texture;
        final String head;
        BakedGeoModel model;
        BakedAnimations clips;

        Part(String name, String texture, String head) {
            geometry = new ResourceLocation("naturalist", "geo/entity/" + name + ".geo.json");
            animation = new ResourceLocation("naturalist", "animations/" + name + ".animation.json");
            this.texture = new ResourceLocation("naturalist", "textures/entity/" + texture + ".png");
            this.head = head;
        }

        void clear() {
            model = null;
            clips = null;
        }

        void load() throws IOException {
            if (clips != null) return;
            GeckoLibGsonLoader loader = new GeckoLibGsonLoader();
            try (Reader geo = read(geometry); Reader anim = read(animation)) {
                model = loader.loadModel(geometry, geo);
                clips = loader.loadAnimations(anim);
            }
        }

        private static Reader read(ResourceLocation key) throws IOException {
            return new InputStreamReader(
                Minecraft.getMinecraft()
                    .getResourceManager()
                    .getResource(key)
                    .getInputStream(),
                StandardCharsets.UTF_8);
        }
    }
}
