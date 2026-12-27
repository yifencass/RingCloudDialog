package top.ringcloud.dialog.client;

import net.minecraft.Util;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * 直接从 {@code RCDialog/audio} 播放本地 OGG Vorbis 文件的客户端音效实例。
 * <p>
 * 不经过资源包或 sounds.json：解析时返回本实例自己的音效条目，
 * 流式加载时由 Minecraft 的 {@link JOrbisAudioStream} 打开本地文件。
 * 仍然是一个普通的 {@link SoundInstance}，因此停止与播放状态检测
 * 可以和注册音效事件共用同一套逻辑。
 */
@OnlyIn(Dist.CLIENT)
public final class LocalAudioInstance extends AbstractSoundInstance {
    private final Path audioFile;
    private final Sound localSound;
    private final WeighedSoundEvents localEvent;

    public LocalAudioInstance(ResourceLocation soundLocation, Path audioFile) {
        super(soundLocation, SoundSource.MASTER, SoundInstance.createUnseededRandom());
        this.audioFile = audioFile;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.relative = true;
        this.attenuation = SoundInstance.Attenuation.NONE;

        // 单条目、恒定音量/音高、流式播放，对应 SimpleSoundInstance.forUI 的播放参数。
        this.localSound = new Sound(soundLocation, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F),
                1, Sound.Type.FILE, true, false, 16);
        this.localEvent = new WeighedSoundEvents(soundLocation, null);
        this.localEvent.addSound(this.localSound);
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        // 不查询 SoundManager 的音效注册表，直接让 SoundEngine 使用本地音效。
        this.sound = this.localSound;
        return this.localEvent;
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
        return CompletableFuture.supplyAsync(this::openAudioStream, Util.nonCriticalIoPool());
    }

    private AudioStream openAudioStream() {
        InputStream input = null;
        try {
            input = new BufferedInputStream(Files.newInputStream(audioFile));
            return new JOrbisAudioStream(input);
        } catch (IOException e) {
            closeAfterFailure(input, e);
            throw new CompletionException(e);
        } catch (RuntimeException e) {
            closeAfterFailure(input, e);
            throw e;
        }
    }

    private static void closeAfterFailure(InputStream input, Throwable primary) {
        if (input == null) {
            return;
        }
        try {
            input.close();
        } catch (IOException closeError) {
            primary.addSuppressed(closeError);
        }
    }
}
