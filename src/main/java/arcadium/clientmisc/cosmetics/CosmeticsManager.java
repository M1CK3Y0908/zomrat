package arcadium.clientmisc.cosmetics;

import arcadium.clientmisc.backend.WebClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CosmeticsManager {
    private static final CosmeticsManager INSTANCE = new CosmeticsManager();
    private final ExecutorService threadPool = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "Arcadium-Cosmetics-Loader");
        t.setDaemon(true);
        return t;
    });

    // IGN / Username -> CosmeticData
    private final Map<String, CosmeticData> cosmeticMap = new ConcurrentHashMap<>();
    private final File cacheDir;

    public static class CosmeticData {
        public String inGameName;
        public String username;
        public String skinUrl;
        public String skinModel = "classic"; // "classic" or "slim"
        public String capeUrl;
        public long updatedAt = 0L;

        public volatile ResourceLocation skinLocation;
        public volatile ResourceLocation capeLocation;
        public volatile boolean skinLoading = false;
        public volatile boolean capeLoading = false;
    }

    private CosmeticsManager() {
        this.cacheDir = new File(Minecraft.getMinecraft().mcDataDir, "arcadium/cosmetics_cache");
        new File(cacheDir, "skins").mkdirs();
        new File(cacheDir, "capes").mkdirs();
    }

    public static CosmeticsManager getInstance() {
        return INSTANCE;
    }

    public ResourceLocation getCustomSkin(String ign) {
        if (ign == null || ign.isEmpty()) return null;
        CosmeticData data = cosmeticMap.get(ign.toLowerCase());
        if (data != null && data.skinLocation != null) {
            return data.skinLocation;
        }

        // Local player fallback to current logged in account
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && ign.equalsIgnoreCase(mc.thePlayer.getName()) && WebClient.isLoggedIn && WebClient.currentUsername != null) {
            CosmeticData selfData = cosmeticMap.get(WebClient.currentUsername.toLowerCase());
            if (selfData != null && selfData.skinLocation != null) {
                return selfData.skinLocation;
            }
        }
        return null;
    }

    public ResourceLocation getCustomCape(String ign) {
        if (ign == null || ign.isEmpty()) return null;
        CosmeticData data = cosmeticMap.get(ign.toLowerCase());
        if (data != null && data.capeLocation != null) {
            return data.capeLocation;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && ign.equalsIgnoreCase(mc.thePlayer.getName()) && WebClient.isLoggedIn && WebClient.currentUsername != null) {
            CosmeticData selfData = cosmeticMap.get(WebClient.currentUsername.toLowerCase());
            if (selfData != null && selfData.capeLocation != null) {
                return selfData.capeLocation;
            }
        }
        return null;
    }

    public String getCustomSkinType(String ign) {
        if (ign == null || ign.isEmpty()) return null;
        CosmeticData data = cosmeticMap.get(ign.toLowerCase());
        if (data != null && data.skinLocation != null) {
            return "slim".equalsIgnoreCase(data.skinModel) ? "slim" : "default";
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && ign.equalsIgnoreCase(mc.thePlayer.getName()) && WebClient.isLoggedIn && WebClient.currentUsername != null) {
            CosmeticData selfData = cosmeticMap.get(WebClient.currentUsername.toLowerCase());
            if (selfData != null && selfData.skinLocation != null) {
                return "slim".equalsIgnoreCase(selfData.skinModel) ? "slim" : "default";
            }
        }
        return null;
    }

    public void updatePlayerCosmetics(String inGameName, String username, String skinUrl, String skinModel, String capeUrl, long updatedAt) {
        CosmeticData data = new CosmeticData();
        data.inGameName = inGameName;
        data.username = username;
        data.skinUrl = skinUrl;
        data.skinModel = skinModel != null ? skinModel : "classic";
        data.capeUrl = capeUrl;
        data.updatedAt = updatedAt;

        if (inGameName != null && !inGameName.isEmpty()) {
            cosmeticMap.put(inGameName.toLowerCase(), data);
        }
        if (username != null && !username.isEmpty()) {
            cosmeticMap.put(username.toLowerCase(), data);
        }

        // 异步按需加载皮肤与披风
        if (skinUrl != null && !skinUrl.isEmpty()) {
            loadSkinAsync(data);
        }
        if (capeUrl != null && !capeUrl.isEmpty()) {
            loadCapeAsync(data);
        }
    }

    public void updatePlayerCosmeticsByUsername(String username, String skinUrl, String skinModel, String capeUrl, long updatedAt) {
        if (username == null || username.isEmpty()) return;

        CosmeticData existing = cosmeticMap.get(username.toLowerCase());
        String ign = existing != null ? existing.inGameName : username;

        // 如果是本地玩家，绑定本地 IGN
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && WebClient.isLoggedIn && username.equalsIgnoreCase(WebClient.currentUsername)) {
            ign = mc.thePlayer.getName();
        }

        updatePlayerCosmetics(ign, username, skinUrl, skinModel, capeUrl, updatedAt);
    }

    public void loadSelfCosmetics(String username) {
        if (username == null || username.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        String ign = mc.thePlayer != null ? mc.thePlayer.getName() : username;

        String skinUrl = "/api/public/cosmetics/skin/" + username;
        String capeUrl = "/api/public/cosmetics/cape/" + username;
        updatePlayerCosmetics(ign, username, skinUrl, "classic", capeUrl, System.currentTimeMillis());
    }

    private void loadSkinAsync(CosmeticData data) {
        if (data.skinLoading) return;
        data.skinLoading = true;

        threadPool.execute(() -> {
            try {
                BufferedImage image = fetchImage(data.skinUrl, "skins", data.username, data.updatedAt);
                if (image != null) {
                    BufferedImage finalSkin = normalizeSkinImage(image);
                    Minecraft.getMinecraft().addScheduledTask(() -> {
                        try {
                            DynamicTexture dynamicTexture = new DynamicTexture(finalSkin);
                            String resKey = "arcadium_skin_" + (data.username != null ? data.username : data.inGameName).toLowerCase() + "_" + data.updatedAt;
                            ResourceLocation loc = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation(resKey, dynamicTexture);
                            data.skinLocation = loc;

                            // 实时刷新当前世界中所有玩家的 3D 皮肤层缓存
                            arcadium.clientother.module.modules.SkinLayers3D skinMod = arcadium.clientother.module.modules.SkinLayers3D.getInstance();
                            if (skinMod != null) {
                                skinMod.refreshAll();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            data.skinLoading = false;
                        }
                    });
                } else {
                    data.skinLoading = false;
                }
            } catch (Exception e) {
                data.skinLoading = false;
            }
        });
    }

    private BufferedImage normalizeSkinImage(BufferedImage img) {
        if (img == null) return null;
        int w = img.getWidth();
        int h = img.getHeight();
        if (w == 64 && h == 64 && img.getType() == BufferedImage.TYPE_INT_ARGB) {
            return img;
        }

        BufferedImage out = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = out.createGraphics();
        if (w == 64 && h == 32) {
            // 兼容 1.7 64x32 旧版皮肤，拷贝基础层
            g.drawImage(img, 0, 0, null);
        } else {
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(img, 0, 0, 64, 64, null);
        }
        g.dispose();
        return out;
    }

    public static BufferedImage normalizeCapeImage(BufferedImage img) {
        if (img == null) return null;
        int w = img.getWidth();
        int h = img.getHeight();

        // 1. 如果已经是标准 2:1 比例 (如 64x32, 128x64, 512x256, 1024x512)
        if (w == h * 2 && img.getType() == BufferedImage.TYPE_INT_ARGB) {
            return img;
        }

        // 2. 紧凑型无边框裁剪披风 (22x17, 44x34, 352x272 等 OptiFine/社区自定义披风格式)
        if (w == 22 && h == 17) {
            BufferedImage out = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(img, 0, 0, null);
            g.dispose();
            return out;
        }
        if (w == 44 && h == 34) {
            BufferedImage out = new BufferedImage(128, 64, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(img, 0, 0, null);
            g.dispose();
            return out;
        }
        if (w == 352 && h == 272) {
            BufferedImage out = new BufferedImage(1024, 512, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(img, 0, 0, null);
            g.dispose();
            return out;
        }

        // 3. 1:1 正方形披风 (如 64x64, 128x128, 512x512)
        if (w == h) {
            BufferedImage out = new BufferedImage(w, w / 2, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(img.getSubimage(0, 0, w, w / 2), 0, 0, null);
            g.dispose();
            return out;
        }

        // 4. 其它非标准比例适配至最接近的 2:1 标准 UV 画布
        int targetH = 32;
        while (targetH < h) {
            targetH *= 2;
        }
        int targetW = targetH * 2;

        BufferedImage out = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        double ratio = (double) w / (double) h;
        if (Math.abs(ratio - (22.0 / 17.0)) < 0.15) {
            int drawW = (int) (targetW * (22.0 / 64.0));
            int drawH = (int) (targetH * (17.0 / 32.0));
            g.drawImage(img, 0, 0, drawW, drawH, null);
        } else {
            g.drawImage(img, 0, 0, targetW, targetH, null);
        }
        g.dispose();
        return out;
    }

    private void loadCapeAsync(CosmeticData data) {
        if (data.capeLoading) return;
        data.capeLoading = true;

        threadPool.execute(() -> {
            try {
                BufferedImage rawImage = fetchImage(data.capeUrl, "capes", data.username, data.updatedAt);
                if (rawImage != null) {
                    BufferedImage finalCape = normalizeCapeImage(rawImage);
                    Minecraft.getMinecraft().addScheduledTask(() -> {
                        try {
                            DynamicTexture dynamicTexture = new DynamicTexture(finalCape);
                            String resKey = "arcadium_cape_" + (data.username != null ? data.username : data.inGameName).toLowerCase() + "_" + data.updatedAt;
                            ResourceLocation loc = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation(resKey, dynamicTexture);
                            data.capeLocation = loc;
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            data.capeLoading = false;
                        }
                    });
                } else {
                    data.capeLoading = false;
                }
            } catch (Exception e) {
                data.capeLoading = false;
            }
        });
    }

    private BufferedImage fetchImage(String pathOrUrl, String subfolder, String username, long updatedAt) {
        if (pathOrUrl == null || pathOrUrl.isEmpty()) return null;

        String fullUrl = pathOrUrl;
        if (pathOrUrl.startsWith("/")) {
            String base = WebClient.API_BASE;
            if (base.endsWith("/api")) {
                base = base.substring(0, base.length() - 4);
            }
            fullUrl = base + pathOrUrl;
        }

        File localCacheFile = new File(new File(cacheDir, subfolder), (username != null ? username : "unknown") + "_" + updatedAt + ".png");
        if (localCacheFile.exists() && localCacheFile.length() > 0) {
            try (InputStream in = new FileInputStream(localCacheFile)) {
                return ImageIO.read(in);
            } catch (Exception ignored) {}
        }

        try {
            URL url = new URL(fullUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "ArcadiumClient/1.0");

            if (conn.getResponseCode() == 200) {
                try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(localCacheFile)) {
                    byte[] buffer = new byte[4096];
                    int len;
                    while ((len = in.read(buffer)) != -1) {
                        out.write(buffer, 0, len);
                    }
                }
                try (InputStream in = new FileInputStream(localCacheFile)) {
                    return ImageIO.read(in);
                }
            }
        } catch (Exception e) {
            // e.printStackTrace();
        }
        return null;
    }
}
