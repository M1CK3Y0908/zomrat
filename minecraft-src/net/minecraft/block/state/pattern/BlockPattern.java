/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Objects
 *  com.google.common.base.Predicate
 *  com.google.common.cache.CacheBuilder
 *  com.google.common.cache.CacheLoader
 *  com.google.common.cache.LoadingCache
 */
package net.minecraft.block.state.pattern;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;

public class BlockPattern {
    private final Predicate<BlockWorldState>[][][] blockMatches;
    private final int fingerLength;
    private final int thumbLength;
    private final int palmLength;

    public BlockPattern(Predicate<BlockWorldState>[][][] predicateArray) {
        this.blockMatches = predicateArray;
        this.fingerLength = predicateArray.length;
        if (this.fingerLength > 0) {
            this.thumbLength = predicateArray[0].length;
            this.palmLength = this.thumbLength > 0 ? predicateArray[0][0].length : 0;
        } else {
            this.thumbLength = 0;
            this.palmLength = 0;
        }
    }

    public int getThumbLength() {
        return this.thumbLength;
    }

    public int getPalmLength() {
        return this.palmLength;
    }

    private PatternHelper checkPatternAt(BlockPos blockPos2, EnumFacing enumFacing, EnumFacing enumFacing2, LoadingCache<BlockPos, BlockWorldState> loadingCache) {
        BlockPos blockPos2;
        for (int i = 0; i < this.palmLength; ++i) {
            for (\u2603 = 0; \u2603 < this.thumbLength; ++\u2603) {
                for (\u2603 = 0; \u2603 < this.fingerLength; ++\u2603) {
                    if (this.blockMatches[\u2603][\u2603][i].apply(loadingCache.getUnchecked((Object)BlockPattern.translateOffset(blockPos2, enumFacing, enumFacing2, i, \u2603, \u2603)))) continue;
                    return null;
                }
            }
        }
        return new PatternHelper(blockPos2, enumFacing, enumFacing2, loadingCache, this.palmLength, this.thumbLength, this.fingerLength);
    }

    public PatternHelper match(World world, BlockPos blockPos) {
        LoadingCache<BlockPos, BlockWorldState> loadingCache = BlockPattern.func_181627_a(world, false);
        int \u26032 = Math.max(Math.max(this.palmLength, this.thumbLength), this.fingerLength);
        for (BlockPos blockPos2 : BlockPos.getAllInBox(blockPos, blockPos.add(\u26032 - 1, \u26032 - 1, \u26032 - 1))) {
            for (EnumFacing enumFacing : EnumFacing.values()) {
                for (EnumFacing enumFacing2 : EnumFacing.values()) {
                    if (enumFacing2 == enumFacing || enumFacing2 == enumFacing.getOpposite() || (\u2603 = this.checkPatternAt(blockPos2, enumFacing, enumFacing2, loadingCache)) == null) continue;
                    return \u2603;
                }
            }
        }
        return null;
    }

    public static LoadingCache<BlockPos, BlockWorldState> func_181627_a(World world, boolean bl) {
        return CacheBuilder.newBuilder().build((com.google.common.cache.CacheLoader)new CacheLoader(world, bl));
    }

    protected static BlockPos translateOffset(BlockPos blockPos, EnumFacing enumFacing, EnumFacing enumFacing2, int n, int n2, int n3) {
        if (enumFacing == enumFacing2 || enumFacing == enumFacing2.getOpposite()) {
            throw new IllegalArgumentException("Invalid forwards & up combination");
        }
        Vec3i vec3i = new Vec3i(enumFacing.getFrontOffsetX(), enumFacing.getFrontOffsetY(), enumFacing.getFrontOffsetZ());
        \u2603 = new Vec3i(enumFacing2.getFrontOffsetX(), enumFacing2.getFrontOffsetY(), enumFacing2.getFrontOffsetZ());
        \u2603 = vec3i.crossProduct(\u2603);
        return blockPos.add(\u2603.getX() * -n2 + \u2603.getX() * n + vec3i.getX() * n3, \u2603.getY() * -n2 + \u2603.getY() * n + vec3i.getY() * n3, \u2603.getZ() * -n2 + \u2603.getZ() * n + vec3i.getZ() * n3);
    }

    public static class PatternHelper {
        private final BlockPos pos;
        private final EnumFacing finger;
        private final EnumFacing thumb;
        private final LoadingCache<BlockPos, BlockWorldState> lcache;
        private final int field_181120_e;
        private final int field_181121_f;
        private final int field_181122_g;

        public PatternHelper(BlockPos blockPos, EnumFacing enumFacing, EnumFacing enumFacing2, LoadingCache<BlockPos, BlockWorldState> loadingCache, int n, int n2, int n3) {
            this.pos = blockPos;
            this.finger = enumFacing;
            this.thumb = enumFacing2;
            this.lcache = loadingCache;
            this.field_181120_e = n;
            this.field_181121_f = n2;
            this.field_181122_g = n3;
        }

        public BlockPos getPos() {
            return this.pos;
        }

        public EnumFacing getFinger() {
            return this.finger;
        }

        public EnumFacing getThumb() {
            return this.thumb;
        }

        public int func_181118_d() {
            return this.field_181120_e;
        }

        public int func_181119_e() {
            return this.field_181121_f;
        }

        public BlockWorldState translateOffset(int n, int n2, int n3) {
            return (BlockWorldState)this.lcache.getUnchecked((Object)BlockPattern.translateOffset(this.pos, this.getFinger(), this.getThumb(), n, n2, n3));
        }

        public String toString() {
            return Objects.toStringHelper((Object)this).add("up", (Object)this.thumb).add("forwards", (Object)this.finger).add("frontTopLeft", (Object)this.pos).toString();
        }
    }

    static class CacheLoader
    extends com.google.common.cache.CacheLoader<BlockPos, BlockWorldState> {
        private final World world;
        private final boolean field_181626_b;

        public CacheLoader(World world, boolean bl) {
            this.world = world;
            this.field_181626_b = bl;
        }

        public BlockWorldState load(BlockPos blockPos) throws Exception {
            return new BlockWorldState(this.world, blockPos, this.field_181626_b);
        }

        public /* synthetic */ Object load(Object object) throws Exception {
            return this.load((BlockPos)object);
        }
    }
}

