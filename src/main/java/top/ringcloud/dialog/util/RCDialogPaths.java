package top.ringcloud.dialog.util;

import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;
import top.ringcloud.dialog.Dialog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;

/**
 * RingCloudDialog（RCD）的本地创作者资源路径工具。
 * <p>
 * 模组会在游戏目录（与 mods、config、saves 同级）下创建 {@code RCDialog} 文件夹。
 * 图片和音频直接放在固定的子文件夹里即可；对话 JSON 仍由数据包提供，
 * 原有资源包/内置资源在不存在的本地文件处继续作为回退。
 */
public final class RCDialogPaths {
    public static final String ROOT_DIR_NAME = "RCDialog";
    public static final String PORTRAITS_DIR = "portraits";
    public static final String BACKGROUNDS_DIR = "backgrounds";
    public static final String DIALOG_BACKGROUND_DIR = "dialog_background";
    public static final String AUDIO_DIR = "audio";
    public static final String DIALOG_BACKGROUND_FILE = "background.png";
    public static final String README_FILE = "README.txt";

    private static final List<String> RESOURCE_DIRECTORIES = List.of(
            PORTRAITS_DIR, BACKGROUNDS_DIR, DIALOG_BACKGROUND_DIR, AUDIO_DIR
    );

    private static final String README_CONTENT = """
            RingCloudDialog (RCD) 创作者资源目录
            ====================================

            本目录由模组在游戏启动时自动创建。把你制作的图片和音频放到下面的
            固定子文件夹里即可，无需制作资源包。对话 JSON 仍由数据包提供：
              data/ringclouddialog/dialogs/<name>.json

            固定子文件夹（请保留这些名称）：
              portraits/          立绘（PNG），例如 portraits/leaf.png
              backgrounds/        对话背景图 / CG（PNG），例如 backgrounds/cg_01.png
              dialog_background/  对话框底图（固定文件名 background.png）
              audio/              对话音频（OGG Vorbis），例如 audio/hello.ogg

            在对话 JSON 的 path / audio 中直接写相对这些文件夹的路径即可，
            支持使用下级子文件夹，例如 "path": "chapter1/leaf.png"：
              "portraits": [ { "path": "leaf.png", ... } ]
              "background_image": { "path": "cg_01.png", ... }
              "audio": "hello.ogg"   也可以写 "hello"，模组会自动尝试 hello.ogg

            加载规则：
              1. 本地 RCDialog/<固定文件夹>/<路径> 存在时优先使用它。
              2. 本地文件不存在时，继续兼容原有资源包与模组内置资源：
                 assets/ringclouddialog/textures/portraits/...
                 assets/ringclouddialog/textures/backgrounds/...
                 assets/ringclouddialog/textures/dialog_background/background.png
                 以及 sounds.json 中注册的 ringclouddialog:<name> 音效事件。
              3. 本地图片仅支持 PNG；本地音频仅支持 OGG Vorbis（.ogg）。
              4. 不允许使用 ../ 等路径跳出固定文件夹；无效或不存在的文件会
                 写入日志，并回退到资源包资源或跳过该资源。
              5. 修改本地文件后，可在游戏内执行 /dialog reload 重新加载对话；
                 图片和音频会在下次打开对话条目时生效。

            完整的对话 JSON 写法见模组源码仓库的 README.md。
            """;

    private RCDialogPaths() {
    }

    /**
     * @return 游戏目录下的 RCDialog 根目录（绝对、规范化路径）。
     */
    public static Path getRootDir() {
        return FMLPaths.GAMEDIR.get().resolve(ROOT_DIR_NAME).toAbsolutePath().normalize();
    }

    /**
     * 创建 RCDialog 根目录和所有固定子文件夹；首次创建时写入一份使用说明。
     * 该方法可重复调用，不会覆盖创作者已有的文件。
     */
    public static void ensureDirectories() {
        Path root = getRootDir();
        try {
            boolean rootIsNew = !Files.isDirectory(root);
            Files.createDirectories(root);
            for (String directory : RESOURCE_DIRECTORIES) {
                Files.createDirectories(root.resolve(directory));
            }
            Path readme = root.resolve(README_FILE);
            if (!Files.exists(readme)) {
                Files.writeString(readme, README_CONTENT, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            }
            if (rootIsNew) {
                Dialog.LOGGER.info("Created RCDialog resource folder at {}", root);
            }
        } catch (IOException | RuntimeException e) {
            Dialog.LOGGER.error("Failed to create RCDialog resource directories at {}: {}", root, e.toString());
        }
    }

    @Nullable
    public static Path findPortrait(String relativePath) {
        return resolveResource(PORTRAITS_DIR, relativePath);
    }

    @Nullable
    public static Path findBackground(String relativePath) {
        return resolveResource(BACKGROUNDS_DIR, relativePath);
    }

    @Nullable
    public static Path findDialogBackground() {
        return resolveResource(DIALOG_BACKGROUND_DIR, DIALOG_BACKGROUND_FILE);
    }

    /**
     * 查找本地音频。支持 {@code hello.ogg} 与省略扩展名的 {@code hello}。
     */
    @Nullable
    public static Path findAudio(String audioPath) {
        if (audioPath == null || audioPath.isBlank()) {
            return null;
        }
        Path direct = resolveResource(AUDIO_DIR, audioPath);
        if (direct != null) {
            return direct;
        }
        if (!audioPath.toLowerCase(Locale.ROOT).endsWith(".ogg")) {
            return resolveResource(AUDIO_DIR, audioPath + ".ogg");
        }
        return null;
    }

    /**
     * 安全地把创作者的相对路径解析到固定子文件夹内。
     * 绝对路径、包含 ../ 越界的路径以及指向目录的路径都会返回 null。
     */
    @Nullable
    public static Path resolveResource(String directory, String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return null;
        }
        try {
            Path base = getRootDir().resolve(directory).normalize();
            // 让 JSON 里的 Windows 风格反斜杠也可以用；统一后再做越界检查。
            String portablePath = relativePath.replace('\\', '/');
            Path candidate = base.resolve(portablePath).normalize();
            if (!candidate.startsWith(base) || candidate.equals(base)) {
                Dialog.LOGGER.warn("RCDialog resource path '{}' escapes the fixed '{}' folder and was rejected.",
                        relativePath, directory);
                return null;
            }
            if (!Files.isRegularFile(candidate)) {
                return null;
            }
            return candidate;
        } catch (InvalidPathException | SecurityException e) {
            Dialog.LOGGER.warn("Invalid RCDialog resource path '{}' in '{}': {}", relativePath, directory, e.getMessage());
            return null;
        }
    }
}
