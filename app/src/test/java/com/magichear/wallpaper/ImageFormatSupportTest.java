package com.magichear.wallpaper;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ImageFormatSupportTest {

    @Test
    public void supportsJpegAndPngByName() {
        assertTrue(ImageFormatSupport.isSupportedName("a.jpg"));
        assertTrue(ImageFormatSupport.isSupportedName("b.JPEG"));
        assertTrue(ImageFormatSupport.isSupportedName("c.PnG"));
    }

    @Test
    public void supportsJpegAndPngByMimeType() {
        assertTrue(ImageFormatSupport.isSupportedMimeType("image/jpeg"));
        assertTrue(ImageFormatSupport.isSupportedMimeType("image/jpg"));
        assertTrue(ImageFormatSupport.isSupportedMimeType("image/png"));
    }

    @Test
    public void rejectsUnsupportedOrEmptyInputs() {
        assertFalse(ImageFormatSupport.isSupported("photo.gif", "image/gif"));
        assertFalse(ImageFormatSupport.isSupportedName(" "));
        assertFalse(ImageFormatSupport.isSupportedMimeType(null));
        assertFalse(ImageFormatSupport.isSupported(null, null));
    }

    @Test
    public void fallsBackToFileNameWhenMimeTypeUnavailable() {
        assertTrue(ImageFormatSupport.isSupported("cover.jpeg", null));
    }
}
