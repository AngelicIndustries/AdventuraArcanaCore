package industries.angelic.adventuraarcanacore.compat.betterfoliage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicIntegerArray;

import net.minecraft.block.Block;

/**
 * The answers of one Better Foliage block filter, for AAC's filter cache mixins: a bit mask per block ID, read with no
 * lock and no allocation from any chunk thread. Metadata above 15, which are rare, go to a concurrent map.
 */
public final class FilterCache {

    /** The filter's own rules, worked out once per block and metadata. */
    public interface Rules {

        boolean evaluate(Block block, int metadata);
    }

    private final Rules rules;
    /** By block ID, for metadata 0 to 15: the low 16 bits mark those worked out, the high 16 those that match. */
    private volatile AtomicIntegerArray byBlockId = new AtomicIntegerArray(4096);
    private final Map<Long, Boolean> otherMetadata = new ConcurrentHashMap<>();

    public FilterCache(Rules rules) {
        this.rules = rules;
    }

    public boolean matches(Block block, int metadata) {
        int blockID = Block.blockRegistry.getIDForObject(block);
        if (blockID < 0 || metadata < 0 || metadata > 15) {
            long key = ((long) blockID << Integer.SIZE) | (metadata & 0xFFFFFFFFL);
            return otherMetadata.computeIfAbsent(key, k -> rules.evaluate(block, metadata));
        }
        AtomicIntegerArray cache = cacheFor(blockID);
        int known = 1 << metadata;
        int entry = cache.get(blockID);
        if ((entry & known) != 0) return (entry & (known << 16)) != 0;

        boolean matches = rules.evaluate(block, metadata);
        int add = known | (matches ? known << 16 : 0);
        int previous;
        do {
            previous = cache.get(blockID);
        } while (!cache.compareAndSet(blockID, previous, previous | add));
        return matches;
    }

    /** The cache, grown to hold this block ID. An answer stored in the old one while it grows is worked out again. */
    private AtomicIntegerArray cacheFor(int blockID) {
        AtomicIntegerArray cache = byBlockId;
        if (blockID < cache.length()) return cache;
        synchronized (this) {
            cache = byBlockId;
            if (blockID >= cache.length()) {
                AtomicIntegerArray grown = new AtomicIntegerArray(Math.max(blockID + 1, cache.length() * 2));
                for (int i = 0; i < cache.length(); i++) grown.set(i, cache.get(i));
                byBlockId = cache = grown;
            }
            return cache;
        }
    }
}
