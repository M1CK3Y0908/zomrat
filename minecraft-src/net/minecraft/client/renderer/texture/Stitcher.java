/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 */
package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.StitcherException;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.MathHelper;

public class Stitcher {
    private final int mipmapLevelStitcher;
    private final Set<Holder> setStitchHolders = Sets.newHashSetWithExpectedSize((int)256);
    private final List<Slot> stitchSlots = Lists.newArrayListWithCapacity((int)256);
    private int currentWidth;
    private int currentHeight;
    private final int maxWidth;
    private final int maxHeight;
    private final boolean forcePowerOf2;
    private final int maxTileDimension;

    public Stitcher(int n, int n2, boolean bl, int n3, int n4) {
        this.mipmapLevelStitcher = n4;
        this.maxWidth = n;
        this.maxHeight = n2;
        this.forcePowerOf2 = bl;
        this.maxTileDimension = n3;
    }

    public int getCurrentWidth() {
        return this.currentWidth;
    }

    public int getCurrentHeight() {
        return this.currentHeight;
    }

    public void addSprite(TextureAtlasSprite textureAtlasSprite) {
        Holder holder = new Holder(textureAtlasSprite, this.mipmapLevelStitcher);
        if (this.maxTileDimension > 0) {
            holder.setNewDimension(this.maxTileDimension);
        }
        this.setStitchHolders.add(holder);
    }

    public void doStitch() {
        Object[] objectArray = this.setStitchHolders.toArray(new Holder[this.setStitchHolders.size()]);
        Arrays.sort(objectArray);
        for (Object object : objectArray) {
            if (this.allocateSlot((Holder)object)) continue;
            String string = String.format("Unable to fit: %s - size: %dx%d - Maybe try a lowerresolution resourcepack?", ((Holder)object).getAtlasSprite().getIconName(), ((Holder)object).getAtlasSprite().getIconWidth(), ((Holder)object).getAtlasSprite().getIconHeight());
            throw new StitcherException((Holder)object, string);
        }
        if (this.forcePowerOf2) {
            this.currentWidth = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
            this.currentHeight = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
        }
    }

    public List<TextureAtlasSprite> getStichSlots() {
        ArrayList arrayList = Lists.newArrayList();
        for (Slot slot : this.stitchSlots) {
            slot.getAllStitchSlots(arrayList);
        }
        ArrayList arrayList2 = Lists.newArrayList();
        for (Slot slot : arrayList) {
            Holder holder = slot.getStitchHolder();
            TextureAtlasSprite \u26032 = holder.getAtlasSprite();
            \u26032.initSprite(this.currentWidth, this.currentHeight, slot.getOriginX(), slot.getOriginY(), holder.isRotated());
            arrayList2.add(\u26032);
        }
        return arrayList2;
    }

    private static int getMipmapDimension(int n, int n2) {
        return (n >> n2) + ((n & (1 << n2) - 1) == 0 ? 0 : 1) << n2;
    }

    private boolean allocateSlot(Holder holder2) {
        Holder holder2;
        for (int i = 0; i < this.stitchSlots.size(); ++i) {
            if (this.stitchSlots.get(i).addSlot(holder2)) {
                return true;
            }
            holder2.rotate();
            if (this.stitchSlots.get(i).addSlot(holder2)) {
                return true;
            }
            holder2.rotate();
        }
        return this.expandAndAllocateSlot(holder2);
    }

    private boolean expandAndAllocateSlot(Holder holder) {
        Slot \u26033;
        boolean \u26032;
        int n = Math.min(holder.getWidth(), holder.getHeight());
        boolean bl = \u2603 = this.currentWidth == 0 && this.currentHeight == 0;
        if (this.forcePowerOf2) {
            \u2603 = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
            \u2603 = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
            \u2603 = MathHelper.roundUpToPowerOfTwo(this.currentWidth + n);
            \u2603 = MathHelper.roundUpToPowerOfTwo(this.currentHeight + n);
            boolean bl2 = \u2603 <= this.maxWidth;
            boolean bl3 = \u2603 = \u2603 <= this.maxHeight;
            if (!bl2 && !\u2603) {
                return false;
            }
            \u2603 = \u2603 != \u2603;
            boolean bl4 = \u2603 = \u2603 != \u2603;
            \u26032 = \u2603 ^ \u2603 ? !\u2603 : bl2 && \u2603 <= \u2603;
        } else {
            \u2603 = this.currentWidth + n <= this.maxWidth ? 1 : 0;
            int n2 = \u2603 = this.currentHeight + n <= this.maxHeight ? 1 : 0;
            if (\u2603 == 0 && \u2603 == 0) {
                return false;
            }
            \u26032 = \u2603 != 0 && (\u2603 || this.currentWidth <= this.currentHeight);
        }
        \u2603 = Math.max(holder.getWidth(), holder.getHeight());
        if (MathHelper.roundUpToPowerOfTwo((\u26032 ? this.currentHeight : this.currentWidth) + \u2603) > (\u26032 ? this.maxHeight : this.maxWidth)) {
            return false;
        }
        if (\u26032) {
            if (holder.getWidth() > holder.getHeight()) {
                holder.rotate();
            }
            if (this.currentHeight == 0) {
                this.currentHeight = holder.getHeight();
            }
            \u26033 = new Slot(this.currentWidth, 0, holder.getWidth(), this.currentHeight);
            this.currentWidth += holder.getWidth();
        } else {
            \u26033 = new Slot(0, this.currentHeight, this.currentWidth, holder.getHeight());
            this.currentHeight += holder.getHeight();
        }
        \u26033.addSlot(holder);
        this.stitchSlots.add(\u26033);
        return true;
    }

    public static class Slot {
        private final int originX;
        private final int originY;
        private final int width;
        private final int height;
        private List<Slot> subSlots;
        private Holder holder;

        public Slot(int n, int n2, int n3, int n4) {
            this.originX = n;
            this.originY = n2;
            this.width = n3;
            this.height = n4;
        }

        public Holder getStitchHolder() {
            return this.holder;
        }

        public int getOriginX() {
            return this.originX;
        }

        public int getOriginY() {
            return this.originY;
        }

        public boolean addSlot(Holder holder) {
            if (this.holder != null) {
                return false;
            }
            int n = holder.getWidth();
            \u2603 = holder.getHeight();
            if (n > this.width || \u2603 > this.height) {
                return false;
            }
            if (n == this.width && \u2603 == this.height) {
                this.holder = holder;
                return true;
            }
            if (this.subSlots == null) {
                this.subSlots = Lists.newArrayListWithCapacity((int)1);
                this.subSlots.add(new Slot(this.originX, this.originY, n, \u2603));
                \u2603 = this.width - n;
                \u2603 = this.height - \u2603;
                if (\u2603 > 0 && \u2603 > 0) {
                    \u2603 = Math.max(this.height, \u2603);
                    if (\u2603 >= (\u2603 = Math.max(this.width, \u2603))) {
                        this.subSlots.add(new Slot(this.originX, this.originY + \u2603, n, \u2603));
                        this.subSlots.add(new Slot(this.originX + n, this.originY, \u2603, this.height));
                    } else {
                        this.subSlots.add(new Slot(this.originX + n, this.originY, \u2603, \u2603));
                        this.subSlots.add(new Slot(this.originX, this.originY + \u2603, this.width, \u2603));
                    }
                } else if (\u2603 == 0) {
                    this.subSlots.add(new Slot(this.originX, this.originY + \u2603, n, \u2603));
                } else if (\u2603 == 0) {
                    this.subSlots.add(new Slot(this.originX + n, this.originY, \u2603, \u2603));
                }
            }
            for (Slot slot : this.subSlots) {
                if (!slot.addSlot(holder)) continue;
                return true;
            }
            return false;
        }

        public void getAllStitchSlots(List<Slot> list) {
            if (this.holder != null) {
                list.add(this);
            } else if (this.subSlots != null) {
                for (Slot slot : this.subSlots) {
                    slot.getAllStitchSlots(list);
                }
            }
        }

        public String toString() {
            return "Slot{originX=" + this.originX + ", originY=" + this.originY + ", width=" + this.width + ", height=" + this.height + ", texture=" + this.holder + ", subSlots=" + this.subSlots + '}';
        }
    }

    public static class Holder
    implements Comparable<Holder> {
        private final TextureAtlasSprite theTexture;
        private final int width;
        private final int height;
        private final int mipmapLevelHolder;
        private boolean rotated;
        private float scaleFactor = 1.0f;

        public Holder(TextureAtlasSprite textureAtlasSprite, int n) {
            this.theTexture = textureAtlasSprite;
            this.width = textureAtlasSprite.getIconWidth();
            this.height = textureAtlasSprite.getIconHeight();
            this.mipmapLevelHolder = n;
            this.rotated = Stitcher.getMipmapDimension(this.height, n) > Stitcher.getMipmapDimension(this.width, n);
        }

        public TextureAtlasSprite getAtlasSprite() {
            return this.theTexture;
        }

        public int getWidth() {
            return this.rotated ? Stitcher.getMipmapDimension((int)((float)this.height * this.scaleFactor), this.mipmapLevelHolder) : Stitcher.getMipmapDimension((int)((float)this.width * this.scaleFactor), this.mipmapLevelHolder);
        }

        public int getHeight() {
            return this.rotated ? Stitcher.getMipmapDimension((int)((float)this.width * this.scaleFactor), this.mipmapLevelHolder) : Stitcher.getMipmapDimension((int)((float)this.height * this.scaleFactor), this.mipmapLevelHolder);
        }

        public void rotate() {
            this.rotated = !this.rotated;
        }

        public boolean isRotated() {
            return this.rotated;
        }

        public void setNewDimension(int n) {
            if (this.width <= n || this.height <= n) {
                return;
            }
            this.scaleFactor = (float)n / (float)Math.min(this.width, this.height);
        }

        public String toString() {
            return "Holder{width=" + this.width + ", height=" + this.height + '}';
        }

        @Override
        public int compareTo(Holder holder2) {
            int \u26032;
            if (this.getHeight() == holder2.getHeight()) {
                if (this.getWidth() == holder2.getWidth()) {
                    if (this.theTexture.getIconName() == null) {
                        return holder2.theTexture.getIconName() == null ? 0 : -1;
                    }
                    return this.theTexture.getIconName().compareTo(holder2.theTexture.getIconName());
                }
                \u26032 = this.getWidth() < holder2.getWidth() ? 1 : -1;
            } else {
                Holder holder2;
                \u26032 = this.getHeight() < holder2.getHeight() ? 1 : -1;
            }
            return \u26032;
        }

        @Override
        public /* synthetic */ int compareTo(Object object) {
            return this.compareTo((Holder)object);
        }
    }
}

