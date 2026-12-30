package com.nessuno6.snapswipe.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nessuno6.snapswipe.data.FolderSelection
import com.nessuno6.snapswipe.data.MediaFolder
import com.nessuno6.snapswipe.data.ScreenshotItem
import com.nessuno6.snapswipe.data.ScreenshotRepository
import com.nessuno6.snapswipe.data.SortOrder
import com.nessuno6.snapswipe.data.formatBytes
import com.nessuno6.snapswipe.update.ReleaseInfo
import com.nessuno6.snapswipe.update.UpdateCheckResult
import com.nessuno6.snapswipe.update.UpdateManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class SwipeAction { TRASH, KEEP }

data class SwipeRecord(
    val item: ScreenshotItem,
    val action: SwipeAction,
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val release: ReleaseInfo) : UpdateUiState
    data class Downloading(val release: ReleaseInfo, val progress: Float) : UpdateUiState
    data class ReadyToInstall(val release: ReleaseInfo, val apkFile: File) : UpdateUiState
    data class Error(val message: String) : UpdateUiState
}

data class SnapSwipeUiState(
    val items: List<ScreenshotItem> = emptyList(),
    val availableFolders: List<MediaFolder> = emptyList(),
    val currentIndex: Int = 0,
    val trashQueue: List<ScreenshotItem> = emptyList(),
    val history: List<SwipeRecord> = emptyList(),
    val folderSelection: FolderSelection = FolderSelection.Screenshots,
    val sortOrder: SortOrder = SortOrder.RANDOM,
    val useM3Expressive: Boolean = true,
    val isLoading: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val showTrashReview: Boolean = false,
    val showSettings: Boolean = false,
    val previewItem: ScreenshotItem? = null,
    val toastMessage: String? = null,
    val updateState: UpdateUiState = UpdateUiState.Idle,
    val showUpdateDialog: Boolean = false,
) {
    val currentItem: ScreenshotItem? get() = items.getOrNull(currentIndex)
    val nextItem: ScreenshotItem? get() = items.getOrNull(currentIndex + 1)
    val trashSizeBytes: Long get() = trashQueue.sumOf { it.sizeBytes }
    val canUndo: Boolean get() = history.isNotEmpty()
    val isDone: Boolean get() = hasLoadedOnce && !isLoading && items.isNotEmpty() && currentIndex >= items.size
}

class SnapSwipeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ScreenshotRepository(application.contentResolver)
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        SnapSwipeUiState(
            folderSelection = readSavedFolder(),
            sortOrder = readSavedSortOrder(),
            useM3Expressive = prefs.getBoolean(KEY_M3_EXPRESSIVE, true),
        )
    )
    val uiState: StateFlow<SnapSwipeUiState> = _uiState.asStateFlow()

    private fun readSavedFolder(): FolderSelection {
        return when (val saved = prefs.getString(KEY_FOLDER, FOLDER_SCREENSHOTS)) {
            null, FOLDER_SCREENSHOTS -> FolderSelection.Screenshots
            FOLDER_ALL -> FolderSelection.AllPhotos
            else -> FolderSelection.Specific(saved)
        }
    }

    private fun readSavedSortOrder(): SortOrder {
        val saved = prefs.getString(KEY_SORT_ORDER, SortOrder.RANDOM.name)
        return SortOrder.entries.firstOrNull { it.name == saved } ?: SortOrder.RANDOM
    }

    fun loadScreenshots(resetSession: Boolean = false) {
        viewModelScope.launch {
            val current = _uiState.value
            _uiState.update { it.copy(isLoading = true) }
            val folders = runCatching { repository.loadFolders() }.getOrDefault(current.availableFolders)
            val loaded = runCatching {
                repository.loadItems(current.folderSelection, current.sortOrder)
            }.getOrDefault(emptyList())

            _uiState.update { state ->
                if (resetSession || !state.hasLoadedOnce) {
                    state.copy(
                        items = loaded,
                        availableFolders = folders,
                        currentIndex = 0,
                        trashQueue = emptyList(),
                        history = emptyList(),
                        isLoading = false,
                        hasLoadedOnce = true,
                    )
                } else {
                    val existingIds = loaded.map { it.id }.toSet()
                    val keptTrash = state.trashQueue.filter { it.id in existingIds }
                    val keptHistory = state.history.filter { it.item.id in existingIds }
                    val safeIndex = state.currentIndex.coerceIn(0, loaded.size)
                    state.copy(
                        items = loaded,
                        availableFolders = folders,
                        currentIndex = safeIndex,
                        trashQueue = keptTrash,
                        history = keptHistory,
                        isLoading = false,
                        hasLoadedOnce = true,
                    )
                }
            }
        }
    }

    fun swipeLeftTrash() {
        _uiState.update { state ->
            val item = state.currentItem ?: return@update state
            state.copy(
                currentIndex = state.currentIndex + 1,
                trashQueue = state.trashQueue + item,
                history = state.history + SwipeRecord(item, SwipeAction.TRASH),
            )
        }
    }

    fun swipeRightKeep() {
        _uiState.update { state ->
            val item = state.currentItem ?: return@update state
            state.copy(
                currentIndex = state.currentIndex + 1,
                history = state.history + SwipeRecord(item, SwipeAction.KEEP),
            )
        }
    }

    fun undoLastSwipe() {
        _uiState.update { state ->
            val last = state.history.lastOrNull() ?: return@update state
            val newHistory = state.history.dropLast(1)
            val newTrash = if (last.action == SwipeAction.TRASH) {
                state.trashQueue.filterNot { it.id == last.item.id }
            } else {
                state.trashQueue
            }
            val newIndex = (state.currentIndex - 1).coerceAtLeast(0)
            state.copy(
                currentIndex = newIndex,
                trashQueue = newTrash,
                history = newHistory,
            )
        }
    }

    fun restoreFromTrash(item: ScreenshotItem) {
        _uiState.update { state ->
            state.copy(
                trashQueue = state.trashQueue.filterNot { it.id == item.id },
                history = state.history.filterNot { it.item.id == item.id && it.action == SwipeAction.TRASH },
            )
        }
        showToast("Restored ${item.displayName}")
    }

    fun restoreAllFromTrash() {
        val count = _uiState.value.trashQueue.size
        if (count == 0) return
        _uiState.update { state ->
            state.copy(
                trashQueue = emptyList(),
                history = state.history.filterNot { it.action == SwipeAction.TRASH },
                showTrashReview = false,
            )
        }
        showToast("Restored $count items")
    }

    fun onTrashConfirmed(trashedItems: List<ScreenshotItem>) {
        val trashedIds = trashedItems.map { it.id }.toSet()
        val freedBytes = trashedItems.sumOf { it.sizeBytes }
        _uiState.update { state ->
            val removedBeforeCurrent = state.items
                .take(state.currentIndex)
                .count { it.id in trashedIds }
            val remainingItems = state.items.filterNot { it.id in trashedIds }
            val newIndex = (state.currentIndex - removedBeforeCurrent).coerceIn(0, remainingItems.size)
            state.copy(
                items = remainingItems,
                currentIndex = newIndex,
                trashQueue = state.trashQueue.filterNot { it.id in trashedIds },
                history = state.history.filterNot { it.item.id in trashedIds },
                showTrashReview = false,
            )
        }
        showToast("Moved ${trashedItems.size} to Trash · Freed ${formatBytes(freedBytes)}")
        // Refresh folder counts in background
        viewModelScope.launch {
            val updatedFolders = runCatching { repository.loadFolders() }.getOrNull() ?: return@launch
            _uiState.update { it.copy(availableFolders = updatedFolders) }
        }
    }

    fun setFolderSelection(selection: FolderSelection) {
        if (_uiState.value.folderSelection == selection) return
        val encoded = when (selection) {
            FolderSelection.Screenshots -> FOLDER_SCREENSHOTS
            FolderSelection.AllPhotos -> FOLDER_ALL
            is FolderSelection.Specific -> selection.bucketName
        }
        prefs.edit().putString(KEY_FOLDER, encoded).apply()
        _uiState.update { it.copy(folderSelection = selection) }
        loadScreenshots(resetSession = true)
    }

    fun setSortOrder(sortOrder: SortOrder) {
        if (_uiState.value.sortOrder == sortOrder) return
        prefs.edit().putString(KEY_SORT_ORDER, sortOrder.name).apply()
        _uiState.update { it.copy(sortOrder = sortOrder) }
        loadScreenshots(resetSession = true)
    }

    fun setRandomOrderEnabled(enabled: Boolean) {
        val nextSort = if (enabled) SortOrder.RANDOM else SortOrder.NEWEST
        setSortOrder(nextSort)
    }

    fun setUseM3Expressive(enabled: Boolean) {
        if (_uiState.value.useM3Expressive == enabled) return
        prefs.edit().putBoolean(KEY_M3_EXPRESSIVE, enabled).apply()
        _uiState.update { it.copy(useM3Expressive = enabled) }
    }

    fun restartSession() {
        _uiState.update { it.copy(showSettings = false) }
        loadScreenshots(resetSession = true)
    }

    fun setShowTrashReview(show: Boolean) {
        _uiState.update { it.copy(showTrashReview = show) }
    }

    fun setShowSettings(show: Boolean) {
        _uiState.update { it.copy(showSettings = show) }
        if (show) {
            viewModelScope.launch {
                val folders = runCatching { repository.loadFolders() }.getOrNull() ?: return@launch
                _uiState.update { it.copy(availableFolders = folders) }
            }
        }
    }

    fun setPreviewItem(item: ScreenshotItem?) {
        _uiState.update { it.copy(previewItem = item) }
    }

    fun setShowUpdateDialog(show: Boolean) {
        _uiState.update { it.copy(showUpdateDialog = show) }
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(toastMessage = message) }
            delay(2600L)
            _uiState.update { current ->
                if (current.toastMessage == message) current.copy(toastMessage = null) else current
            }
        }
    }

    fun checkForUpdatesIfDue(forceShowDialog: Boolean = false) {
        val ctx = getApplication<Application>()
        if (forceShowDialog || UpdateManager.shouldAutoCheckNow(ctx)) {
            checkForUpdates(manual = forceShowDialog)
        }
    }

    fun checkForUpdates(manual: Boolean) {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            _uiState.update { it.copy(updateState = UpdateUiState.Checking) }
            when (val result = UpdateManager.checkForUpdate(ctx)) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _uiState.update {
                        it.copy(
                            updateState = UpdateUiState.Available(result.release),
                            showUpdateDialog = true,
                        )
                    }
                }
                UpdateCheckResult.UpToDate -> {
                    _uiState.update { it.copy(updateState = UpdateUiState.UpToDate) }
                    if (manual) showToast("You're on the latest version")
                }
                is UpdateCheckResult.Error -> {
                    _uiState.update { it.copy(updateState = UpdateUiState.Error(result.message)) }
                    if (manual) showToast("Update check failed: ${result.message}")
                }
            }
        }
    }

    fun downloadAndInstallUpdate(release: ReleaseInfo) {
        val ctx = getApplication<Application>()
        if (release.apkDownloadUrl == null) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(browserIntent)
            return
        }

        if (!UpdateManager.canInstallPackages(ctx)) {
            UpdateManager.openInstallPermissionSettings(ctx)
            showToast("Allow SnapSwipe to install updates, then tap Update again")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(updateState = UpdateUiState.Downloading(release, 0f)) }
            runCatching {
                UpdateManager.downloadApk(ctx, release) { progress ->
                    _uiState.update { it.copy(updateState = UpdateUiState.Downloading(release, progress)) }
                }
            }.onSuccess { apkFile ->
                _uiState.update { it.copy(updateState = UpdateUiState.ReadyToInstall(release, apkFile)) }
                UpdateManager.launchApkInstaller(ctx, apkFile)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(updateState = UpdateUiState.Error(err.localizedMessage ?: "Download failed"))
                }
                showToast("Download failed: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun installDownloadedApk(apkFile: File) {
        val ctx = getApplication<Application>()
        if (!UpdateManager.canInstallPackages(ctx)) {
            UpdateManager.openInstallPermissionSettings(ctx)
            return
        }
        UpdateManager.launchApkInstaller(ctx, apkFile)
    }

    companion object {
        private const val PREFS_NAME = "snapswipe_prefs"
        private const val KEY_FOLDER = "folder_selection"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_M3_EXPRESSIVE = "use_m3_expressive"
        private const val FOLDER_SCREENSHOTS = "__SCREENSHOTS__"
        private const val FOLDER_ALL = "__ALL_PHOTOS__"
    }
}
