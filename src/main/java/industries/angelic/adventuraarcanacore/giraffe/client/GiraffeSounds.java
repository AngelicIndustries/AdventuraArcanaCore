package industries.angelic.adventuraarcanacore.giraffe.client;

import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.common.ObfuscationReflectionHelper;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/**
 * A second adventuraarcanacore:sounds.json with the giraffe's sound events, added only while the giraffe is on. They
 * name Naturalist's files, which Dep Ensurer serves only then; in AAC's own sounds.json every client without them
 * would log a dozen missing files on each resource reload.
 */
final class GiraffeSounds implements IResourcePack {

    private static final ResourceLocation SOUNDS = new ResourceLocation(AdventuraArcanaCore.MODID, "sounds.json");
    private static final String SOURCE = "/assets/adventuraarcanacore/giraffe/sounds.json";

    /** Adds it to Minecraft's default packs; in preInit, before FML's first resource reload. */
    static void inject() {
        List<IResourcePack> defaults = ObfuscationReflectionHelper
            .getPrivateValue(Minecraft.class, Minecraft.getMinecraft(), "defaultResourcePacks", "field_110449_ao");
        defaults.add(new GiraffeSounds());
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws FileNotFoundException {
        InputStream in = resourceExists(location) ? GiraffeSounds.class.getResourceAsStream(SOURCE) : null;
        if (in == null) throw new FileNotFoundException(location.toString());
        return in;
    }

    @Override
    public boolean resourceExists(ResourceLocation location) {
        return SOUNDS.equals(location);
    }

    @Override
    public Set<String> getResourceDomains() {
        return Collections.singleton(AdventuraArcanaCore.MODID);
    }

    @Override
    public IMetadataSection getPackMetadata(IMetadataSerializer serializer, String section) {
        return null;
    }

    @Override
    public BufferedImage getPackImage() {
        return null;
    }

    @Override
    public String getPackName() {
        return "Adventura Arcana Core: giraffe sounds";
    }
}
