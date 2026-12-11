/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.ITickable;
import net.minecraft.client.renderer.texture.ITickableTextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TextureManager
implements ITickable,
IResourceManagerReloadListener {
    private static final Logger logger = LogManager.getLogger();
    private final Map<ResourceLocation, ITextureObject> mapTextureObjects = Maps.newHashMap();
    private final List<ITickable> listTickables = Lists.newArrayList();
    private final Map<String, Integer> mapTextureCounters = Maps.newHashMap();
    private IResourceManager theResourceManager;

    public TextureManager(IResourceManager iResourceManager) {
        this.theResourceManager = iResourceManager;
    }

    public void bindTexture(ResourceLocation resourceLocation) {
        ITextureObject iTextureObject = this.mapTextureObjects.get(resourceLocation);
        if (iTextureObject == null) {
            iTextureObject = new SimpleTexture(resourceLocation);
            this.loadTexture(resourceLocation, iTextureObject);
        }
        TextureUtil.bindTexture(iTextureObject.getGlTextureId());
    }

    public boolean loadTickableTexture(ResourceLocation resourceLocation, ITickableTextureObject iTickableTextureObject) {
        if (this.loadTexture(resourceLocation, iTickableTextureObject)) {
            this.listTickables.add(iTickableTextureObject);
            return true;
        }
        return false;
    }

    public boolean loadTexture(ResourceLocation resourceLocation, ITextureObject iTextureObject2) {
        boolean \u26033 = true;
        try {
            iTextureObject2.loadTexture(this.theResourceManager);
        }
        catch (IOException \u26032) {
            logger.warn("Failed to load texture: " + resourceLocation, (Throwable)\u26032);
            ITextureObject iTextureObject2 = TextureUtil.missingTexture;
            this.mapTextureObjects.put(resourceLocation, iTextureObject2);
            \u26033 = false;
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Registering texture");
            CrashReportCategory \u26034 = crashReport.makeCategory("Resource location being registered");
            final ITextureObject \u26035 = iTextureObject2;
            \u26034.addCrashSection("Resource location", resourceLocation);
            \u26034.addCrashSectionCallable("Texture object class", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return \u26035.getClass().getName();
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException(crashReport);
        }
        this.mapTextureObjects.put(resourceLocation, iTextureObject2);
        return \u26033;
    }

    public ITextureObject getTexture(ResourceLocation resourceLocation) {
        return this.mapTextureObjects.get(resourceLocation);
    }

    public ResourceLocation getDynamicTextureLocation(String string, DynamicTexture dynamicTexture) {
        Integer n = this.mapTextureCounters.get(string);
        if (n == null) {
            n = 1;
        } else {
            Integer n2 = n;
            Integer n3 = n = Integer.valueOf(n + 1);
        }
        this.mapTextureCounters.put(string, n);
        ResourceLocation \u26032 = new ResourceLocation(String.format("dynamic/%s_%d", string, n));
        this.loadTexture(\u26032, dynamicTexture);
        return \u26032;
    }

    @Override
    public void tick() {
        for (ITickable iTickable : this.listTickables) {
            iTickable.tick();
        }
    }

    public void deleteTexture(ResourceLocation resourceLocation) {
        ITextureObject iTextureObject = this.getTexture(resourceLocation);
        if (iTextureObject != null) {
            TextureUtil.deleteTexture(iTextureObject.getGlTextureId());
        }
    }

    @Override
    public void onResourceManagerReload(IResourceManager iResourceManager) {
        for (Map.Entry<ResourceLocation, ITextureObject> entry : this.mapTextureObjects.entrySet()) {
            this.loadTexture(entry.getKey(), entry.getValue());
        }
    }
}

