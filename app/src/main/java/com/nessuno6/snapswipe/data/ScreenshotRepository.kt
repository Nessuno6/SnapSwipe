package com.nessuno6.snapswipe.data

import android.content.ContentResolver
import android.content.ContentUris
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ScreenshotRepository(private val contentResolver: ContentResolver) {

    suspend fun loadItems(
        filter: MediaFilter,
        sortOrder: SortOrder,
    ): List<ScreenshotItem> = withContext(Dispatchers.IO) {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val projection = buildList {
            add(MediaStore.Images.Media._ID)
            add(MediaStore.Images.Media.DISPLAY_NAME)
            add(MediaStore.Images.Media.DATE_ADDED)
            add(MediaStore.Images.Media.SIZE)
            add(MediaStore.Images.Media.WIDTH)
            add(MediaStore.Images.Media.HEIGHT)
            add(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Images.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        val selectionParts = mutableListOf<String>()
        val selectionArgs = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            selectionParts.add("${MediaStore.MediaColumns.IS_TRASHED} = 0")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selectionParts.add("${MediaStore.MediaColumns.IS_PENDING} = 0")
        }

        if (filter == MediaFilter.SCREENSHOTS) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                selectionParts.add(
                    "(LOWER(${MediaStore.Images.Media.BUCKET_DISPLAY_NAME}) LIKE ? OR LOWER(${MediaStore.Images.Media.RELATIVE_PATH}) LIKE ? OR LOWER(${MediaStore.Images.Media.DISPLAY_NAME}) LIKE ?)"
                )
                selectionArgs.add("%screenshot%")
                selectionArgs.add("%screenshot%")
                selectionArgs.add("screenshot%")
            } else {
                selectionParts.add(
                    "(LOWER(${MediaStore.Images.Media.BUCKET_DISPLAY_NAME}) LIKE ? OR LOWER(${MediaStore.Images.Media.DISPLAY_NAME}) LIKE ?)"
                )
                selectionArgs.add("%screenshot%")
                selectionArgs.add("screenshot%")
            }
        }

        val selection = selectionParts.joinToString(" AND ").ifEmpty { null }
        val args = selectionArgs.toTypedArray().ifEmpty { null }

        val sort = when (sortOrder) {
            SortOrder.NEWEST -> "${MediaStore.Images.Media.DATE_ADDED} DESC"
            SortOrder.OLDEST -> "${MediaStore.Images.Media.DATE_ADDED} ASC"
            SortOrder.LARGEST -> "${MediaStore.Images.Media.SIZE} DESC"
        }

        val result = mutableListOf<ScreenshotItem>()
        contentResolver.query(collection, projection, selection, args, sort)?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dateIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val sizeIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val widthIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val heightIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val bucketIdx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIdx)
                val uri = ContentUris.withAppendedId(collection, id)
                val name = cursor.getString(nameIdx).orEmpty()
                val dateAdded = cursor.getLong(dateIdx)
                val size = cursor.getLong(sizeIdx)
                val width = cursor.getInt(widthIdx)
                val height = cursor.getInt(heightIdx)
                val bucket = cursor.getString(bucketIdx).orEmpty()
                if (size > 0L) {
                    result.add(
                        ScreenshotItem(
                            id = id,
                            uri = uri,
                            displayName = name,
                            dateAddedSeconds = dateAdded,
                            sizeBytes = size,
                            width = width,
                            height = height,
                            bucketName = bucket,
                        )
                    )
                }
            }
        }
        result
    }
}
