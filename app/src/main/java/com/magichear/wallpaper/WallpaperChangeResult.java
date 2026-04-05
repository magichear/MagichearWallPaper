package com.magichear.wallpaper;

public final class WallpaperChangeResult {

    public enum Code {
        SUCCESS,
        NO_FOLDER_SELECTED,
        INVALID_FOLDER,
        NO_SUPPORTED_IMAGE,
        APPLY_FAILED
    }

    private final Code code;
    private final String imageName;

    private WallpaperChangeResult(Code code, String imageName) {
        this.code = code;
        this.imageName = imageName;
    }

    public static WallpaperChangeResult success(String imageName) {
        String safeName = imageName == null ? "" : imageName;
        return new WallpaperChangeResult(Code.SUCCESS, safeName);
    }

    public static WallpaperChangeResult noFolderSelected() {
        return new WallpaperChangeResult(Code.NO_FOLDER_SELECTED, "");
    }

    public static WallpaperChangeResult invalidFolder() {
        return new WallpaperChangeResult(Code.INVALID_FOLDER, "");
    }

    public static WallpaperChangeResult noSupportedImage() {
        return new WallpaperChangeResult(Code.NO_SUPPORTED_IMAGE, "");
    }

    public static WallpaperChangeResult applyFailed() {
        return new WallpaperChangeResult(Code.APPLY_FAILED, "");
    }

    public Code getCode() {
        return code;
    }

    public String getImageName() {
        return imageName;
    }
}
