package com.ghostpixel.torchlightlauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.core.net.toUri
import androidx.room.withTransaction
import com.ghostpixel.torchlightlauncher.data.local.AppEntity
import com.ghostpixel.torchlightlauncher.data.local.AppLaunchEntity
import com.ghostpixel.torchlightlauncher.data.local.FavoriteEntity
import com.ghostpixel.torchlightlauncher.data.local.FolderEntity
import com.ghostpixel.torchlightlauncher.data.local.FolderMemberEntity
import com.ghostpixel.torchlightlauncher.data.local.LauncherDao
import com.ghostpixel.torchlightlauncher.data.local.LauncherDatabase
import com.ghostpixel.torchlightlauncher.data.local.LauncherSettingEntity
import com.ghostpixel.torchlightlauncher.data.local.WorkspaceItemEntity
import com.ghostpixel.torchlightlauncher.data.local.WorkspaceItemTypes
import com.ghostpixel.torchlightlauncher.data.local.WorkspacePageEntity
import com.ghostpixel.torchlightlauncher.data.model.AppShortcutInfo
import com.ghostpixel.torchlightlauncher.data.model.FolderMemberUi
import com.ghostpixel.torchlightlauncher.data.model.FolderUi
import com.ghostpixel.torchlightlauncher.data.model.LaunchableApp
import com.ghostpixel.torchlightlauncher.data.model.WorkspaceItemType
import com.ghostpixel.torchlightlauncher.data.model.WorkspaceItemUi
import com.ghostpixel.torchlightlauncher.data.model.WorkspacePageUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import kotlin.math.exp

private const val DOWNLOADS_FOLDER_SETTING = "downloads_folder"
private const val KNOWN_PACKAGES_SETTING = "known_packages"
private const val DEFAULT_DOWNLOADS_FOLDER = "Downloads"
private const val GRID_COLUMNS = 4
private const val GRID_ROWS = 5
private const val FREQUENT_HALF_LIFE_HOURS = 72.0
private const val APP_ENTITY_PRUNE_GRACE_MS = 7L * 24L * 60L * 60L * 1000L

class LauncherRepository(
    private val context: Context,
    private val database: LauncherDatabase,
    private val dao: LauncherDao = database.launcherDao(),
) {

    val favoriteOrderFlow: Flow<List<String>> = dao.observeFavoritePackages()
        .map { packages -> packages.distinct() }
        .distinctUntilChanged()

    val favoritesFlow: Flow<Set<String>> = dao.observeFavoritePackages()
        .map { it.toSet() }
        .distinctUntilChanged()

    val launchesFlow: Flow<Map<String, AppLaunchEntity>> = dao.observeLaunches()
        .map { entities -> entities.associateBy { it.packageName } }
        .distinctUntilChanged()

    val appEntitiesFlow: Flow<List<AppEntity>> = dao.observeApps()
        .distinctUntilChanged()

    val workspaceFlow: Flow<List<WorkspacePageUi>> = dao.observeWorkspacePages()
        .map { pages ->
            pages.map { entry ->
                WorkspacePageUi(
                    id = entry.page.id,
                    pageIndex = entry.page.pageIndex,
                    items = entry.items
                        .sortedWith(compareBy({ it.cellY }, { it.cellX }))
                        .map { item -> item.toUi() },
                )
            }
        }
        .distinctUntilChanged()

    val foldersFlow: Flow<List<FolderUi>> = dao.observeFolders()
        .map { folders ->
            folders.map { entry ->
                FolderUi(
                    id = entry.folder.id,
                    name = entry.folder.name,
                    members = entry.members.sortedBy { it.rank }.map { member ->
                        FolderMemberUi(
                            id = member.id,
                            label = member.label,
                            packageName = member.packageName,
                            shortcutId = member.shortcutId,
                        )
                    },
                )
            }
        }
        .distinctUntilChanged()

    val downloadsFolderFlow: Flow<String> = dao.observeSetting(DOWNLOADS_FOLDER_SETTING)
        .map { setting -> setting?.value ?: DEFAULT_DOWNLOADS_FOLDER }
        .distinctUntilChanged()


    suspend fun refreshInstalledApps(): List<LaunchableApp> = withContext(Dispatchers.IO) {
        val launchableApps = queryLaunchableApps()
        val personalApps = launchableApps.filterNot { it.isWorkProfile }
        val appEntitiesNow = dao.getAppsNow().associateBy { it.packageName }
        val now = System.currentTimeMillis()

        val synced = personalApps.map { app ->
            val old = appEntitiesNow[app.packageName]
            AppEntity(
                packageName = app.packageName,
                label = app.label,
                hidden = old?.hidden ?: false,
                lastSeenAt = now,
            )
        }

        if (synced.isNotEmpty()) {
            dao.upsertApps(synced)
            dao.deleteAppsNotInBefore(
                packageNames = synced.map { it.packageName },
                cutoffTime = now - APP_ENTITY_PRUNE_GRACE_MS,
            )
        }

        routeNewAppsToDownloads(personalApps.map { it.packageName }.toSet())
        ensureWorkspacePages()
        launchableApps
    }

    suspend fun ensureWorkspacePages(minPages: Int = 3) {
        database.withTransaction {
            val existing = dao.getWorkspacePagesNow().sortedBy { it.pageIndex }
            if (existing.isNotEmpty()) return@withTransaction
            repeat(minPages) { index ->
                dao.insertWorkspacePage(WorkspacePageEntity(pageIndex = index))
            }
        }
    }

    suspend fun toggleFavorite(packageName: String) {
        withContext(Dispatchers.IO) {
            if (dao.favoriteCount(packageName) > 0) {
                dao.removeFavorite(packageName)
            } else {
                dao.addFavorite(FavoriteEntity(packageName = packageName, addedAt = System.currentTimeMillis()))
            }
        }
    }

    suspend fun setFavorite(packageName: String, favorite: Boolean) {
        withContext(Dispatchers.IO) {
            if (favorite) {
                dao.addFavorite(FavoriteEntity(packageName = packageName, addedAt = System.currentTimeMillis()))
            } else {
                dao.removeFavorite(packageName)
            }
        }
    }

    suspend fun setHidden(packageName: String, hidden: Boolean) {
        withContext(Dispatchers.IO) {
            dao.setHidden(packageName, hidden)
        }
    }

    suspend fun trackLaunch(packageName: String) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val current = dao.getLaunch(packageName)
            val updated = if (current == null) {
                AppLaunchEntity(
                    packageName = packageName,
                    launchCount = 1,
                    score = 1.0,
                    lastLaunchedAt = now,
                    scoreUpdatedAt = now,
                )
            } else {
                val deltaHours = (now - current.scoreUpdatedAt).coerceAtLeast(0L).toDouble() / (1000.0 * 60.0 * 60.0)
                val decayFactor = exp(-deltaHours / FREQUENT_HALF_LIFE_HOURS)
                val decayedScore = current.score * decayFactor
                current.copy(
                    launchCount = current.launchCount + 1,
                    score = decayedScore + 1.0,
                    lastLaunchedAt = now,
                    scoreUpdatedAt = now,
                )
            }
            dao.upsertLaunch(updated)
        }
    }

    suspend fun launchApp(app: LaunchableApp): Boolean = withContext(Dispatchers.IO) {
        val launcherApps = context.getSystemService(LauncherApps::class.java)

        return@withContext runCatching {
            if (launcherApps != null) {
                launcherApps.startMainActivity(app.componentName, app.userHandle, null, null)
            } else {
                context.startActivity(Intent(app.launchIntent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            true
        }.getOrElse {
            runCatching {
                context.startActivity(Intent(app.launchIntent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                true
            }.getOrDefault(false)
        }
    }

    suspend fun getAppShortcuts(packageName: String): List<AppShortcutInfo> = withContext(Dispatchers.IO) {
        val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return@withContext emptyList()
        if (!launcherApps.hasShortcutHostPermission()) return@withContext emptyList()

        return@withContext runCatching {
            val query = LauncherApps.ShortcutQuery()
                .setPackage(packageName)
                .setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
                )

            val shortcuts = launcherApps.getShortcuts(query, Process.myUserHandle()).orEmpty()
            shortcuts.map {
                AppShortcutInfo(
                    id = it.id,
                    shortLabel = it.shortLabel?.toString().orEmpty().ifBlank { it.id },
                    longLabel = it.longLabel?.toString(),
                )
            }
        }.getOrElse { emptyList() }
    }

    suspend fun launchShortcut(packageName: String, shortcutId: String): Boolean = withContext(Dispatchers.IO) {
        val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return@withContext false
        if (!launcherApps.hasShortcutHostPermission()) return@withContext false

        return@withContext runCatching {
            launcherApps.startShortcut(packageName, shortcutId, null, null, Process.myUserHandle())
            true
        }.getOrDefault(false)
    }

    suspend fun pinShortcut(packageName: String, shortcutId: String): Boolean = withContext(Dispatchers.IO) {
        val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return@withContext false
        if (!launcherApps.hasShortcutHostPermission()) return@withContext false

        return@withContext runCatching {
            launcherApps.pinShortcuts(packageName, listOf(shortcutId), Process.myUserHandle())
            true
        }.getOrDefault(false)
    }

    suspend fun addAppToWorkspace(packageName: String, label: String) {
        database.withTransaction {
            val pages = ensurePagesAndReturn()
            val (pageId, cellX, cellY) = findFirstFreeCell(pages)
            dao.insertWorkspaceItem(
                WorkspaceItemEntity(
                    pageId = pageId,
                    cellX = cellX,
                    cellY = cellY,
                    itemType = WorkspaceItemTypes.APP,
                    label = label,
                    packageName = packageName,
                )
            )
        }
    }

    suspend fun addShortcutToWorkspace(packageName: String, shortcutId: String, label: String) {
        database.withTransaction {
            val pages = ensurePagesAndReturn()
            val (pageId, cellX, cellY) = findFirstFreeCell(pages)
            dao.insertWorkspaceItem(
                WorkspaceItemEntity(
                    pageId = pageId,
                    cellX = cellX,
                    cellY = cellY,
                    itemType = WorkspaceItemTypes.SHORTCUT,
                    label = label,
                    packageName = packageName,
                    shortcutId = shortcutId,
                )
            )
        }
    }

    suspend fun moveWorkspaceItem(itemId: Long, targetPageId: Long, targetX: Int, targetY: Int) {
        database.withTransaction {
            val dragged = dao.getWorkspaceItemById(itemId) ?: return@withTransaction
            val clampedX = targetX.coerceIn(0, GRID_COLUMNS - 1)
            val clampedY = targetY.coerceIn(0, GRID_ROWS - 1)

            if (dragged.pageId == targetPageId && dragged.cellX == clampedX && dragged.cellY == clampedY) {
                return@withTransaction
            }

            val occupied = dao.getWorkspaceItemAt(targetPageId, clampedX, clampedY)
            if (occupied == null) {
                dao.updateWorkspaceItem(dragged.copy(pageId = targetPageId, cellX = clampedX, cellY = clampedY))
                return@withTransaction
            }

            val draggedCanFolder = canBeFolderMember(dragged)
            val occupiedCanFolder = canBeFolderMember(occupied)

            if (occupied.itemType == WorkspaceItemTypes.FOLDER && draggedCanFolder && occupied.folderId != null) {
                val existing = dao.getFolderMembers(occupied.folderId)
                val rank = (existing.maxOfOrNull { it.rank } ?: -1) + 1
                dao.insertFolderMembers(listOf(toFolderMember(dragged, occupied.folderId, rank)))
                dao.deleteWorkspaceItemById(dragged.id)
                return@withTransaction
            }

            if (draggedCanFolder && occupiedCanFolder) {
                val folderId = dao.insertFolder(FolderEntity(name = "Folder"))
                dao.insertFolderMembers(
                    listOf(
                        toFolderMember(occupied, folderId, 0),
                        toFolderMember(dragged, folderId, 1),
                    )
                )
                dao.deleteWorkspaceItemById(occupied.id)
                dao.deleteWorkspaceItemById(dragged.id)
                dao.insertWorkspaceItem(
                    WorkspaceItemEntity(
                        pageId = targetPageId,
                        cellX = clampedX,
                        cellY = clampedY,
                        itemType = WorkspaceItemTypes.FOLDER,
                        label = "Folder",
                        folderId = folderId,
                    )
                )
                return@withTransaction
            }

            dao.updateWorkspaceItem(
                occupied.copy(
                    pageId = dragged.pageId,
                    cellX = dragged.cellX,
                    cellY = dragged.cellY,
                )
            )
            dao.updateWorkspaceItem(
                dragged.copy(
                    pageId = targetPageId,
                    cellX = clampedX,
                    cellY = clampedY,
                )
            )
        }
    }

    suspend fun renameFolder(folderId: Long, newName: String) {
        database.withTransaction {
            val folder = dao.getFoldersNow().firstOrNull { it.id == folderId } ?: return@withTransaction
            val trimmed = newName.trim()
            if (trimmed.isBlank()) return@withTransaction
            dao.updateFolder(folder.copy(name = trimmed))
            dao.updateWorkspaceFolderLabel(folderId = folderId, label = trimmed)
        }
    }

    suspend fun removeFolder(folderId: Long) {
        database.withTransaction {
            dao.getWorkspaceFolderItem(folderId)?.let { dao.deleteWorkspaceItem(it) }
            dao.deleteFolder(folderId)
        }
    }

    suspend fun createFolder(name: String) {
        database.withTransaction {
            val trimmed = name.trim()
            if (trimmed.isBlank()) return@withTransaction
            if (dao.getFolderByName(trimmed) != null) return@withTransaction
            dao.insertFolder(FolderEntity(name = trimmed))
        }
    }

    suspend fun addAppToFolder(folderId: Long, packageName: String, label: String) {
        database.withTransaction {
            val members = dao.getFolderMembers(folderId)
            dao.insertFolderMembers(
                listOf(
                    FolderMemberEntity(
                        folderId = folderId,
                        rank = (members.maxOfOrNull { it.rank } ?: -1) + 1,
                        label = label,
                        packageName = packageName,
                    )
                )
            )
        }
    }

    suspend fun moveFolderMemberToWorkspace(memberId: Long, preferredPageId: Long? = null) {
        database.withTransaction {
            val member = dao.getFolderMember(memberId) ?: return@withTransaction
            val pages = ensurePagesAndReturn()
            val (pageId, cellX, cellY) = if (preferredPageId != null) {
                val maybe = findFirstFreeCellInPage(preferredPageId)
                if (maybe != null) {
                    Triple(preferredPageId, maybe.first, maybe.second)
                } else {
                    findFirstFreeCell(pages)
                }
            } else {
                findFirstFreeCell(pages)
            }

            val itemType = if (member.shortcutId != null) WorkspaceItemTypes.SHORTCUT else WorkspaceItemTypes.APP
            dao.insertWorkspaceItem(
                WorkspaceItemEntity(
                    pageId = pageId,
                    cellX = cellX,
                    cellY = cellY,
                    itemType = itemType,
                    label = member.label,
                    packageName = member.packageName,
                    shortcutId = member.shortcutId,
                )
            )
            dao.deleteFolderMember(member.id)
        }
    }

    suspend fun setDownloadsFolder(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return

        database.withTransaction {
            if (dao.getFolderByName(trimmed) == null) {
                dao.insertFolder(FolderEntity(name = trimmed))
            }
            dao.upsertSetting(LauncherSettingEntity(DOWNLOADS_FOLDER_SETTING, trimmed))
        }
    }

    suspend fun getDownloadsFolderNow(): String {
        return dao.getSetting(DOWNLOADS_FOLDER_SETTING)?.value ?: DEFAULT_DOWNLOADS_FOLDER
    }

    fun appInfoIntent(packageName: String): Intent {
        return Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:$packageName".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun uninstallIntent(packageName: String): Intent {
        return Intent(Intent.ACTION_DELETE).apply {
            data = "package:$packageName".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private suspend fun routeNewAppsToDownloads(currentPackages: Set<String>) {
        if (currentPackages.isEmpty()) return

        val known = readKnownPackages()
        if (known.isEmpty()) {
            writeKnownPackages(currentPackages)
            return
        }

        val newlyInstalled = currentPackages - known
        if (newlyInstalled.isEmpty()) {
            writeKnownPackages(currentPackages)
            return
        }

        database.withTransaction {
            val downloadsName = dao.getSetting(DOWNLOADS_FOLDER_SETTING)?.value ?: DEFAULT_DOWNLOADS_FOLDER
            val folder = dao.getFolderByName(downloadsName) ?: FolderEntity(name = downloadsName).let { created ->
                val id = dao.insertFolder(created)
                created.copy(id = id)
            }

            val existingMembersList = dao.getFolderMembers(folder.id)
            val existingMembers = existingMembersList.mapNotNull { it.packageName }.toSet()
            val nextRank = (existingMembersList.maxOfOrNull { it.rank } ?: -1) + 1
            val insert = newlyInstalled
                .filterNot { existingMembers.contains(it) }
                .mapIndexed { index, pkg ->
                    FolderMemberEntity(
                        folderId = folder.id,
                        rank = nextRank + index,
                        label = dao.getAppsNow().firstOrNull { it.packageName == pkg }?.label ?: pkg,
                        packageName = pkg,
                    )
                }
            if (insert.isNotEmpty()) {
                dao.insertFolderMembers(insert)
            }
        }

        writeKnownPackages(currentPackages)
    }

    private suspend fun readKnownPackages(): Set<String> {
        val raw = dao.getSetting(KNOWN_PACKAGES_SETTING)?.value ?: return emptySet()
        return runCatching {
            val array = JSONArray(raw)
            buildSet {
                for (i in 0 until array.length()) {
                    add(array.optString(i))
                }
            }
        }.getOrDefault(emptySet())
    }

    private suspend fun writeKnownPackages(values: Set<String>) {
        val array = JSONArray()
        values.sorted().forEach { array.put(it) }
        dao.upsertSetting(LauncherSettingEntity(KNOWN_PACKAGES_SETTING, array.toString()))
    }

    private suspend fun queryLaunchableApps(): List<LaunchableApp> {
        val pm = context.packageManager
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        val userManager = context.getSystemService(UserManager::class.java)
        val currentUser = Process.myUserHandle()

        if (launcherApps != null) {
            val appsFromProfiles = runCatching {
                launcherApps.profiles
                    .ifEmpty { listOf(currentUser) }
                    .flatMap { profile ->
                        launcherApps.getActivityList(null, profile).orEmpty().mapNotNull { info ->
                            buildLaunchableApp(
                                info = info,
                                userHandle = profile,
                                userManager = userManager,
                                isWorkProfile = profile != currentUser,
                            )
                        }
                    }
            }.getOrDefault(emptyList())

            if (appsFromProfiles.isNotEmpty()) {
                return appsFromProfiles
                    .distinctBy { it.stableId }
                    .sortedWith(
                        compareBy<LaunchableApp>({ it.isWorkProfile }, { it.label.lowercase() }, { it.packageName.lowercase() }),
                    )
            }
        }

        val baseIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolves = pm.queryIntentActivities(baseIntent, PackageManager.MATCH_ALL)

        return resolves
            .asSequence()
            .mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                if (activityInfo.packageName == context.packageName) return@mapNotNull null

                val component = ComponentName(activityInfo.packageName, activityInfo.name)
                val launchIntent = Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(component)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

                LaunchableApp(
                    stableId = buildStableId(component = component, userHandle = currentUser, userManager = userManager),
                    packageName = activityInfo.packageName,
                    label = info.loadLabel(pm).toString().ifBlank { activityInfo.packageName },
                    componentName = component,
                    userHandle = currentUser,
                    isWorkProfile = false,
                    launchIntent = launchIntent,
                    icon = info.loadIcon(pm),
                    hidden = false,
                )
            }
            .distinctBy { it.stableId }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun buildLaunchableApp(
        info: LauncherActivityInfo,
        userHandle: UserHandle,
        userManager: UserManager?,
        isWorkProfile: Boolean,
    ): LaunchableApp? {
        val component = info.componentName ?: return null
        if (component.packageName == context.packageName) return null

        val launchIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val label = info.label.toString().ifBlank { component.packageName }
        val icon = runCatching { info.getBadgedIcon(0) }
            .getOrElse { runCatching { info.getIcon(0) }.getOrElse { info.applicationInfo.loadIcon(context.packageManager) } }

        return LaunchableApp(
            stableId = buildStableId(component = component, userHandle = userHandle, userManager = userManager),
            packageName = component.packageName,
            label = label,
            componentName = component,
            userHandle = userHandle,
            isWorkProfile = isWorkProfile,
            launchIntent = launchIntent,
            icon = icon,
            hidden = false,
        )
    }

    private fun buildStableId(
        component: ComponentName,
        userHandle: UserHandle,
        userManager: UserManager?,
    ): String {
        val userSerial = userManager
            ?.getSerialNumberForUser(userHandle)
            ?.takeIf { it >= 0L }
            ?: userHandle.hashCode().toLong()
        return "${component.flattenToShortString()}@$userSerial"
    }

    private suspend fun ensurePagesAndReturn(): List<WorkspacePageEntity> {
        val existing = dao.getWorkspacePagesNow().sortedBy { it.pageIndex }
        if (existing.isNotEmpty()) return existing

        val created = buildList {
            repeat(3) { index ->
                val id = dao.insertWorkspacePage(WorkspacePageEntity(pageIndex = index))
                add(WorkspacePageEntity(id = id, pageIndex = index))
            }
        }
        return created
    }

    private suspend fun findFirstFreeCell(pages: List<WorkspacePageEntity>): Triple<Long, Int, Int> {
        pages.sortedBy { it.pageIndex }.forEach { page ->
            val maybe = findFirstFreeCellInPage(page.id)
            if (maybe != null) {
                return Triple(page.id, maybe.first, maybe.second)
            }
        }

        val nextIndex = (pages.maxOfOrNull { it.pageIndex } ?: -1) + 1
        val pageId = dao.insertWorkspacePage(WorkspacePageEntity(pageIndex = nextIndex))
        return Triple(pageId, 0, 0)
    }

    private suspend fun findFirstFreeCellInPage(pageId: Long): Pair<Int, Int>? {
        val occupied = dao.getWorkspaceItemsForPage(pageId).associateBy { Pair(it.cellX, it.cellY) }
        for (y in 0 until GRID_ROWS) {
            for (x in 0 until GRID_COLUMNS) {
                if (!occupied.containsKey(Pair(x, y))) {
                    return Pair(x, y)
                }
            }
        }
        return null
    }

    private fun canBeFolderMember(item: WorkspaceItemEntity): Boolean {
        return item.itemType == WorkspaceItemTypes.APP || item.itemType == WorkspaceItemTypes.SHORTCUT
    }

    private fun toFolderMember(item: WorkspaceItemEntity, folderId: Long, rank: Int): FolderMemberEntity {
        return FolderMemberEntity(
            folderId = folderId,
            rank = rank,
            label = item.label,
            packageName = item.packageName,
            activityName = item.activityName,
            shortcutId = item.shortcutId,
        )
    }

    private fun WorkspaceItemEntity.toUi(): WorkspaceItemUi {
        val type = when (itemType) {
            WorkspaceItemTypes.FOLDER -> WorkspaceItemType.FOLDER
            WorkspaceItemTypes.SHORTCUT -> WorkspaceItemType.SHORTCUT
            else -> WorkspaceItemType.APP
        }
        return WorkspaceItemUi(
            id = id,
            pageId = pageId,
            cellX = cellX,
            cellY = cellY,
            itemType = type,
            label = label,
            packageName = packageName,
            shortcutId = shortcutId,
            folderId = folderId,
        )
    }
}
