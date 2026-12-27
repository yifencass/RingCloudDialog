package top.ringcloud.dialog.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import top.ringcloud.dialog.Dialog;
import top.ringcloud.dialog.util.RCDialogPaths;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 客户端本地创作者资源加载：动态纹理注册与本地/注册表音效选择。
 */
@OnlyIn(Dist.CLIENT)
public final class RCDialogResources {
    private static final Map<Path, CachedTexture> LOCAL_TEXTURE_CACHE = new HashMap<>();
    private static long nextTextureId = 0;
    private static long nextAudioId = 0;

    private RCDialogResources() {
    }

    public record LoadedTexture(ResourceLocation location, int width, int height) {
    }

    private record CachedTexture(FileTime modifiedTime, long fileSize, LoadedTexture texture) {
    }

    /**
     * 读取本地 PNG 并注册成动态纹理，返回可用于 GuiGraphics/RenderSystem 的资源位置。
     * 同一个文件在修改时间与大小未变化时会复用已注册的纹理。
     */
    public static LoadedTexture loadLocalTexture(Path file, String category) throws IOException {
        Path normalized = file.toAbsolutePath().normalize();
        FileTime modifiedTime = Files.getLastModifiedTime(normalized);
        long fileSize = Files.size(normalized);
        CachedTexture cached = LOCAL_TEXTURE_CACHE.get(normalized);
        if (cached != null
                && cached.modifiedTime().equals(modifiedTime)
                && cached.fileSize() == fileSize) {
            return cached.texture();
        }

        NativeImage image;
        try (InputStream input = Files.newInputStream(normalized)) {
            // NativeImage 只接受 PNG；文件会在读取完成后自动关闭。
            image = NativeImage.read(input);
        }

        int width = image.getWidth();
        int height = image.getHeight();
        DynamicTexture texture;
        try {
            texture = new DynamicTexture(image);
        } catch (RuntimeException e) {
            image.close();
            throw e;
        }

        // 创作者文件名可以包含空格、大写或中文，不能直接作为 ResourceLocation；
        // 这里使用由模组命名空间管理的合成 ID，真实文件路径只保存在本地缓存中。
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(Dialog.MODID,
                "rcdialog/" + category + "/" + Long.toUnsignedString(nextTextureId++));
        Minecraft.getInstance().getTextureManager().register(location, texture);
        LoadedTexture loaded = new LoadedTexture(location, width, height);
        LOCAL_TEXTURE_CACHE.put(normalized, new CachedTexture(modifiedTime, fileSize, loaded));
        Dialog.LOGGER.debug("Loaded local RCDialog texture '{}' from {} ({}x{})", category, normalized, width, height);
        return loaded;
    }

    /**
     * 选择并创建对话音频实例：RCDialog/audio 下的本地 .ogg 优先，否则回退到
     * 原有的 ringclouddialog 命名空间音效事件（资源包 / sounds.json）。
     */
    public static SoundInstance createDialogAudioInstance(String audioPath) {
        Path localFile = RCDialogPaths.findAudio(audioPath);
        if (localFile != null) {
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(Dialog.MODID,
                    "rcdialog/local_audio/" + Long.toUnsignedString(nextAudioId++));
            Dialog.LOGGER.debug("Playing local RCDialog audio: {}", localFile);
            return new LocalAudioInstance(location, localFile);
        }

        String soundName = audioPath;
        if (soundName.toLowerCase(Locale.ROOT).endsWith(".ogg")) {
            soundName = soundName.substring(0, soundName.length() - 4);
        }
        ResourceLocation audioLocation = ResourceLocation.fromNamespaceAndPath(Dialog.MODID, soundName);
        return SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(audioLocation), 1.0f, 1.0f);
    }
}
