package com.ghostpixel.torchlightlauncher.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LauncherDao {

    @Query("SELECT * FROM apps ORDER BY label COLLATE NOCASE ASC")
    fun observeApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps")
    suspend fun getAppsNow(): List<AppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApps(apps: List<AppEntity>)

    @Query("DELETE FROM apps WHERE packageName NOT IN (:packageNames) AND lastSeenAt < :cutoffTime")
    suspend fun deleteAppsNotInBefore(packageNames: List<String>, cutoffTime: Long)

    @Query("DELETE FROM apps")
    suspend fun clearApps()

    @Query("UPDATE apps SET hidden = :hidden WHERE packageName = :packageName")
    suspend fun setHidden(packageName: String, hidden: Boolean)

    @Query("SELECT packageName FROM favorites ORDER BY addedAt ASC")
    fun observeFavoritePackages(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteEntity)

    @Query("SELECT COUNT(*) FROM favorites WHERE packageName = :packageName")
    suspend fun favoriteCount(packageName: String): Int

    @Query("SELECT COUNT(*) FROM favorites")
    suspend fun favoriteTotalCount(): Int

    @Query("SELECT packageName FROM favorites ORDER BY addedAt ASC LIMIT 1")
    suspend fun oldestFavoritePackage(): String?

    @Query("DELETE FROM favorites WHERE packageName = :packageName")
    suspend fun removeFavorite(packageName: String)

    @Query("SELECT * FROM app_launches")
    fun observeLaunches(): Flow<List<AppLaunchEntity>>

    @Query("SELECT * FROM app_launches WHERE packageName = :packageName")
    suspend fun getLaunch(packageName: String): AppLaunchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLaunch(entity: AppLaunchEntity)

    @Transaction
    @Query("SELECT * FROM workspace_pages ORDER BY pageIndex ASC")
    fun observeWorkspacePages(): Flow<List<WorkspacePageWithItems>>

    @Query("SELECT * FROM workspace_pages ORDER BY pageIndex ASC")
    suspend fun getWorkspacePagesNow(): List<WorkspacePageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkspacePage(entity: WorkspacePageEntity): Long

    @Update
    suspend fun updateWorkspacePage(entity: WorkspacePageEntity)

    @Query("DELETE FROM workspace_pages WHERE id = :pageId")
    suspend fun deleteWorkspacePage(pageId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkspaceItem(entity: WorkspaceItemEntity): Long

    @Update
    suspend fun updateWorkspaceItem(entity: WorkspaceItemEntity)

    @Delete
    suspend fun deleteWorkspaceItem(entity: WorkspaceItemEntity)

    @Query("DELETE FROM workspace_items WHERE id = :itemId")
    suspend fun deleteWorkspaceItemById(itemId: Long)

    @Query("SELECT * FROM workspace_items WHERE id = :itemId")
    suspend fun getWorkspaceItemById(itemId: Long): WorkspaceItemEntity?

    @Query("SELECT * FROM workspace_items WHERE pageId = :pageId ORDER BY cellY ASC, cellX ASC")
    suspend fun getWorkspaceItemsForPage(pageId: Long): List<WorkspaceItemEntity>

    @Query("SELECT * FROM workspace_items WHERE pageId = :pageId AND cellX = :cellX AND cellY = :cellY LIMIT 1")
    suspend fun getWorkspaceItemAt(pageId: Long, cellX: Int, cellY: Int): WorkspaceItemEntity?

    @Query("SELECT * FROM workspace_items WHERE folderId = :folderId AND itemType = :itemType LIMIT 1")
    suspend fun getWorkspaceFolderItem(folderId: Long, itemType: String = WorkspaceItemTypes.FOLDER): WorkspaceItemEntity?

    @Query("UPDATE workspace_items SET label = :label WHERE folderId = :folderId AND itemType = :itemType")
    suspend fun updateWorkspaceFolderLabel(
        folderId: Long,
        label: String,
        itemType: String = WorkspaceItemTypes.FOLDER,
    )

    @Transaction
    @Query("SELECT * FROM folders ORDER BY name COLLATE NOCASE ASC")
    fun observeFolders(): Flow<List<FolderWithMembers>>

    @Query("SELECT * FROM folders ORDER BY name COLLATE NOCASE ASC")
    suspend fun getFoldersNow(): List<FolderEntity>

    @Query("SELECT * FROM folders WHERE name = :name LIMIT 1")
    suspend fun getFolderByName(name: String): FolderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(entity: FolderEntity): Long

    @Update
    suspend fun updateFolder(entity: FolderEntity)

    @Query("DELETE FROM folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolderMembers(members: List<FolderMemberEntity>)

    @Query("DELETE FROM folder_members WHERE folderId = :folderId")
    suspend fun clearFolderMembers(folderId: Long)

    @Query("DELETE FROM folder_members WHERE id = :memberId")
    suspend fun deleteFolderMember(memberId: Long)

    @Query("SELECT * FROM folder_members WHERE id = :memberId LIMIT 1")
    suspend fun getFolderMember(memberId: Long): FolderMemberEntity?

    @Query("SELECT * FROM folder_members WHERE folderId = :folderId ORDER BY rank ASC")
    suspend fun getFolderMembers(folderId: Long): List<FolderMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetting(setting: LauncherSettingEntity)

    @Query("SELECT * FROM launcher_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): LauncherSettingEntity?

    @Query("SELECT * FROM launcher_settings WHERE `key` = :key LIMIT 1")
    fun observeSetting(key: String): Flow<LauncherSettingEntity?>

}
