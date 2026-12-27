package top.ringcloud.dialog.model;

/**
 * 背景图片的入场动画类型（从 VNDialog 1.20.1 移植）。
 */
public enum BackgroundAnimationType {
    /**
     * 立即显示背景图片。
     */
    NONE,
    /**
     * 在 0.5 秒内从透明渐入到完全不透明。
     */
    FADE_IN
}
