package top.ringcloud.dialog.model;

import com.google.gson.annotations.SerializedName;

/**
 * 封装背景图片的路径和渲染选项。
 */
public class BackgroundImageInfo {
    private String path; // 图片路径
    // 支持文档中的 render_option，同时兼容 1.21.1 原有的 renderOption 字段名
    @SerializedName(value = "render_option", alternate = {"renderOption"})
    private BackgroundRenderOption renderOption; // 渲染选项
    @SerializedName("animation_type")
    private BackgroundAnimationType animationType = BackgroundAnimationType.NONE; // 入场动画类型

    public BackgroundImageInfo() {
    }

    public BackgroundImageInfo(String path, BackgroundRenderOption renderOption) {
        this(path, renderOption, BackgroundAnimationType.NONE);
    }

    public BackgroundImageInfo(String path, BackgroundRenderOption renderOption, BackgroundAnimationType animationType) {
        this.path = path;
        this.renderOption = renderOption;
        this.animationType = animationType != null ? animationType : BackgroundAnimationType.NONE;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public BackgroundRenderOption getRenderOption() {
        return renderOption;
    }

    public void setRenderOption(BackgroundRenderOption renderOption) {
        this.renderOption = renderOption;
    }

    public BackgroundAnimationType getAnimationType() {
        return animationType != null ? animationType : BackgroundAnimationType.NONE;
    }

    public void setAnimationType(BackgroundAnimationType animationType) {
        this.animationType = animationType != null ? animationType : BackgroundAnimationType.NONE;
    }
}
