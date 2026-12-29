package com.nessuno6.snapswipe.data

import android.net.Uri
import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class ScreenshotItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val dateAddedSeconds: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val bucketName: String,
) {
    fun formattedSize(): String = formatBytes(sizeBytes)

    fun formattedDate(): String {
        if (dateAddedSeconds <= 0L) return ""
        val sdf = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
        return sdf.format(Date(dateAddedSeconds * 1000L))
    }

    fun formattedResolution(): String =
        if (width > 0 && height > 0) "${width}×${height}" else ""
}

@Immutable
data class MediaFolder(
    val bucketName: String,
    val count: Int,
)

sealed interface FolderSelection {
    val label: String

    data object Screenshots : FolderSelection {
        override val label: String = "Screenshots"
    }

    data object AllPhotos : FolderSelection {
        override val label: String = "All photos"
    }

    data class Specific(val bucketName: String) : FolderSelection {
        override val label: String = bucketName
    }
}

enum class SortOrder(val label: String) {
    RANDOM("Random"),
    NEWEST("Newest first"),
    OLDEST("Oldest first"),
    LARGEST("Largest first"),
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.2f GB", gb)
}
