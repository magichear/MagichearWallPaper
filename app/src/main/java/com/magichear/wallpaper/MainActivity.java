package com.magichear.wallpaper;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class MainActivity extends ComponentActivity {

    private static final String READ_MEDIA_IMAGES_PERMISSION = "android.permission.READ_MEDIA_IMAGES";

    private FolderPreferenceStore folderPreferenceStore;
    private WallpaperChanger wallpaperChanger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        folderPreferenceStore = new FolderPreferenceStore(this);
        wallpaperChanger = new WallpaperChanger(this);

        ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                this::onPermissionResult
        );

        if (hasRequiredReadPermission()) {
            changeWallpaperAndFinish();
            return;
        }

        permissionLauncher.launch(getRequiredReadPermission());
    }

    private void onPermissionResult(Boolean granted) {
        if (Boolean.TRUE.equals(granted)) {
            changeWallpaperAndFinish();
            return;
        }

        Toast.makeText(this, R.string.toast_permission_denied, Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean hasRequiredReadPermission() {
        return checkSelfPermission(getRequiredReadPermission()) == PackageManager.PERMISSION_GRANTED;
    }

    private String getRequiredReadPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return READ_MEDIA_IMAGES_PERMISSION;
        }
        return Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private void changeWallpaperAndFinish() {
        WallpaperChangeResult result = wallpaperChanger.changeWallpaper(folderPreferenceStore.getFolderUri());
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