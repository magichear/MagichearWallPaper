package com.magichear.wallpaper;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.provider.DocumentsContract;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class MainActivity extends ComponentActivity {

    private static final String READ_MEDIA_IMAGES_PERMISSION = "android.permission.READ_MEDIA_IMAGES";

    private ActivityResultLauncher<String> permissionLauncher;
    private ActivityResultLauncher<Intent> folderPickerLauncher;

    private FolderPreferenceStore folderPreferenceStore;
    private WallpaperChanger wallpaperChanger;
    private TextView folderStatusTextView;

    private Runnable pendingActionAfterPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        folderPreferenceStore = new FolderPreferenceStore(this);
        wallpaperChanger = new WallpaperChanger(this);

        folderStatusTextView = findViewById(R.id.text_folder_status);
        Button chooseFolderButton = findViewById(R.id.button_choose_folder);
        Button changeWallpaperButton = findViewById(R.id.button_change_wallpaper);

        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                this::onPermissionResult
        );

        folderPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK
                            || result.getData() == null
                            || result.getData().getData() == null) {
                        return;
                    }
                    persistFolderSelection(result.getData().getData());
                }
        );

        chooseFolderButton.setOnClickListener(v -> ensureReadPermissionThen(this::openFolderPicker));
        changeWallpaperButton.setOnClickListener(v -> ensureReadPermissionThen(this::changeWallpaper));

        updateFolderStatus();

        if (folderPreferenceStore.getFolderUri() == null) {
            Toast.makeText(this, R.string.toast_select_folder_first, Toast.LENGTH_SHORT).show();
        }
    }

    private void ensureReadPermissionThen(Runnable action) {
        if (hasRequiredReadPermission()) {
            action.run();
            return;
        }

        pendingActionAfterPermission = action;
        permissionLauncher.launch(getRequiredReadPermission());
    }

    private void onPermissionResult(Boolean granted) {
        if (Boolean.TRUE.equals(granted) && pendingActionAfterPermission != null) {
            Runnable action = pendingActionAfterPermission;
            pendingActionAfterPermission = null;
            action.run();
            return;
        }

        pendingActionAfterPermission = null;
        Toast.makeText(this, R.string.toast_permission_denied, Toast.LENGTH_SHORT).show();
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

    private void openFolderPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        folderPickerLauncher.launch(intent);
    }

    private void persistFolderSelection(Uri treeUri) {
        Uri previousFolderUri = folderPreferenceStore.getFolderUri();
        if (previousFolderUri != null && !previousFolderUri.equals(treeUri)) {
            try {
                getContentResolver().releasePersistableUriPermission(
                        previousFolderUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (SecurityException ignored) {
                // No previously persisted permission to release.
            }
        }

        try {
            getContentResolver().takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (IllegalArgumentException | SecurityException ignored) {
            // Keep temporary permission if persistable grant is not available.
        }

        folderPreferenceStore.saveFolderUri(treeUri);
        updateFolderStatus();
        Toast.makeText(this, R.string.toast_folder_saved, Toast.LENGTH_SHORT).show();
    }

    private void changeWallpaper() {
        WallpaperChangeResult result = wallpaperChanger.changeWallpaper(folderPreferenceStore.getFolderUri());
        handleChangeResult(result);
    }

    private void handleChangeResult(WallpaperChangeResult result) {
        if (result.getCode() == WallpaperChangeResult.Code.INVALID_FOLDER) {
            folderPreferenceStore.clearFolderUri();
            updateFolderStatus();
        }

        switch (result.getCode()) {
            case SUCCESS:
                if (result.getImageName().isEmpty()) {
                    Toast.makeText(this, R.string.toast_wallpaper_changed, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(
                            this,
                            getString(R.string.toast_wallpaper_changed_with_name, result.getImageName()),
                            Toast.LENGTH_SHORT
                    ).show();
                }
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

    private void updateFolderStatus() {
        Uri folderUri = folderPreferenceStore.getFolderUri();
        if (folderUri == null) {
            folderStatusTextView.setText(R.string.folder_not_selected);
            return;
        }

        folderStatusTextView.setText(getString(R.string.folder_selected, formatFolderLabel(folderUri)));
    }

    private String formatFolderLabel(Uri folderUri) {
        try {
            return DocumentsContract.getTreeDocumentId(folderUri);
        } catch (IllegalArgumentException ignored) {
            return folderUri.toString();
        }
    }
}