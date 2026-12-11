/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.BiMap
 *  com.google.common.collect.HashBiMap
 *  com.google.common.collect.HashMultimap
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Multimap
 *  io.netty.util.internal.ThreadLocalRandom
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.apache.logging.log4j.Marker
 *  org.apache.logging.log4j.MarkerManager
 *  paulscode.sound.SoundSystem
 *  paulscode.sound.SoundSystemConfig
 *  paulscode.sound.SoundSystemException
 *  paulscode.sound.SoundSystemLogger
 *  paulscode.sound.Source
 *  paulscode.sound.codecs.CodecJOrbis
 *  paulscode.sound.libraries.LibraryLWJGLOpenAL
 */
package net.minecraft.client.audio;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import io.netty.util.internal.ThreadLocalRandom;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundPoolEntry;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.SoundSystemLogger;
import paulscode.sound.Source;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

public class SoundManager {
    private static final Marker LOG_MARKER = MarkerManager.getMarker((String)"SOUNDS");
    private static final Logger logger = LogManager.getLogger();
    private final SoundHandler sndHandler;
    private final GameSettings options;
    private SoundSystemStarterThread sndSystem;
    private boolean loaded;
    private int playTime = 0;
    private final Map<String, ISound> playingSounds = HashBiMap.create();
    private final Map<ISound, String> invPlayingSounds = ((BiMap)this.playingSounds).inverse();
    private Map<ISound, SoundPoolEntry> playingSoundPoolEntries = Maps.newHashMap();
    private final Multimap<SoundCategory, String> categorySounds = HashMultimap.create();
    private final List<ITickableSound> tickableSounds = Lists.newArrayList();
    private final Map<ISound, Integer> delayedSounds = Maps.newHashMap();
    private final Map<String, Integer> playingSoundsStopTime = Maps.newHashMap();

    public SoundManager(SoundHandler soundHandler, GameSettings gameSettings) {
        this.sndHandler = soundHandler;
        this.options = gameSettings;
        try {
            SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
            SoundSystemConfig.setCodec((String)"ogg", CodecJOrbis.class);
        }
        catch (SoundSystemException soundSystemException) {
            logger.error(LOG_MARKER, "Error linking with the LibraryJavaSound plug-in", (Throwable)soundSystemException);
        }
    }

    public void reloadSoundSystem() {
        this.unloadSoundSystem();
        this.loadSoundSystem();
    }

    private synchronized void loadSoundSystem() {
        if (this.loaded) {
            return;
        }
        try {
            new Thread(new Runnable(){

                @Override
                public void run() {
                    SoundSystemConfig.setLogger((SoundSystemLogger)new SoundSystemLogger(){

                        public void message(String string, int n) {
                            if (!string.isEmpty()) {
                                logger.info(string);
                            }
                        }

                        public void importantMessage(String string, int n) {
                            if (!string.isEmpty()) {
                                logger.warn(string);
                            }
                        }

                        public void errorMessage(String string, String string2, int n) {
                            if (!string2.isEmpty()) {
                                logger.error("Error in class '" + string + "'");
                                logger.error(string2);
                            }
                        }
                    });
                    SoundManager.this.sndSystem = new SoundSystemStarterThread();
                    SoundManager.this.loaded = true;
                    SoundManager.this.sndSystem.setMasterVolume(SoundManager.this.options.getSoundLevel(SoundCategory.MASTER));
                    logger.info(LOG_MARKER, "Sound engine started");
                }
            }, "Sound Library Loader").start();
        }
        catch (RuntimeException runtimeException) {
            logger.error(LOG_MARKER, "Error starting SoundSystem. Turning off sounds & music", (Throwable)runtimeException);
            this.options.setSoundLevel(SoundCategory.MASTER, 0.0f);
            this.options.saveOptions();
        }
    }

    private float getSoundCategoryVolume(SoundCategory soundCategory) {
        if (soundCategory == null || soundCategory == SoundCategory.MASTER) {
            return 1.0f;
        }
        return this.options.getSoundLevel(soundCategory);
    }

    public void setSoundCategoryVolume(SoundCategory soundCategory, float f) {
        if (!this.loaded) {
            return;
        }
        if (soundCategory == SoundCategory.MASTER) {
            this.sndSystem.setMasterVolume(f);
            return;
        }
        for (String string : this.categorySounds.get((Object)soundCategory)) {
            ISound iSound = this.playingSounds.get(string);
            float \u26032 = this.getNormalizedVolume(iSound, this.playingSoundPoolEntries.get(iSound), soundCategory);
            if (\u26032 <= 0.0f) {
                this.stopSound(iSound);
                continue;
            }
            this.sndSystem.setVolume(string, \u26032);
        }
    }

    public void unloadSoundSystem() {
        if (this.loaded) {
            this.stopAllSounds();
            this.sndSystem.cleanup();
            this.loaded = false;
        }
    }

    public void stopAllSounds() {
        if (this.loaded) {
            for (String string : this.playingSounds.keySet()) {
                this.sndSystem.stop(string);
            }
            this.playingSounds.clear();
            this.delayedSounds.clear();
            this.tickableSounds.clear();
            this.categorySounds.clear();
            this.playingSoundPoolEntries.clear();
            this.playingSoundsStopTime.clear();
        }
    }

    public void updateAllSounds() {
        Map.Entry<ISound, Integer> entry;
        ++this.playTime;
        for (ITickableSound iTickableSound : this.tickableSounds) {
            iTickableSound.update();
            if (iTickableSound.isDonePlaying()) {
                this.stopSound(iTickableSound);
                continue;
            }
            String \u26032 = this.invPlayingSounds.get(iTickableSound);
            this.sndSystem.setVolume(\u26032, this.getNormalizedVolume(iTickableSound, this.playingSoundPoolEntries.get(iTickableSound), this.sndHandler.getSound(iTickableSound.getSoundLocation()).getSoundCategory()));
            this.sndSystem.setPitch(\u26032, this.getNormalizedPitch(iTickableSound, this.playingSoundPoolEntries.get(iTickableSound)));
            this.sndSystem.setPosition(\u26032, iTickableSound.getXPosF(), iTickableSound.getYPosF(), iTickableSound.getZPosF());
        }
        Iterator<Map.Entry<String, ISound>> iterator = this.playingSounds.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, ISound> entry2 = iterator.next();
            entry = entry2.getKey();
            ISound \u26033 = entry2.getValue();
            if (this.sndSystem.playing((String)((Object)entry)) || (\u2603 = this.playingSoundsStopTime.get(entry).intValue()) > this.playTime) continue;
            int \u26034 = \u26033.getRepeatDelay();
            if (\u26033.canRepeat() && \u26034 > 0) {
                this.delayedSounds.put(\u26033, this.playTime + \u26034);
            }
            iterator.remove();
            logger.debug(LOG_MARKER, "Removed channel {} because it's not playing anymore", new Object[]{entry});
            this.sndSystem.removeSource((String)((Object)entry));
            this.playingSoundsStopTime.remove(entry);
            this.playingSoundPoolEntries.remove(\u26033);
            try {
                this.categorySounds.remove((Object)this.sndHandler.getSound(\u26033.getSoundLocation()).getSoundCategory(), (Object)entry);
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            if (!(\u26033 instanceof ITickableSound)) continue;
            this.tickableSounds.remove(\u26033);
        }
        Iterator<Map.Entry<ISound, Integer>> iterator2 = this.delayedSounds.entrySet().iterator();
        while (iterator2.hasNext()) {
            entry = iterator2.next();
            if (this.playTime < (Integer)entry.getValue()) continue;
            ISound \u26035 = (ISound)entry.getKey();
            if (\u26035 instanceof ITickableSound) {
                ((ITickableSound)\u26035).update();
            }
            this.playSound(\u26035);
            iterator2.remove();
        }
    }

    public boolean isSoundPlaying(ISound iSound) {
        if (!this.loaded) {
            return false;
        }
        String string = this.invPlayingSounds.get(iSound);
        if (string == null) {
            return false;
        }
        return this.sndSystem.playing(string) || this.playingSoundsStopTime.containsKey(string) && this.playingSoundsStopTime.get(string) <= this.playTime;
    }

    public void stopSound(ISound iSound) {
        if (!this.loaded) {
            return;
        }
        String string = this.invPlayingSounds.get(iSound);
        if (string != null) {
            this.sndSystem.stop(string);
        }
    }

    public void playSound(ISound iSound) {
        if (!this.loaded) {
            return;
        }
        if (this.sndSystem.getMasterVolume() <= 0.0f) {
            logger.debug(LOG_MARKER, "Skipped playing soundEvent: {}, master volume was zero", new Object[]{iSound.getSoundLocation()});
            return;
        }
        SoundEventAccessorComposite soundEventAccessorComposite = this.sndHandler.getSound(iSound.getSoundLocation());
        if (soundEventAccessorComposite == null) {
            logger.warn(LOG_MARKER, "Unable to play unknown soundEvent: {}", new Object[]{iSound.getSoundLocation()});
            return;
        }
        SoundPoolEntry \u26032 = soundEventAccessorComposite.cloneEntry();
        if (\u26032 == SoundHandler.missing_sound) {
            logger.warn(LOG_MARKER, "Unable to play empty soundEvent: {}", new Object[]{soundEventAccessorComposite.getSoundEventLocation()});
            return;
        }
        float \u26033 = iSound.getVolume();
        float \u26034 = 16.0f;
        if (\u26033 > 1.0f) {
            \u26034 *= \u26033;
        }
        SoundCategory \u26035 = soundEventAccessorComposite.getSoundCategory();
        float \u26036 = this.getNormalizedVolume(iSound, \u26032, \u26035);
        double \u26037 = this.getNormalizedPitch(iSound, \u26032);
        ResourceLocation \u26038 = \u26032.getSoundPoolEntryLocation();
        if (\u26036 == 0.0f) {
            logger.debug(LOG_MARKER, "Skipped playing sound {}, volume was zero.", new Object[]{\u26038});
            return;
        }
        boolean \u26039 = iSound.canRepeat() && iSound.getRepeatDelay() == 0;
        String \u260310 = MathHelper.getRandomUuid((Random)ThreadLocalRandom.current()).toString();
        if (\u26032.isStreamingSound()) {
            this.sndSystem.newStreamingSource(false, \u260310, SoundManager.getURLForSoundResource(\u26038), \u26038.toString(), \u26039, iSound.getXPosF(), iSound.getYPosF(), iSound.getZPosF(), iSound.getAttenuationType().getTypeInt(), \u26034);
        } else {
            this.sndSystem.newSource(false, \u260310, SoundManager.getURLForSoundResource(\u26038), \u26038.toString(), \u26039, iSound.getXPosF(), iSound.getYPosF(), iSound.getZPosF(), iSound.getAttenuationType().getTypeInt(), \u26034);
        }
        logger.debug(LOG_MARKER, "Playing sound {} for event {} as channel {}", new Object[]{\u26032.getSoundPoolEntryLocation(), soundEventAccessorComposite.getSoundEventLocation(), \u260310});
        this.sndSystem.setPitch(\u260310, (float)\u26037);
        this.sndSystem.setVolume(\u260310, \u26036);
        this.sndSystem.play(\u260310);
        this.playingSoundsStopTime.put(\u260310, this.playTime + 20);
        this.playingSounds.put(\u260310, iSound);
        this.playingSoundPoolEntries.put(iSound, \u26032);
        if (\u26035 != SoundCategory.MASTER) {
            this.categorySounds.put((Object)\u26035, (Object)\u260310);
        }
        if (iSound instanceof ITickableSound) {
            this.tickableSounds.add((ITickableSound)iSound);
        }
    }

    private float getNormalizedPitch(ISound iSound, SoundPoolEntry soundPoolEntry) {
        return (float)MathHelper.clamp_double((double)iSound.getPitch() * soundPoolEntry.getPitch(), 0.5, 2.0);
    }

    private float getNormalizedVolume(ISound iSound, SoundPoolEntry soundPoolEntry, SoundCategory soundCategory) {
        return (float)MathHelper.clamp_double((double)iSound.getVolume() * soundPoolEntry.getVolume(), 0.0, 1.0) * this.getSoundCategoryVolume(soundCategory);
    }

    public void pauseAllSounds() {
        for (String string : this.playingSounds.keySet()) {
            logger.debug(LOG_MARKER, "Pausing channel {}", new Object[]{string});
            this.sndSystem.pause(string);
        }
    }

    public void resumeAllSounds() {
        for (String string : this.playingSounds.keySet()) {
            logger.debug(LOG_MARKER, "Resuming channel {}", new Object[]{string});
            this.sndSystem.play(string);
        }
    }

    public void playDelayedSound(ISound iSound, int n) {
        this.delayedSounds.put(iSound, this.playTime + n);
    }

    private static URL getURLForSoundResource(final ResourceLocation resourceLocation) {
        String string = String.format("%s:%s:%s", "mcsounddomain", resourceLocation.getResourceDomain(), resourceLocation.getResourcePath());
        URLStreamHandler \u26032 = new URLStreamHandler(){

            @Override
            protected URLConnection openConnection(URL uRL) {
                return new URLConnection(uRL){

                    @Override
                    public void connect() throws IOException {
                    }

                    @Override
                    public InputStream getInputStream() throws IOException {
                        return Minecraft.getMinecraft().getResourceManager().getResource(resourceLocation).getInputStream();
                    }
                };
            }
        };
        try {
            return new URL(null, string, \u26032);
        }
        catch (MalformedURLException \u26033) {
            throw new Error("TODO: Sanely handle url exception! :D");
        }
    }

    public void setListener(EntityPlayer entityPlayer, float f) {
        if (!this.loaded || entityPlayer == null) {
            return;
        }
        \u2603 = entityPlayer.prevRotationPitch + (entityPlayer.rotationPitch - entityPlayer.prevRotationPitch) * f;
        \u2603 = entityPlayer.prevRotationYaw + (entityPlayer.rotationYaw - entityPlayer.prevRotationYaw) * f;
        double d = entityPlayer.prevPosX + (entityPlayer.posX - entityPlayer.prevPosX) * (double)f;
        \u2603 = entityPlayer.prevPosY + (entityPlayer.posY - entityPlayer.prevPosY) * (double)f + (double)entityPlayer.getEyeHeight();
        \u2603 = entityPlayer.prevPosZ + (entityPlayer.posZ - entityPlayer.prevPosZ) * (double)f;
        float \u26032 = MathHelper.cos((\u2603 + 90.0f) * ((float)Math.PI / 180));
        float \u26033 = MathHelper.sin((\u2603 + 90.0f) * ((float)Math.PI / 180));
        float \u26034 = MathHelper.cos(-\u2603 * ((float)Math.PI / 180));
        float \u26035 = MathHelper.sin(-\u2603 * ((float)Math.PI / 180));
        float \u26036 = MathHelper.cos((-\u2603 + 90.0f) * ((float)Math.PI / 180));
        float \u26037 = MathHelper.sin((-\u2603 + 90.0f) * ((float)Math.PI / 180));
        float \u26038 = \u26032 * \u26034;
        float \u26039 = \u26035;
        float \u260310 = \u26033 * \u26034;
        float \u260311 = \u26032 * \u26036;
        float \u260312 = \u26037;
        float \u260313 = \u26033 * \u26036;
        this.sndSystem.setListenerPosition((float)d, (float)\u2603, (float)\u2603);
        this.sndSystem.setListenerOrientation(\u26038, \u26039, \u260310, \u260311, \u260312, \u260313);
    }

    class SoundSystemStarterThread
    extends SoundSystem {
        private SoundSystemStarterThread() {
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        public boolean playing(String string) {
            Object object = SoundSystemConfig.THREAD_SYNC;
            synchronized (object) {
                if (this.soundLibrary == null) {
                    return false;
                }
                Source source = (Source)this.soundLibrary.getSources().get(string);
                if (source == null) {
                    return false;
                }
                return source.playing() || source.paused() || source.preLoad;
            }
        }
    }
}

