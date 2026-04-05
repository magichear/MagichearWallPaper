package com.magichear.wallpaper;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class WallpaperChangeResultTest {

    @Test
    public void successUsesEmptyNameWhenNullPassed() {
        WallpaperChangeResult result = WallpaperChangeResult.success(null);
        assertEquals(WallpaperChangeResult.Code.SUCCESS, result.getCode());
        assertEquals("", result.getImageName());
    }

    @Test
    public void factoriesReturnExpectedCodes() {
        assertEquals(
                WallpaperChangeResult.Code.NO_FOLDER_SELECTED,
                WallpaperChangeResult.noFolderSelected().getCode()
        );
        assertEquals(WallpaperChangeResult.Code.INVALID_FOLDER, WallpaperChangeResult.invalidFolder().getCode());
        assertEquals(
                WallpaperChangeResult.Code.NO_SUPPORTED_IMAGE,
                WallpaperChangeResult.noSupportedImage().getCode()
        );
        assertEquals(WallpaperChangeResult.Code.APPLY_FAILED, WallpaperChangeResult.applyFailed().getCode());
    }
}