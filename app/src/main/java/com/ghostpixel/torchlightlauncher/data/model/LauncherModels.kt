package com.ghostpixel.torchlightlauncher.data.model

import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.UserHandle

enum class TraySnap(val fraction: Float) {
    HIDDEN(0f),
    ONE_ROW(0.1f),
    TWO_ROWS(0.24f),
    FULL(1f),
}

enum class TrayCategory {
    FAVORITES,
    ALL,
    RECENT,
    WORK,
}

enum class WorkspaceItemType {
    APP,
    FOLDER,
    SHORTCUT,
}

data class LaunchableApp(
    val stableId: String,
    val packageName: String,
    val label: String,
    val componentName: ComponentName,
    val userHandle: UserHandle,
    val isWorkProfile: Boolean,
    val launchIntent: Intent,
    val icon: Drawable,
    val hidden: Boolean,
)

data class AppShortcutInfo(
    val id: String,
    val shortLabel: String,
    val longLabel: String?,
)

data class WorkspaceItemUi(
    val id: Long,
    val pageId: Long,
    val cellX: Int,
    val cellY: Int,
    val itemType: WorkspaceItemType,
    val label: String,
    val packageName: String?,
    val shortcutId: String?,
    val folderId: Long?,
)

data class WorkspacePageUi(
    val id: Long,
    val pageIndex: Int,
    val items: List<WorkspaceItemUi>,
)

data class FolderMemberUi(
    val id: Long,
    val label: String,
    val packageName: String?,
    val shortcutId: String?,
)

data class FolderUi(
    val id: Long,
    val name: String,
    val members: List<FolderMemberUi>,
)

