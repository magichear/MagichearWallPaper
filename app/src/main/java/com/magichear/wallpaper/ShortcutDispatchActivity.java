package com.magichear.wallpaper;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

public class ShortcutDispatchActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FolderPreferenceStore folderPreferenceStore = new FolderPreferenceStore(this);
        WallpaperChanger wallpaperChanger = new WallpaperChanger(this);
        WallpaperChangeResult result = wallpaperChanger.changeWallpaper(folderPreferenceStore.getFolderUri());

        if (result.getCode() == WallpaperChangeResult.Code.INVALID_FOLDER) {
            folderPreferenceStore.clearFolderUri();
        }

        showResultToast(result);
        finish();
    }

    private void showResultToast(WallpaperChangeResult result) {
        switch (result.getCode()) {
            case SUCCESS:
                Toast.makeText(this, R.string.toast_wallpaper_changed, Toast.LENGTH_SHORT).show();
                break;
            case NO_FOLDER_SELECTED:
                Toast.makeText(this, R.string.toast_select_folder_first, Toast.LENGTH_SHORT).show();
                break;
            case NO_SUPPORTED_IMAGE:
                Toast.makeText(this, R.string.toast_no_images, Toast.LENGTH_SHORT).show();
                break;
            case INVALID_FOLDER:
                Toast.makeText(this, R.string.toast_folder_invalid, Toast.LENGTH_SHORT).show();
                break;
            case APPLY_FAILED:
                Toast.makeText(this, R.string.toast_set_wallpaper_failed, Toast.LENGTH_SHORT).show();
                break;
            default:
                break;
        }
    }
}
