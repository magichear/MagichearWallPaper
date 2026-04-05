package com.magichear.wallpaper;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.ClipData;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class FolderSetupActivity extends ComponentActivity {

    private static final String READ_MEDIA_IMAGES_PERMISSION = "android.permission.READ_MEDIA_IMAGES";

    private FolderPreferenceStore folderPreferenceStore;
    private ActivityResultLauncher<Intent> folderPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        folderPreferenceStore = new FolderPreferenceStore(this);
        ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                this::onPermissionResult
        );
        folderPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                        finish();
                        return;
                    }

                    Intent data = result.getData();
                    Uri treeUri = extractTreeUri(data);
                    if (treeUri == null) {
                        Toast.makeText(this, R.string.toast_folder_save_failed, Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    boolean saved = persistFolderSelection(treeUri, data.getFlags());
                    if (saved) {
                        saved = folderPreferenceStore.getFolderUri() != null;
                    }
                    int toastMessage = saved ? R.string.toast_folder_saved : R.string.toast_folder_save_failed;
                    Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();
                    finish();
                }
        );

        if (hasRequiredReadPermission()) {
            openFolderPicker();
            return;
        }

        permissionLauncher.launch(getRequiredReadPermission());
    }

    private void onPermissionResult(Boolean granted) {
        if (Boolean.TRUE.equals(granted)) {
            openFolderPicker();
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

    private void openFolderPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        folderPickerLauncher.launch(intent);
    }

    private Uri extractTreeUri(Intent data) {
        Uri treeUri = data.getData();
        if (treeUri != null) {
            return treeUri;
        }

        ClipData clipData = data.getClipData();
        if (clipData != null && clipData.getItemCount() > 0) {
            return clipData.getItemAt(0).getUri();
        }

        return null;
    }

    private boolean persistFolderSelection(Uri treeUri, int intentFlags) {
        int grantFlags = intentFlags & (
                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        );
        if (grantFlags == 0) {
            grantFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
        }

        Uri previousFolderUri = folderPreferenceStore.getFolderUri();
        if (previousFolderUri != null && !previousFolderUri.equals(treeUri)) {
            try {
                getContentResolver().releasePersistableUriPermission(
                        previousFolderUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                );
            } catch (SecurityException ignored) {
                // No previously persisted permission to release.
            }
        }

        try {
            getContentResolver().takePersistableUriPermission(
                    treeUri,
                    grantFlags
            );
        } catch (IllegalArgumentException | SecurityException ignored) {
            // Keep temporary permission if persistable grant is not available.
        }

        return folderPreferenceStore.saveFolderUri(treeUri);
    }
}