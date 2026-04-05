package com.magichear.wallpaper;

import android.app.WallpaperManager;
import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class WallpaperChanger {

    private final Context appContext;
    private final RandomSupportedIndexPicker indexPicker;

    public WallpaperChanger(Context context) {
        this(context, new Random());
    }

    WallpaperChanger(Context context, Random random) {
        this.appContext = context.getApplicationContext();
        this.indexPicker = new RandomSupportedIndexPicker(random);
    }

    public WallpaperChangeResult changeWallpaper(Uri folderUri) {
        if (folderUri == null) {
            return WallpaperChangeResult.noFolderSelected();
        }

        List<ImageDocument> imageDocuments = loadFolderEntries(folderUri);
        if (imageDocuments == null) {
            return WallpaperChangeResult.invalidFolder();
        }

        List<Boolean> supportedFlags = new ArrayList<>(imageDocuments.size());
        for (ImageDocument imageDocument : imageDocuments) {
            supportedFlags.add(ImageFormatSupport.isSupported(
                    imageDocument.displayName,
                    imageDocument.mimeType
            ));
        }

        int selectedIndex = indexPicker.pickIndex(supportedFlags);
        if (selectedIndex < 0) {
            return WallpaperChangeResult.noSupportedImage();
        }

        return applyWallpaper(imageDocuments.get(selectedIndex));
    }

    private List<ImageDocument> loadFolderEntries(Uri treeUri) {
        String treeDocumentId;
        try {
            treeDocumentId = DocumentsContract.getTreeDocumentId(treeUri);
        } catch (IllegalArgumentException ignored) {
            return null;
        }

        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocumentId);
        ContentResolver contentResolver = appContext.getContentResolver();
        String[] projection = new String[]{
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
        };

        List<ImageDocument> imageDocuments = new ArrayList<>();
        try (Cursor cursor = contentResolver.query(childrenUri, projection, null, null, null)) {
            if (cursor == null) {
                return null;
            }

            int idColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID);
            int nameColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME);
            int mimeColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE);
            if (idColumn < 0 || nameColumn < 0 || mimeColumn < 0) {
                return null;
            }

            while (cursor.moveToNext()) {
                String documentId = cursor.getString(idColumn);
                String displayName = cursor.getString(nameColumn);
                String mimeType = cursor.getString(mimeColumn);
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mimeType)) {
                    continue;
                }

                Uri documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId);
                imageDocuments.add(new ImageDocument(documentUri, displayName, mimeType));
            }
        } catch (IllegalArgumentException | SecurityException ignored) {
            return null;
        }

        return imageDocuments;
    }

    private WallpaperChangeResult applyWallpaper(ImageDocument imageDocument) {
        try (InputStream inputStream = appContext.getContentResolver().openInputStream(imageDocument.uri)) {
            if (inputStream == null) {
                return WallpaperChangeResult.applyFailed();
            }

            WallpaperManager wallpaperManager = WallpaperManager.getInstance(appContext);
            wallpaperManager.setStream(inputStream, null, true, WallpaperManager.FLAG_SYSTEM);
            return WallpaperChangeResult.success(imageDocument.displayName);
        } catch (IOException | SecurityException ignored) {
            return WallpaperChangeResult.applyFailed();
        }
    }

    private static final class ImageDocument {
        final Uri uri;
        final String displayName;
        final String mimeType;

        ImageDocument(Uri uri, String displayName, String mimeType) {
            this.uri = uri;
            this.displayName = displayName;
            this.mimeType = mimeType;
        }
    }
}
