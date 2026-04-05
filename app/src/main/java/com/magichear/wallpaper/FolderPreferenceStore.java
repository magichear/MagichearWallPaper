package com.magichear.wallpaper;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

public final class FolderPreferenceStore {

    private static final String PREFERENCES_NAME = "wallpaper_preferences";
    private static final String KEY_FOLDER_URI = "folder_uri";

    private final SharedPreferences sharedPreferences;

    public FolderPreferenceStore(Context context) {
        sharedPreferences = context
                .getApplicationContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public boolean saveFolderUri(Uri folderUri) {
        if (folderUri == null) {
            return false;
        }
        return sharedPreferences.edit().putString(KEY_FOLDER_URI, folderUri.toString()).commit();
    }

    public Uri getFolderUri() {
        String storedValue = sharedPreferences.getString(KEY_FOLDER_URI, null);
        if (storedValue == null || storedValue.trim().isEmpty()) {
            return null;
        }

        try {
            return Uri.parse(storedValue);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
