package com.magichear.wallpaper;

import java.util.Locale;

public final class ImageFormatSupport {

    private ImageFormatSupport() {
    }

    public static boolean isSupported(String displayName, String mimeType) {
        return isSupportedMimeType(mimeType) || isSupportedName(displayName);
    }

    public static boolean isSupportedMimeType(String mimeType) {
        if (mimeType == null) {
            return false;
        }
        String normalized = mimeType.trim().toLowerCase(Locale.ROOT);
        return "image/jpeg".equals(normalized)
                || "image/jpg".equals(normalized)
                || "image/png".equals(normalized);
    }

    public static boolean isSupportedName(String displayName) {
        if (displayName == null) {
            return false;
        }
        String normalized = displayName.trim().toLowerCase(Locale.ROOT);
        return normalized.endsWith(".jpg")
                || normalized.endsWith(".jpeg")
                || normalized.endsWith(".png");
    }
}
