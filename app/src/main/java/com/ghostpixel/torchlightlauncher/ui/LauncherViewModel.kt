package com.ghostpixel.torchlightlauncher.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ghostpixel.torchlightlauncher.data.LauncherRepository
import com.ghostpixel.torchlightlauncher.data.local.AppEntity
import com.ghostpixel.torchlightlauncher.data.local.AppLaunchEntity
import com.ghostpixel.torchlightlauncher.data.local.LauncherDatabase
import com.ghostpixel.torchlightlauncher.data.model.AppShortcutInfo
import com.ghostpixel.torchlightlauncher.data.model.FolderUi
import com.ghostpixel.torchlightlauncher.data.model.LaunchableApp
import com.ghostpixel.torchlightlauncher.data.model.TrayCategory
import com.ghostpixel.torchlightlauncher.data.model.WorkspaceItemUi
import com.ghostpixel.torchlightlauncher.data.model.WorkspaceItemType
import com.ghostpixel.torchlightlauncher.data.model.WorkspacePageUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.exp

private const val FREQUENT_HALF_LIFE_HOURS = 72.0

/**
 * Frequent score uses exponential decay so recent launches weigh more than old ones.
 * score(now) = storedScore * exp(-elapsedHours / HALF_LIFE)
 */
private fun decayedScore(stat: AppLaunchEntity?, nowMillis: Long): Double {
    if (stat == null) return 0.0
    val elapsedHours = (nowMillis - stat.scoreUpdatedAt).coerceAtLeast(0L).toDouble() / (1000.0 * 60.0 * 60.0)
    return stat.score * exp(-elapsedHours / FREQUENT_HALF_LIFE_HOURS)
}

data class LauncherUiState(
    val allApps: List<LaunchableApp> = emptyList(),
    val workApps: List<LaunchableApp> = emptyList(),
    val hiddenApps: List<LaunchableApp> = emptyList(),
    val filteredApps: List<LaunchableApp> = emptyList(),
    val contactSearchEnabled: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val favoriteOrder: List<String> = emptyList(),
    val launches: Map<String, AppLaunchEntity> = emptyMap(),
    val workspacePages: List<WorkspacePageUi> = emptyList(),
    val folders: List<FolderUi> = emptyList(),
    val downloadsFolder: String = "Downloads",
    val category: TrayCategory = TrayCategory.ALL,
    val query: String = "",
    val showHidden: Boolean = false,
    val activeFolderId: Long? = null,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LauncherRepository(
        context = application,
        database = LauncherDatabase.getInstance(application),
    )

    private val installedApps = MutableStateFlow<List<LaunchableApp>>(emptyList())
    private val category = MutableStateFlow(TrayCategory.ALL)
    private val query = MutableStateFlow("")
    private val showHidden = MutableStateFlow(false)
    private val activeFolderId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<LauncherUiState> = combine(
        installedApps,
        repository.appEntitiesFlow,
        repository.favoriteOrderFlow,
        repository.favoritesFlow,
        repository.launchesFlow,
        repository.workspaceFlow,
        repository.foldersFlow,
        repository.downloadsFolderFlow,
        category,
        query,
        showHidden,
        activeFolderId,
    ) { values ->
        val rawApps = values[0] as List<LaunchableApp>
        val appEntities = values[1] as List<AppEntity>
        val favoriteOrder = values[2] as List<String>
        val favorites = values[3] as Set<String>
        val launches = values[4] as Map<String, AppLaunchEntity>
        val workspacePages = values[5] as List<WorkspacePageUi>
        val folders = values[6] as List<FolderUi>
        val downloadsFolder = values[7] as String
        val category = values[8] as TrayCategory
        val query = values[9] as String
        val showHidden = values[10] as Boolean
        val activeFolderId = values[11] as Long?

        val appEntityByPackage = appEntities.associateBy { it.packageName }
        val mergedApps = rawApps.map { app ->
            val db = appEntityByPackage[app.packageName]
            app.copy(
                label = db?.label ?: app.label,
                hidden = if (app.isWorkProfile) false else (db?.hidden ?: false),
            )
        }

        val personalApps = mergedApps.filterNot { it.isWorkProfile }
        val workApps = mergedApps.filter { it.isWorkProfile }
        val visiblePersonalApps = if (showHidden) personalApps else personalApps.filterNot { it.hidden }
        val now = System.currentTimeMillis()

        val frequent = visiblePersonalApps
            .map { app -> app to decayedScore(launches[app.packageName], now) }
            .filter { (_, score) -> score > 0.0 }
            .sortedByDescending { it.second }
            .map { it.first }

        val baseByCategory = when (category) {
            TrayCategory.ALL -> visiblePersonalApps
            TrayCategory.FAVORITES -> visiblePersonalApps.filter { favorites.contains(it.packageName) }
            TrayCategory.RECENT -> frequent
            TrayCategory.WORK -> workApps
        }

        val folderFiltered = if (activeFolderId == null) {
            baseByCategory
        } else {
            val folderPackages = folders.firstOrNull { it.id == activeFolderId }?.members?.mapNotNull { it.packageName }?.toSet().orEmpty()
            baseByCategory.filter { folderPackages.contains(it.packageName) }
        }

        val normalizedQuery = query.trim().lowercase()
        val searched = if (normalizedQuery.isBlank()) {
            folderFiltered
        } else {
            folderFiltered.filter { isSearchableLauncherApp(hidden = it.hidden) }.filter {
                it.label.lowercase().contains(normalizedQuery) || it.packageName.lowercase().contains(normalizedQuery)
            }
        }

        LauncherUiState(
            allApps = visiblePersonalApps,
            workApps = workApps,
            hiddenApps = personalApps.filter { it.hidden },
            filteredApps = searched,
            favorites = favorites,
            favoriteOrder = favoriteOrder,
            launches = launches,
            workspacePages = workspacePages.sortedBy { it.pageIndex },
            folders = folders,
            downloadsFolder = downloadsFolder,
            category = category,
            query = query,
            showHidden = showHidden,
            activeFolderId = activeFolderId,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LauncherUiState())

    init {
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = repository.refreshInstalledApps()
            installedApps.value = apps
        }
    }

    fun setCategory(newCategory: TrayCategory) {
        category.value = newCategory
    }

    fun setQuery(text: String) {
        query.value = text
    }

    fun appendQuery(text: String) {
        query.update { it + text }
    }

    fun backspaceQuery() {
        query.update { if (it.isNotEmpty()) it.dropLast(1) else it }
    }

    fun clearQuery() {
        query.value = ""
    }

    fun toggleShowHidden() {
        showHidden.update { !it }
    }

    fun setActiveFolder(folderId: Long?) {
        activeFolderId.value = folderId
    }

    fun launchApp(app: LaunchableApp, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val launched = repository.launchApp(app)
            if (launched && !app.isWorkProfile) {
                repository.trackLaunch(app.packageName)
            }
            onResult(launched)
        }
    }

    fun launchShortcut(packageName: String, shortcutId: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val launched = repository.launchShortcut(packageName, shortcutId)
            if (launched) {
                repository.trackLaunch(packageName)
            }
            onResult(launched)
        }
    }

    fun setFavorite(packageName: String, favorite: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(packageName, favorite)
        }
    }

    fun toggleHidden(packageName: String, hidden: Boolean) {
        viewModelScope.launch {
            repository.setHidden(packageName, hidden)
        }
    }

    fun addAppToHome(app: LaunchableApp) {
        viewModelScope.launch {
            repository.addAppToWorkspace(app.packageName, app.label)
        }
    }

    fun pinShortcutToHome(packageName: String, shortcutId: String, label: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val pinned = repository.pinShortcut(packageName, shortcutId)
            if (pinned) {
                repository.addShortcutToWorkspace(packageName, shortcutId, label)
            }
            onResult(pinned)
        }
    }

    fun moveWorkspaceItem(itemId: Long, pageId: Long, cellX: Int, cellY: Int) {
        viewModelScope.launch {
            repository.moveWorkspaceItem(itemId, pageId, cellX, cellY)
        }
    }

    fun moveFolderMemberOut(memberId: Long, preferredPageId: Long?) {
        viewModelScope.launch {
            repository.moveFolderMemberToWorkspace(memberId, preferredPageId)
        }
    }

    fun renameFolder(folderId: Long, name: String) {
        viewModelScope.launch {
            repository.renameFolder(folderId, name)
        }
    }

    fun createFolder(name: String) {
        viewModelScope.launch {
            repository.createFolder(name)
        }
    }

    fun deleteFolder(folderId: Long) {
        viewModelScope.launch {
            repository.removeFolder(folderId)
        }
    }

    fun setDownloadsFolder(name: String) {
        viewModelScope.launch {
            repository.setDownloadsFolder(name)
        }
    }

    suspend fun shortcutsForPackage(packageName: String): List<AppShortcutInfo> {
        return repository.getAppShortcuts(packageName)
    }

    fun appInfoIntent(packageName: String): Intent = repository.appInfoIntent(packageName)

    fun uninstallIntent(packageName: String): Intent = repository.uninstallIntent(packageName)

    fun resolveAppForWorkspaceItem(item: WorkspaceItemUi): LaunchableApp? {
        return uiState.value.allApps.firstOrNull { it.packageName == item.packageName }
    }

}
