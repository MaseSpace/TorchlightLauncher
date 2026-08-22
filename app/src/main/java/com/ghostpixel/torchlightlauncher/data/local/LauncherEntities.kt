package com.ghostpixel.torchlightlauncher.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val hidden: Boolean = false,
    val lastSeenAt: Long,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val packageName: String,
    val addedAt: Long,
)

@Entity(tableName = "app_launches")
data class AppLaunchEntity(
    @PrimaryKey val packageName: String,
    val launchCount: Int,
    val score: Double,
    val lastLaunchedAt: Long,
    val scoreUpdatedAt: Long,
)

@Entity(
    tableName = "workspace_pages",
    indices = [Index(value = ["pageIndex"], unique = true)],
)
data class WorkspacePageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pageIndex: Int,
)

@Entity(
    tableName = "folders",
)
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)

@Entity(
    tableName = "workspace_items",
    foreignKeys = [
        ForeignKey(
            entity = WorkspacePageEntity::class,
            parentColumns = ["id"],
            childColumns = ["pageId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["pageId"]),
        Index(value = ["folderId"]),
        Index(value = ["pageId", "cellX", "cellY"], unique = true),
    ],
)
data class WorkspaceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pageId: Long,
    val cellX: Int,
    val cellY: Int,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val itemType: String,
    val label: String,
    val packageName: String? = null,
    val activityName: String? = null,
    val shortcutId: String? = null,
    val folderId: Long? = null,
)

@Entity(
    tableName = "folder_members",
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["folderId"]), Index(value = ["folderId", "rank"])],
)
data class FolderMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folderId: Long,
    val rank: Int,
    val label: String,
    val packageName: String? = null,
    val activityName: String? = null,
    val shortcutId: String? = null,
)

@Entity(tableName = "launcher_settings")
data class LauncherSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)


data class WorkspacePageWithItems(
    @Embedded val page: WorkspacePageEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "pageId",
    )
    val items: List<WorkspaceItemEntity>,
)

data class FolderWithMembers(
    @Embedded val folder: FolderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "folderId",
    )
    val members: List<FolderMemberEntity>,
)

object WorkspaceItemTypes {
    const val APP = "APP"
    const val FOLDER = "FOLDER"
    const val SHORTCUT = "SHORTCUT"
}
