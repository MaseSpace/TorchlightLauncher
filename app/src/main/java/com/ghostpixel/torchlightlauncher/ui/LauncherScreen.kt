@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)

package com.ghostpixel.torchlightlauncher.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.app.role.RoleManager
import android.media.AudioManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.UserHandle
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.provider.OpenableColumns
import android.provider.Telephony
import android.app.NotificationManager
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Typeface as AndroidTypeface
import android.text.format.DateFormat
import android.util.LruCache
import android.util.Xml
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghostpixel.torchlightlauncher.R
import com.ghostpixel.torchlightlauncher.data.model.LaunchableApp
import com.ghostpixel.torchlightlauncher.data.model.TrayCategory
import com.ghostpixel.torchlightlauncher.notifications.LauncherNotificationListenerService
import com.ghostpixel.torchlightlauncher.notifications.NotificationActionPreview
import com.ghostpixel.torchlightlauncher.notifications.NotificationCountStore
import com.ghostpixel.torchlightlauncher.notifications.NotificationPreview
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.installations.FirebaseInstallations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.InputStream
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.WeakHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import java.util.zip.ZipInputStream
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser

private const val DEFAULT_PREVIEW_SLOT_COUNT = 5
private const val MIN_PREVIEW_SLOT_COUNT = 3
private const val MAX_PREVIEW_SLOT_COUNT = 8
private const val DEFAULT_HUB_SWIPE_SPLIT_PERCENT = 35
private const val MIN_HUB_SWIPE_SPLIT_PERCENT = 20
private const val MAX_HUB_SWIPE_SPLIT_PERCENT = 80
private const val DEFAULT_CALENDAR_PREVIEW_LINE_COUNT = 3
private const val MIN_CALENDAR_PREVIEW_LINE_COUNT = 1
private const val MAX_CALENDAR_PREVIEW_LINE_COUNT = 3
private const val DEFAULT_LAUNCHER_DPI_SCALE_PERCENT = 100
private const val TOP_NOTIFICATION_MAX = 5
private const val GRID_COLUMNS = 5
private const val HUB_PREFS = "torchlight_launcher_prefs"
private const val HUB_GROUP_BY_APP_KEY = "hub_group_by_app"
private const val HUB_ENABLED_KEY = "hub_enabled"
private const val HUB_CLASSIC_STYLE_KEY = "hub_classic_style"
private const val HUB_SHOW_SNOOZED_KEY = "hub_show_snoozed"
private const val HUB_PINNED_KEYS = "hub_pinned_keys"
private const val HUB_SNOOZED_ITEMS = "hub_snoozed_items"
private const val HUB_LEFT_SWIPE_ACTION_KEY = "hub_left_swipe_action"
private const val HUB_RIGHT_SWIPE_ACTION_KEY = "hub_right_swipe_action"
private const val HUB_SWIPE_SPLIT_PERCENT_KEY = "hub_swipe_split_percent"
private const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
private const val SETTINGS_SHOW_SETUP_REMINDERS_KEY = "settings_show_setup_reminders"
private const val SETTINGS_REDUCE_MOTION_KEY = "settings_reduce_motion"
private const val SETTINGS_LAUNCHER_SOUND_PROFILES_KEY = "settings_launcher_sound_profiles"
private const val SETTINGS_MANAGED_SILENT_KEY = "settings_managed_silent"
private const val SETTINGS_ENABLE_CUSTOM_ICONS_KEY = "settings_enable_custom_icons"
private const val SETTINGS_SHOW_ICON_RECTANGLES_KEY = "settings_show_icon_rectangles"
private const val SETTINGS_USE_24_HOUR_CLOCK_KEY = "settings_use_24_hour_clock"
private const val SETTINGS_CALENDAR_PREVIEW_LINE_COUNT_KEY = "settings_calendar_preview_line_count"
private const val SETTINGS_SYSTEM_FONT_PATH_KEY = "settings_system_font_path"
private const val SETTINGS_LAUNCHER_DPI_SCALE_PERCENT_KEY = "settings_launcher_dpi_scale_percent"
private const val SETTINGS_WALLPAPER_AUTO_SCALE_KEY = "settings_wallpaper_auto_scale"
private const val SETTINGS_FORCE_DIGITAL_TOOLBELT_KEY = "settings_force_digital_toolbelt"
private const val SETTINGS_KEYBOARD_HOLD_SHORTCUTS_ENABLED_KEY = "settings_keyboard_hold_shortcuts_enabled"
private const val SETTINGS_WALKTHROUGH_COMPLETED_KEY = "settings_walkthrough_completed"
private const val SETTINGS_GUIDED_SETUP_CONFIRMED_KEY = "settings_guided_setup_confirmed"
private const val SETTINGS_LAST_SEEN_RELEASE_NOTES_VERSION_CODE_KEY = "settings_last_seen_release_notes_version_code"
private const val SETTINGS_HOME_WIDGET_ID_KEY = "settings_home_widget_id"
private const val SETTINGS_HOME_WIDGET_WIDTH_PERCENT_KEY = "settings_home_widget_width_percent"
private const val SETTINGS_HOME_WIDGET_HEIGHT_DP_KEY = "settings_home_widget_height_dp"
private const val SETTINGS_WIDGET_PAGE_ENABLED_KEY = "settings_widget_page_enabled"
private const val SETTINGS_WIDGET_PAGE_IDS_KEY = "settings_widget_page_ids"
private const val SETTINGS_WIDGET_PAGE_SIZES_KEY = "settings_widget_page_sizes"
private const val SETTINGS_APP_LANGUAGE_KEY = "settings_app_language"
private const val SETTINGS_DEVICE_LAYOUT_PROFILE_KEY = "settings_device_layout_profile"
private const val SETTINGS_LAUNCHER_MODE_KEY = "settings_launcher_mode"
private const val SETTINGS_PREVIEW_SLOT_COUNT_KEY = "settings_preview_slot_count"
private const val SETTINGS_SHOW_FAVORITES_SECTION_KEY = "settings_show_favorites_section"
private const val SETTINGS_SHOW_RECENTS_SECTION_KEY = "settings_show_recents_section"
private const val SETTINGS_SHOW_WORK_SECTION_KEY = "settings_show_work_section"
private const val SETTINGS_SORT_FAVORITES_ALPHA_KEY = "settings_sort_favorites_alpha"
private const val SETTINGS_SORT_ALL_ALPHA_KEY = "settings_sort_all_alpha"
private const val SETTINGS_SORT_WORK_ALPHA_KEY = "settings_sort_work_alpha"
private const val SETTINGS_HOME_DRAWER_RESTING_ROWS_KEY = "settings_home_drawer_resting_rows"
private const val DRAWER_APP_ORDER_KEY = "drawer_app_order"
private const val DRAWER_PINNED_APP_ORDER_KEY = "drawer_pinned_app_order"
private const val PINNED_ALL_APP_ORDER_KEY = "pinned_all_app_order"
private const val PINNED_FAVORITES_APP_ORDER_KEY = "pinned_favorites_app_order"
private const val PINNED_RECENT_APP_ORDER_KEY = "pinned_recent_app_order"
private const val PINNED_WORK_APP_ORDER_KEY = "pinned_work_app_order"
private const val DRAWER_PANELS_KEY = "drawer_panels"
private const val CUSTOM_ICON_MAP_KEY = "custom_icon_map"
private const val ACTIVE_ICON_PACK_PACKAGE_KEY = "active_icon_pack_package"
private const val IMPORTED_ICON_PACK_LABEL_KEY = "imported_icon_pack_label"
private const val BUNDLED_BLACKBERRY_10_ICON_ASSET_DIR = "iconpacks/blackberry10"
private const val BUNDLED_BLACKBERRY_7_ICON_ASSET_DIR = "iconpacks/blackberry7"
private const val BUNDLED_FAKE_7_ICON_ASSET_DIR = "iconpacks/fake7"
private const val ASSET_URI_PREFIX = "asset://"
private const val ICON_PACK_URI_SCHEME = "iconpack"
private const val IMPORTED_ICON_PACK_DIR = "iconpacks/imported"
private const val IMPORTED_ICON_PACK_SELECTION = "imported"
private const val BUNDLED_ICON_PACK_SELECTION_PREFIX = "bundled:"
private const val INSTALLED_ICON_PACK_SELECTION_PREFIX = "installed:"
private const val GOOGLE_PLAY_PACKAGE_NAME = "com.android.vending"
private const val ICON_PACK_PLAY_STORE_SEARCH_URI = "market://search?q=icon%20pack&c=apps"
private const val ICON_PACK_PLAY_STORE_WEB_URI = "https://play.google.com/store/search?q=icon%20pack&c=apps"
private const val KEYBOARD_HOLD_SHORTCUTS_MAP_KEY = "keyboard_hold_shortcuts_map"
private const val MANUAL_WORK_PACKAGES_KEY = "manual_work_packages"
private const val DRAWER_FOLDERS_KEY = "drawer_folders"
private const val DEFAULT_DRAWER_FOLDERS_SEEDED_KEY = "default_drawer_folders_seeded"
private const val DEFAULT_DRAWER_FOLDERS_MERGED_KEY = "default_drawer_folders_merged_v3"
private const val DEFAULT_DRAWER_FOLDER_REMOVALS_KEY = "default_drawer_folder_removals"
private const val DEFAULT_DRAWER_FOLDER_ICON_ID = "folder"
private const val KEYBOARD_HOLD_TRIGGER_MS = 320L
private const val DEFAULT_HOME_DRAWER_RESTING_ROWS = 1
private const val MIN_HOME_DRAWER_RESTING_ROWS = 0
private const val MAX_HOME_DRAWER_RESTING_ROWS = 4
private const val TOOLBELT_ASPECT_RATIO_THRESHOLD = 3f / 2f
private const val TORCHLIGHT_APPWIDGET_HOST_ID = 0x5448
private const val FAVORITES_PANEL_ID = "panel:favorites"
private const val ALL_PANEL_ID = "panel:all"
private const val RECENT_PANEL_ID = "panel:recent"
private const val WORK_PANEL_ID = "panel:work"
private val PAGE_SWIPE_OS_EDGE_INSET = 48.dp
private val PAGE_SWIPE_EDGE_GESTURE_WIDTH = 32.dp
private val DEFAULT_DRAWER_FOLDER_NAMES = setOf(
    "instant messaging",
    "mail",
    "social",
    "games",
    "media",
    "web",
    "tools",
)

private object SystemGestureExclusionStore {
    private val nextId = AtomicInteger(1)
    private val rectsByView = WeakHashMap<android.view.View, MutableMap<Int, Rect>>()

    fun nextToken(): Int = nextId.getAndIncrement()

    fun update(view: android.view.View, token: Int, rect: Rect?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        synchronized(this) {
            val rects = rectsByView.getOrPut(view) { mutableMapOf() }
            if (rect == null) {
                rects.remove(token)
                if (rects.isEmpty()) {
                    rectsByView.remove(view)
                }
            } else {
                rects[token] = Rect(rect)
            }
            view.systemGestureExclusionRects = rects.values.map { Rect(it) }
        }
    }
}

private val SUPPORTED_ICON_PACK_ACTIONS = listOf(
    "org.adw.launcher.THEMES",
    "org.adw.ActivityStarter.THEMES",
    "com.anddoes.launcher.THEME",
    "com.novalauncher.THEME",
    "com.teslacoilsw.launcher.THEME",
    "com.gau.go.launcherex.theme",
    "com.dlto.atom.launcher.THEME",
)

private val BUNDLED_ICON_PACKS = listOf(
    BundledIconPack(
        id = "blackberry10",
        label = "Classic 10 Icon Pack",
        assetDir = BUNDLED_BLACKBERRY_10_ICON_ASSET_DIR,
    ),
    BundledIconPack(
        id = "blackberry7",
        label = "Classic 7 Icon Pack",
        assetDir = BUNDLED_BLACKBERRY_7_ICON_ASSET_DIR,
    ),
    BundledIconPack(
        id = "fake7",
        label = "Fake 7 Icon Pack",
        assetDir = BUNDLED_FAKE_7_ICON_ASSET_DIR,
    ),
)

private val BUNDLED_ICON_FALLBACK_RULES = listOf(
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_bb_launcher", "ic_bb7_icon_pack_bb_launcher", "homescreen"),
        exactPackages = setOf("com.ghostpixel.torchlightlauncher", "com.maselivingston.bb10launcher"),
        packageKeywords = listOf("launcher", "launcher3"),
        labelKeywords = listOf("launcher", "home"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_calendar", "ic_bb7_icon_pack_calendar", "calendar"),
        exactPackages = setOf("com.google.android.calendar", "com.samsung.android.calendar", "com.android.calendar"),
        packageKeywords = listOf("calendar"),
        labelKeywords = listOf("calendar"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_camera", "ic_bb7_icon_pack_camera", "camera"),
        exactPackages = setOf("com.google.android.GoogleCamera", "com.sec.android.app.camera", "org.codeaurora.snapcam", "com.android.camera2"),
        packageKeywords = listOf("camera", "snapcam"),
        labelKeywords = listOf("camera"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_contacts", "ic_bb7_icon_pack_contacts", "addressbook"),
        exactPackages = setOf("com.google.android.contacts", "com.samsung.android.contacts", "com.android.contacts"),
        packageKeywords = listOf("contacts"),
        labelKeywords = listOf("contacts", "people"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_file_manager", "ic_bb7_icon_pack_files_manager", "files"),
        exactPackages = setOf("com.google.android.apps.nbu.files", "com.sec.android.app.myfiles", "com.android.filemanager"),
        packageKeywords = listOf("documentsui", "downloads", "myfiles", "filemanager", ".files"),
        labelKeywords = listOf("files", "my files", "file manager", "downloads"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_help", "ic_bb7_icon_pack_help", "help"),
        packageKeywords = listOf("help", "support", "tips"),
        labelKeywords = listOf("help", "support", "tips"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_notes", "ic_bb7_icon_pack_notes", "memo"),
        exactPackages = setOf("com.google.android.keep", "com.samsung.android.app.notes", "com.microsoft.office.onenote"),
        packageKeywords = listOf("notes", "keep", "onenote", "memo"),
        labelKeywords = listOf("notes", "keep", "memo"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_phone", "ic_bb7_icon_pack_phone", "phone"),
        exactPackages = setOf("com.google.android.dialer", "com.samsung.android.dialer", "com.google.android.apps.googlevoice"),
        packageKeywords = listOf("dialer", ".phone", "telecom", "googlevoice"),
        labelKeywords = listOf("phone", "dialer", "voice", "calls"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_power_center", "ic_bb7_icon_pack_power_center", "power_off"),
        packageKeywords = listOf("battery", "power"),
        labelKeywords = listOf("battery", "power"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_pw_keeper", "ic_bb7_icon_pack_pw_keeper", "password"),
        exactPackages = setOf("proton.android.pass"),
        packageKeywords = listOf("password", ".pass", "authenticator", "vault"),
        labelKeywords = listOf("password", "pass", "authenticator", "vault"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_search", "ic_bb7_icon_pack_search", "search"),
        exactPackages = setOf("com.google.android.googlequicksearchbox", "com.google.android.apps.assistant"),
        packageKeywords = listOf("search", "assistant", "googlequicksearchbox"),
        labelKeywords = listOf("search", "assistant", "google"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_tasks", "ic_bb7_icon_pack_task", "task"),
        exactPackages = setOf("com.google.android.apps.tasks", "com.microsoft.todos"),
        packageKeywords = listOf("tasks", "todo", "reminders", "reminder"),
        labelKeywords = listOf("tasks", "to-do", "todo", "reminders", "reminder"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_device_transfer", "ic_bb7_icon_pack_device_transfer", "activation"),
        packageKeywords = listOf("transfer", "migrate", "switch", "clonephone", "smartswitch"),
        labelKeywords = listOf("transfer", "switch", "migrate"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("ic_bb10_icon_pack_dtek", "ic_bb7_icon_pack_dtek", "lock"),
        packageKeywords = listOf("privacy", "security", "protect"),
        labelKeywords = listOf("privacy", "security", "protect"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("messages"),
        exactPackages = setOf("com.google.android.gm", "com.microsoft.office.outlook", "ch.protonmail.android"),
        packageKeywords = listOf("mail", "email", ".gm", "outlook"),
        labelKeywords = listOf("mail", "email", "gmail", "outlook"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("sms_and_mms"),
        exactPackages = setOf("com.google.android.apps.messaging", "com.samsung.android.messaging", "com.android.mms"),
        packageKeywords = listOf("messaging", ".mms", ".sms"),
        labelKeywords = listOf("messages", "messaging", "sms"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("browser"),
        exactPackages = setOf("com.android.chrome", "org.mozilla.firefox", "com.brave.browser", "com.opera.browser"),
        packageKeywords = listOf("browser", "chrome", "firefox", "opera"),
        labelKeywords = listOf("browser", "chrome", "firefox", "brave", "opera"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("options"),
        exactPackages = setOf("com.android.settings"),
        packageKeywords = listOf("settings"),
        labelKeywords = listOf("settings"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("clock"),
        exactPackages = setOf("com.google.android.deskclock", "com.android.deskclock"),
        packageKeywords = listOf("deskclock", "clock", "alarm"),
        labelKeywords = listOf("clock", "alarm"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("pictures"),
        exactPackages = setOf("com.google.android.apps.photos", "com.sec.android.gallery3d"),
        packageKeywords = listOf("gallery", "photos"),
        labelKeywords = listOf("photos", "gallery"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("music"),
        exactPackages = setOf("com.spotify.music", "com.apple.android.music", "com.google.android.apps.youtube.music"),
        packageKeywords = listOf("music", "spotify"),
        labelKeywords = listOf("music", "spotify"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("videos"),
        exactPackages = setOf("com.google.android.youtube"),
        packageKeywords = listOf("youtube", "video"),
        labelKeywords = listOf("youtube", "video"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("im"),
        exactPackages = setOf("com.discord", "com.whatsapp", "org.telegram.messenger", "com.microsoft.teams"),
        packageKeywords = listOf("discord", "whatsapp", "telegram", "teams", "messenger"),
        labelKeywords = listOf("discord", "whatsapp", "telegram", "teams", "messenger"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("facebook"),
        exactPackages = setOf("com.facebook.katana"),
        packageKeywords = listOf("facebook"),
        labelKeywords = listOf("facebook"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("twitter"),
        exactPackages = setOf("com.twitter.android", "com.x.android"),
        packageKeywords = listOf("twitter"),
        labelKeywords = listOf("twitter", "x"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("socialfeeds"),
        exactPackages = setOf("com.reddit.frontpage", "com.instagram.android"),
        packageKeywords = listOf("reddit", "instagram", "social"),
        labelKeywords = listOf("reddit", "instagram", "social"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("downloads"),
        exactPackages = setOf("com.android.vending"),
        packageKeywords = listOf("vending", "playstore", "market"),
        labelKeywords = listOf("play store", "market", "downloads"),
    ),
    BundledIconFallbackRule(
        drawableNames = listOf("calculator"),
        packageKeywords = listOf("calculator"),
        labelKeywords = listOf("calculator"),
    ),
)

private val PREVIEW_ROW_HEIGHT = 114.dp
private val FRAMED_PREVIEW_ROW_HEIGHT = 136.dp
private val CATEGORY_BAR_HEIGHT = 34.dp
private val HANDLE_BAR_HEIGHT = 14.dp
private val CLASSIC_HUB_HANDLE_TOUCH_HEIGHT = 80.dp
private val COLLAPSED_DRAWER_BAR_HEIGHT = 12.dp
private val DRAWER_ROW_SNAP_HEIGHT = 99.dp
private val DRAWER_SEARCH_CHROME_HEIGHT = 72.dp
private val DRAWER_TILE_HEIGHT = 99.dp
private val FRAMED_DRAWER_TILE_HEIGHT = 105.dp
private val DRAWER_ROW_SPACING = 14.dp
private val ALL_DRAWER_TOP_PADDING = 6.dp
private val COMPACT_TOP_BAR_HEIGHT = 46.dp
private val TOP_ACTION_BAR_HEIGHT = 52.dp
private val HOME_WIDGET_MIN_HEIGHT = 96.dp
private val HOME_WIDGET_MAX_HEIGHT = 220.dp
private val HOME_WIDGET_HORIZONTAL_PADDING = 14.dp
private val HOME_WIDGET_VERTICAL_PADDING = 12.dp
private const val DEFAULT_HOME_WIDGET_WIDTH_PERCENT = 100
private const val MIN_HOME_WIDGET_WIDTH_PERCENT = 50
private const val MAX_HOME_WIDGET_WIDTH_PERCENT = 100
private const val HOME_WIDGET_WIDTH_STEP_PERCENT = 5
private const val HOME_WIDGET_HEIGHT_STEP_DP = 4
private const val HOME_WIDGET_ADAPTIVE_HEIGHT_DP = 0
private const val MAX_WIDGET_PAGE_ITEMS = 8
private const val WIDGET_PAGE_HEIGHT_STEP_DP = 24
private const val WIDGET_PAGE_STORAGE_SAFETY_HEIGHT_DP = 10_000
private val DIGITAL_TOOLBELT_HEIGHT = 60.dp
private val DIGITAL_TOOLBELT_TOUCHPAD_SIZE = 42.dp
private val DIGITAL_TOOLBELT_ACTION_SIZE = 46.dp
private val DIGITAL_TOOLBELT_WIDGET_GAP = 16.dp
private val TOOLBELT_TRACKPAD_STEP_THRESHOLD = 12.dp

private val TOP_BAND_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF08090B).copy(alpha = 0.79f),
        Color(0xFF111214).copy(alpha = 0.73f),
        Color(0xFF17181A).copy(alpha = 0.67f),
    ),
)
private val BOTTOM_BAND_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF17181C).copy(alpha = 0.83f),
        Color(0xFF101114).copy(alpha = 0.75f),
        Color(0xFF090A0D).copy(alpha = 0.69f),
    ),
)
private val BOTTOM_CHROME_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF1E2024).copy(alpha = 0.77f),
        Color(0xFF15171A).copy(alpha = 0.67f),
        Color(0xFF0D0F12).copy(alpha = 0.61f),
    ),
)
private val BOTTOM_GESTURE_FILL_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF181B20).copy(alpha = 0.96f),
        Color(0xFF101318).copy(alpha = 0.92f),
        Color(0xFF090B0F).copy(alpha = 0.90f),
    ),
)
private val CLASSIC_HUB_BOTTOM_BAR_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF22262C).copy(alpha = 0.90f),
        Color(0xFF181B20).copy(alpha = 0.85f),
        Color(0xFF101318).copy(alpha = 0.79f),
    ),
)
private val CLASSIC_SEPARATOR_COLOR = Color.White.copy(alpha = 0.13f)
private val CLASSIC_MUTED_TEXT = Color(0xFFE7EEFF).copy(alpha = 0.80f)
private val CLASSIC_SECONDARY_TEXT = Color(0xFFD7E3FF).copy(alpha = 0.64f)
private val CLASSIC_ACCENT = Color(0xFF8AB4FF)
private val CLASSIC_TILE_OUTLINE = Color.White.copy(alpha = 0.16f)
private val GLASS_SURFACE_COLOR = Color(0xFF111A2B).copy(alpha = 0.58f)
private val GLASS_DIALOG_COLOR = Color(0xFF0E1627).copy(alpha = 0.9f)
private val GLASS_BORDER_COLOR = Color.White.copy(alpha = 0.18f)
private val GLASS_SOFT_BORDER_COLOR = Color.White.copy(alpha = 0.12f)
private val BB7_SETTINGS_BACKGROUND = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF050608),
        Color(0xFF111722),
        Color(0xFF070A10),
    ),
)
private val BB7_HEADER_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF2B313A),
        Color(0xFF10141B),
        Color(0xFF030406),
    ),
)
private val BB7_SECTION_HEADER_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF303944),
        Color(0xFF171D26),
        Color(0xFF0A0D12),
    ),
)
private val BB7_ROW_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF232B35).copy(alpha = 0.96f),
        Color(0xFF101722).copy(alpha = 0.96f),
        Color(0xFF070A10).copy(alpha = 0.98f),
    ),
)
private val BB7_CONTROL_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF3B4655).copy(alpha = 0.96f),
        Color(0xFF202938).copy(alpha = 0.96f),
        Color(0xFF111723).copy(alpha = 0.98f),
    ),
)
private val BB7_SELECTED_BRUSH = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF61BAFF).copy(alpha = 0.92f),
        Color(0xFF1D70B7).copy(alpha = 0.95f),
        Color(0xFF083F74).copy(alpha = 0.96f),
    ),
)
private val BB7_PANEL_COLOR = Color(0xFF05070B).copy(alpha = 0.72f)
private val BB7_DIVIDER_COLOR = Color.White.copy(alpha = 0.14f)
private val BB7_BEVEL_LIGHT = Color.White.copy(alpha = 0.22f)
private val BB7_BEVEL_DARK = Color.Black.copy(alpha = 0.58f)
private val BB7_PRIMARY_TEXT = Color(0xFFF4F7FF)
private val BB7_SECONDARY_TEXT = Color(0xFFC2CBD8)
private val BB7_ACCENT = Color(0xFF77C7FF)
private val BB7_GOLD = Color(0xFFD7B85B)
private val SETTINGS_CANVAS = Color(0xFF080B0E)
private val SETTINGS_SURFACE = Color(0xFF11161B)
private val SETTINGS_SURFACE_HIGH = Color(0xFF171D23)
private val SETTINGS_BORDER = Color(0xFF2A323B)
private val SETTINGS_TEXT = Color(0xFFF0F3F5)
private val SETTINGS_MUTED = Color(0xFF9AA5AF)
private val SETTINGS_ACCENT = Color(0xFF55BCEB)
private val SETTINGS_WARM = Color(0xFFD4B95F)
private val APP_ICON_CACHE = LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(500)
private val APP_ICON_DRAW_LOCK = Any()
private val APP_ICON_RELOAD_GENERATION = mutableIntStateOf(0)
private val LAUNCHER_DPI_SCALE_OPTIONS = listOf(45, 85, 90, 95, 100, 105, 110, 115, 120, 165)

private fun drawerLabelSafeZoneHeight(
    useIconFrame: Boolean,
    fontScale: Float,
): Dp {
    val clampedFontScale = fontScale.coerceIn(1f, 1.5f)
    val minimumHeight = if (useIconFrame) {
        FRAMED_DRAWER_TILE_HEIGHT - 10.dp - 60.dp - 1.dp
    } else {
        DRAWER_TILE_HEIGHT - 12.dp - 56.dp
    }
    val twoLineHeight = if (useIconFrame) 12f else 13f
    val verticalPadding = 6f
    val scaledHeight = ((twoLineHeight * clampedFontScale * 2f) + verticalPadding).dp
    return maxOf(minimumHeight, scaledHeight)
}

private fun drawerTileSafeZoneHeight(
    useIconFrame: Boolean,
    fontScale: Float,
): Dp {
    val minimumHeight = if (useIconFrame) FRAMED_DRAWER_TILE_HEIGHT else DRAWER_TILE_HEIGHT
    val scaledHeight = if (useIconFrame) {
        10.dp + 60.dp + 1.dp + drawerLabelSafeZoneHeight(useIconFrame = true, fontScale = fontScale)
    } else {
        12.dp + 56.dp + drawerLabelSafeZoneHeight(useIconFrame = false, fontScale = fontScale)
    }
    return maxOf(minimumHeight, scaledHeight)
}

private enum class SoundProfile {
    NORMAL,
    VIBRATE,
    SILENT,
}

private enum class AppLanguage(
    val key: String,
    val label: String,
    val description: String,
    val locale: Locale,
) {
    ENGLISH(
        key = "en",
        label = "English",
        description = "For the United States, Canada, United Kingdom, Australia, and Singapore.",
        locale = Locale.ENGLISH,
    ),
    FRENCH(
        key = "fr",
        label = "Français",
        description = "French.",
        locale = Locale.FRENCH,
    ),
    GERMAN(
        key = "de",
        label = "Deutsch",
        description = "German.",
        locale = Locale.GERMAN,
    ),
    DUTCH(
        key = "nl",
        label = "Nederlands",
        description = "Dutch.",
        locale = Locale.forLanguageTag("nl"),
    ),
    ITALIAN(
        key = "it",
        label = "Italiano",
        description = "Italian.",
        locale = Locale.ITALIAN,
    ),
    SPANISH(
        key = "es",
        label = "Español",
        description = "Spanish.",
        locale = Locale.forLanguageTag("es"),
    ),
    KOREAN(
        key = "ko",
        label = "한국어",
        description = "Korean.",
        locale = Locale.KOREAN,
    ),
}

private enum class DeviceLayoutProfile(
    val key: String,
    val label: String,
    val description: String,
    val recommendedDpiScalePercent: Int,
) {
    COMPACT_KEYBOARD(
        key = "compact_keyboard",
        label = "Compact keyboard phone (85% DPI)",
        description = "Recommended for Titan Unihertz, Classic Q25, Clicks Communicator, and similar compact keyboard phones.",
        recommendedDpiScalePercent = 85,
    ),
    STANDARD(
        key = "standard",
        label = "Standard phone layout (100% DPI)",
        description = "Recommended for Classic Key2, Google Pixel, Motorola Razr, and most Android phones.",
        recommendedDpiScalePercent = DEFAULT_LAUNCHER_DPI_SCALE_PERCENT,
    ),
}

private enum class LauncherModePreset(
    val key: String,
    val label: String,
    val tagline: String,
    val description: String,
    val featureSummary: String,
) {
    MODERN(
        key = "modern",
        label = "Modern",
        tagline = "Clean, familiar, and Android-forward",
        description = "Uses the side-swipe Hub, stock app icons, and a lighter visual treatment while keeping Torchlight's drawer and productivity tools.",
        featureSummary = "Side Hub  •  Stock icons  •  Clean chrome",
    ),
    CLASSIC(
        key = "classic",
        label = "Classic",
        tagline = "The full BlackBerry-inspired experience",
        description = "Uses the pull-down Classic Hub, Classic 7 icons, individual notification cards, and a one-row drawer preview with Favorites, Recent, and Work ready.",
        featureSummary = "Pull-down Hub  •  Classic 7 icons  •  Dense workflow",
    ),
}

private enum class LauncherAlertVolumeLevel(val label: String, val fraction: Float) {
    LOW("Low", 0.32f),
    MEDIUM("Medium", 0.55f),
    HIGH("High", 0.78f),
    MAX("Max", 1f),
}

private data class LauncherSoundPreset(
    val name: String,
    val mode: SoundProfile,
    val alertVolume: LauncherAlertVolumeLevel,
)

private enum class HubTab(val label: String) {
    ALL("All"),
    CONVERSATIONS("Conversations"),
    PRIORITY("Priority"),
    SILENT("Silent"),
    MISSED("Missed"),
}

private enum class HubSwipeAction(val label: String) {
    VIEW("View"),
    SHARE("Share"),
    SNOOZE("Snooze"),
    CLEAR("Clear"),
    PIN("Pin"),
    SELECT("Select"),
    APP_NOTIFICATION_SETTINGS("App Notification Settings"),
    BLOCK_CHANNEL("Block Channel"),
    NONE("Do Nothing"),
}

private enum class FeedbackCategory(val label: String, val key: String) {
    BUG("Bug", "bug"),
    FEATURE("Feature recommendation", "feature"),
    GENERAL("General feedback", "general"),
}

private enum class LauncherSettingsCategory {
    WIDGETS,
    GENERAL,
    DESIGN,
    SOUND,
    NOTIFICATIONS,
    KEYBOARD,
    PERMISSIONS,
}

private data class SnoozedNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val untilAt: Long,
)

private data class CalendarMeetingPreview(
    val eventId: Long,
    val title: String,
    val beginAt: Long,
    val allDay: Boolean,
)

private data class ReleaseNotesEntry(
    val versionCode: Int?,
    val versionName: String,
    val title: String,
    val summary: String?,
    val body: String,
    val publishedLabel: String?,
)

private data class AppContextMenuState(
    val app: LaunchableApp,
    val panelId: String,
    val builtInCategory: TrayCategory?,
    val allowRearrange: Boolean = false,
)

private data class SystemFontOption(
    val label: String,
    val path: String,
)

private data class WidgetPageSize(
    val widthPercent: Int = MAX_HOME_WIDGET_WIDTH_PERCENT,
    val heightDp: Int = HOME_WIDGET_ADAPTIVE_HEIGHT_DP,
)

private data class WidgetPageRenderItem(
    val widgetId: Int,
    val info: AppWidgetProviderInfo,
    val label: String,
    val widthPercent: Int,
    val heightDp: Int,
)

private data class BundledIconPack(
    val id: String,
    val label: String,
    val assetDir: String,
)

private data class BundledIconFallbackRule(
    val drawableNames: List<String>,
    val exactPackages: Set<String> = emptySet(),
    val packageKeywords: List<String> = emptyList(),
    val labelKeywords: List<String> = emptyList(),
    val classKeywords: List<String> = emptyList(),
)

private data class InstalledIconPack(
    val packageName: String,
    val label: String,
)

private data class ImportedIconPack(
    val label: String,
    val iconMap: Map<String, String>,
)

private enum class DrawerFolderIconGlyph {
    HOME,
    MESSAGE,
    SCREEN,
    GAME,
}

private data class DrawerFolderIconOption(
    val id: String,
    val label: String,
    val topColor: Color,
    val bottomColor: Color,
    val glyph: DrawerFolderIconGlyph,
    val assetName: String = id,
)

private data class IconPackResourceRef(
    val packageName: String,
    val drawableName: String,
)

private data class IconPackPickerIcon(
    val key: String,
    val label: String,
    val packLabel: String,
    val uri: String,
)

private data class DrawerFolderDefinition(
    val name: String,
    val packageNames: List<String>,
    val iconId: String = DEFAULT_DRAWER_FOLDER_ICON_ID,
)

private data class DrawerFolderUi(
    val name: String,
    val apps: List<LaunchableApp>,
    val iconId: String = DEFAULT_DRAWER_FOLDER_ICON_ID,
)

private data class DrawerFolderEditorState(
    val originalName: String?,
    val initialName: String,
    val initialPackages: List<String>,
    val initialIconId: String = DEFAULT_DRAWER_FOLDER_ICON_ID,
)

private data class DrawerPanelDefinition(
    val name: String,
    val packageNames: List<String>,
    val hidden: Boolean,
)

private data class DrawerPanelEditorState(
    val originalName: String?,
    val initialName: String,
    val initialPackages: List<String>,
)

private data class DrawerPanelSpec(
    val id: String,
    val label: String,
    val builtInCategory: TrayCategory?,
    val packageNames: List<String> = emptyList(),
)

private sealed interface AppDrawerGridItem {
    val key: String
    val sortOrder: Int
}

private data class AppDrawerGridAppItem(
    val app: LaunchableApp,
    override val sortOrder: Int,
) : AppDrawerGridItem {
    override val key: String = "app:${app.stableId}"
}

private data class AppDrawerGridFolderItem(
    val folder: DrawerFolderUi,
    override val sortOrder: Int,
) : AppDrawerGridItem {
    override val key: String = "folder:${folder.name}"
}

private enum class AppDrawerDropAction {
    NONE,
    REORDER,
    CREATE_FOLDER,
    ADD_TO_FOLDER,
}

private data class WalkthroughStep(
    val title: String,
    val description: String,
    val highlights: List<String>,
    val actionHint: String,
    val preview: WalkthroughPreviewKind,
    val accentColor: Color,
)

private enum class WalkthroughPreviewKind {
    HOME,
    DRAWER,
    HUB,
    FOLDERS,
    CUSTOMIZE,
}

private enum class WidgetBindResult {
    BOUND,
    PENDING,
    FAILED,
}

private fun walkthroughSteps(language: AppLanguage): List<WalkthroughStep> {
    return when (language) {
        AppLanguage.ENGLISH -> listOf(
            WalkthroughStep(
                title = "Home screen and quick glance",
                description = "Torchlight keeps your clock, upcoming events, notification badges, and your most important apps visible from the home screen.",
                highlights = listOf(
                    "Tap the clock to open alarms and timers.",
                    "Red star badges mean that app has unread notifications.",
                    "The bottom preview row is your fastest path into daily apps.",
                ),
                actionHint = "Start here: glance, launch, and keep moving.",
                preview = WalkthroughPreviewKind.HOME,
                accentColor = Color(0xFF5EA8FF),
            ),
            WalkthroughStep(
                title = "App drawer, search, and categories",
                description = "Swipe up from the bottom band to open the drawer. Favorites, All, Recent, and Work stay one swipe away, and search narrows as you type.",
                highlights = listOf(
                    "Swipe across the category labels to move side to side.",
                    "Typing filters by the start of app names instead of fuzzy matching.",
                    "The drawer can expand fully when you need the full list.",
                ),
                actionHint = "Swipe up, then type a few letters to jump straight to an app.",
                preview = WalkthroughPreviewKind.DRAWER,
                accentColor = Color(0xFF7B88FF),
            ),
            WalkthroughStep(
                title = "Notification Hub and quick actions",
                description = "Swipe over to Notification Hub to handle live notifications without losing the Classic-style flow.",
                highlights = listOf(
                    "Tap a card to open it, or swipe through reply and clear actions.",
                    "Grouped notifications can collapse or clear together when enabled.",
                    "Pinned and snoozed notifications stay manageable instead of noisy.",
                ),
                actionHint = "Think of Hub as your triage screen: open, reply, snooze, clear.",
                preview = WalkthroughPreviewKind.HUB,
                accentColor = Color(0xFF63C5A1),
            ),
            WalkthroughStep(
                title = "Folders and rearranging",
                description = "Enter rearranging mode to organize the drawer. Drag one app onto another to create a folder, move apps in or out, and rename folders from the folder menu.",
                highlights = listOf(
                    "Press and hold an app to start dragging it.",
                    "Hold a folder for rename, re-arrange, and folder actions.",
                    "Open a folder and hold an app inside it to move it back out.",
                ),
                actionHint = "If you can drag it, you can reorganize it.",
                preview = WalkthroughPreviewKind.FOLDERS,
                accentColor = Color(0xFFFFB15A),
            ),
            WalkthroughStep(
                title = "Make Torchlight yours",
                description = "Fonts, 24-hour clock, calendar lines, wallpaper crop, icon styling, sound profiles, and gestures all live in launcher settings.",
                highlights = listOf(
                    "Long-press or use the top-right menu to open Launcher Settings.",
                    "You can tune visual style without changing the core layout.",
                    "Most major behaviors have a setting instead of being hardcoded.",
                ),
                actionHint = "Once setup is done, spend two minutes in Settings and it starts feeling personal.",
                preview = WalkthroughPreviewKind.CUSTOMIZE,
                accentColor = Color(0xFFE38BFF),
            ),
        )
        AppLanguage.FRENCH -> listOf(
            WalkthroughStep(
                title = "Ecran d'accueil et apercu rapide",
                description = "Torchlight garde l'horloge, les evenements a venir, les badges de notification et vos apps les plus importantes visibles depuis l'ecran d'accueil.",
                highlights = listOf(
                    "Touchez l'horloge pour ouvrir les alarmes et les minuteurs.",
                    "Les badges etoiles rouges signifient que l'app a des notifications non lues.",
                    "La rangee d'aperçu du bas est votre acces le plus rapide a vos apps du quotidien.",
                ),
                actionHint = "Commencez ici : regardez, lancez et continuez.",
                preview = WalkthroughPreviewKind.HOME,
                accentColor = Color(0xFF5EA8FF),
            ),
            WalkthroughStep(
                title = "Tiroir d'apps, recherche et panneaux",
                description = "Balayez vers le haut depuis la barre du bas pour ouvrir le tiroir. Favoris, Tout, Recent et Travail restent a un geste, et la recherche se resserre pendant que vous tapez.",
                highlights = listOf(
                    "Balayez sur les labels des panneaux pour passer de l'un a l'autre.",
                    "La saisie filtre par le debut du nom des apps plutot que par recherche floue.",
                    "Le tiroir peut s'ouvrir completement quand vous avez besoin de toute la liste.",
                ),
                actionHint = "Balayez vers le haut, puis tapez quelques lettres pour aller droit a une app.",
                preview = WalkthroughPreviewKind.DRAWER,
                accentColor = Color(0xFF7B88FF),
            ),
            WalkthroughStep(
                title = "Hub de notifications et actions rapides",
                description = "Balayez jusqu'au Hub de notifications pour gerer les notifications en direct sans perdre le flux type Classic.",
                highlights = listOf(
                    "Touchez une carte pour l'ouvrir, ou balayez pour repondre et effacer.",
                    "Les notifications groupees peuvent se replier ou s'effacer ensemble quand c'est active.",
                    "Les notifications epinglees et mises en veille restent gerables au lieu d'etre bruyantes.",
                ),
                actionHint = "Voyez le Hub comme votre ecran de tri : ouvrir, repondre, mettre en veille, effacer.",
                preview = WalkthroughPreviewKind.HUB,
                accentColor = Color(0xFF63C5A1),
            ),
            WalkthroughStep(
                title = "Dossiers et reorganisation",
                description = "Entrez en mode reorganisation pour organiser le tiroir. Faites glisser une app sur une autre pour creer un dossier, deplacez les apps dedans ou dehors, puis renommez les dossiers depuis leur menu.",
                highlights = listOf(
                    "Appuyez longuement sur une app pour commencer a la faire glisser.",
                    "Maintenez un dossier pour renommer, reordonner et ouvrir ses actions.",
                    "Ouvrez un dossier et maintenez une app a l'interieur pour la ressortir.",
                ),
                actionHint = "Si vous pouvez le faire glisser, vous pouvez le reorganiser.",
                preview = WalkthroughPreviewKind.FOLDERS,
                accentColor = Color(0xFFFFB15A),
            ),
            WalkthroughStep(
                title = "Personnalisez Torchlight",
                description = "Polices, horloge 24 h, lignes du calendrier, cadrage du fond d'ecran, style des icones, profils sonores et gestes sont dans les parametres du lanceur.",
                highlights = listOf(
                    "Faites un appui long ou utilisez le menu en haut a droite pour ouvrir les parametres du lanceur.",
                    "Vous pouvez ajuster le style visuel sans changer la disposition de base.",
                    "La plupart des comportements importants ont un reglage au lieu d'etre figes.",
                ),
                actionHint = "Une fois la configuration terminee, passez deux minutes dans les parametres et tout devient plus personnel.",
                preview = WalkthroughPreviewKind.CUSTOMIZE,
                accentColor = Color(0xFFE38BFF),
            ),
        )
        AppLanguage.GERMAN -> listOf(
            WalkthroughStep(
                title = "Startbildschirm und Schnelluberblick",
                description = "Torchlight zeigt Uhrzeit, kommende Termine, Benachrichtigungsbadges und Ihre wichtigsten Apps direkt auf dem Startbildschirm.",
                highlights = listOf(
                    "Tippen Sie auf die Uhr, um Alarme und Timer zu offnen.",
                    "Rote Stern-Badges bedeuten, dass diese App ungelesene Benachrichtigungen hat.",
                    "Die untere Vorschauzeile ist Ihr schnellster Weg zu Alltags-Apps.",
                ),
                actionHint = "Hier anfangen: ansehen, starten, weitermachen.",
                preview = WalkthroughPreviewKind.HOME,
                accentColor = Color(0xFF5EA8FF),
            ),
            WalkthroughStep(
                title = "App-Drawer, Suche und Bereiche",
                description = "Wischen Sie vom unteren Balken nach oben, um den Drawer zu offnen. Favoriten, Alle, Zuletzt und Arbeit sind nur einen Wisch entfernt, und die Suche wird beim Tippen enger.",
                highlights = listOf(
                    "Wischen Sie uber die Bereichslabels, um seitlich zu wechseln.",
                    "Die Eingabe filtert nach dem Anfang von App-Namen statt per unscharfer Suche.",
                    "Der Drawer kann ganz geoffnet werden, wenn Sie die komplette Liste brauchen.",
                ),
                actionHint = "Nach oben wischen und dann ein paar Buchstaben tippen, um direkt zu einer App zu springen.",
                preview = WalkthroughPreviewKind.DRAWER,
                accentColor = Color(0xFF7B88FF),
            ),
            WalkthroughStep(
                title = "Benachrichtigungs-Hub und Schnellaktionen",
                description = "Wischen Sie zum Benachrichtigungs-Hub, um laufende Benachrichtigungen zu bearbeiten, ohne den Classic-artigen Ablauf zu verlieren.",
                highlights = listOf(
                    "Tippen Sie auf eine Karte zum Offnen oder wischen Sie fur Antworten und Loschen.",
                    "Gruppierte Benachrichtigungen konnen gemeinsam eingeklappt oder entfernt werden.",
                    "Angeheftete und stummgeschaltete Benachrichtigungen bleiben ubersichtlich statt laut.",
                ),
                actionHint = "Denken Sie an den Hub als Triage-Bereich: offnen, antworten, stummschalten, loschen.",
                preview = WalkthroughPreviewKind.HUB,
                accentColor = Color(0xFF63C5A1),
            ),
            WalkthroughStep(
                title = "Ordner und Neuordnung",
                description = "Wechseln Sie in den Neuordnungsmodus, um den Drawer zu organisieren. Ziehen Sie eine App auf eine andere, um einen Ordner zu erstellen, verschieben Sie Apps hinein oder heraus und benennen Sie Ordner im Ordnermenu um.",
                highlights = listOf(
                    "Halten Sie eine App gedruckt, um sie zu ziehen.",
                    "Halten Sie einen Ordner fur Umbenennen, Neuordnen und Ordneraktionen.",
                    "Offnen Sie einen Ordner und halten Sie eine App darin, um sie wieder herauszuziehen.",
                ),
                actionHint = "Was Sie ziehen konnen, konnen Sie auch neu organisieren.",
                preview = WalkthroughPreviewKind.FOLDERS,
                accentColor = Color(0xFFFFB15A),
            ),
            WalkthroughStep(
                title = "Machen Sie Torchlight zu Ihrem Launcher",
                description = "Schriften, 24-Stunden-Uhr, Kalenderzeilen, Hintergrund-Zuschnitt, Icons, Soundprofile und Gesten finden Sie in den Launcher-Einstellungen.",
                highlights = listOf(
                    "Halten Sie lange gedruckt oder nutzen Sie das Menu oben rechts fur die Launcher-Einstellungen.",
                    "Sie konnen den Stil anpassen, ohne das Grundlayout zu verandern.",
                    "Die meisten wichtigen Verhaltensweisen haben eine Einstellung statt fest eingebaut zu sein.",
                ),
                actionHint = "Wenn die Einrichtung fertig ist, reichen zwei Minuten in den Einstellungen und alles fuhlt sich personlicher an.",
                preview = WalkthroughPreviewKind.CUSTOMIZE,
                accentColor = Color(0xFFE38BFF),
            ),
        )
        AppLanguage.DUTCH -> listOf(
            WalkthroughStep(
                title = "Startscherm en snelle blik",
                description = "Torchlight houdt je klok, komende afspraken, notificatiebadges en belangrijkste apps zichtbaar vanaf het startscherm.",
                highlights = listOf(
                    "Tik op de klok om alarmen en timers te openen.",
                    "Rode sterbadges betekenen dat die app ongelezen meldingen heeft.",
                    "De onderste voorbeeldrij is je snelste route naar dagelijkse apps.",
                ),
                actionHint = "Begin hier: kijk, start en ga verder.",
                preview = WalkthroughPreviewKind.HOME,
                accentColor = Color(0xFF5EA8FF),
            ),
            WalkthroughStep(
                title = "App-lade, zoeken en panelen",
                description = "Veeg omhoog vanaf de onderste balk om de lade te openen. Favorieten, Alles, Recent en Werk blijven een veeg verwijderd, en zoeken wordt smaller terwijl je typt.",
                highlights = listOf(
                    "Veeg over de panellabels om zijwaarts te bewegen.",
                    "Typen filtert op het begin van appnamen in plaats van op vage zoekresultaten.",
                    "De lade kan volledig uitklappen wanneer je de hele lijst nodig hebt.",
                ),
                actionHint = "Veeg omhoog en typ daarna een paar letters om direct naar een app te springen.",
                preview = WalkthroughPreviewKind.DRAWER,
                accentColor = Color(0xFF7B88FF),
            ),
            WalkthroughStep(
                title = "Meldingenhub en snelle acties",
                description = "Veeg naar de Meldingenhub om live meldingen af te handelen zonder de Classic-achtige flow te verliezen.",
                highlights = listOf(
                    "Tik op een kaart om hem te openen, of veeg voor antwoorden en wissen.",
                    "Gegroepeerde meldingen kunnen samen inklappen of worden gewist wanneer dat is ingeschakeld.",
                    "Vastgezette en gesnoozde meldingen blijven beheersbaar in plaats van luidruchtig.",
                ),
                actionHint = "Zie de hub als je triagescherm: openen, antwoorden, snoozen, wissen.",
                preview = WalkthroughPreviewKind.HUB,
                accentColor = Color(0xFF63C5A1),
            ),
            WalkthroughStep(
                title = "Mappen en opnieuw ordenen",
                description = "Ga naar de ordenmodus om de lade te organiseren. Sleep een app op een andere om een map te maken, verplaats apps erin of eruit en hernoem mappen via het mapmenu.",
                highlights = listOf(
                    "Houd een app ingedrukt om te beginnen met slepen.",
                    "Houd een map vast voor hernoemen, herschikken en mapacties.",
                    "Open een map en houd een app daarin vast om hem weer naar buiten te halen.",
                ),
                actionHint = "Als je het kunt slepen, kun je het ook reorganiseren.",
                preview = WalkthroughPreviewKind.FOLDERS,
                accentColor = Color(0xFFFFB15A),
            ),
            WalkthroughStep(
                title = "Maak Torchlight van jou",
                description = "Lettertypen, 24-uurs klok, kalenderregels, achtergrondsnede, iconstijl, geluidsprofielen en gebaren staan allemaal in de launcherinstellingen.",
                highlights = listOf(
                    "Houd lang ingedrukt of gebruik het menu rechtsboven om Launcherinstellingen te openen.",
                    "Je kunt de visuele stijl afstellen zonder de kernlayout te veranderen.",
                    "De meeste belangrijke gedragingen hebben een instelling in plaats van hardcoded te zijn.",
                ),
                actionHint = "Zodra de setup klaar is, voel je in twee minuten instellingen al dat het persoonlijk wordt.",
                preview = WalkthroughPreviewKind.CUSTOMIZE,
                accentColor = Color(0xFFE38BFF),
            ),
        )
        AppLanguage.ITALIAN -> listOf(
            WalkthroughStep(
                title = "Schermata iniziale e colpo d'occhio",
                description = "Torchlight mantiene visibili dalla schermata iniziale l'orologio, i prossimi eventi, i badge di notifica e le app piu importanti.",
                highlights = listOf(
                    "Tocca l'orologio per aprire sveglie e timer.",
                    "I badge rossi con la stella indicano che quell'app ha notifiche non lette.",
                    "La riga di anteprima in basso e il percorso piu rapido verso le app di tutti i giorni.",
                ),
                actionHint = "Inizia qui: guarda, avvia e vai avanti.",
                preview = WalkthroughPreviewKind.HOME,
                accentColor = Color(0xFF5EA8FF),
            ),
            WalkthroughStep(
                title = "Cassetto app, ricerca e pannelli",
                description = "Scorri verso l'alto dalla barra inferiore per aprire il cassetto. Preferiti, Tutte, Recenti e Lavoro restano a un solo gesto, e la ricerca si restringe mentre digiti.",
                highlights = listOf(
                    "Scorri sui nomi dei pannelli per muoverti lateralmente.",
                    "La digitazione filtra dall'inizio dei nomi app invece di usare una ricerca vaga.",
                    "Il cassetto puo espandersi completamente quando ti serve l'elenco intero.",
                ),
                actionHint = "Scorri in alto, poi digita qualche lettera per saltare subito a un'app.",
                preview = WalkthroughPreviewKind.DRAWER,
                accentColor = Color(0xFF7B88FF),
            ),
            WalkthroughStep(
                title = "Hub notifiche e azioni rapide",
                description = "Scorri fino all'Hub notifiche per gestire le notifiche in tempo reale senza perdere il flusso in stile Classic.",
                highlights = listOf(
                    "Tocca una scheda per aprirla, oppure scorri tra risposta e cancella.",
                    "Le notifiche raggruppate possono comprimersi o cancellarsi insieme quando e attivo.",
                    "Le notifiche fissate e posticipate restano gestibili invece di diventare rumorose.",
                ),
                actionHint = "Pensa all'Hub come al tuo schermo di triage: apri, rispondi, posticipa, cancella.",
                preview = WalkthroughPreviewKind.HUB,
                accentColor = Color(0xFF63C5A1),
            ),
            WalkthroughStep(
                title = "Cartelle e riordino",
                description = "Entra in modalita riordino per organizzare il cassetto. Trascina un'app sopra un'altra per creare una cartella, sposta le app dentro o fuori e rinomina le cartelle dal menu cartella.",
                highlights = listOf(
                    "Tieni premuta un'app per iniziare a trascinarla.",
                    "Tieni premuta una cartella per rinominare, riordinare e usare le azioni cartella.",
                    "Apri una cartella e tieni premuta un'app al suo interno per riportarla fuori.",
                ),
                actionHint = "Se puoi trascinarlo, puoi anche riorganizzarlo.",
                preview = WalkthroughPreviewKind.FOLDERS,
                accentColor = Color(0xFFFFB15A),
            ),
            WalkthroughStep(
                title = "Rendi Torchlight tuo",
                description = "Font, orologio a 24 ore, righe calendario, ritaglio sfondo, stile icone, profili audio e gesti vivono tutti nelle impostazioni del launcher.",
                highlights = listOf(
                    "Tieni premuto o usa il menu in alto a destra per aprire le impostazioni launcher.",
                    "Puoi regolare lo stile visivo senza cambiare il layout di base.",
                    "La maggior parte dei comportamenti principali ha un'impostazione invece di essere fissata nel codice.",
                ),
                actionHint = "Quando la configurazione e finita, bastano due minuti nelle impostazioni per farlo sembrare davvero tuo.",
                preview = WalkthroughPreviewKind.CUSTOMIZE,
                accentColor = Color(0xFFE38BFF),
            ),
        )
        AppLanguage.SPANISH -> listOf(
            WalkthroughStep(
                title = "Pantalla de inicio y vista rapida",
                description = "Torchlight mantiene visibles desde la pantalla de inicio el reloj, los proximos eventos, las insignias de notificacion y tus apps mas importantes.",
                highlights = listOf(
                    "Toca el reloj para abrir alarmas y temporizadores.",
                    "Las insignias rojas con estrella significan que esa app tiene notificaciones sin leer.",
                    "La fila de vista previa inferior es tu camino mas rapido hacia las apps diarias.",
                ),
                actionHint = "Empieza aqui: mira, abre y sigue adelante.",
                preview = WalkthroughPreviewKind.HOME,
                accentColor = Color(0xFF5EA8FF),
            ),
            WalkthroughStep(
                title = "Cajon de apps, busqueda y paneles",
                description = "Desliza hacia arriba desde la banda inferior para abrir el cajon. Favoritos, Todo, Recientes y Trabajo estan a un gesto, y la busqueda se reduce mientras escribes.",
                highlights = listOf(
                    "Desliza sobre las etiquetas de los paneles para moverte de lado a lado.",
                    "Al escribir se filtra por el inicio del nombre de la app en lugar de una busqueda difusa.",
                    "El cajon puede expandirse por completo cuando necesitas la lista entera.",
                ),
                actionHint = "Desliza hacia arriba y escribe unas letras para saltar directo a una app.",
                preview = WalkthroughPreviewKind.DRAWER,
                accentColor = Color(0xFF7B88FF),
            ),
            WalkthroughStep(
                title = "Hub de notificaciones y acciones rapidas",
                description = "Desliza hasta el Hub de notificaciones para gestionar notificaciones en vivo sin perder el flujo estilo Classic.",
                highlights = listOf(
                    "Toca una tarjeta para abrirla o desliza por responder y borrar.",
                    "Las notificaciones agrupadas pueden contraerse o borrarse juntas cuando esta activado.",
                    "Las notificaciones fijadas y pospuestas se mantienen manejables en lugar de volverse ruidosas.",
                ),
                actionHint = "Piensa en el Hub como tu pantalla de triaje: abrir, responder, posponer, borrar.",
                preview = WalkthroughPreviewKind.HUB,
                accentColor = Color(0xFF63C5A1),
            ),
            WalkthroughStep(
                title = "Carpetas y reorganizacion",
                description = "Entra en modo reorganizacion para ordenar el cajon. Arrastra una app sobre otra para crear una carpeta, mueve apps dentro o fuera y renombra carpetas desde el menu de carpeta.",
                highlights = listOf(
                    "Mantén pulsada una app para empezar a arrastrarla.",
                    "Mantén pulsada una carpeta para renombrar, reordenar y usar acciones de carpeta.",
                    "Abre una carpeta y mantén pulsada una app dentro para volver a sacarla.",
                ),
                actionHint = "Si puedes arrastrarlo, puedes reorganizarlo.",
                preview = WalkthroughPreviewKind.FOLDERS,
                accentColor = Color(0xFFFFB15A),
            ),
            WalkthroughStep(
                title = "Haz que Torchlight sea tuyo",
                description = "Fuentes, reloj de 24 horas, lineas del calendario, recorte del fondo, estilo de iconos, perfiles de sonido y gestos viven en los ajustes del launcher.",
                highlights = listOf(
                    "Mantén pulsado o usa el menu superior derecho para abrir Ajustes del launcher.",
                    "Puedes ajustar el estilo visual sin cambiar la disposicion base.",
                    "La mayoria de los comportamientos importantes tienen un ajuste en lugar de estar fijados.",
                ),
                actionHint = "Cuando termines la configuracion, dos minutos en Ajustes hacen que ya se sienta personal.",
                preview = WalkthroughPreviewKind.CUSTOMIZE,
                accentColor = Color(0xFFE38BFF),
            ),
        )
        AppLanguage.KOREAN -> listOf(
            WalkthroughStep(
                title = "홈 화면과 빠른 확인",
                description = "Torchlight는 홈 화면에서 시계, 예정된 일정, 알림 배지, 그리고 가장 중요한 앱을 바로 볼 수 있게 유지합니다.",
                highlights = listOf(
                    "시계를 탭하면 알람과 타이머를 엽니다.",
                    "빨간 별 배지는 그 앱에 읽지 않은 알림이 있다는 뜻입니다.",
                    "하단 미리보기 줄은 자주 쓰는 앱으로 가는 가장 빠른 길입니다.",
                ),
                actionHint = "여기서 시작하세요. 보고, 실행하고, 바로 이동하면 됩니다.",
                preview = WalkthroughPreviewKind.HOME,
                accentColor = Color(0xFF5EA8FF),
            ),
            WalkthroughStep(
                title = "앱 서랍, 검색, 패널",
                description = "아래쪽 바를 위로 스와이프하면 서랍이 열립니다. 즐겨찾기, 전체, 최근, 업무 패널은 한 번의 스와이프로 이동할 수 있고, 입력할수록 검색 결과가 좁혀집니다.",
                highlights = listOf(
                    "패널 라벨을 좌우로 스와이프해 옆 패널로 이동하세요.",
                    "검색은 흐릿한 매칭이 아니라 앱 이름의 시작 부분 기준으로 필터링됩니다.",
                    "전체 목록이 필요하면 서랍을 완전히 확장할 수 있습니다.",
                ),
                actionHint = "위로 스와이프한 뒤 몇 글자만 입력하면 원하는 앱으로 바로 이동할 수 있습니다.",
                preview = WalkthroughPreviewKind.DRAWER,
                accentColor = Color(0xFF7B88FF),
            ),
            WalkthroughStep(
                title = "알림 허브와 빠른 동작",
                description = "Classic 스타일의 흐름을 유지하면서 실시간 알림을 처리하려면 알림 허브로 스와이프하세요.",
                highlights = listOf(
                    "카드를 탭해 열거나, 스와이프해서 답장과 지우기 동작을 사용하세요.",
                    "그룹 알림은 설정 시 함께 접거나 함께 지울 수 있습니다.",
                    "고정되거나 다시 알림 설정된 알림도 시끄럽지 않게 관리할 수 있습니다.",
                ),
                actionHint = "허브를 분류 화면처럼 생각하세요. 열기, 답장, 다시 알림, 지우기.",
                preview = WalkthroughPreviewKind.HUB,
                accentColor = Color(0xFF63C5A1),
            ),
            WalkthroughStep(
                title = "폴더와 재정렬",
                description = "서랍을 정리하려면 재정렬 모드로 들어가세요. 앱 하나를 다른 앱 위로 끌어 폴더를 만들고, 앱을 넣거나 빼고, 폴더 메뉴에서 이름을 바꿀 수 있습니다.",
                highlights = listOf(
                    "앱을 길게 눌러 드래그를 시작하세요.",
                    "폴더를 길게 눌러 이름 변경, 재정렬, 폴더 동작을 사용하세요.",
                    "폴더를 열고 안쪽 앱을 길게 눌러 다시 밖으로 꺼낼 수 있습니다.",
                ),
                actionHint = "끌 수 있다면 다시 정리할 수도 있습니다.",
                preview = WalkthroughPreviewKind.FOLDERS,
                accentColor = Color(0xFFFFB15A),
            ),
            WalkthroughStep(
                title = "Torchlight를 나답게 만들기",
                description = "글꼴, 24시간 시계, 캘린더 줄 수, 배경화면 크롭, 아이콘 스타일, 사운드 프로필, 제스처는 모두 런처 설정에 있습니다.",
                highlights = listOf(
                    "길게 누르거나 오른쪽 위 메뉴를 사용해 런처 설정을 여세요.",
                    "기본 레이아웃을 바꾸지 않고도 시각 스타일을 조정할 수 있습니다.",
                    "주요 동작 대부분은 고정된 방식이 아니라 설정으로 바꿀 수 있습니다.",
                ),
                actionHint = "설정이 끝나면 Settings에서 2분만 손보아도 금방 내 폰처럼 느껴집니다.",
                preview = WalkthroughPreviewKind.CUSTOMIZE,
                accentColor = Color(0xFFE38BFF),
            ),
        )
    }
}

private fun defaultLauncherSoundPresets(): List<LauncherSoundPreset> {
    return listOf(
        LauncherSoundPreset(
            name = "Normal",
            mode = SoundProfile.NORMAL,
            alertVolume = LauncherAlertVolumeLevel.MEDIUM,
        ),
        LauncherSoundPreset(
            name = "Loud",
            mode = SoundProfile.NORMAL,
            alertVolume = LauncherAlertVolumeLevel.MAX,
        ),
        LauncherSoundPreset(
            name = "Medium",
            mode = SoundProfile.NORMAL,
            alertVolume = LauncherAlertVolumeLevel.HIGH,
        ),
        LauncherSoundPreset(
            name = "Vibrate Only",
            mode = SoundProfile.VIBRATE,
            alertVolume = LauncherAlertVolumeLevel.MEDIUM,
        ),
        LauncherSoundPreset(
            name = "Silent",
            mode = SoundProfile.SILENT,
            alertVolume = LauncherAlertVolumeLevel.MEDIUM,
        ),
    )
}

private fun sanitizeLauncherSoundPreset(
    preset: LauncherSoundPreset,
    fallback: LauncherSoundPreset,
): LauncherSoundPreset {
    val sanitizedName = preset.name
        .trim()
        .take(24)
        .ifBlank { fallback.name }
    return preset.copy(name = sanitizedName)
}

private fun sanitizeLauncherSoundPresets(
    presets: List<LauncherSoundPreset>,
): List<LauncherSoundPreset> {
    val defaults = defaultLauncherSoundPresets()
    return defaults.mapIndexed { index, fallback ->
        sanitizeLauncherSoundPreset(
            preset = presets.getOrNull(index) ?: fallback,
            fallback = fallback,
        )
    }
}

private fun soundProfileLabel(profile: SoundProfile): String {
    return when (profile) {
        SoundProfile.NORMAL -> "Ring"
        SoundProfile.VIBRATE -> "Vibrate"
        SoundProfile.SILENT -> "Silent"
    }
}

private fun launcherSoundPresetSummary(preset: LauncherSoundPreset): String {
    return if (preset.mode == SoundProfile.NORMAL) {
        "${soundProfileLabel(preset.mode)} • ${preset.alertVolume.label}"
    } else {
        soundProfileLabel(preset.mode)
    }
}

private fun soundProfileIcon(profile: SoundProfile): androidx.compose.ui.graphics.vector.ImageVector {
    return when (profile) {
        SoundProfile.NORMAL -> Icons.Default.VolumeUp
        SoundProfile.VIBRATE -> Icons.Default.Vibration
        SoundProfile.SILENT -> Icons.Default.NotificationsOff
    }
}

@Composable
fun LauncherRoot(
    viewModel: LauncherViewModel,
    homeResetToken: Int = 0,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    val settingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    val systemFontOptions = remember { readSystemFontOptions() }
    val appWidgetManager = remember(context) { AppWidgetManager.getInstance(context.applicationContext) }
    val appWidgetHost = remember(context) {
        AppWidgetHost(context.applicationContext, TORCHLIGHT_APPWIDGET_HOST_ID)
    }
    var appLanguageKey by rememberSaveable { mutableStateOf(readAppLanguageSetting(context)) }
    val selectedAppLanguage = remember(appLanguageKey) {
        AppLanguage.entries.firstOrNull { language -> language.key == appLanguageKey }
    }
    val effectiveAppLanguage = remember(selectedAppLanguage) {
        selectedAppLanguage ?: detectSupportedAppLanguage(Locale.getDefault())
    }
    val walkthroughSteps = remember(effectiveAppLanguage) {
        walkthroughSteps(effectiveAppLanguage)
    }
    val appLanguageSelectionLabel = selectedAppLanguage?.label ?: effectiveAppLanguage.label

    var showFavoritesSection by rememberSaveable { mutableStateOf(readShowFavoritesSectionSetting(context)) }
    var showRecentSection by rememberSaveable { mutableStateOf(readShowRecentsSectionSetting(context)) }
    var showWorkSection by rememberSaveable { mutableStateOf(readShowWorkSectionSetting(context)) }
    var sortFavoritesAlphabetically by rememberSaveable { mutableStateOf(readSortFavoritesAlphabeticallySetting(context)) }
    var sortAllAlphabetically by rememberSaveable { mutableStateOf(readSortAllAlphabeticallySetting(context)) }
    var sortWorkAlphabetically by rememberSaveable { mutableStateOf(readSortWorkAlphabeticallySetting(context)) }
    var previewSlotCount by rememberSaveable { mutableIntStateOf(readPreviewSlotCountSetting(context)) }
    var homeDrawerRestingRows by rememberSaveable {
        mutableIntStateOf(readHomeDrawerRestingRowsSetting(context))
    }
    var drawerProgress by rememberSaveable { mutableFloatStateOf(0f) }
    var drawerRestingProgress by remember { mutableFloatStateOf(0f) }
    var allDrawerEditMode by rememberSaveable { mutableStateOf(false) }
    var showAllDrawerSearch by rememberSaveable { mutableStateOf(false) }
    var selectedPanelId by rememberSaveable { mutableStateOf(ALL_PANEL_ID) }
    var drawerAnimationJob by remember { mutableStateOf<Job?>(null) }
    var drawerAnimationTarget by remember { mutableStateOf<Float?>(null) }
    var isDrawerUserDragging by remember { mutableStateOf(false) }
    val pendingDrawerDragProgress = remember { AtomicReference<Float?>(null) }
    val drawerDragFrameJob = remember { AtomicReference<Job?>(null) }

    fun flushDrawerDragProgress() {
        pendingDrawerDragProgress.getAndSet(null)?.let { pendingProgress ->
            drawerProgress = pendingProgress.coerceIn(0f, 1f)
        }
    }

    fun stopDrawerDragFrameUpdates(flush: Boolean) {
        if (flush) {
            flushDrawerDragProgress()
        } else {
            pendingDrawerDragProgress.set(null)
        }
        drawerDragFrameJob.getAndSet(null)?.cancel()
    }

    fun setDrawerProgressOnNextFrame(progress: Float) {
        pendingDrawerDragProgress.set(progress.coerceIn(0f, 1f))
        if (drawerDragFrameJob.get()?.isActive == true) return

        val job = scope.launch {
            while (isActive) {
                withFrameNanos { }
                val nextProgress = pendingDrawerDragProgress.getAndSet(null) ?: break
                if ((drawerProgress - nextProgress).absoluteValue > 0.0005f) {
                    drawerProgress = nextProgress
                }
            }
        }
        drawerDragFrameJob.set(job)
        job.invokeOnCompletion {
            drawerDragFrameJob.compareAndSet(job, null)
        }
    }

    var drawerPanels by remember { mutableStateOf(readDrawerPanels(context)) }
    val visiblePanels = remember(showFavoritesSection, showRecentSection, showWorkSection, drawerPanels, effectiveAppLanguage) {
        buildList {
            if (showFavoritesSection) add(builtInDrawerPanelSpec(TrayCategory.FAVORITES, effectiveAppLanguage))
            add(builtInDrawerPanelSpec(TrayCategory.ALL, effectiveAppLanguage))
            drawerPanels.filterNot { it.hidden }.forEach { panel ->
                add(panel.toDrawerPanelSpec())
            }
            if (showRecentSection) add(builtInDrawerPanelSpec(TrayCategory.RECENT, effectiveAppLanguage))
            if (showWorkSection) add(builtInDrawerPanelSpec(TrayCategory.WORK, effectiveAppLanguage))
        }
    }
    val allCategoryPage = remember(visiblePanels) {
        visiblePanels.indexOfFirst { it.id == ALL_PANEL_ID }.coerceAtLeast(0)
    }
    // Virtual pager for infinite category scrolling
    val categoryVirtualCount = 10_000
    val categoryVirtualStart = remember(visiblePanels) {
        val n = visiblePanels.size.coerceAtLeast(1)
        val realAll = visiblePanels.indexOfFirst { it.id == ALL_PANEL_ID }.coerceAtLeast(0)
        (categoryVirtualCount / 2 / n) * n + realAll
    }
    val pagerState = rememberPagerState(
        initialPage = categoryVirtualStart,
        pageCount = { categoryVirtualCount },
    )
    var widgetPageEnabled by rememberSaveable {
        mutableStateOf(readWidgetPageEnabledSetting(context))
    }
    val homePagerState = rememberPagerState(
        initialPage = 1,
        pageCount = { if (widgetPageEnabled) 3 else 2 },
    )
    fun realCategoryIndex(virtualPage: Int = pagerState.currentPage): Int {
        val n = visiblePanels.size.coerceAtLeast(1)
        return ((virtualPage % n) + n) % n
    }
    fun nearestVirtualPage(realTarget: Int): Int {
        val n = visiblePanels.size.coerceAtLeast(1)
        val cur = pagerState.currentPage
        val base = (cur / n) * n + realTarget
        return when {
            base - cur > n / 2 -> base - n
            cur - base > n / 2 -> base + n
            else -> base
        }
    }
    val rootFocusRequester = remember { FocusRequester() }
    val hubFocusRequester = remember { FocusRequester() }

    var contextMenuState by remember { mutableStateOf<AppContextMenuState?>(null) }
    var customIconPickerApp by remember { mutableStateOf<LaunchableApp?>(null) }
    var wallpaperMenuOpen by rememberSaveable { mutableStateOf(false) }
    var soundProfile by remember { mutableStateOf(currentSoundProfile(context)) }
    var isDefaultLauncher by remember { mutableStateOf(isDefaultHomeApp(context)) }
    var hasNotificationAccess by remember { mutableStateOf(isNotificationAccessGranted(context)) }
    var hasCalendarPermission by remember { mutableStateOf(hasCalendarReadPermission(context)) }
    var hasSoundPolicyPermission by remember { mutableStateOf(hasNotificationPolicyAccess(context)) }
    var showSetupDialog by rememberSaveable { mutableStateOf(false) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var showLauncherSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var showFeedbackDialog by rememberSaveable { mutableStateOf(false) }
    var showReleaseNotesDialog by rememberSaveable { mutableStateOf(false) }
    var showResetSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var submittingFeedback by rememberSaveable { mutableStateOf(false) }
    var releaseNotesLoading by rememberSaveable { mutableStateOf(false) }
    var releaseNotesErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingReleaseNotesPrompt by rememberSaveable { mutableStateOf(false) }
    val shouldStartFeatureTourAfterSetup = remember { !readWalkthroughCompletedSetting(context) }
    var pendingFeatureTourAfterSetup by rememberSaveable { mutableStateOf(shouldStartFeatureTourAfterSetup) }
    var showWalkthroughDialog by rememberSaveable { mutableStateOf(false) }
    var resumeSetupAfterWalkthrough by rememberSaveable { mutableStateOf(false) }
    var groupHubByApp by rememberSaveable { mutableStateOf(readHubGroupByAppSetting(context)) }
    var isHubEnabled by rememberSaveable { mutableStateOf(readHubEnabledSetting(context)) }
    var classicHubStyleEnabled by rememberSaveable { mutableStateOf(readHubClassicStyleSetting(context)) }
    var launcherModePresetKey by rememberSaveable { mutableStateOf(readLauncherModePresetSetting(context)?.key) }
    var showHubSnoozed by rememberSaveable { mutableStateOf(readHubShowSnoozedSetting(context)) }
    var hubLeftSwipeAction by rememberSaveable { mutableStateOf(readHubLeftSwipeActionSetting(context)) }
    var hubRightSwipeAction by rememberSaveable { mutableStateOf(readHubRightSwipeActionSetting(context)) }
    var hubSwipeSplitPercent by rememberSaveable { mutableIntStateOf(readHubSwipeSplitPercentSetting(context)) }
    var showSetupReminders by rememberSaveable { mutableStateOf(readSetupRemindersSetting(context)) }
    var reduceMotion by rememberSaveable { mutableStateOf(readReduceMotionSetting(context)) }
    var launcherSoundPresets by remember { mutableStateOf(readLauncherSoundPresets(context)) }
    var showIconRectangles by rememberSaveable { mutableStateOf(readShowIconRectanglesSetting(context)) }
    var use24HourClock by rememberSaveable { mutableStateOf(readUse24HourClockSetting(context)) }
    var calendarPreviewLineCount by rememberSaveable {
        mutableIntStateOf(readCalendarPreviewLineCountSetting(context))
    }
    var selectedSystemFontPath by rememberSaveable { mutableStateOf(readSystemFontPathSetting(context)) }
    var launcherDpiScalePercent by rememberSaveable {
        mutableIntStateOf(readLauncherDpiScalePercentSetting(context))
    }
    var deviceLayoutProfileKey by rememberSaveable { mutableStateOf(readDeviceLayoutProfileKeySetting(context)) }
    var guidedSetupConfirmed by rememberSaveable { mutableStateOf(readGuidedSetupConfirmedSetting(context)) }
    var wallpaperAutoScale by rememberSaveable { mutableStateOf(readWallpaperAutoScaleSetting(context)) }
    var keyboardHoldShortcutsEnabled by rememberSaveable {
        mutableStateOf(readKeyboardHoldShortcutsEnabledSetting(context))
    }
    var activeIconPackSelection by rememberSaveable { mutableStateOf(readActiveIconPackPackage(context)) }
    var iconPackRefreshToken by remember { mutableIntStateOf(0) }
    var iconPacksLoaded by remember { mutableStateOf(false) }
    var installedIconPacks by remember { mutableStateOf(emptyList<InstalledIconPack>()) }
    var importedIconPack by remember { mutableStateOf(readImportedIconPack(context)) }
    val bundledIconPacks = remember { BUNDLED_ICON_PACKS }
    val bundledIconPackIds = remember(bundledIconPacks) {
        bundledIconPacks.map { it.id }.toSet()
    }
    val bundledIconPacksById = remember(bundledIconPacks) {
        bundledIconPacks.associateBy { it.id }
    }
    var activeIconPackMap by remember { mutableStateOf(emptyMap<String, String>()) }
    var customIconOverrides by remember { mutableStateOf(readCustomIconMap(context)) }
    LaunchedEffect(context, iconPackRefreshToken) {
        installedIconPacks = withContext(Dispatchers.IO) {
            queryInstalledIconPacks(context)
        }
        importedIconPack = withContext(Dispatchers.IO) {
            readImportedIconPack(context)
        }
        iconPacksLoaded = true
    }
    val installedIconPackPackages = remember(installedIconPacks) {
        installedIconPacks.map { it.packageName }.toSet()
    }
    LaunchedEffect(activeIconPackSelection, installedIconPackPackages, importedIconPack) {
        if (!iconPacksLoaded) return@LaunchedEffect
        val sanitized = when {
            activeIconPackSelection.isNullOrBlank() -> null
            activeIconPackSelection == IMPORTED_ICON_PACK_SELECTION && importedIconPack != null -> activeIconPackSelection
            bundledIconPackSelectionId(activeIconPackSelection) in bundledIconPackIds -> activeIconPackSelection
            installedIconPackSelectionPackageName(activeIconPackSelection) in installedIconPackPackages -> activeIconPackSelection
            else -> null
        }
        if (sanitized != activeIconPackSelection) {
            activeIconPackSelection = sanitized
            writeActiveIconPackPackage(context, sanitized)
        }
    }
    LaunchedEffect(context, activeIconPackSelection, importedIconPack, iconPackRefreshToken) {
        activeIconPackMap = withContext(Dispatchers.IO) {
            val installedPackageName = installedIconPackSelectionPackageName(activeIconPackSelection)
            val bundledPack = bundledIconPackSelectionId(activeIconPackSelection)
                ?.let { bundledId -> bundledIconPacksById[bundledId] }
            when {
                activeIconPackSelection == IMPORTED_ICON_PACK_SELECTION -> importedIconPack?.iconMap.orEmpty()
                bundledPack != null -> readBundledIconPackMap(
                    context = context,
                    bundledIconPack = bundledPack,
                )
                installedPackageName != null -> readInstalledIconPackMap(
                    context = context,
                    iconPackPackageName = installedPackageName,
                )
                else -> emptyMap()
            }
        }
        APP_ICON_CACHE.evictAll()
        APP_ICON_RELOAD_GENERATION.intValue += 1
    }
    val launcherFontFamily = remember(selectedSystemFontPath) {
        selectedSystemFontPath
            ?.takeIf { it.isNotBlank() }
            ?.let(::loadSystemFontFamily)
    }
    val selectedSystemFontLabel = remember(selectedSystemFontPath, systemFontOptions) {
        selectedSystemFontPath
            ?.takeIf { it.isNotBlank() }
            ?.let { selectedPath ->
                systemFontOptions.firstOrNull { option -> option.path == selectedPath }?.label
                    ?: selectedPath.substringAfterLast('/').substringBeforeLast('.')
            }
            ?: "System default"
    }
    val baseLauncherDensityDpi = remember(context) {
        context.resources.displayMetrics.densityDpi.coerceAtLeast(160)
    }
    val launcherDpiOptionLabels = remember(baseLauncherDensityDpi) {
        LAUNCHER_DPI_SCALE_OPTIONS.map { percent ->
            formatLauncherDpiOptionLabel(
                baseDensityDpi = baseLauncherDensityDpi,
                scalePercent = percent,
            ) to percent
        }
    }
    val selectedLauncherDpiLabel = remember(baseLauncherDensityDpi, launcherDpiScalePercent) {
        val effectiveDpi = (baseLauncherDensityDpi * (launcherDpiScalePercent / 100f)).roundToInt()
        "$effectiveDpi dpi · $launcherDpiScalePercent%"
    }
    val selectedDeviceLayoutProfile = remember(deviceLayoutProfileKey) {
        DeviceLayoutProfile.entries.firstOrNull { profile -> profile.key == deviceLayoutProfileKey }
    }
    val selectedDeviceLayoutLabel = when (selectedDeviceLayoutProfile) {
        DeviceLayoutProfile.COMPACT_KEYBOARD -> "Compact · 85%"
        DeviceLayoutProfile.STANDARD -> "Standard · 100%"
        null -> "Choose layout"
    }
    val selectedLauncherModePreset = remember(
        launcherModePresetKey,
        isHubEnabled,
        classicHubStyleEnabled,
        activeIconPackSelection,
        groupHubByApp,
        homeDrawerRestingRows,
        showFavoritesSection,
        showRecentSection,
        showWorkSection,
    ) {
        LauncherModePreset.entries.firstOrNull { preset -> preset.key == launcherModePresetKey }
            ?: inferLauncherModePreset(
                isHubEnabled = isHubEnabled,
                classicHubStyleEnabled = classicHubStyleEnabled,
                activeIconPackSelection = activeIconPackSelection,
                groupHubByApp = groupHubByApp,
                homeDrawerRestingRows = homeDrawerRestingRows,
                showFavoritesSection = showFavoritesSection,
                showRecentSection = showRecentSection,
                showWorkSection = showWorkSection,
            )
    }
    val selectedIconPackLabel = remember(
        activeIconPackSelection,
        bundledIconPacksById,
        installedIconPacks,
        importedIconPack,
    ) {
        when {
            activeIconPackSelection.isNullOrBlank() -> "None"
            activeIconPackSelection == IMPORTED_ICON_PACK_SELECTION -> importedIconPack?.label?.let { "$it (Imported)" } ?: "None"
            bundledIconPackSelectionId(activeIconPackSelection) != null -> bundledIconPackSelectionId(activeIconPackSelection)
                ?.let { bundledId -> bundledIconPacksById[bundledId]?.label }
                ?: "None"
            else -> installedIconPackSelectionPackageName(activeIconPackSelection)
                ?.let { packageName ->
                    installedIconPacks.firstOrNull { it.packageName == packageName }?.label
                }
                ?: "None"
        }
    }
    val iconPackOptions = remember(bundledIconPacks, installedIconPacks, importedIconPack) {
        buildList {
            add("None" to null)
            bundledIconPacks.forEach { iconPack ->
                add(iconPack.label to bundledIconPackSelection(iconPack.id))
            }
            installedIconPacks.forEach { iconPack ->
                add(iconPack.label to installedIconPackSelection(iconPack.packageName))
            }
            importedIconPack?.let { imported ->
                add("${imported.label} (Imported)" to IMPORTED_ICON_PACK_SELECTION)
            }
        }
    }
    var manualWorkPackages by remember { mutableStateOf(readManualWorkPackages(context)) }
    var drawerAppOrder by remember { mutableStateOf(readDrawerAppOrder(context)) }
    var pinnedAllAppOrder by remember { mutableStateOf(readPinnedAllAppOrder(context)) }
    var pinnedFavoriteAppOrder by remember { mutableStateOf(readPinnedFavoritesAppOrder(context)) }
    var pinnedRecentAppOrder by remember { mutableStateOf(readPinnedRecentAppOrder(context)) }
    var pinnedWorkAppOrder by remember { mutableStateOf(readPinnedWorkAppOrder(context)) }
    var allDrawerEditTargetPackageName by remember { mutableStateOf<String?>(null) }
    var keyboardHoldShortcutMap by remember { mutableStateOf(readKeyboardHoldShortcutMap(context)) }
    var drawerFolders by remember { mutableStateOf(readDrawerFolders(context)) }
    var wallpaperRefreshKey by remember { mutableIntStateOf(0) }
    var fontPickerOpen by rememberSaveable { mutableStateOf(false) }
    var drawerFolderEditorState by remember { mutableStateOf<DrawerFolderEditorState?>(null) }
    var drawerFolderPendingDeleteName by remember { mutableStateOf<String?>(null) }
    var drawerPanelEditorState by remember { mutableStateOf<DrawerPanelEditorState?>(null) }
    var drawerPanelPendingDeleteName by remember { mutableStateOf<String?>(null) }
    var appLanguagePickerOpen by rememberSaveable { mutableStateOf(false) }
    var deviceLayoutPickerOpen by rememberSaveable { mutableStateOf(false) }
    var homeWidgetId by rememberSaveable { mutableIntStateOf(readHomeWidgetIdSetting(context)) }
    var homeWidgetWidthPercent by rememberSaveable {
        mutableIntStateOf(readHomeWidgetWidthPercentSetting(context))
    }
    var homeWidgetHeightOverrideDp by rememberSaveable {
        mutableIntStateOf(readHomeWidgetHeightDpSetting(context))
    }
    var widgetPageWidgetIds by remember {
        mutableStateOf(readWidgetPageIdsSetting(context))
    }
    var widgetPageSizes by remember {
        mutableStateOf(readWidgetPageSizesSetting(context))
    }
    var pendingHomeWidgetId by remember { mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID) }
    var pendingWidgetPageSelection by remember { mutableStateOf(false) }
    val homeWidgetInfo = remember(homeWidgetId) {
        homeWidgetId
            .takeIf { it != AppWidgetManager.INVALID_APPWIDGET_ID }
            ?.let(appWidgetManager::getAppWidgetInfo)
    }
    val homeWidgetLabel = remember(homeWidgetInfo, context) {
        homeWidgetInfo
            ?.loadLabel(context.packageManager)
            ?.toString()
            ?.takeIf { it.isNotBlank() }
    }
    val homeWidgetPreferredHeightDp = remember(homeWidgetInfo) {
        (homeWidgetInfo?.minHeight ?: HOME_WIDGET_MIN_HEIGHT.value.roundToInt())
            .coerceIn(
                HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
                HOME_WIDGET_MAX_HEIGHT.value.roundToInt(),
            )
    }
    val selectedHomeWidgetHeightDp = if (homeWidgetHeightOverrideDp == HOME_WIDGET_ADAPTIVE_HEIGHT_DP) {
        homeWidgetPreferredHeightDp
    } else {
        homeWidgetHeightOverrideDp.coerceIn(
            HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
            HOME_WIDGET_MAX_HEIGHT.value.roundToInt(),
        )
    }

    fun clearLauncherTextInputFocus() {
        keyboardController?.hide()
        focusManager.clearFocus(force = true)
        runCatching { rootFocusRequester.requestFocus() }
    }

    LaunchedEffect(effectiveAppLanguage.key) {
        Locale.setDefault(effectiveAppLanguage.locale)
    }

    fun setupRequirementsComplete(
        defaultLauncher: Boolean = isDefaultLauncher,
        notificationAccess: Boolean = hasNotificationAccess,
        calendarAccess: Boolean = hasCalendarPermission,
        soundPolicyAccess: Boolean = hasSoundPolicyPermission,
        appLanguageSelected: Boolean = selectedAppLanguage != null,
        deviceLayoutSelected: Boolean = selectedDeviceLayoutProfile != null,
        setupConfirmed: Boolean = guidedSetupConfirmed,
    ): Boolean {
        return notificationAccess &&
            calendarAccess &&
            soundPolicyAccess &&
            appLanguageSelected &&
            deviceLayoutSelected &&
            defaultLauncher &&
            setupConfirmed
    }

    fun setupPrerequisitesComplete(
        defaultLauncher: Boolean = isDefaultLauncher,
        notificationAccess: Boolean = hasNotificationAccess,
        calendarAccess: Boolean = hasCalendarPermission,
        soundPolicyAccess: Boolean = hasSoundPolicyPermission,
        appLanguageSelected: Boolean = selectedAppLanguage != null,
        deviceLayoutSelected: Boolean = selectedDeviceLayoutProfile != null,
    ): Boolean {
        return notificationAccess &&
            calendarAccess &&
            soundPolicyAccess &&
            appLanguageSelected &&
            deviceLayoutSelected &&
            defaultLauncher
    }

    fun updateSetupDialogState(
        defaultLauncher: Boolean = isDefaultLauncher,
        notificationAccess: Boolean = hasNotificationAccess,
        calendarAccess: Boolean = hasCalendarPermission,
        soundPolicyAccess: Boolean = hasSoundPolicyPermission,
        appLanguageSelected: Boolean = selectedAppLanguage != null,
        deviceLayoutSelected: Boolean = selectedDeviceLayoutProfile != null,
        setupConfirmed: Boolean = guidedSetupConfirmed,
    ) {
        val setupComplete = setupRequirementsComplete(
            defaultLauncher = defaultLauncher,
            notificationAccess = notificationAccess,
            calendarAccess = calendarAccess,
            soundPolicyAccess = soundPolicyAccess,
            appLanguageSelected = appLanguageSelected,
            deviceLayoutSelected = deviceLayoutSelected,
            setupConfirmed = setupConfirmed,
        )
        val setupNeeded = !setupComplete
        showSetupDialog = !showWalkthroughDialog &&
            showSetupReminders &&
            setupNeeded
        if (!setupNeeded && pendingFeatureTourAfterSetup && !showWalkthroughDialog) {
            pendingFeatureTourAfterSetup = false
            showSetupDialog = false
            showWalkthroughDialog = true
        }
    }

    fun finishGuidedSetup() {
        guidedSetupConfirmed = true
        writeGuidedSetupConfirmedSetting(context, true)
        updateSetupDialogState(setupConfirmed = true)
    }

    fun applyAppLanguage(language: AppLanguage) {
        appLanguageKey = language.key
        writeAppLanguageSetting(context, language.key)
        Locale.setDefault(language.locale)
        appLanguagePickerOpen = false
        updateSetupDialogState(
            appLanguageSelected = true,
            deviceLayoutSelected = selectedDeviceLayoutProfile != null,
        )
    }

    fun applyDeviceLayoutProfile(profile: DeviceLayoutProfile) {
        deviceLayoutProfileKey = profile.key
        writeDeviceLayoutProfileKeySetting(context, profile.key)
        launcherDpiScalePercent = profile.recommendedDpiScalePercent
        writeLauncherDpiScalePercentSetting(context, profile.recommendedDpiScalePercent)
        deviceLayoutPickerOpen = false
        updateSetupDialogState(
            appLanguageSelected = selectedAppLanguage != null,
            deviceLayoutSelected = true,
        )
    }

    fun applyActiveIconPackSelection(selection: String?) {
        activeIconPackSelection = selection?.takeIf { it.isNotBlank() }
        writeActiveIconPackPackage(context, activeIconPackSelection)
    }

    fun applyLauncherModePreset(mode: LauncherModePreset) {
        launcherModePresetKey = mode.key
        writeLauncherModePresetSetting(context, mode)

        isHubEnabled = true
        writeHubEnabledSetting(context, true)

        val useClassicMode = mode == LauncherModePreset.CLASSIC
        classicHubStyleEnabled = useClassicMode
        writeHubClassicStyleSetting(context, useClassicMode)

        groupHubByApp = false
        writeHubGroupByAppSetting(context, false)

        homeDrawerRestingRows = DEFAULT_HOME_DRAWER_RESTING_ROWS
        writeHomeDrawerRestingRowsSetting(context, DEFAULT_HOME_DRAWER_RESTING_ROWS)

        showFavoritesSection = true
        writeShowFavoritesSectionSetting(context, true)
        showRecentSection = true
        writeShowRecentsSectionSetting(context, true)
        showWorkSection = true
        writeShowWorkSectionSetting(context, true)

        applyActiveIconPackSelection(
            if (useClassicMode) bundledIconPackSelection("blackberry7") else null,
        )
    }

    fun removeImportedIconPackSelection(showToast: Boolean = true) {
        deleteImportedIconPack(context)
        importedIconPack = null
        if (activeIconPackSelection == IMPORTED_ICON_PACK_SELECTION) {
            applyActiveIconPackSelection(null)
        }
        if (showToast) {
            Toast.makeText(context, "Imported icon pack removed", Toast.LENGTH_SHORT).show()
        }
    }

    fun hideAllDrawerSearch(clearQuery: Boolean = false) {
        clearLauncherTextInputFocus()
        if (clearQuery) {
            viewModel.clearQuery()
        }
        showAllDrawerSearch = false
    }
    var activeHeldShortcutKey by remember { mutableStateOf<Char?>(null) }
    var pendingHoldShortcutKey by remember { mutableStateOf<Char?>(null) }
    var holdShortcutJob by remember { mutableStateOf<Job?>(null) }
    var launcherSettingsCategory by rememberSaveable { mutableStateOf<LauncherSettingsCategory?>(null) }
    var advancedSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var pendingOpenWidgetPage by remember { mutableStateOf(false) }
    var keyboardShortcutPickerTarget by rememberSaveable { mutableStateOf<String?>(null) }
    var keyboardShortcutPickerQuery by rememberSaveable { mutableStateOf("") }
    var topBandHeightPx by remember { mutableIntStateOf(0) }
    var expandedTopBandHeightPx by remember { mutableIntStateOf(0) }
    var homePageSwipeBottomPx by remember { mutableFloatStateOf(0f) }
    var topBandActionRowTopPx by remember { mutableIntStateOf(0) }
    var topBandActionRowHeightPx by remember { mutableIntStateOf(0) }
    var blockedCategoryDragTotalPx by remember { mutableFloatStateOf(0f) }
    var bandDragStartProgress by remember { mutableFloatStateOf(0f) }
    var bandDragCanExpand by remember { mutableStateOf(false) }
    var classicHubProgress by rememberSaveable { mutableFloatStateOf(0f) }
    var classicHubAnimationJob by remember { mutableStateOf<Job?>(null) }
    var searchFocusRequestId by remember { mutableIntStateOf(0) }

    fun deleteHostedWidgetId(widgetId: Int) {
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        runCatching { appWidgetHost.deleteAppWidgetId(widgetId) }
    }

    fun persistHomeWidgetId(widgetId: Int) {
        homeWidgetId = widgetId
        writeHomeWidgetIdSetting(context, widgetId)
    }

    fun clearPendingHomeWidgetSelection(widgetId: Int = pendingHomeWidgetId) {
        if (
            widgetId != AppWidgetManager.INVALID_APPWIDGET_ID &&
            widgetId != homeWidgetId &&
            widgetId !in widgetPageWidgetIds
        ) {
            deleteHostedWidgetId(widgetId)
        }
        pendingHomeWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetPageSelection = false
    }

    fun removeHomeWidget() {
        if (homeWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            deleteHostedWidgetId(homeWidgetId)
        }
        persistHomeWidgetId(AppWidgetManager.INVALID_APPWIDGET_ID)
        pendingHomeWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    }

    fun removeWidgetPageWidget(widgetId: Int) {
        if (widgetId !in widgetPageWidgetIds) return
        deleteHostedWidgetId(widgetId)
        widgetPageWidgetIds = widgetPageWidgetIds.filterNot { it == widgetId }
        writeWidgetPageIdsSetting(context, widgetPageWidgetIds)
        widgetPageSizes = widgetPageSizes - widgetId
        writeWidgetPageSizesSetting(context, widgetPageSizes)
    }

    fun updateWidgetPageSize(widgetId: Int, widthPercent: Int, heightDp: Int) {
        if (widgetId !in widgetPageWidgetIds) return
        val safeSize = WidgetPageSize(
            widthPercent = widthPercent.coerceIn(
                MIN_HOME_WIDGET_WIDTH_PERCENT,
                MAX_HOME_WIDGET_WIDTH_PERCENT,
            ),
            heightDp = heightDp.coerceIn(
                HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
                WIDGET_PAGE_STORAGE_SAFETY_HEIGHT_DP,
            ),
        )
        widgetPageSizes = widgetPageSizes + (widgetId to safeSize)
        writeWidgetPageSizesSetting(context, widgetPageSizes)
    }

    fun moveWidgetPageWidget(widgetId: Int, targetWidgetId: Int) {
        val fromIndex = widgetPageWidgetIds.indexOf(widgetId)
        val targetIndex = widgetPageWidgetIds.indexOf(targetWidgetId)
        if (fromIndex < 0 || targetIndex < 0 || fromIndex == targetIndex) return
        val reordered = widgetPageWidgetIds.toMutableList()
        reordered.removeAt(fromIndex)
        reordered.add(targetIndex.coerceAtMost(reordered.size), widgetId)
        widgetPageWidgetIds = reordered
        writeWidgetPageIdsSetting(context, reordered)
    }

    fun moveWidgetPageWidgetBy(widgetId: Int, delta: Int) {
        val fromIndex = widgetPageWidgetIds.indexOf(widgetId)
        if (fromIndex < 0) return
        val targetIndex = (fromIndex + delta).coerceIn(0, widgetPageWidgetIds.lastIndex)
        if (targetIndex == fromIndex) return
        val reordered = widgetPageWidgetIds.toMutableList()
        reordered.removeAt(fromIndex)
        reordered.add(targetIndex, widgetId)
        widgetPageWidgetIds = reordered
        writeWidgetPageIdsSetting(context, reordered)
    }

    fun resolveWidgetResultId(data: Intent?): Int {
        return data?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            pendingHomeWidgetId,
        ) ?: pendingHomeWidgetId
    }

    fun resolveWidgetProvider(data: Intent?): ComponentName? {
        return when {
            data == null -> null
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                data.getParcelableExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, ComponentName::class.java)
            }
            else -> {
                @Suppress("DEPRECATION")
                data.getParcelableExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER) as? ComponentName
            }
        }
    }

    fun resolveWidgetProviderProfile(data: Intent?): UserHandle? {
        return when {
            data == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP -> null
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                data.getParcelableExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, UserHandle::class.java)
            }
            else -> {
                @Suppress("DEPRECATION")
                data.getParcelableExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE) as? UserHandle
            }
        }
    }

    fun resolveWidgetOptions(data: Intent?): Bundle {
        return data?.getBundleExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS) ?: Bundle.EMPTY
    }

    fun commitHomeWidget(widgetId: Int) {
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        if (pendingWidgetPageSelection) {
            if (widgetId !in widgetPageWidgetIds) {
                widgetPageWidgetIds = (widgetPageWidgetIds + widgetId).take(MAX_WIDGET_PAGE_ITEMS)
                writeWidgetPageIdsSetting(context, widgetPageWidgetIds)
                val preferredHeight = (
                    appWidgetManager.getAppWidgetInfo(widgetId)?.let { info ->
                        maxOf(info.minHeight, info.minResizeHeight)
                    }
                        ?: HOME_WIDGET_MIN_HEIGHT.value.roundToInt()
                    ).coerceAtLeast(HOME_WIDGET_MIN_HEIGHT.value.roundToInt())
                widgetPageSizes = widgetPageSizes + (
                    widgetId to WidgetPageSize(
                        widthPercent = MAX_HOME_WIDGET_WIDTH_PERCENT,
                        heightDp = preferredHeight,
                    )
                    )
                writeWidgetPageSizesSetting(context, widgetPageSizes)
            }
        } else {
            val previousWidgetId = homeWidgetId
            if (previousWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && previousWidgetId != widgetId) {
                deleteHostedWidgetId(previousWidgetId)
            }
            persistHomeWidgetId(widgetId)
        }
        pendingHomeWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetPageSelection = false
    }

    val widgetConfigureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val widgetId = resolveWidgetResultId(result.data)
        if (result.resultCode == Activity.RESULT_OK && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            commitHomeWidget(widgetId)
        } else {
            clearPendingHomeWidgetSelection(widgetId)
        }
    }

    fun launchWidgetConfigureOrCommit(
        widgetId: Int,
        info: AppWidgetProviderInfo,
        toastOnConfigureFallback: Boolean = false,
    ) {
        pendingHomeWidgetId = widgetId
        val configureComponent = info.configure
        if (configureComponent == null) {
            commitHomeWidget(widgetId)
            return
        }

        val configureIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
            .setComponent(configureComponent)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)

        val canLaunchConfigure = configureIntent.resolveActivity(context.packageManager) != null
        if (!canLaunchConfigure) {
            commitHomeWidget(widgetId)
            if (toastOnConfigureFallback) {
                Toast.makeText(context, "Widget added without configuration", Toast.LENGTH_SHORT).show()
            }
            return
        }

        val launched = runCatching {
            widgetConfigureLauncher.launch(configureIntent)
            true
        }.getOrElse { false }

        if (!launched) {
            commitHomeWidget(widgetId)
            if (toastOnConfigureFallback) {
                Toast.makeText(context, "Widget added without configuration", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val widgetBindLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val widgetId = resolveWidgetResultId(result.data)
        if (result.resultCode != Activity.RESULT_OK || widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            clearPendingHomeWidgetSelection(widgetId)
            return@rememberLauncherForActivityResult
        }

        val info = appWidgetManager.getAppWidgetInfo(widgetId)
        if (info == null) {
            clearPendingHomeWidgetSelection(widgetId)
            Toast.makeText(context, "Unable to add this widget", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }

        launchWidgetConfigureOrCommit(
            widgetId = widgetId,
            info = info,
            toastOnConfigureFallback = true,
        )
    }

    fun ensureHomeWidgetBound(
        widgetId: Int,
        resultData: Intent?,
    ): WidgetBindResult {
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return WidgetBindResult.FAILED
        if (appWidgetManager.getAppWidgetInfo(widgetId) != null) return WidgetBindResult.BOUND

        val provider = resolveWidgetProvider(resultData) ?: return WidgetBindResult.FAILED
        val options = resolveWidgetOptions(resultData)
        val providerProfile = resolveWidgetProviderProfile(resultData)

        val boundImmediately = runCatching {
            when {
                providerProfile != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 -> {
                    appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, providerProfile, provider, options)
                }
                else -> {
                    appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, provider, options)
                }
            }
        }.getOrDefault(false)

        if (boundImmediately) return WidgetBindResult.BOUND

        val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, options)

        if (providerProfile != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            bindIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, providerProfile)
        }

        val canLaunchBind = bindIntent.resolveActivity(context.packageManager) != null
        if (!canLaunchBind) return WidgetBindResult.FAILED

        val launched = runCatching {
            widgetBindLauncher.launch(bindIntent)
            true
        }.getOrElse { false }

        return if (launched) WidgetBindResult.PENDING else WidgetBindResult.FAILED
    }

    fun continueHomeWidgetSelection(widgetId: Int) {
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            clearPendingHomeWidgetSelection(widgetId)
            return
        }
        val info = appWidgetManager.getAppWidgetInfo(widgetId)
        if (info == null) {
            clearPendingHomeWidgetSelection(widgetId)
            Toast.makeText(context, "Unable to add this widget", Toast.LENGTH_SHORT).show()
            return
        }

        launchWidgetConfigureOrCommit(widgetId = widgetId, info = info)
    }

    val widgetPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val widgetId = resolveWidgetResultId(result.data)
        if (result.resultCode == Activity.RESULT_OK && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            when (ensureHomeWidgetBound(widgetId, result.data)) {
                WidgetBindResult.BOUND -> continueHomeWidgetSelection(widgetId)
                WidgetBindResult.PENDING -> Unit
                WidgetBindResult.FAILED -> {
                    clearPendingHomeWidgetSelection(widgetId)
                    Toast.makeText(context, "Unable to add this widget", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            clearPendingHomeWidgetSelection(widgetId)
        }
    }

    fun launchWidgetPicker(forWidgetPage: Boolean) {
        wallpaperMenuOpen = false
        if (forWidgetPage && widgetPageWidgetIds.size >= MAX_WIDGET_PAGE_ITEMS) {
            Toast.makeText(
                context,
                "The widget page can hold up to $MAX_WIDGET_PAGE_ITEMS widgets",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        val widgetId = runCatching { appWidgetHost.allocateAppWidgetId() }.getOrElse {
            Toast.makeText(context, "Widget picker unavailable right now", Toast.LENGTH_SHORT).show()
            return
        }
        pendingHomeWidgetId = widgetId
        pendingWidgetPageSelection = forWidgetPage
        val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        val canLaunchPicker = pickIntent.resolveActivity(context.packageManager) != null
        if (!canLaunchPicker) {
            clearPendingHomeWidgetSelection(widgetId)
            Toast.makeText(context, "This device does not support the widget picker", Toast.LENGTH_SHORT).show()
            return
        }
        val launched = runCatching {
            widgetPickerLauncher.launch(pickIntent)
            true
        }.getOrElse { false }
        if (!launched) {
            clearPendingHomeWidgetSelection(widgetId)
            Toast.makeText(context, "Widget picker unavailable right now", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchHomeWidgetPicker() {
        launchWidgetPicker(forWidgetPage = false)
    }

    fun launchWidgetPagePicker() {
        launchWidgetPicker(forWidgetPage = true)
    }

    val iconPackImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val displayName = queryDisplayName(context, uri)
            val imported = withContext(Dispatchers.IO) {
                importIconPack(
                    context = context,
                    uri = uri,
                    displayName = displayName,
                )
            }
            if (imported != null) {
                importedIconPack = imported
                applyActiveIconPackSelection(IMPORTED_ICON_PACK_SELECTION)
                Toast.makeText(context, "Imported ${imported.label}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    context,
                    "That ZIP does not look like a supported icon pack",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCalendarPermission = granted
    }

    val notificationCounts by NotificationCountStore.counts.collectAsState()
    val notificationPreviews by NotificationCountStore.previews.collectAsState()
    val now by rememberCurrentTime()
    val nextCalendarMeetings by produceState<List<CalendarMeetingPreview>>(
        initialValue = emptyList(),
        now,
        hasCalendarPermission,
        calendarPreviewLineCount,
    ) {
        if (!hasCalendarPermission) {
            value = emptyList()
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            queryNextCalendarMeetings(context, calendarPreviewLineCount)
        }
    }
    val wallpaperBitmap by rememberSystemWallpaperBitmap(
        context = context,
        enabled = wallpaperAutoScale,
        refreshKey = wallpaperRefreshKey,
    )
    val appVersionName = remember(context) { readAppVersionName(context) }
    val appVersionCode = remember(context) { readAppVersionCode(context) }
    var currentReleaseNotes by remember { mutableStateOf<ReleaseNotesEntry?>(null) }

    fun dismissLauncherSettings() {
        showLauncherSettingsDialog = false
        launcherSettingsCategory = null
        advancedSettingsOpen = false
        keyboardShortcutPickerTarget = null
        keyboardShortcutPickerQuery = ""
        fontPickerOpen = false
        appLanguagePickerOpen = false
        drawerFolderEditorState = null
        drawerFolderPendingDeleteName = null
        drawerPanelEditorState = null
        drawerPanelPendingDeleteName = null
        deviceLayoutPickerOpen = false
        showResetSettingsDialog = false
    }

    fun dismissReleaseNotesDialog(markSeen: Boolean = true) {
        showReleaseNotesDialog = false
        pendingReleaseNotesPrompt = false
        releaseNotesLoading = false
        releaseNotesErrorMessage = null
        if (markSeen && currentReleaseNotes != null) {
            writeLastSeenReleaseNotesVersionCode(context, appVersionCode)
        }
    }

    fun requestCurrentReleaseNotes(showDialogWhileLoading: Boolean) {
        if (releaseNotesLoading) {
            if (showDialogWhileLoading) {
                showReleaseNotesDialog = true
            }
            return
        }

        if (showDialogWhileLoading) {
            showReleaseNotesDialog = true
        }
        releaseNotesLoading = true
        releaseNotesErrorMessage = null

        fetchReleaseNotesFromFirebase(
            appVersionCode = appVersionCode,
            appVersionName = appVersionName,
        ) { result ->
            releaseNotesLoading = false
            result
                .onSuccess { notes ->
                    currentReleaseNotes = notes
                    if (notes != null) {
                        if (showDialogWhileLoading) {
                            showReleaseNotesDialog = true
                        } else if (readLastSeenReleaseNotesVersionCode(context) < appVersionCode) {
                            pendingReleaseNotesPrompt = true
                        }
                    } else if (showDialogWhileLoading) {
                        releaseNotesErrorMessage = "No release notes have been published for v$appVersionName yet."
                        showReleaseNotesDialog = true
                    }
                }
                .onFailure { error ->
                    currentReleaseNotes = null
                    releaseNotesErrorMessage = mapReleaseNotesErrorToMessage(error)
                    if (showDialogWhileLoading) {
                        showReleaseNotesDialog = true
                    }
                }
        }
    }

    fun launchWalkthrough(returnToSetup: Boolean = false) {
        pendingFeatureTourAfterSetup = false
        resumeSetupAfterWalkthrough = returnToSetup
        if (returnToSetup) {
            showSetupDialog = false
        }
        showWalkthroughDialog = true
    }

    fun saveKeyboardShortcutMapping(letter: Char, packageName: String?) {
        val updated = keyboardHoldShortcutMap.toMutableMap().apply {
            if (packageName.isNullOrBlank()) remove(letter) else put(letter, packageName)
        }
        keyboardHoldShortcutMap = updated
        writeKeyboardHoldShortcutMap(context, updated)
    }

    fun upsertDrawerFolder(
        originalName: String?,
        name: String,
        packageNames: List<String>,
        iconId: String = DEFAULT_DRAWER_FOLDER_ICON_ID,
    ) {
        val trimmedName = name.trim().take(28)
        if (trimmedName.isBlank()) return

        val sanitizedFolder = DrawerFolderDefinition(
            name = trimmedName,
            packageNames = packageNames.filter { it.isNotBlank() }.distinct(),
            iconId = drawerFolderIconOption(iconId).id,
        )
        val updated = drawerFolders
            .filterNot { folder ->
                folder.name.equals(originalName, ignoreCase = true) ||
                    (originalName == null && folder.name.equals(trimmedName, ignoreCase = true))
            }
            .toMutableList()
            .apply { add(sanitizedFolder) }
            .sortedBy { it.name.lowercase(Locale.getDefault()) }

        drawerFolders = updated
        writeDrawerFolders(context, updated)
    }

    fun deleteDrawerFolder(name: String) {
        val updated = drawerFolders.filterNot { it.name.equals(name, ignoreCase = true) }
        drawerFolders = updated
        writeDrawerFolders(context, updated)
    }

    fun renameDrawerFolder(
        originalName: String,
        newName: String,
        iconId: String = DEFAULT_DRAWER_FOLDER_ICON_ID,
    ) {
        val trimmedName = newName.trim().take(28)
        if (trimmedName.isBlank()) return
        if (
            drawerFolders.any { folder ->
                folder.name.equals(trimmedName, ignoreCase = true) &&
                    !folder.name.equals(originalName, ignoreCase = true)
            }
        ) {
            Toast.makeText(context, "A folder with that name already exists", Toast.LENGTH_SHORT).show()
            return
        }

        val updated = drawerFolders.map { folder ->
            if (folder.name.equals(originalName, ignoreCase = true)) {
                folder.copy(name = trimmedName, iconId = drawerFolderIconOption(iconId).id)
            } else {
                folder
            }
        }
        drawerFolders = updated
        writeDrawerFolders(context, updated)
    }

    fun upsertDrawerPanel(
        originalName: String?,
        name: String,
        packageNames: List<String>,
    ) {
        val trimmedName = name.trim().take(20)
        if (trimmedName.isBlank()) return
        if (isReservedDrawerPanelName(trimmedName)) {
            Toast.makeText(context, "That panel name is reserved", Toast.LENGTH_SHORT).show()
            return
        }

        val originalPanelId = originalName?.let(::drawerPanelIdForName)
        val updatedPanelId = drawerPanelIdForName(trimmedName)
        val existingPanel = drawerPanels.firstOrNull { panel ->
            originalName != null && panel.name.equals(originalName, ignoreCase = true)
        }
        val existingIndex = drawerPanels.indexOfFirst { panel ->
            originalName != null && panel.name.equals(originalName, ignoreCase = true)
        }
        if (
            drawerPanels.any { panel ->
                panel.name.equals(trimmedName, ignoreCase = true) &&
                    !panel.name.equals(originalName, ignoreCase = true)
            }
        ) {
            Toast.makeText(context, "A panel with that name already exists", Toast.LENGTH_SHORT).show()
            return
        }

        val sanitizedPanel = DrawerPanelDefinition(
            name = trimmedName,
            packageNames = packageNames.filter { it.isNotBlank() }.distinct(),
            hidden = existingPanel?.hidden ?: false,
        )
        val updated = drawerPanels
            .filterNot { panel ->
                panel.name.equals(originalName, ignoreCase = true) ||
                    (originalName == null && panel.name.equals(trimmedName, ignoreCase = true))
            }
            .toMutableList()
            .apply {
                val insertionIndex = if (existingIndex >= 0) {
                    existingIndex.coerceAtMost(size)
                } else {
                    size
                }
                add(insertionIndex, sanitizedPanel)
            }

        drawerPanels = updated
        if (selectedPanelId == originalPanelId || (originalName == null && selectedPanelId == updatedPanelId)) {
            selectedPanelId = updatedPanelId
        }
        writeDrawerPanels(context, updated)
    }

    fun setDrawerPanelHidden(name: String, hidden: Boolean) {
        val updated = drawerPanels.map { panel ->
            if (panel.name.equals(name, ignoreCase = true)) {
                panel.copy(hidden = hidden)
            } else {
                panel
            }
        }
        drawerPanels = updated
        writeDrawerPanels(context, updated)
    }

    fun deleteDrawerPanel(name: String) {
        val updated = drawerPanels.filterNot { it.name.equals(name, ignoreCase = true) }
        drawerPanels = updated
        writeDrawerPanels(context, updated)
    }

    fun createDrawerFolderFromApps(
        sourcePackageName: String,
        targetPackageName: String,
    ) {
        if (sourcePackageName == targetPackageName) return

        val folderName = nextDrawerFolderName(drawerFolders)
        val updated = drawerFolders
            .map { folder ->
                folder.copy(
                    packageNames = folder.packageNames.filterNot {
                        it == sourcePackageName || it == targetPackageName
                    },
                )
            }
            .filter { it.packageNames.isNotEmpty() }
            .toMutableList()
            .apply {
                add(
                    DrawerFolderDefinition(
                        name = folderName,
                        packageNames = listOf(targetPackageName, sourcePackageName).distinct(),
                    ),
                )
            }
            .sortedBy { it.name.lowercase(Locale.getDefault()) }

        drawerFolders = updated
        writeDrawerFolders(context, updated)
        Toast.makeText(context, "Created $folderName", Toast.LENGTH_SHORT).show()
    }

    fun addAppToDrawerFolder(
        packageName: String,
        folderName: String,
    ) {
        removeDefaultDrawerFolderRemoval(context, folderName, packageName)
        val updated = drawerFolders
            .map { folder ->
                val filteredPackages = folder.packageNames.filterNot { it == packageName }
                if (folder.name.equals(folderName, ignoreCase = true)) {
                    folder.copy(packageNames = (filteredPackages + packageName).distinct())
                } else {
                    folder.copy(packageNames = filteredPackages)
                }
            }
            .filter { folder ->
                folder.packageNames.isNotEmpty() || folder.name.equals(folderName, ignoreCase = true)
            }
            .sortedBy { it.name.lowercase(Locale.getDefault()) }

        drawerFolders = updated
        writeDrawerFolders(context, updated)
        Toast.makeText(context, "Added to $folderName", Toast.LENGTH_SHORT).show()
    }

    fun removeAppFromDrawerFolder(
        folderName: String,
        packageName: String,
    ) {
        val targetFolder = drawerFolders.firstOrNull { it.name.equals(folderName, ignoreCase = true) } ?: return
        if (!targetFolder.packageNames.contains(packageName)) return
        addDefaultDrawerFolderRemoval(context, targetFolder.name, packageName)

        val updated = drawerFolders.mapNotNull { folder ->
            if (!folder.name.equals(folderName, ignoreCase = true)) {
                folder
            } else {
                val remainingPackages = folder.packageNames
                    .filterNot { it == packageName }
                    .distinct()
                if (remainingPackages.size >= 2) {
                    folder.copy(packageNames = remainingPackages)
                } else {
                    null
                }
            }
        }

        drawerFolders = updated
        writeDrawerFolders(context, updated)
        Toast.makeText(
            context,
            if (targetFolder.packageNames.size <= 2) {
                "$folderName was removed"
            } else {
                "Removed from $folderName"
            },
            Toast.LENGTH_SHORT,
        ).show()
    }

    fun setManualWorkPackage(packageName: String, enabled: Boolean) {
        val updated = manualWorkPackages.toMutableSet().apply {
            if (enabled) add(packageName) else remove(packageName)
        }
        manualWorkPackages = updated
        writeManualWorkPackages(context, updated)
    }

    fun setDrawerAppOrder(order: List<String>) {
        val sanitized = order.filter { it.isNotBlank() }.distinct()
        drawerAppOrder = sanitized
        writeDrawerAppOrder(context, sanitized)
    }

    fun pinnedKeysFor(category: TrayCategory, fallbackAllKeys: List<String> = emptyList()): List<String> {
        return when (category) {
            TrayCategory.ALL -> pinnedAllAppOrder ?: fallbackAllKeys
            TrayCategory.FAVORITES -> pinnedFavoriteAppOrder ?: emptyList()
            TrayCategory.RECENT -> pinnedRecentAppOrder ?: emptyList()
            TrayCategory.WORK -> pinnedWorkAppOrder ?: emptyList()
        }
    }

    fun pinKeyFor(category: TrayCategory, app: LaunchableApp): String {
        return if (category == TrayCategory.WORK) app.stableId else app.packageName
    }

    fun setPinnedOrder(category: TrayCategory, order: List<String>) {
        val sanitized = order.filter { it.isNotBlank() }.distinct()
        when (category) {
            TrayCategory.ALL -> {
                pinnedAllAppOrder = sanitized
                writePinnedAllAppOrder(context, sanitized)
            }
            TrayCategory.FAVORITES -> {
                pinnedFavoriteAppOrder = sanitized
                writePinnedFavoritesAppOrder(context, sanitized)
            }
            TrayCategory.RECENT -> {
                pinnedRecentAppOrder = sanitized
                writePinnedRecentAppOrder(context, sanitized)
            }
            TrayCategory.WORK -> {
                pinnedWorkAppOrder = sanitized
                writePinnedWorkAppOrder(context, sanitized)
            }
        }
    }

    fun setAppPinnedToTop(
        category: TrayCategory,
        app: LaunchableApp,
        enabled: Boolean,
        fallbackAllKeys: List<String> = emptyList(),
    ) {
        val pinKey = pinKeyFor(category, app)
        val updated = pinnedKeysFor(category, fallbackAllKeys).toMutableList().apply {
            remove(pinKey)
            if (enabled) {
                add(0, pinKey)
            }
        }
        setPinnedOrder(category, updated)
    }

    fun setCustomIconOverride(packageName: String, iconUri: String?) {
        val updated = customIconOverrides.toMutableMap().apply {
            if (iconUri.isNullOrBlank()) {
                remove(packageName)
            } else {
                put(packageName, iconUri)
            }
        }.toMap()
        customIconOverrides = updated
        writeCustomIconMap(context, updated)
        APP_ICON_CACHE.evictAll()
        APP_ICON_RELOAD_GENERATION.intValue += 1
    }

    val allVisibleAppsAlphabetical = remember(uiState.allApps) {
        uiState.allApps.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    val hiddenAppsSorted = remember(uiState.hiddenApps) {
        uiState.hiddenApps.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    val allKnownApps = remember(allVisibleAppsAlphabetical, hiddenAppsSorted) {
        (allVisibleAppsAlphabetical + hiddenAppsSorted).distinctBy { it.packageName }
    }
    val activeBundledIconPack = remember(activeIconPackSelection, bundledIconPacksById) {
        bundledIconPackSelectionId(activeIconPackSelection)?.let { bundledId ->
            bundledIconPacksById[bundledId]
        }
    }
    val effectiveCustomIconMap by produceState(
        activeIconPackMap,
        activeIconPackMap,
        activeBundledIconPack?.id,
        allKnownApps,
        customIconOverrides,
    ) {
        val iconPackMap = activeBundledIconPack?.let { bundledPack ->
            withContext(Dispatchers.IO) {
                mergeBundledIconPackFallbacks(
                    context = context,
                    bundledIconPack = bundledPack,
                    baseMap = activeIconPackMap,
                    apps = allKnownApps,
                )
            }
        } ?: activeIconPackMap
        value = iconPackMap + customIconOverrides
    }
    val appByPackage = remember(allVisibleAppsAlphabetical) { allVisibleAppsAlphabetical.associateBy { it.packageName } }
    val manualWorkApps = remember(allVisibleAppsAlphabetical, manualWorkPackages) {
        allVisibleAppsAlphabetical.filter { manualWorkPackages.contains(it.packageName) }
    }
    // Work is an additional user-curated view. Adding an app to Work must not
    // remove it from All, Favorites, Recents, folders, or search.
    val allAppsAlphabetical = remember(allVisibleAppsAlphabetical, manualWorkPackages) {
        allVisibleAppsAlphabetical.filter { app ->
            isPersonalAppIncludedInAllPanel(
                hidden = app.hidden,
                isWorkProfile = app.isWorkProfile,
                manuallyAddedToWork = manualWorkPackages.contains(app.packageName),
            )
        }
    }
    val allAppsByPackage = remember(allAppsAlphabetical) { allAppsAlphabetical.associateBy { it.packageName } }
    val drawerFolderUis = remember(drawerFolders, allAppsByPackage) {
        drawerFolders
            .map { folder ->
                DrawerFolderUi(
                    name = folder.name,
                    apps = folder.packageNames.mapNotNull { allAppsByPackage[it] },
                    iconId = folder.iconId,
                )
            }
            .filter { it.name.isNotBlank() }
    }
    LaunchedEffect(allAppsAlphabetical, drawerFolders) {
        if (
            allAppsAlphabetical.isNotEmpty() &&
            !readDefaultDrawerFoldersMerged(context)
        ) {
            val defaultFolders = buildDefaultDrawerFolders(context, allAppsAlphabetical)
            val mergedFolders = mergeDefaultDrawerFolders(
                currentFolders = drawerFolders,
                defaultFolders = defaultFolders,
                removedDefaultFolderApps = readDefaultDrawerFolderRemovals(context),
            )
            drawerFolders = mergedFolders
            writeDrawerFolders(context, mergedFolders)
            writeDefaultDrawerFoldersSeeded(context, true)
            writeDefaultDrawerFoldersMerged(context, true)
        }
    }
    val workAppsBase = remember(uiState.workApps, manualWorkApps) {
        (uiState.workApps + manualWorkApps).distinctBy { it.stableId }
    }
    val workAppsSorted = remember(workAppsBase) {
        workAppsBase.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    val recentApps = remember(uiState.launches, appByPackage) {
        uiState.launches.values
            .sortedByDescending { it.lastLaunchedAt }
            .mapNotNull { appByPackage[it.packageName] }
            .distinctBy { it.packageName }
    }

    val defaultAllPreviewApps = remember(context, allAppsByPackage) {
        resolveDefaultPreviewApps(
            context = context,
            appsByPackage = allAppsByPackage,
        )
    }
    val defaultAllPinnedKeys = remember(defaultAllPreviewApps) {
        defaultAllPreviewApps.map { it.packageName }
    }
    val effectiveAllPinnedKeys = remember(pinnedAllAppOrder, defaultAllPinnedKeys) {
        pinnedAllAppOrder ?: defaultAllPinnedKeys
    }
    val allAppsManual = remember(allAppsAlphabetical, drawerAppOrder, defaultAllPreviewApps) {
        orderAppsForDrawer(
            apps = allAppsAlphabetical,
            savedOrder = drawerAppOrder,
            defaultLeadingPackages = defaultAllPreviewApps.map { it.packageName },
        )
    }
    val allAppsBase = remember(sortAllAlphabetically, allAppsAlphabetical, allAppsManual) {
        if (sortAllAlphabetically) allAppsAlphabetical else allAppsManual
    }
    val allPinnedKeySet = remember(effectiveAllPinnedKeys) { effectiveAllPinnedKeys.toSet() }
    val allAppsSorted = remember(allAppsBase, effectiveAllPinnedKeys) {
        orderAppsByPinnedKeys(
            apps = allAppsBase,
            pinnedKeys = effectiveAllPinnedKeys,
            keySelector = { it.packageName },
        )
    }
    val allDrawerAppOrderHints = remember(allAppsSorted) {
        allAppsSorted.mapIndexed { index, app -> app.packageName to index }.toMap()
    }
    val drawerFolderOrderHints = remember(drawerFolders, allDrawerAppOrderHints) {
        drawerFolders.mapIndexed { index, folder ->
            folder.name to folder.packageNames
                .mapNotNull { packageName -> allDrawerAppOrderHints[packageName] }
                .minOrNull()
                .let { order -> order ?: (allDrawerAppOrderHints.size + index) }
        }.toMap()
    }
    val favouriteAppsAddedOrder = remember(uiState.favoriteOrder, uiState.favorites, allAppsByPackage, allAppsSorted) {
        buildList<LaunchableApp> {
            uiState.favoriteOrder.forEach { packageName ->
                val app = allAppsByPackage[packageName]
                if (app != null && uiState.favorites.contains(packageName) && none { it.packageName == packageName }) {
                    add(app)
                }
            }
            allAppsSorted.forEach { app ->
                if (uiState.favorites.contains(app.packageName) && none { it.packageName == app.packageName }) {
                    add(app)
                }
            }
        }
    }
    val favouriteAppsAlphabetical = remember(uiState.favorites, allAppsAlphabetical) {
        allAppsAlphabetical.filter { uiState.favorites.contains(it.packageName) }
    }
    val favouriteAppsBase = remember(sortFavoritesAlphabetically, favouriteAppsAlphabetical, favouriteAppsAddedOrder) {
        if (sortFavoritesAlphabetically) favouriteAppsAlphabetical else favouriteAppsAddedOrder
    }
    val favoritePinnedKeySet = remember(pinnedFavoriteAppOrder) { pinnedFavoriteAppOrder.orEmpty().toSet() }
    val favouriteApps = remember(favouriteAppsBase, pinnedFavoriteAppOrder) {
        orderAppsByPinnedKeys(
            apps = favouriteAppsBase,
            pinnedKeys = pinnedFavoriteAppOrder.orEmpty(),
            keySelector = { it.packageName },
        )
    }
    val recentPinnedKeySet = remember(pinnedRecentAppOrder) { pinnedRecentAppOrder.orEmpty().toSet() }
    val recentAppsSorted = remember(recentApps, pinnedRecentAppOrder) {
        orderAppsByPinnedKeys(
            apps = recentApps,
            pinnedKeys = pinnedRecentAppOrder.orEmpty(),
            keySelector = { it.packageName },
        )
    }
    val workAppsBaseOrdered = remember(sortWorkAlphabetically, workAppsBase, workAppsSorted) {
        if (sortWorkAlphabetically) workAppsSorted else workAppsBase
    }
    val workPinnedKeySet = remember(pinnedWorkAppOrder) { pinnedWorkAppOrder.orEmpty().toSet() }
    val workApps = remember(workAppsBaseOrdered, pinnedWorkAppOrder) {
        orderAppsByPinnedKeys(
            apps = workAppsBaseOrdered,
            pinnedKeys = pinnedWorkAppOrder.orEmpty(),
            keySelector = { it.stableId },
        )
    }
    val favouritePreviewApps = remember(favouriteApps, previewSlotCount) { favouriteApps.take(previewSlotCount) }
    val recentPreviewApps = remember(recentAppsSorted, previewSlotCount) { recentAppsSorted.take(previewSlotCount) }
    val workPreviewApps = remember(workApps, previewSlotCount) { workApps.take(previewSlotCount) }
    val allPreviewApps = remember(allAppsSorted, previewSlotCount) { allAppsSorted.take(previewSlotCount) }

    fun prepareAllDrawerForManualReorder(showToast: Boolean = false): List<String> {
        val visibleOrder = allAppsSorted.map { it.packageName }
        val switchedFromAlphabetical = sortAllAlphabetically
        if (switchedFromAlphabetical) {
            sortAllAlphabetically = false
            writeSortAllAlphabeticallySetting(context, false)
            setDrawerAppOrder(visibleOrder)
            if (showToast) {
                Toast.makeText(
                    context,
                    "Alphabetical sort turned off for rearranging",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
        return if (switchedFromAlphabetical) visibleOrder else allAppsManual.map { it.packageName }
    }

    fun moveDrawerFolder(
        folderName: String,
        targetKey: String,
    ) {
        val folder = drawerFolders.firstOrNull { it.name.equals(folderName, ignoreCase = true) } ?: return
        val folderPackages = folder.packageNames.filter { it.isNotBlank() }.distinct()
        if (folderPackages.isEmpty()) return

        val currentManualPackages = prepareAllDrawerForManualReorder()
        val cleanedPackages = currentManualPackages.filterNot { packageName ->
            folderPackages.contains(packageName)
        }.toMutableList()
        val anchorPackage = when {
            targetKey.startsWith("app:") -> targetKey.removePrefix("app:")
            targetKey.startsWith("folder:") -> {
                val targetFolderName = targetKey.removePrefix("folder:")
                if (targetFolderName.equals(folderName, ignoreCase = true)) return
                drawerFolders.firstOrNull { drawerFolder ->
                    drawerFolder.name.equals(targetFolderName, ignoreCase = true)
                }?.packageNames?.firstOrNull { packageName ->
                    cleanedPackages.contains(packageName)
                }
            }
            else -> null
        }
        val insertIndex = anchorPackage
            ?.let { packageName ->
                cleanedPackages.indexOf(packageName).takeIf { index -> index >= 0 }
            }
            ?: cleanedPackages.size

        cleanedPackages.addAll(insertIndex, folderPackages)
        setDrawerAppOrder(cleanedPackages)
    }

    val normalizedQuery = remember(uiState.query) {
        uiState.query.trim().lowercase(Locale.getDefault())
    }

    fun filterByQuery(apps: List<LaunchableApp>): List<LaunchableApp> {
        if (normalizedQuery.isBlank()) return apps
        return searchLauncherApps(apps, normalizedQuery)
    }

    val filteredDrawerApps = remember(normalizedQuery, allAppsSorted, workApps) {
        if (normalizedQuery.isBlank()) {
            allAppsSorted
        } else {
            filterByQuery((allAppsSorted + workApps).distinctBy { it.stableId })
        }
    }
    val hasAnyDrawerSearchResult = remember(normalizedQuery, filteredDrawerApps, drawerFolderUis) {
        normalizedQuery.isBlank() ||
            filteredDrawerApps.isNotEmpty() ||
            drawerFolderUis.any { folder ->
                folder.name.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    folder.apps.any { app ->
                        app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                            app.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
                    }
            }
    }

    val filteredFavoriteDrawerApps = remember(normalizedQuery, favouriteApps) {
        filterByQuery(favouriteApps)
    }

    val filteredRecentDrawerApps = remember(normalizedQuery, recentAppsSorted) {
        filterByQuery(recentAppsSorted)
    }
    val filteredWorkDrawerApps = remember(normalizedQuery, workApps) {
        filterByQuery(workApps)
    }
    val panelSelectableAppsByPackage = remember(allAppsSorted, workApps) {
        (allAppsSorted + workApps)
            .groupBy { it.packageName }
            .mapValues { (_, apps) -> apps.distinctBy { it.stableId } }
    }
    val drawerPanelPickerApps = remember(panelSelectableAppsByPackage) {
        panelSelectableAppsByPackage.values
            .mapNotNull { apps -> apps.firstOrNull() }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    val filteredDrawerPanelApps = remember(drawerPanels, panelSelectableAppsByPackage, normalizedQuery) {
        buildMap<String, List<LaunchableApp>> {
            drawerPanels.forEach { panel ->
                val panelApps = panel.packageNames
                    .flatMap { packageName -> panelSelectableAppsByPackage[packageName].orEmpty() }
                    .distinctBy { it.stableId }
                put(drawerPanelIdForName(panel.name), filterByQuery(panelApps))
            }
        }
    }
    val previewDrawerPanelApps = remember(filteredDrawerPanelApps, previewSlotCount) {
        filteredDrawerPanelApps.mapValues { (_, apps) -> apps.take(previewSlotCount) }
    }

    val selectedPanel = remember(selectedPanelId, visiblePanels) {
        visiblePanels.firstOrNull { it.id == selectedPanelId }
    }
    val selectedBuiltInCategory = selectedPanel?.builtInCategory

    val isDrawerVisible by remember {
        derivedStateOf { drawerProgress > 0.02f }
    }
    val canExpandDrawer = selectedBuiltInCategory == TrayCategory.ALL || isDrawerVisible
    val notificationItems = remember(notificationCounts) {
        notificationCounts.entries
            .filter { it.value > 0 }
            .sortedByDescending { it.value }
            .take(TOP_NOTIFICATION_MAX)
            .map { it.key to it.value }
    }
    val badgedPackages = remember(notificationCounts) {
        notificationCounts
            .filterValues { count -> count > 0 }
            .keys
    }

    fun refreshSetupState() {
        isDefaultLauncher = isDefaultHomeApp(context)
        hasNotificationAccess = isNotificationAccessGranted(context)
        hasCalendarPermission = hasCalendarReadPermission(context)
        hasSoundPolicyPermission = hasNotificationPolicyAccess(context)
        val setupComplete = setupRequirementsComplete(
            defaultLauncher = isDefaultLauncher,
            notificationAccess = hasNotificationAccess,
            soundPolicyAccess = hasSoundPolicyPermission,
        )
        val setupNeeded = !setupComplete
        showSetupDialog = !showWalkthroughDialog &&
            showSetupReminders &&
            setupNeeded
        if (!setupNeeded && pendingFeatureTourAfterSetup && !showWalkthroughDialog) {
            pendingFeatureTourAfterSetup = false
            showSetupDialog = false
            showWalkthroughDialog = true
        }
        wallpaperRefreshKey += 1
    }

    fun syncSoundState() {
        soundProfile = currentSoundProfile(context)
        hasSoundPolicyPermission = hasNotificationPolicyAccess(context)
    }

    fun updateLauncherSoundPreset(
        index: Int,
        transform: (LauncherSoundPreset) -> LauncherSoundPreset,
    ) {
        val updated = launcherSoundPresets.mapIndexed { profileIndex, preset ->
            if (profileIndex == index) {
                sanitizeLauncherSoundPreset(
                    preset = transform(preset),
                    fallback = defaultLauncherSoundPresets()[profileIndex],
                )
            } else {
                preset
            }
        }
        launcherSoundPresets = updated
        writeLauncherSoundPresets(context, updated)
    }

    fun launchAppAndResetSearch(app: LaunchableApp) {
        viewModel.launchApp(app) { launched ->
            if (launched) {
                hideAllDrawerSearch(clearQuery = true)
                drawerAnimationJob?.cancel()
                drawerProgress = drawerRestingProgress
            }
        }
    }

    fun revealAllDrawerSearchFromKeyboard(openHomeDrawerPage: Boolean = false) {
        val shouldRequestSearchFocus = !showAllDrawerSearch
        showAllDrawerSearch = true
        if (shouldRequestSearchFocus) {
            searchFocusRequestId += 1
        }
        if (selectedPanelId != ALL_PANEL_ID) {
            selectedPanelId = ALL_PANEL_ID
        }
        scope.launch {
            if (realCategoryIndex() != allCategoryPage) {
                pagerState.scrollToPage(nearestVirtualPage(allCategoryPage))
            }
            if (openHomeDrawerPage && homePagerState.currentPage != 1) {
                homePagerState.animateScrollToPage(1)
            }
        }
        drawerAnimationJob?.cancel()
        drawerProgress = 1f
    }

    fun submitDrawerSearch(): Boolean {
        val searchText = uiState.query.trim()
        if (searchText.isBlank()) return false

        val first = filteredDrawerApps.firstOrNull()
        if (first != null) {
            launchAppAndResetSearch(first)
            return true
        }

        if (!hasAnyDrawerSearchResult) {
            openDuckDuckGoSearch(context, searchText)
            hideAllDrawerSearch(clearQuery = true)
            drawerAnimationJob?.cancel()
            drawerProgress = drawerRestingProgress
            return true
        }

        return false
    }

    suspend fun resetLauncherChrome() {
        drawerAnimationJob?.cancel()
        drawerAnimationJob = null
        holdShortcutJob?.cancel()
        holdShortcutJob = null
        drawerProgress = drawerRestingProgress
        allDrawerEditMode = false
        allDrawerEditTargetPackageName = null
        selectedPanelId = ALL_PANEL_ID
        blockedCategoryDragTotalPx = 0f
        pendingHoldShortcutKey = null
        activeHeldShortcutKey = null
        contextMenuState = null
        wallpaperMenuOpen = false
        appLanguagePickerOpen = false
        deviceLayoutPickerOpen = false
        showSetupDialog = false
        showAboutDialog = false
        showLauncherSettingsDialog = false
        showFeedbackDialog = false
        showReleaseNotesDialog = false
        launcherSettingsCategory = null
        advancedSettingsOpen = false
        keyboardShortcutPickerTarget = null
        keyboardShortcutPickerQuery = ""
        releaseNotesLoading = false
        releaseNotesErrorMessage = null
        pendingReleaseNotesPrompt = false
        viewModel.setActiveFolder(null)
        hideAllDrawerSearch(clearQuery = true)
        if (realCategoryIndex() != allCategoryPage) {
            pagerState.scrollToPage(nearestVirtualPage(allCategoryPage))
        }
        if (homePagerState.currentPage != 1) {
            homePagerState.scrollToPage(1)
        }
    }

    fun dismissWalkthrough(markCompleted: Boolean) {
        showWalkthroughDialog = false
        val shouldResumeSetup = resumeSetupAfterWalkthrough
        resumeSetupAfterWalkthrough = false
        if (markCompleted) {
            pendingFeatureTourAfterSetup = false
            writeWalkthroughCompletedSetting(context, true)
        }
        if (shouldResumeSetup) {
            refreshSetupState()
        }
    }

    fun resetLauncherSettingsToDefaults() {
        val preserveWalkthroughCompletion = readWalkthroughCompletedSetting(context)
        val previousHomeWidgetId = homeWidgetId
        val previousWidgetPageIds = widgetPageWidgetIds
        deleteImportedIconPack(context)
        context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        if (preserveWalkthroughCompletion) {
            writeWalkthroughCompletedSetting(context, true)
        }
        if (previousHomeWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            deleteHostedWidgetId(previousHomeWidgetId)
        }
        previousWidgetPageIds.forEach(::deleteHostedWidgetId)

        showFavoritesSection = readShowFavoritesSectionSetting(context)
        showRecentSection = readShowRecentsSectionSetting(context)
        showWorkSection = readShowWorkSectionSetting(context)
        sortFavoritesAlphabetically = readSortFavoritesAlphabeticallySetting(context)
        sortAllAlphabetically = readSortAllAlphabeticallySetting(context)
        sortWorkAlphabetically = readSortWorkAlphabeticallySetting(context)
        previewSlotCount = readPreviewSlotCountSetting(context)
        homeDrawerRestingRows = readHomeDrawerRestingRowsSetting(context)
        groupHubByApp = readHubGroupByAppSetting(context)
        isHubEnabled = readHubEnabledSetting(context)
        classicHubStyleEnabled = readHubClassicStyleSetting(context)
        showHubSnoozed = readHubShowSnoozedSetting(context)
        hubLeftSwipeAction = readHubLeftSwipeActionSetting(context)
        hubRightSwipeAction = readHubRightSwipeActionSetting(context)
        hubSwipeSplitPercent = readHubSwipeSplitPercentSetting(context)
        showSetupReminders = readSetupRemindersSetting(context)
        reduceMotion = readReduceMotionSetting(context)
        launcherSoundPresets = readLauncherSoundPresets(context)
        showIconRectangles = readShowIconRectanglesSetting(context)
        use24HourClock = readUse24HourClockSetting(context)
        calendarPreviewLineCount = readCalendarPreviewLineCountSetting(context)
        selectedSystemFontPath = readSystemFontPathSetting(context)
        launcherDpiScalePercent = readLauncherDpiScalePercentSetting(context)
        appLanguageKey = readAppLanguageSetting(context)
        deviceLayoutProfileKey = readDeviceLayoutProfileKeySetting(context)
        guidedSetupConfirmed = readGuidedSetupConfirmedSetting(context)
        wallpaperAutoScale = readWallpaperAutoScaleSetting(context)
        keyboardHoldShortcutsEnabled = readKeyboardHoldShortcutsEnabledSetting(context)
        activeIconPackSelection = readActiveIconPackPackage(context)
        importedIconPack = readImportedIconPack(context)
        manualWorkPackages = readManualWorkPackages(context)
        drawerAppOrder = readDrawerAppOrder(context)
        pinnedAllAppOrder = readPinnedAllAppOrder(context)
        pinnedFavoriteAppOrder = readPinnedFavoritesAppOrder(context)
        pinnedRecentAppOrder = readPinnedRecentAppOrder(context)
        pinnedWorkAppOrder = readPinnedWorkAppOrder(context)
        keyboardHoldShortcutMap = readKeyboardHoldShortcutMap(context)
        drawerFolders = readDrawerFolders(context)
        drawerPanels = readDrawerPanels(context)
        homeWidgetId = readHomeWidgetIdSetting(context)
        homeWidgetWidthPercent = readHomeWidgetWidthPercentSetting(context)
        homeWidgetHeightOverrideDp = readHomeWidgetHeightDpSetting(context)
        widgetPageEnabled = readWidgetPageEnabledSetting(context)
        widgetPageWidgetIds = readWidgetPageIdsSetting(context)
        widgetPageSizes = readWidgetPageSizesSetting(context)
        pendingHomeWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetPageSelection = false
        selectedPanelId = ALL_PANEL_ID
        showWalkthroughDialog = false
        pendingFeatureTourAfterSetup = !preserveWalkthroughCompletion
        resumeSetupAfterWalkthrough = false
        launcherModePresetKey = readLauncherModePresetSetting(context)?.key
        showResetSettingsDialog = false
        wallpaperRefreshKey += 1

        Toast.makeText(context, "Launcher settings reset to defaults", Toast.LENGTH_SHORT).show()
        scope.launch {
            resetLauncherChrome()
            refreshSetupState()
        }
    }

    LaunchedEffect(Unit) {
        refreshSetupState()
        configureFirebaseDeviceReporting(context)
        if (readLastSeenReleaseNotesVersionCode(context) < appVersionCode) {
            requestCurrentReleaseNotes(showDialogWhileLoading = false)
        }
    }

    LaunchedEffect(
        pendingReleaseNotesPrompt,
        showWalkthroughDialog,
        showSetupDialog,
        showLauncherSettingsDialog,
        showFeedbackDialog,
        showAboutDialog,
        showResetSettingsDialog,
    ) {
        if (
            pendingReleaseNotesPrompt &&
            !showWalkthroughDialog &&
            !showSetupDialog &&
            !showLauncherSettingsDialog &&
            !showFeedbackDialog &&
            !showAboutDialog &&
            !showResetSettingsDialog
        ) {
            showReleaseNotesDialog = true
            pendingReleaseNotesPrompt = false
        }
    }

    LaunchedEffect(homeResetToken) {
        if (homeResetToken > 0) {
            resetLauncherChrome()
        }
    }

    DisposableEffect(appWidgetHost) {
        runCatching { appWidgetHost.startListening() }
        onDispose {
            runCatching { appWidgetHost.stopListening() }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                syncSoundState()
                refreshSetupState()
                iconPackRefreshToken += 1
                if (
                    homeWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID &&
                    appWidgetManager.getAppWidgetInfo(homeWidgetId) == null
                ) {
                    removeHomeWidget()
                }
                val validWidgetPageIds = widgetPageWidgetIds.filter { widgetId ->
                    appWidgetManager.getAppWidgetInfo(widgetId) != null
                }
                if (validWidgetPageIds.size != widgetPageWidgetIds.size) {
                    widgetPageWidgetIds
                        .filterNot { it in validWidgetPageIds }
                        .forEach(::deleteHostedWidgetId)
                    widgetPageWidgetIds = validWidgetPageIds
                    writeWidgetPageIdsSetting(context, validWidgetPageIds)
                    widgetPageSizes = widgetPageSizes.filterKeys { it in validWidgetPageIds }
                    writeWidgetPageSizesSetting(context, widgetPageSizes)
                }
                viewModel.refreshApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(homeWidgetId, homeWidgetInfo) {
        if (homeWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && homeWidgetInfo == null) {
            removeHomeWidget()
        }
    }

    LaunchedEffect(widgetPageWidgetIds) {
        val validWidgetIds = widgetPageWidgetIds.filter { widgetId ->
            appWidgetManager.getAppWidgetInfo(widgetId) != null
        }
        if (validWidgetIds.size != widgetPageWidgetIds.size) {
            widgetPageWidgetIds
                .filterNot { it in validWidgetIds }
                .forEach(::deleteHostedWidgetId)
            widgetPageWidgetIds = validWidgetIds
            writeWidgetPageIdsSetting(context, validWidgetIds)
            widgetPageSizes = widgetPageSizes.filterKeys { it in validWidgetIds }
            writeWidgetPageSizesSetting(context, widgetPageSizes)
        }
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                syncSoundState()
            }
        }

        val filter = IntentFilter().apply {
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(VOLUME_CHANGED_ACTION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }

        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    LaunchedEffect(isHubEnabled) {
        if (!isHubEnabled && homePagerState.currentPage == 0) {
            homePagerState.scrollToPage(1)
        }
    }

    LaunchedEffect(isHubEnabled, classicHubStyleEnabled) {
        if (isHubEnabled && classicHubStyleEnabled && homePagerState.currentPage == 0) {
            homePagerState.scrollToPage(1)
        }
    }

    LaunchedEffect(widgetPageEnabled) {
        if (!widgetPageEnabled && homePagerState.currentPage == 2) {
            homePagerState.scrollToPage(1)
        }
    }

    LaunchedEffect(widgetPageEnabled, pendingOpenWidgetPage) {
        if (widgetPageEnabled && pendingOpenWidgetPage) {
            homePagerState.animateScrollToPage(2)
            pendingOpenWidgetPage = false
        }
    }

    LaunchedEffect(isHubEnabled, classicHubStyleEnabled, homePagerState.currentPage) {
        if (!isHubEnabled || !classicHubStyleEnabled || homePagerState.currentPage != 1) {
            classicHubAnimationJob?.cancel()
            classicHubAnimationJob = null
            classicHubProgress = 0f
        }
    }

    LaunchedEffect(visiblePanels) {
        if (visiblePanels.none { it.id == selectedPanelId }) {
            selectedPanelId = ALL_PANEL_ID
        }
        val targetReal = visiblePanels.indexOfFirst { it.id == selectedPanelId }.takeIf { it >= 0 } ?: allCategoryPage
        if (realCategoryIndex() != targetReal) {
            pagerState.scrollToPage(nearestVirtualPage(targetReal))
        }
    }

    LaunchedEffect(pagerState.currentPage, visiblePanels) {
        visiblePanels.getOrNull(realCategoryIndex())?.let { pagePanel ->
            if (selectedPanelId != pagePanel.id) {
                selectedPanelId = pagePanel.id
            }
        }
    }

    LaunchedEffect(selectedPanelId, allDrawerEditMode) {
        if (allDrawerEditMode && selectedPanelId != ALL_PANEL_ID) {
            allDrawerEditMode = false
        }
    }

    val isDrawerAtRestForChrome by remember {
        derivedStateOf { drawerProgress <= drawerRestingProgress + 0.02f }
    }
    val drawerSearchAutoHideTransition = updateTransition(
        targetState = isDrawerAtRestForChrome,
        label = "drawerSearchAutoHide",
    )
    val shouldAutoHideDrawerSearch = drawerSearchAutoHideTransition.currentState &&
        drawerSearchAutoHideTransition.targetState &&
        uiState.query.isBlank() &&
        !allDrawerEditMode

    LaunchedEffect(shouldAutoHideDrawerSearch) {
        if (shouldAutoHideDrawerSearch) {
            hideAllDrawerSearch()
        }
    }

    LaunchedEffect(showAllDrawerSearch, allDrawerEditMode) {
        if (classicHubProgress > 0.01f && (showAllDrawerSearch || allDrawerEditMode)) {
            classicHubAnimationJob?.cancel()
            classicHubAnimationJob = null
            classicHubProgress = 0f
        }
    }

    LaunchedEffect(isHubEnabled, classicHubStyleEnabled, homePagerState.currentPage) {
        if (isHubEnabled && !classicHubStyleEnabled && homePagerState.currentPage == 0) {
            runCatching { hubFocusRequester.requestFocus() }
        }
    }

    val suppressSystemBackOnSidePage =
        isHubEnabled && !classicHubStyleEnabled && homePagerState.currentPage == 0 ||
            widgetPageEnabled && homePagerState.currentPage == 2
    BackHandler(enabled = suppressSystemBackOnSidePage) {
        // Hub and Widgets return to Home through their explicit page swipes.
        // Consuming Back is a safety net if Android receives an edge gesture
        // before the page's exclusion rectangle has settled.
    }

    ProvideLauncherAppearance(
        fontFamily = launcherFontFamily,
        densityScale = launcherDpiScalePercent / 100f,
    ) {
        HorizontalPager(
            state = homePagerState,
            key = { it },
            beyondBoundsPageCount = 1,
            modifier = Modifier.fillMaxSize(),
            // Page changes are driven by explicit horizontal-intent gestures. Letting the
            // pager watch the whole screen makes diagonal notification-list scrolls
            // compete with horizontal Hub navigation.
            userScrollEnabled = false,
        ) { homePage ->
            if (homePage == 2 && widgetPageEnabled) {
                val widgetPageItems = widgetPageWidgetIds.mapNotNull { widgetId ->
                    appWidgetManager.getAppWidgetInfo(widgetId)?.let { info ->
                        val savedSize = widgetPageSizes[widgetId]
                        val preferredHeight = maxOf(
                            info.minHeight,
                            info.minResizeHeight,
                            HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
                        )
                        val savedHeight = savedSize?.heightDp
                        val resolvedHeight = if (
                            savedHeight == HOME_WIDGET_MAX_HEIGHT.value.roundToInt() &&
                            preferredHeight > savedHeight
                        ) {
                            // Earlier builds clipped page widgets to the compact
                            // Home-widget ceiling. Recover the provider's requested size.
                            preferredHeight
                        } else {
                            savedHeight ?: preferredHeight
                        }
                        WidgetPageRenderItem(
                            widgetId = widgetId,
                            info = info,
                            label = info
                                .loadLabel(context.packageManager)
                                .toString()
                                .takeIf(String::isNotBlank)
                                ?: "Widget",
                            widthPercent = savedSize?.widthPercent
                                ?: MAX_HOME_WIDGET_WIDTH_PERCENT,
                            heightDp = resolvedHeight.coerceAtLeast(
                                HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
                            ),
                        )
                    }
                }
                WidgetOnlyPage(
                    items = widgetPageItems,
                    appWidgetHost = appWidgetHost,
                    wallpaperBitmap = wallpaperBitmap,
                    onAddWidget = { launchWidgetPagePicker() },
                    onResizeWidget = { widgetId, widthPercent, heightDp ->
                        updateWidgetPageSize(widgetId, widthPercent, heightDp)
                    },
                    onMoveWidget = { widgetId, targetWidgetId ->
                        moveWidgetPageWidget(widgetId, targetWidgetId)
                    },
                    onMoveWidgetBy = { widgetId, delta ->
                        moveWidgetPageWidgetBy(widgetId, delta)
                    },
                    onRemoveWidget = { widgetId ->
                        removeWidgetPageWidget(widgetId)
                    },
                    onWidgetLoadFailed = { widgetId ->
                        removeWidgetPageWidget(widgetId)
                        Toast.makeText(
                            context,
                            "A widget was removed because it could not be loaded",
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onHomeSwipeDrag = { deltaPx ->
                        runCatching { homePagerState.dispatchRawDelta(-deltaPx) }
                    },
                    onHomeSwipeSettle = { goHome ->
                        scope.launch {
                            homePagerState.animateScrollToPage(if (goHome) 1 else 2)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (!isHubEnabled || homePage == 1) {
                val homeHubSwipeEnabled = isHubEnabled &&
                    !classicHubStyleEnabled &&
                    classicHubProgress <= 0.01f &&
                    isDrawerAtRestForChrome &&
                    !showAllDrawerSearch &&
                    !allDrawerEditMode
                val homeWidgetPageSwipeEnabled = widgetPageEnabled &&
                    classicHubProgress <= 0.01f &&
                    isDrawerAtRestForChrome &&
                    !showAllDrawerSearch &&
                    !allDrawerEditMode
                val homePageSwipeDensity = LocalDensity.current
                val homePageSwipeThresholdPx = with(homePageSwipeDensity) { 72.dp.toPx() }
                val homePageSwipeVelocityThresholdPx = with(homePageSwipeDensity) { 900.dp.toPx() }
                val homePageSwipeEdgeInsetPx = with(homePageSwipeDensity) {
                    PAGE_SWIPE_OS_EDGE_INSET.toPx()
                }
                val homePageSwipeEdgeGestureWidthPx = with(homePageSwipeDensity) {
                    PAGE_SWIPE_EDGE_GESTURE_WIDTH.toPx()
                }
                val homePageSwipeGestureModifier = if (
                    homeHubSwipeEnabled || homeWidgetPageSwipeEnabled
                ) {
                    Modifier.pointerInput(
                        homeHubSwipeEnabled,
                        homeWidgetPageSwipeEnabled,
                        topBandHeightPx,
                        homePageSwipeBottomPx,
                        homePageSwipeThresholdPx,
                        homePageSwipeVelocityThresholdPx,
                        homePageSwipeEdgeInsetPx,
                        homePageSwipeEdgeGestureWidthPx,
                    ) {
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial,
                            )
                            val startsInLeftEdgeLane =
                                homeHubSwipeEnabled &&
                                    down.position.y > topBandHeightPx &&
                                    down.position.y < homePageSwipeBottomPx &&
                                    down.position.x <= homePageSwipeEdgeGestureWidthPx
                            val startsInRightEdgeLane =
                                homeWidgetPageSwipeEnabled &&
                                    down.position.y > topBandHeightPx &&
                                    down.position.y < homePageSwipeBottomPx &&
                                    down.position.x >= size.width - homePageSwipeEdgeGestureWidthPx
                            val startsInCentralCanvas =
                                down.position.x > homePageSwipeEdgeInsetPx &&
                                    down.position.x < size.width - homePageSwipeEdgeInsetPx &&
                                    down.position.y > topBandHeightPx &&
                                    down.position.y < homePageSwipeBottomPx
                            if (
                                !startsInLeftEdgeLane &&
                                !startsInRightEdgeLane &&
                                !startsInCentralCanvas
                            ) {
                                return@awaitEachGesture
                            }

                            val downPosition = down.position
                            val tracker = VelocityTracker()
                            tracker.addPointerInputChange(down)
                            val slop = viewConfiguration.touchSlop
                            var totalX = 0f
                            var swipeDirection = 0

                            while (swipeDirection == 0) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: return@awaitEachGesture
                                tracker.addPointerInputChange(change)
                                if (!change.pressed) return@awaitEachGesture

                                val displacement = change.position - downPosition
                                val absX = displacement.x.absoluteValue
                                val absY = displacement.y.absoluteValue
                                if (absX + absY < slop) continue

                                val horizontalWins = absX >= absY * 1.08f
                                val verticalWins = absY >= absX * 1.18f
                                when {
                                    verticalWins -> return@awaitEachGesture
                                    horizontalWins ||
                                        (absX + absY >= slop * 2.5f && absX > absY) -> {
                                        swipeDirection = if (displacement.x > 0f) 1 else -1
                                        if (
                                            swipeDirection > 0 && !homeHubSwipeEnabled ||
                                            swipeDirection < 0 && !homeWidgetPageSwipeEnabled ||
                                            startsInLeftEdgeLane && swipeDirection < 0 ||
                                            startsInRightEdgeLane && swipeDirection > 0
                                        ) {
                                            return@awaitEachGesture
                                        }
                                        totalX = displacement.x
                                        runCatching { homePagerState.dispatchRawDelta(-totalX) }
                                        change.consume()
                                    }
                                }
                            }

                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                tracker.addPointerInputChange(change)
                                if (!change.pressed) break

                                val dx = change.positionChange().x
                                totalX += dx
                                runCatching { homePagerState.dispatchRawDelta(-dx) }
                                change.consume()
                            }

                            val velocityX = tracker.calculateVelocity().x
                            val distanceCommitted = when (swipeDirection) {
                                1 -> totalX >= homePageSwipeThresholdPx
                                -1 -> totalX <= -homePageSwipeThresholdPx
                                else -> false
                            }
                            val flingCommitted = when (swipeDirection) {
                                1 -> totalX >= slop * 1.5f &&
                                    velocityX >= homePageSwipeVelocityThresholdPx
                                -1 -> totalX <= -slop * 1.5f &&
                                    velocityX <= -homePageSwipeVelocityThresholdPx
                                else -> false
                            }
                            val committed = distanceCommitted || flingCommitted
                            scope.launch {
                                homePagerState.animateScrollToPage(
                                    when {
                                        !committed -> 1
                                        swipeDirection > 0 -> 0
                                        else -> 2
                                    },
                                )
                            }
                        }
                    }
                } else {
                    Modifier
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(homePageSwipeGestureModifier)
                        .focusRequester(rootFocusRequester)
                        .focusable()
                        .onPreviewKeyEvent { event ->
                        val codePoint = event.nativeKeyEvent.unicodeChar
                        val typedChar = if (codePoint != 0) codePoint.toChar() else null
                        val shortcutKey = typedChar?.lowercaseChar()?.takeIf { it in 'a'..'z' }

                        if (event.type == KeyEventType.KeyUp) {
                            val releasedPendingKey = pendingHoldShortcutKey
                            val releasedHeldKey = activeHeldShortcutKey
                            holdShortcutJob?.cancel()
                            holdShortcutJob = null
                            pendingHoldShortcutKey = null

                            if (releasedPendingKey != null) {
                                if (releasedHeldKey == releasedPendingKey) {
                                    activeHeldShortcutKey = null
                                    return@onPreviewKeyEvent true
                                }
                                viewModel.appendQuery(releasedPendingKey.toString())
                                revealAllDrawerSearchFromKeyboard()
                                return@onPreviewKeyEvent true
                            }

                            if (releasedHeldKey != null && (shortcutKey == null || shortcutKey == releasedHeldKey)) {
                                activeHeldShortcutKey = null
                                return@onPreviewKeyEvent true
                            }

                            return@onPreviewKeyEvent false
                        }

                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

                        if (
                            event.nativeKeyEvent.repeatCount == 0 &&
                            activeHeldShortcutKey != null &&
                            shortcutKey == activeHeldShortcutKey &&
                            pendingHoldShortcutKey == null
                        ) {
                            activeHeldShortcutKey = null
                        }

                        if (event.key == Key.Enter) {
                            return@onPreviewKeyEvent submitDrawerSearch()
                        }

                        if (event.key == Key.Backspace) {
                            if (uiState.query.isNotEmpty()) {
                                viewModel.backspaceQuery()
                                revealAllDrawerSearchFromKeyboard()
                                return@onPreviewKeyEvent true
                            }
                            return@onPreviewKeyEvent false
                        }

                        val shouldCheckHoldShortcut =
                            keyboardHoldShortcutsEnabled &&
                                shortcutKey != null

                        if (shouldCheckHoldShortcut) {
                            val mappedPackage = keyboardHoldShortcutMap[shortcutKey]
                            if (
                                !mappedPackage.isNullOrBlank() &&
                                (pendingHoldShortcutKey == shortcutKey || activeHeldShortcutKey == shortcutKey)
                            ) {
                                return@onPreviewKeyEvent true
                            }

                            if (
                                !mappedPackage.isNullOrBlank() &&
                                event.nativeKeyEvent.repeatCount == 0 &&
                                uiState.query.isBlank() &&
                                drawerProgress <= drawerRestingProgress + 0.02f
                            ) {
                                pendingHoldShortcutKey = shortcutKey
                                holdShortcutJob?.cancel()
                                holdShortcutJob = scope.launch {
                                    delay(KEYBOARD_HOLD_TRIGGER_MS)
                                    if (pendingHoldShortcutKey != shortcutKey || activeHeldShortcutKey == shortcutKey) {
                                        return@launch
                                    }
                                    val mappedApp = allKnownApps.firstOrNull { it.packageName == mappedPackage }
                                    if (mappedApp != null) {
                                        viewModel.clearQuery()
                                        drawerAnimationJob?.cancel()
                                        drawerProgress = drawerRestingProgress
                                        viewModel.launchApp(mappedApp)
                                        activeHeldShortcutKey = shortcutKey
                                    }
                                    pendingHoldShortcutKey = null
                                    holdShortcutJob = null
                                }
                                return@onPreviewKeyEvent true
                            }
                        }

                        if (codePoint != 0 && !Character.isISOControl(codePoint.toChar())) {
                            viewModel.appendQuery(codePoint.toChar().toString())
                            revealAllDrawerSearchFromKeyboard()
                            return@onPreviewKeyEvent true
                        }

                        false
                    },
                ) {
                    LaunchedEffect(Unit) {
                        rootFocusRequester.requestFocus()
                    }

                    val density = androidx.compose.ui.platform.LocalDensity.current
                    val navInsetBottomPx = with(density) {
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().toPx()
                    }

                    val fallbackTopBandPx = with(density) {
                        (170.dp + ((calendarPreviewLineCount - 1).coerceAtLeast(0) * 32).dp).toPx()
                    }
                    val measuredTopBandPx = if (topBandHeightPx > 0) topBandHeightPx.toFloat() else fallbackTopBandPx
                    val classicHubAvailable = isHubEnabled && classicHubStyleEnabled && homePage == 1
                    val stableExpandedTopBandPx = if (expandedTopBandHeightPx > 0) {
                        expandedTopBandHeightPx.toFloat()
                    } else {
                        measuredTopBandPx
                    }
                    val effectiveTopBandPx = if (classicHubAvailable && classicHubProgress > 0.01f) {
                        stableExpandedTopBandPx
                    } else {
                        measuredTopBandPx
                    }
                    val expandedCategoryRowPx = with(density) { CATEGORY_BAR_HEIGHT.toPx() }
                    val collapsedCategoryRowPx = with(density) { COLLAPSED_DRAWER_BAR_HEIGHT.toPx() }
                    val collapsedContentPx = 0f
                    val showPermanentToolbelt = false
                    val toolbeltHeightPx = 0f
                    val maxExpandedContentPx = (
                        constraints.maxHeight.toFloat() -
                            effectiveTopBandPx -
                            expandedCategoryRowPx -
                            toolbeltHeightPx -
                            navInsetBottomPx
                        ).coerceAtLeast(1f)
                    val drawerRangePx = (maxExpandedContentPx - collapsedContentPx).coerceAtLeast(1f)
                    val upwardOpenThresholdPx = with(density) { 18.dp.toPx() }
                    val drawerSearchChromePx = with(density) { DRAWER_SEARCH_CHROME_HEIGHT.toPx() }
                    val drawerTileSafeZone = drawerTileSafeZoneHeight(
                        useIconFrame = showIconRectangles,
                        fontScale = density.fontScale,
                    )
                    val drawerTileHeightPx = with(density) { drawerTileSafeZone.toPx() }
                    val drawerRowSpacingPx = with(density) { DRAWER_ROW_SPACING.toPx() }
                    val activeDrawerTopPaddingPx = with(density) { ALL_DRAWER_TOP_PADDING.toPx() }
                    val activeDrawerChromePx = if (
                        selectedBuiltInCategory == TrayCategory.ALL &&
                        (showAllDrawerSearch || allDrawerEditMode)
                    ) {
                        drawerSearchChromePx
                    } else {
                        0f
                    }
                    val minimumExpandedContentPx = (
                        activeDrawerChromePx + activeDrawerTopPaddingPx + drawerTileHeightPx
                    ).coerceAtLeast(1f)
                        .coerceAtMost(maxExpandedContentPx)
                    val drawerSnapProgresses = remember(
                        collapsedContentPx,
                        maxExpandedContentPx,
                        drawerRangePx,
                        minimumExpandedContentPx,
                        activeDrawerChromePx,
                        activeDrawerTopPaddingPx,
                        drawerTileHeightPx,
                        drawerRowSpacingPx,
                    ) {
                        buildList {
                            add(0f)
                            var visibleRows = 1
                            while (true) {
                                val nextHeightPx = (
                                    activeDrawerChromePx +
                                        activeDrawerTopPaddingPx +
                                        (visibleRows * drawerTileHeightPx) +
                                        ((visibleRows - 1).coerceAtLeast(0) * drawerRowSpacingPx)
                                    ).coerceAtLeast(minimumExpandedContentPx)
                                if (nextHeightPx >= maxExpandedContentPx - 1f) break
                                add(((nextHeightPx - collapsedContentPx) / drawerRangePx).coerceIn(0f, 1f))
                                visibleRows += 1
                            }
                            add(1f)
                        }.distinct().sorted()
                    }
                    val homeDrawerRestingProgress = remember(homeDrawerRestingRows, drawerSnapProgresses) {
                        if (homeDrawerRestingRows <= 0) {
                            0f
                        } else {
                            val maxPartialIndex = (drawerSnapProgresses.lastIndex - 1).coerceAtLeast(1)
                            drawerSnapProgresses[homeDrawerRestingRows.coerceIn(1, maxPartialIndex)]
                        }
                    }

                    LaunchedEffect(homeDrawerRestingProgress, showAllDrawerSearch, allDrawerEditMode) {
                        val previousRestingProgress = drawerRestingProgress
                        drawerRestingProgress = homeDrawerRestingProgress
                        if (!showAllDrawerSearch && !allDrawerEditMode) {
                            if (
                                shouldApplyUpdatedDrawerRestingProgress(
                                    currentProgress = drawerProgress,
                                    previousRestingProgress = previousRestingProgress,
                                    updatedRestingProgress = homeDrawerRestingProgress,
                                )
                            ) {
                                drawerProgress = homeDrawerRestingProgress
                            }
                        }
                    }

                    val useClassicHubCompactTopBand = classicHubAvailable && classicHubProgress > 0.995f
                    val classicHubMaxHeightPx = (
                        constraints.maxHeight.toFloat() -
                            measuredTopBandPx -
                            collapsedCategoryRowPx -
                            navInsetBottomPx
                        ).coerceAtLeast(1f)
                    fun currentEffectiveDrawerProgress(): Float {
                        return if (classicHubAvailable && classicHubProgress > 0.01f) {
                            (drawerRestingProgress * (1f - classicHubProgress)).coerceIn(0f, 1f)
                        } else {
                            drawerProgress
                        }
                    }
                    val drawerProgressProvider = remember(classicHubAvailable) {
                        { currentEffectiveDrawerProgress() }
                    }
                    val classicHubShadeVisible = classicHubAvailable && classicHubProgress > 0.02f
                    val isDrawerFullyExpanded by remember(classicHubAvailable, canExpandDrawer) {
                        derivedStateOf {
                            val progress = currentEffectiveDrawerProgress()
                            val shownProgress = if (canExpandDrawer) progress else progress * 0.2f
                            shownProgress >= 0.98f
                        }
                    }
                    val showClassicHubFloatingBar = classicHubShadeVisible && !isDrawerFullyExpanded
                    var drawerFullscreenSessionActive by remember { mutableStateOf(false) }
                    val drawerFullscreenEnter by remember(classicHubAvailable, canExpandDrawer) {
                        derivedStateOf {
                            val progress = currentEffectiveDrawerProgress()
                            val shownProgress = if (canExpandDrawer) progress else progress * 0.2f
                            shownProgress >= 0.985f
                        }
                    }
                    val drawerFullscreenExit by remember(classicHubAvailable, canExpandDrawer) {
                        derivedStateOf {
                            val progress = currentEffectiveDrawerProgress()
                            val shownProgress = if (canExpandDrawer) progress else progress * 0.2f
                            shownProgress <= 0.86f || progress <= drawerRestingProgress + 0.05f
                        }
                    }
                    LaunchedEffect(classicHubShadeVisible, drawerFullscreenEnter, drawerFullscreenExit) {
                        drawerFullscreenSessionActive = when {
                            classicHubShadeVisible -> false
                            drawerFullscreenEnter -> true
                            drawerFullscreenExit -> false
                            else -> drawerFullscreenSessionActive
                        }
                    }
                    val isDrawerContentScrollable = drawerFullscreenSessionActive && !classicHubShadeVisible
                    val oneRowDrawerProgress = drawerSnapProgresses.getOrNull(1) ?: homeDrawerRestingProgress
                    val drawerIconLabelsVisible by remember(classicHubAvailable, canExpandDrawer, oneRowDrawerProgress) {
                        derivedStateOf {
                            val progress = currentEffectiveDrawerProgress()
                            val shownProgress = if (canExpandDrawer) progress else progress * 0.2f
                            shownProgress > oneRowDrawerProgress + 0.03f ||
                                showAllDrawerSearch ||
                                allDrawerEditMode
                        }
                    }
                    val panelLabelAlpha by remember(classicHubAvailable, canExpandDrawer) {
                        derivedStateOf {
                            val progress = currentEffectiveDrawerProgress()
                            val shownProgress = if (canExpandDrawer) progress else progress * 0.2f
                            if (shownProgress > 0.045f) 1f else 0f
                        }
                    }
                    val bandBaseHeightPx = expandedCategoryRowPx + maxExpandedContentPx
                    val layoutContentHeightPx = maxExpandedContentPx.coerceAtLeast(1f)
                    val restingVisibleBandBaseHeightPx = drawerVisibleBandHeightPx(
                        progress = homeDrawerRestingProgress,
                        canExpandDrawer = true,
                        expandedCategoryRowPx = expandedCategoryRowPx,
                        collapsedCategoryRowPx = collapsedCategoryRowPx,
                        contentRangePx = maxExpandedContentPx,
                    )
                    val measuredHomePageSwipeBottomPx = (
                        constraints.maxHeight.toFloat() -
                            navInsetBottomPx -
                            restingVisibleBandBaseHeightPx
                        ).coerceAtLeast(effectiveTopBandPx)
                    SideEffect {
                        if (
                            (homePageSwipeBottomPx - measuredHomePageSwipeBottomPx)
                                .absoluteValue > 0.5f
                        ) {
                            homePageSwipeBottomPx = measuredHomePageSwipeBottomPx
                        }
                    }

                    val categoryBarHeightDp = with(density) { expandedCategoryRowPx.toDp() }
                    val collapsedCategoryBarHeightDp = with(density) { collapsedCategoryRowPx.toDp() }
                    val contentHeightDp = with(density) { layoutContentHeightPx.toDp() }
                    val bandBaseHeightDp = with(density) { bandBaseHeightPx.toDp() }
                    val navInsetBottomDp = with(density) { navInsetBottomPx.toDp() }
                    val wallpaperTopPaddingDp = with(density) { effectiveTopBandPx.toDp() }
                    val targetWallpaperBottomPaddingPx = if (
                        isDrawerAtRestForChrome &&
                        classicHubProgress <= 0.02f
                    ) {
                        restingVisibleBandBaseHeightPx
                    } else {
                        0f
                    }
                    val wallpaperBottomPaddingPx by animateFloatAsState(
                        targetValue = targetWallpaperBottomPaddingPx,
                        animationSpec = tween(
                            durationMillis = if (reduceMotion) 110 else 150,
                            easing = FastOutSlowInEasing,
                        ),
                        label = "wallpaperBottomPadding",
                    )
                    val wallpaperBottomPaddingDp = with(density) { wallpaperBottomPaddingPx.toDp() }
                    val classicHubMaxHeightDp = with(density) { classicHubMaxHeightPx.toDp() }
                    val actionRowHeightPx = if (topBandActionRowHeightPx > 0) {
                        topBandActionRowHeightPx.toFloat()
                    } else {
                        with(density) { TOP_ACTION_BAR_HEIGHT.toPx() }
                    }
                    val fallbackActionRowTopPx = (effectiveTopBandPx - actionRowHeightPx).roundToInt().coerceAtLeast(0)
                    val actionRowTopPx = if (topBandActionRowTopPx > 0) topBandActionRowTopPx else fallbackActionRowTopPx
                    val classicHubTopAnchorPx = if (useClassicHubCompactTopBand) {
                        measuredTopBandPx.roundToInt()
                    } else {
                        actionRowTopPx
                    }
                    val classicHubDragRangePx = classicHubMaxHeightPx.coerceAtLeast(1f)
                    val toolbeltWidgetReservedHeightPx = 0f
                    val homeWidgetAvailableHeightPx = (
                        constraints.maxHeight.toFloat() -
                            effectiveTopBandPx -
                            restingVisibleBandBaseHeightPx -
                            navInsetBottomPx -
                            toolbeltWidgetReservedHeightPx -
                            (with(density) { HOME_WIDGET_VERTICAL_PADDING.toPx() } * 2f)
                        ).coerceAtLeast(0f)
                    val homeWidgetRequestedHeightPx = with(density) {
                        selectedHomeWidgetHeightDp.dp.toPx()
                    }
                    val homeWidgetMinHeightPx = with(density) { HOME_WIDGET_MIN_HEIGHT.toPx() }
                    val homeWidgetRuntimeMaxHeightPx = minOf(
                        with(density) { HOME_WIDGET_MAX_HEIGHT.toPx() },
                        homeWidgetAvailableHeightPx,
                    )
                    val homeWidgetHeightPx = if (homeWidgetRuntimeMaxHeightPx >= homeWidgetMinHeightPx) {
                        homeWidgetRequestedHeightPx.coerceIn(
                            homeWidgetMinHeightPx,
                            homeWidgetRuntimeMaxHeightPx,
                        )
                    } else {
                        homeWidgetMinHeightPx
                    }
                    val homeWidgetHeightDp = with(density) { homeWidgetHeightPx.toDp() }
                    val homeWidgetAvailableWidthPx = (
                        constraints.maxWidth.toFloat() -
                            (with(density) { HOME_WIDGET_HORIZONTAL_PADDING.toPx() } * 2f)
                        ).coerceAtLeast(1f)
                    val homeWidgetWidthPx = (
                        homeWidgetAvailableWidthPx *
                            (homeWidgetWidthPercent.coerceIn(
                                MIN_HOME_WIDGET_WIDTH_PERCENT,
                                MAX_HOME_WIDGET_WIDTH_PERCENT,
                            ) / 100f)
                        ).coerceAtMost(homeWidgetAvailableWidthPx)
                    val homeWidgetWidthDp = with(density) { homeWidgetWidthPx.toDp() }
                    val canShowHomeWidgetSlot = homeWidgetRuntimeMaxHeightPx >= homeWidgetMinHeightPx
                    val homeWidgetBottomClearancePx = (
                        constraints.maxHeight.toFloat() -
                            restingVisibleBandBaseHeightPx -
                            navInsetBottomPx
                        ) - (
                            effectiveTopBandPx +
                                with(density) { HOME_WIDGET_VERTICAL_PADDING.toPx() } +
                                homeWidgetHeightPx
                            )
                    val homeWidgetHideThresholdPx = 10f
                    val showHomeWidget = homeWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID &&
                        homeWidgetInfo != null &&
                        canShowHomeWidgetSlot &&
                        homeWidgetBottomClearancePx > homeWidgetHideThresholdPx &&
                        isDrawerAtRestForChrome &&
                        classicHubProgress <= 0.02f

	        fun adjustedDuration(baseDurationMillis: Int): Int {
	                        return if (reduceMotion) {
	                            (baseDurationMillis * 0.82f).toInt().coerceAtLeast(100)
	                        } else {
	                            baseDurationMillis
	                        }
	                    }

	        fun drawerMotionSpec(durationMillis: Int) = tween<Float>(
	            durationMillis = adjustedDuration(durationMillis),
	            easing = FastOutSlowInEasing,
	        )

	        fun animateDrawerTo(target: Float, durationMillis: Int = 135) {
	            val targetValue = target.coerceIn(0f, 1f)
	            stopDrawerDragFrameUpdates(flush = true)
	            drawerAnimationJob?.cancel()
	            drawerAnimationTarget = targetValue
	            drawerAnimationJob = scope.launch {
	                try {
	                    animate(
	                        initialValue = drawerProgress,
	                        targetValue = targetValue,
	                        animationSpec = drawerMotionSpec(durationMillis),
	                    ) { value, _ ->
	                        ensureActive()
	                        drawerProgress = value
                    }
                } finally {
                    drawerAnimationJob = null
                    if (drawerAnimationTarget == targetValue) {
                        drawerAnimationTarget = null
                    }
                }
            }
        }

	        fun animateClassicHubTo(target: Float, durationMillis: Int = 230) {
	            classicHubAnimationJob?.cancel()
	            classicHubAnimationJob = scope.launch {
	                try {
	                    animate(
	                        initialValue = classicHubProgress,
	                        targetValue = target.coerceIn(0f, 1f),
	                        animationSpec = drawerMotionSpec(durationMillis),
	                    ) { value, _ ->
	                        ensureActive()
	                        classicHubProgress = value
                    }
                } finally {
                    classicHubAnimationJob = null
                }
            }
        }

        fun closeClassicHub(immediate: Boolean = false) {
            if (classicHubProgress <= 0.01f) return
            classicHubAnimationJob?.cancel()
            classicHubAnimationJob = null
	            if (immediate) {
	                classicHubProgress = 0f
	            } else {
	                animateClassicHubTo(0f, durationMillis = 150)
	            }
	        }

	        fun settleClassicHub(velocityPxPerSecond: Float) {
	            val velocityThreshold = 1450f
	            val projectedProgress = (
	                classicHubProgress +
	                    ((velocityPxPerSecond / classicHubDragRangePx.coerceAtLeast(1f)) * 0.13f)
	                ).coerceIn(0f, 1f)
	            val target = when {
	                velocityPxPerSecond > velocityThreshold -> 1f
	                velocityPxPerSecond < -velocityThreshold -> 0f
	                projectedProgress >= 0.5f -> 1f
	                else -> 0f
	            }
	            animateClassicHubTo(target, durationMillis = 150)
	        }

        fun enterAllDrawerEditMode(targetPackageName: String? = null) {
            closeClassicHub(immediate = true)
            prepareAllDrawerForManualReorder(showToast = true)
            allDrawerEditTargetPackageName = targetPackageName
            allDrawerEditMode = true
            selectedPanelId = ALL_PANEL_ID
            hideAllDrawerSearch(clearQuery = true)
            scope.launch {
                if (realCategoryIndex() != allCategoryPage) {
                    pagerState.animateScrollToPage(nearestVirtualPage(allCategoryPage))
                }
	                animateDrawerTo(1f, durationMillis = 125)
	            }
	        }

        fun bounceBlockedDrawer() {
            drawerAnimationJob?.cancel()
            drawerAnimationJob = scope.launch {
	                try {
	                    animate(
	                        initialValue = drawerProgress,
	                        targetValue = 0.06f,
	                        animationSpec = tween(durationMillis = adjustedDuration(80), easing = FastOutSlowInEasing),
	                    ) { value, _ ->
	                        ensureActive()
	                        drawerProgress = value
                    }
                    ensureActive()
	                    animate(
	                        initialValue = drawerProgress,
	                        targetValue = drawerRestingProgress,
	                        animationSpec = tween(durationMillis = adjustedDuration(105), easing = FastOutSlowInEasing),
	                    ) { value, _ ->
	                        ensureActive()
	                        drawerProgress = value
                    }
                } finally {
                    drawerAnimationJob = null
                }
            }
        }

        fun nearestDrawerSnap(from: Float): Float {
            return drawerSnapProgresses.minByOrNull { (it - from).absoluteValue } ?: 0f
        }

        fun nextDrawerSnap(from: Float): Float {
            return drawerSnapProgresses.firstOrNull { it > from + 0.04f } ?: 1f
        }

        fun previousDrawerSnap(from: Float): Float {
            return drawerSnapProgresses.lastOrNull { it < from - 0.04f } ?: 0f
        }

	        fun settleDrawer(velocityPxPerSecond: Float) {
	            val velocityThreshold = 1450f
	            val currentSnaps = drawerSnapProgresses
	            val currentProgress = drawerProgress
	            val projectedProgress = (
	                currentProgress + ((-velocityPxPerSecond / drawerRangePx.coerceAtLeast(1f)) * 0.13f)
	            ).coerceIn(0f, 1f)
	            val currentSnap = currentSnaps.minByOrNull { (it - currentProgress).absoluteValue } ?: 0f
	            val currentSnapIndex = currentSnaps.indexOf(currentSnap).coerceAtLeast(0)
            val previousSnap = currentSnaps.getOrNull(currentSnapIndex - 1) ?: 0f
            val nextSnap = currentSnaps.getOrNull(currentSnapIndex + 1) ?: 1f
            val downwardCommitThreshold = currentSnap - ((currentSnap - previousSnap) * 0.65f)
            val upwardCommitThreshold = currentSnap + ((nextSnap - currentSnap) * 0.35f)
            val target = when {
                currentSnaps.isEmpty() -> 0f
                velocityPxPerSecond < -velocityThreshold -> nextDrawerSnap(projectedProgress - 0.01f)
                velocityPxPerSecond > velocityThreshold -> drawerRestingProgress
                projectedProgress < downwardCommitThreshold -> previousSnap
	                projectedProgress > upwardCommitThreshold -> nextSnap
	                else -> currentSnap
	            }
	            animateDrawerTo(target, durationMillis = 115)
	        }

        fun openAllDrawer(focusSearch: Boolean = false) {
            closeClassicHub(immediate = true)
            if (focusSearch) {
                showAllDrawerSearch = true
                searchFocusRequestId += 1
            }
            scope.launch {
                if (realCategoryIndex() != allCategoryPage) {
                    pagerState.animateScrollToPage(nearestVirtualPage(allCategoryPage))
                }
                if (drawerRangePx > 1f) {
	                    val target = if (focusSearch) 1f else nextDrawerSnap(drawerProgress)
	                    animateDrawerTo(target, durationMillis = 125)
	                }
	            }
	        }

        fun openVisibleDrawer() {
            closeClassicHub(immediate = true)
            scope.launch {
                if (drawerRangePx > 1f) {
                    animateDrawerTo(1f, durationMillis = 115)
                }
            }
        }

        val hiddenDrawerRevealTarget =
            drawerRestingProgress.takeIf { it > 0.04f }
                ?: (drawerSnapProgresses.firstOrNull { it > 0.04f } ?: 1f)
        val hiddenDrawerSwipeThresholdPx = with(density) { 30.dp.toPx() }
        val showHiddenDrawerReopenHint by remember(classicHubAvailable) {
            derivedStateOf {
                currentEffectiveDrawerProgress() <= 0.02f &&
                    classicHubProgress <= 0.02f &&
                    !showAllDrawerSearch &&
                    !allDrawerEditMode
            }
        }

        fun openLauncherSettings(category: LauncherSettingsCategory? = null) {
            closeClassicHub(immediate = true)
            launcherSettingsCategory = category
            advancedSettingsOpen = category != null
            keyboardShortcutPickerTarget = null
            keyboardShortcutPickerQuery = ""
            showLauncherSettingsDialog = true
        }

                    val homeLeftPageSwipeExclusionModifier =
                        rememberSystemGestureExclusionModifier(
                            enabled = homeHubSwipeEnabled,
                        )
                    val homeRightPageSwipeExclusionModifier =
                        rememberSystemGestureExclusionModifier(
                            enabled = homeWidgetPageSwipeEnabled,
                        )
                    val homeWallpaperBitmap = wallpaperBitmap
                    if (wallpaperAutoScale && homeWallpaperBitmap != null) {
                        AutoScaledWallpaperBetweenBands(
                            bitmap = homeWallpaperBitmap,
                            topPadding = wallpaperTopPaddingDp,
                            bottomPadding = wallpaperBottomPaddingDp,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(onLongPress = { wallpaperMenuOpen = true })
                            },
                    )

                    if (showHomeWidget && homeWidgetInfo != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .width(homeWidgetWidthDp)
                                .padding(
                                    top = wallpaperTopPaddingDp + HOME_WIDGET_VERTICAL_PADDING,
                                )
                                .height(homeWidgetHeightDp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            HomeWidgetSurface(
                                appWidgetHost = appWidgetHost,
                                appWidgetInfo = homeWidgetInfo,
                                widgetId = homeWidgetId,
                                modifier = Modifier.fillMaxWidth(),
                                height = homeWidgetHeightDp,
                                onLoadFailed = {
                                    removeHomeWidget()
                                    Toast.makeText(context, "This widget is not supported on this device", Toast.LENGTH_SHORT).show()
                                },
                            )
                        }
                    }

                    if (showHiddenDrawerReopenHint) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .fillMaxHeight(0.5f)
                                .zIndex(2f)
                                .pointerInput(hiddenDrawerSwipeThresholdPx, hiddenDrawerRevealTarget) {
                                    var upwardDragDistance = 0f
                                    detectVerticalDragGestures(
                                        onDragStart = { upwardDragDistance = 0f },
                                        onVerticalDrag = { change, dragAmount ->
                                            if (dragAmount < 0f) {
                                                upwardDragDistance += -dragAmount
                                            }
                                            change.consume()
                                        },
                                        onDragCancel = { upwardDragDistance = 0f },
                                        onDragEnd = {
                                            if (upwardDragDistance >= hiddenDrawerSwipeThresholdPx) {
                                                animateDrawerTo(hiddenDrawerRevealTarget, durationMillis = 115)
                                            }
                                            upwardDragDistance = 0f
                                        },
                                    )
                                },
                        )
                        HiddenDrawerSwipeHint(
                            language = effectiveAppLanguage,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .zIndex(3f)
                                .navigationBarsPadding()
                                .padding(bottom = 22.dp),
                        )
                    }

                    val classicHubContentHeightDp = with(density) {
                        (classicHubMaxHeightPx * classicHubProgress.coerceIn(0f, 1f)).toDp()
                    }
                    val currentClassicHubProgress by rememberUpdatedState(classicHubProgress)
                    val currentClassicHubDragRangePx by rememberUpdatedState(classicHubDragRangePx)
                    val currentDrawerProgress by rememberUpdatedState(drawerProgress)
                    val currentDrawerRestingProgress by rememberUpdatedState(drawerRestingProgress)
                    val currentShowAllDrawerSearch by rememberUpdatedState(showAllDrawerSearch)
                    val currentAllDrawerEditMode by rememberUpdatedState(allDrawerEditMode)
                    val classicHubHandleGestureExclusionModifier = rememberSystemGestureExclusionModifier(
                        enabled = showClassicHubFloatingBar,
                    )
                    val classicHubHandleGestureModifier = if (showClassicHubFloatingBar) {
                        Modifier.pointerInput(classicHubAvailable) {
                            awaitEachGesture {
                                if (currentShowAllDrawerSearch || currentAllDrawerEditMode || currentClassicHubProgress <= 0.01f) {
                                    return@awaitEachGesture
                                }

                                val down = awaitFirstDown(
                                    requireUnconsumed = false,
                                    pass = PointerEventPass.Initial,
                                )
                                val tracker = VelocityTracker()
                                tracker.addPointerInputChange(down)
                                val touchSlop = viewConfiguration.touchSlop * 0.45f
                                val startProgress = currentClassicHubProgress
                                var totalDy = 0f
                                var verticalLocked = false

                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) break
                                    tracker.addPointerInputChange(change)

                                    val overallDx = change.position.x - down.position.x
                                    val overallDy = change.position.y - down.position.y
                                    if (!verticalLocked) {
                                        val absDx = overallDx.absoluteValue
                                        val absDy = overallDy.absoluteValue
                                        if (absDx + absDy < touchSlop) continue
                                        if (absDy < absDx * 1.05f) return@awaitEachGesture

                                        classicHubAnimationJob?.cancel()
                                        classicHubAnimationJob = null
                                        verticalLocked = true
                                        totalDy = overallDy
                                        classicHubProgress = (
                                            startProgress + (totalDy / currentClassicHubDragRangePx.coerceAtLeast(1f))
                                        ).coerceIn(0f, 1f)
                                        change.consume()
                                    } else {
                                        val deltaY = change.positionChange().y
                                        if (deltaY != 0f) {
                                            totalDy += deltaY
                                            classicHubProgress = (
                                                startProgress + (totalDy / currentClassicHubDragRangePx.coerceAtLeast(1f))
                                            ).coerceIn(0f, 1f)
                                            change.consume()
                                        }
                                    }
                                }

                                if (verticalLocked) {
                                    settleClassicHub(tracker.calculateVelocity().y)
                                }
                            }
                        }
                    } else {
                        Modifier
                    }
                    val classicHubGestureOverlayModifier = if (classicHubAvailable) {
                        Modifier.pointerInput(
                            classicHubAvailable,
                        ) {
                            awaitEachGesture {
                                if (currentShowAllDrawerSearch || currentAllDrawerEditMode) return@awaitEachGesture
                                val down = awaitFirstDown(
                                    requireUnconsumed = false,
                                    pass = PointerEventPass.Initial,
                                )
                                if (currentClassicHubProgress <= 0.01f && currentDrawerProgress > currentDrawerRestingProgress + 0.08f) {
                                    return@awaitEachGesture
                                }

                                val tracker = VelocityTracker()
                                tracker.addPointerInputChange(down)
                                val touchSlop = viewConfiguration.touchSlop
                                val startProgress = currentClassicHubProgress
                                var totalDy = 0f
                                var verticalLocked = false

                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) break
                                    tracker.addPointerInputChange(change)

                                    val overallDx = change.position.x - down.position.x
                                    val overallDy = change.position.y - down.position.y
                                    if (!verticalLocked) {
                                        val absDx = overallDx.absoluteValue
                                        val absDy = overallDy.absoluteValue
                                        if (absDx + absDy < touchSlop) continue
                                        if (absDy < absDx * 1.15f) return@awaitEachGesture

                                        val openingHub = overallDy > 0f && startProgress < 0.99f
                                        val closingHub = overallDy < 0f && startProgress > 0.01f
                                        if (!openingHub && !closingHub) return@awaitEachGesture

                                        classicHubAnimationJob?.cancel()
                                        classicHubAnimationJob = null
                                        verticalLocked = true
                                        totalDy = overallDy
                                        classicHubProgress = (
                                            startProgress + (totalDy / currentClassicHubDragRangePx.coerceAtLeast(1f))
                                        ).coerceIn(0f, 1f)
                                        change.consume()
                                    } else {
                                        val deltaY = change.positionChange().y
                                        if (deltaY != 0f) {
                                            totalDy += deltaY
                                            classicHubProgress = (
                                                startProgress + (totalDy / currentClassicHubDragRangePx.coerceAtLeast(1f))
                                            ).coerceIn(0f, 1f)
                                            change.consume()
                                        }
                                    }
                                }

                                if (verticalLocked) {
                                    settleClassicHub(tracker.calculateVelocity().y)
                                }
                            }
                        }
                    } else {
                        Modifier
                    }

                    TopOverlayBand(
                        now = now,
                        use24HourClock = use24HourClock,
                        compactMode = isDrawerFullyExpanded || useClassicHubCompactTopBand,
                        notificationItems = notificationItems,
                        hasNotificationAccess = hasNotificationAccess,
                        hasCalendarPermission = hasCalendarPermission,
                        nextMeetings = nextCalendarMeetings,
                        soundProfile = soundProfile,
                        launcherSoundPresets = launcherSoundPresets,
                        onClockTap = { openClockApp(context) },
                        onNextMeetingTap = { meeting -> openCalendarMeeting(context, meeting) },
                        onCalendarAccessTap = { calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR) },
                        onSoundTap = {
                val next = when (soundProfile) {
                    SoundProfile.NORMAL -> SoundProfile.VIBRATE
                    SoundProfile.VIBRATE -> SoundProfile.SILENT
                    SoundProfile.SILENT -> SoundProfile.NORMAL
                }
                val applied = applySystemSoundProfile(
                    context = context,
                    profile = next,
                )
                if (!applied) {
                    Toast.makeText(
                        context,
                        "Unable to change system sound mode on this device",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                syncSoundState()
            },
            onSoundProfileSelected = { preset ->
                val applied = applyLauncherSoundPreset(
                    context = context,
                    preset = preset,
                )
                if (!applied) {
                    Toast.makeText(
                        context,
                        "Unable to change system sound mode on this device",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                syncSoundState()
            },
                        onSearchTap = { openAllDrawer(focusSearch = true) },
                        onWallpaperTap = { wallpaperMenuOpen = true },
                        onLauncherSettingsTap = { openLauncherSettings() },
                        onFeedbackTap = { showFeedbackDialog = true },
                        onAboutTap = { showAboutDialog = true },
                        onNotificationPermissionTap = { openNotificationAccessSettings(context) },
                        onNotificationTap = { packageName ->
                val preview = notificationPreviews.firstOrNull { it.packageName == packageName }
                val opened = preview?.let { NotificationCountStore.openNotification(context, it.key) } == true
                if (!opened) {
                    val app = appByPackage[packageName]
                    if (app != null) {
                        viewModel.launchApp(app)
                    } else {
                        val launched = launchPackageSafely(context, packageName)
                        if (!launched) {
                            Toast.makeText(context, "Unable to open this app", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
                        actionRowModifier = if (classicHubAvailable) {
                            classicHubGestureOverlayModifier
                        } else {
                            Modifier
                        },
                        actionRowContentAlpha = if (showClassicHubFloatingBar) 0f else 1f,
                        onActionRowMeasured = { topPx, heightPx ->
                            topBandActionRowTopPx = topPx
                            topBandActionRowHeightPx = heightPx
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .onSizeChanged {
                                topBandHeightPx = it.height
                                if (classicHubProgress <= 0.01f && !isDrawerFullyExpanded) {
                                    expandedTopBandHeightPx = it.height
                                }
                            },
                    )

                    if (classicHubShadeVisible) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(top = with(density) { classicHubTopAnchorPx.toDp() })
                                .height(classicHubContentHeightDp)
                                .clipToBounds()
                                .zIndex(3f),
                        ) {
                            NotificationHubScreen(
                                notifications = notificationPreviews,
                                groupByApp = groupHubByApp,
                                showSnoozedSection = showHubSnoozed,
                                leftSwipeAction = hubLeftSwipeAction,
                                rightSwipeAction = hubRightSwipeAction,
                                swipeSplitPercent = hubSwipeSplitPercent,
                                hasNotificationAccess = hasNotificationAccess,
                                onRequestNotificationAccess = { openNotificationAccessSettings(context) },
                                onClearAll = {
                                    if (!NotificationCountStore.clearAllNotifications()) {
                                        Toast.makeText(context, "Unable to clear notifications", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onClearOne = { key ->
                                    if (!NotificationCountStore.clearNotification(key)) {
                                        Toast.makeText(context, "Unable to clear this notification", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onSnoozeOne = { key, duration ->
                                    NotificationCountStore.snoozeNotification(key, duration)
                                },
                                onRunAction = { key, actionIndex, replyText ->
                                    val ok = NotificationCountStore.performNotificationAction(key, actionIndex, replyText)
                                    if (!ok) {
                                        Toast.makeText(context, "Action unavailable", Toast.LENGTH_SHORT).show()
                                    }
                                    ok
                                },
                                onOpenAppNotificationSettings = { packageName ->
                                    openAppNotificationSettings(context, packageName)
                                },
                                onOpenChannelNotificationSettings = { packageName, channelId ->
                                    openNotificationChannelSettings(context, packageName, channelId)
                                },
                                onOpenNotification = { preview ->
                                    val opened = NotificationCountStore.openNotification(context, preview.key)
                                    if (!opened) {
                                        val app = appByPackage[preview.packageName]
                                        if (app != null) {
                                            viewModel.launchApp(app)
                                        } else {
                                            val launched = launchPackageSafely(context, preview.packageName)
                                            if (!launched) {
                                                Toast.makeText(context, "Unable to open this app", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                onDismissSwipeDrag = {},
                                onDismissSwipeSettle = {},
                                includeStatusBarInset = false,
                                includeNavigationBarInset = false,
                                enableSwipeDismiss = false,
                                compactChrome = true,
                                backgroundColor = Color.Black.copy(alpha = 0.52f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .requiredHeight(classicHubMaxHeightDp),
                            )

                            if (showClassicHubFloatingBar) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(CLASSIC_HUB_HANDLE_TOUCH_HEIGHT)
                                        .then(classicHubHandleGestureExclusionModifier)
                                        .then(classicHubHandleGestureModifier),
                                ) {
                                    ClassicHubHandleBar(
                                        progress = classicHubProgress,
                                        modifier = Modifier.align(Alignment.BottomCenter),
                                    )
                                }
                            }
                        }
                    }

                    if (navInsetBottomDp > 0.dp) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(navInsetBottomDp + 2.dp)
                                .background(BOTTOM_GESTURE_FILL_BRUSH),
                        )
                    }

                    BottomBand(
                        pagerState = pagerState,
                        visiblePanels = visiblePanels,
                        selectedPanelId = selectedPanelId,
                        language = effectiveAppLanguage,
                        drawerProgressProvider = drawerProgressProvider,
                        canExpandDrawer = canExpandDrawer,
                        bandBaseHeight = bandBaseHeightDp,
                        categoryBarHeight = categoryBarHeightDp,
                        collapsedCategoryBarHeight = collapsedCategoryBarHeightDp,
                        contentHeight = contentHeightDp,
                        previewSlotCount = previewSlotCount,
                        searchQuery = uiState.query,
                        allDrawerApps = allAppsSorted,
                        favouriteDrawerApps = filteredFavoriteDrawerApps,
                        recentDrawerApps = filteredRecentDrawerApps,
                        workDrawerApps = filteredWorkDrawerApps,
                        allPreviewApps = allPreviewApps,
                        favouritePreviewApps = favouritePreviewApps,
                        recentPreviewApps = recentPreviewApps,
                        workPreviewApps = workPreviewApps,
                        customDrawerPanelApps = filteredDrawerPanelApps,
                        customPreviewPanelApps = previewDrawerPanelApps,
                        hiddenApps = hiddenAppsSorted,
                        badgedPackages = badgedPackages,
                        drawerFolders = drawerFolderUis,
                        drawerAppOrderHints = allDrawerAppOrderHints,
                        drawerFolderOrderHints = drawerFolderOrderHints,
                        customIconMap = effectiveCustomIconMap,
                        useIconFrames = showIconRectangles,
                        toolbeltSelectedPackageName = null,
                        isDrawerUserDragging = isDrawerUserDragging,
                        drawerInMotion = isDrawerUserDragging || drawerAnimationTarget != null,
                        interactionsBlocked = classicHubShadeVisible,
                        panelLabelAlpha = panelLabelAlpha,
                        drawerIconLabelsVisible = drawerIconLabelsVisible,
                        isDrawerContentScrollable = isDrawerContentScrollable,
                        isDrawerFullyExpanded = isDrawerFullyExpanded,
                        allDrawerEditMode = allDrawerEditMode,
                        allDrawerEditTargetPackageName = allDrawerEditTargetPackageName,
                        showAllDrawerSearch = showAllDrawerSearch,
                        pinnedAllDrawerPackages = allPinnedKeySet,
                        searchFocusRequestId = searchFocusRequestId,
                        onSearchQueryChange = viewModel::setQuery,
                        onSearchVisibilityChange = { visible ->
                            if (visible) {
                                showAllDrawerSearch = true
                            } else {
                                hideAllDrawerSearch(clearQuery = true)
                            }
                        },
                        onLaunchApp = { app -> launchAppAndResetSearch(app) },
                        onUnhideApp = { packageName -> viewModel.toggleHidden(packageName, false) },
                        onLongPressApp = { app ->
                            if (!allDrawerEditMode) {
                                contextMenuState = AppContextMenuState(
                                    app = app,
                                    panelId = selectedPanelId,
                                    builtInCategory = selectedBuiltInCategory,
                                    allowRearrange = selectedPanelId == ALL_PANEL_ID,
                                )
                            }
                        },
                        onTogglePinnedAllDrawerApp = { packageName, enabled ->
                            allAppsByPackage[packageName]?.let { app ->
                                setAppPinnedToTop(TrayCategory.ALL, app, enabled, effectiveAllPinnedKeys)
                            }
                        },
                        onAllDrawerEditModeChange = { enabled ->
                            if (enabled) {
                                enterAllDrawerEditMode()
                            } else {
                                allDrawerEditMode = false
                                allDrawerEditTargetPackageName = null
                            }
                        },
                        onMoveAllDrawerApp = { movingPackage, targetPackage ->
                            if (movingPackage == targetPackage) return@BottomBand

                            val currentPinnedPackages = effectiveAllPinnedKeys
                            val currentManualPackages = prepareAllDrawerForManualReorder()
                            val movingPinned = allPinnedKeySet.contains(movingPackage)
                            val targetPinned = allPinnedKeySet.contains(targetPackage)

                            when {
                                movingPinned && targetPinned -> {
                                    setPinnedOrder(
                                        TrayCategory.ALL,
                                        reorderDrawerPackages(
                                            packages = currentPinnedPackages,
                                            movingPackage = movingPackage,
                                            targetPackage = targetPackage,
                                        ),
                                    )
                                }

                                !movingPinned && targetPinned -> {
                                    setPinnedOrder(
                                        TrayCategory.ALL,
                                        reorderDrawerPackages(
                                            packages = currentPinnedPackages + movingPackage,
                                            movingPackage = movingPackage,
                                            targetPackage = targetPackage,
                                        ),
                                    )
                                }

                                movingPinned && !targetPinned -> {
                                    setPinnedOrder(TrayCategory.ALL, currentPinnedPackages.filterNot { it == movingPackage })
                                    setDrawerAppOrder(
                                        reorderDrawerPackages(
                                            packages = listOf(movingPackage) + currentManualPackages.filterNot { it == movingPackage },
                                            movingPackage = movingPackage,
                                            targetPackage = targetPackage,
                                        ),
                                    )
                                }

                                else -> {
                                    setDrawerAppOrder(
                                        reorderDrawerPackages(
                                            packages = currentManualPackages,
                                            movingPackage = movingPackage,
                                            targetPackage = targetPackage,
                                        ),
                                    )
                                }
                            }
                        },
                        onCreateDrawerFolderFromApps = { sourcePackageName, targetPackageName ->
                            createDrawerFolderFromApps(sourcePackageName, targetPackageName)
                        },
                        onAddAppToDrawerFolder = { packageName, folderName ->
                            addAppToDrawerFolder(packageName, folderName)
                        },
                        onRemoveAppFromDrawerFolder = { folderName, packageName ->
                            removeAppFromDrawerFolder(folderName, packageName)
                        },
                        onRenameDrawerFolder = { folderName, newName, iconId ->
                            renameDrawerFolder(folderName, newName, iconId)
                        },
                        onDeleteDrawerFolder = { folderName ->
                            deleteDrawerFolder(folderName)
                        },
                        onMoveDrawerFolder = { folderName, targetKey ->
                            moveDrawerFolder(folderName, targetKey)
                        },
                        onOpenDrawerFolder = {
                            if (currentEffectiveDrawerProgress() < 0.999f) {
                                animateDrawerTo(1f, durationMillis = 150)
                            }
                        },
                        onBandDragStarted = {
                            closeClassicHub(immediate = true)
                            stopDrawerDragFrameUpdates(flush = true)
                            drawerAnimationJob?.cancel()
                            drawerAnimationJob = null
                            isDrawerUserDragging = true
                            bandDragStartProgress = drawerProgress
                            bandDragCanExpand = canExpandDrawer
                            blockedCategoryDragTotalPx = 0f
                        },
                        onBandDrag = { totalDeltaPx ->
                            val next = if (bandDragCanExpand) {
                                (bandDragStartProgress - (totalDeltaPx / drawerRangePx)).coerceIn(0f, 1f)
                            } else {
                                blockedCategoryDragTotalPx = totalDeltaPx
                                (bandDragStartProgress - (totalDeltaPx / drawerRangePx)).coerceIn(0f, 0.04f)
                            }
                            setDrawerProgressOnNextFrame(next)
                        },
                        onBandDragStopped = { velocity ->
                            flushDrawerDragProgress()
                            isDrawerUserDragging = false
                            if (!bandDragCanExpand) {
                                val shouldJumpToAllAndOpen = blockedCategoryDragTotalPx <= -upwardOpenThresholdPx || velocity < -900f
                                blockedCategoryDragTotalPx = 0f
                                if (shouldJumpToAllAndOpen) {
                                    openVisibleDrawer()
                                } else {
                                    bounceBlockedDrawer()
                                }
                            } else {
                                settleDrawer(velocity)
                            }
                            bandDragCanExpand = false
                        },
                        onCategoryTap = { panelId ->
                            closeClassicHub(immediate = true)
                            scope.launch {
                                val pageIndex = visiblePanels.indexOfFirst { it.id == panelId }
                                if (pageIndex >= 0 && realCategoryIndex() != pageIndex) {
                                    pagerState.animateScrollToPage(nearestVirtualPage(pageIndex))
                                } else if (canExpandDrawer) {
                                    val currentProgress = currentEffectiveDrawerProgress()
                                    val target = if (currentProgress > drawerRestingProgress + 0.02f) {
                                        drawerRestingProgress
                                    } else {
                                        nextDrawerSnap(currentProgress)
                                    }
                                    animateDrawerTo(target, durationMillis = 115)
                                }
                            }
                        },
	                        modifier = Modifier
	                            .align(Alignment.BottomCenter)
                                .padding(bottom = navInsetBottomDp)
	                            .padding(bottom = if (showPermanentToolbelt) DIGITAL_TOOLBELT_HEIGHT else 0.dp),
	                    )

                    if (homeHubSwipeEnabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .width(PAGE_SWIPE_EDGE_GESTURE_WIDTH)
                                .fillMaxHeight()
                                .then(homeLeftPageSwipeExclusionModifier),
                        )
                    }
                    if (homeWidgetPageSwipeEnabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .width(PAGE_SWIPE_EDGE_GESTURE_WIDTH)
                                .fillMaxHeight()
                                .then(homeRightPageSwipeExclusionModifier),
                        )
                    }
	                }
	            }

	            if (isHubEnabled && !classicHubStyleEnabled && homePage == 0) {
	                Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(hubFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        val codePoint = event.nativeKeyEvent.unicodeChar
                        val typedChar = if (codePoint != 0) codePoint.toChar() else null
                        val shortcutKey = typedChar?.lowercaseChar()?.takeIf { it in 'a'..'z' }

                        if (event.type == KeyEventType.KeyUp) {
                            val releasedPendingKey = pendingHoldShortcutKey
                            val releasedHeldKey = activeHeldShortcutKey
                            holdShortcutJob?.cancel()
                            holdShortcutJob = null
                            pendingHoldShortcutKey = null

                            if (releasedPendingKey != null) {
                                if (releasedHeldKey == releasedPendingKey) {
                                    activeHeldShortcutKey = null
                                    return@onPreviewKeyEvent true
                                }
                                viewModel.appendQuery(releasedPendingKey.toString())
                                revealAllDrawerSearchFromKeyboard(openHomeDrawerPage = true)
                                return@onPreviewKeyEvent true
                            }

                            if (releasedHeldKey != null && (shortcutKey == null || shortcutKey == releasedHeldKey)) {
                                activeHeldShortcutKey = null
                                return@onPreviewKeyEvent true
                            }

                            return@onPreviewKeyEvent false
                        }

                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

                        if (
                            event.nativeKeyEvent.repeatCount == 0 &&
                            activeHeldShortcutKey != null &&
                            shortcutKey == activeHeldShortcutKey &&
                            pendingHoldShortcutKey == null
                        ) {
                            activeHeldShortcutKey = null
                        }

                        if (event.key == Key.Enter) {
                            return@onPreviewKeyEvent submitDrawerSearch()
                        }

                        if (event.key == Key.Backspace) {
                            if (uiState.query.isNotEmpty()) {
                                viewModel.backspaceQuery()
                                revealAllDrawerSearchFromKeyboard(openHomeDrawerPage = true)
                                return@onPreviewKeyEvent true
                            }
                            return@onPreviewKeyEvent false
                        }

                        val shouldCheckHoldShortcut =
                            keyboardHoldShortcutsEnabled &&
                                shortcutKey != null
                        if (shouldCheckHoldShortcut) {
                            val mappedPackage = keyboardHoldShortcutMap[shortcutKey]
                            if (
                                !mappedPackage.isNullOrBlank() &&
                                (pendingHoldShortcutKey == shortcutKey || activeHeldShortcutKey == shortcutKey)
                            ) {
                                return@onPreviewKeyEvent true
                            }
                            if (
                                !mappedPackage.isNullOrBlank() &&
                                event.nativeKeyEvent.repeatCount == 0 &&
                                uiState.query.isBlank() &&
                                drawerProgress <= drawerRestingProgress + 0.02f
                            ) {
                                pendingHoldShortcutKey = shortcutKey
                                holdShortcutJob?.cancel()
                                holdShortcutJob = scope.launch {
                                    delay(KEYBOARD_HOLD_TRIGGER_MS)
                                    if (pendingHoldShortcutKey != shortcutKey || activeHeldShortcutKey == shortcutKey) {
                                        return@launch
                                    }
                                    val mappedApp = allKnownApps.firstOrNull { it.packageName == mappedPackage }
                                    if (mappedApp != null) {
                                        viewModel.clearQuery()
                                        drawerAnimationJob?.cancel()
                                        drawerProgress = drawerRestingProgress
                                        viewModel.launchApp(mappedApp)
                                        activeHeldShortcutKey = shortcutKey
                                    }
                                    pendingHoldShortcutKey = null
                                    holdShortcutJob = null
                                }
                                return@onPreviewKeyEvent true
                            }
                        }

                        if (codePoint != 0 && !Character.isISOControl(codePoint.toChar())) {
                            viewModel.appendQuery(codePoint.toChar().toString())
                            revealAllDrawerSearchFromKeyboard(openHomeDrawerPage = true)
                            return@onPreviewKeyEvent true
                        }

                        false
                    },
            ) {
                NotificationHubScreen(
                    notifications = notificationPreviews,
                    groupByApp = groupHubByApp,
                    showSnoozedSection = showHubSnoozed,
                    leftSwipeAction = hubLeftSwipeAction,
                    rightSwipeAction = hubRightSwipeAction,
                    swipeSplitPercent = hubSwipeSplitPercent,
                    hasNotificationAccess = hasNotificationAccess,
                    onRequestNotificationAccess = { openNotificationAccessSettings(context) },
                    onClearAll = {
                        if (!NotificationCountStore.clearAllNotifications()) {
                            Toast.makeText(context, "Unable to clear notifications", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onClearOne = { key ->
                        if (!NotificationCountStore.clearNotification(key)) {
                            Toast.makeText(context, "Unable to clear this notification", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSnoozeOne = { key, duration ->
                        NotificationCountStore.snoozeNotification(key, duration)
                    },
                    onRunAction = { key, actionIndex, replyText ->
                        val ok = NotificationCountStore.performNotificationAction(key, actionIndex, replyText)
                        if (!ok) {
                            Toast.makeText(context, "Action unavailable", Toast.LENGTH_SHORT).show()
                        }
                        ok
                    },
                    onOpenAppNotificationSettings = { packageName ->
                        openAppNotificationSettings(context, packageName)
                    },
                    onOpenChannelNotificationSettings = { packageName, channelId ->
                        openNotificationChannelSettings(context, packageName, channelId)
                    },
                    onOpenNotification = { preview ->
                        val opened = NotificationCountStore.openNotification(context, preview.key)
                        if (!opened) {
                            val app = appByPackage[preview.packageName]
                            if (app != null) {
                                viewModel.launchApp(app)
                            } else {
                                val launched = launchPackageSafely(context, preview.packageName)
                                if (!launched) {
                                    Toast.makeText(context, "Unable to open this app", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    onDismissSwipeDrag = { deltaPx ->
                        runCatching { homePagerState.dispatchRawDelta(-deltaPx) }
                    },
                    onDismissSwipeSettle = { goHome ->
                        scope.launch {
                            homePagerState.animateScrollToPage(if (goHome) 1 else 0)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    if (wallpaperMenuOpen) {
        AlertDialog(
            onDismissRequest = { wallpaperMenuOpen = false },
            title = { Text("Home Screen") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActionRow("Set Wallpaper", Icons.Default.Info) {
                        wallpaperMenuOpen = false
                        openSystemWallpaperPicker(context)
                    }
                    ActionRow(
                        if (homeWidgetInfo == null) "Add Widget" else "Replace Widget",
                        Icons.Default.MoreVert,
                    ) {
                        launchHomeWidgetPicker()
                    }
                    if (homeWidgetInfo != null) {
                        Text(
                            text = "Current widget: ${homeWidgetLabel ?: "Selected widget"}",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp,
                        )
                        ActionRow("Remove Widget", Icons.Default.Delete) {
                            wallpaperMenuOpen = false
                            removeHomeWidget()
                        }
                    } else {
                        Text(
                            text = "Widgets stay in the empty home area and hide while the drawer is expanded.",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp,
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { wallpaperMenuOpen = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showLauncherSettingsDialog) {
        Dialog(
            onDismissRequest = {
                if (launcherSettingsCategory != null) {
                    launcherSettingsCategory = null
                } else if (advancedSettingsOpen) {
                    advancedSettingsOpen = false
                } else {
                    dismissLauncherSettings()
                }
            },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            val settingsScrollGestureExclusionModifier =
                rememberSystemGestureExclusionModifier(enabled = true)
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .then(settingsScrollGestureExclusionModifier),
                color = SETTINGS_CANVAS,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SETTINGS_CANVAS)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val activeSettingsCategory = launcherSettingsCategory
                    LauncherSettingsHeader(
                        sectionTitle = activeSettingsCategory?.title(effectiveAppLanguage)
                            ?: if (advancedSettingsOpen) "Advanced Settings" else "Simple Settings",
                        showBack = activeSettingsCategory != null || advancedSettingsOpen,
                        onBack = {
                            if (activeSettingsCategory != null) {
                                launcherSettingsCategory = null
                            } else {
                                advancedSettingsOpen = false
                            }
                        },
                        closeLabel = closeLabel(effectiveAppLanguage),
                        onClose = { dismissLauncherSettings() },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    if (advancedSettingsOpen && activeSettingsCategory != null) {
                        SettingsCategoryDock(
                            selected = activeSettingsCategory,
                            language = effectiveAppLanguage,
                            onSelected = { launcherSettingsCategory = it },
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }

                    if (!advancedSettingsOpen && activeSettingsCategory == null) {
                        SimpleSettingsHome(
                            selectedMode = selectedLauncherModePreset,
                            onModeSelected = { preset -> applyLauncherModePreset(preset) },
                            widgetPageEnabled = widgetPageEnabled,
                            onWidgetPageEnabledChange = { enabled ->
                                widgetPageEnabled = enabled
                                writeWidgetPageEnabledSetting(context, enabled)
                            },
                            dockAppsPerRow = previewSlotCount,
                            onDockAppsPerRowChange = { count ->
                                previewSlotCount = count
                                writePreviewSlotCountSetting(context, count)
                            },
                            hasHomeWidget = homeWidgetInfo != null,
                            onHomeWidgetClick = { launchHomeWidgetPicker() },
                            onWallpaperClick = { openSystemWallpaperPicker(context) },
                            hubEnabled = isHubEnabled,
                            onHubEnabledChange = { checked ->
                                isHubEnabled = checked
                                writeHubEnabledSetting(context, checked)
                            },
                            hasNotificationAccess = hasNotificationAccess,
                            onNotificationAccessClick = {
                                openNotificationAccessSettings(context)
                            },
                            onOpenAdvanced = { advancedSettingsOpen = true },
                            modifier = Modifier.weight(1f, fill = true),
                        )
                    } else if (activeSettingsCategory == null) {
                        SettingsHomeIndex(
                            modifier = Modifier.weight(1f, fill = true),
                            onSelected = { category -> launcherSettingsCategory = category },
                        )
                    } else {
                        key(activeSettingsCategory) {
                            when (activeSettingsCategory) {
                            LauncherSettingsCategory.WIDGETS -> {
                                Column(
                                    modifier = Modifier
                                        .weight(1f, fill = true)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp)
                                        .padding(bottom = 24.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    SettingsSectionCard(title = "Widget Page") {
                                        SettingsToggleRow(
                                            title = "Enable widget page",
                                            subtitle = "Adds a clean third page to the right of Home. Swipe left from Home's right edge to open it.",
                                            checked = widgetPageEnabled,
                                            onCheckedChange = { enabled ->
                                                widgetPageEnabled = enabled
                                                writeWidgetPageEnabledSetting(context, enabled)
                                                if (enabled) {
                                                    pendingOpenWidgetPage = true
                                                    dismissLauncherSettings()
                                                }
                                            },
                                        )
                                        Text(
                                            text = if (widgetPageWidgetIds.isEmpty()) {
                                                "No page widgets yet. Add them directly from the widget page."
                                            } else {
                                                "${widgetPageWidgetIds.size} widgets saved. Add, resize, reorder, or remove them on the page."
                                            },
                                            color = BB7_SECONDARY_TEXT,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        )
                                        if (widgetPageEnabled) {
                                            SettingsActionRow(
                                                title = "Open widget page",
                                                subtitle = "Manage widgets where they live.",
                                                actionLabel = "Open",
                                                onClick = {
                                                    dismissLauncherSettings()
                                                    scope.launch {
                                                        homePagerState.animateScrollToPage(2)
                                                    }
                                                },
                                            )
                                        }
                                    }

                                    SettingsSectionCard(title = "Home Widget") {
                                        if (homeWidgetInfo == null) {
                                            Text(
                                                text = "Add one Android widget to the open area above the drawer.",
                                                color = BB7_SECONDARY_TEXT,
                                                fontSize = 11.sp,
                                            )
                                            SettingsActionRow(
                                                title = "Choose a widget",
                                                subtitle = "Torchlight keeps it centered and hides it while the drawer is expanded.",
                                                actionLabel = "Add widget",
                                                onClick = { launchHomeWidgetPicker() },
                                            )
                                        } else {
                                            WidgetSizePreview(
                                                widgetLabel = homeWidgetLabel ?: "Selected widget",
                                                widthPercent = homeWidgetWidthPercent,
                                                heightDp = selectedHomeWidgetHeightDp,
                                                maxHeightDp = HOME_WIDGET_MAX_HEIGHT.value.roundToInt(),
                                            )
                                            WidgetDimensionSlider(
                                                title = "Width",
                                                subtitle = "Resize from half width to the full available home area.",
                                                value = homeWidgetWidthPercent,
                                                valueRange = MIN_HOME_WIDGET_WIDTH_PERCENT..MAX_HOME_WIDGET_WIDTH_PERCENT,
                                                step = HOME_WIDGET_WIDTH_STEP_PERCENT,
                                                valueLabel = "$homeWidgetWidthPercent%",
                                                onValueChange = { percent ->
                                                    homeWidgetWidthPercent = percent
                                                    writeHomeWidgetWidthPercentSetting(context, percent)
                                                },
                                            )
                                            WidgetDimensionSlider(
                                                title = "Height",
                                                subtitle = "The compact Home widget is limited to ${HOME_WIDGET_MAX_HEIGHT.value.roundToInt()} dp. Widgets on the dedicated page are not.",
                                                value = selectedHomeWidgetHeightDp,
                                                valueRange = HOME_WIDGET_MIN_HEIGHT.value.roundToInt()..
                                                    HOME_WIDGET_MAX_HEIGHT.value.roundToInt(),
                                                step = HOME_WIDGET_HEIGHT_STEP_DP,
                                                valueLabel = "$selectedHomeWidgetHeightDp dp",
                                                onValueChange = { heightDp ->
                                                    homeWidgetHeightOverrideDp = heightDp
                                                    writeHomeWidgetHeightDpSetting(context, heightDp)
                                                },
                                            )
                                            if (homeWidgetHeightOverrideDp != HOME_WIDGET_ADAPTIVE_HEIGHT_DP) {
                                                SettingsActionRow(
                                                    title = "Recommended height",
                                                    subtitle = "Return this compact Home widget to the provider's recommended size.",
                                                    actionLabel = "Use recommended",
                                                    onClick = {
                                                        homeWidgetHeightOverrideDp = HOME_WIDGET_ADAPTIVE_HEIGHT_DP
                                                        context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
                                                            .edit()
                                                            .remove(SETTINGS_HOME_WIDGET_HEIGHT_DP_KEY)
                                                            .apply()
                                                    },
                                                )
                                            }
                                            SettingsActionRow(
                                                title = "Change widget",
                                                subtitle = "Choose a different widget without changing your saved size.",
                                                actionLabel = "Replace",
                                                onClick = { launchHomeWidgetPicker() },
                                            )
                                            SettingsActionRow(
                                                title = "Remove widget",
                                                subtitle = "Remove it from the home screen. Your size preference stays saved.",
                                                actionLabel = "Remove",
                                                onClick = { removeHomeWidget() },
                                            )
                                        }
                                    }

                                    SettingsSectionCard(title = "Wallpaper") {
                                        SettingsActionRow(
                                            title = "Choose wallpaper",
                                            subtitle = "Open Android's wallpaper picker.",
                                            actionLabel = "Change",
                                            onClick = { openSystemWallpaperPicker(context) },
                                        )
                                        SettingsToggleRow(
                                            title = "Auto-scale between bars",
                                            subtitle = "Crop the wallpaper to the space between the top band and app drawer.",
                                            checked = wallpaperAutoScale,
                                            onCheckedChange = { checked ->
                                                wallpaperAutoScale = checked
                                                writeWallpaperAutoScaleSetting(context, checked)
                                            },
                                        )
                                    }
                                }
                            }

                            LauncherSettingsCategory.GENERAL -> {
                                Column(
                                    modifier = Modifier
                                        .weight(1f, fill = true)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    SettingsSectionCard(title = "Drawer Depth") {
                                        SettingsCountSelector(
                                            title = "Home drawer resting rows",
                                            subtitle = "Choose how many rows stay visible on the home screen. 0 keeps the drawer closed until you pull it up.",
                                            selected = homeDrawerRestingRows,
                                            range = MIN_HOME_DRAWER_RESTING_ROWS..MAX_HOME_DRAWER_RESTING_ROWS,
                                            onSelected = { rows ->
                                                homeDrawerRestingRows = rows
                                                writeHomeDrawerRestingRowsSetting(context, rows)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Panel Manager") {
                                        Text(
                                            text = "The All panel always stays available. Built-in panels can be hidden, and you can create custom app panels here.",
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                        )
                                        SettingsToggleRow(
                                            title = "Show Favorites panel",
                                            subtitle = "Display Favorites in the app drawer panel bar.",
                                            checked = showFavoritesSection,
                                            onCheckedChange = { checked ->
                                                showFavoritesSection = checked
                                                writeShowFavoritesSectionSetting(context, checked)
                                            },
                                        )
                                        SettingsToggleRow(
                                            title = "Show Recents panel",
                                            subtitle = "Display Recents in the app drawer panel bar.",
                                            checked = showRecentSection,
                                            onCheckedChange = { checked ->
                                                showRecentSection = checked
                                                writeShowRecentsSectionSetting(context, checked)
                                            },
                                        )
                                        SettingsToggleRow(
                                            title = "Show Work panel",
                                            subtitle = "Display Work in the app drawer panel bar.",
                                            checked = showWorkSection,
                                            onCheckedChange = { checked ->
                                                showWorkSection = checked
                                                writeShowWorkSectionSetting(context, checked)
                                            },
                                        )
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 1.dp)
                                        SettingsActionRow(
                                            title = "Create custom panel",
                                            subtitle = "Build your own panel from any installed apps.",
                                            actionLabel = "New custom panel",
                                            onClick = {
                                                drawerPanelEditorState = DrawerPanelEditorState(
                                                    originalName = null,
                                                    initialName = nextDrawerPanelName(drawerPanels),
                                                    initialPackages = emptyList(),
                                                )
                                            },
                                        )
                                        if (drawerPanels.isEmpty()) {
                                            Text(
                                                text = "No custom panels yet.",
                                                color = Color.White.copy(alpha = 0.66f),
                                                fontSize = 11.sp,
                                            )
                                        } else {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                drawerPanels.forEach { panel ->
                                                    DrawerPanelSettingsRow(
                                                        panelName = panel.name,
                                                        appCount = panel.packageNames.size,
                                                        hidden = panel.hidden,
                                                        onHiddenChange = { hidden ->
                                                            setDrawerPanelHidden(panel.name, hidden)
                                                        },
                                                        onEdit = {
                                                            drawerPanelEditorState = DrawerPanelEditorState(
                                                                originalName = panel.name,
                                                                initialName = panel.name,
                                                                initialPackages = panel.packageNames,
                                                            )
                                                        },
                                                        onDelete = {
                                                            drawerPanelPendingDeleteName = panel.name
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    SettingsSectionCard(title = "Sorting") {
                                        SettingsToggleRow(
                                            title = "Sort Favorites alphabetically",
                                            subtitle = "When off, Favorites stay in the order you added them.",
                                            checked = sortFavoritesAlphabetically,
                                            onCheckedChange = { checked ->
                                                sortFavoritesAlphabetically = checked
                                                writeSortFavoritesAlphabeticallySetting(context, checked)
                                            },
                                        )
                                        SettingsToggleRow(
                                            title = "Sort All alphabetically",
                                            subtitle = "Keeps the pinned top row as-is. Turning this on resets any custom order below it.",
                                            checked = sortAllAlphabetically,
                                            onCheckedChange = { checked ->
                                                sortAllAlphabetically = checked
                                                if (checked) {
                                                    setDrawerAppOrder(emptyList())
                                                }
                                                writeSortAllAlphabeticallySetting(context, checked)
                                            },
                                        )
                                        SettingsToggleRow(
                                            title = "Sort Work alphabetically",
                                            subtitle = "When off, Work Apps keeps its current launcher order.",
                                            checked = sortWorkAlphabetically,
                                            onCheckedChange = { checked ->
                                                sortWorkAlphabetically = checked
                                                writeSortWorkAlphabeticallySetting(context, checked)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Home Dock") {
                                        SettingsCountSelector(
                                            title = "Dock apps per row",
                                            subtitle = "Choose 3 to 8 apps across the Home dock and every app drawer row.",
                                            selected = previewSlotCount,
                                            range = MIN_PREVIEW_SLOT_COUNT..MAX_PREVIEW_SLOT_COUNT,
                                            onSelected = { count ->
                                                previewSlotCount = count
                                                writePreviewSlotCountSetting(context, count)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Interaction") {
                                        SettingsToggleRow(
                                            title = "Reduce motion",
                                            subtitle = "Use shorter drawer and transition animations.",
                                            checked = reduceMotion,
                                            onCheckedChange = { checked ->
                                                reduceMotion = checked
                                                writeReduceMotionSetting(context, checked)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "App Drawer Folders") {
                                        Text(
                                            text = "Enter Rearranging mode, then drag one app directly onto another to create a folder. Drag apps onto existing folder tiles to add them.",
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                        )
                                        if (drawerFolders.isEmpty()) {
                                            Text(
                                                text = "No folders yet.",
                                                color = Color.White.copy(alpha = 0.66f),
                                                fontSize = 11.sp,
                                            )
                                        } else {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                drawerFolders.forEach { folder ->
                                                    DrawerFolderSettingsRow(
                                                        folderName = folder.name,
                                                        onEdit = {
                                                            drawerFolderEditorState = DrawerFolderEditorState(
                                                                originalName = folder.name,
                                                                initialName = folder.name,
                                                                initialPackages = folder.packageNames,
                                                                initialIconId = folder.iconId,
                                                            )
                                                        },
                                                        onDelete = {
                                                            drawerFolderPendingDeleteName = folder.name
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            LauncherSettingsCategory.NOTIFICATIONS -> {
                                Column(
                                    modifier = Modifier
                                        .weight(1f, fill = true)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    SettingsSectionCard(title = "Hub Access") {
                                        SettingsToggleRow(
                                            title = "Enable Notification Hub",
                                            subtitle = "Allow swipe access to Notification Hub from the home screen.",
                                            checked = isHubEnabled,
                                            onCheckedChange = { checked ->
                                                isHubEnabled = checked
                                                writeHubEnabledSetting(context, checked)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Hub Layout") {
                                        if (!isHubEnabled) {
                                            Text(
                                                text = "Turn on Notification Hub to adjust grouping options.",
                                                color = Color.White.copy(alpha = 0.72f),
                                                fontSize = 11.sp,
                                            )
                                        }
                                        SettingsToggleRow(
                                            title = "Group by app",
                                            subtitle = "Stack only apps with multiple notifications. Turn off to show every notification individually.",
                                            checked = groupHubByApp,
                                            enabled = isHubEnabled,
                                            onCheckedChange = { checked ->
                                                groupHubByApp = checked
                                                writeHubGroupByAppSetting(context, checked)
                                            },
                                        )
                                        SettingsToggleRow(
                                            title = "Show Snoozed section",
                                            subtitle = "Display snoozed notifications in a separate section.",
                                            checked = showHubSnoozed,
                                            enabled = isHubEnabled,
                                            onCheckedChange = { checked ->
                                                showHubSnoozed = checked
                                                writeHubShowSnoozedSetting(context, checked)
                                            },
                                        )
                                        SettingsToggleRow(
                                            title = "Classic style",
                                            subtitle = "Pull down from the top sound and notification bar to reveal Hub cards above the app drawer.",
                                            checked = classicHubStyleEnabled,
                                            enabled = isHubEnabled,
                                            onCheckedChange = { checked ->
                                                classicHubStyleEnabled = checked
                                                writeHubClassicStyleSetting(context, checked)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Hub Swipe") {
                                        if (!isHubEnabled) {
                                            Text(
                                                text = "Turn on Notification Hub to customize swipe behavior.",
                                                color = Color.White.copy(alpha = 0.72f),
                                                fontSize = 11.sp,
                                            )
                                        }
                                        SettingsChoiceRow(
                                            title = "Short swipe action",
                                            subtitle = "Action shown at the start of a notification-card swipe. View opens quick reply when the notification supports it.",
                                            selectedLabel = hubLeftSwipeAction.label,
                                            selectedValue = hubLeftSwipeAction,
                                            options = HubSwipeAction.entries.map { it.label to it },
                                            enabled = isHubEnabled,
                                            onSelected = { action ->
                                                hubLeftSwipeAction = action
                                                writeHubLeftSwipeActionSetting(context, action)
                                            },
                                        )
                                        SettingsChoiceRow(
                                            title = "Long swipe action",
                                            subtitle = "Action shown after the swipe crosses the split point.",
                                            selectedLabel = hubRightSwipeAction.label,
                                            selectedValue = hubRightSwipeAction,
                                            options = HubSwipeAction.entries.map { it.label to it },
                                            enabled = isHubEnabled,
                                            onSelected = { action ->
                                                hubRightSwipeAction = action
                                                writeHubRightSwipeActionSetting(context, action)
                                            },
                                        )
                                        SettingsChoiceRow(
                                            title = "Swipe action ratio",
                                            subtitle = "The short action uses the first part of the swipe; the long action uses the rest. Default: 35% / 65%.",
                                            selectedLabel = "$hubSwipeSplitPercent% / ${100 - hubSwipeSplitPercent}%",
                                            selectedValue = hubSwipeSplitPercent,
                                            options = listOf(20, 25, 30, 35, 40, 50, 60, 70, 80).map { percent ->
                                                "$percent% / ${100 - percent}%" to percent
                                            },
                                            enabled = isHubEnabled,
                                            onSelected = { percent ->
                                                hubSwipeSplitPercent = percent
                                                writeHubSwipeSplitPercentSetting(context, percent)
                                            },
                                        )
                                    }
                                }
                            }

                            LauncherSettingsCategory.DESIGN -> {
                                Column(
                                    modifier = Modifier
                                        .weight(1f, fill = true)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    SettingsSectionCard(title = "Launcher Style") {
                                        Text(
                                            text = "Changes Hub behavior and the default icon style.",
                                            color = SETTINGS_MUTED,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(vertical = 10.dp),
                                        )
                                        RetroLauncherModeSelector(
                                            selectedMode = selectedLauncherModePreset,
                                            onModeSelected = { preset ->
                                                applyLauncherModePreset(preset)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Typeface and Scale") {
                                        SettingsActionRow(
                                            title = appLanguageSettingsTitle(effectiveAppLanguage),
                                            subtitle = appLanguageSettingsSubtitle(effectiveAppLanguage),
                                            actionLabel = appLanguageSelectionLabel,
                                            onClick = { appLanguagePickerOpen = true },
                                        )
                                        SettingsActionRow(
                                            title = "Device layout",
                                            subtitle = "Use compact spacing for keyboard phones or standard spacing for full-size screens.",
                                            actionLabel = selectedDeviceLayoutLabel,
                                            onClick = { deviceLayoutPickerOpen = true },
                                        )
                                        SettingsActionRow(
                                            title = "Launcher font",
                                            subtitle = "Use the system typeface or another font installed on this device.",
                                            actionLabel = selectedSystemFontLabel,
                                            onClick = { fontPickerOpen = true },
                                        )
                                        SettingsChoiceRow(
                                            title = "Launcher DPI",
                                            subtitle = "Higher values fit more content on screen.",
                                            selectedLabel = selectedLauncherDpiLabel,
                                            selectedValue = launcherDpiScalePercent,
                                            options = launcherDpiOptionLabels,
                                            onSelected = { percent ->
                                                launcherDpiScalePercent = percent
                                                writeLauncherDpiScalePercentSetting(context, percent)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Clock") {
                                        SettingsToggleRow(
                                            title = "Use 24-hour clock",
                                            subtitle = "Show the home clock as 00:00 instead of 12-hour time.",
                                            checked = use24HourClock,
                                            onCheckedChange = { checked ->
                                                use24HourClock = checked
                                                writeUse24HourClockSetting(context, checked)
                                            },
                                        )
                                        SettingsCountSelector(
                                            title = "Calendar event lines",
                                            subtitle = "Show the next 1 to 3 upcoming events below the clock, with one line per event.",
                                            selected = calendarPreviewLineCount,
                                            range = MIN_CALENDAR_PREVIEW_LINE_COUNT..MAX_CALENDAR_PREVIEW_LINE_COUNT,
                                            onSelected = { count ->
                                                calendarPreviewLineCount = count
                                                writeCalendarPreviewLineCountSetting(context, count)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "App Tiles") {
                                        SettingsToggleRow(
                                            title = "Show icon rectangles",
                                            subtitle = "Show the rectangle behind the icon and label.",
                                            checked = showIconRectangles,
                                            onCheckedChange = { checked ->
                                                showIconRectangles = checked
                                                writeShowIconRectanglesSetting(context, checked)
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Icon Packs") {
                                        Text(
                                            text = "Leave this on None for Torchlight's stock icons. Compatible Play Store packs can be selected here, or you can import a ZIP with appfilter.xml and icon images.",
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                        )
                                        SettingsChoiceRow(
                                            title = "Active icon pack",
                                            subtitle = if (iconPacksLoaded) {
                                                "Choose None, any installed icon pack app, or your imported ZIP pack."
                                            } else {
                                                "Scanning installed icon packs. You can still keep None selected."
                                            },
                                            selectedLabel = selectedIconPackLabel,
                                            selectedValue = activeIconPackSelection,
                                            options = iconPackOptions,
                                            onSelected = { selection ->
                                                applyActiveIconPackSelection(selection)
                                            },
                                        )
                                        SettingsActionRow(
                                            title = "Browse icon packs",
                                            subtitle = "Open Google Play and install an icon pack app. Torchlight refreshes the list when you come back.",
                                            actionLabel = "Open Google Play",
                                            onClick = {
                                                if (!openIconPackStoreSearch(context)) {
                                                    Toast.makeText(context, "Unable to open Google Play", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                        )
                                        SettingsActionRow(
                                            title = "Import ZIP icon pack",
                                            subtitle = "Import a common appfilter.xml-based icon pack from a ZIP file stored on your device.",
                                            actionLabel = importedIconPack?.let { "Replace ${it.label}" } ?: "Choose ZIP file",
                                            onClick = {
                                                iconPackImportLauncher.launch(
                                                    arrayOf(
                                                        "application/zip",
                                                        "application/x-zip-compressed",
                                                        "application/octet-stream",
                                                    ),
                                                )
                                            },
                                        )
                                        importedIconPack?.let {
                                            SettingsActionRow(
                                                title = "Remove imported pack",
                                                subtitle = "Delete the imported ZIP icon pack from Torchlight.",
                                                actionLabel = "Remove",
                                                onClick = { removeImportedIconPackSelection() },
                                            )
                                        }
                                    }

                                }
                            }

                            LauncherSettingsCategory.SOUND -> {
                                Column(
                                    modifier = Modifier
                                        .weight(1f, fill = true)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    SettingsSectionCard(title = "Sound Button") {
                                        Text(
                                            text = "Tap the top-left sound control to cycle Ring, Vibrate, and Silent. Silent uses a launcher-managed mute and leaves Do Not Disturb unchanged. Press and hold to open your saved profiles.",
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                        )
                                    }

                                    SettingsSectionCard(title = "Launcher Sound Profiles") {
                                        Text(
                                            text = "These presets appear when you press and hold the sound button on the home screen. Ring presets can also set alert loudness.",
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            launcherSoundPresets.forEachIndexed { index, preset ->
                                                LauncherSoundPresetEditor(
                                                    title = "Profile ${index + 1}",
                                                    preset = preset,
                                                    onNameChange = { value ->
                                                        updateLauncherSoundPreset(index) {
                                                            it.copy(name = value)
                                                        }
                                                    },
                                                    onModeSelected = { mode ->
                                                        updateLauncherSoundPreset(index) {
                                                            it.copy(mode = mode)
                                                        }
                                                    },
                                                    onAlertVolumeSelected = { alertVolume ->
                                                        updateLauncherSoundPreset(index) {
                                                            it.copy(alertVolume = alertVolume)
                                                        }
                                                    },
                                                )
                                            }
                                        }
                                    }

                                    SettingsSectionCard(title = "Access") {
                                        Text(
                                            text = if (hasSoundPolicyPermission) {
                                                "Sound Policy Access is granted. Torchlight can control the system sound mode."
                                            } else {
                                                "Grant Sound Policy Access if Torchlight cannot change Ring, Vibrate, or Silent on this device."
                                            },
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                        )
                                        TextButton(
                                            onClick = {
                                                settingsLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                                            },
                                        ) {
                                            Text(
                                                if (hasSoundPolicyPermission) {
                                                    "Review Sound Policy Access"
                                                } else {
                                                    "Grant Sound Policy Access"
                                                },
                                            )
                                        }
                                    }
                                }
                            }

                            LauncherSettingsCategory.KEYBOARD -> {
                                val letters = remember { ('A'..'Z').toList() }
                                LazyColumn(
                                    modifier = Modifier.weight(1f, fill = true),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(
                                        start = 12.dp,
                                        end = 12.dp,
                                        bottom = 28.dp,
                                    ),
                                ) {
                                    item {
                                        SettingsSectionCard(title = "Physical Keyboard") {
                                            SettingsToggleRow(
                                                title = "Hold-to-launch shortcuts",
                                                subtitle = "Hold a mapped letter key on the home screen to open its app.",
                                                checked = keyboardHoldShortcutsEnabled,
                                                onCheckedChange = { checked ->
                                                    keyboardHoldShortcutsEnabled = checked
                                                    writeKeyboardHoldShortcutsEnabledSetting(context, checked)
                                                },
                                            )
                                            Text(
                                                text = "Letter shortcuts only trigger when search is empty.",
                                                color = Color.White.copy(alpha = 0.72f),
                                                fontSize = 11.sp,
                                            )
                                        }
                                    }
                                    items(letters) { letter ->
                                        val mappedPackage = keyboardHoldShortcutMap[letter.lowercaseChar()]
                                        val mappedLabel = allKnownApps
                                            .firstOrNull { it.packageName == mappedPackage }
                                            ?.label
                                            ?: if (mappedPackage.isNullOrBlank()) "Not set" else mappedPackage

                                        KeyboardShortcutRow(
                                            letter = letter,
                                            mappedLabel = mappedLabel,
                                            enabled = keyboardHoldShortcutsEnabled,
                                            onSet = {
                                                keyboardShortcutPickerTarget = letter.toString()
                                                keyboardShortcutPickerQuery = ""
                                            },
                                            onClear = { saveKeyboardShortcutMapping(letter.lowercaseChar(), null) },
                                        )
                                    }
                                }
                            }

                            LauncherSettingsCategory.PERMISSIONS -> {
                                val completedSetupSteps = listOf(
                                    hasNotificationAccess,
                                    hasCalendarPermission,
                                    hasSoundPolicyPermission,
                                    selectedAppLanguage != null,
                                    selectedDeviceLayoutProfile != null,
                                    isDefaultLauncher,
                                    guidedSetupConfirmed,
                                ).count { it }
                                Column(
                                    modifier = Modifier
                                        .weight(1f, fill = true)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp)
                                        .padding(bottom = 24.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    SettingsSectionCard(title = "Setup Status") {
                                        SetupProgressConsole(
                                            completedSteps = completedSetupSteps,
                                            totalSteps = 7,
                                        )
                                        Text(
                                            text = if (completedSetupSteps == 7) {
                                                "Torchlight is ready. Reopen guided setup any time to review access or onboarding choices."
                                            } else {
                                                "Complete the remaining setup items, or open the guided flow for step-by-step help."
                                            },
                                            color = BB7_SECONDARY_TEXT,
                                            fontSize = 11.sp,
                                        )
                                        SettingsActionRow(
                                            title = "Guided setup",
                                            subtitle = "Review every required step in one focused flow.",
                                            actionLabel = openGuidedSetupLabel(effectiveAppLanguage),
                                            onClick = {
                                                dismissLauncherSettings()
                                                showSetupDialog = true
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Device Access") {
                                        SettingsQuickLinkRow(
                                            title = notificationAccessStepTitle(effectiveAppLanguage),
                                            value = if (hasNotificationAccess) "Ready" else "Required",
                                            subtitle = "Notification Hub access",
                                            active = hasNotificationAccess,
                                            onClick = {
                                                settingsLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                                            },
                                        )
                                        SettingsQuickLinkRow(
                                            title = calendarAccessStepTitle(effectiveAppLanguage),
                                            value = if (hasCalendarPermission) "Ready" else "Required",
                                            subtitle = "Upcoming events below the clock",
                                            active = hasCalendarPermission,
                                            onClick = {
                                                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                                            },
                                        )
                                        SettingsQuickLinkRow(
                                            title = soundPolicyStepTitle(effectiveAppLanguage),
                                            value = if (hasSoundPolicyPermission) "Ready" else "Required",
                                            subtitle = "Ring, vibrate, silent, and DnD control",
                                            active = hasSoundPolicyPermission,
                                            onClick = {
                                                settingsLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                                            },
                                        )
                                        SettingsQuickLinkRow(
                                            title = defaultLauncherStepTitle(effectiveAppLanguage),
                                            value = if (isDefaultLauncher) "Ready" else "Required",
                                            subtitle = "Use Torchlight when you press Home",
                                            active = isDefaultLauncher,
                                            onClick = {
                                                requestSetDefaultLauncher(context) { intent ->
                                                    settingsLauncher.launch(intent)
                                                }
                                            },
                                        )
                                    }

                                    SettingsSectionCard(title = "Language & Layout") {
                                        SettingsActionRow(
                                            title = appLanguageStepTitle(effectiveAppLanguage),
                                            subtitle = "Language used throughout Torchlight.",
                                            actionLabel = appLanguageSelectionLabel,
                                            onClick = { appLanguagePickerOpen = true },
                                        )
                                        SettingsActionRow(
                                            title = deviceLayoutStepTitle(effectiveAppLanguage),
                                            subtitle = "Tune interface density for this device.",
                                            actionLabel = selectedDeviceLayoutLabel,
                                            onClick = { deviceLayoutPickerOpen = true },
                                        )
                                    }

                                    SettingsSectionCard(title = "Help & Recovery") {
                                        SettingsToggleRow(
                                            title = "Setup reminders",
                                            subtitle = "Show the setup reminder on launch when required access is missing.",
                                            checked = showSetupReminders,
                                            onCheckedChange = { checked ->
                                                showSetupReminders = checked
                                                writeSetupRemindersSetting(context, checked)
                                                if (!checked) {
                                                    showSetupDialog = false
                                                } else {
                                                    refreshSetupState()
                                                }
                                            },
                                        )
                                        SettingsActionRow(
                                            title = "Feature walkthrough",
                                            subtitle = "Replay the gesture and customization tour.",
                                            actionLabel = "View",
                                            onClick = {
                                                dismissLauncherSettings()
                                                launchWalkthrough()
                                            },
                                        )
                                        SettingsActionRow(
                                            title = "Release notes",
                                            subtitle = "See what changed in the installed version.",
                                            actionLabel = "View",
                                            onClick = {
                                                dismissLauncherSettings()
                                                val cachedNotes = currentReleaseNotes
                                                if (
                                                    releaseNotesLoading ||
                                                    (
                                                        cachedNotes != null &&
                                                            (
                                                                cachedNotes.versionCode == appVersionCode ||
                                                                    cachedNotes.versionName == appVersionName
                                                                )
                                                        )
                                                ) {
                                                    releaseNotesErrorMessage = null
                                                    showReleaseNotesDialog = true
                                                } else {
                                                    requestCurrentReleaseNotes(showDialogWhileLoading = true)
                                                }
                                            },
                                        )
                                        SettingsActionRow(
                                            title = "Reset launcher settings",
                                            subtitle = "Restore preferences and layout. Hidden apps and stored app data stay untouched.",
                                            actionLabel = "Reset",
                                            onClick = { showResetSettingsDialog = true },
                                        )
                                    }
                                }
                            }

                            }
                        }
                    }
                }
            }
        }
    }

    val keyboardPickerLetter = keyboardShortcutPickerTarget?.firstOrNull()?.uppercaseChar()
    if (showLauncherSettingsDialog && keyboardPickerLetter != null) {
        val keyboardPickerApps = remember(allVisibleAppsAlphabetical, keyboardShortcutPickerQuery) {
            val normalized = keyboardShortcutPickerQuery.trim().lowercase(Locale.getDefault())
            val base = allVisibleAppsAlphabetical.sortedBy { it.label.lowercase(Locale.getDefault()) }
            if (normalized.isBlank()) {
                base
            } else {
                base.filter { app ->
                    app.label.lowercase(Locale.getDefault()).contains(normalized) ||
                        app.packageName.lowercase(Locale.getDefault()).contains(normalized)
                }
            }
        }

        AlertDialog(
            onDismissRequest = { keyboardShortcutPickerTarget = null },
            title = { Text("Map Key $keyboardPickerLetter") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = keyboardShortcutPickerQuery,
                        onValueChange = { keyboardShortcutPickerQuery = it },
                        singleLine = true,
                        placeholder = { Text("Search apps") },
                        textStyle = TextStyle(color = Color.White),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (keyboardPickerApps.isEmpty()) {
                        Text(
                            text = "No apps found",
                            color = Color.White.copy(alpha = 0.74f),
                            fontSize = 12.sp,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            items(keyboardPickerApps, key = { it.packageName }) { app ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            saveKeyboardShortcutMapping(
                                                keyboardPickerLetter.lowercaseChar(),
                                                app.packageName,
                                            )
                                            keyboardShortcutPickerTarget = null
                                        },
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = app.label,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = app.packageName,
                                            color = Color.White.copy(alpha = 0.64f),
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val hasMapping = keyboardHoldShortcutMap.containsKey(keyboardPickerLetter.lowercaseChar())
                if (hasMapping) {
                    TextButton(
                        onClick = {
                            saveKeyboardShortcutMapping(keyboardPickerLetter.lowercaseChar(), null)
                            keyboardShortcutPickerTarget = null
                        },
                    ) {
                        Text("Clear")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { keyboardShortcutPickerTarget = null }) {
                    Text("Close")
                }
            },
        )
    }

    if (showLauncherSettingsDialog && fontPickerOpen) {
        SystemFontPickerDialog(
            options = systemFontOptions,
            selectedPath = selectedSystemFontPath,
            onDismiss = { fontPickerOpen = false },
            onSelectDefault = {
                selectedSystemFontPath = null
                writeSystemFontPathSetting(context, null)
                fontPickerOpen = false
            },
            onSelect = { option ->
                selectedSystemFontPath = option.path
                writeSystemFontPathSetting(context, option.path)
                fontPickerOpen = false
            },
        )
    }

    if (appLanguagePickerOpen) {
        AppLanguagePickerDialog(
            selected = selectedAppLanguage,
            onDismiss = { appLanguagePickerOpen = false },
            onSelect = { language -> applyAppLanguage(language) },
            uiLanguage = effectiveAppLanguage,
        )
    }

    if (deviceLayoutPickerOpen) {
        DeviceLayoutPickerDialog(
            selected = selectedDeviceLayoutProfile,
            uiLanguage = effectiveAppLanguage,
            onDismiss = { deviceLayoutPickerOpen = false },
            onSelect = { profile -> applyDeviceLayoutProfile(profile) },
        )
    }

    val activeDrawerFolderEditorState = drawerFolderEditorState
    if (showLauncherSettingsDialog && activeDrawerFolderEditorState != null) {
        DrawerFolderEditorDialog(
            state = activeDrawerFolderEditorState,
            apps = allAppsAlphabetical,
            onDismiss = { drawerFolderEditorState = null },
            onSave = { originalName, name, packageNames, iconId ->
                upsertDrawerFolder(
                    originalName = originalName,
                    name = name,
                    packageNames = packageNames,
                    iconId = iconId,
                )
                drawerFolderEditorState = null
            },
        )
    }

    val activeDrawerPanelEditorState = drawerPanelEditorState
    if (showLauncherSettingsDialog && activeDrawerPanelEditorState != null) {
        DrawerPanelEditorDialog(
            state = activeDrawerPanelEditorState,
            apps = drawerPanelPickerApps,
            onDismiss = { drawerPanelEditorState = null },
            onSave = { originalName, name, packageNames ->
                upsertDrawerPanel(
                    originalName = originalName,
                    name = name,
                    packageNames = packageNames,
                )
                drawerPanelEditorState = null
            },
        )
    }

    drawerFolderPendingDeleteName?.let { folderName ->
        if (showLauncherSettingsDialog) {
            AlertDialog(
                onDismissRequest = { drawerFolderPendingDeleteName = null },
                title = { Text("Delete Folder") },
                text = { Text("Delete \"$folderName\" from the app drawer?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            deleteDrawerFolder(folderName)
                            drawerFolderPendingDeleteName = null
                        },
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { drawerFolderPendingDeleteName = null }) {
                        Text("Cancel")
                    }
                },
            )
        }
    }

    drawerPanelPendingDeleteName?.let { panelName ->
        if (showLauncherSettingsDialog) {
            AlertDialog(
                onDismissRequest = { drawerPanelPendingDeleteName = null },
                title = { Text("Delete Panel") },
                text = { Text("Delete \"$panelName\" from the app drawer panel bar?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            deleteDrawerPanel(panelName)
                            drawerPanelPendingDeleteName = null
                        },
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { drawerPanelPendingDeleteName = null }) {
                        Text("Cancel")
                    }
                },
            )
        }
    }

    if (showResetSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showResetSettingsDialog = false },
            title = { Text("Reset All Settings") },
            text = {
                Text(
                    "Reset Torchlight's launcher settings back to defaults? This clears drawer folders, keyboard shortcuts, and saved layout preferences.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { resetLauncherSettingsToDefaults() },
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetSettingsDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About Torchlight Launcher") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    GhostPixelBrandMark()
                    Text("Version: ${formatAppVersionLabel(appVersionName, appVersionCode)}")
                    Text("Developer: Ghost Pixel")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showWalkthroughDialog) {
        FirstLaunchWalkthroughDialog(
            language = effectiveAppLanguage,
            steps = walkthroughSteps,
            selectedMode = selectedLauncherModePreset,
            selectedIconPackLabel = selectedIconPackLabel,
            selectedIconPack = activeIconPackSelection,
            iconPackOptions = iconPackOptions,
            onModeSelected = { preset ->
                applyLauncherModePreset(preset)
            },
            onIconPackSelected = { selection ->
                applyActiveIconPackSelection(selection)
            },
            onDismiss = { dismissWalkthrough(markCompleted = true) },
            onComplete = { dismissWalkthrough(markCompleted = true) },
        )
    }

    if (showFeedbackDialog) {
        FeedbackDialog(
            submitting = submittingFeedback,
            onDismiss = {
                if (!submittingFeedback) {
                    showFeedbackDialog = false
                }
            },
            onSubmit = { email, category, notes ->
                if (submittingFeedback) return@FeedbackDialog
                submittingFeedback = true
                submitFeedbackToFirebase(
                    context = context,
                    email = email,
                    category = category,
                    notes = notes,
                    appVersionName = appVersionName,
                ) { result ->
                    submittingFeedback = false
                    result.onSuccess {
                        showFeedbackDialog = false
                        Toast.makeText(context, "Feedback submitted. Thanks!", Toast.LENGTH_SHORT).show()
                    }.onFailure { error ->
                        Toast.makeText(
                            context,
                            mapFeedbackErrorToMessage(error),
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            },
        )
    }

    if (showReleaseNotesDialog) {
        ReleaseNotesDialog(
            appVersionName = appVersionName,
            releaseNotes = currentReleaseNotes,
            loading = releaseNotesLoading,
            errorMessage = releaseNotesErrorMessage,
            onDismiss = { dismissReleaseNotesDialog() },
            onRetry = { requestCurrentReleaseNotes(showDialogWhileLoading = true) },
        )
    }

    if (showSetupDialog) {
        Dialog(
            onDismissRequest = { showSetupDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black.copy(alpha = 0.99f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BB7_SETTINGS_BACKGROUND)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BlackberrySettingsHeader(
                        title = "Torchlight Setup",
                        backLabel = null,
                        closeLabel = closeLabel(effectiveAppLanguage),
                        onBack = {},
                        onClose = { showSetupDialog = false },
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SetupIdentityPanel(
                            selectedMode = selectedLauncherModePreset,
                            selectedIconPackLabel = selectedIconPackLabel,
                            selectedIconPack = activeIconPackSelection,
                            iconPackOptions = iconPackOptions,
                            onModeSelected = { preset ->
                                applyLauncherModePreset(preset)
                            },
                            onIconPackSelected = { selection ->
                                applyActiveIconPackSelection(selection)
                            },
                        )

                        SetupFeatureTourCard(
                            onStartTour = { launchWalkthrough(returnToSetup = true) },
                        )

                        SetupProgressConsole(
                            completedSteps = listOf(
                                hasNotificationAccess,
                                hasCalendarPermission,
                                hasSoundPolicyPermission,
                                selectedAppLanguage != null,
                                selectedDeviceLayoutProfile != null,
                                isDefaultLauncher,
                                guidedSetupConfirmed,
                            ).count { it },
                            totalSteps = 7,
                        )

                        SettingsListHeader(
                            title = "Essential access",
                            subtitle = setupDialogSummary(effectiveAppLanguage),
                        )

                        SetupStepCard(
                            step = 1,
                            title = notificationAccessStepTitle(effectiveAppLanguage),
                            description = notificationAccessStepDescription(effectiveAppLanguage),
                            granted = hasNotificationAccess,
                            actionLabel = notificationAccessStepAction(effectiveAppLanguage),
                            enabled = true,
                            heading = setupStepHeading(effectiveAppLanguage, 1, notificationAccessStepTitle(effectiveAppLanguage)),
                            completedLabel = setupGrantedLabel(effectiveAppLanguage),
                            pendingLabel = setupRequiredLabel(effectiveAppLanguage),
                            onClick = {
                                settingsLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            },
                        )

                        SetupStepCard(
                            step = 2,
                            title = calendarAccessStepTitle(effectiveAppLanguage),
                            description = calendarAccessStepDescription(effectiveAppLanguage),
                            granted = hasCalendarPermission,
                            actionLabel = calendarAccessStepAction(effectiveAppLanguage),
                            enabled = true,
                            heading = setupStepHeading(effectiveAppLanguage, 2, calendarAccessStepTitle(effectiveAppLanguage)),
                            completedLabel = setupGrantedLabel(effectiveAppLanguage),
                            pendingLabel = setupRequiredLabel(effectiveAppLanguage),
                            onClick = {
                                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                            },
                        )

                        SetupStepCard(
                            step = 3,
                            title = soundPolicyStepTitle(effectiveAppLanguage),
                            description = soundPolicyStepDescription(effectiveAppLanguage),
                            granted = hasSoundPolicyPermission,
                            actionLabel = soundPolicyStepAction(effectiveAppLanguage),
                            enabled = true,
                            heading = setupStepHeading(effectiveAppLanguage, 3, soundPolicyStepTitle(effectiveAppLanguage)),
                            completedLabel = setupGrantedLabel(effectiveAppLanguage),
                            pendingLabel = setupRequiredLabel(effectiveAppLanguage),
                            onClick = {
                                settingsLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                            },
                        )

                        SetupStepCard(
                            step = 4,
                            title = appLanguageStepTitle(effectiveAppLanguage),
                            description = appLanguageStepDescription(
                                language = effectiveAppLanguage,
                                currentSelection = appLanguageSelectionLabel,
                                isSelected = selectedAppLanguage != null,
                            ),
                            granted = selectedAppLanguage != null,
                            actionLabel = if (selectedAppLanguage != null) {
                                changeAppLanguageAction(effectiveAppLanguage)
                            } else {
                                chooseAppLanguageAction(effectiveAppLanguage)
                            },
                            enabled = hasNotificationAccess && hasCalendarPermission && hasSoundPolicyPermission,
                            disabledHint = permissionsStepCountHint(effectiveAppLanguage),
                            heading = setupStepHeading(effectiveAppLanguage, 4, appLanguageStepTitle(effectiveAppLanguage)),
                            completedLabel = setupSelectedLabel(effectiveAppLanguage),
                            pendingLabel = setupRequiredLabel(effectiveAppLanguage),
                            showActionWhenGranted = true,
                            onClick = {
                                appLanguagePickerOpen = true
                            },
                        )

                        SetupStepCard(
                            step = 5,
                            title = deviceLayoutStepTitle(effectiveAppLanguage),
                            description = deviceLayoutStepDescription(
                                language = effectiveAppLanguage,
                                currentSelection = selectedDeviceLayoutProfile?.label,
                            ),
                            granted = selectedDeviceLayoutProfile != null,
                            actionLabel = if (selectedDeviceLayoutProfile != null) {
                                changeDeviceLayoutAction(effectiveAppLanguage)
                            } else {
                                chooseDeviceLayoutAction(effectiveAppLanguage)
                            },
                            enabled = hasNotificationAccess &&
                                hasCalendarPermission &&
                                hasSoundPolicyPermission &&
                                selectedAppLanguage != null,
                            disabledHint = permissionsAndLanguageStepCountHint(effectiveAppLanguage),
                            heading = setupStepHeading(effectiveAppLanguage, 5, deviceLayoutStepTitle(effectiveAppLanguage)),
                            completedLabel = setupSelectedLabel(effectiveAppLanguage),
                            pendingLabel = setupRequiredLabel(effectiveAppLanguage),
                            showActionWhenGranted = true,
                            onClick = {
                                deviceLayoutPickerOpen = true
                            },
                        )

                        SetupStepCard(
                            step = 6,
                            title = defaultLauncherStepTitle(effectiveAppLanguage),
                            description = defaultLauncherStepDescription(effectiveAppLanguage),
                            granted = isDefaultLauncher,
                            actionLabel = defaultLauncherStepAction(effectiveAppLanguage),
                            enabled = hasNotificationAccess &&
                                hasCalendarPermission &&
                                hasSoundPolicyPermission &&
                                selectedAppLanguage != null &&
                                selectedDeviceLayoutProfile != null,
                            disabledHint = stepsOneToFourHint(effectiveAppLanguage),
                            heading = setupStepHeading(effectiveAppLanguage, 6, defaultLauncherStepTitle(effectiveAppLanguage)),
                            completedLabel = setupGrantedLabel(effectiveAppLanguage),
                            pendingLabel = setupRequiredLabel(effectiveAppLanguage),
                            onClick = {
                                requestSetDefaultLauncher(context) { intent ->
                                    settingsLauncher.launch(intent)
                                }
                            },
                        )

                        SetupStepCard(
                            step = 7,
                            title = finishSetupStepTitle(effectiveAppLanguage),
                            description = finishSetupStepDescription(
                                language = effectiveAppLanguage,
                                isFinished = guidedSetupConfirmed,
                            ),
                            granted = guidedSetupConfirmed,
                            actionLabel = finishSetupStepAction(effectiveAppLanguage),
                            enabled = setupPrerequisitesComplete(),
                            disabledHint = stepsOneToFiveHint(effectiveAppLanguage),
                            heading = setupStepHeading(effectiveAppLanguage, 7, finishSetupStepTitle(effectiveAppLanguage)),
                            completedLabel = setupDoneLabel(effectiveAppLanguage),
                            pendingLabel = setupRequiredLabel(effectiveAppLanguage),
                            onClick = { finishGuidedSetup() },
                        )
                    }
                }
            }
        }
    }

        contextMenuState?.let { menuState ->
            val app = menuState.app
            val menuCategory = menuState.builtInCategory
            val pinnedKey = menuCategory?.let { category -> pinKeyFor(category, app) }
            val isPinnedToTop = when (menuCategory) {
                TrayCategory.ALL -> pinnedKey != null && allPinnedKeySet.contains(pinnedKey)
                TrayCategory.FAVORITES -> pinnedKey != null && favoritePinnedKeySet.contains(pinnedKey)
                TrayCategory.RECENT -> pinnedKey != null && recentPinnedKeySet.contains(pinnedKey)
                TrayCategory.WORK -> pinnedKey != null && workPinnedKeySet.contains(pinnedKey)
                null -> false
            }
            AppContextMenuDialog(
                app = app,
                isFavorite = !app.isWorkProfile && uiState.favorites.contains(app.packageName),
                isMovedToWork = !app.isWorkProfile && manualWorkPackages.contains(app.packageName),
                isPinnedToTop = isPinnedToTop,
                allowRearrange = menuState.allowRearrange,
                allowFavorite = !app.isWorkProfile,
                allowHiddenToggle = !app.isWorkProfile,
                allowCustomIcon = !app.isWorkProfile,
                allowUninstall = !app.isWorkProfile,
                allowWorkToggle = !app.isWorkProfile,
                allowPinToTop = menuCategory != null,
                isHidden = app.hidden,
                onDismiss = { contextMenuState = null },
                onLaunch = {
                    viewModel.launchApp(app)
                    contextMenuState = null
                },
                onAppInfo = {
                    context.startActivity(viewModel.appInfoIntent(app.packageName))
                    contextMenuState = null
                },
                onRearrange = {
                    contextMenuState = null
                    prepareAllDrawerForManualReorder(showToast = true)
                    allDrawerEditTargetPackageName = app.packageName
                    allDrawerEditMode = true
                    selectedPanelId = ALL_PANEL_ID
                    hideAllDrawerSearch(clearQuery = true)
                    drawerAnimationJob?.cancel()
                    scope.launch {
                        if (realCategoryIndex() != allCategoryPage) {
                            pagerState.animateScrollToPage(nearestVirtualPage(allCategoryPage))
                        }
                        drawerProgress = 1f
                    }
                },
                onToggleFavorite = {
                    viewModel.setFavorite(app.packageName, !uiState.favorites.contains(app.packageName))
                },
                onToggleHidden = {
                    viewModel.toggleHidden(app.packageName, !app.hidden)
                    contextMenuState = null
                },
                hasCustomIcon = customIconOverrides.containsKey(app.packageName),
                onSetCustomIcon = {
                    customIconPickerApp = app
                    contextMenuState = null
                },
                onResetCustomIcon = {
                    setCustomIconOverride(app.packageName, null)
                    contextMenuState = null
                },
                onToggleWork = {
                    setManualWorkPackage(app.packageName, !manualWorkPackages.contains(app.packageName))
                    contextMenuState = null
                },
                onTogglePinToTop = {
                    menuCategory?.let { category ->
                        setAppPinnedToTop(
                            category = category,
                            app = app,
                            enabled = !isPinnedToTop,
                            fallbackAllKeys = if (category == TrayCategory.ALL) effectiveAllPinnedKeys else emptyList(),
                        )
                    }
                    contextMenuState = null
                },
                onUninstall = {
                    runCatching {
                        context.startActivity(viewModel.uninstallIntent(app.packageName))
                    }.onFailure {
                        runCatching {
                            context.startActivity(viewModel.appInfoIntent(app.packageName))
                        }
                        Toast.makeText(context, "Uninstall screen unavailable", Toast.LENGTH_SHORT).show()
                    }
                    contextMenuState = null
                },
            )
        }
	    }

        customIconPickerApp?.let { app ->
            CustomIconPickerDialog(
                app = app,
                bundledIconPacks = bundledIconPacks,
                installedIconPacks = installedIconPacks,
                importedIconPack = importedIconPack,
                selectedIconUri = customIconOverrides[app.packageName],
                onDismiss = { customIconPickerApp = null },
                onSelectIcon = { iconUri ->
                    setCustomIconOverride(app.packageName, iconUri)
                    customIconPickerApp = null
                },
                onResetIcon = {
                    setCustomIconOverride(app.packageName, null)
                    customIconPickerApp = null
                },
            )
        }
	}


		@Composable
private fun FirstLaunchWalkthroughDialog(
    language: AppLanguage,
    steps: List<WalkthroughStep>,
    selectedMode: LauncherModePreset,
    selectedIconPackLabel: String,
    selectedIconPack: String?,
    iconPackOptions: List<Pair<String, String?>>,
    onModeSelected: (LauncherModePreset) -> Unit,
    onIconPackSelected: (String?) -> Unit,
    onDismiss: () -> Unit,
    onComplete: () -> Unit,
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val totalSteps = steps.size
    val current = steps[stepIndex]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black.copy(alpha = 0.99f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BB7_SETTINGS_BACKGROUND)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BlackberrySettingsHeader(
                    title = walkthroughDialogTitle(language),
                    backLabel = null,
                    closeLabel = walkthroughCloseLabel(language),
                    onBack = {},
                    onClose = onDismiss,
                )

                WalkthroughRetroProgress(
                    progressLabel = walkthroughProgressLabel(language, stepIndex + 1, totalSteps),
                    stepIndex = stepIndex,
                    totalSteps = totalSteps,
                    accentColor = current.accentColor,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WalkthroughPreviewCard(
                        step = current,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(292.dp),
                    )

                    SettingsSectionCard(title = current.title) {
                        Text(
                            text = current.description,
                            color = BB7_PRIMARY_TEXT,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                        current.highlights.forEach { highlight ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(7.dp)
                                        .background(current.accentColor)
                                        .border(1.dp, Color.White.copy(alpha = 0.42f)),
                                )
                                Text(
                                    text = highlight,
                                    color = BB7_SECONDARY_TEXT,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        WalkthroughActionHint(
                            label = walkthroughTryNextLabel(language),
                            text = current.actionHint,
                            accentColor = current.accentColor,
                        )

                        if (current.preview == WalkthroughPreviewKind.CUSTOMIZE) {
                            SettingsListHeader(
                                title = "Choose your launcher identity",
                                subtitle = "You can switch modes and icon packs here now, or change them later from Launcher Settings.",
                            )
                            RetroLauncherModeSelector(
                                selectedMode = selectedMode,
                                onModeSelected = onModeSelected,
                            )
                            SettingsChoiceRow(
                                title = "Icon pack",
                                subtitle = "Classic mode starts with Classic 7, but any bundled, installed, or imported pack can be mixed with either mode.",
                                selectedLabel = selectedIconPackLabel,
                                selectedValue = selectedIconPack,
                                options = iconPackOptions,
                                onSelected = onIconPackSelected,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RetroNavigationButton(
                        label = walkthroughBackLabel(language),
                        onClick = { stepIndex -= 1 },
                        enabled = stepIndex > 0,
                        selected = false,
                        modifier = Modifier.weight(1f),
                    )
                    RetroNavigationButton(
                        label = if (stepIndex == totalSteps - 1) {
                            walkthroughDoneLabel(language)
                        } else {
                            walkthroughNextLabel(language)
                        },
                        onClick = {
                            if (stepIndex == totalSteps - 1) {
                                onComplete()
                            } else {
                                stepIndex += 1
                            }
                        },
                        enabled = true,
                        selected = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupFeatureTourCard(
    onStartTour: () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    Surface(
        shape = shape,
        color = BB7_PANEL_COLOR,
        border = BorderStroke(1.dp, BB7_DIVIDER_COLOR),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BB7_SECTION_HEADER_BRUSH)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "FEATURE TOUR",
                    color = BB7_GOLD,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
            HorizontalDivider(color = BB7_BEVEL_DARK, thickness = 1.dp)
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(
                    text = "Learn the Torchlight workflow",
                    color = BB7_PRIMARY_TEXT,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Preview the home screen, flawless drawer, Hub, folders, and customization. The final module also lets you compare Classic and Modern again.",
                    color = BB7_SECONDARY_TEXT,
                    fontSize = 12.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SetupFeatureChip(label = "HOME", accentColor = Color(0xFF5EA8FF), modifier = Modifier.weight(1f))
                    SetupFeatureChip(label = "HUB", accentColor = Color(0xFF63C5A1), modifier = Modifier.weight(1f))
                    SetupFeatureChip(label = "STYLE", accentColor = Color(0xFFFFB15A), modifier = Modifier.weight(1f))
                }
                RetroNavigationButton(
                    label = "START TOUR",
                    onClick = onStartTour,
                    enabled = true,
                    selected = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SetupFeatureChip(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(3.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BB7_ROW_BRUSH)
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(accentColor)
                    .border(1.dp, Color.White.copy(alpha = 0.42f)),
            )
            Text(
                text = label,
                color = BB7_PRIMARY_TEXT,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

@Composable
private fun WalkthroughPreviewCard(
    step: WalkthroughStep,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF020305),
        border = BorderStroke(1.dp, step.accentColor.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(3.dp),
                color = Color(0xFF080C12),
                border = BorderStroke(1.dp, BB7_DIVIDER_COLOR),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    step.accentColor.copy(alpha = 0.18f),
                                    Color(0xFF101722).copy(alpha = 0.98f),
                                    Color(0xFF030508),
                                ),
                            ),
                        )
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                ) {
                    when (step.preview) {
                        WalkthroughPreviewKind.HOME -> WalkthroughHomePreview()
                        WalkthroughPreviewKind.DRAWER -> WalkthroughDrawerPreview()
                        WalkthroughPreviewKind.HUB -> WalkthroughHubPreview()
                        WalkthroughPreviewKind.FOLDERS -> WalkthroughFolderPreview()
                        WalkthroughPreviewKind.CUSTOMIZE -> WalkthroughCustomizePreview()
                    }
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(2.dp))
                    .border(1.dp, step.accentColor.copy(alpha = 0.38f), RoundedCornerShape(2.dp))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(step.accentColor),
                )
                Text(
                    text = "LIVE PREVIEW",
                    color = BB7_PRIMARY_TEXT,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                )
            }
        }
    }
}

@Composable
private fun WalkthroughHomePreview() {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column {
                Text(
                    text = "Tue 29 Mar",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                )
                Text(
                    text = "8:12",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 34.sp,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.size(28.dp),
                    ) {}
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.08f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                    text = "Next: Design review  •  9:00 AM",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Next: Client call  •  11:30 AM",
                    color = Color.White.copy(alpha = 0.74f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.TopEnd,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxSize(),
                    ) {}
                    if (index == 1 || index == 3) {
                        BlackberryNotificationBadge(
                            modifier = Modifier.offset(x = 3.dp, y = (-3).dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkthroughDrawerPreview() {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.08f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Li",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            listOf("Favorites", "All", "Recent", "Work").forEachIndexed { index, label ->
                Text(
                    text = label,
                    color = if (index == 1) Color.White else Color.White.copy(alpha = 0.52f),
                    fontSize = 12.sp,
                    fontWeight = if (index == 1) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        repeat(2) { rowIndex ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                repeat(4) { index ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = if (rowIndex == 0 && index < 2) 0.16f else 0.08f),
                            modifier = Modifier.size(44.dp),
                        ) {}
                        Text(
                            text = if (rowIndex == 0 && index == 0) "LinkedIn" else "App",
                            color = Color.White.copy(alpha = 0.76f),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 54.dp, height = 14.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.16f)),
        )
    }
}

@Composable
private fun WalkthroughHubPreview() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Notification Hub",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        repeat(3) { index ->
            Box {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.38f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = if (index == 0) "Messages" else if (index == 1) "Email" else "Slack",
                            color = Color.White.copy(alpha = 0.76f),
                            fontSize = 11.sp,
                        )
                        Text(
                            text = if (index == 0) "Reply, clear, or pin without leaving Hub" else "Triage notifications fast",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (index == 0) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color(0x663A63A8), RoundedCornerShape(14.dp)),
                    )
                    Text(
                        text = "Reply",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WalkthroughFolderPreview() {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.size(52.dp),
            ) {}
            Text(
                text = "+",
                color = Color.White.copy(alpha = 0.76f),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.size(52.dp),
            ) {}
            Text(
                text = "=",
                color = Color.White.copy(alpha = 0.76f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFB15A).copy(alpha = 0.18f),
                border = BorderStroke(1.dp, Color(0xFFFFB15A).copy(alpha = 0.44f)),
                modifier = Modifier.size(56.dp),
            ) {}
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.08f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Rearranging mode",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                repeat(3) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(4) { column ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (row == 1 && column == 1) {
                                    Color(0xFFFFB15A).copy(alpha = 0.22f)
                                } else {
                                    Color.White.copy(alpha = 0.08f)
                                },
                                modifier = Modifier.size(30.dp),
                            ) {}
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Hold folders for rename and folder actions",
            color = Color.White.copy(alpha = 0.76f),
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun WalkthroughCustomizePreview() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "LAUNCHER IDENTITY",
            color = BB7_GOLD,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LauncherIdentityPreviewCard(
                title = "CLASSIC",
                subtitle = "Pull-down Hub\nClassic icons",
                selected = true,
                modifier = Modifier.weight(1f),
            )
            LauncherIdentityPreviewCard(
                title = "MODERN",
                subtitle = "Side Hub\nStock icons",
                selected = false,
                modifier = Modifier.weight(1f),
            )
        }

        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color.Black.copy(alpha = 0.42f),
            border = BorderStroke(1.dp, BB7_DIVIDER_COLOR),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = "ICON LIBRARY",
                    color = BB7_PRIMARY_TEXT,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                listOf("Classic 7", "Classic 10", "Stock / installed packs").forEachIndexed { index, label ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(
                                    if (index == 0) BB7_SELECTED_BRUSH else BB7_CONTROL_BRUSH,
                                    RoundedCornerShape(4.dp),
                                )
                                .border(1.dp, BB7_BEVEL_LIGHT, RoundedCornerShape(4.dp)),
                        )
                        Text(
                            text = label,
                            color = BB7_SECONDARY_TEXT,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Mix either mode with any icon pack.",
            color = BB7_SECONDARY_TEXT,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun LauncherIdentityPreviewCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) BB7_SELECTED_BRUSH else BB7_ROW_BRUSH)
            .border(
                1.dp,
                if (selected) Color.White.copy(alpha = 0.42f) else BB7_DIVIDER_COLOR,
                shape,
            )
            .padding(horizontal = 9.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(if (selected) Color(0xFFBFFFD7) else BB7_SECONDARY_TEXT.copy(alpha = 0.5f)),
            )
            Text(
                text = title,
                color = BB7_PRIMARY_TEXT,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
            )
        }
        Text(
            text = subtitle,
            color = if (selected) BB7_PRIMARY_TEXT.copy(alpha = 0.9f) else BB7_SECONDARY_TEXT,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
    }
}

@Composable
private fun GhostPixelBrandMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ghostpixel_logo),
        contentDescription = "Ghost Pixel logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .fillMaxWidth(0.9f)
            .aspectRatio(600f / 400f),
    )
}

@Composable
private fun ReleaseNotesDialog(
    appVersionName: String,
    releaseNotes: ReleaseNotesEntry?,
    loading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    val title = releaseNotes?.title ?: "Release Notes"
    val versionLabel = releaseNotes?.versionName?.takeIf { it.isNotBlank() } ?: appVersionName
    val bodyText = releaseNotes?.body?.trim().orEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF10172C).copy(alpha = 0.99f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Torchlight Launcher v$versionLabel",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp,
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.18f), thickness = 1.dp)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when {
                        loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Loading release notes...",
                                    color = Color.White.copy(alpha = 0.84f),
                                    fontSize = 14.sp,
                                )
                            }
                        }

                        errorMessage != null -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Release notes unavailable",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = errorMessage,
                                        color = Color.White.copy(alpha = 0.76f),
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                    )
                                }
                            }
                        }

                        releaseNotes != null -> {
                            releaseNotes.summary?.takeIf { it.isNotBlank() }?.let { summary ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "Overview",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = summary,
                                            color = Color.White.copy(alpha = 0.82f),
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                        )
                                    }
                                }
                            }

                            releaseNotes.publishedLabel?.takeIf { it.isNotBlank() }?.let { publishedLabel ->
                                Text(
                                    text = publishedLabel,
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                )
                            }

                            Text(
                                text = bodyText,
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                            )
                        }

                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No release notes are available for this version yet.",
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (errorMessage != null && !loading) {
                        Button(
                            onClick = onRetry,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Retry")
                        }
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (releaseNotes != null) "Done" else "Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackDialog(
    submitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (email: String, category: FeedbackCategory, notes: String) -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(FeedbackCategory.GENERAL) }
    var notes by rememberSaveable { mutableStateOf("") }

    val canSubmit = notes.trim().isNotBlank() && !submitting

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        cursorColor = Color.White,
        focusedBorderColor = Color.White.copy(alpha = 0.58f),
        unfocusedBorderColor = Color.White.copy(alpha = 0.24f),
        focusedLabelColor = Color.White.copy(alpha = 0.86f),
        unfocusedLabelColor = Color.White.copy(alpha = 0.62f),
        focusedPlaceholderColor = Color.White.copy(alpha = 0.42f),
        unfocusedPlaceholderColor = Color.White.copy(alpha = 0.34f),
    )

    Dialog(
        onDismissRequest = {
            if (!submitting) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = !submitting,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF10172C).copy(alpha = 0.99f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "Send Feedback",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    TextButton(
                        enabled = !submitting,
                        onClick = onDismiss,
                    ) {
                        Text("Close")
                    }
                }

                Text(
                    text = "Share bugs, ideas, or rough edges you notice while using Torchlight.",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 13.sp,
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.18f), thickness = 1.dp)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Want a reply?",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Add your email address if you want a follow-up about this feedback. Leave it blank and the feedback will be anonymous.",
                                color = Color.White.copy(alpha = 0.76f),
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        enabled = !submitting,
                        singleLine = true,
                        label = { Text("Email for a reply (optional)") },
                        placeholder = { Text("you@example.com") },
                        textStyle = TextStyle(color = Color.White),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = "Feedback type",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FeedbackCategory.entries.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !submitting) { category = item },
                                color = if (category == item) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = item.label,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                    )
                                    if (category == item) {
                                        Text(
                                            text = "Selected",
                                            color = Color.White.copy(alpha = 0.75f),
                                            fontSize = 11.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        enabled = !submitting,
                        minLines = 8,
                        maxLines = 12,
                        label = { Text("Notes") },
                        placeholder = { Text("Tell us what happened, what felt off, or what you want to see improved...") },
                        textStyle = TextStyle(color = Color.White),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextButton(
                        enabled = !submitting,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        enabled = canSubmit,
                        onClick = { onSubmit(email.trim(), category, notes.trim()) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (submitting) "Sending..." else "Submit")
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupIdentityPanel(
    selectedMode: LauncherModePreset,
    selectedIconPackLabel: String,
    selectedIconPack: String?,
    iconPackOptions: List<Pair<String, String?>>,
    onModeSelected: (LauncherModePreset) -> Unit,
    onIconPackSelected: (String?) -> Unit,
) {
    SettingsSectionCard(title = "Choose your Torchlight style") {
        Text(
            text = "Start with a complete personality, then mix in the icon set you want. Nothing here is permanent.",
            color = BB7_SECONDARY_TEXT,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
        RetroLauncherModeSelector(
            selectedMode = selectedMode,
            onModeSelected = onModeSelected,
        )
        SettingsChoiceRow(
            title = "Icon pack",
            subtitle = "Classic starts with Classic 7; Modern starts with stock icons. Override either with any bundled or installed pack.",
            selectedLabel = selectedIconPackLabel,
            selectedValue = selectedIconPack,
            options = iconPackOptions,
            onSelected = onIconPackSelected,
        )
        Text(
            text = "TIP  //  Mode controls workflow and Hub behavior. Icon packs only change the artwork.",
            color = BB7_GOLD,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.35.sp,
        )
    }
}

@Composable
private fun SetupProgressConsole(
    completedSteps: Int,
    totalSteps: Int,
) {
    val safeCompletedSteps = completedSteps.coerceIn(0, totalSteps)
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SETTINGS_SURFACE_HIGH)
            .border(1.dp, SETTINGS_BORDER, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "SETUP STATUS",
                color = SETTINGS_WARM,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
            )
            Text(
                text = "$safeCompletedSteps OF $totalSteps READY",
                color = if (safeCompletedSteps == totalSteps) Color(0xFF9BFFC5) else SETTINGS_TEXT,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(totalSteps) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (index < safeCompletedSteps) {
                                SETTINGS_ACCENT
                            } else {
                                SETTINGS_BORDER
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun SettingsQuickLinkRow(
    title: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    active: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(if (active) Color(0xFF77D9A0) else Color(0xFFD4A65F)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = SETTINGS_TEXT,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = subtitle,
                    color = SETTINGS_MUTED,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                color = if (active) Color(0xFF77D9A0) else Color(0xFFD4A65F),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 150.dp),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SETTINGS_MUTED,
                modifier = Modifier.size(17.dp),
            )
        }
        HorizontalDivider(
            color = SETTINGS_BORDER.copy(alpha = 0.72f),
            thickness = 1.dp,
        )
    }
}

@Composable
private fun RetroLauncherModeSelector(
    selectedMode: LauncherModePreset,
    onModeSelected: (LauncherModePreset) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        LauncherModePreset.entries.forEach { mode ->
            RetroLauncherModeCard(
                mode = mode,
                selected = mode == selectedMode,
                onClick = { onModeSelected(mode) },
            )
        }
    }
}

@Composable
private fun RetroLauncherModeCard(
    mode: LauncherModePreset,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) SETTINGS_ACCENT.copy(alpha = 0.08f)
                else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .border(
                        1.dp,
                        if (selected) SETTINGS_ACCENT else SETTINGS_MUTED,
                        RoundedCornerShape(2.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(SETTINGS_ACCENT),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.label,
                    color = SETTINGS_TEXT,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = mode.tagline,
                    color = SETTINGS_MUTED,
                    fontSize = 10.sp,
                )
            }
            Text(
                text = if (selected) "Active" else "",
                color = SETTINGS_ACCENT,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Text(
            text = mode.featureSummary,
            color = if (selected) SETTINGS_ACCENT else SETTINGS_MUTED.copy(alpha = 0.78f),
            fontSize = 9.sp,
            modifier = Modifier.padding(start = 23.dp),
        )
        HorizontalDivider(
            color = SETTINGS_BORDER.copy(alpha = 0.72f),
            thickness = 1.dp,
        )
    }
}

@Composable
private fun WalkthroughRetroProgress(
    progressLabel: String,
    stepIndex: Int,
    totalSteps: Int,
    accentColor: Color,
) {
    val shape = RoundedCornerShape(5.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BB7_ROW_BRUSH)
            .border(1.dp, BB7_DIVIDER_COLOR, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "TORCHLIGHT TRAINING MODULE",
                color = BB7_GOLD,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
            )
            Text(
                text = progressLabel,
                color = BB7_PRIMARY_TEXT,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(totalSteps) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .background(
                            when {
                                index == stepIndex -> accentColor
                                index < stepIndex -> Color(0xFF6FAF8D)
                                else -> Color.White.copy(alpha = 0.12f)
                            },
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.14f)),
                )
            }
        }
    }
}

@Composable
private fun WalkthroughActionHint(
    label: String,
    text: String,
    accentColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BB7_ROW_BRUSH, RoundedCornerShape(4.dp))
            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp)),
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .heightIn(min = 58.dp)
                .background(accentColor),
        )
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label.uppercase(Locale.getDefault()),
                color = accentColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
            )
            Text(
                text = text,
                color = BB7_PRIMARY_TEXT,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 17.sp,
            )
        }
    }
}

@Composable
private fun RetroNavigationButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(
                when {
                    !enabled -> BB7_ROW_BRUSH
                    selected -> BB7_SELECTED_BRUSH
                    else -> BB7_CONTROL_BRUSH
                },
            )
            .border(
                1.dp,
                if (enabled) BB7_BEVEL_LIGHT else BB7_DIVIDER_COLOR,
                shape,
            )
            .alpha(if (enabled) 1f else 0.46f)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(Locale.getDefault()),
            color = BB7_PRIMARY_TEXT,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
        )
    }
}

@Composable
private fun SetupStepCard(
    step: Int,
    title: String,
    description: String,
    granted: Boolean,
    actionLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
    disabledHint: String? = null,
    heading: String = "Step $step: $title",
    completedLabel: String = "Granted",
    pendingLabel: String = "Required",
    showActionWhenGranted: Boolean = false,
) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BB7_PANEL_COLOR)
            .border(1.dp, BB7_DIVIDER_COLOR, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BB7_SECTION_HEADER_BRUSH)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = heading,
                color = BB7_PRIMARY_TEXT,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (granted) completedLabel else pendingLabel,
                color = if (granted) Color(0xFF9BFFC5) else Color(0xFFFFD29B),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        HorizontalDivider(color = BB7_BEVEL_DARK, thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = description,
                color = BB7_SECONDARY_TEXT,
                fontSize = 12.sp,
            )

            if (!granted || showActionWhenGranted) {
                RetroNavigationButton(
                    label = actionLabel,
                    onClick = onClick,
                    enabled = enabled,
                    selected = !granted,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!enabled && !disabledHint.isNullOrBlank()) {
                    Text(
                        text = disabledHint,
                        color = BB7_SECONDARY_TEXT,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

private data class SelectionDialogOption<T>(
    val label: String,
    val value: T,
    val description: String? = null,
)

@Composable
private fun <T> ScrollableSelectionDialog(
    title: String,
    description: String,
    selectedValue: Any?,
    options: List<SelectionDialogOption<T>>,
    dismissLabel: String,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit,
    selectedBadgeLabel: String? = null,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black.copy(alpha = 0.99f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BB7_SETTINGS_BACKGROUND)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BlackberrySettingsHeader(
                    title = title,
                    backLabel = null,
                    closeLabel = dismissLabel,
                    onBack = {},
                    onClose = onDismiss,
                )

                SettingsListHeader(
                    title = title,
                    subtitle = description,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    options.forEach { option ->
                        val isSelected = option.value == selectedValue
                        val shape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (isSelected) BB7_SELECTED_BRUSH else BB7_ROW_BRUSH)
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White.copy(alpha = 0.36f) else BB7_DIVIDER_COLOR,
                                    shape,
                                )
                                .clickable { onSelect(option.value) },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = option.label,
                                    color = BB7_PRIMARY_TEXT,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                option.description?.takeIf { it.isNotBlank() }?.let { optionDescription ->
                                    Text(
                                        text = optionDescription,
                                        color = BB7_SECONDARY_TEXT,
                                        fontSize = 11.sp,
                                    )
                                }
                                if (isSelected && !selectedBadgeLabel.isNullOrBlank()) {
                                    Text(
                                        text = selectedBadgeLabel,
                                        color = Color(0xFFBFFFD7),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLanguagePickerDialog(
    selected: AppLanguage?,
    uiLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSelect: (AppLanguage) -> Unit,
) {
    ScrollableSelectionDialog(
        title = appLanguagePickerTitle(uiLanguage),
        description = appLanguagePickerDescription(uiLanguage),
        selectedValue = selected,
        options = AppLanguage.entries.map { language ->
            SelectionDialogOption(
                label = language.label,
                value = language,
                description = language.description,
            )
        },
        dismissLabel = closeLabel(uiLanguage),
        onDismiss = onDismiss,
        onSelect = onSelect,
        selectedBadgeLabel = setupSelectedLabel(uiLanguage),
    )
}

@Composable
private fun DeviceLayoutPickerDialog(
    selected: DeviceLayoutProfile?,
    uiLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSelect: (DeviceLayoutProfile) -> Unit,
) {
    ScrollableSelectionDialog(
        title = deviceLayoutPickerTitle(uiLanguage),
        description = deviceLayoutPickerDescription(uiLanguage),
        selectedValue = selected,
        options = DeviceLayoutProfile.entries.map { profile ->
            SelectionDialogOption(
                label = profile.label,
                value = profile,
                description = profile.description,
            )
        },
        dismissLabel = closeLabel(uiLanguage),
        onDismiss = onDismiss,
        onSelect = onSelect,
        selectedBadgeLabel = setupSelectedLabel(uiLanguage),
    )
}

@Composable
private fun LauncherSettingsHeader(
    sectionTitle: String,
    showBack: Boolean,
    onBack: () -> Unit,
    closeLabel: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SETTINGS_CANVAS),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(46.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (showBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back to settings",
                        tint = SETTINGS_ACCENT,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(onClick = onBack)
                            .padding(5.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(24.dp)
                            .background(SETTINGS_ACCENT),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                if (showBack) {
                    Text(
                        text = "SETTINGS",
                        color = SETTINGS_MUTED,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                }
                Text(
                    text = sectionTitle,
                    color = SETTINGS_TEXT,
                    fontSize = if (showBack) 18.sp else 21.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = closeLabel,
                tint = SETTINGS_MUTED,
                modifier = Modifier
                    .size(34.dp)
                    .clickable(onClick = onClose)
                    .padding(7.dp),
            )
        }
        HorizontalDivider(
            color = SETTINGS_BORDER,
            thickness = 1.dp,
        )
    }
}

@Composable
private fun SettingsCategoryDock(
    selected: LauncherSettingsCategory?,
    language: AppLanguage,
    onSelected: (LauncherSettingsCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(SETTINGS_SURFACE)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        LauncherSettingsCategory.entries.forEach { category ->
            SettingsCategoryDockItem(
                label = category.railLabel(language),
                selected = selected == category,
                onClick = { onSelected(category) },
            )
        }
    }
}

@Composable
private fun SettingsCategoryDockItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) SETTINGS_ACCENT else SETTINGS_MUTED,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(SETTINGS_ACCENT),
            )
        }
    }
}

@Composable
private fun BlackberrySettingsHeader(
    title: String,
    backLabel: String?,
    closeLabel: String,
    onBack: () -> Unit,
    onClose: () -> Unit,
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(shape)
            .background(BB7_HEADER_BRUSH)
            .border(1.dp, BB7_BEVEL_LIGHT, shape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.TopCenter)
                .background(Color.White.copy(alpha = 0.28f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.BottomCenter)
                .background(BB7_BEVEL_DARK),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (!backLabel.isNullOrBlank()) {
                    Text(
                        text = backLabel,
                        color = BB7_ACCENT,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onBack)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
            }
            Text(
                text = title,
                color = BB7_PRIMARY_TEXT,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(2.4f),
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = closeLabel,
                    color = Color(0xFFEAD7FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SimpleLauncherModeControl(
    selectedMode: LauncherModePreset,
    onModeSelected: (LauncherModePreset) -> Unit,
) {
    val description = when (selectedMode) {
        LauncherModePreset.MODERN ->
            "Modern looks more like Android. Swipe sideways to see notifications."
        LauncherModePreset.CLASSIC ->
            "Classic looks more like BlackBerry. Pull down to see notifications."
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(SETTINGS_CANVAS)
                .border(1.dp, SETTINGS_BORDER, RoundedCornerShape(3.dp)),
        ) {
            LauncherModePreset.entries.forEach { mode ->
                val selected = mode == selectedMode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            if (selected) SETTINGS_ACCENT.copy(alpha = 0.18f)
                            else Color.Transparent,
                        )
                        .clickable { onModeSelected(mode) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mode.label,
                        color = if (selected) SETTINGS_ACCENT else SETTINGS_MUTED,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
        Text(
            text = description,
            color = SETTINGS_MUTED,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            modifier = Modifier.padding(bottom = 6.dp),
        )
    }
}

@Composable
private fun SimpleSettingsHome(
    selectedMode: LauncherModePreset,
    onModeSelected: (LauncherModePreset) -> Unit,
    widgetPageEnabled: Boolean,
    onWidgetPageEnabledChange: (Boolean) -> Unit,
    dockAppsPerRow: Int,
    onDockAppsPerRowChange: (Int) -> Unit,
    hasHomeWidget: Boolean,
    onHomeWidgetClick: () -> Unit,
    onWallpaperClick: () -> Unit,
    hubEnabled: Boolean,
    onHubEnabledChange: (Boolean) -> Unit,
    hasNotificationAccess: Boolean,
    onNotificationAccessClick: () -> Unit,
    onOpenAdvanced: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 12.dp,
            top = 10.dp,
            end = 12.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "The basics",
                    color = SETTINGS_TEXT,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "Tap what you want to change. Everything saves automatically.",
                    color = SETTINGS_MUTED,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
            }
        }

        item {
            SettingsSectionCard(title = "Need More Control?") {
                SettingsActionRow(
                    title = "Advanced Settings",
                    subtitle = "Open the complete list of settings.",
                    actionLabel = "Open",
                    compact = true,
                    onClick = onOpenAdvanced,
                )
            }
        }

        item {
            SettingsSectionCard(title = "Appearance") {
                SimpleLauncherModeControl(
                    selectedMode = selectedMode,
                    onModeSelected = onModeSelected,
                )
            }
        }

        item {
            SettingsSectionCard(title = "Home Screen") {
                SettingsCountSelector(
                    title = "Dock apps per row",
                    subtitle = "Choose 3 to 8 apps across the Home dock and app drawer rows.",
                    selected = dockAppsPerRow,
                    range = MIN_PREVIEW_SLOT_COUNT..MAX_PREVIEW_SLOT_COUNT,
                    onSelected = onDockAppsPerRowChange,
                    compact = true,
                )
                SettingsActionRow(
                    title = "Widget on Home",
                    subtitle = if (hasHomeWidget) {
                        "Change the widget shown above your apps."
                    } else {
                        "Put a widget above your apps."
                    },
                    actionLabel = if (hasHomeWidget) "Change" else "Add",
                    compact = true,
                    onClick = onHomeWidgetClick,
                )
                SettingsToggleRow(
                    title = "Extra widget page",
                    subtitle = "Add another Home page just for widgets.",
                    checked = widgetPageEnabled,
                    onCheckedChange = onWidgetPageEnabledChange,
                    compact = true,
                )
                SettingsActionRow(
                    title = "Background picture",
                    subtitle = "Change the picture behind your apps.",
                    actionLabel = "Change",
                    compact = true,
                    onClick = onWallpaperClick,
                )
            }
        }

        item {
            SettingsSectionCard(title = "Notifications") {
                SettingsToggleRow(
                    title = "Notification Hub",
                    subtitle = "Show your notifications on a page next to Home.",
                    checked = hubEnabled,
                    onCheckedChange = onHubEnabledChange,
                    compact = true,
                )
                if (!hasNotificationAccess) {
                    SettingsActionRow(
                        title = "Allow notifications",
                        subtitle = "Give Torchlight permission to show notifications in the Hub.",
                        actionLabel = "Allow",
                        compact = true,
                        onClick = onNotificationAccessClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsHomeIndex(
    modifier: Modifier = Modifier,
    onSelected: (LauncherSettingsCategory) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 12.dp,
            top = 12.dp,
            end = 12.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            SettingsIndexGroup(title = "SCREEN") {
                SettingsIndexRow(
                    title = "Home screen",
                    subtitle = "Widgets, wallpaper and the extra page",
                    icon = Icons.Default.Home,
                    onClick = { onSelected(LauncherSettingsCategory.WIDGETS) },
                )
                SettingsIndexDivider()
                SettingsIndexRow(
                    title = "Appearance",
                    subtitle = "Style, type, clock and icons",
                    icon = Icons.Default.Image,
                    onClick = { onSelected(LauncherSettingsCategory.DESIGN) },
                )
            }
        }
        item {
            SettingsIndexGroup(title = "LAUNCHER") {
                SettingsIndexRow(
                    title = "App drawer",
                    subtitle = "Panels, folders, sorting and motion",
                    icon = Icons.Default.Settings,
                    onClick = { onSelected(LauncherSettingsCategory.GENERAL) },
                )
                SettingsIndexDivider()
                SettingsIndexRow(
                    title = "Notification Hub",
                    subtitle = "Access, grouping and swipe actions",
                    icon = Icons.Default.Notifications,
                    onClick = { onSelected(LauncherSettingsCategory.NOTIFICATIONS) },
                )
                SettingsIndexDivider()
                SettingsIndexRow(
                    title = "Sound & profiles",
                    subtitle = "Sound button and silent-mode rules",
                    icon = Icons.Default.VolumeUp,
                    onClick = { onSelected(LauncherSettingsCategory.SOUND) },
                )
            }
        }
        item {
            SettingsIndexGroup(title = "DEVICE") {
                SettingsIndexRow(
                    title = "Keyboard shortcuts",
                    subtitle = "Hold-to-launch keys for physical keyboards",
                    icon = Icons.Default.DragHandle,
                    onClick = { onSelected(LauncherSettingsCategory.KEYBOARD) },
                )
                SettingsIndexDivider()
                SettingsIndexRow(
                    title = "Setup & system",
                    subtitle = "Language, permissions, updates and reset",
                    icon = Icons.Default.Info,
                    onClick = { onSelected(LauncherSettingsCategory.PERMISSIONS) },
                )
            }
        }
    }
}

@Composable
private fun SettingsOverviewTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .heightIn(min = 112.dp)
            .clip(shape)
            .background(SETTINGS_SURFACE)
            .border(1.dp, SETTINGS_BORDER, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SETTINGS_ACCENT.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SETTINGS_ACCENT,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                color = SETTINGS_TEXT,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = SETTINGS_MUTED,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsIndexGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = SETTINGS_ACCENT,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(SETTINGS_SURFACE)
                .border(1.dp, SETTINGS_BORDER, RoundedCornerShape(3.dp)),
            content = content,
        )
    }
}

@Composable
private fun SettingsIndexRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SETTINGS_ACCENT,
                modifier = Modifier.size(21.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = title,
                color = SETTINGS_TEXT,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = SETTINGS_MUTED,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = SETTINGS_MUTED.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SettingsIndexDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp),
        color = SETTINGS_BORDER,
        thickness = 1.dp,
    )
}

@Composable
private fun SettingsListHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SETTINGS_SURFACE_HIGH)
            .border(1.dp, SETTINGS_BORDER, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = title,
            color = SETTINGS_WARM,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            color = SETTINGS_MUTED,
            fontSize = 10.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun launcherSettingsCategoryIcon(category: LauncherSettingsCategory): ImageVector {
    return when (category) {
        LauncherSettingsCategory.WIDGETS -> Icons.Default.Home
        LauncherSettingsCategory.GENERAL -> Icons.Default.Settings
        LauncherSettingsCategory.DESIGN -> Icons.Default.Image
        LauncherSettingsCategory.SOUND -> Icons.Default.VolumeUp
        LauncherSettingsCategory.NOTIFICATIONS -> Icons.Default.Notifications
        LauncherSettingsCategory.KEYBOARD -> Icons.Default.DragHandle
        LauncherSettingsCategory.PERMISSIONS -> Icons.Default.Info
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title.uppercase(Locale.getDefault()),
            color = SETTINGS_ACCENT,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(SETTINGS_SURFACE)
                .border(1.dp, SETTINGS_BORDER, RoundedCornerShape(3.dp))
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            content = content,
        )
    }
}

@Composable
private fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BB7_ROW_BRUSH)
            .border(1.dp, BB7_DIVIDER_COLOR, shape)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.TopCenter)
                .background(Color.White.copy(alpha = 0.18f)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(BB7_CONTROL_BRUSH)
                    .border(1.dp, BB7_BEVEL_LIGHT, RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BB7_ACCENT,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = title,
                    color = BB7_PRIMARY_TEXT,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    color = BB7_SECONDARY_TEXT,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = BB7_SECONDARY_TEXT,
            )
        }
    }
}

@Composable
private fun WidgetSizePreview(
    widgetLabel: String,
    widthPercent: Int,
    heightDp: Int,
    maxHeightDp: Int,
) {
    val normalizedHeight = (
        (heightDp - HOME_WIDGET_MIN_HEIGHT.value) /
            (maxHeightDp - HOME_WIDGET_MIN_HEIGHT.value).coerceAtLeast(1f)
        ).coerceIn(0f, 1f)
    val previewHeight = 38.dp + (34.dp * normalizedHeight)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "LIVE SIZE",
                color = BB7_GOLD,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = "$widthPercent% × $heightDp dp",
                color = BB7_PRIMARY_TEXT,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((widthPercent / 100f).coerceIn(0.5f, 1f))
                    .height(previewHeight)
                    .clip(RoundedCornerShape(4.dp))
                    .background(BB7_SELECTED_BRUSH)
                    .border(1.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = widgetLabel,
                    color = BB7_PRIMARY_TEXT,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
        Text(
            text = "Home screen only: capped at $maxHeightDp dp to fit above the drawer.",
            color = BB7_SECONDARY_TEXT,
            fontSize = 10.sp,
        )
    }
}

@Composable
private fun WidgetDimensionSlider(
    title: String,
    subtitle: String,
    value: Int,
    valueRange: IntRange,
    step: Int,
    valueLabel: String,
    onValueChange: (Int) -> Unit,
) {
    val safeStep = step.coerceAtLeast(1)
    val safeValue = value.coerceIn(valueRange.first, valueRange.last)
    val discreteIntervals = ((valueRange.last - valueRange.first) / safeStep).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                color = SETTINGS_TEXT,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = valueLabel,
                color = SETTINGS_WARM,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = subtitle,
            color = SETTINGS_MUTED,
            fontSize = 10.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WidgetDimensionStepButton(
                label = "−",
                enabled = safeValue > valueRange.first,
                onClick = {
                    onValueChange((safeValue - safeStep).coerceAtLeast(valueRange.first))
                },
            )
            Slider(
                value = safeValue.toFloat(),
                onValueChange = { rawValue ->
                    val snappedValue = (
                        valueRange.first +
                            (((rawValue - valueRange.first) / safeStep).roundToInt() * safeStep)
                        ).coerceIn(valueRange.first, valueRange.last)
                    if (snappedValue != safeValue) {
                        onValueChange(snappedValue)
                    }
                },
                valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
                steps = (discreteIntervals - 1).coerceAtLeast(0),
                modifier = Modifier.weight(1f),
            )
            WidgetDimensionStepButton(
                label = "+",
                enabled = safeValue < valueRange.last,
                onClick = {
                    onValueChange((safeValue + safeStep).coerceAtMost(valueRange.last))
                },
            )
        }
    }
}

@Composable
private fun WidgetPageHeightControl(
    value: Int,
    recommendedHeightDp: Int,
    fullPageHeightDp: Int,
    onValueChange: (Int) -> Unit,
) {
    val minimumHeightDp = HOME_WIDGET_MIN_HEIGHT.value.roundToInt()
    val safeValue = value.coerceIn(minimumHeightDp, WIDGET_PAGE_STORAGE_SAFETY_HEIGHT_DP)
    val halfPageHeightDp = (fullPageHeightDp / 2).coerceAtLeast(minimumHeightDp)
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Height",
                    color = BB7_PRIMARY_TEXT,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "No compact-widget height limit.",
                    color = BB7_SECONDARY_TEXT,
                    fontSize = 9.sp,
                )
            }
            Text(
                text = "$safeValue dp",
                color = BB7_GOLD,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WidgetDimensionStepButton(
                label = "−",
                enabled = safeValue > minimumHeightDp,
                onClick = {
                    onValueChange(
                        (safeValue - WIDGET_PAGE_HEIGHT_STEP_DP).coerceAtLeast(minimumHeightDp),
                    )
                },
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.Black.copy(alpha = 0.22f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Adjust in ${WIDGET_PAGE_HEIGHT_STEP_DP}dp steps",
                    color = BB7_SECONDARY_TEXT,
                    fontSize = 9.sp,
                )
            }
            WidgetDimensionStepButton(
                label = "+",
                enabled = safeValue < WIDGET_PAGE_STORAGE_SAFETY_HEIGHT_DP,
                onClick = {
                    onValueChange(
                        (safeValue + WIDGET_PAGE_HEIGHT_STEP_DP)
                            .coerceAtMost(WIDGET_PAGE_STORAGE_SAFETY_HEIGHT_DP),
                    )
                },
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WidgetHeightPresetButton(
                label = "Widget default",
                selected = safeValue == recommendedHeightDp,
                onClick = { onValueChange(recommendedHeightDp) },
            )
            WidgetHeightPresetButton(
                label = "Half page",
                selected = safeValue == halfPageHeightDp,
                onClick = { onValueChange(halfPageHeightDp) },
            )
            WidgetHeightPresetButton(
                label = "Full page",
                selected = safeValue == fullPageHeightDp,
                onClick = { onValueChange(fullPageHeightDp) },
            )
        }
    }
}

@Composable
private fun WidgetHeightPresetButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(999.dp)
    Text(
        text = label,
        color = if (selected) Color.Black else BB7_PRIMARY_TEXT,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) BB7_GOLD else Color.White.copy(alpha = 0.07f))
            .border(
                1.dp,
                if (selected) BB7_GOLD else Color.White.copy(alpha = 0.1f),
                shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
    )
}

@Composable
private fun WidgetDimensionStepButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(shape)
            .background(SETTINGS_ACCENT.copy(alpha = 0.12f))
            .border(1.dp, SETTINGS_ACCENT.copy(alpha = 0.42f), shape)
            .alpha(if (enabled) 1f else 0.42f)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = SETTINGS_ACCENT,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.62f)
                .clickable(enabled = enabled) { onCheckedChange(!checked) }
                .padding(vertical = if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = title,
                    color = if (enabled) SETTINGS_TEXT else SETTINGS_TEXT.copy(alpha = 0.56f),
                    fontSize = if (compact) 12.sp else 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = subtitle,
                    color = if (enabled) SETTINGS_MUTED else SETTINGS_MUTED.copy(alpha = 0.5f),
                    fontSize = if (compact) 9.sp else 10.sp,
                    lineHeight = if (compact) 12.sp else 13.sp,
                )
            }
            SettingsSwitchControl(
                checked = checked,
                enabled = enabled,
                onClick = { onCheckedChange(!checked) },
            )
        }
        HorizontalDivider(
            color = SETTINGS_BORDER.copy(alpha = 0.72f),
            thickness = 1.dp,
        )
    }
}

@Composable
private fun SettingsSwitchControl(
    checked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) SETTINGS_ACCENT else Color(0xFF303840),
        animationSpec = tween(durationMillis = 180),
        label = "settingsSwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "settingsSwitchThumb",
    )
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(trackColor.copy(alpha = if (enabled) 1f else 0.5f))
            .border(
                1.dp,
                if (checked) SETTINGS_ACCENT.copy(alpha = 0.9f) else SETTINGS_BORDER,
                RoundedCornerShape(4.dp),
            )
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset, y = 3.dp)
                .size(18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (checked) Color(0xFF071018) else Color(0xFFD0D6DB)),
        )
    }
}

@Composable
private fun SettingsCountSelector(
    title: String,
    subtitle: String,
    selected: Int,
    range: IntRange,
    onSelected: (Int) -> Unit,
    compact: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (compact) 8.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp),
    ) {
        Text(
            text = title,
            color = SETTINGS_TEXT,
            fontSize = if (compact) 12.sp else 13.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = subtitle,
            color = SETTINGS_MUTED,
            fontSize = if (compact) 9.sp else 10.sp,
            lineHeight = if (compact) 12.sp else 13.sp,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(SETTINGS_CANVAS.copy(alpha = 0.6f))
                .border(1.dp, SETTINGS_BORDER, RoundedCornerShape(3.dp)),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            range.forEach { value ->
                val selectedValue = selected == value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selectedValue) SETTINGS_ACCENT.copy(alpha = 0.18f)
                            else Color.Transparent,
                        )
                        .clickable { onSelected(value) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = value.toString(),
                        color = if (selectedValue) SETTINGS_ACCENT else SETTINGS_MUTED,
                        fontSize = 12.sp,
                        fontWeight = if (selectedValue) FontWeight.Bold else FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = if (compact) 6.dp else 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> SettingsChoiceRow(
    title: String,
    subtitle: String,
    selectedLabel: String,
    selectedValue: T,
    options: List<Pair<String, T>>,
    onSelected: (T) -> Unit,
    enabled: Boolean = true,
) {
    var dialogOpen by remember { mutableStateOf(false) }

    Box {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (enabled) 1f else 0.62f)
                    .clickable(enabled = enabled) { dialogOpen = true }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = title,
                        color = if (enabled) SETTINGS_TEXT else SETTINGS_TEXT.copy(alpha = 0.56f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = subtitle,
                        color = if (enabled) SETTINGS_MUTED else SETTINGS_MUTED.copy(alpha = 0.5f),
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                    )
                }
                Row(
                    modifier = Modifier.widthIn(max = 148.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = selectedLabel,
                        color = if (enabled) SETTINGS_ACCENT else SETTINGS_MUTED.copy(alpha = 0.55f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (enabled) SETTINGS_ACCENT else SETTINGS_MUTED.copy(alpha = 0.42f),
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            HorizontalDivider(
                color = SETTINGS_BORDER.copy(alpha = 0.72f),
                thickness = 1.dp,
            )
        }
        if (dialogOpen) {
            ScrollableSelectionDialog(
                title = title,
                description = subtitle,
                selectedValue = selectedValue,
                options = options.map { (label, value) ->
                    SelectionDialogOption(
                        label = label,
                        value = value,
                    )
                },
                dismissLabel = "Close",
                onDismiss = { dialogOpen = false },
                onSelect = { value ->
                    dialogOpen = false
                    onSelected(value)
                },
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    actionLabel: String,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    val destructive = remember(title) {
        title.startsWith("Remove", ignoreCase = true) ||
            title.startsWith("Reset", ignoreCase = true) ||
            title.startsWith("Delete", ignoreCase = true)
    }
    val actionColor = if (destructive) Color(0xFFFFA5A5) else SETTINGS_ACCENT
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = title,
                    color = if (destructive) actionColor else SETTINGS_TEXT,
                    fontSize = if (compact) 12.sp else 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = subtitle,
                    color = SETTINGS_MUTED,
                    fontSize = if (compact) 9.sp else 10.sp,
                    lineHeight = if (compact) 12.sp else 13.sp,
                )
            }
            Text(
                text = actionLabel,
                color = actionColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = actionColor.copy(alpha = 0.72f),
                modifier = Modifier.size(17.dp),
            )
        }
        HorizontalDivider(
            color = SETTINGS_BORDER.copy(alpha = 0.72f),
            thickness = 1.dp,
        )
    }
}

@Composable
private fun DrawerFolderSettingsRow(
    folderName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folderName,
                    color = SETTINGS_TEXT,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "Folder",
                    color = SETTINGS_MUTED,
                    fontSize = 10.sp,
                )
            }
            TextButton(onClick = onEdit) {
                Text("Edit", color = SETTINGS_ACCENT)
            }
            TextButton(onClick = onDelete) {
                Text("Delete", color = Color(0xFFFFC8C8))
            }
        }
        HorizontalDivider(color = SETTINGS_BORDER.copy(alpha = 0.72f), thickness = 1.dp)
    }
}

@Composable
private fun DrawerPanelSettingsRow(
    panelName: String,
    appCount: Int,
    hidden: Boolean,
    onHiddenChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = panelName,
                    color = SETTINGS_TEXT,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "$appCount apps - ${if (hidden) "Hidden" else "Visible"}",
                    color = SETTINGS_MUTED,
                    fontSize = 10.sp,
                )
            }
            SettingsSwitchControl(
                checked = !hidden,
                enabled = true,
                onClick = { onHiddenChange(!hidden) },
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
        ) {
            Row {
                TextButton(onClick = onEdit) {
                    Text("Edit", color = SETTINGS_ACCENT)
                }
                TextButton(onClick = onDelete) {
                    Text("Delete", color = Color(0xFFFFC8C8))
                }
            }
        }
        HorizontalDivider(color = SETTINGS_BORDER.copy(alpha = 0.72f), thickness = 1.dp)
    }
}

@Composable
private fun ProvideLauncherAppearance(
    fontFamily: FontFamily?,
    densityScale: Float,
    content: @Composable () -> Unit,
) {
    val normalizedDensityScale = densityScale.coerceIn(
        LAUNCHER_DPI_SCALE_OPTIONS.first() / 100f,
        LAUNCHER_DPI_SCALE_OPTIONS.last() / 100f,
    )
    if (fontFamily == null && normalizedDensityScale == 1f) {
        content()
    } else {
        val baseDensity = LocalDensity.current
        val appliedDensity = remember(
            baseDensity.density,
            baseDensity.fontScale,
            normalizedDensityScale,
        ) {
            Density(
                density = baseDensity.density * normalizedDensityScale,
                fontScale = baseDensity.fontScale,
            )
        }
        CompositionLocalProvider(
            LocalDensity provides appliedDensity,
            LocalTextStyle provides LocalTextStyle.current.merge(
                TextStyle(fontFamily = fontFamily),
            ),
            content = content,
        )
    }
}

private fun formatLauncherDpiOptionLabel(
    baseDensityDpi: Int,
    scalePercent: Int,
): String {
    val effectiveDpi = (baseDensityDpi * (scalePercent / 100f)).roundToInt()
    val sizeHint = when {
        scalePercent < 100 -> "Larger UI"
        scalePercent > 100 -> "Smaller UI"
        else -> "Default"
    }
    return "$effectiveDpi dpi ($scalePercent%) - $sizeHint"
}

@Composable
private fun AutoScaledWallpaperBetweenBands(
    bitmap: Bitmap,
    topPadding: Dp,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPadding, bottom = bottomPadding)
                .clipToBounds(),
        ) {
            Image(
                bitmap = imageBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun WidgetOnlyPage(
    items: List<WidgetPageRenderItem>,
    appWidgetHost: AppWidgetHost,
    wallpaperBitmap: Bitmap?,
    onAddWidget: () -> Unit,
    onResizeWidget: (Int, Int, Int) -> Unit,
    onMoveWidget: (Int, Int) -> Unit,
    onMoveWidgetBy: (Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onWidgetLoadFailed: (Int) -> Unit,
    onHomeSwipeDrag: (Float) -> Unit,
    onHomeSwipeSettle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val swipeThresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
    val swipeVelocityThresholdPx = with(LocalDensity.current) { 900.dp.toPx() }
    val fullPageHeightDp = LocalConfiguration.current.screenHeightDp
    val listState = rememberLazyListState()
    var editMode by rememberSaveable { mutableStateOf(false) }
    var optionsWidgetId by rememberSaveable {
        mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID)
    }
    var draggingWidgetId by remember { mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID) }
    var draggingOffsetY by remember { mutableFloatStateOf(0f) }
    var dropTargetWidgetId by remember { mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID) }
    val optionsItem = items.firstOrNull { it.widgetId == optionsWidgetId }
    val widgetPageBackGestureExclusionModifier = rememberSystemGestureExclusionModifier(
        enabled = true,
    )

    LaunchedEffect(items.map(WidgetPageRenderItem::widgetId)) {
        if (optionsWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && optionsItem == null) {
            optionsWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        }
        if (items.isEmpty()) {
            editMode = false
        }
    }

    Box(
        modifier = modifier
            .then(widgetPageBackGestureExclusionModifier)
            .pointerInput(
                editMode,
                draggingWidgetId,
                swipeThresholdPx,
                swipeVelocityThresholdPx,
            ) {
                if (editMode || draggingWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    return@pointerInput
                }
                awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial,
                )
                val downPosition = down.position
                val tracker = VelocityTracker()
                tracker.addPointerInputChange(down)
                val slop = viewConfiguration.touchSlop
                var totalX = 0f
                var horizontalLocked = false

                while (!horizontalLocked) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id }
                        ?: return@awaitEachGesture
                    tracker.addPointerInputChange(change)
                    if (!change.pressed) return@awaitEachGesture

                    val displacement = change.position - downPosition
                    val absX = displacement.x.absoluteValue
                    val absY = displacement.y.absoluteValue
                    if (absX + absY < slop) continue

                    val horizontalWins = absX >= absY * 1.08f
                    val verticalWins = absY >= absX * 1.18f
                    when {
                        verticalWins -> return@awaitEachGesture
                        horizontalWins || (absX + absY >= slop * 2.5f && absX > absY) -> {
                            if (displacement.x <= 0f) return@awaitEachGesture
                            horizontalLocked = true
                            totalX = displacement.x
                            onHomeSwipeDrag(totalX)
                            change.consume()
                        }
                    }
                }

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    tracker.addPointerInputChange(change)
                    if (!change.pressed) break

                    val dx = change.positionChange().x
                    totalX += dx
                    onHomeSwipeDrag(dx)
                    change.consume()
                }

                val velocityX = tracker.calculateVelocity().x
                val distanceCommitted = totalX >= swipeThresholdPx
                val flingCommitted =
                    totalX >= slop * 1.5f && velocityX >= swipeVelocityThresholdPx
                onHomeSwipeSettle(distanceCommitted || flingCommitted)
                }
            },
    ) {
        wallpaperBitmap?.let { bitmap ->
            Image(
                bitmap = remember(bitmap) { bitmap.asImageBitmap() },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.12f)),
            )
        }

        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Widget page",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Build this page with the widgets you want.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onAddWidget) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add widget")
                }
            }
        } else {
            LazyColumn(
                state = listState,
                userScrollEnabled = draggingWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 76.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = items,
                    key = WidgetPageRenderItem::widgetId,
                ) { item ->
                    val isDragging = draggingWidgetId == item.widgetId
                    val isDropTarget = dropTargetWidgetId == item.widgetId
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 2f else 0f),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    (item.widthPercent / 100f).coerceIn(
                                        MIN_HOME_WIDGET_WIDTH_PERCENT / 100f,
                                        1f,
                                    ),
                                )
                                .graphicsLayer {
                                    if (isDragging) {
                                        translationY = draggingOffsetY
                                        scaleX = 1.02f
                                        scaleY = 1.02f
                                        alpha = 0.94f
                                    }
                                },
                        ) {
                            HomeWidgetSurface(
                                appWidgetHost = appWidgetHost,
                                appWidgetInfo = item.info,
                                widgetId = item.widgetId,
                                height = item.heightDp.dp,
                                onLoadFailed = { onWidgetLoadFailed(item.widgetId) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp)),
                            )

                            if (editMode) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Black.copy(alpha = 0.18f))
                                        .border(
                                            width = if (isDropTarget) 2.dp else 1.dp,
                                            color = if (isDropTarget) BB7_GOLD else BB7_ACCENT,
                                            shape = RoundedCornerShape(6.dp),
                                        )
                                        .clickable {
                                            optionsWidgetId = item.widgetId
                                        }
                                        .pointerInput(
                                            editMode,
                                            item.widgetId,
                                            items.map(WidgetPageRenderItem::widgetId),
                                        ) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    draggingWidgetId = item.widgetId
                                                    draggingOffsetY = 0f
                                                    dropTargetWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                                },
                                                onDragCancel = {
                                                    draggingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                                    draggingOffsetY = 0f
                                                    dropTargetWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                                },
                                                onDragEnd = {
                                                    if (
                                                        dropTargetWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID &&
                                                        dropTargetWidgetId != item.widgetId
                                                    ) {
                                                        onMoveWidget(item.widgetId, dropTargetWidgetId)
                                                    }
                                                    draggingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                                    draggingOffsetY = 0f
                                                    dropTargetWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    draggingOffsetY += dragAmount.y
                                                    val layoutItems = listState.layoutInfo.visibleItemsInfo
                                                    val draggingInfo = layoutItems.firstOrNull {
                                                        it.key == item.widgetId
                                                    } ?: return@detectDragGesturesAfterLongPress
                                                    val draggedCenterY = draggingInfo.offset +
                                                        (draggingInfo.size / 2f) +
                                                        draggingOffsetY
                                                    dropTargetWidgetId = layoutItems
                                                        .asSequence()
                                                        .filter { it.key != item.widgetId }
                                                        .minByOrNull { info ->
                                                            (
                                                                draggedCenterY -
                                                                    (info.offset + info.size / 2f)
                                                                ).absoluteValue
                                                        }
                                                        ?.key as? Int
                                                        ?: AppWidgetManager.INVALID_APPWIDGET_ID
                                                },
                                            )
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Hold and drag",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color.Black.copy(alpha = 0.66f))
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(width = 42.dp, height = 32.dp)
                                    .zIndex(4f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.Black.copy(alpha = 0.68f))
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.24f),
                                        RoundedCornerShape(999.dp),
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            optionsWidgetId = item.widgetId
                                        },
                                        onLongClick = {
                                            editMode = true
                                            optionsWidgetId = item.widgetId
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DragHandle,
                                    contentDescription = "Widget options",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 14.dp)
                .zIndex(4f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (editMode) {
                WidgetPageFloatingControl(
                    label = "Done",
                    icon = Icons.Default.Done,
                    onClick = { editMode = false },
                )
            }
            if (items.isNotEmpty()) {
                WidgetPageFloatingControl(
                    label = "Add",
                    icon = Icons.Default.Add,
                    onClick = onAddWidget,
                )
            }
        }

    }

    if (optionsItem != null) {
        val itemIndex = items.indexOfFirst { it.widgetId == optionsItem.widgetId }
        val recommendedHeightDp = maxOf(
            optionsItem.info.minHeight,
            optionsItem.info.minResizeHeight,
            HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
        )
        AlertDialog(
            onDismissRequest = {
                optionsWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            },
            title = {
                Text(optionsItem.label)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Resize or arrange this widget. Page widgets can use their full provider height or grow beyond one screen.",
                        color = BB7_SECONDARY_TEXT,
                        fontSize = 10.sp,
                    )
                    WidgetDimensionSlider(
                        title = "Width",
                        subtitle = "Half width to full page width.",
                        value = optionsItem.widthPercent,
                        valueRange = MIN_HOME_WIDGET_WIDTH_PERCENT..MAX_HOME_WIDGET_WIDTH_PERCENT,
                        step = HOME_WIDGET_WIDTH_STEP_PERCENT,
                        valueLabel = "${optionsItem.widthPercent}%",
                        onValueChange = { widthPercent ->
                            onResizeWidget(
                                optionsItem.widgetId,
                                widthPercent,
                                optionsItem.heightDp,
                            )
                        },
                    )
                    WidgetPageHeightControl(
                        value = optionsItem.heightDp,
                        recommendedHeightDp = recommendedHeightDp,
                        fullPageHeightDp = fullPageHeightDp,
                        onValueChange = { heightDp ->
                            onResizeWidget(
                                optionsItem.widgetId,
                                optionsItem.widthPercent,
                                heightDp,
                            )
                        },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TextButton(
                            enabled = itemIndex > 0,
                            onClick = {
                                onMoveWidgetBy(optionsItem.widgetId, -1)
                            },
                        ) {
                            Text("Move up")
                        }
                        TextButton(
                            enabled = itemIndex in 0 until items.lastIndex,
                            onClick = {
                                onMoveWidgetBy(optionsItem.widgetId, 1)
                            },
                        ) {
                            Text("Move down")
                        }
                        TextButton(
                            onClick = {
                                val removedId = optionsItem.widgetId
                                optionsWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                onRemoveWidget(removedId)
                            },
                        ) {
                            Text("Remove", color = Color(0xFFFFC8C8))
                        }
                    }
                    TextButton(
                        onClick = {
                            editMode = true
                            optionsWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                        },
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragHandle,
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Drag to reorder")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        optionsWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                    },
                ) {
                    Text("Done")
                }
            },
        )
    }
}

@Composable
private fun WidgetPageFloatingControl(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.78f))
            .border(
                1.dp,
                Color.White.copy(alpha = 0.28f),
                RoundedCornerShape(999.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun HomeWidgetSurface(
    appWidgetHost: AppWidgetHost,
    appWidgetInfo: AppWidgetProviderInfo,
    widgetId: Int,
    height: Dp,
    onLoadFailed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var widgetSize by remember(widgetId) { mutableStateOf(IntSize.Zero) }
    var widgetLoadFailed by remember(widgetId) { mutableStateOf(false) }
    val density = LocalDensity.current

    LaunchedEffect(widgetLoadFailed) {
        if (widgetLoadFailed) {
            onLoadFailed()
        }
    }

    key(widgetId) {
        Box(
            modifier = modifier
                .requiredHeight(height)
                .clipToBounds(),
        ) {
            AndroidView(
                factory = { androidContext ->
                    runCatching {
                        appWidgetHost.createView(androidContext, widgetId, appWidgetInfo).apply {
                            setAppWidget(widgetId, appWidgetInfo)
                            setPadding(0, 0, 0, 0)
                            clipToPadding = false
                        }
                    }.getOrElse {
                        widgetLoadFailed = true
                        FrameLayout(androidContext)
                    }
                },
                update = { hostView ->
                    if (hostView is AppWidgetHostView && widgetSize.width > 0 && widgetSize.height > 0) {
                        val widthDp = with(density) { widgetSize.width.toDp().value.roundToInt() }.coerceAtLeast(1)
                        val heightDp = with(density) { widgetSize.height.toDp().value.roundToInt() }.coerceAtLeast(1)
                        runCatching {
                            hostView.updateAppWidgetSize(
                                Bundle(),
                                widthDp,
                                heightDp,
                                widthDp,
                                heightDp,
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { widgetSize = it },
            )
        }
    }
}

@Composable
private fun SystemFontPickerDialog(
    options: List<SystemFontOption>,
    selectedPath: String?,
    onDismiss: () -> Unit,
    onSelectDefault: () -> Unit,
    onSelect: (SystemFontOption) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filteredOptions = remember(options, query) {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        if (normalizedQuery.isBlank()) {
            options
        } else {
            options.filter { option ->
                option.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    option.path.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Font") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search system fonts") },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item(key = "system-default-font") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedPath.isNullOrBlank()) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onSelectDefault),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = "System default",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = "Use Android's normal launcher font",
                                    color = Color.White.copy(alpha = 0.64f),
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                    items(filteredOptions, key = { it.path }) { option ->
                        val selected = selectedPath == option.path
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(option) },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = option.label,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = option.path,
                                    color = Color.White.copy(alpha = 0.56f),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun DrawerFolderEditorDialog(
    state: DrawerFolderEditorState,
    apps: List<LaunchableApp>,
    onDismiss: () -> Unit,
    onSave: (originalName: String?, name: String, packageNames: List<String>, iconId: String) -> Unit,
) {
    var folderName by remember(state.originalName, state.initialName) { mutableStateOf(state.initialName) }
    var selectedIconId by remember(state.originalName, state.initialIconId) { mutableStateOf(state.initialIconId) }
    var query by remember(state.originalName) { mutableStateOf("") }
    var selectedPackages by remember(state.originalName, state.initialPackages) {
        mutableStateOf(state.initialPackages.toSet())
    }
    val filteredApps = remember(apps, query) {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        if (normalizedQuery.isBlank()) {
            apps
        } else {
            apps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
        }
    }
    val canSave = folderName.trim().isNotBlank() && selectedPackages.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (state.originalName == null) "Create Folder" else "Edit Folder") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it.take(28) },
                    singleLine = true,
                    label = { Text("Folder name") },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                )
                DrawerFolderIconPicker(
                    selectedIconId = selectedIconId,
                    onSelected = { selectedIconId = it },
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search apps") },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${selectedPackages.size} selected",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                    )
                    Row {
                        TextButton(onClick = { selectedPackages = selectedPackages + filteredApps.map { it.packageName } }) {
                            Text("Select Visible")
                        }
                        TextButton(onClick = { selectedPackages = emptySet() }) {
                            Text("Clear")
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filteredApps, key = { it.stableId }) { app ->
                        val checked = selectedPackages.contains(app.packageName)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (checked) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPackages = if (checked) {
                                        selectedPackages - app.packageName
                                    } else {
                                        selectedPackages + app.packageName
                                    }
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { selected ->
                                        selectedPackages = if (selected) {
                                            selectedPackages + app.packageName
                                        } else {
                                            selectedPackages - app.packageName
                                        }
                                    },
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 4.dp),
                                ) {
                                    Text(
                                        text = app.label,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = app.packageName,
                                        color = Color.White.copy(alpha = 0.58f),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(
                        state.originalName,
                        folderName.trim(),
                        selectedPackages.toList().sorted(),
                        selectedIconId,
                    )
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun DrawerFolderIconPicker(
    selectedIconId: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        drawerFolderIconOptions.forEach { option ->
            val selected = option.id == selectedIconId
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        width = 1.dp,
                        color = if (selected) CLASSIC_ACCENT.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(10.dp),
                    )
                    .background(if (selected) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.06f))
                    .clickable { onSelected(option.id) }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DrawerFolderIconArtwork(
                    iconId = option.id,
                    modifier = Modifier.size(width = 50.dp, height = 38.dp),
                )
                Text(
                    text = option.label,
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DrawerPanelEditorDialog(
    state: DrawerPanelEditorState,
    apps: List<LaunchableApp>,
    onDismiss: () -> Unit,
    onSave: (originalName: String?, name: String, packageNames: List<String>) -> Unit,
) {
    var panelName by remember(state.originalName, state.initialName) { mutableStateOf(state.initialName) }
    var query by remember(state.originalName) { mutableStateOf("") }
    var selectedPackages by remember(state.originalName, state.initialPackages) {
        mutableStateOf(state.initialPackages.toSet())
    }
    val filteredApps = remember(apps, query) {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        if (normalizedQuery.isBlank()) {
            apps
        } else {
            apps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
        }
    }
    val canSave = panelName.trim().isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (state.originalName == null) "Create Panel" else "Edit Panel") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = panelName,
                    onValueChange = { panelName = it.take(20) },
                    singleLine = true,
                    label = { Text("Panel name") },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search apps") },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${selectedPackages.size} selected",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                    )
                    Row {
                        TextButton(onClick = { selectedPackages = selectedPackages + filteredApps.map { it.packageName } }) {
                            Text("Select Visible")
                        }
                        TextButton(onClick = { selectedPackages = emptySet() }) {
                            Text("Clear")
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val checked = selectedPackages.contains(app.packageName)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (checked) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPackages = if (checked) {
                                        selectedPackages - app.packageName
                                    } else {
                                        selectedPackages + app.packageName
                                    }
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { selected ->
                                        selectedPackages = if (selected) {
                                            selectedPackages + app.packageName
                                        } else {
                                            selectedPackages - app.packageName
                                        }
                                    },
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 4.dp),
                                ) {
                                    Text(
                                        text = app.label,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = app.packageName,
                                        color = Color.White.copy(alpha = 0.58f),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    onSave(
                        state.originalName,
                        panelName.trim(),
                        apps
                            .map { it.packageName }
                            .filter { packageName -> selectedPackages.contains(packageName) },
                    )
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun LauncherSoundPresetEditor(
    title: String,
    preset: LauncherSoundPreset,
    onNameChange: (String) -> Unit,
    onModeSelected: (SoundProfile) -> Unit,
    onAlertVolumeSelected: (LauncherAlertVolumeLevel) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SETTINGS_SURFACE_HIGH)
            .border(1.dp, SETTINGS_BORDER.copy(alpha = 0.58f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text(
            text = title,
            color = SETTINGS_WARM,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
        OutlinedTextField(
            value = preset.name,
            onValueChange = onNameChange,
            singleLine = true,
            label = { Text("Profile name") },
            textStyle = TextStyle(color = SETTINGS_TEXT),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = SETTINGS_TEXT,
                unfocusedTextColor = SETTINGS_TEXT,
                focusedContainerColor = SETTINGS_CANVAS.copy(alpha = 0.34f),
                unfocusedContainerColor = SETTINGS_CANVAS.copy(alpha = 0.34f),
                cursorColor = SETTINGS_ACCENT,
                focusedBorderColor = SETTINGS_ACCENT,
                unfocusedBorderColor = SETTINGS_BORDER,
                focusedLabelColor = SETTINGS_ACCENT,
                unfocusedLabelColor = SETTINGS_MUTED,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        SettingsPillRow(
            title = "Mode",
            options = SoundProfile.entries.map { it to soundProfileLabel(it) },
            selected = preset.mode,
            onSelected = onModeSelected,
        )
        if (preset.mode == SoundProfile.NORMAL) {
            SettingsPillRow(
                title = "Alert volume",
                options = LauncherAlertVolumeLevel.entries.map { it to it.label },
                selected = preset.alertVolume,
                onSelected = onAlertVolumeSelected,
            )
        } else {
            Text(
                text = "Alert volume only applies to Ring profiles.",
                color = SETTINGS_MUTED,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun <T> SettingsPillRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelected: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = SETTINGS_MUTED,
            fontSize = 11.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { (value, label) ->
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected == value) {
                        SETTINGS_ACCENT.copy(alpha = 0.18f)
                    } else {
                        SETTINGS_CANVAS.copy(alpha = 0.46f)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            1.dp,
                            if (selected == value) SETTINGS_ACCENT else SETTINGS_BORDER,
                            RoundedCornerShape(9.dp),
                        )
                        .clickable { onSelected(value) },
                ) {
                    Text(
                        text = label,
                        color = if (selected == value) SETTINGS_ACCENT else SETTINGS_MUTED,
                        fontSize = 11.sp,
                        fontWeight = if (selected == value) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyboardShortcutRow(
    letter: Char,
    mappedLabel: String,
    enabled: Boolean,
    onSet: () -> Unit,
    onClear: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) SETTINGS_SURFACE_HIGH else SETTINGS_SURFACE_HIGH.copy(alpha = 0.56f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SETTINGS_BORDER.copy(alpha = 0.58f), RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$letter",
                    color = if (enabled) SETTINGS_WARM else SETTINGS_MUTED.copy(alpha = 0.48f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = mappedLabel,
                    color = if (enabled) SETTINGS_MUTED else SETTINGS_MUTED.copy(alpha = 0.45f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(
                    enabled = enabled,
                    onClick = onSet,
                ) {
                    Text("Set")
                }
                TextButton(
                    enabled = enabled && mappedLabel != "Not set",
                    onClick = onClear,
                ) {
                    Text("Clear")
                }
            }
        }
    }
}

@Composable
private fun NotificationHubScreen(
    notifications: List<NotificationPreview>,
    groupByApp: Boolean,
    showSnoozedSection: Boolean,
    leftSwipeAction: HubSwipeAction,
    rightSwipeAction: HubSwipeAction,
    swipeSplitPercent: Int,
    hasNotificationAccess: Boolean,
    onRequestNotificationAccess: () -> Unit,
    onClearAll: () -> Unit,
    onClearOne: (String) -> Unit,
    onSnoozeOne: (String, Long) -> Boolean,
    onRunAction: (String, Int, String?) -> Boolean,
    onOpenAppNotificationSettings: (String) -> Unit,
    onOpenChannelNotificationSettings: (String, String?) -> Unit,
    onOpenNotification: (NotificationPreview) -> Unit,
    onDismissSwipeDrag: (Float) -> Unit,
    onDismissSwipeSettle: (Boolean) -> Unit,
    includeStatusBarInset: Boolean = true,
    includeNavigationBarInset: Boolean = true,
    enableSwipeDismiss: Boolean = true,
    compactChrome: Boolean = false,
    backgroundColor: Color = Color.Black.copy(alpha = 0.42f),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navBottom = if (includeNavigationBarInset) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    } else {
        0.dp
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val hubGestureDensity = LocalDensity.current
    val swipeThresholdPx = with(hubGestureDensity) { 72.dp.toPx() }
    val swipeVelocityThresholdPx = with(hubGestureDensity) { 900.dp.toPx() }

    var selectedTab by rememberSaveable { mutableStateOf(HubTab.ALL) }
    var selectedKeys by remember { mutableStateOf(setOf<String>()) }
    var pendingHiddenKeys by remember { mutableStateOf(setOf<String>()) }
    var collapsedGroupPackages by rememberSaveable { mutableStateOf(setOf<String>()) }
    var snoozePickerNotification by remember { mutableStateOf<NotificationPreview?>(null) }
    var pinnedKeys by remember { mutableStateOf(readPinnedNotificationKeys(context)) }
    var snoozedItems by remember { mutableStateOf(readSnoozedNotifications(context)) }
    // Tick every 30 s rather than using System.currentTimeMillis() as a raw expression,
    // which re-evaluates to a new Long on every recomposition and invalidates the remember key.
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val activeSnoozed = remember(snoozedItems, nowMillis) { snoozedItems.filter { it.untilAt > nowMillis } }

    LaunchedEffect(activeSnoozed.size) {
        if (activeSnoozed.size != snoozedItems.size) {
            snoozedItems = activeSnoozed
            writeSnoozedNotifications(context, activeSnoozed)
        }
    }

    fun persistPinned(updated: Set<String>) {
        pinnedKeys = updated
        writePinnedNotificationKeys(context, updated)
    }

    fun updateSelection(keys: Set<String>, selected: Boolean) {
        selectedKeys = if (selected) {
            selectedKeys + keys
        } else {
            selectedKeys - keys
        }
    }

    fun addSnoozed(notification: NotificationPreview, duration: Long) {
        val untilAt = System.currentTimeMillis() + duration
        val updated = (snoozedItems.filter { it.key != notification.key } + SnoozedNotification(
            key = notification.key,
            packageName = notification.packageName,
            appName = notification.appName,
            title = notification.title,
            text = notification.text,
            untilAt = untilAt,
        )).sortedBy { it.untilAt }
        snoozedItems = updated
        writeSnoozedNotifications(context, updated)
    }

    fun enqueueUndoableKeys(
        keys: Set<String>,
        message: String,
        commit: () -> Boolean,
    ) {
        pendingHiddenKeys = pendingHiddenKeys + keys
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                pendingHiddenKeys = pendingHiddenKeys - keys
                return@launch
            }
            val committed = commit()
            if (!committed) {
                pendingHiddenKeys = pendingHiddenKeys - keys
            }
        }
    }

    fun enqueueUndoable(
        notification: NotificationPreview,
        message: String,
        commit: () -> Boolean,
    ) {
        enqueueUndoableKeys(setOf(notification.key), message, commit)
    }

    fun performSwipeAction(notification: NotificationPreview, action: HubSwipeAction) {
        when (action) {
            HubSwipeAction.VIEW -> onOpenNotification(notification)
            HubSwipeAction.SHARE -> shareNotificationPreview(context, notification)
            HubSwipeAction.SNOOZE -> {
                updateSelection(setOf(notification.key), selected = false)
                enqueueUndoable(
                    notification = notification,
                    message = "Snoozed 15 minutes",
                    commit = {
                        val ok = onSnoozeOne(notification.key, 15 * 60 * 1000L)
                        if (ok) addSnoozed(notification, 15 * 60 * 1000L)
                        ok
                    },
                )
            }
            HubSwipeAction.CLEAR -> {
                updateSelection(setOf(notification.key), selected = false)
                enqueueUndoable(
                    notification = notification,
                    message = "Notification cleared",
                    commit = { onClearOne(notification.key); true },
                )
            }
            HubSwipeAction.PIN -> {
                val updated = if (pinnedKeys.contains(notification.key)) {
                    pinnedKeys - notification.key
                } else {
                    pinnedKeys + notification.key
                }
                persistPinned(updated)
            }
            HubSwipeAction.SELECT -> {
                val shouldSelect = !selectedKeys.contains(notification.key)
                updateSelection(setOf(notification.key), shouldSelect)
            }
            HubSwipeAction.APP_NOTIFICATION_SETTINGS -> {
                onOpenAppNotificationSettings(notification.packageName)
            }
            HubSwipeAction.BLOCK_CHANNEL -> {
                onOpenChannelNotificationSettings(notification.packageName, notification.channelId)
            }
            HubSwipeAction.NONE -> Unit
        }
    }

    fun clearGroup(group: NotificationAppGroup) {
        val groupKeys = group.notifications.map { it.key }.toSet()
        updateSelection(groupKeys, selected = false)
        enqueueUndoableKeys(
            keys = groupKeys,
            message = if (group.notifications.size == 1) {
                "Notification cleared"
            } else {
                "${group.notifications.size} notifications cleared"
            },
            commit = {
                group.notifications.forEach { notification -> onClearOne(notification.key) }
                true
            },
        )
    }

    fun matchesTab(notification: NotificationPreview): Boolean {
        return when (selectedTab) {
            HubTab.ALL -> true
            HubTab.CONVERSATIONS -> notification.isConversation
            HubTab.PRIORITY -> notification.isPriority
            HubTab.SILENT -> notification.isSilent
            HubTab.MISSED -> notification.isMissed
        }
    }


    val snoozedKeys = remember(activeSnoozed) {
        activeSnoozed.map { it.key }.toSet()
    }

    val activeFiltered = remember(
        notifications,
        pendingHiddenKeys,
        snoozedKeys,
        selectedTab,
        pinnedKeys,
    ) {
        notifications
            .asSequence()
            .filterNot { pendingHiddenKeys.contains(it.key) }
            .filterNot { snoozedKeys.contains(it.key) }
            .filter { matchesTab(it) }
            .sortedWith(
                compareByDescending<NotificationPreview> { pinnedKeys.contains(it.key) }
                    .thenByDescending { it.postedAt },
            )
            .toList()
    }

    val hubItems = remember(activeFiltered, groupByApp, pinnedKeys) {
        if (groupByApp) {
            activeFiltered.groupBy { it.packageName }
                .map { (packageName, appNotifications) ->
                    if (appNotifications.size > 1) {
                        NotificationHubStackItem(
                            group = NotificationAppGroup(
                                packageName = packageName,
                                appName = appNotifications.first().appName,
                                notifications = appNotifications,
                            ),
                        )
                    } else {
                        NotificationHubSingleItem(appNotifications.first())
                    }
                }
                .sortedWith(
                    compareByDescending<NotificationHubListItem> { pinnedKeys.contains(it.topNotification.key) }
                        .thenByDescending { it.topNotification.postedAt },
                )
        } else {
            activeFiltered.map(::NotificationHubSingleItem)
        }
    }
    val stackPackages = remember(hubItems) {
        hubItems.mapNotNull { item ->
            (item as? NotificationHubStackItem)?.group?.packageName
        }.toSet()
    }

    LaunchedEffect(stackPackages) {
        collapsedGroupPackages = collapsedGroupPackages.intersect(stackPackages)
    }

    val hubModifier = if (enableSwipeDismiss) {
        modifier
            .fillMaxSize()
            .background(backgroundColor)
            // Hub owns leftward horizontal intent anywhere on the page. Waiting
            // until the direction is clear keeps diagonal swipes usable without
            // taking normal vertical notification scrolling away from the list.
            .pointerInput(swipeThresholdPx, swipeVelocityThresholdPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Initial,
                    )
                    val downPosition = down.position
                    val tracker = VelocityTracker()
                    tracker.addPointerInputChange(down)
                    val slop = viewConfiguration.touchSlop
                    var totalX = 0f
                    var horizontalLocked = false

                    while (!horizontalLocked) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: return@awaitEachGesture
                        tracker.addPointerInputChange(change)
                        if (!change.pressed) return@awaitEachGesture

                        val displacement = change.position - downPosition
                        val absX = displacement.x.absoluteValue
                        val absY = displacement.y.absoluteValue
                        if (absX + absY < slop) continue

                        val horizontalWins = absX >= absY * 1.08f
                        val verticalWins = absY >= absX * 1.18f
                        when {
                            verticalWins -> return@awaitEachGesture
                            horizontalWins || absX + absY >= slop * 2.5f -> {
                                if (displacement.x >= 0f || absX <= absY) {
                                    return@awaitEachGesture
                                }
                                horizontalLocked = true
                                totalX = displacement.x
                                onDismissSwipeDrag(totalX)
                                change.consume()
                            }
                        }
                    }

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        tracker.addPointerInputChange(change)
                        if (!change.pressed) break

                        val dx = change.positionChange().x
                        totalX += dx
                        onDismissSwipeDrag(dx)
                        change.consume()
                    }

                    val velocityX = tracker.calculateVelocity().x
                    val distanceCommitted = totalX <= -swipeThresholdPx
                    val flingCommitted =
                        totalX <= -slop * 1.5f && velocityX <= -swipeVelocityThresholdPx
                    onDismissSwipeSettle(distanceCommitted || flingCommitted)
                }
            }
    } else {
        modifier
            .fillMaxSize()
            .background(backgroundColor)
    }
    val hubCardEndPadding = 12.dp
    val headerHorizontalPadding = if (compactChrome) 14.dp else 18.dp
    val headerTopPadding = if (compactChrome) 2.dp else 6.dp
    val headerBottomPadding = if (compactChrome) 0.dp else 2.dp
    val titleFontSize = if (compactChrome) 16.sp else 19.sp
    val countFontSize = if (compactChrome) 12.sp else 14.sp
    val clearAllTextAlpha = if (compactChrome) 0.76f else 0.88f
    val listTopPadding = if (compactChrome) 6.dp else 10.dp
    val hubBackGestureExclusionModifier = rememberSystemGestureExclusionModifier(
        enabled = enableSwipeDismiss,
    )
    Box(modifier = hubModifier.then(hubBackGestureExclusionModifier)) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (includeStatusBarInset) {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = headerHorizontalPadding,
                        end = headerHorizontalPadding,
                        top = headerTopPadding,
                        bottom = headerBottomPadding,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Notification Hub",
                    color = Color.White,
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${activeFiltered.size}",
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = countFontSize,
                        fontWeight = FontWeight.Medium,
                    )
                    if (activeFiltered.isNotEmpty() && hasNotificationAccess) {
                        if (compactChrome) {
                            Text(
                                text = "Clear all",
                                color = Color.White.copy(alpha = clearAllTextAlpha),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onClearAll)
                                    .padding(start = 10.dp, top = 4.dp, end = 2.dp, bottom = 4.dp),
                            )
                        } else {
                            TextButton(onClick = onClearAll) {
                                Text("Clear all", color = Color.White.copy(alpha = clearAllTextAlpha))
                            }
                        }
                    }
                }
            }

            HubTabsRow(
                selected = selectedTab,
                onSelected = { selectedTab = it },
                compact = compactChrome,
            )

            if (selectedKeys.isNotEmpty()) {
                BatchActionRow(
                    count = selectedKeys.size,
                    onClear = {
                        selectedKeys.forEach { key -> onClearOne(key) }
                        selectedKeys = emptySet()
                    },
                    onSnooze = {
                        val selected = activeFiltered.filter { selectedKeys.contains(it.key) }
                        selected.forEach { notification ->
                            if (onSnoozeOne(notification.key, 15 * 60 * 1000L)) {
                                addSnoozed(notification, 15 * 60 * 1000L)
                            }
                        }
                        selectedKeys = emptySet()
                    },
                    onTogglePin = {
                        val anyUnpinned = selectedKeys.any { !pinnedKeys.contains(it) }
                        val updated = pinnedKeys.toMutableSet()
                        if (anyUnpinned) {
                            updated.addAll(selectedKeys)
                        } else {
                            updated.removeAll(selectedKeys)
                        }
                        persistPinned(updated)
                    },
                    onCancel = { selectedKeys = emptySet() },
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.22f), thickness = 1.dp)

            when {
                !hasNotificationAccess -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 24.dp),
                        ) {
                            Text(
                                text = "Notification access is required for Hub.",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                            )
                            Button(onClick = onRequestNotificationAccess) {
                                Text("Grant Notification Access")
                            }
                        }
                    }
                }

                activeFiltered.isEmpty() &&
                    (!showSnoozedSection || activeSnoozed.isEmpty()) -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No notifications in this filter",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 16.sp,
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = hubCardEndPadding,
                            top = listTopPadding,
                            bottom = navBottom + 68.dp,
                        ),
                    ) {
                        items(items = hubItems, key = { it.key }) { item ->
                            when (item) {
                                is NotificationHubStackItem -> {
                                    val group = item.group
                                    NotificationGroupCard(
                                        group = group,
                                        isCollapsed = collapsedGroupPackages.contains(group.packageName),
                                        pinnedKeys = pinnedKeys,
                                        selectedKeys = selectedKeys,
                                        leftSwipeAction = leftSwipeAction,
                                        rightSwipeAction = rightSwipeAction,
                                        swipeSplitPercent = swipeSplitPercent,
                                        onToggleCollapsed = {
                                            collapsedGroupPackages = if (collapsedGroupPackages.contains(group.packageName)) {
                                                collapsedGroupPackages - group.packageName
                                            } else {
                                                collapsedGroupPackages + group.packageName
                                            }
                                        },
                                        onClearGroup = { clearGroup(group) },
                                        onToggleSelected = { key ->
                                            selectedKeys = if (selectedKeys.contains(key)) selectedKeys - key else selectedKeys + key
                                        },
                                        onTogglePin = { key ->
                                            val updated = if (pinnedKeys.contains(key)) pinnedKeys - key else pinnedKeys + key
                                            persistPinned(updated)
                                        },
                                        onOpenNotification = onOpenNotification,
                                        onOpenAppNotificationSettings = onOpenAppNotificationSettings,
                                        onOpenChannelNotificationSettings = onOpenChannelNotificationSettings,
                                        onAskSnooze = { notification -> snoozePickerNotification = notification },
                                        onClear = { notification -> performSwipeAction(notification, HubSwipeAction.CLEAR) },
                                        onPerformSwipeAction = { notification, action -> performSwipeAction(notification, action) },
                                        onRunAction = onRunAction,
                                    )
                                }

                                is NotificationHubSingleItem -> {
                                    val notification = item.notification
                                    NotificationHubCard(
                                        notification = notification,
                                        isPinned = pinnedKeys.contains(notification.key),
                                        isSelected = selectedKeys.contains(notification.key),
                                        leftSwipeAction = leftSwipeAction,
                                        rightSwipeAction = rightSwipeAction,
                                        swipeSplitPercent = swipeSplitPercent,
                                        onToggleSelected = {
                                            selectedKeys = if (selectedKeys.contains(notification.key)) {
                                                selectedKeys - notification.key
                                            } else {
                                                selectedKeys + notification.key
                                            }
                                        },
                                        onTogglePin = {
                                            val updated = if (pinnedKeys.contains(notification.key)) {
                                                pinnedKeys - notification.key
                                            } else {
                                                pinnedKeys + notification.key
                                            }
                                            persistPinned(updated)
                                        },
                                        onOpen = { onOpenNotification(notification) },
                                        onClear = { performSwipeAction(notification, HubSwipeAction.CLEAR) },
                                        onAskSnooze = { snoozePickerNotification = notification },
                                        onPerformSwipeAction = { action -> performSwipeAction(notification, action) },
                                        onRunAction = onRunAction,
                                        onOpenAppNotificationSettings = onOpenAppNotificationSettings,
                                        onOpenChannelNotificationSettings = onOpenChannelNotificationSettings,
                                    )
                                }
                            }
                        }

                        if (showSnoozedSection && activeSnoozed.isNotEmpty()) {
                            item(key = "snoozed-header") {
                                Text(
                                    text = "Snoozed",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                                )
                            }
                            items(items = activeSnoozed, key = { "snoozed-${it.key}-${it.untilAt}" }) { item ->
                                SnoozedCard(
                                    item = item,
                                    onRemove = {
                                        val updated = snoozedItems.filterNot { it.key == item.key && it.untilAt == item.untilAt }
                                        snoozedItems = updated
                                        writeSnoozedNotifications(context, updated)
                                    },
                                )
                            }
                        }

                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }

    snoozePickerNotification?.let { notification ->
        AlertDialog(
            onDismissRequest = { snoozePickerNotification = null },
            title = { Text("Snooze Notification") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            snoozePickerNotification = null
                            enqueueUndoable(
                                notification = notification,
                                message = "Snoozed 15 minutes",
                                commit = {
                                    val ok = onSnoozeOne(notification.key, 15 * 60 * 1000L)
                                    if (ok) addSnoozed(notification, 15 * 60 * 1000L)
                                    ok
                                },
                            )
                        },
                    ) { Text("15 minutes") }
                    TextButton(
                        onClick = {
                            snoozePickerNotification = null
                            enqueueUndoable(
                                notification = notification,
                                message = "Snoozed 1 hour",
                                commit = {
                                    val ok = onSnoozeOne(notification.key, 60 * 60 * 1000L)
                                    if (ok) addSnoozed(notification, 60 * 60 * 1000L)
                                    ok
                                },
                            )
                        },
                    ) { Text("1 hour") }
                    TextButton(
                        onClick = {
                            snoozePickerNotification = null
                            val duration = durationUntilTonight()
                            enqueueUndoable(
                                notification = notification,
                                message = "Snoozed until tonight",
                                commit = {
                                    val ok = onSnoozeOne(notification.key, duration)
                                    if (ok) addSnoozed(notification, duration)
                                    ok
                                },
                            )
                        },
                    ) { Text("Tonight") }
                }
            },
            confirmButton = {
                TextButton(onClick = { snoozePickerNotification = null }) {
                    Text("Close")
                }
            },
        )
    }
}

private data class NotificationAppGroup(
    val packageName: String,
    val appName: String,
    val notifications: List<NotificationPreview>,
)

private sealed interface NotificationHubListItem {
    val key: String
    val topNotification: NotificationPreview
}

private data class NotificationHubStackItem(
    val group: NotificationAppGroup,
) : NotificationHubListItem {
    override val key: String = "group:${group.packageName}"
    override val topNotification: NotificationPreview = group.notifications.first()
}

private data class NotificationHubSingleItem(
    val notification: NotificationPreview,
) : NotificationHubListItem {
    override val key: String = notification.key
    override val topNotification: NotificationPreview = notification
}

@Composable
private fun NotificationGroupCard(
    group: NotificationAppGroup,
    isCollapsed: Boolean,
    pinnedKeys: Set<String>,
    selectedKeys: Set<String>,
    leftSwipeAction: HubSwipeAction,
    rightSwipeAction: HubSwipeAction,
    swipeSplitPercent: Int,
    onToggleCollapsed: () -> Unit,
    onClearGroup: () -> Unit,
    onToggleSelected: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenNotification: (NotificationPreview) -> Unit,
    onOpenAppNotificationSettings: (String) -> Unit,
    onOpenChannelNotificationSettings: (String, String?) -> Unit,
    onAskSnooze: (NotificationPreview) -> Unit,
    onClear: (NotificationPreview) -> Unit,
    onPerformSwipeAction: (NotificationPreview, HubSwipeAction) -> Unit,
    onRunAction: (String, Int, String?) -> Boolean,
) {
    val icon = rememberPackageIconBitmap(group.packageName)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            color = Color.Black.copy(alpha = 0.62f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleCollapsed)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = group.appName,
                        modifier = Modifier.size(26.dp),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.15f)),
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = group.appName,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${group.notifications.size} notifications",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                    )
                }

                Text(
                    text = if (isCollapsed) "Collapsed" else "Expanded",
                    color = Color.White.copy(alpha = 0.58f),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(
                    text = "Clear stack",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onClearGroup)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Icon(
                    imageVector = if (isCollapsed) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isCollapsed) "Expand notification group" else "Collapse notification group",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }

        if (!isCollapsed) {
            group.notifications.forEach { notification ->
                NotificationHubCard(
                    notification = notification,
                    isPinned = pinnedKeys.contains(notification.key),
                    isSelected = selectedKeys.contains(notification.key),
                    leftSwipeAction = leftSwipeAction,
                    rightSwipeAction = rightSwipeAction,
                    swipeSplitPercent = swipeSplitPercent,
                    onToggleSelected = { onToggleSelected(notification.key) },
                    onTogglePin = { onTogglePin(notification.key) },
                    onOpen = { onOpenNotification(notification) },
                    onClear = { onClear(notification) },
                    onAskSnooze = { onAskSnooze(notification) },
                    onPerformSwipeAction = { action -> onPerformSwipeAction(notification, action) },
                    onRunAction = onRunAction,
                    onOpenAppNotificationSettings = onOpenAppNotificationSettings,
                    onOpenChannelNotificationSettings = onOpenChannelNotificationSettings,
                )
            }
        }
    }
}

@Composable
private fun NotificationHubCard(
    notification: NotificationPreview,
    isPinned: Boolean,
    isSelected: Boolean,
    leftSwipeAction: HubSwipeAction,
    rightSwipeAction: HubSwipeAction,
    swipeSplitPercent: Int,
    onToggleSelected: () -> Unit,
    onTogglePin: () -> Unit,
    onOpen: () -> Unit,
    onClear: () -> Unit,
    onAskSnooze: () -> Unit,
    onPerformSwipeAction: (HubSwipeAction) -> Unit,
    onRunAction: (String, Int, String?) -> Boolean,
    onOpenAppNotificationSettings: (String) -> Unit,
    onOpenChannelNotificationSettings: (String, String?) -> Unit,
) {
    val icon = rememberPackageIconBitmap(notification.packageName)
    val previewSwipeThreshold = 0.08f
    val swipeCommitThreshold = 0.12f
    val swipeVelocityThresholdPx = with(LocalDensity.current) { 900.dp.toPx() }
    val replyAction = remember(notification.actions) {
        notification.actions.firstOrNull { it.hasRemoteInput }
    }
    val quickActions = remember(notification.actions) {
        notification.actions.filterNot { it.hasRemoteInput }.take(3)
    }
    val quickReplyVisible = remember(notification.key) { mutableStateOf(false) }
    val quickReplyText = remember(notification.key) { mutableStateOf("") }
    var showOptionsDialog by remember(notification.key) { mutableStateOf(false) }

    var cardWidthPx by remember(notification.key) { mutableFloatStateOf(1f) }
    var dragOffsetPx by remember(notification.key) { mutableFloatStateOf(0f) }
    var isSwipeDragging by remember(notification.key) { mutableStateOf(false) }
    // Keep the State object (not delegated) so we can read .value in the layout-phase
    // offset lambda without triggering recomposition on every animation frame.
    val animatedOffsetState = animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = spring(
            dampingRatio = 0.90f,
            stiffness = Spring.StiffnessLow,
        ),
        label = "hubCardSwipeOffset",
    )
    val displayedOffsetPx by remember(notification.key) {
        derivedStateOf {
            if (isSwipeDragging) dragOffsetPx else animatedOffsetState.value
        }
    }
    val showSwipeBackground by remember(notification.key) {
        derivedStateOf { displayedOffsetPx.absoluteValue / cardWidthPx.coerceAtLeast(1f) > 0.01f }
    }
    val shortSwipeLabel = remember(notification.key, leftSwipeAction, replyAction) {
        if (leftSwipeAction == HubSwipeAction.VIEW && replyAction != null) "Reply" else leftSwipeAction.label
    }
    val longSwipeLabel = remember(notification.key, rightSwipeAction, replyAction) {
        if (rightSwipeAction == HubSwipeAction.VIEW && replyAction != null) "Reply" else rightSwipeAction.label
    }
    val activeSwipeLabel by remember(
        notification.key,
        shortSwipeLabel,
        longSwipeLabel,
        swipeSplitPercent,
    ) {
        derivedStateOf {
            val progress = displayedOffsetPx / cardWidthPx.coerceAtLeast(1f)
            if (progress < previewSwipeThreshold) {
                null
            } else if (isLongHubSwipe(progress, swipeSplitPercent)) {
                longSwipeLabel
            } else {
                shortSwipeLabel
            }
        }
    }
    val activeSwipeBackground by remember(
        notification.key,
        leftSwipeAction,
        rightSwipeAction,
        swipeSplitPercent,
    ) {
        derivedStateOf {
            val progress = displayedOffsetPx / cardWidthPx.coerceAtLeast(1f)
            when {
                progress < previewSwipeThreshold -> null
                isLongHubSwipe(progress, swipeSplitPercent) -> hubSwipeActionBackground(rightSwipeAction)
                else -> hubSwipeActionBackground(leftSwipeAction)
            }
        }
    }
    val swipeActionLabel = activeSwipeLabel.orEmpty()
    val swipeBackground = activeSwipeBackground ?: hubSwipeActionBackground(null)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { size -> cardWidthPx = size.width.toFloat().coerceAtLeast(1f) }
            .clip(RoundedCornerShape(12.dp)),
    ) {
        if (showSwipeBackground) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(swipeBackground),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = swipeActionLabel,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 14.dp),
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(displayedOffsetPx.roundToInt(), 0) }
                .pointerInput(
                    notification.key,
                    leftSwipeAction,
                    rightSwipeAction,
                    swipeSplitPercent,
                    replyAction,
                    swipeVelocityThresholdPx,
                ) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downPosition = down.position
                        val tracker = VelocityTracker()
                        tracker.addPointerInputChange(down)

                        val slop = viewConfiguration.touchSlop
                        var horizontalLocked = false

                        while (!horizontalLocked) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                            if (!change.pressed) {
                                dragOffsetPx = 0f
                                isSwipeDragging = false
                                return@awaitEachGesture
                            }
                            tracker.addPointerInputChange(change)

                            val absX = (change.position.x - downPosition.x).absoluteValue
                            val absY = (change.position.y - downPosition.y).absoluteValue
                            val total = absX + absY
                            if (total < slop) continue

                            val horizontalWins = absX >= absY * 1.08f
                            val verticalWins = absY >= absX * 1.22f
                            when {
                                verticalWins -> {
                                    dragOffsetPx = 0f
                                    isSwipeDragging = false
                                    return@awaitEachGesture
                                }
                                horizontalWins || (total > slop * 2.5f && absX > absY) -> {
                                    val initialHorizontalDelta = change.position.x - downPosition.x
                                    if (initialHorizontalDelta <= 0f) {
                                        dragOffsetPx = 0f
                                        isSwipeDragging = false
                                        return@awaitEachGesture
                                    }
                                    horizontalLocked = true
                                    isSwipeDragging = true
                                    dragOffsetPx = initialHorizontalDelta.coerceIn(0f, cardWidthPx)
                                    change.consume()
                                }
                            }
                        }

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            tracker.addPointerInputChange(change)
                            if (!change.pressed) break

                            val delta = change.positionChange()
                            val next = (dragOffsetPx + delta.x).coerceIn(0f, cardWidthPx)
                            if (next != dragOffsetPx) {
                                dragOffsetPx = next
                                change.consume()
                            }
                        }

                        val settledOffset = dragOffsetPx
                        val progress = (settledOffset / cardWidthPx).coerceIn(0f, 1f)
                        val velocityX = tracker.calculateVelocity().x
                        val flingCommitted =
                            settledOffset >= slop * 1.5f &&
                                velocityX >= swipeVelocityThresholdPx
                        isSwipeDragging = false
                        if (progress >= swipeCommitThreshold || flingCommitted) {
                            val action = if (isLongHubSwipe(progress, swipeSplitPercent)) {
                                rightSwipeAction
                            } else {
                                leftSwipeAction
                            }
                            if (action == HubSwipeAction.VIEW && replyAction != null) {
                                quickReplyVisible.value = true
                            } else {
                                onPerformSwipeAction(action)
                            }
                        }
                        dragOffsetPx = 0f
                    }
                }
                .combinedClickable(
                    onClick = {
                        if (isSelected) onToggleSelected() else onOpen()
                    },
                    onLongClick = { showOptionsDialog = true },
                ),
            color = if (isSelected) Color(0x775C97E8) else Color.Black.copy(alpha = 0.66f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            shape = RoundedCornerShape(12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (icon != null) {
                        Image(
                            bitmap = icon,
                            contentDescription = notification.appName,
                            modifier = Modifier.size(30.dp),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = notification.appName,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatNotificationTime(notification.postedAt),
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 10.sp,
                            )
                        }

                        Text(
                            text = notification.title.ifBlank { "Notification" },
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        if (notification.text.isNotBlank()) {
                            Text(
                                text = notification.text,
                                color = Color.White.copy(alpha = 0.86f),
                                fontSize = 12.sp,
                                maxLines = 8,
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        Text(
                            text = if (isPinned) "★" else "☆",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onTogglePin)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )

                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Notification options",
                            tint = Color.White.copy(alpha = 0.82f),
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .clickable { showOptionsDialog = true }
                                .padding(1.dp),
                        )
                    }
                }

                if (quickReplyVisible.value && replyAction != null) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 1.dp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedTextField(
                            value = quickReplyText.value,
                            onValueChange = { quickReplyText.value = it },
                            singleLine = true,
                            placeholder = {
                                Text("Reply", color = Color.White.copy(alpha = 0.64f), fontSize = 12.sp)
                            },
                            textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = {
                                val sent = onRunAction(notification.key, replyAction.index, quickReplyText.value)
                                if (sent) {
                                    quickReplyText.value = ""
                                    quickReplyVisible.value = false
                                }
                            },
                        ) {
                            Text("Send")
                        }
                    }
                }
            }
        }
    }

    if (showOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showOptionsDialog = false },
            title = {
                Text(
                    text = notification.title.ifBlank { notification.appName },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HubDialogOption("View") {
                        showOptionsDialog = false
                        onOpen()
                    }
                    HubDialogOption("Share") {
                        showOptionsDialog = false
                        onPerformSwipeAction(HubSwipeAction.SHARE)
                    }
                    if (replyAction != null) {
                        HubDialogOption("Reply") {
                            showOptionsDialog = false
                            quickReplyVisible.value = true
                        }
                    }
                    quickActions.forEach { action ->
                        HubDialogOption(action.title) {
                            showOptionsDialog = false
                            onRunAction(notification.key, action.index, null)
                        }
                    }
                    HubDialogOption("Snooze") {
                        showOptionsDialog = false
                        onAskSnooze()
                    }
                    HubDialogOption("Clear") {
                        showOptionsDialog = false
                        onClear()
                    }
                    HubDialogOption(if (isPinned) "Unpin" else "Pin") {
                        showOptionsDialog = false
                        onTogglePin()
                    }
                    HubDialogOption(if (isSelected) "Deselect" else "Select") {
                        showOptionsDialog = false
                        onToggleSelected()
                    }
                    HubDialogOption("App notification settings") {
                        showOptionsDialog = false
                        onOpenAppNotificationSettings(notification.packageName)
                    }
                    HubDialogOption("Block channel") {
                        showOptionsDialog = false
                        onOpenChannelNotificationSettings(notification.packageName, notification.channelId)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showOptionsDialog = false }) {
                    Text("Close")
                }
            },
        )
    }
}

@Composable
private fun HubDialogOption(
    label: String,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        color = Color.White,
        fontSize = 13.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

private fun hubSwipeActionBackground(action: HubSwipeAction?): Color {
    return when (action) {
        HubSwipeAction.CLEAR -> Color(0x66C62828)
        HubSwipeAction.SNOOZE -> Color(0x668C6D1F)
        HubSwipeAction.PIN -> Color(0x666B4FA6)
        HubSwipeAction.SELECT -> Color(0x66508B55)
        HubSwipeAction.APP_NOTIFICATION_SETTINGS,
        HubSwipeAction.BLOCK_CHANNEL -> Color(0x665C5C70)
        HubSwipeAction.NONE -> Color(0x334A4A4A)
        HubSwipeAction.VIEW,
        HubSwipeAction.SHARE,
        null -> Color(0x663A63A8)
    }
}

private fun shareNotificationPreview(
    context: Context,
    notification: NotificationPreview,
) {
    val lines = buildList {
        add(notification.appName)
        add(notification.title.ifBlank { "Notification" })
        notification.text.takeIf { it.isNotBlank() }?.let(::add)
    }

    val shareIntent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, notification.title.ifBlank { notification.appName })
        .putExtra(Intent.EXTRA_TEXT, lines.joinToString(separator = "\n"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    runCatching {
        context.startActivity(Intent.createChooser(shareIntent, "Share notification").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure {
        Toast.makeText(context, "Unable to share this notification", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun NotificationActionsRow(
    notification: NotificationPreview,
    actions: List<NotificationActionPreview>,
    onRunAction: (String, Int, String?) -> Boolean,
) {
    val shown = actions.take(3)
    val replyVisible = remember(notification.key) { mutableStateOf<Int?>(null) }
    val replyText = remember(notification.key) { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            shown.forEach { action ->
                Text(
                    text = action.title,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable {
                            if (action.hasRemoteInput) {
                                replyVisible.value = action.index
                            } else {
                                onRunAction(notification.key, action.index, null)
                            }
                        }
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                )
            }
        }

        val activeReplyIndex = replyVisible.value
        if (activeReplyIndex != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = replyText.value,
                    onValueChange = { replyText.value = it },
                    singleLine = true,
                    placeholder = { Text("Reply", color = Color.White.copy(alpha = 0.64f), fontSize = 12.sp) },
                    textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = {
                        val sent = onRunAction(notification.key, activeReplyIndex, replyText.value)
                        if (sent) {
                            replyText.value = ""
                            replyVisible.value = null
                        }
                    },
                ) {
                    Text("Send")
                }
            }
        }
    }
}

@Composable
private fun HubTabsRow(
    selected: HubTab,
    onSelected: (HubTab) -> Unit,
    compact: Boolean = false,
) {
    val rowVerticalPadding = if (compact) 2.dp else 6.dp
    val rowHorizontalPadding = if (compact) 10.dp else 8.dp
    val tabSpacing = if (compact) 3.dp else 4.dp
    val tabFontSize = if (compact) 12.sp else 13.sp
    val tabCorner = if (compact) 8.dp else 10.dp
    val tabHorizontalPadding = if (compact) 7.dp else 8.dp
    val tabVerticalPadding = if (compact) 3.dp else 4.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = rowVerticalPadding, horizontal = rowHorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(tabSpacing),
    ) {
        HubTab.entries.forEach { tab ->
            Text(
                text = tab.label,
                color = if (selected == tab) Color.White else Color.White.copy(alpha = 0.6f),
                fontSize = tabFontSize,
                fontWeight = if (selected == tab) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier
                    .clip(RoundedCornerShape(tabCorner))
                    .clickable { onSelected(tab) }
                    .padding(horizontal = tabHorizontalPadding, vertical = tabVerticalPadding),
            )
        }
    }
}

@Composable
private fun BatchActionRow(
    count: Int,
    onClear: () -> Unit,
    onSnooze: () -> Unit,
    onTogglePin: () -> Unit,
    onCancel: () -> Unit,
) {
    Surface(
        color = Color(0x664A90E2),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("$count selected", color = Color.White, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onClear) { Text("Clear") }
                TextButton(onClick = onSnooze) { Text("Snooze 15m") }
                TextButton(onClick = onTogglePin) { Text("Pin/Unpin") }
                TextButton(onClick = onCancel) { Text("Done") }
            }
        }
    }
}

@Composable
private fun SnoozedCard(
    item: SnoozedNotification,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.28f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.appName, color = Color.White.copy(alpha = 0.88f), fontSize = 12.sp)
                Text(
                    text = item.title.ifBlank { "Notification" },
                    color = Color.White,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Until ${formatNotificationTime(item.untilAt)}",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                )
            }
            Text(
                text = "Remove",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRemove)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun TopBandSoundControl(
    soundProfile: SoundProfile,
    launcherSoundPresets: List<LauncherSoundPreset>,
    onSoundTap: () -> Unit,
    onSoundProfileSelected: (LauncherSoundPreset) -> Unit,
    modifier: Modifier = Modifier,
    contentAlpha: Float = 1f,
) {
    var soundProfilesExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.graphicsLayer { alpha = contentAlpha }) {
        TopBandIconAction(
            icon = soundProfileIcon(soundProfile),
            contentDescription = "Sound profile",
            onClick = onSoundTap,
            onLongPress = {
                if (launcherSoundPresets.isNotEmpty()) {
                    soundProfilesExpanded = true
                }
            },
        )
        DropdownMenu(
            expanded = soundProfilesExpanded,
            onDismissRequest = { soundProfilesExpanded = false },
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(GLASS_DIALOG_COLOR),
        ) {
            launcherSoundPresets.forEach { preset ->
                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = preset.name,
                                color = Color.White,
                            )
                            Text(
                                text = launcherSoundPresetSummary(preset),
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 11.sp,
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = soundProfileIcon(preset.mode),
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                        )
                    },
                    onClick = {
                        soundProfilesExpanded = false
                        onSoundProfileSelected(preset)
                    },
                )
            }
        }
    }
}

@Composable
private fun TopBandActionRow(
    soundProfile: SoundProfile,
    launcherSoundPresets: List<LauncherSoundPreset>,
    notificationItems: List<Pair<String, Int>>,
    hasNotificationAccess: Boolean,
    onSoundTap: () -> Unit,
    onSoundProfileSelected: (LauncherSoundPreset) -> Unit,
    onSearchTap: () -> Unit,
    onNotificationPermissionTap: () -> Unit,
    onNotificationTap: (String) -> Unit,
    barHeight: Dp = TOP_ACTION_BAR_HEIGHT,
    modifier: Modifier = Modifier,
    contentAlpha: Float = 1f,
    onMeasured: (topPx: Int, heightPx: Int) -> Unit = { _, _ -> },
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .padding(horizontal = 10.dp),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .onGloballyPositioned { coordinates ->
                    onMeasured(
                        coordinates.positionInRoot().y.roundToInt(),
                        coordinates.size.height,
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart),
            ) {
                TopBandSoundControl(
                    soundProfile = soundProfile,
                    launcherSoundPresets = launcherSoundPresets,
                    onSoundTap = onSoundTap,
                    onSoundProfileSelected = onSoundProfileSelected,
                    contentAlpha = contentAlpha,
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 42.dp)
                    .graphicsLayer { alpha = contentAlpha },
                contentAlignment = Alignment.Center,
            ) {
                if (hasNotificationAccess && notificationItems.isNotEmpty()) {
                    NotificationInlineRow(
                        notificationItems = notificationItems,
                        onNotificationTap = onNotificationTap,
                    )
                } else if (!hasNotificationAccess) {
                    Text(
                        text = "Enable notification access",
                        color = CLASSIC_SECONDARY_TEXT,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable(onClick = onNotificationPermissionTap),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .graphicsLayer { alpha = contentAlpha },
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopBandIconAction(
                    icon = Icons.Default.Search,
                    contentDescription = "Search",
                    onClick = onSearchTap,
                )
            }
        }
    }
}

@Composable
private fun CenteredClockText(
    hourText: String,
    amPmText: String?,
    hourFontSize: androidx.compose.ui.unit.TextUnit,
    hourLineHeight: androidx.compose.ui.unit.TextUnit,
    amPmFontSize: androidx.compose.ui.unit.TextUnit,
    amPmGap: Dp,
    onClockTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showAmPm = !amPmText.isNullOrBlank()
    Layout(
        modifier = modifier,
        content = {
            Text(
                text = hourText,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = hourFontSize,
                lineHeight = hourLineHeight,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1,
                modifier = Modifier.clickable(onClick = onClockTap),
            )
            if (showAmPm) {
                Text(
                    text = amPmText.orEmpty(),
                    color = CLASSIC_MUTED_TEXT,
                    fontSize = amPmFontSize,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    modifier = Modifier.clickable(onClick = onClockTap),
                )
            }
        },
    ) { measurables, constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val hourPlaceable = measurables[0].measure(looseConstraints)
        val amPmPlaceable = measurables.getOrNull(1)?.measure(looseConstraints)
        val gapPx = if (amPmPlaceable != null) amPmGap.roundToPx() else 0
        val width = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            hourPlaceable.width + gapPx + (amPmPlaceable?.width ?: 0)
        }.coerceAtLeast(constraints.minWidth)
        val contentHeight = maxOf(hourPlaceable.height, amPmPlaceable?.height ?: 0)
        val height = contentHeight.coerceAtLeast(constraints.minHeight)
        val hourX = ((width - hourPlaceable.width) / 2).coerceAtLeast(0)
        val hourY = ((height - hourPlaceable.height) / 2).coerceAtLeast(0)

        layout(width, height) {
            hourPlaceable.placeRelative(hourX, hourY)
            amPmPlaceable?.let { amPm ->
                val hourBaseline = hourPlaceable[FirstBaseline]
                val amPmBaseline = amPm[FirstBaseline]
                val baselineAlignedY = if (
                    hourBaseline != androidx.compose.ui.layout.AlignmentLine.Unspecified &&
                    amPmBaseline != androidx.compose.ui.layout.AlignmentLine.Unspecified
                ) {
                    hourY + hourBaseline - amPmBaseline
                } else {
                    hourY + hourPlaceable.height - amPm.height
                }
                val amPmX = (hourX + hourPlaceable.width + gapPx)
                    .coerceAtMost(width - amPm.width)
                    .coerceAtLeast(0)
                val amPmY = baselineAlignedY
                    .coerceAtMost(height - amPm.height)
                    .coerceAtLeast(0)
                amPm.placeRelative(amPmX, amPmY)
            }
        }
    }
}

@Composable
private fun ClassicHubHandleBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val handleAlpha = (0.16f + (clampedProgress * 0.28f)).coerceIn(0.16f, 0.42f)
    val visualHeight = HANDLE_BAR_HEIGHT + (4.dp * clampedProgress)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(visualHeight)
            .background(CLASSIC_HUB_BOTTOM_BAR_BRUSH),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(CLASSIC_SEPARATOR_COLOR),
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(34.dp)
                .height(3.dp)
                .graphicsLayer { alpha = handleAlpha }
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.26f)),
        )
    }
}

@Composable
private fun TopOverlayBand(
    now: LocalDateTime,
    use24HourClock: Boolean,
    compactMode: Boolean,
    classicHubCompressionProgress: Float = 0f,
    notificationItems: List<Pair<String, Int>>,
    hasNotificationAccess: Boolean,
    hasCalendarPermission: Boolean,
    nextMeetings: List<CalendarMeetingPreview>,
    soundProfile: SoundProfile,
    launcherSoundPresets: List<LauncherSoundPreset>,
    onClockTap: () -> Unit,
    onNextMeetingTap: (CalendarMeetingPreview) -> Unit,
    onCalendarAccessTap: () -> Unit,
    onSoundTap: () -> Unit,
    onSoundProfileSelected: (LauncherSoundPreset) -> Unit,
    onSearchTap: () -> Unit,
    onWallpaperTap: () -> Unit,
    onLauncherSettingsTap: () -> Unit,
    onFeedbackTap: () -> Unit,
    onAboutTap: () -> Unit,
    onNotificationPermissionTap: () -> Unit,
    onNotificationTap: (String) -> Unit,
    actionRowModifier: Modifier = Modifier,
    actionRowContentAlpha: Float = 1f,
    onActionRowMeasured: (topPx: Int, heightPx: Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val headerCompression = classicHubCompressionProgress.coerceIn(0f, 1f)
    val expandedHeaderScale = (1f - (0.16f * headerCompression)).coerceAtLeast(0.82f)
    val expandedHeaderShiftPx = with(LocalDensity.current) { (8.dp * headerCompression).toPx() }
    val hourText = now.format(
        DateTimeFormatter.ofPattern(
            if (use24HourClock) "HH:mm" else "h:mm",
            Locale.getDefault(),
        ),
    )
    val amPmText = if (use24HourClock) {
        null
    } else {
        now.format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
    }
    val dateText = now.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
    var overflowMenuExpanded by remember { mutableStateOf(false) }

    @Composable
    fun OverflowControl() {
        Box {
            TopBandIconAction(
                icon = Icons.Default.MoreVert,
                contentDescription = "More options",
                onClick = { overflowMenuExpanded = true },
            )
            DropdownMenu(
                expanded = overflowMenuExpanded,
                onDismissRequest = { overflowMenuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("Change wallpaper") },
                    onClick = {
                        overflowMenuExpanded = false
                        onWallpaperTap()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Launcher settings") },
                    onClick = {
                        overflowMenuExpanded = false
                        onLauncherSettingsTap()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Feedback") },
                    onClick = {
                        overflowMenuExpanded = false
                        onFeedbackTap()
                    },
                )
                DropdownMenuItem(
                    text = { Text("About") },
                    onClick = {
                        overflowMenuExpanded = false
                        onAboutTap()
                    },
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TOP_BAND_BRUSH),
    ) {
        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

        if (compactMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(COMPACT_TOP_BAR_HEIGHT)
                    .padding(horizontal = 10.dp),
            ) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TopBandSoundControl(
                        soundProfile = soundProfile,
                        launcherSoundPresets = launcherSoundPresets,
                        onSoundTap = onSoundTap,
                        onSoundProfileSelected = onSoundProfileSelected,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateText,
                        color = CLASSIC_MUTED_TEXT,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                CenteredClockText(
                    hourText = hourText,
                    amPmText = amPmText,
                    hourFontSize = 26.sp,
                    hourLineHeight = 26.sp,
                    amPmFontSize = 14.sp,
                    amPmGap = 6.dp,
                    onClockTap = onClockTap,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TopBandIconAction(
                        icon = Icons.Default.Search,
                        contentDescription = "Search",
                        onClick = onSearchTap,
                    )
                    OverflowControl()
                }
            }
            HorizontalDivider(color = CLASSIC_SEPARATOR_COLOR, thickness = 1.dp)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 6.dp)
                    .graphicsLayer {
                        scaleX = expandedHeaderScale
                        scaleY = expandedHeaderScale
                        translationY = -expandedHeaderShiftPx
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    },
            ) {
                Text(
                    text = dateText,
                    color = CLASSIC_MUTED_TEXT,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.CenterStart),
                )

                CenteredClockText(
                    hourText = hourText,
                    amPmText = amPmText,
                    hourFontSize = 46.sp,
                    hourLineHeight = 46.sp,
                    amPmFontSize = 20.sp,
                    amPmGap = 8.dp,
                    onClockTap = onClockTap,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                )

                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    OverflowControl()
                }
            }

            HorizontalDivider(color = CLASSIC_SEPARATOR_COLOR, thickness = 1.dp)

            TopBandActionRow(
                soundProfile = soundProfile,
                launcherSoundPresets = launcherSoundPresets,
                notificationItems = notificationItems,
                hasNotificationAccess = hasNotificationAccess,
                onSoundTap = onSoundTap,
                onSoundProfileSelected = onSoundProfileSelected,
                onSearchTap = onSearchTap,
                onNotificationPermissionTap = onNotificationPermissionTap,
                onNotificationTap = onNotificationTap,
                modifier = actionRowModifier,
                contentAlpha = actionRowContentAlpha,
                onMeasured = onActionRowMeasured,
            )

            if (nextMeetings.isNotEmpty() || !hasCalendarPermission) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.10f), thickness = 1.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    if (nextMeetings.isNotEmpty()) {
                        nextMeetings.forEachIndexed { index, meeting ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = formatCalendarMeetingSummary(meeting, use24HourClock),
                                    color = CLASSIC_MUTED_TEXT,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNextMeetingTap(meeting) },
                                )
                            }
                            if (index != nextMeetings.lastIndex) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.06f), thickness = 1.dp)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Enable calendar access to show upcoming events",
                                color = CLASSIC_SECONDARY_TEXT,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable(onClick = onCalendarAccessTap),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = CLASSIC_SEPARATOR_COLOR, thickness = 1.dp)
        }
    }
}

@Composable
private fun IconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    label: String? = null,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
) {
    val interactionModifier = if (onLongPress != null) {
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongPress,
        )
    } else {
        Modifier.clickable(onClick = onClick)
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .then(interactionModifier)
            .padding(horizontal = if (label.isNullOrBlank()) 0.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(24.dp),
            )
        }
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun TopBandIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
) {
    val interactionModifier = if (onLongPress != null) {
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongPress,
        )
    } else {
        Modifier.clickable(onClick = onClick)
    }

    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .then(interactionModifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun classicTileHousingBrush(isSelected: Boolean): Brush {
    return Brush.verticalGradient(
        colors = if (isSelected) {
            listOf(
                Color(0xFF6A97FF).copy(alpha = 0.34f),
                Color(0xFF345DA6).copy(alpha = 0.24f),
                Color(0xFF0A1322).copy(alpha = 0.30f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.16f),
                Color(0xFFCFE0FF).copy(alpha = 0.08f),
                Color.Black.copy(alpha = 0.18f),
            )
        },
    )
}

private fun classicTileFooterBrush(isSelected: Boolean): Brush {
    return Brush.verticalGradient(
        colors = if (isSelected) {
            listOf(
                Color(0xFF1B3768).copy(alpha = 0.56f),
                Color(0xFF101D36).copy(alpha = 0.72f),
            )
        } else {
            listOf(
                Color.Black.copy(alpha = 0.10f),
                Color.Black.copy(alpha = 0.18f),
            )
        },
    )
}

private fun classicFolderAccent(name: String): Color {
    val palette = listOf(
        Color(0xFF7BA9FF),
        Color(0xFF63D8AC),
        Color(0xFFF36CD8),
        Color(0xFFFFC667),
    )
    val index = name.lowercase(Locale.getDefault()).hashCode().absoluteValue % palette.size
    return palette[index]
}

private val drawerFolderIconOptions = listOf(
    DrawerFolderIconOption(
        id = DEFAULT_DRAWER_FOLDER_ICON_ID,
        label = "Folder",
        topColor = Color(0xFFE8E8E8),
        bottomColor = Color(0xFF8C8C8C),
        glyph = DrawerFolderIconGlyph.HOME,
    ),
    DrawerFolderIconOption(
        id = "im",
        label = "IM",
        topColor = Color(0xFFE5D05A),
        bottomColor = Color(0xFF6F5F0E),
        glyph = DrawerFolderIconGlyph.MESSAGE,
    ),
    DrawerFolderIconOption(
        id = "games",
        label = "Games",
        topColor = Color(0xFFDE7AF3),
        bottomColor = Color(0xFF4D0757),
        glyph = DrawerFolderIconGlyph.GAME,
    ),
    DrawerFolderIconOption(
        id = "media",
        label = "Media",
        topColor = Color(0xFFD4D6D8),
        bottomColor = Color(0xFF1E2023),
        glyph = DrawerFolderIconGlyph.SCREEN,
    ),
    DrawerFolderIconOption(
        id = "messages",
        label = "Mail",
        topColor = Color(0xFFE5D05A),
        bottomColor = Color(0xFF6F5F0E),
        glyph = DrawerFolderIconGlyph.MESSAGE,
    ),
    DrawerFolderIconOption(
        id = "social",
        label = "Social",
        topColor = Color(0xFFE5D05A),
        bottomColor = Color(0xFF6F5F0E),
        glyph = DrawerFolderIconGlyph.MESSAGE,
        assetName = "socialfeeds",
    ),
    DrawerFolderIconOption(
        id = "browser",
        label = "Web",
        topColor = Color(0xFFD4D6D8),
        bottomColor = Color(0xFF1E2023),
        glyph = DrawerFolderIconGlyph.SCREEN,
    ),
    DrawerFolderIconOption(
        id = "tools",
        label = "Tools",
        topColor = Color(0xFFD4D6D8),
        bottomColor = Color(0xFF1E2023),
        glyph = DrawerFolderIconGlyph.SCREEN,
        assetName = "options",
    ),
    DrawerFolderIconOption(
        id = "applications",
        label = "Apps",
        topColor = Color(0xFFD4D6D8),
        bottomColor = Color(0xFF1E2023),
        glyph = DrawerFolderIconGlyph.SCREEN,
    ),
)

private fun drawerFolderIconOption(iconId: String?): DrawerFolderIconOption {
    return drawerFolderIconOptions.firstOrNull { it.id == iconId } ?: drawerFolderIconOptions[0]
}

@Composable
private fun rememberFake7FolderIconBitmap(iconId: String?): androidx.compose.ui.graphics.ImageBitmap? {
    val context = LocalContext.current
    val option = drawerFolderIconOption(iconId)
    val assetPath = "${BUNDLED_FAKE_7_ICON_ASSET_DIR}/icons/${option.assetName}.png"

    return produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, key1 = assetPath) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(assetPath).use { input ->
                    BitmapFactory.decodeStream(input)
                        ?.cropTransparentPadding()
                        ?.asImageBitmap()
                }
            }.getOrNull()
        }
    }.value
}

private fun Bitmap.cropTransparentPadding(alphaThreshold: Int = 8): Bitmap {
    var left = width
    var top = height
    var right = -1
    var bottom = -1

    for (y in 0 until height) {
        for (x in 0 until width) {
            if ((getPixel(x, y) ushr 24) > alphaThreshold) {
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
        }
    }

    if (right < left || bottom < top) return this

    val cropWidth = right - left + 1
    val cropHeight = bottom - top + 1
    if (left == 0 && top == 0 && cropWidth == width && cropHeight == height) return this

    return Bitmap.createBitmap(this, left, top, cropWidth, cropHeight)
}

@Composable
private fun DrawerFolderIconArtwork(
    iconId: String?,
    modifier: Modifier = Modifier,
) {
    val option = drawerFolderIconOption(iconId)
    val bitmap = rememberFake7FolderIconBitmap(iconId)

    if (bitmap != null) {
        Box(
            modifier = modifier.clipToBounds(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
            )
        }
        return
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tabPath = Path().apply {
            moveTo(w * 0.10f, h * 0.20f)
            lineTo(w * 0.34f, h * 0.20f)
            lineTo(w * 0.42f, h * 0.34f)
            lineTo(w * 0.90f, h * 0.34f)
            lineTo(w * 0.90f, h * 0.48f)
            lineTo(w * 0.10f, h * 0.48f)
            close()
        }
        drawPath(
            path = tabPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.78f), option.topColor.copy(alpha = 0.86f)),
            ),
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    option.topColor,
                    option.bottomColor,
                ),
            ),
            topLeft = Offset(w * 0.05f, h * 0.30f),
            size = Size(w * 0.90f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.32f),
            topLeft = Offset(w * 0.08f, h * 0.33f),
            size = Size(w * 0.84f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.32f),
            topLeft = Offset(w * 0.05f, h * 0.64f),
            size = Size(w * 0.90f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
        )

        when (option.glyph) {
            DrawerFolderIconGlyph.HOME -> {
                val roof = Path().apply {
                    moveTo(w * 0.38f, h * 0.59f)
                    lineTo(w * 0.50f, h * 0.47f)
                    lineTo(w * 0.62f, h * 0.59f)
                    close()
                }
                drawPath(roof, Color.Black.copy(alpha = 0.42f))
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.42f),
                    topLeft = Offset(w * 0.40f, h * 0.58f),
                    size = Size(w * 0.20f, h * 0.18f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                )
                drawRoundRect(
                    color = option.topColor.copy(alpha = 0.8f),
                    topLeft = Offset(w * 0.48f, h * 0.66f),
                    size = Size(w * 0.05f, h * 0.10f),
                    cornerRadius = CornerRadius(w * 0.01f, w * 0.01f),
                )
            }
            DrawerFolderIconGlyph.MESSAGE -> {
                drawRoundRect(
                    color = Color(0xFFFFF2A4),
                    topLeft = Offset(w * 0.35f, h * 0.47f),
                    size = Size(w * 0.30f, h * 0.20f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                )
                val tail = Path().apply {
                    moveTo(w * 0.44f, h * 0.66f)
                    lineTo(w * 0.44f, h * 0.77f)
                    lineTo(w * 0.52f, h * 0.66f)
                    close()
                }
                drawPath(tail, Color(0xFFFFF2A4))
                drawLine(Color(0xFF7F6E18), Offset(w * 0.42f, h * 0.54f), Offset(w * 0.58f, h * 0.54f), strokeWidth = w * 0.025f)
                drawLine(Color(0xFF7F6E18), Offset(w * 0.42f, h * 0.60f), Offset(w * 0.56f, h * 0.60f), strokeWidth = w * 0.025f)
            }
            DrawerFolderIconGlyph.SCREEN -> {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.84f),
                    topLeft = Offset(w * 0.34f, h * 0.44f),
                    size = Size(w * 0.32f, h * 0.22f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    style = Stroke(width = w * 0.04f),
                )
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.24f),
                    topLeft = Offset(w * 0.39f, h * 0.69f),
                    size = Size(w * 0.22f, h * 0.04f),
                    cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
                )
            }
            DrawerFolderIconGlyph.GAME -> {
                drawRoundRect(
                    color = Color(0xFFFF37F2),
                    topLeft = Offset(w * 0.30f, h * 0.48f),
                    size = Size(w * 0.40f, h * 0.18f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                )
                drawLine(Color(0xFF5B0B5F), Offset(w * 0.39f, h * 0.51f), Offset(w * 0.39f, h * 0.61f), strokeWidth = w * 0.025f)
                drawLine(Color(0xFF5B0B5F), Offset(w * 0.35f, h * 0.56f), Offset(w * 0.43f, h * 0.56f), strokeWidth = w * 0.025f)
                drawCircle(Color(0xFF5B0B5F), radius = w * 0.025f, center = Offset(w * 0.60f, h * 0.53f))
                drawCircle(Color(0xFF5B0B5F), radius = w * 0.025f, center = Offset(w * 0.65f, h * 0.59f))
            }
        }
    }
}

@Composable
private fun DigitalToolbelt(
    visible: Boolean,
    onSendTap: () -> Unit,
    onMenuTap: () -> Unit,
    onTrackpadTap: () -> Unit,
    onTrackpadHorizontalDrag: (Float) -> Unit,
    onTrackpadHorizontalDragStopped: (Float) -> Unit,
    onTrackpadVerticalDragStart: () -> Unit,
    onTrackpadVerticalDrag: (Float) -> Unit,
    onTrackpadVerticalDragStopped: (Float) -> Unit,
    onEscapeTap: () -> Unit,
    onEndTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val revealProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "digitalToolbeltReveal",
    )
    if (revealProgress <= 0.01f && !visible) return

    Box(
        modifier = modifier.graphicsLayer {
            alpha = revealProgress
            translationY = with(density) { ((1f - revealProgress) * 8.dp.toPx()) }
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(DIGITAL_TOOLBELT_HEIGHT)
                .background(Color(0xFF111214)),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.10f)),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ToolbeltSegmentButton(
                        onClick = onSendTap,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = Color(0xFF66D26F),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    ToolbeltDivider()
                    ToolbeltSegmentButton(
                        onClick = onMenuTap,
                        modifier = Modifier.weight(1f),
                    ) {
                        BlackBerryMenuGlyph(
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    ToolbeltDivider()
                    ToolbeltTouchpadButton(
                        onTap = onTrackpadTap,
                        onHorizontalDrag = onTrackpadHorizontalDrag,
                        onHorizontalDragStopped = onTrackpadHorizontalDragStopped,
                        onVerticalDragStart = onTrackpadVerticalDragStart,
                        onVerticalDrag = onTrackpadVerticalDrag,
                        onVerticalDragStopped = onTrackpadVerticalDragStopped,
                        modifier = Modifier.weight(1.2f),
                    )
                    ToolbeltDivider()
                    ToolbeltSegmentButton(
                        onClick = onEscapeTap,
                        modifier = Modifier.weight(1f),
                    ) {
                        EscapeGlyph(
                            tint = Color.White.copy(alpha = 0.84f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    ToolbeltDivider()
                    ToolbeltSegmentButton(
                        onClick = onEndTap,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = Color(0xFFF16161),
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer { rotationZ = 135f },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbeltDivider() {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(1.dp)
            .background(Color.White.copy(alpha = 0.08f)),
    )
}

@Composable
private fun ToolbeltSegmentButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(DIGITAL_TOOLBELT_ACTION_SIZE),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun BlackBerryMenuGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val dotWidth = size.width * 0.16f
        val dotHeight = size.height * 0.16f
        val corner = CornerRadius(dotWidth * 0.45f, dotHeight * 0.45f)
        val points = listOf(
            Offset(size.width * 0.24f, size.height * 0.42f),
            Offset(size.width * 0.40f, size.height * 0.28f),
            Offset(size.width * 0.56f, size.height * 0.18f),
            Offset(size.width * 0.24f, size.height * 0.60f),
            Offset(size.width * 0.40f, size.height * 0.48f),
            Offset(size.width * 0.56f, size.height * 0.36f),
            Offset(size.width * 0.72f, size.height * 0.28f),
        )
        points.forEach { topLeft ->
            drawRoundRect(
                color = tint,
                topLeft = topLeft,
                size = Size(dotWidth, dotHeight),
                cornerRadius = corner,
            )
        }
    }
}

@Composable
private fun EscapeGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokePx = size.minDimension * 0.14f
        val arrowPath = Path().apply {
            moveTo(size.width * 0.72f, size.height * 0.26f)
            lineTo(size.width * 0.43f, size.height * 0.26f)
            lineTo(size.width * 0.43f, size.height * 0.14f)
            lineTo(size.width * 0.22f, size.height * 0.50f)
            lineTo(size.width * 0.43f, size.height * 0.86f)
            lineTo(size.width * 0.43f, size.height * 0.74f)
            lineTo(size.width * 0.72f, size.height * 0.74f)
        }
        drawPath(
            path = arrowPath,
            color = tint,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun ToolbeltTouchpadButton(
    onTap: () -> Unit,
    onHorizontalDrag: (Float) -> Unit,
    onHorizontalDragStopped: (Float) -> Unit,
    onVerticalDragStart: () -> Unit,
    onVerticalDrag: (Float) -> Unit,
    onVerticalDragStopped: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnHorizontalDrag by rememberUpdatedState(onHorizontalDrag)
    val currentOnHorizontalDragStopped by rememberUpdatedState(onHorizontalDragStopped)
    val currentOnVerticalDragStart by rememberUpdatedState(onVerticalDragStart)
    val currentOnVerticalDrag by rememberUpdatedState(onVerticalDrag)
    val currentOnVerticalDragStopped by rememberUpdatedState(onVerticalDragStopped)
    val padShape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(36.dp)
                .clip(padShape)
                .background(Color(0xFF73767B))
                .border(BorderStroke(1.dp, Color(0xFF404348)), padShape)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val tracker = VelocityTracker()
                        tracker.addPointerInputChange(down)

                        val slop = viewConfiguration.touchSlop
                        val axisRatio = 1.2f
                        var lockedOrientation: Orientation? = null
                        var totalVerticalDrag = 0f

                        while (lockedOrientation == null) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            tracker.addPointerInputChange(change)

                            if (!change.pressed) {
                                currentOnTap()
                                return@awaitEachGesture
                            }

                            val totalX = change.position.x - down.position.x
                            val totalY = change.position.y - down.position.y
                            val absX = totalX.absoluteValue
                            val absY = totalY.absoluteValue
                            val total = absX + absY
                            if (total < slop) continue

                            val horizontalWins = absX >= absY * axisRatio
                            val verticalWins = absY >= absX * axisRatio
                            when {
                                horizontalWins -> {
                                    lockedOrientation = Orientation.Horizontal
                                    change.consume()
                                }
                                verticalWins -> {
                                    lockedOrientation = Orientation.Vertical
                                    totalVerticalDrag = totalY
                                    currentOnVerticalDragStart()
                                    currentOnVerticalDrag(totalVerticalDrag)
                                    change.consume()
                                }
                                total > slop * 3f -> {
                                    if (absX >= absY) {
                                        lockedOrientation = Orientation.Horizontal
                                    } else {
                                        lockedOrientation = Orientation.Vertical
                                        totalVerticalDrag = totalY
                                        currentOnVerticalDragStart()
                                        currentOnVerticalDrag(totalVerticalDrag)
                                    }
                                    change.consume()
                                }
                            }
                        }

                        when (lockedOrientation) {
                            Orientation.Horizontal -> {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    tracker.addPointerInputChange(change)
                                    if (!change.pressed) break
                                    val delta = change.positionChange()
                                    change.consume()
                                    currentOnHorizontalDrag(delta.x)
                                }
                                currentOnHorizontalDragStopped(tracker.calculateVelocity().x)
                            }
                            Orientation.Vertical -> {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    tracker.addPointerInputChange(change)
                                    if (!change.pressed) break
                                    val delta = change.positionChange()
                                    change.consume()
                                    totalVerticalDrag += delta.y
                                    currentOnVerticalDrag(totalVerticalDrag)
                                }
                                currentOnVerticalDragStopped(tracker.calculateVelocity().y)
                            }
                            null -> currentOnTap()
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = size.minDimension * 0.16f
                drawRoundRect(
                    color = Color(0xFF8C9094),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - (inset * 2f), size.height - (inset * 2f)),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 1.2.dp.toPx()),
                )
                drawLine(
                    color = Color.Black.copy(alpha = 0.18f),
                    start = Offset(x = inset, y = size.height * 0.5f),
                    end = Offset(x = size.width - inset, y = size.height * 0.5f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }
    }
}

@Composable
private fun NotificationInlineRow(
    notificationItems: List<Pair<String, Int>>,
    onNotificationTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (notificationItems.isEmpty()) {
        Spacer(modifier = modifier.height(1.dp))
        return
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        notificationItems.forEach { (packageName, count) ->
            NotificationInlineChip(
                packageName = packageName,
                count = count,
                onClick = { onNotificationTap(packageName) },
                modifier = Modifier.padding(horizontal = 3.dp),
            )
        }
    }
}

@Composable
private fun NotificationInlineChip(
    packageName: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmap = remember(packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(packageName).toBitmap(width = 96, height = 96).asImageBitmap()
        }.getOrNull()
    }

    if (bitmap == null) return

    Box(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = packageName,
            modifier = Modifier.size(24.dp),
            contentScale = ContentScale.Fit,
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 4.dp, y = (-4).dp)
                .size(15.dp)
                .clip(CircleShape)
                .background(Color(0xFFDB1E2D)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (count > 9) "9+" else count.toString(),
                color = Color.White,
                fontSize = 8.sp,
                lineHeight = 8.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun BottomBand(
    pagerState: PagerState,
    visiblePanels: List<DrawerPanelSpec>,
    selectedPanelId: String,
    language: AppLanguage,
    drawerProgressProvider: () -> Float,
    canExpandDrawer: Boolean,
    bandBaseHeight: Dp,
    categoryBarHeight: Dp,
    collapsedCategoryBarHeight: Dp,
    contentHeight: Dp,
    previewSlotCount: Int,
    searchQuery: String,
    allDrawerApps: List<LaunchableApp>,
    favouriteDrawerApps: List<LaunchableApp>,
    recentDrawerApps: List<LaunchableApp>,
    workDrawerApps: List<LaunchableApp>,
    allPreviewApps: List<LaunchableApp>,
    favouritePreviewApps: List<LaunchableApp>,
    recentPreviewApps: List<LaunchableApp>,
    workPreviewApps: List<LaunchableApp>,
    customDrawerPanelApps: Map<String, List<LaunchableApp>>,
    customPreviewPanelApps: Map<String, List<LaunchableApp>>,
    hiddenApps: List<LaunchableApp>,
    badgedPackages: Set<String>,
    drawerFolders: List<DrawerFolderUi>,
    drawerAppOrderHints: Map<String, Int>,
    drawerFolderOrderHints: Map<String, Int>,
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    toolbeltSelectedPackageName: String?,
    isDrawerUserDragging: Boolean,
    drawerInMotion: Boolean,
    interactionsBlocked: Boolean,
    panelLabelAlpha: Float,
    drawerIconLabelsVisible: Boolean,
    isDrawerContentScrollable: Boolean,
    isDrawerFullyExpanded: Boolean,
    allDrawerEditMode: Boolean,
    allDrawerEditTargetPackageName: String?,
    showAllDrawerSearch: Boolean,
    pinnedAllDrawerPackages: Set<String>,
    searchFocusRequestId: Int,
    onSearchQueryChange: (String) -> Unit,
    onSearchVisibilityChange: (Boolean) -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    onUnhideApp: (String) -> Unit,
    onLongPressApp: (LaunchableApp) -> Unit,
    onTogglePinnedAllDrawerApp: (String, Boolean) -> Unit,
    onAllDrawerEditModeChange: (Boolean) -> Unit,
    onMoveAllDrawerApp: (String, String) -> Unit,
    onCreateDrawerFolderFromApps: (String, String) -> Unit,
    onAddAppToDrawerFolder: (String, String) -> Unit,
    onRemoveAppFromDrawerFolder: (String, String) -> Unit,
    onRenameDrawerFolder: (String, String, String) -> Unit,
    onDeleteDrawerFolder: (String) -> Unit,
    onMoveDrawerFolder: (String, String) -> Unit,
    onOpenDrawerFolder: () -> Unit,
    onBandDragStarted: () -> Unit,
    onBandDrag: (Float) -> Unit,
    onBandDragStopped: (Float) -> Unit,
    onCategoryTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val bandBaseHeightPx = with(density) { bandBaseHeight.toPx() }
    val expandedCategoryBarHeightPx = with(density) { categoryBarHeight.toPx() }
    val collapsedCategoryBarHeightPx = with(density) { collapsedCategoryBarHeight.toPx() }
    val contentHeightPx = with(density) { contentHeight.toPx() }
    fun currentRevealOffsetPx(): Float {
        val visibleHeightPx = drawerVisibleBandHeightPx(
            progress = drawerProgressProvider(),
            canExpandDrawer = canExpandDrawer,
            expandedCategoryRowPx = expandedCategoryBarHeightPx,
            collapsedCategoryRowPx = collapsedCategoryBarHeightPx,
            contentRangePx = contentHeightPx,
        )
        return (bandBaseHeightPx - visibleHeightPx).coerceAtLeast(0f)
    }
    val bottomBandHandleGestureExclusionModifier = rememberSystemGestureExclusionModifier(
        enabled = !isDrawerUserDragging && !allDrawerEditMode && !interactionsBlocked,
    )
    val showDrawerIconLabels = drawerIconLabelsVisible
    val previewByPanel = remember(
        allPreviewApps,
        favouritePreviewApps,
        recentPreviewApps,
        workPreviewApps,
        customPreviewPanelApps,
    ) {
        buildMap {
            put(FAVORITES_PANEL_ID, favouritePreviewApps)
            put(ALL_PANEL_ID, allPreviewApps)
            put(RECENT_PANEL_ID, recentPreviewApps)
            put(WORK_PANEL_ID, workPreviewApps)
            putAll(customPreviewPanelApps)
        }
    }
    val drawerByPanel = remember(
        allDrawerApps,
        favouriteDrawerApps,
        recentDrawerApps,
        workDrawerApps,
        customDrawerPanelApps,
    ) {
        buildMap {
            put(FAVORITES_PANEL_ID, favouriteDrawerApps)
            put(ALL_PANEL_ID, allDrawerApps)
            put(RECENT_PANEL_ID, recentDrawerApps)
            put(WORK_PANEL_ID, workDrawerApps)
            putAll(customDrawerPanelApps)
        }
    }
    val isDrawerVisible by remember {
        derivedStateOf { drawerProgressProvider() > 0.02f }
    }
    val drawerBodyGestureExclusionModifier = rememberSystemGestureExclusionModifier(
        enabled = isDrawerVisible &&
            !isDrawerUserDragging &&
            !allDrawerEditMode &&
            !interactionsBlocked,
    )
    val movingDrawerSemanticsModifier = if (drawerInMotion) {
        Modifier.clearAndSetSemantics { }
    } else {
        Modifier
    }
    val partialDrawerSwipeThresholdPx = with(androidx.compose.ui.platform.LocalDensity.current) { 22.dp.toPx() }
    val drawerPagerFlingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = tween(durationMillis = 95, easing = FastOutSlowInEasing),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(bandBaseHeight)
            .clipToBounds(),
    ) {
        Column(
            modifier = Modifier
                .matchParentSize()
                .offset { IntOffset(x = 0, y = currentRevealOffsetPx().roundToInt()) }
                .then(drawerBodyGestureExclusionModifier)
                .then(movingDrawerSemanticsModifier)
                .background(BOTTOM_BAND_BRUSH),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CLASSIC_SEPARATOR_COLOR),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(categoryBarHeight)
                    .then(bottomBandHandleGestureExclusionModifier)
                    .background(BOTTOM_CHROME_BRUSH),
            ) {
                CategoryBar(
                    pagerState = pagerState,
                    visiblePanels = visiblePanels,
                    selectedPanelId = selectedPanelId,
                    panelLabelAlpha = panelLabelAlpha,
                    onCategoryTap = onCategoryTap,
                    onVerticalDragStart = onBandDragStarted,
                    onVerticalDrag = onBandDrag,
                    onVerticalDragStopped = onBandDragStopped,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(contentHeight)
                    .clipToBounds()
                    .then(
                        if (isDrawerVisible && !isDrawerContentScrollable) {
                            Modifier.pointerInput(partialDrawerSwipeThresholdPx) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(
                                        requireUnconsumed = false,
                                        pass = PointerEventPass.Initial,
                                    )
                                    val downPos = down.position
                                    val tracker = VelocityTracker()
                                    tracker.addPointerInputChange(down)
                                    val slop = viewConfiguration.touchSlop
                                    var totalVerticalDrag = 0f
                                    var verticalLocked = false

                                    while (!verticalLocked) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) break
                                        tracker.addPointerInputChange(change)

                                        val absX = (change.position.x - downPos.x).absoluteValue
                                        val absY = (change.position.y - downPos.y).absoluteValue
                                        val total = absX + absY
                                        if (total < slop) continue

                                        if (absX >= absY * 1.15f) {
                                            return@awaitEachGesture
                                        }
                                        if (absY >= absX * 1.45f || (total > slop * 4f && absY > absX * 1.15f)) {
                                            verticalLocked = true
                                            totalVerticalDrag = change.position.y - downPos.y
                                            onBandDragStarted()
                                            onBandDrag(totalVerticalDrag)
                                            change.consume()
                                        }
                                    }

                                    if (!verticalLocked) return@awaitEachGesture

                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        tracker.addPointerInputChange(change)
                                        if (!change.pressed) break
                                        val deltaY = change.positionChange().y
                                        totalVerticalDrag += deltaY
                                        onBandDrag(totalVerticalDrag)
                                        change.consume()
                                    }

                                    onBandDragStopped(tracker.calculateVelocity().y)
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
            ) {
                if (isDrawerVisible) {
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = !allDrawerEditMode,
                        flingBehavior = drawerPagerFlingBehavior,
                        key = {
                            val n = visiblePanels.size.coerceAtLeast(1)
                            visiblePanels.getOrNull(((it % n) + n) % n)?.id ?: "panel-$it"
                        },
                        beyondBoundsPageCount = 1,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val panelCount = visiblePanels.size.coerceAtLeast(1)
                        val pagePanel = visiblePanels.getOrNull(((page % panelCount) + panelCount) % panelCount)
                            ?: return@HorizontalPager
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            // Keep the pager page matched to the live drawer viewport so
                            // row exposure and native horizontal swipes stay aligned with
                            // what is actually visible while dragging and settling.
                            DrawerPageContent(
                                panel = pagePanel,
                                searchQuery = searchQuery,
                                drawerApps = drawerByPanel[pagePanel.id].orEmpty(),
                                hiddenApps = hiddenApps,
                                badgedPackages = badgedPackages,
                                drawerFolders = drawerFolders,
                                drawerAppOrderHints = drawerAppOrderHints,
                                drawerFolderOrderHints = drawerFolderOrderHints,
                                customIconMap = customIconMap,
                                useIconFrames = useIconFrames,
                                gridColumnCount = previewSlotCount,
                                highlightedPackageName = toolbeltSelectedPackageName,
                                showIconLabels = showDrawerIconLabels,
                                allDrawerEditMode = allDrawerEditMode,
                                allDrawerEditTargetPackageName = allDrawerEditTargetPackageName,
                                showAllDrawerSearch = showAllDrawerSearch,
                                pinnedAllDrawerPackages = pinnedAllDrawerPackages,
                                isDrawerContentScrollable = isDrawerContentScrollable,
                                isDrawerFullyExpanded = isDrawerFullyExpanded,
                                searchFocusRequestId = searchFocusRequestId,
                                onSearchQueryChange = onSearchQueryChange,
                                onSearchVisibilityChange = onSearchVisibilityChange,
                                onTogglePinnedAllDrawerApp = onTogglePinnedAllDrawerApp,
                                onAllDrawerEditModeChange = onAllDrawerEditModeChange,
                                onMoveAllDrawerApp = onMoveAllDrawerApp,
                                onCreateDrawerFolderFromApps = onCreateDrawerFolderFromApps,
                                onAddAppToDrawerFolder = onAddAppToDrawerFolder,
                                onRemoveAppFromDrawerFolder = onRemoveAppFromDrawerFolder,
                                onRenameDrawerFolder = onRenameDrawerFolder,
                                onDeleteDrawerFolder = onDeleteDrawerFolder,
                                onMoveDrawerFolder = onMoveDrawerFolder,
                                onOpenDrawerFolder = onOpenDrawerFolder,
                                onLaunchApp = onLaunchApp,
                                onUnhideApp = onUnhideApp,
                                onLongPressApp = onLongPressApp,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                } else {
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = !allDrawerEditMode,
                        flingBehavior = drawerPagerFlingBehavior,
                        key = { val n = visiblePanels.size.coerceAtLeast(1); visiblePanels.getOrNull(((it % n) + n) % n)?.id ?: "panel-$it" },
                        beyondBoundsPageCount = 1,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val _n = visiblePanels.size.coerceAtLeast(1)
                        val pagePanel = visiblePanels.getOrNull(((page % _n) + _n) % _n) ?: return@HorizontalPager
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            PreviewRow(
                                panel = pagePanel,
                                apps = previewByPanel[pagePanel.id].orEmpty(),
                                previewSlotCount = previewSlotCount,
                                language = language,
                                badgedPackages = badgedPackages,
                                customIconMap = customIconMap,
                                useIconFrames = useIconFrames,
                                selectedPackageName = toolbeltSelectedPackageName,
                                onLaunchApp = onLaunchApp,
                                onLongPressApp = onLongPressApp,
                            )
                        }
                    }
                }
            }
        }

        if (interactionsBlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(bandBaseHeight)
                    .offset { IntOffset(x = 0, y = currentRevealOffsetPx().roundToInt()) }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            do {
                                val event = awaitPointerEvent()
                                event.changes.forEach { change ->
                                    if (change.pressed) {
                                        change.consume()
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    },
            )
        }
    }
}

@Composable
private fun HiddenDrawerSwipeHint(
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val hintTransition = rememberInfiniteTransition(label = "hiddenDrawerSwipeHint")
    val hintAlpha by hintTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.58f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hiddenDrawerSwipeHintAlpha",
    )

    Column(
        modifier = modifier.graphicsLayer { alpha = hintAlpha },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.82f),
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = hiddenDrawerSwipeHintLabel(language),
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun DrawerPageContent(
    panel: DrawerPanelSpec,
    searchQuery: String,
    drawerApps: List<LaunchableApp>,
    hiddenApps: List<LaunchableApp>,
    badgedPackages: Set<String>,
    drawerFolders: List<DrawerFolderUi>,
    drawerAppOrderHints: Map<String, Int>,
    drawerFolderOrderHints: Map<String, Int>,
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    gridColumnCount: Int,
    highlightedPackageName: String?,
    showIconLabels: Boolean,
    allDrawerEditMode: Boolean,
    allDrawerEditTargetPackageName: String?,
    showAllDrawerSearch: Boolean,
    pinnedAllDrawerPackages: Set<String>,
    isDrawerContentScrollable: Boolean,
    isDrawerFullyExpanded: Boolean,
    searchFocusRequestId: Int,
    onSearchQueryChange: (String) -> Unit,
    onSearchVisibilityChange: (Boolean) -> Unit,
    onTogglePinnedAllDrawerApp: (String, Boolean) -> Unit,
    onAllDrawerEditModeChange: (Boolean) -> Unit,
    onMoveAllDrawerApp: (String, String) -> Unit,
    onCreateDrawerFolderFromApps: (String, String) -> Unit,
    onAddAppToDrawerFolder: (String, String) -> Unit,
    onRemoveAppFromDrawerFolder: (String, String) -> Unit,
    onRenameDrawerFolder: (String, String, String) -> Unit,
    onDeleteDrawerFolder: (String) -> Unit,
    onMoveDrawerFolder: (String, String) -> Unit,
    onOpenDrawerFolder: () -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    onUnhideApp: (String) -> Unit,
    onLongPressApp: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (panel.builtInCategory == TrayCategory.ALL) {
        AllAppsContent(
            query = searchQuery,
            apps = drawerApps,
            hiddenApps = hiddenApps,
            badgedPackages = badgedPackages,
            drawerFolders = drawerFolders,
            drawerAppOrderHints = drawerAppOrderHints,
            drawerFolderOrderHints = drawerFolderOrderHints,
            customIconMap = customIconMap,
            useIconFrames = useIconFrames,
            gridColumnCount = gridColumnCount,
            highlightedPackageName = highlightedPackageName,
            showIconLabels = showIconLabels,
            isEditMode = allDrawerEditMode,
            requestedSelectedPackageName = allDrawerEditTargetPackageName,
            showSearchBar = showAllDrawerSearch,
            pinnedPackages = pinnedAllDrawerPackages,
            isScrollEnabled = isDrawerContentScrollable,
            isDrawerFullyExpanded = isDrawerFullyExpanded,
            searchFocusRequestId = searchFocusRequestId,
            onQueryChange = onSearchQueryChange,
            onSearchVisibilityChange = onSearchVisibilityChange,
            onTogglePinnedApp = onTogglePinnedAllDrawerApp,
            onEditModeChange = onAllDrawerEditModeChange,
            onMoveApp = onMoveAllDrawerApp,
            onCreateDrawerFolderFromApps = onCreateDrawerFolderFromApps,
            onAddAppToDrawerFolder = onAddAppToDrawerFolder,
            onRemoveAppFromDrawerFolder = onRemoveAppFromDrawerFolder,
            onRenameDrawerFolder = onRenameDrawerFolder,
            onDeleteDrawerFolder = onDeleteDrawerFolder,
            onMoveDrawerFolder = onMoveDrawerFolder,
            onOpenDrawerFolder = onOpenDrawerFolder,
            onLaunchApp = onLaunchApp,
            onUnhideApp = onUnhideApp,
            onLongPressApp = onLongPressApp,
            modifier = modifier,
        )
    } else {
        ExpandedCategoryDrawerContent(
            apps = drawerApps,
            badgedPackages = badgedPackages,
            customIconMap = customIconMap,
            useIconFrames = useIconFrames,
            gridColumnCount = gridColumnCount,
            highlightedPackageName = highlightedPackageName,
            showIconLabels = showIconLabels,
            isScrollEnabled = isDrawerContentScrollable,
            onLaunchApp = onLaunchApp,
            onLongPressApp = onLongPressApp,
            modifier = modifier,
        )
    }
}

@Composable
private fun PreviewRow(
    panel: DrawerPanelSpec,
    apps: List<LaunchableApp>,
    previewSlotCount: Int,
    language: AppLanguage,
    badgedPackages: Set<String>,
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    selectedPackageName: String?,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLongPressApp: (LaunchableApp) -> Unit,
) {
    val previewRowHeight = if (useIconFrames) FRAMED_PREVIEW_ROW_HEIGHT else PREVIEW_ROW_HEIGHT

    if (apps.isEmpty() && panel.builtInCategory != TrayCategory.ALL) {
        val message = drawerPanelEmptyMessage(panel, language)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(previewRowHeight)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = message,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    val slots = remember(apps, previewSlotCount) { List(previewSlotCount) { index -> apps.getOrNull(index) } }
    val iconSize = when {
        previewSlotCount >= 8 -> 24.dp
        previewSlotCount == 7 -> 30.dp
        previewSlotCount == 6 -> 36.dp
        previewSlotCount == 5 -> 44.dp
        previewSlotCount == 4 -> 54.dp
        else -> 60.dp
    }
    val tileWidth = when {
        previewSlotCount >= 8 -> 28.dp
        previewSlotCount == 7 -> 34.dp
        previewSlotCount == 6 -> 46.dp
        previewSlotCount == 5 -> 56.dp
        previewSlotCount == 4 -> 66.dp
        else -> 78.dp
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(previewRowHeight)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        slots.forEach { app ->
            if (app == null) {
                EmptyPreviewSlot(
                    tileWidth = tileWidth,
                    iconSize = iconSize,
                )
            } else {
                PreviewAppTile(
                    app = app,
                    tileWidth = tileWidth,
                    iconSize = iconSize,
                    showNotificationBadge = badgedPackages.contains(app.packageName),
                    isSelected = selectedPackageName == app.packageName,
                    customIconUri = if (app.isWorkProfile) null else customIconMap[app.packageName],
                    useIconFrame = useIconFrames,
                    onClick = { onLaunchApp(app) },
                    onLongPress = { onLongPressApp(app) },
                )
            }
        }
    }
}

@Composable
private fun EmptyPreviewSlot(
    tileWidth: Dp,
    iconSize: Dp,
) {
    Column(
        modifier = Modifier
            .padding(6.dp)
            .width(tileWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(iconSize + 2.dp))
    }
}

@Composable
private fun PreviewAppTile(
    app: LaunchableApp,
    tileWidth: Dp,
    iconSize: Dp,
    showNotificationBadge: Boolean,
    isSelected: Boolean,
    customIconUri: String?,
    useIconFrame: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val bitmap = rememberAppIconBitmap(app = app, customIconUri = customIconUri)

    if (useIconFrame) {
        Column(
            modifier = Modifier
                .padding(4.dp)
                .width(tileWidth + 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(classicTileHousingBrush(isSelected))
                .border(1.dp, if (isSelected) CLASSIC_ACCENT.copy(alpha = 0.36f) else CLASSIC_TILE_OUTLINE, RoundedCornerShape(12.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongPress,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(iconSize + 26.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = app.label,
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .size(iconSize),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .size(iconSize)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color.White.copy(alpha = 0.16f)),
                    )
                }
                if (showNotificationBadge) {
                    BlackberryNotificationBadge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = 4.dp),
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .padding(4.dp)
                .width(tileWidth + 14.dp)
                .background(
                    brush = if (isSelected) {
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF1A3567).copy(alpha = 0.42f),
                                Color(0xFF0C1628).copy(alpha = 0.28f),
                            ),
                        )
                    } else {
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                    },
                    shape = RoundedCornerShape(12.dp),
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongPress,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(iconSize + 10.dp)
                    .height(iconSize + 8.dp),
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = app.label,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(iconSize),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(iconSize)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                    )
                }
                if (showNotificationBadge) {
                    BlackberryNotificationBadge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 0.dp, y = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BlackberryNotificationBadge(
    modifier: Modifier = Modifier,
    diameter: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .size(diameter)
            .clip(CircleShape)
            .background(Color(0xFFDB1E2D)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier.size(diameter * 0.55f),
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val spokeRadius = size.minDimension * 0.44f
            val strokeWidth = size.minDimension * 0.18f
            repeat(5) { spokeIndex ->
                val angleDegrees = -90.0 + (spokeIndex * 72.0)
                val angle = Math.toRadians(angleDegrees)
                val dx = kotlin.math.cos(angle).toFloat()
                val dy = kotlin.math.sin(angle).toFloat()
                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(
                        center.x + (dx * spokeRadius),
                        center.y + (dy * spokeRadius),
                    ),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun ClassicTileFooterLabel(
    text: String,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
) {
    var isWrapped by remember(text) { mutableStateOf(false) }
    Text(
        text = text,
        color = color,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        fontSize = fontSize,
        lineHeight = if (isWrapped) lineHeight * 0.94f else lineHeight,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        onTextLayout = { layoutResult ->
            isWrapped = layoutResult.lineCount > 1
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 6.dp,
                top = if (isWrapped) 2.dp else 4.dp,
                end = 6.dp,
                bottom = if (isWrapped) 1.dp else 2.dp,
            ),
    )
}

@Composable
private fun rememberSystemGestureExclusionModifier(enabled: Boolean): Modifier {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return Modifier

    val view = LocalView.current
    val token = remember(view) { SystemGestureExclusionStore.nextToken() }
    var lastAppliedRect by remember(view, enabled) { mutableStateOf<Rect?>(null) }
    DisposableEffect(view, token) {
        onDispose {
            SystemGestureExclusionStore.update(view, token, null)
            lastAppliedRect = null
        }
    }

    return Modifier.onGloballyPositioned { coordinates ->
        val topLeft = coordinates.positionInRoot()
        val rect = Rect(
            topLeft.x.roundToInt(),
            topLeft.y.roundToInt(),
            topLeft.x.roundToInt() + coordinates.size.width,
            topLeft.y.roundToInt() + coordinates.size.height,
        )
        if (lastAppliedRect != rect) {
            SystemGestureExclusionStore.update(view, token, rect)
            lastAppliedRect = rect
        }
    }
}

private fun drawerVisibleBandHeightPx(
    progress: Float,
    canExpandDrawer: Boolean,
    expandedCategoryRowPx: Float,
    collapsedCategoryRowPx: Float,
    contentRangePx: Float,
): Float {
    val shownProgress = if (canExpandDrawer) {
        progress
    } else {
        progress * 0.2f
    }.coerceIn(0f, 1f)
    val categoryHeightPx = if (shownProgress > 0.06f) {
        expandedCategoryRowPx
    } else {
        collapsedCategoryRowPx
    }
    return categoryHeightPx + (contentRangePx * shownProgress)
}

@Composable
private fun CategoryBar(
    pagerState: PagerState,
    visiblePanels: List<DrawerPanelSpec>,
    selectedPanelId: String,
    panelLabelAlpha: Float,
    onCategoryTap: (String) -> Unit,
    onVerticalDragStart: () -> Unit,
    onVerticalDrag: (Float) -> Unit,
    onVerticalDragStopped: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val panels = visiblePanels
    val labelSpacingPx = with(androidx.compose.ui.platform.LocalDensity.current) { 156.dp.toPx() }
    val catN = panels.size.coerceAtLeast(1)
    // Map virtual pager position to real [0, catN) range for the infinite-scroll carousel
    val rawVirtual = pagerState.currentPage.toFloat() + pagerState.currentPageOffsetFraction
    val pageProgress = ((rawVirtual % catN) + catN) % catN
    val currentOnVerticalDragStart by rememberUpdatedState(onVerticalDragStart)
    val currentOnVerticalDrag by rememberUpdatedState(onVerticalDrag)
    val currentOnVerticalDragStopped by rememberUpdatedState(onVerticalDragStopped)
    val horizontalDragState = rememberDraggableState { delta ->
        runCatching { pagerState.dispatchRawDelta(-delta) }
    }

    fun settleHorizontalCategorySwipe(velocity: Float) {
        if (panels.isEmpty()) return
        val projectedPage = pagerState.currentPage + pagerState.currentPageOffsetFraction - (velocity / 2400f)
        val targetPage = projectedPage.roundToInt()
            .coerceIn(0, (pagerState.pageCount - 1).coerceAtLeast(0))
        scope.launch {
            runCatching {
                pagerState.animateScrollToPage(
                    page = targetPage,
                    animationSpec = tween(durationMillis = 95, easing = FastOutSlowInEasing),
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(CATEGORY_BAR_HEIGHT)
            .clipToBounds()
            .pointerInput(panels.size) {
                awaitEachGesture {
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Initial,
                    )
                    val downPos = down.position
                    val tracker = VelocityTracker()
                    tracker.addPointerInputChange(down)

                    val slop = viewConfiguration.touchSlop
                    val axisRatio = 1.2f
                    var verticalLocked = false
                    var lockPositionY = downPos.y

                    while (!verticalLocked) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        tracker.addPointerInputChange(change)

                        val absX = (change.position.x - downPos.x).absoluteValue
                        val absY = (change.position.y - downPos.y).absoluteValue
                        val total = absX + absY
                        if (total < slop) continue

                        val horizontalWins = absX >= absY * axisRatio
                        val verticalWins = absY >= absX * axisRatio
                        when {
                            horizontalWins -> return@awaitEachGesture
                            verticalWins -> {
                                verticalLocked = true
                                lockPositionY = change.position.y
                                change.consume()
                            }
                            total > slop * 3f -> {
                                if (absX >= absY) {
                                    return@awaitEachGesture
                                }
                                verticalLocked = true
                                lockPositionY = change.position.y
                                change.consume()
                            }
                        }
                    }

                    if (!verticalLocked) return@awaitEachGesture

                    var totalVerticalDrag = lockPositionY - downPos.y
                    currentOnVerticalDragStart()
                    currentOnVerticalDrag(totalVerticalDrag)

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        tracker.addPointerInputChange(change)
                        if (!change.pressed) break
                        val delta = change.positionChange()
                        change.consume()
                        totalVerticalDrag += delta.y
                        currentOnVerticalDrag(totalVerticalDrag)
                    }

                    currentOnVerticalDragStopped(tracker.calculateVelocity().y)
                }
            }
            .draggable(
                state = horizontalDragState,
                orientation = Orientation.Horizontal,
                onDragStopped = { velocity -> settleHorizontalCategorySwipe(velocity) },
            )
            .padding(horizontal = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.08f)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.Black.copy(alpha = 0.22f)),
            )
        }

        // Render each category at its real position and at ±catN offset for wrap-around illusion
        if (panelLabelAlpha > 0.01f) {
            for (wrapOffset in intArrayOf(-catN, 0, catN)) {
                panels.forEachIndexed { index, panel ->
                    val distanceFromCenter = (index + wrapOffset) - pageProgress
                    val visibleDistance = distanceFromCenter.absoluteValue
                    if (visibleDistance > 2.6f) return@forEachIndexed

                    val isSelectedPanel = selectedPanelId == panel.id
                    val alpha = ((1f - (visibleDistance * 0.32f)).coerceIn(0.22f, 1f) * panelLabelAlpha)
                        .coerceIn(0f, 1f)
                    val scale = (1f - (visibleDistance * 0.12f)).coerceIn(0.82f, 1f)
                    Text(
                        text = panel.label,
                        color = if (isSelectedPanel) {
                            Color.White.copy(alpha = alpha)
                        } else {
                            CLASSIC_SECONDARY_TEXT.copy(alpha = alpha * 0.9f)
                        },
                        fontSize = 16.sp,
                        fontWeight = if (visibleDistance < 0.55f || isSelectedPanel) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .widthIn(max = 108.dp)
                            .graphicsLayer {
                                translationX = distanceFromCenter * labelSpacingPx
                                scaleX = scale
                                scaleY = scale
                            }
                            .clickable(onClick = { onCategoryTap(panel.id) }),
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun AllAppsContent(
    query: String,
    apps: List<LaunchableApp>,
    hiddenApps: List<LaunchableApp>,
    badgedPackages: Set<String>,
    drawerFolders: List<DrawerFolderUi>,
    drawerAppOrderHints: Map<String, Int>,
    drawerFolderOrderHints: Map<String, Int>,
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    gridColumnCount: Int,
    highlightedPackageName: String?,
    showIconLabels: Boolean,
    isEditMode: Boolean,
    requestedSelectedPackageName: String?,
    showSearchBar: Boolean,
    pinnedPackages: Set<String>,
    isScrollEnabled: Boolean,
    isDrawerFullyExpanded: Boolean,
    searchFocusRequestId: Int,
    onQueryChange: (String) -> Unit,
    onSearchVisibilityChange: (Boolean) -> Unit,
    onTogglePinnedApp: (String, Boolean) -> Unit,
    onEditModeChange: (Boolean) -> Unit,
    onMoveApp: (String, String) -> Unit,
    onCreateDrawerFolderFromApps: (String, String) -> Unit,
    onAddAppToDrawerFolder: (String, String) -> Unit,
    onRemoveAppFromDrawerFolder: (String, String) -> Unit,
    onRenameDrawerFolder: (String, String, String) -> Unit,
    onDeleteDrawerFolder: (String) -> Unit,
    onMoveDrawerFolder: (String, String) -> Unit,
    onOpenDrawerFolder: () -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    onUnhideApp: (String) -> Unit,
    onLongPressApp: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showHiddenAppsDialog by rememberSaveable { mutableStateOf(false) }
    var openedFolderName by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingOpenedFolderName by rememberSaveable { mutableStateOf<String?>(null) }
    var folderMenuName by rememberSaveable { mutableStateOf<String?>(null) }
    var folderPendingDeleteName by rememberSaveable { mutableStateOf<String?>(null) }
    var folderPendingRearrangeName by rememberSaveable { mutableStateOf<String?>(null) }
    var renamingFolderName by rememberSaveable { mutableStateOf<String?>(null) }
    var renamingFolderDraft by rememberSaveable { mutableStateOf("") }
    var renamingFolderIconId by rememberSaveable { mutableStateOf(DEFAULT_DRAWER_FOLDER_ICON_ID) }
    var selectedPackageName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFolderAppPackageName by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val searchFieldFocusRequester = remember { FocusRequester() }
    var searchFieldAttached by remember(showSearchBar) { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var searchFieldValue by remember {
        mutableStateOf(TextFieldValue(query, selection = TextRange(query.length)))
    }
    val openedFolder = remember(openedFolderName, drawerFolders) {
        val targetName = openedFolderName ?: return@remember null
        drawerFolders.firstOrNull { it.name == targetName }
    }
    val folderedPackages = remember(drawerFolders) {
        drawerFolders
            .flatMap { folder -> folder.apps.map { it.packageName } }
            .toSet()
    }
    val normalizedQuery = remember(query) {
        query.trim().lowercase(Locale.getDefault())
    }
    val visibleApps = remember(apps, folderedPackages, normalizedQuery) {
        if (normalizedQuery.isBlank()) {
            apps.filterNot { folderedPackages.contains(it.packageName) }
        } else {
            apps
        }
    }
    val visibleFolders = remember(drawerFolders, normalizedQuery) {
        if (normalizedQuery.isBlank()) {
            drawerFolders
        } else {
            drawerFolders.filter { folder ->
                folder.name.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
        }
    }
    val filteredVisibleApps = remember(visibleApps, normalizedQuery) {
        if (normalizedQuery.isBlank()) {
            visibleApps
        } else {
            visibleApps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
        }
    }
    val filteredOpenedFolderApps = remember(openedFolder, normalizedQuery) {
        val folderApps = openedFolder?.apps.orEmpty()
        if (normalizedQuery.isBlank()) {
            folderApps
        } else {
            folderApps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
        }
    }
    val selectedApp = remember(selectedPackageName, visibleApps) {
        visibleApps.firstOrNull { it.packageName == selectedPackageName }
    }
    val selectedFolderApp = remember(selectedFolderAppPackageName, openedFolder) {
        val targetPackage = selectedFolderAppPackageName ?: return@remember null
        openedFolder?.apps?.firstOrNull { it.packageName == targetPackage }
    }

    fun requestOpenFolder(folderName: String) {
        selectedFolderAppPackageName = null
        onQueryChange("")
        if (isDrawerFullyExpanded) {
            pendingOpenedFolderName = null
            openedFolderName = folderName
        } else {
            openedFolderName = null
            pendingOpenedFolderName = folderName
            onOpenDrawerFolder()
        }
    }

    LaunchedEffect(searchFocusRequestId, showSearchBar, searchFieldAttached) {
        if (searchFocusRequestId <= 0 || !showSearchBar || !searchFieldAttached) return@LaunchedEffect
        withFrameNanos { }
        runCatching { searchFieldFocusRequester.requestFocus() }
        keyboardController?.show()
    }

    LaunchedEffect(query) {
        if (query != searchFieldValue.text) {
            searchFieldValue = TextFieldValue(query, selection = TextRange(query.length))
        }
    }

    DisposableEffect(showSearchBar) {
        onDispose {
            searchFieldAttached = false
            if (showSearchBar) {
                keyboardController?.hide()
                focusManager.clearFocus(force = true)
            }
        }
    }

    LaunchedEffect(isEditMode, visibleApps) {
        if (!isEditMode) {
            selectedPackageName = null
            selectedFolderAppPackageName = null
            folderMenuName = null
            folderPendingDeleteName = null
            folderPendingRearrangeName = null
        } else if (selectedPackageName != null && visibleApps.none { it.packageName == selectedPackageName }) {
            selectedPackageName = null
        }
    }

    LaunchedEffect(isEditMode, requestedSelectedPackageName, visibleApps) {
        if (!isEditMode || requestedSelectedPackageName == null) return@LaunchedEffect
        selectedPackageName = requestedSelectedPackageName.takeIf { requestedPackage ->
            visibleApps.any { it.packageName == requestedPackage }
        }
    }

    LaunchedEffect(isDrawerFullyExpanded, pendingOpenedFolderName) {
        if (isDrawerFullyExpanded) {
            pendingOpenedFolderName?.let { folderName ->
                openedFolderName = folderName
                pendingOpenedFolderName = null
            }
        } else {
            openedFolderName = null
            selectedFolderAppPackageName = null
            val pendingName = pendingOpenedFolderName
            if (pendingName != null) {
                delay(500)
                if (!isDrawerFullyExpanded && pendingOpenedFolderName == pendingName) {
                    pendingOpenedFolderName = null
                }
            }
        }
    }

    val trailingTiles = remember(
        hiddenApps,
        isEditMode,
        useIconFrames,
        showIconLabels,
        normalizedQuery,
        gridColumnCount,
    ) {
        buildList<@Composable () -> Unit> {
            if (hiddenApps.isNotEmpty() && !isEditMode && normalizedQuery.isBlank()) {
                add {
                    HiddenAppsTile(
                        hiddenCount = hiddenApps.size,
                        useIconFrame = useIconFrames,
                        gridColumnCount = gridColumnCount,
                        showLabel = showIconLabels,
                        onClick = { showHiddenAppsDialog = true },
                    )
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        if (showSearchBar || isEditMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showSearchBar) {
                    OutlinedTextField(
                        value = searchFieldValue,
                        onValueChange = { value ->
                            searchFieldValue = value
                            if (value.text != query) {
                                onQueryChange(value.text)
                            }
                        },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = CLASSIC_MUTED_TEXT)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (query.isNotBlank()) {
                                        onQueryChange("")
                                    } else {
                                        onSearchVisibilityChange(false)
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (query.isNotBlank()) "Clear search" else "Hide search",
                                    tint = CLASSIC_MUTED_TEXT,
                                )
                            }
                        },
                        placeholder = {
                            Text("Search apps and contacts", color = CLASSIC_SECONDARY_TEXT)
                        },
                        textStyle = TextStyle(color = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF0A111C).copy(alpha = 0.96f),
                            unfocusedContainerColor = Color(0xFF0A111C).copy(alpha = 0.88f),
                            disabledContainerColor = Color(0xFF0A111C).copy(alpha = 0.74f),
                            focusedBorderColor = CLASSIC_ACCENT.copy(alpha = 0.45f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                            disabledBorderColor = Color.White.copy(alpha = 0.08f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            disabledTextColor = Color.White.copy(alpha = 0.62f),
                            focusedPlaceholderColor = CLASSIC_SECONDARY_TEXT,
                            unfocusedPlaceholderColor = CLASSIC_SECONDARY_TEXT,
                            focusedLeadingIconColor = CLASSIC_MUTED_TEXT,
                            unfocusedLeadingIconColor = CLASSIC_MUTED_TEXT,
                            focusedTrailingIconColor = CLASSIC_MUTED_TEXT,
                            unfocusedTrailingIconColor = CLASSIC_MUTED_TEXT,
                            cursorColor = CLASSIC_ACCENT,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(searchFieldFocusRequester)
                            .onGloballyPositioned { searchFieldAttached = true },
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (isEditMode) {
                    selectedApp?.let { app ->
                        val isPinned = pinnedPackages.contains(app.packageName)
                        IconAction(
                            icon = if (isPinned) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                            contentDescription = if (isPinned) "Remove app from pinned section" else "Pin app to the top section",
                            label = if (isPinned) "Unpin" else "Pin to Top",
                            onClick = { onTogglePinnedApp(app.packageName, !isPinned) },
                        )
                    }
                    IconAction(
                        icon = Icons.Default.Close,
                        contentDescription = "Finish rearranging apps",
                        label = "Done Rearranging",
                        onClick = {
                            selectedPackageName = null
                            onEditModeChange(false)
                        },
                    )
                }
            }
        }

        if (isEditMode) {
            Text(
                text = if (folderPendingRearrangeName.isNullOrBlank()) {
                    "Scroll normally in rearranging mode. Press and hold an app to drag. Drop on an app to make a folder, or on a folder tile to add apps. Hold a folder for folder actions."
                } else {
                    "Drag ${folderPendingRearrangeName.orEmpty()} to move it. Open a folder and hold an app to move it back out."
                },
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 0.dp),
            )
        }

        if (openedFolder != null && normalizedQuery.isBlank()) {
            DrawerFolderInlineHeader(
                folder = openedFolder,
                onEdit = {
                    renamingFolderName = openedFolder.name
                    renamingFolderDraft = openedFolder.name
                    renamingFolderIconId = drawerFolderIconOption(openedFolder.iconId).id
                },
                onClose = {
                    openedFolderName = null
                    selectedFolderAppPackageName = null
                },
            )
            if (normalizedQuery.isNotBlank() && filteredOpenedFolderApps.isEmpty()) {
                DrawerNoSearchResults(
                    query = query,
                    onSearchDuckDuckGo = { searchText -> openDuckDuckGoSearch(context, searchText) },
                    modifier = Modifier.weight(1f),
                )
            } else {
                AppDrawerGrid(
                    apps = filteredOpenedFolderApps,
                    badgedPackages = badgedPackages,
                    customIconMap = customIconMap,
                    useIconFrames = useIconFrames,
                    gridColumnCount = gridColumnCount,
                    showLabels = true,
                    isScrollEnabled = isScrollEnabled,
                    selectedPackageName = highlightedPackageName,
                    onLaunchApp = { app ->
                        if (!isEditMode) {
                            onLaunchApp(app)
                        }
                    },
                    onLongPressApp = { app ->
                        selectedFolderAppPackageName = app.packageName
                    },
                    contentPadding = PaddingValues(start = 8.dp, top = 4.dp, end = 8.dp, bottom = 24.dp),
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            if (normalizedQuery.isNotBlank() && filteredVisibleApps.isEmpty() && visibleFolders.isEmpty()) {
                DrawerNoSearchResults(
                    query = query,
                    onSearchDuckDuckGo = { searchText -> openDuckDuckGoSearch(context, searchText) },
                    modifier = Modifier.weight(1f),
                )
            } else {
                AppDrawerGrid(
                    apps = filteredVisibleApps,
                    badgedPackages = badgedPackages,
                    drawerFolders = visibleFolders,
                    drawerAppOrderHints = drawerAppOrderHints,
                    drawerFolderOrderHints = drawerFolderOrderHints,
                    customIconMap = customIconMap,
                    useIconFrames = useIconFrames,
                    gridColumnCount = gridColumnCount,
                    showLabels = showIconLabels,
                    isEditMode = isEditMode,
                    isScrollEnabled = isScrollEnabled,
                    showReorderBadge = isEditMode,
                    selectedPackageName = if (isEditMode) {
                        selectedPackageName ?: highlightedPackageName
                    } else {
                        highlightedPackageName
                    },
                    onMoveApp = onMoveApp,
                    onCreateFolderFromApps = onCreateDrawerFolderFromApps,
                    onAddAppToFolder = onAddAppToDrawerFolder,
                    armedFolderName = folderPendingRearrangeName,
                    onFolderLongPress = { folder ->
                        if (isEditMode) {
                            folderPendingRearrangeName = null
                            folderMenuName = folder.name
                        }
                    },
                    onFolderRearrangeHandled = {
                        folderPendingRearrangeName = null
                    },
                    onLaunchApp = { app ->
                        if (!isEditMode) {
                            onLaunchApp(app)
                        }
                    },
                    onOpenFolder = { folder ->
                        if (folderPendingRearrangeName != folder.name) {
                            requestOpenFolder(folder.name)
                        }
                    },
                    onMoveFolder = onMoveDrawerFolder,
                    onLongPressApp = onLongPressApp,
                    contentPadding = PaddingValues(start = 8.dp, top = 6.dp, end = 8.dp, bottom = 24.dp),
                    trailingTiles = trailingTiles,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    val renamingFolder = remember(renamingFolderName, drawerFolders) {
        val targetName = renamingFolderName ?: return@remember null
        drawerFolders.firstOrNull { folder -> folder.name == targetName }
    }
    val menuFolder = remember(folderMenuName, drawerFolders) {
        val targetName = folderMenuName ?: return@remember null
        drawerFolders.firstOrNull { folder -> folder.name == targetName }
    }

    if (renamingFolder != null) {
        AlertDialog(
            onDismissRequest = { renamingFolderName = null },
            title = { Text("Folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = renamingFolderDraft,
                        onValueChange = { renamingFolderDraft = it.take(28) },
                        singleLine = true,
                        label = { Text("Folder name") },
                        textStyle = TextStyle(color = Color.White),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DrawerFolderIconPicker(
                        selectedIconId = renamingFolderIconId,
                        onSelected = { renamingFolderIconId = it },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameDrawerFolder(renamingFolder.name, renamingFolderDraft, renamingFolderIconId)
                        renamingFolderName = null
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingFolderName = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (isEditMode && menuFolder != null) {
        AlertDialog(
            onDismissRequest = { folderMenuName = null },
            title = { Text(menuFolder.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActionRow("Open Folder", Icons.Default.OpenInNew) {
                        folderMenuName = null
                        requestOpenFolder(menuFolder.name)
                    }
                    ActionRow("Rename Folder", Icons.Default.Info) {
                        renamingFolderName = menuFolder.name
                        renamingFolderDraft = menuFolder.name
                        renamingFolderIconId = drawerFolderIconOption(menuFolder.iconId).id
                        folderMenuName = null
                    }
                    ActionRow("Re-arrange Folder", Icons.Default.DragHandle) {
                        folderPendingRearrangeName = menuFolder.name
                        folderMenuName = null
                    }
                    ActionRow("Delete Folder", Icons.Default.Delete) {
                        folderPendingDeleteName = menuFolder.name
                        folderMenuName = null
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { folderMenuName = null }) {
                    Text("Close")
                }
            },
        )
    }

    folderPendingDeleteName?.let { folderName ->
        if (isEditMode) {
            AlertDialog(
                onDismissRequest = { folderPendingDeleteName = null },
                title = { Text("Delete Folder") },
                text = { Text("Delete \"$folderName\" from the app drawer?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteDrawerFolder(folderName)
                            folderPendingDeleteName = null
                            if (openedFolderName == folderName) {
                                openedFolderName = null
                            }
                        },
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { folderPendingDeleteName = null }) {
                        Text("Cancel")
                    }
                },
            )
        }
    }

    if (openedFolder != null && selectedFolderApp != null) {
        AlertDialog(
            onDismissRequest = { selectedFolderAppPackageName = null },
            title = { Text(selectedFolderApp.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActionRow("Open", Icons.Default.OpenInNew) {
                        selectedFolderAppPackageName = null
                        onLaunchApp(selectedFolderApp)
                    }
                    ActionRow("Remove from Folder", Icons.Default.Close) {
                        onRemoveAppFromDrawerFolder(openedFolder.name, selectedFolderApp.packageName)
                        selectedFolderAppPackageName = null
                    }
                    if (!isEditMode) {
                        ActionRow("App Options", Icons.Default.MoreVert) {
                            selectedFolderAppPackageName = null
                            onLongPressApp(selectedFolderApp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedFolderAppPackageName = null }) {
                    Text("Close")
                }
            },
        )
    }

    if (showHiddenAppsDialog) {
        HiddenAppsDialog(
            hiddenApps = hiddenApps,
            badgedPackages = badgedPackages,
            customIconMap = customIconMap,
            useIconFrames = useIconFrames,
            onDismiss = { showHiddenAppsDialog = false },
            onOpen = { app ->
                onLaunchApp(app)
                showHiddenAppsDialog = false
            },
            onUnhide = { packageName -> onUnhideApp(packageName) },
        )
    }
}

@Composable
private fun DrawerFolderInlineHeader(
    folder: DrawerFolderUi,
    onEdit: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .padding(start = 14.dp, top = 8.dp, end = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 54.dp, height = 40.dp),
            contentAlignment = Alignment.Center,
        ) {
            DrawerFolderIconArtwork(folder.iconId, modifier = Modifier.fillMaxSize())
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = folder.name,
                color = Color.White,
                fontSize = 18.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onEdit) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Rename folder",
                tint = Color.White.copy(alpha = 0.84f),
            )
        }
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Back to all apps",
                tint = Color.White.copy(alpha = 0.84f),
            )
        }
    }
}

@Composable
private fun ExpandedCategoryDrawerContent(
    apps: List<LaunchableApp>,
    badgedPackages: Set<String>,
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    gridColumnCount: Int,
    highlightedPackageName: String?,
    showIconLabels: Boolean,
    isScrollEnabled: Boolean,
    onLaunchApp: (LaunchableApp) -> Unit,
    onLongPressApp: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppDrawerGrid(
        apps = apps,
        badgedPackages = badgedPackages,
        customIconMap = customIconMap,
        useIconFrames = useIconFrames,
        gridColumnCount = gridColumnCount,
        showLabels = showIconLabels,
        selectedPackageName = highlightedPackageName,
        isScrollEnabled = isScrollEnabled,
        onLaunchApp = onLaunchApp,
        onLongPressApp = onLongPressApp,
        contentPadding = PaddingValues(start = 8.dp, top = 6.dp, end = 8.dp, bottom = 24.dp),
        modifier = modifier.fillMaxSize(),
    )
}

@Composable
private fun AppDrawerGrid(
    apps: List<LaunchableApp>,
    badgedPackages: Set<String> = emptySet(),
    drawerFolders: List<DrawerFolderUi> = emptyList(),
    drawerAppOrderHints: Map<String, Int> = emptyMap(),
    drawerFolderOrderHints: Map<String, Int> = emptyMap(),
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    gridColumnCount: Int = GRID_COLUMNS,
    showLabels: Boolean = true,
    isEditMode: Boolean = false,
    isScrollEnabled: Boolean = true,
    showReorderBadge: Boolean = false,
    selectedPackageName: String? = null,
    onMoveApp: ((String, String) -> Unit)? = null,
    onCreateFolderFromApps: ((String, String) -> Unit)? = null,
    onAddAppToFolder: ((String, String) -> Unit)? = null,
    armedFolderName: String? = null,
    onFolderLongPress: ((DrawerFolderUi) -> Unit)? = null,
    onFolderRearrangeHandled: (() -> Unit)? = null,
    onLaunchApp: (LaunchableApp) -> Unit,
    onOpenFolder: ((DrawerFolderUi) -> Unit)? = null,
    onMoveFolder: ((String, String) -> Unit)? = null,
    onLongPressApp: (LaunchableApp) -> Unit,
    contentPadding: PaddingValues = PaddingValues(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 20.dp),
    trailingTiles: List<@Composable () -> Unit> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val appItems = remember(apps, drawerAppOrderHints) {
        apps.map { app ->
            AppDrawerGridAppItem(
                app = app,
                sortOrder = drawerAppOrderHints[app.packageName] ?: Int.MAX_VALUE,
            )
        }
    }
    val folderItems = remember(drawerFolders, drawerFolderOrderHints) {
        drawerFolders.map { folder ->
            AppDrawerGridFolderItem(
                folder = folder,
                sortOrder = drawerFolderOrderHints[folder.name] ?: Int.MAX_VALUE,
            )
        }
    }
    val gridItemsToShow = remember(appItems, folderItems) {
        (appItems + folderItems).sortedBy { it.sortOrder }
    }
    val gridItemByKey = remember(gridItemsToShow) { gridItemsToShow.associateBy { it.key } }
    var draggingPackageName by remember { mutableStateOf<String?>(null) }
    var draggingFolderName by remember { mutableStateOf<String?>(null) }
    var draggingVisualOffset by remember { mutableStateOf(Offset.Zero) }
    var draggingPointerOffset by remember { mutableStateOf(Offset.Zero) }
    var dropTargetPackageName by remember { mutableStateOf<String?>(null) }
    var dropTargetFolderName by remember { mutableStateOf<String?>(null) }
    var dropAction by remember { mutableStateOf(AppDrawerDropAction.NONE) }

    if (gridItemsToShow.isEmpty() && trailingTiles.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No apps", color = Color.White.copy(alpha = 0.78f))
        }
        return
    }

    LaunchedEffect(isScrollEnabled, gridItemsToShow.firstOrNull()?.key) {
        if (!isScrollEnabled) {
            gridState.scrollToItem(0)
        }
    }

    LaunchedEffect(selectedPackageName, gridItemsToShow) {
        val targetPackage = selectedPackageName ?: return@LaunchedEffect
        val targetIndex = gridItemsToShow.indexOfFirst { item ->
            item is AppDrawerGridAppItem && item.app.packageName == targetPackage
        }
        if (targetIndex < 0) return@LaunchedEffect
        val isAlreadyVisible = gridState.layoutInfo.visibleItemsInfo.any { info -> info.index == targetIndex }
        if (!isAlreadyVisible) {
            gridState.scrollToItem(targetIndex)
        }
    }

    CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumnCount.coerceIn(MIN_PREVIEW_SLOT_COUNT, MAX_PREVIEW_SLOT_COUNT)),
            state = gridState,
            userScrollEnabled = isScrollEnabled,
            modifier = modifier,
            horizontalArrangement = Arrangement.SpaceAround,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = contentPadding,
        ) {
            gridItems(
                items = gridItemsToShow,
                key = { it.key },
                contentType = { item ->
                    when (item) {
                        is AppDrawerGridAppItem -> "app"
                        is AppDrawerGridFolderItem -> "folder"
                    }
                },
            ) { item ->
                when (item) {
                    is AppDrawerGridAppItem -> {
                    val app = item.app
                    val isDragging = draggingPackageName == app.packageName
                    AppTile(
                        app = app,
                        isSelected = selectedPackageName == app.packageName || dropTargetPackageName == app.packageName,
                        showReorderBadge = showReorderBadge,
                        showNotificationBadge = badgedPackages.contains(app.packageName),
                        showLabel = showLabels,
                        enableClick = !isEditMode,
                        enableLongPress = !isEditMode,
                        modifier = Modifier
                            .zIndex(if (isDragging) 2f else 0f)
                            .graphicsLayer {
                                if (isDragging) {
                                    translationX = draggingVisualOffset.x
                                    translationY = draggingVisualOffset.y
                                    scaleX = 1.04f
                                    scaleY = 1.04f
                                }
                            }
                            .pointerInput(isEditMode, app.packageName, gridItemsToShow, drawerFolders) {
                                if (!isEditMode || onMoveApp == null) return@pointerInput

                                fun resetDragState() {
                                    draggingPackageName = null
                                    draggingFolderName = null
                                    draggingVisualOffset = Offset.Zero
                                    draggingPointerOffset = Offset.Zero
                                    dropTargetPackageName = null
                                    dropTargetFolderName = null
                                    dropAction = AppDrawerDropAction.NONE
                                }

                                var lastTargetSearchMs = 0L

                                this.detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingPackageName = app.packageName
                                        draggingFolderName = null
                                        draggingVisualOffset = Offset.Zero
                                        draggingPointerOffset = Offset.Zero
                                        dropTargetPackageName = null
                                        dropTargetFolderName = null
                                        dropAction = AppDrawerDropAction.NONE
                                        lastTargetSearchMs = 0L
                                    },
                                    onDragEnd = {
                                        when (dropAction) {
                                            AppDrawerDropAction.REORDER -> {
                                                dropTargetPackageName
                                                    ?.takeIf { it != app.packageName }
                                                    ?.let { targetPackageName ->
                                                        runCatching { onMoveApp(app.packageName, targetPackageName) }
                                                    }
                                            }
                                            AppDrawerDropAction.CREATE_FOLDER -> {
                                                dropTargetPackageName
                                                    ?.takeIf { it != app.packageName }
                                                    ?.let { targetPackageName ->
                                                        runCatching {
                                                            onCreateFolderFromApps?.invoke(app.packageName, targetPackageName)
                                                        }
                                                    }
                                            }
                                            AppDrawerDropAction.ADD_TO_FOLDER -> {
                                                dropTargetFolderName?.let { folderName ->
                                                    runCatching {
                                                        onAddAppToFolder?.invoke(app.packageName, folderName)
                                                    }
                                                }
                                            }
                                            AppDrawerDropAction.NONE -> Unit
                                        }
                                        resetDragState()
                                    },
                                    onDragCancel = {
                                        resetDragState()
                                    },
                                    onDrag = { change, dragAmount ->
                                        if (draggingPackageName != app.packageName) return@detectDragGesturesAfterLongPress

                                        change.consume()
                                        val nextDraggingPointerOffset = draggingPointerOffset + dragAmount
                                        draggingPointerOffset = nextDraggingPointerOffset
                                        draggingVisualOffset = nextDraggingPointerOffset

                                        val nowMs = System.currentTimeMillis()
                                        if (nowMs - lastTargetSearchMs < 33L) return@detectDragGesturesAfterLongPress
                                        lastTargetSearchMs = nowMs

                                        val layoutItems = gridState.layoutInfo.visibleItemsInfo
                                        val draggingItemInfo = layoutItems.firstOrNull { info ->
                                            info.key == item.key
                                        } ?: return@detectDragGesturesAfterLongPress

                                        val currentCenter = Offset(
                                            x = draggingItemInfo.offset.x + (draggingItemInfo.size.width / 2f),
                                            y = draggingItemInfo.offset.y + (draggingItemInfo.size.height / 2f),
                                        )
                                        val draggedCenter = currentCenter + nextDraggingPointerOffset

                                        val targetMatch = layoutItems
                                            .asSequence()
                                            .filter { info -> info.key != item.key }
                                            .mapNotNull { info ->
                                                val targetKey = info.key as? String ?: return@mapNotNull null
                                                val targetItem = gridItemByKey[targetKey] ?: return@mapNotNull null
                                                val targetCenter = Offset(
                                                    x = info.offset.x + (info.size.width / 2f),
                                                    y = info.offset.y + (info.size.height / 2f),
                                                )
                                                Triple(info, targetItem, squaredDistance(draggedCenter, targetCenter))
                                            }
                                            .minByOrNull { it.third }
                                            ?: run {
                                                dropTargetPackageName = null
                                                dropTargetFolderName = null
                                                dropAction = AppDrawerDropAction.NONE
                                                return@detectDragGesturesAfterLongPress
                                            }

                                        val targetInfo = targetMatch.first
                                        val targetItem = targetMatch.second
                                        val targetCenter = Offset(
                                            x = targetInfo.offset.x + (targetInfo.size.width / 2f),
                                            y = targetInfo.offset.y + (targetInfo.size.height / 2f),
                                        )
                                        val targetDistance = squaredDistance(draggedCenter, targetCenter)

                                        if (targetDistance >= squaredDistance(draggedCenter, currentCenter)) {
                                            dropTargetPackageName = null
                                            dropTargetFolderName = null
                                            dropAction = AppDrawerDropAction.NONE
                                            draggingVisualOffset = nextDraggingPointerOffset
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        val minTargetSizePx = minOf(targetInfo.size.width, targetInfo.size.height).toFloat()
                                        val createFolderThreshold = minTargetSizePx * 0.22f
                                        val addToFolderThreshold = minTargetSizePx * 0.42f

                                        when (targetItem) {
                                            is AppDrawerGridAppItem -> {
                                                dropTargetPackageName = targetItem.app.packageName
                                                dropTargetFolderName = null
                                                dropAction = if (targetDistance <= createFolderThreshold * createFolderThreshold) {
                                                    AppDrawerDropAction.CREATE_FOLDER
                                                } else {
                                                    AppDrawerDropAction.REORDER
                                                }
                                            }
                                            is AppDrawerGridFolderItem -> {
                                                if (targetDistance <= addToFolderThreshold * addToFolderThreshold) {
                                                    dropTargetPackageName = null
                                                    dropTargetFolderName = targetItem.folder.name
                                                    dropAction = AppDrawerDropAction.ADD_TO_FOLDER
                                                } else {
                                                    dropTargetPackageName = null
                                                    dropTargetFolderName = null
                                                    dropAction = AppDrawerDropAction.NONE
                                                }
                                            }
                                        }

                                        draggingVisualOffset = if (dropAction == AppDrawerDropAction.NONE) {
                                            nextDraggingPointerOffset
                                        } else {
                                            Offset(
                                                x = targetInfo.offset.x.toFloat() - draggingItemInfo.offset.x.toFloat(),
                                                y = targetInfo.offset.y.toFloat() - draggingItemInfo.offset.y.toFloat(),
                                            )
                                        }
                                    },
                                )
                            },
                        customIconUri = if (app.isWorkProfile) null else customIconMap[app.packageName],
                        useIconFrame = useIconFrames,
                        gridColumnCount = gridColumnCount,
                        onClick = { onLaunchApp(app) },
                        onLongPress = { onLongPressApp(app) },
                    )
                }

                is AppDrawerGridFolderItem -> {
                    val folder = item.folder
                    val isDragging = draggingFolderName == folder.name
                    val folderDragArmed = armedFolderName == folder.name
                    DrawerFolderTile(
                        folder = folder,
                        useIconFrame = useIconFrames,
                        gridColumnCount = gridColumnCount,
                        showLabel = showLabels,
                        isSelected = dropTargetFolderName == folder.name,
                        enableClick = !folderDragArmed,
                        modifier = Modifier
                            .zIndex(if (isDragging) 2f else 0f)
                            .graphicsLayer {
                                if (isDragging) {
                                    translationX = draggingVisualOffset.x
                                    translationY = draggingVisualOffset.y
                                    scaleX = 1.04f
                                    scaleY = 1.04f
                                }
                            }
                            .pointerInput(isEditMode, folder.name, gridItemsToShow, armedFolderName) {
                            if (!isEditMode || onMoveFolder == null || !folderDragArmed) return@pointerInput

                            fun resetDragState() {
                                draggingPackageName = null
                                draggingFolderName = null
                                draggingVisualOffset = Offset.Zero
                                draggingPointerOffset = Offset.Zero
                                dropTargetPackageName = null
                                dropTargetFolderName = null
                                dropAction = AppDrawerDropAction.NONE
                            }

                            var lastTargetSearchMs = 0L

                            detectDragGestures(
                                onDragStart = {
                                    onFolderRearrangeHandled?.invoke()
                                    draggingPackageName = null
                                    draggingFolderName = folder.name
                                    draggingVisualOffset = Offset.Zero
                                    draggingPointerOffset = Offset.Zero
                                    dropTargetPackageName = null
                                    dropTargetFolderName = null
                                    dropAction = AppDrawerDropAction.NONE
                                    lastTargetSearchMs = 0L
                                },
                                onDragEnd = {
                                    if (dropAction == AppDrawerDropAction.REORDER) {
                                        val targetKey = when {
                                            !dropTargetPackageName.isNullOrBlank() -> "app:${dropTargetPackageName.orEmpty()}"
                                            !dropTargetFolderName.isNullOrBlank() &&
                                                !dropTargetFolderName.equals(folder.name) -> "folder:${dropTargetFolderName.orEmpty()}"
                                            else -> null
                                        }
                                        if (targetKey != null) {
                                            runCatching { onMoveFolder(folder.name, targetKey) }
                                        }
                                    }
                                    resetDragState()
                                },
                                onDragCancel = {
                                    resetDragState()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val nextDraggingPointerOffset = draggingPointerOffset + dragAmount
                                    draggingPointerOffset = nextDraggingPointerOffset
                                    draggingVisualOffset = nextDraggingPointerOffset

                                    val nowMs = System.currentTimeMillis()
                                    if (nowMs - lastTargetSearchMs < 33L) return@detectDragGestures
                                    lastTargetSearchMs = nowMs

                                    val layoutItems = gridState.layoutInfo.visibleItemsInfo
                                    val draggingItemInfo = layoutItems.firstOrNull { info ->
                                        info.key == item.key
                                    } ?: return@detectDragGestures

                                    val currentCenter = Offset(
                                        x = draggingItemInfo.offset.x + (draggingItemInfo.size.width / 2f),
                                        y = draggingItemInfo.offset.y + (draggingItemInfo.size.height / 2f),
                                    )
                                    val draggedCenter = currentCenter + nextDraggingPointerOffset

                                    val targetMatch = layoutItems
                                        .asSequence()
                                        .filter { info -> info.key != item.key }
                                        .mapNotNull { info ->
                                            val targetKey = info.key as? String ?: return@mapNotNull null
                                            val targetItem = gridItemByKey[targetKey] ?: return@mapNotNull null
                                            val targetCenter = Offset(
                                                x = info.offset.x + (info.size.width / 2f),
                                                y = info.offset.y + (info.size.height / 2f),
                                            )
                                            Triple(info, targetItem, squaredDistance(draggedCenter, targetCenter))
                                        }
                                        .minByOrNull { it.third }
                                        ?: run {
                                            dropTargetPackageName = null
                                            dropTargetFolderName = null
                                            dropAction = AppDrawerDropAction.NONE
                                            return@detectDragGestures
                                        }

                                    val targetInfo = targetMatch.first
                                    val targetItem = targetMatch.second
                                    val targetCenter = Offset(
                                        x = targetInfo.offset.x + (targetInfo.size.width / 2f),
                                        y = targetInfo.offset.y + (targetInfo.size.height / 2f),
                                    )
                                    val targetDistance = squaredDistance(draggedCenter, targetCenter)

                                    if (targetDistance >= squaredDistance(draggedCenter, currentCenter)) {
                                        dropTargetPackageName = null
                                        dropTargetFolderName = null
                                        dropAction = AppDrawerDropAction.NONE
                                        draggingVisualOffset = nextDraggingPointerOffset
                                        return@detectDragGestures
                                    }

                                    when (targetItem) {
                                        is AppDrawerGridAppItem -> {
                                            dropTargetPackageName = targetItem.app.packageName
                                            dropTargetFolderName = null
                                            dropAction = AppDrawerDropAction.REORDER
                                        }
                                        is AppDrawerGridFolderItem -> {
                                            dropTargetPackageName = null
                                            dropTargetFolderName = targetItem.folder.name
                                            dropAction = if (targetItem.folder.name != folder.name) {
                                                AppDrawerDropAction.REORDER
                                            } else {
                                                AppDrawerDropAction.NONE
                                            }
                                        }
                                    }

                                    draggingVisualOffset = if (dropAction == AppDrawerDropAction.NONE) {
                                        nextDraggingPointerOffset
                                    } else {
                                        Offset(
                                            x = targetInfo.offset.x.toFloat() - draggingItemInfo.offset.x.toFloat(),
                                            y = targetInfo.offset.y.toFloat() - draggingItemInfo.offset.y.toFloat(),
                                        )
                                    }
                                },
                            )
                        },
                        onLongPress = if (folderDragArmed) {
                            null
                        } else {
                            {
                                if (isEditMode) {
                                    onFolderLongPress?.invoke(folder)
                                }
                            }
                        },
                        onClick = { onOpenFolder?.invoke(folder) },
                    )
                }
            }
        }
        trailingTiles.forEachIndexed { index, tile ->
            item(key = "drawer-trailing-tile-$index") {
                tile()
            }
        }
    }
}
}

@Composable
private fun DrawerNoSearchResults(
    query: String,
    onSearchDuckDuckGo: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchText = query.trim()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "No launcher results",
            color = Color.White.copy(alpha = 0.86f),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = searchText,
            color = Color.White.copy(alpha = 0.62f),
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
        Button(
            onClick = { onSearchDuckDuckGo(searchText) },
            enabled = searchText.isNotBlank(),
            modifier = Modifier.padding(top = 14.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Search DuckDuckGo")
        }
    }
}

private data class DrawerGridTileMetrics(
    val tileWidth: Dp,
    val outerPadding: Dp,
    val appIconSize: Dp,
    val framedAppIconSize: Dp,
    val folderWidth: Dp,
    val folderHeight: Dp,
    val badgeDiameter: Dp,
)

private fun drawerGridTileMetrics(columnCount: Int): DrawerGridTileMetrics {
    return when (columnCount.coerceIn(MIN_PREVIEW_SLOT_COUNT, MAX_PREVIEW_SLOT_COUNT)) {
        8 -> DrawerGridTileMetrics(
            tileWidth = 44.dp,
            outerPadding = 2.dp,
            appIconSize = 30.dp,
            framedAppIconSize = 26.dp,
            folderWidth = 40.dp,
            folderHeight = 30.dp,
            badgeDiameter = 14.dp,
        )
        7 -> DrawerGridTileMetrics(
            tileWidth = 50.dp,
            outerPadding = 3.dp,
            appIconSize = 34.dp,
            framedAppIconSize = 30.dp,
            folderWidth = 44.dp,
            folderHeight = 32.dp,
            badgeDiameter = 16.dp,
        )
        6 -> DrawerGridTileMetrics(
            tileWidth = 60.dp,
            outerPadding = 4.dp,
            appIconSize = 40.dp,
            framedAppIconSize = 36.dp,
            folderWidth = 48.dp,
            folderHeight = 36.dp,
            badgeDiameter = 18.dp,
        )
        else -> DrawerGridTileMetrics(
            tileWidth = 78.dp,
            outerPadding = 5.dp,
            appIconSize = 50.dp,
            framedAppIconSize = 42.dp,
            folderWidth = 54.dp,
            folderHeight = 40.dp,
            badgeDiameter = 20.dp,
        )
    }
}

@Composable
private fun HiddenAppsTile(
    hiddenCount: Int,
    useIconFrame: Boolean,
    gridColumnCount: Int = GRID_COLUMNS,
    showLabel: Boolean = true,
    onClick: () -> Unit,
) {
    val metrics = remember(gridColumnCount) { drawerGridTileMetrics(gridColumnCount) }
    val badgeText = if (hiddenCount > 99) "99+" else hiddenCount.toString()
    val fontScale = LocalDensity.current.fontScale
    val tileSafeZoneHeight = remember(useIconFrame, fontScale) {
        drawerTileSafeZoneHeight(useIconFrame = useIconFrame, fontScale = fontScale)
    }
    val labelSafeZoneHeight = remember(useIconFrame, fontScale) {
        drawerLabelSafeZoneHeight(useIconFrame = useIconFrame, fontScale = fontScale)
    }

    if (useIconFrame) {
        Column(
                modifier = Modifier
                    .requiredHeight(tileSafeZoneHeight)
                    .padding(metrics.outerPadding)
                    .width(metrics.tileWidth)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.06f),
                            Color.Black.copy(alpha = 0.14f),
                        ),
                    ),
                )
                .clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(metrics.framedAppIconSize)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "H",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-4).dp, y = 2.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3E6EEB))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (showLabel) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(labelSafeZoneHeight)
                        .background(Color.Black.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Hidden",
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .requiredHeight(tileSafeZoneHeight)
                .padding(metrics.outerPadding)
                .width(metrics.tileWidth)
                .clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(metrics.tileWidth)
                    .height(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "H",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3E6EEB))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (showLabel) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(labelSafeZoneHeight),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Text(
                        text = "Hidden",
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, top = 4.dp, end = 4.dp, bottom = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerFolderTile(
    folder: DrawerFolderUi,
    useIconFrame: Boolean,
    gridColumnCount: Int = GRID_COLUMNS,
    showLabel: Boolean = true,
    isSelected: Boolean = false,
    enableClick: Boolean = true,
    modifier: Modifier = Modifier,
    onLongPress: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val metrics = remember(gridColumnCount) { drawerGridTileMetrics(gridColumnCount) }
    val fontScale = LocalDensity.current.fontScale
    val tileSafeZoneHeight = remember(useIconFrame, fontScale) {
        drawerTileSafeZoneHeight(useIconFrame = useIconFrame, fontScale = fontScale)
    }
    val labelSafeZoneHeight = remember(useIconFrame, fontScale) {
        drawerLabelSafeZoneHeight(useIconFrame = useIconFrame, fontScale = fontScale)
    }
    val interactionModifier = when {
        enableClick && onLongPress != null -> Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongPress,
        )
        enableClick -> Modifier.clickable(onClick = onClick)
        onLongPress != null -> Modifier.combinedClickable(
            onClick = {},
            onLongClick = onLongPress,
        )
        else -> Modifier
    }

    if (useIconFrame) {
        Column(
            modifier = Modifier
                .then(modifier)
                .requiredHeight(tileSafeZoneHeight)
                .padding(metrics.outerPadding)
                .width(metrics.tileWidth)
                .clip(RoundedCornerShape(12.dp))
                .background(classicTileHousingBrush(isSelected))
                .border(1.dp, if (isSelected) CLASSIC_ACCENT.copy(alpha = 0.36f) else CLASSIC_TILE_OUTLINE, RoundedCornerShape(12.dp))
                .then(interactionModifier),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                DrawerFolderIconArtwork(
                    iconId = folder.iconId,
                    modifier = Modifier
                        .size(width = metrics.folderWidth, height = metrics.folderHeight),
                )
            }

            if (showLabel) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(labelSafeZoneHeight)
                        .background(classicTileFooterBrush(isSelected)),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    ClassicTileFooterLabel(
                        text = folder.name,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.86f),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .then(modifier)
                .requiredHeight(tileSafeZoneHeight)
                .padding(metrics.outerPadding)
                .width(metrics.tileWidth)
                .then(interactionModifier),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(metrics.tileWidth)
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color.White.copy(alpha = 0.08f) else Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                DrawerFolderIconArtwork(
                    iconId = folder.iconId,
                    modifier = Modifier.size(width = metrics.folderWidth, height = metrics.folderHeight),
                )
            }

            if (showLabel) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(labelSafeZoneHeight),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Text(
                        text = folder.name,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, top = 4.dp, end = 4.dp, bottom = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HiddenAppsDialog(
    hiddenApps: List<LaunchableApp>,
    badgedPackages: Set<String>,
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    onDismiss: () -> Unit,
    onOpen: (LaunchableApp) -> Unit,
    onUnhide: (String) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 520.dp)
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(18.dp),
            color = GLASS_DIALOG_COLOR,
            border = BorderStroke(1.dp, GLASS_BORDER_COLOR),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Hidden Apps",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }

                Text(
                    text = "Tap to open. Long press to unhide.",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                )

                if (hiddenApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("No hidden apps.", color = Color.White.copy(alpha = 0.82f))
                    }
                } else {
                    AppDrawerGrid(
                        apps = hiddenApps,
                        badgedPackages = badgedPackages,
                        customIconMap = customIconMap,
                        useIconFrames = useIconFrames,
                        onLaunchApp = onOpen,
                        onLongPressApp = { app -> onUnhide(app.packageName) },
                        contentPadding = PaddingValues(start = 0.dp, top = 2.dp, end = 0.dp, bottom = 4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerFolderDialog(
    folder: DrawerFolderUi,
    badgedPackages: Set<String>,
    customIconMap: Map<String, String>,
    useIconFrames: Boolean,
    isEditMode: Boolean,
    onDismiss: () -> Unit,
    onOpen: (LaunchableApp) -> Unit,
    onRemoveApp: (String, String) -> Unit,
) {
    var selectedAppPackageName by rememberSaveable(folder.name) { mutableStateOf<String?>(null) }
    val selectedApp = remember(selectedAppPackageName, folder.apps) {
        val targetPackage = selectedAppPackageName ?: return@remember null
        folder.apps.firstOrNull { it.packageName == targetPackage }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 520.dp)
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(18.dp),
            color = GLASS_DIALOG_COLOR,
            border = BorderStroke(1.dp, GLASS_BORDER_COLOR),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = folder.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${folder.apps.size} apps",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }

                if (folder.apps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("No apps in this folder.", color = Color.White.copy(alpha = 0.82f))
                    }
                } else {
                    Text(
                        text = if (isEditMode) {
                            "Tap to open. Hold an app to move it out of this folder."
                        } else {
                            "Tap to open."
                        },
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                    )
                    AppDrawerGrid(
                        apps = folder.apps,
                        badgedPackages = badgedPackages,
                        customIconMap = customIconMap,
                        useIconFrames = useIconFrames,
                        onLaunchApp = onOpen,
                        onLongPressApp = { app ->
                            if (isEditMode) {
                                selectedAppPackageName = app.packageName
                            } else {
                                onOpen(app)
                            }
                        },
                        contentPadding = PaddingValues(start = 0.dp, top = 2.dp, end = 0.dp, bottom = 4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (isEditMode && selectedApp != null) {
        AlertDialog(
            onDismissRequest = { selectedAppPackageName = null },
            title = { Text(selectedApp.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActionRow("Open", Icons.Default.OpenInNew) {
                        selectedAppPackageName = null
                        onOpen(selectedApp)
                    }
                    ActionRow("Move Out of Folder", Icons.Default.DragHandle) {
                        onRemoveApp(folder.name, selectedApp.packageName)
                        selectedAppPackageName = null
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAppPackageName = null }) {
                    Text("Close")
                }
            },
        )
    }
}

private fun squaredDistance(from: Offset, to: Offset): Float {
    val dx = from.x - to.x
    val dy = from.y - to.y
    return (dx * dx) + (dy * dy)
}

@Composable
private fun AppTile(
    app: LaunchableApp,
    isSelected: Boolean = false,
    showReorderBadge: Boolean = false,
    showNotificationBadge: Boolean = false,
    showLabel: Boolean = true,
    enableClick: Boolean = true,
    enableLongPress: Boolean = true,
    modifier: Modifier = Modifier,
    customIconUri: String?,
    useIconFrame: Boolean,
    gridColumnCount: Int = GRID_COLUMNS,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val bitmap = rememberAppIconBitmap(app = app, customIconUri = customIconUri)
    val metrics = remember(gridColumnCount) { drawerGridTileMetrics(gridColumnCount) }
    val fontScale = LocalDensity.current.fontScale
    val tileSafeZoneHeight = remember(useIconFrame, fontScale) {
        drawerTileSafeZoneHeight(useIconFrame = useIconFrame, fontScale = fontScale)
    }
    val labelSafeZoneHeight = remember(useIconFrame, fontScale) {
        drawerLabelSafeZoneHeight(useIconFrame = useIconFrame, fontScale = fontScale)
    }
    val interactionModifier = when {
        enableLongPress && enableClick -> Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongPress,
        )
        enableClick -> Modifier.clickable(onClick = onClick)
        else -> Modifier
    }

    if (useIconFrame) {
        Column(
            modifier = Modifier
                .then(modifier)
                .requiredHeight(tileSafeZoneHeight)
                .padding(metrics.outerPadding)
                .width(metrics.tileWidth)
                .clip(RoundedCornerShape(12.dp))
                .background(classicTileHousingBrush(isSelected))
                .border(1.dp, if (isSelected) CLASSIC_ACCENT.copy(alpha = 0.36f) else CLASSIC_TILE_OUTLINE, RoundedCornerShape(12.dp))
                .then(interactionModifier),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = app.label,
                        modifier = Modifier
                            .size(metrics.framedAppIconSize),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(metrics.framedAppIconSize)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color.White.copy(alpha = 0.16f)),
                        )
                }
                if (showReorderBadge) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3E6EEB))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragHandle,
                            contentDescription = "Rearrange app",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                } else if (showNotificationBadge) {
                    BlackberryNotificationBadge(
                        diameter = metrics.badgeDiameter,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 4.dp),
                    )
                }
            }

            if (showLabel) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(labelSafeZoneHeight)
                        .background(classicTileFooterBrush(isSelected)),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    ClassicTileFooterLabel(
                        text = app.label,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.86f),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .then(modifier)
                .requiredHeight(tileSafeZoneHeight)
                .padding(metrics.outerPadding)
                .width(metrics.tileWidth)
                .background(
                    color = if (isSelected) Color.White.copy(alpha = 0.06f) else Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                )
                .then(interactionModifier),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(metrics.tileWidth)
                    .height(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = app.label,
                        modifier = Modifier
                            .size(metrics.appIconSize),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(metrics.appIconSize)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                    )
                }
                if (showReorderBadge) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3E6EEB))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragHandle,
                            contentDescription = "Rearrange app",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                } else if (showNotificationBadge) {
                    BlackberryNotificationBadge(
                        diameter = metrics.badgeDiameter,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 0.dp, y = 1.dp),
                    )
                }
            }

            if (showLabel) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(labelSafeZoneHeight),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Text(
                        text = app.label,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Clip,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, top = 4.dp, end = 4.dp, bottom = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberAppIconBitmap(
    app: LaunchableApp,
    customIconUri: String? = null,
): androidx.compose.ui.graphics.ImageBitmap? {
    val context = LocalContext.current
    val reloadToken = APP_ICON_RELOAD_GENERATION.intValue
    val cacheKey = if (customIconUri.isNullOrBlank()) {
        "app:${app.stableId}:$reloadToken"
    } else {
        "custom:${app.stableId}:$customIconUri:$reloadToken"
    }
    val cached = remember(cacheKey) { APP_ICON_CACHE.get(cacheKey) }

    return produceState(
        initialValue = cached,
        key1 = cacheKey,
        key2 = app.icon,
    ) {
        if (value != null) return@produceState

        val loaded = customIconUri?.let { uriText ->
            withContext(Dispatchers.IO) {
                if (isInstalledIconPackUri(uriText)) {
                    loadInstalledIconPackBitmap(context, uriText)
                } else {
                    runCatching {
                        // First pass: read dimensions only to compute inSampleSize.
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        openCustomIconInputStream(context, uriText)?.use { input ->
                            BitmapFactory.decodeStream(input, null, bounds)
                        }
                        val rawMax = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                        // Second pass: decode at a power-of-2 sample that keeps the result
                        // within 2× our target size (288 px), avoiding OOM from huge images.
                        val opts = BitmapFactory.Options().apply {
                            inSampleSize = if (rawMax > 288) Integer.highestOneBit(rawMax / 144) else 1
                        }
                        openCustomIconInputStream(context, uriText)?.use { input ->
                            BitmapFactory.decodeStream(input, null, opts)?.asImageBitmap()
                        }
                    }.getOrNull()
                }
            }
        } ?: withContext(Dispatchers.Default) {
            drawableToImageBitmap(
                drawable = app.icon,
                sizePx = 144,
                insetPx = 6,
            )
        }

        if (loaded != null) {
            APP_ICON_CACHE.put(cacheKey, loaded)
            value = loaded
        }
    }.value
}

private fun loadInstalledIconPackBitmap(
    context: Context,
    uriText: String,
    sizePx: Int = 144,
    insetPx: Int = 6,
): androidx.compose.ui.graphics.ImageBitmap? {
    return runCatching {
        val ref = parseInstalledIconPackUri(uriText) ?: return null
        val packageManager = context.packageManager
        val appInfo = packageManager.getApplicationInfoCompat(ref.packageName) ?: return null
        val resources = packageManager.getResourcesForApplication(appInfo)
        val resId = resources.getIdentifier(ref.drawableName, "drawable", ref.packageName)
            .takeIf { it != 0 }
            ?: resources.getIdentifier(ref.drawableName, "mipmap", ref.packageName)
                .takeIf { it != 0 }
            ?: return null

        val drawable = packageManager.getDrawable(ref.packageName, resId, appInfo) ?: return null
        drawableToImageBitmap(
            drawable = drawable,
            sizePx = sizePx,
            insetPx = insetPx,
        )
    }.getOrNull()
}

private fun PackageManager.getApplicationInfoCompat(packageName: String) =
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            getApplicationInfo(packageName, 0)
        }
    }.getOrNull()

private fun isInstalledIconPackUri(uriText: String): Boolean {
    return Uri.parse(uriText).scheme == ICON_PACK_URI_SCHEME
}

private fun installedIconPackUri(
    iconPackPackageName: String,
    drawableName: String,
): String {
    return Uri.Builder()
        .scheme(ICON_PACK_URI_SCHEME)
        .authority(iconPackPackageName)
        .appendPath(drawableName)
        .build()
        .toString()
}

private fun parseInstalledIconPackUri(uriText: String): IconPackResourceRef? {
    val uri = Uri.parse(uriText)
    val packageName = uri.authority?.takeIf { it.isNotBlank() } ?: return null
    val drawableName = uri.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() } ?: return null
    return IconPackResourceRef(
        packageName = packageName,
        drawableName = drawableName,
    )
}

private fun loadIconUriBitmap(
    context: Context,
    uriText: String,
    sizePx: Int,
    insetPx: Int,
): androidx.compose.ui.graphics.ImageBitmap? {
    return if (isInstalledIconPackUri(uriText)) {
        loadInstalledIconPackBitmap(
            context = context,
            uriText = uriText,
            sizePx = sizePx,
            insetPx = insetPx,
        )
    } else {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openCustomIconInputStream(context, uriText)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
            val rawMax = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = if (rawMax > sizePx * 2) {
                    Integer.highestOneBit(rawMax / sizePx).coerceAtLeast(1)
                } else {
                    1
                }
            }
            openCustomIconInputStream(context, uriText)?.use { input ->
                BitmapFactory.decodeStream(input, null, opts)
                    ?.let { bitmap ->
                        drawableToImageBitmap(
                            drawable = android.graphics.drawable.BitmapDrawable(context.resources, bitmap),
                            sizePx = sizePx,
                            insetPx = insetPx,
                        )
                    }
            }
        }.getOrNull()
    }
}

@Composable
private fun rememberPackageIconBitmap(packageName: String): androidx.compose.ui.graphics.ImageBitmap? {
    val cacheKey = "pkg:$packageName"
    val cached = remember(cacheKey) { APP_ICON_CACHE.get(cacheKey) }
    val context = LocalContext.current

    return produceState(
        initialValue = cached,
        key1 = cacheKey,
    ) {
        if (value != null) return@produceState

        val loaded = withContext(Dispatchers.Default) {
            runCatching {
                drawableToImageBitmap(
                    drawable = context.packageManager.getApplicationIcon(packageName),
                    sizePx = 144,
                    insetPx = 6,
                )
            }.getOrNull()
        }

        if (loaded != null) {
            APP_ICON_CACHE.put(cacheKey, loaded)
            value = loaded
        }
    }.value
}

private fun drawableToImageBitmap(
    drawable: Drawable,
    sizePx: Int,
    insetPx: Int = 0,
): androidx.compose.ui.graphics.ImageBitmap? {
    return runCatching {
        synchronized(APP_ICON_DRAW_LOCK) {
            // A LaunchableApp drawable can be rendered by several tiles at once.
            // Drawable bounds and some adaptive-icon internals are mutable, so
            // clone where possible and serialize the native Canvas draw.
            val renderDrawable = drawable.constantState
                ?.newDrawable()
                ?.mutate()
                ?: drawable
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            val left = insetPx.coerceAtLeast(0)
            val top = insetPx.coerceAtLeast(0)
            val right = (sizePx - insetPx).coerceAtLeast(left + 1)
            val bottom = (sizePx - insetPx).coerceAtLeast(top + 1)

            val oldLeft = renderDrawable.bounds.left
            val oldTop = renderDrawable.bounds.top
            val oldRight = renderDrawable.bounds.right
            val oldBottom = renderDrawable.bounds.bottom
            try {
                renderDrawable.setBounds(left, top, right, bottom)
                renderDrawable.draw(canvas)
            } finally {
                renderDrawable.setBounds(oldLeft, oldTop, oldRight, oldBottom)
            }

            bitmap.asImageBitmap()
        }
    }.getOrNull()
}

private fun formatNotificationTime(postedAt: Long): String {
    return runCatching {
        val local = LocalDateTime.ofInstant(Instant.ofEpochMilli(postedAt), ZoneId.systemDefault())
        local.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
    }.getOrDefault("")
}

private fun currentSoundProfile(context: Context): SoundProfile {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return SoundProfile.NORMAL
    val preferences = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
    val managedSilent = preferences.getBoolean(SETTINGS_MANAGED_SILENT_KEY, false)
    if (managedSilent) {
        val isStillMuted = audioManager.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
            audioManager.isStreamMute(AudioManager.STREAM_RING) &&
            audioManager.isStreamMute(AudioManager.STREAM_NOTIFICATION)
        if (isStillMuted) {
            return SoundProfile.SILENT
        }
        preferences.edit().putBoolean(SETTINGS_MANAGED_SILENT_KEY, false).apply()
    }
    return when (audioManager.ringerMode) {
        AudioManager.RINGER_MODE_SILENT -> SoundProfile.SILENT
        AudioManager.RINGER_MODE_VIBRATE -> SoundProfile.VIBRATE
        else -> SoundProfile.NORMAL
    }
}

private fun applyLauncherSoundPreset(
    context: Context,
    preset: LauncherSoundPreset,
): Boolean {
    if (!applySystemSoundProfile(context, preset.mode)) {
        return false
    }
    if (preset.mode != SoundProfile.NORMAL) {
        return true
    }

    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return true
    runCatching {
        listOf(AudioManager.STREAM_RING, AudioManager.STREAM_NOTIFICATION).forEach { streamType ->
            val maxVolume = audioManager.getStreamMaxVolume(streamType)
            if (maxVolume > 0) {
                val targetVolume = (maxVolume * preset.alertVolume.fraction)
                    .roundToInt()
                    .coerceIn(1, maxVolume)
                audioManager.setStreamVolume(streamType, targetVolume, 0)
            }
        }
    }
    return true
}

private fun applySystemSoundProfile(
    context: Context,
    profile: SoundProfile,
): Boolean {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
    val preferences = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
    return runCatching {
        val wasManagedSilent = preferences.getBoolean(SETTINGS_MANAGED_SILENT_KEY, false)
        if (wasManagedSilent) {
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_RING,
                AudioManager.ADJUST_UNMUTE,
                0,
            )
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_NOTIFICATION,
                AudioManager.ADJUST_UNMUTE,
                0,
            )
            preferences.edit().putBoolean(SETTINGS_MANAGED_SILENT_KEY, false).apply()
        }

        if (profile == SoundProfile.SILENT) {
            // Some Android 16 devices map RINGER_MODE_SILENT to Priority DnD.
            // Keep the system in normal ringer mode and mute only the alert
            // streams so the user's interruption filter is never changed.
            audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_RING,
                AudioManager.ADJUST_MUTE,
                0,
            )
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_NOTIFICATION,
                AudioManager.ADJUST_MUTE,
                0,
            )
            val applied = audioManager.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
                audioManager.isStreamMute(AudioManager.STREAM_RING) &&
                audioManager.isStreamMute(AudioManager.STREAM_NOTIFICATION)
            preferences.edit().putBoolean(SETTINGS_MANAGED_SILENT_KEY, applied).apply()
            applied
        } else {
            val ringerMode = when (profile) {
                SoundProfile.NORMAL -> AudioManager.RINGER_MODE_NORMAL
                SoundProfile.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
                SoundProfile.SILENT -> error("Handled above")
            }
            audioManager.ringerMode = ringerMode
            audioManager.ringerMode == ringerMode
        }
    }.getOrDefault(false)
}

private fun hasNotificationPolicyAccess(context: Context): Boolean {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        ?: return false
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        notificationManager.isNotificationPolicyAccessGranted
    } else {
        true
    }
}

private fun isDefaultHomeApp(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
            return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        }
    }

    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
    return resolveInfo?.activityInfo?.packageName == context.packageName
}

private fun requestSetDefaultLauncher(context: Context, launch: (Intent) -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null &&
            roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        ) {
            launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
            return
        }
    }

    launch(Intent(Settings.ACTION_HOME_SETTINGS))
}

private fun openSystemWallpaperPicker(context: Context) {
    val chooser = Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Set wallpaper")
    runCatching {
        context.startActivity(chooser)
    }.onFailure {
        Toast.makeText(context, "Wallpaper picker unavailable", Toast.LENGTH_SHORT).show()
    }
}

private fun launchPackageSafely(context: Context, packageName: String): Boolean {
    val packageManager = context.packageManager
    val safeLauncherIntent = resolveSafeLauncherIntent(packageManager, packageName) ?: return false

    return runCatching {
        context.startActivity(safeLauncherIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)
}

private fun resolveSafeLauncherIntent(
    packageManager: PackageManager,
    packageName: String,
): Intent? {
    val launcherIntent = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .setPackage(packageName)

    val launcherActivity = runCatching {
        packageManager.queryIntentActivities(launcherIntent, 0)
            .mapNotNull { it.activityInfo }
            .firstOrNull { activityInfo ->
                activityInfo.exported && activityInfo.enabled
            }
    }.getOrNull()

    if (launcherActivity != null) {
        return Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(launcherActivity.packageName, launcherActivity.name))
    }

    val fallbackIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return null
    val resolvedActivity = runCatching {
        packageManager.resolveActivity(fallbackIntent, 0)?.activityInfo
    }.getOrNull()

    return fallbackIntent.takeIf { resolvedActivity == null || resolvedActivity.exported }
}

private fun openClockApp(context: Context) {
    val packageManager = context.packageManager
    val intents = listOf(
        Intent(AlarmClock.ACTION_SHOW_ALARMS),
        Intent(AlarmClock.ACTION_SHOW_TIMERS),
        Intent(AlarmClock.ACTION_SET_ALARM),
        Intent(AlarmClock.ACTION_SET_TIMER),
        Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_CLOCK"),
    )

    val openedStandardIntent = intents.any { intent ->
        runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    if (openedStandardIntent) {
        return
    }

    val fallbackIntent = clockLauncherFallbackIntent(packageManager)
    if (fallbackIntent != null) {
        runCatching { context.startActivity(fallbackIntent) }
            .onFailure { Toast.makeText(context, "Clock app unavailable", Toast.LENGTH_SHORT).show() }
    } else {
        Toast.makeText(context, "Clock app unavailable", Toast.LENGTH_SHORT).show()
    }
}

private fun openPhoneDialer(context: Context) {
    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching {
        context.startActivity(dialIntent)
    }.onFailure {
        Toast.makeText(context, "Phone app unavailable", Toast.LENGTH_SHORT).show()
    }
}

private fun resolveDefaultPreviewApps(
    context: Context,
    appsByPackage: Map<String, LaunchableApp>,
): List<LaunchableApp> {
    if (appsByPackage.isEmpty()) return emptyList()

    val packageManager = context.packageManager
    val defaultSmsPackage = runCatching { Telephony.Sms.getDefaultSmsPackage(context) }.getOrNull()

    val preferredPackages = listOfNotNull(
        resolvePreferredPreviewPackage(
            packageManager = packageManager,
            appsByPackage = appsByPackage,
            intents = listOf(
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:")),
                Intent(Intent.ACTION_VIEW, Uri.parse("tel:")),
            ),
        ),
        resolvePreferredPreviewPackage(
            packageManager = packageManager,
            appsByPackage = appsByPackage,
            intents = listOf(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER),
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")),
            ),
        ),
        resolvePreferredPreviewPackage(
            packageManager = packageManager,
            appsByPackage = appsByPackage,
            intents = listOf(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC),
            ),
        ),
        defaultSmsPackage?.takeIf { appsByPackage.containsKey(it) }
            ?: resolvePreferredPreviewPackage(
                packageManager = packageManager,
                appsByPackage = appsByPackage,
                intents = listOf(
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING),
                    Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:5551212")),
                ),
            ),
        resolvePreferredPreviewPackage(
            packageManager = packageManager,
            appsByPackage = appsByPackage,
            intents = listOf(
                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
                Intent(MediaStore.ACTION_IMAGE_CAPTURE),
            ),
        ),
    )

    return preferredPackages
        .distinct()
        .mapNotNull { appsByPackage[it] }
}

private fun resolvePreferredPreviewPackage(
    packageManager: PackageManager,
    appsByPackage: Map<String, LaunchableApp>,
    intents: List<Intent>,
): String? {
    intents.forEach { sourceIntent ->
        val candidates = buildList {
            listOf(PackageManager.MATCH_DEFAULT_ONLY, 0).forEach { flags ->
                packageManager.resolveActivity(sourceIntent, flags)
                    ?.activityInfo
                    ?.packageName
                    ?.let { add(it) }

                packageManager.queryIntentActivities(sourceIntent, flags)
                    .mapNotNull { it.activityInfo?.packageName }
                    .forEach { add(it) }
            }
        }

        candidates.firstOrNull { packageName ->
            packageName.isNotBlank() &&
                packageName != "android" &&
                appsByPackage.containsKey(packageName)
        }?.let { return it }
    }

    return null
}

private fun clockLauncherFallbackIntent(packageManager: PackageManager): Intent? {
    val preferredPackages = listOf(
        "com.google.android.deskclock",
        "com.android.deskclock",
        "com.sec.android.app.clockpackage",
        "com.oneplus.deskclock",
        "com.htc.android.worldclock",
    )

    preferredPackages.firstNotNullOfOrNull { packageManager.getLaunchIntentForPackage(it) }?.let { intent ->
        return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val candidates = packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)

    val fallbackActivity = candidates
        .firstOrNull { info ->
            val label = info.loadLabel(packageManager).toString().lowercase(Locale.getDefault())
            val packageName = info.activityInfo?.packageName?.lowercase(Locale.getDefault()).orEmpty()
            label.contains("clock") || label.contains("alarm") ||
                packageName.contains("clock") || packageName.contains("alarm") || packageName.contains("deskclock")
        }
        ?.activityInfo
        ?: return null

    return Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .setComponent(ComponentName(fallbackActivity.packageName, fallbackActivity.name))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

private fun openCalendarMeeting(context: Context, meeting: CalendarMeetingPreview) {
    val packageManager = context.packageManager
    val intents = buildList {
        add(
            Intent(
                Intent.ACTION_VIEW,
                CalendarContract.CONTENT_URI.buildUpon()
                    .appendPath("time")
                    .appendPath(meeting.beginAt.toString())
                    .build(),
            ).apply {
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, meeting.beginAt)
                putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, meeting.allDay)
            },
        )
        add(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_APP_CALENDAR)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, meeting.beginAt)
                .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, meeting.allDay),
        )
        if (meeting.eventId > 0L) {
            add(
                Intent(
                    Intent.ACTION_VIEW,
                    ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, meeting.eventId),
                ).apply {
                    putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, meeting.beginAt)
                    putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, meeting.allDay)
                },
            )
        }
    }

    val launchIntent = intents.firstOrNull { intent ->
        intent.resolveActivity(packageManager) != null
    }?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    if (launchIntent != null) {
        runCatching { context.startActivity(launchIntent) }
            .onFailure { Toast.makeText(context, "Calendar app unavailable", Toast.LENGTH_SHORT).show() }
    } else {
        Toast.makeText(context, "Calendar app unavailable", Toast.LENGTH_SHORT).show()
    }
}

private fun hasCalendarReadPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CALENDAR,
    ) == PackageManager.PERMISSION_GRANTED
}

private fun queryWritableCalendarIds(context: Context): List<Long> {
    val projection = arrayOf(CalendarContract.Calendars._ID)
    val selection = buildString {
        append("${CalendarContract.Calendars.VISIBLE} = 1")
        append(" AND ${CalendarContract.Calendars.SYNC_EVENTS} = 1")
        append(" AND ${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?")
    }
    val selectionArgs = arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString())

    return runCatching {
        context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null,
        )?.use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    val calendarId = cursor.getLong(0)
                    if (calendarId > 0L) add(calendarId)
                }
            }
        }.orEmpty()
    }.getOrElse { emptyList() }
}

private fun queryNextCalendarMeetings(
    context: Context,
    limit: Int,
): List<CalendarMeetingPreview> {
    if (!hasCalendarReadPermission(context)) return emptyList()
    val normalizedLimit = limit.coerceIn(MIN_CALENDAR_PREVIEW_LINE_COUNT, MAX_CALENDAR_PREVIEW_LINE_COUNT)
    if (normalizedLimit <= 0) return emptyList()

    val now = System.currentTimeMillis()
    val end = now + (14L * 24L * 60L * 60L * 1000L)
    val writableCalendarIds = queryWritableCalendarIds(context)
    if (writableCalendarIds.isEmpty()) return emptyList()

    val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
    ContentUris.appendId(uriBuilder, now)
    ContentUris.appendId(uriBuilder, end)

    val calendarIdPlaceholders = writableCalendarIds.joinToString(",") { "?" }
    val selection = "${CalendarContract.Instances.BEGIN} >= ? AND " +
        "${CalendarContract.Instances.CALENDAR_ID} IN ($calendarIdPlaceholders)"
    val selectionArgs = arrayOf(
        now.toString(),
        *writableCalendarIds.map { it.toString() }.toTypedArray(),
    )

    val projection = arrayOf(
        CalendarContract.Instances.EVENT_ID,
        CalendarContract.Instances.TITLE,
        CalendarContract.Instances.BEGIN,
        CalendarContract.Instances.ALL_DAY,
    )

    return runCatching {
        context.contentResolver.query(
            uriBuilder.build(),
            projection,
            selection,
            selectionArgs,
            "${CalendarContract.Instances.BEGIN} ASC",
        )?.use { cursor ->
            buildList {
                while (cursor.moveToNext() && size < normalizedLimit) {
                    val eventId = cursor.getLong(0)
                    val title = cursor.getString(1)?.trim().orEmpty().ifBlank { "Meeting" }
                    val beginAt = cursor.getLong(2)
                    val allDay = cursor.getInt(3) == 1
                    if (beginAt > 0L) {
                        add(
                            CalendarMeetingPreview(
                                eventId = eventId,
                                title = title,
                                beginAt = beginAt,
                                allDay = allDay,
                            ),
                        )
                    }
                }
            }
        } ?: emptyList()
    }.getOrElse { emptyList() }
}

private fun formatCalendarMeetingSummary(
    meeting: CalendarMeetingPreview,
    use24HourClock: Boolean,
): String {
    val local = Instant.ofEpochMilli(meeting.beginAt).atZone(ZoneId.systemDefault()).toLocalDateTime()
    val timeText = if (meeting.allDay) {
        "All day"
    } else {
        val today = LocalDateTime.now().toLocalDate()
        val pattern = when {
            use24HourClock && local.toLocalDate() == today -> "HH:mm"
            use24HourClock -> "EEE HH:mm"
            local.toLocalDate() == today -> "h:mm a"
            else -> "EEE h:mm a"
        }
        local.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
    return "${meeting.title}  •  $timeText"
}

private fun openNotificationAccessSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.onFailure {
        Toast.makeText(context, "Notification settings unavailable", Toast.LENGTH_SHORT).show()
    }
}

private fun searchLauncherApps(
    apps: List<LaunchableApp>,
    normalizedQuery: String,
): List<LaunchableApp> {
    return apps
        .asSequence()
        .filter { app -> isSearchableLauncherApp(hidden = app.hidden) }
        .mapNotNull { app ->
            launcherSearchRank(app, normalizedQuery)?.let { rank -> app to rank }
        }
        .sortedWith(
            compareBy<Pair<LaunchableApp, Int>> { it.second }
                .thenBy { it.first.label.lowercase(Locale.getDefault()) }
                .thenBy { it.first.packageName.lowercase(Locale.getDefault()) },
        )
        .map { it.first }
        .toList()
}

private fun openDuckDuckGoSearch(context: Context, query: String): Boolean {
    val searchText = query.trim()
    if (searchText.isBlank()) return false

    val uri = Uri.Builder()
        .scheme("https")
        .authority("duckduckgo.com")
        .appendQueryParameter("q", searchText)
        .build()
    val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    return runCatching {
        context.startActivity(intent)
        true
    }.getOrElse {
        Toast.makeText(context, "Unable to open web search", Toast.LENGTH_SHORT).show()
        false
    }
}

private fun launcherSearchRank(
    app: LaunchableApp,
    normalizedQuery: String,
): Int? {
    if (normalizedQuery.isBlank()) return 0

    val label = app.label.lowercase(Locale.getDefault())
    if (label.startsWith(normalizedQuery)) return 0

    val labelWordMatch = label
        .split(Regex("[^a-z0-9]+"))
        .any { word -> word.isNotBlank() && word.startsWith(normalizedQuery) }
    if (labelWordMatch) return 1

    val packageSegments = app.packageName
        .lowercase(Locale.getDefault())
        .split('.')
    if (packageSegments.any { segment -> segment.startsWith(normalizedQuery) }) return 2

    return null
}

private fun normalizeIconKey(value: String): String {
    return value.lowercase(Locale.getDefault()).replace(Regex("[^a-z0-9]"), "")
}

private fun isAssetIconUri(uriText: String): Boolean {
    return uriText.startsWith(ASSET_URI_PREFIX)
}

private fun assetPathFromUri(uriText: String): String {
    return uriText.removePrefix(ASSET_URI_PREFIX)
}

private fun bundledAssetIconUri(assetPath: String): String {
    return "$ASSET_URI_PREFIX$assetPath"
}

private fun openCustomIconInputStream(context: Context, uriText: String): InputStream? {
    return when {
        isAssetIconUri(uriText) -> context.assets.open(assetPathFromUri(uriText))
        Uri.parse(uriText).scheme == "file" -> Uri.parse(uriText).path?.let { File(it).inputStream() }
        else -> context.contentResolver.openInputStream(Uri.parse(uriText))
    }
}

private fun readBundledIconPackMap(
    context: Context,
    bundledIconPack: BundledIconPack,
): Map<String, String> {
    val drawableAssets = buildBundledIconDrawableMap(
        context = context,
        assetDir = bundledIconPack.assetDir,
    )
    if (drawableAssets.isEmpty()) return emptyMap()

    return runCatching {
        context.assets.open("${bundledIconPack.assetDir}/appfilter.xml").use { input ->
            val parser = Xml.newPullParser().apply {
                setInput(input, Charsets.UTF_8.name())
            }
            parseIconPackMap(parser) { drawableName ->
                drawableAssets[drawableName]?.let(::bundledAssetIconUri)
            }
        }
    }.getOrDefault(emptyMap())
}

private fun mergeBundledIconPackFallbacks(
    context: Context,
    bundledIconPack: BundledIconPack,
    baseMap: Map<String, String>,
    apps: List<LaunchableApp>,
): Map<String, String> {
    val drawableAssets = buildBundledIconDrawableMap(
        context = context,
        assetDir = bundledIconPack.assetDir,
    )
    if (drawableAssets.isEmpty()) return baseMap

    val fallbackUris = BUNDLED_ICON_FALLBACK_RULES.associateWith { rule ->
        rule.drawableNames.firstNotNullOfOrNull { drawableName ->
            drawableAssets[drawableName]?.let(::bundledAssetIconUri)
        }
    }
    if (fallbackUris.values.none { !it.isNullOrBlank() }) return baseMap

    return buildMap {
        putAll(baseMap)
        apps.forEach { app ->
            if (app.packageName.isBlank() || containsKey(app.packageName)) return@forEach
            val fallbackUri = BUNDLED_ICON_FALLBACK_RULES.firstNotNullOfOrNull { rule ->
                if (matchesBundledIconFallbackRule(app, rule)) fallbackUris[rule] else null
            }
            if (!fallbackUri.isNullOrBlank()) {
                put(app.packageName, fallbackUri)
            }
        }
    }
}

private fun matchesBundledIconFallbackRule(
    app: LaunchableApp,
    rule: BundledIconFallbackRule,
): Boolean {
    val packageName = app.packageName.lowercase(Locale.getDefault())
    val label = app.label.lowercase(Locale.getDefault())
    val className = app.componentName.className.lowercase(Locale.getDefault())

    if (rule.exactPackages.any { it.equals(app.packageName, ignoreCase = true) }) {
        return true
    }
    if (rule.packageKeywords.any { packageName.contains(it) }) {
        return true
    }
    if (rule.labelKeywords.any { label.contains(it) }) {
        return true
    }
    if (rule.classKeywords.any { className.contains(it) }) {
        return true
    }
    return false
}

private fun buildBundledIconDrawableMap(
    context: Context,
    assetDir: String,
): Map<String, String> {
    return buildMap {
        listBundledIconAssetFiles(context, assetDir).forEach { assetPath ->
            val extension = assetPath.substringAfterLast('.', "").lowercase(Locale.getDefault())
            if (extension !in setOf("png", "webp", "jpg", "jpeg")) return@forEach
            val drawableName = assetPath
                .substringAfterLast('/')
                .substringBeforeLast('.')
                .trim()
            if (drawableName.isBlank()) return@forEach
            putIfAbsent(drawableName, assetPath)
        }
    }
}

private fun listBundledIconAssetFiles(
    context: Context,
    assetDir: String,
): List<String> {
    return buildList {
        addAll(
            context.assets.list("$assetDir/icons")
                .orEmpty()
                .map { fileName -> "$assetDir/icons/$fileName" },
        )
        addAll(
            context.assets.list(assetDir)
                .orEmpty()
                .map { fileName -> "$assetDir/$fileName" },
        )
    }.distinct()
}

private fun buildIconPackPickerIcons(
    context: Context,
    bundledIconPacks: List<BundledIconPack>,
    installedIconPacks: List<InstalledIconPack>,
    importedIconPack: ImportedIconPack?,
): List<IconPackPickerIcon> {
    val items = mutableListOf<IconPackPickerIcon>()

    bundledIconPacks.forEach { pack ->
        buildBundledIconDrawableMap(context, pack.assetDir)
            .toSortedMap()
            .forEach { (drawableName, assetPath) ->
                val uri = bundledAssetIconUri(assetPath)
                items += IconPackPickerIcon(
                    key = "bundled:${pack.id}:$drawableName",
                    label = iconPickerLabel(drawableName),
                    packLabel = pack.label,
                    uri = uri,
                )
            }
    }

    installedIconPacks.forEach { pack ->
        val seenUris = mutableSetOf<String>()
        readInstalledIconPackMap(context, pack.packageName)
            .values
            .forEach { uri ->
                if (seenUris.add(uri)) {
                    val drawableName = parseInstalledIconPackUri(uri)?.drawableName
                        ?: uri.substringAfterLast('/').substringBeforeLast('.')
                    items += IconPackPickerIcon(
                        key = "installed:${pack.packageName}:$drawableName",
                        label = iconPickerLabel(drawableName),
                        packLabel = pack.label,
                        uri = uri,
                    )
                }
            }
    }

    importedIconPack?.let { pack ->
        val importedFiles = buildImportedIconDrawableMap(importedIconPackDirectory(context))
        if (importedFiles.isNotEmpty()) {
            importedFiles
                .toSortedMap()
                .forEach { (drawableName, file) ->
                    items += IconPackPickerIcon(
                        key = "imported:$drawableName",
                        label = iconPickerLabel(drawableName),
                        packLabel = "${pack.label} (Imported)",
                        uri = Uri.fromFile(file).toString(),
                    )
                }
        } else {
            val seenUris = mutableSetOf<String>()
            pack.iconMap.values.forEach { uri ->
                if (seenUris.add(uri)) {
                    val drawableName = Uri.parse(uri).lastPathSegment?.substringBeforeLast('.')
                        ?: uri.substringAfterLast('/').substringBeforeLast('.')
                    items += IconPackPickerIcon(
                        key = "imported:$drawableName",
                        label = iconPickerLabel(drawableName),
                        packLabel = "${pack.label} (Imported)",
                        uri = uri,
                    )
                }
            }
        }
    }

    return items
        .distinctBy { it.key }
        .sortedWith(
            compareBy<IconPackPickerIcon> { it.packLabel.lowercase(Locale.getDefault()) }
                .thenBy { it.label.lowercase(Locale.getDefault()) }
                .thenBy { it.key },
        )
}

private fun iconPickerLabel(drawableName: String): String {
    return drawableName
        .replace(Regex("[_\\-]+"), " ")
        .trim()
        .takeIf { it.isNotBlank() }
        ?: "Icon"
}

private fun queryInstalledIconPacks(context: Context): List<InstalledIconPack> {
    val packageManager = context.packageManager
    val iconPacks = linkedMapOf<String, InstalledIconPack>()

    for (action in SUPPORTED_ICON_PACK_ACTIONS) {
        val resolves = runCatching {
            packageManager.queryIntentActivities(Intent(action), PackageManager.MATCH_ALL)
        }.getOrDefault(emptyList())

        for (resolveInfo in resolves) {
            val packageName = resolveInfo.activityInfo?.packageName?.takeIf { it.isNotBlank() } ?: continue
            if (iconPacks.containsKey(packageName)) continue

            val label = packageManager.getApplicationInfoCompat(packageName)
                ?.let { appInfo -> packageManager.getApplicationLabel(appInfo).toString() }
                ?.takeIf { it.isNotBlank() }
                ?: resolveInfo.loadLabel(packageManager).toString().ifBlank { packageName }

            iconPacks[packageName] = InstalledIconPack(
                packageName = packageName,
                label = label,
            )
        }
    }

    return iconPacks.values.sortedBy { it.label.lowercase(Locale.getDefault()) }
}

private fun readInstalledIconPackMap(
    context: Context,
    iconPackPackageName: String,
): Map<String, String> {
    val packageContext = runCatching {
        context.createPackageContext(iconPackPackageName, Context.CONTEXT_IGNORE_SECURITY)
    }.getOrNull() ?: return emptyMap()

    readInstalledIconPackMapFromResources(
        packageContext = packageContext,
        iconPackPackageName = iconPackPackageName,
    ).takeIf { it.isNotEmpty() }?.let { return it }

    return runCatching {
        packageContext.assets.open("appfilter.xml").use { input ->
            val parser = Xml.newPullParser().apply {
                setInput(input, Charsets.UTF_8.name())
            }
            parseInstalledIconPackMap(
                parser = parser,
                iconPackPackageName = iconPackPackageName,
            )
        }
    }.getOrDefault(emptyMap())
}

private fun readInstalledIconPackMapFromResources(
    packageContext: Context,
    iconPackPackageName: String,
): Map<String, String> {
    val resources = packageContext.resources
    val xmlResId = resources.getIdentifier("appfilter", "xml", iconPackPackageName)
    if (xmlResId != 0) {
        return runCatching {
            resources.getXml(xmlResId).use { parser ->
                parseInstalledIconPackMap(
                    parser = parser,
                    iconPackPackageName = iconPackPackageName,
                )
            }
        }.getOrDefault(emptyMap())
    }

    val rawResId = resources.getIdentifier("appfilter", "raw", iconPackPackageName)
    if (rawResId == 0) return emptyMap()

    return runCatching {
        resources.openRawResource(rawResId).use { input ->
            val parser = Xml.newPullParser().apply {
                setInput(input, Charsets.UTF_8.name())
            }
            parseInstalledIconPackMap(
                parser = parser,
                iconPackPackageName = iconPackPackageName,
            )
        }
    }.getOrDefault(emptyMap())
}

private fun parseInstalledIconPackMap(
    parser: XmlPullParser,
    iconPackPackageName: String,
): Map<String, String> {
    return parseIconPackMap(parser) { drawableName ->
        installedIconPackUri(iconPackPackageName, drawableName)
    }
}

private fun parseIconPackMap(
    parser: XmlPullParser,
    resolveDrawableUri: (String) -> String?,
): Map<String, String> {
    val iconMap = linkedMapOf<String, String>()
    val calendarDay = LocalDate.now().dayOfMonth
    var eventType = parser.eventType

    while (eventType != XmlPullParser.END_DOCUMENT) {
        if (eventType == XmlPullParser.START_TAG) {
            when (parser.name.lowercase(Locale.getDefault())) {
                "item" -> {
                    val packageName = parseIconPackComponentPackage(parser.findAttributeValue("component"))
                    val drawableName = parser.findAttributeValue("drawable")
                    val iconUri = drawableName?.let(resolveDrawableUri)
                    if (!packageName.isNullOrBlank() && !iconUri.isNullOrBlank()) {
                        iconMap.putIfAbsent(
                            packageName,
                            iconUri,
                        )
                    }
                }

                "calendar" -> {
                    val packageName = parseIconPackComponentPackage(parser.findAttributeValue("component"))
                    val prefix = parser.findAttributeValue("prefix")
                    val iconUri = prefix?.let { resolveDrawableUri("$it$calendarDay") }
                    if (!packageName.isNullOrBlank() && !iconUri.isNullOrBlank()) {
                        iconMap.putIfAbsent(
                            packageName,
                            iconUri,
                        )
                    }
                }
            }
        }
        eventType = parser.next()
    }

    return iconMap
}

private fun importIconPack(
    context: Context,
    uri: Uri,
    displayName: String?,
): ImportedIconPack? {
    val stagingDir = File(context.cacheDir, "iconpacks/import-staging")
    val targetDir = importedIconPackDirectory(context)
    val importedLabel = normalizeImportedIconPackLabel(displayName)

    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            if (!extractIconPackZip(input, stagingDir)) {
                return null
            }
        } ?: return null

        val parsedStagingPack = readExtractedIconPack(stagingDir, importedLabel) ?: return null
        targetDir.parentFile?.mkdirs()
        if (targetDir.exists()) {
            targetDir.deleteRecursively()
        }
        if (!stagingDir.copyRecursively(targetDir, overwrite = true)) {
            return null
        }
        writeImportedIconPackLabel(context, importedLabel)
        readExtractedIconPack(targetDir, parsedStagingPack.label)
    }.getOrNull().also {
        stagingDir.deleteRecursively()
        if (it == null && !targetDir.exists()) {
            writeImportedIconPackLabel(context, null)
        }
    }
}

private fun readImportedIconPack(context: Context): ImportedIconPack? {
    val directory = importedIconPackDirectory(context)
    val label = readImportedIconPackLabel(context)
    return readExtractedIconPack(directory, label ?: "Imported icon pack")
}

private fun deleteImportedIconPack(context: Context) {
    importedIconPackDirectory(context).deleteRecursively()
    writeImportedIconPackLabel(context, null)
}

private fun importedIconPackDirectory(context: Context): File {
    return File(context.filesDir, IMPORTED_ICON_PACK_DIR)
}

private fun readExtractedIconPack(
    directory: File,
    fallbackLabel: String,
): ImportedIconPack? {
    if (!directory.exists() || !directory.isDirectory) return null
    val iconMap = readExtractedIconPackMap(directory)
    if (iconMap.isEmpty()) return null
    return ImportedIconPack(
        label = fallbackLabel,
        iconMap = iconMap,
    )
}

private fun readExtractedIconPackMap(directory: File): Map<String, String> {
    val appFilterFile = directory.walkTopDown()
        .firstOrNull { file ->
            file.isFile && file.name.equals("appfilter.xml", ignoreCase = true)
        } ?: return emptyMap()

    val drawableFiles = buildImportedIconDrawableMap(directory)
    if (drawableFiles.isEmpty()) return emptyMap()

    return runCatching {
        appFilterFile.inputStream().use { input ->
            val parser = Xml.newPullParser().apply {
                setInput(input, Charsets.UTF_8.name())
            }
            parseIconPackMap(parser) { drawableName ->
                drawableFiles[drawableName]?.let { file ->
                    Uri.fromFile(file).toString()
                }
            }
        }
    }.getOrDefault(emptyMap())
}

private fun buildImportedIconDrawableMap(directory: File): Map<String, File> {
    return buildMap {
        directory.walkTopDown().forEach { file ->
            if (!file.isFile) return@forEach
            val extension = file.extension.lowercase(Locale.getDefault())
            if (extension !in setOf("png", "webp", "jpg", "jpeg")) return@forEach
            val drawableName = file.name.substringBeforeLast('.').trim()
            if (drawableName.isBlank()) return@forEach
            putIfAbsent(drawableName, file)
        }
    }
}

private fun extractIconPackZip(input: InputStream, targetDirectory: File): Boolean {
    if (targetDirectory.exists()) {
        targetDirectory.deleteRecursively()
    }
    if (!targetDirectory.mkdirs() && !targetDirectory.exists()) {
        return false
    }

    return runCatching {
        ZipInputStream(BufferedInputStream(input)).use { zipInput ->
            while (true) {
                val entry = zipInput.nextEntry ?: break
                val relativePath = sanitizeZipEntryPath(entry.name)
                if (relativePath == null) {
                    zipInput.closeEntry()
                    continue
                }

                val outputFile = File(targetDirectory, relativePath)
                if (entry.isDirectory) {
                    outputFile.mkdirs()
                } else {
                    outputFile.parentFile?.mkdirs()
                    outputFile.outputStream().use { output ->
                        zipInput.copyTo(output)
                    }
                }
                zipInput.closeEntry()
            }
        }
        true
    }.getOrDefault(false)
}

private fun sanitizeZipEntryPath(entryName: String): String? {
    val segments = entryName
        .replace('\\', '/')
        .split('/')
        .map { it.trim() }
        .filter { it.isNotBlank() && it != "." }
    if (segments.isEmpty() || segments.any { it == ".." }) return null
    return segments.joinToString(File.separator)
}

private fun normalizeImportedIconPackLabel(displayName: String?): String {
    val trimmedName = displayName
        ?.substringAfterLast('/')
        ?.trim()
    val normalized = trimmedName
        ?.substringBeforeLast('.', trimmedName)
        ?.replace('_', ' ')
        ?.replace('-', ' ')
        ?.trim()
        ?.takeIf { it.isNotBlank() }
    return normalized ?: "Imported icon pack"
}

private fun XmlPullParser.findAttributeValue(name: String): String? {
    getAttributeValue(null, name)
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?.let { return it }

    for (index in 0 until attributeCount) {
        if (getAttributeName(index) == name) {
            return getAttributeValue(index)?.trim()?.takeIf { it.isNotBlank() }
        }
    }

    return null
}

private fun parseIconPackComponentPackage(componentText: String?): String? {
    val normalized = componentText
        ?.trim()
        ?.substringAfter('{', "")
        ?.substringBefore('}', "")
        ?.takeIf { it.isNotBlank() }
        ?: return null

    return normalized.substringBefore('/', "").trim().takeIf { it.isNotBlank() }
}

private fun openIconPackStoreSearch(context: Context): Boolean {
    val storeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ICON_PACK_PLAY_STORE_SEARCH_URI))
        .setPackage(GOOGLE_PLAY_PACKAGE_NAME)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    if (runCatching { context.startActivity(storeIntent) }.isSuccess) {
        return true
    }

    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ICON_PACK_PLAY_STORE_WEB_URI))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    return runCatching {
        context.startActivity(webIntent)
        true
    }.getOrDefault(false)
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
        }
    }.getOrNull()
}

private fun readHubGroupByAppSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(HUB_GROUP_BY_APP_KEY, false)
}

private fun readLauncherModePresetSetting(context: Context): LauncherModePreset? {
    val rawValue = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(SETTINGS_LAUNCHER_MODE_KEY, null)
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: return null
    return LauncherModePreset.entries.firstOrNull { preset -> preset.key == rawValue }
}

private fun writeLauncherModePresetSetting(context: Context, value: LauncherModePreset?) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .apply {
            if (value == null) {
                remove(SETTINGS_LAUNCHER_MODE_KEY)
            } else {
                putString(SETTINGS_LAUNCHER_MODE_KEY, value.key)
            }
        }
        .apply()
}

private fun writeHubGroupByAppSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(HUB_GROUP_BY_APP_KEY, value)
        .apply()
}

private fun readHubEnabledSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(HUB_ENABLED_KEY, true)
}

private fun writeHubEnabledSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(HUB_ENABLED_KEY, value)
        .apply()
}

private fun readHubClassicStyleSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(HUB_CLASSIC_STYLE_KEY, false)
}

private fun writeHubClassicStyleSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(HUB_CLASSIC_STYLE_KEY, value)
        .apply()
}


private fun readHubShowSnoozedSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(HUB_SHOW_SNOOZED_KEY, true)
}

private fun writeHubShowSnoozedSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(HUB_SHOW_SNOOZED_KEY, value)
        .apply()
}

private fun readHubSwipeActionSetting(
    context: Context,
    key: String,
    defaultValue: HubSwipeAction,
): HubSwipeAction {
    val rawValue = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(key, defaultValue.name)
        ?: defaultValue.name
    return HubSwipeAction.entries.firstOrNull { it.name == rawValue } ?: defaultValue
}

private fun writeHubSwipeActionSetting(
    context: Context,
    key: String,
    value: HubSwipeAction,
) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(key, value.name)
        .apply()
}

private fun readHubLeftSwipeActionSetting(context: Context): HubSwipeAction {
    return readHubSwipeActionSetting(
        context = context,
        key = HUB_LEFT_SWIPE_ACTION_KEY,
        defaultValue = HubSwipeAction.VIEW,
    )
}

private fun writeHubLeftSwipeActionSetting(context: Context, value: HubSwipeAction) {
    writeHubSwipeActionSetting(context, HUB_LEFT_SWIPE_ACTION_KEY, value)
}

private fun readHubRightSwipeActionSetting(context: Context): HubSwipeAction {
    return readHubSwipeActionSetting(
        context = context,
        key = HUB_RIGHT_SWIPE_ACTION_KEY,
        defaultValue = HubSwipeAction.CLEAR,
    )
}

private fun writeHubRightSwipeActionSetting(context: Context, value: HubSwipeAction) {
    writeHubSwipeActionSetting(context, HUB_RIGHT_SWIPE_ACTION_KEY, value)
}

private fun readHubSwipeSplitPercentSetting(context: Context): Int {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(HUB_SWIPE_SPLIT_PERCENT_KEY, DEFAULT_HUB_SWIPE_SPLIT_PERCENT)
        .coerceIn(MIN_HUB_SWIPE_SPLIT_PERCENT, MAX_HUB_SWIPE_SPLIT_PERCENT)
}

private fun writeHubSwipeSplitPercentSetting(context: Context, value: Int) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(
            HUB_SWIPE_SPLIT_PERCENT_KEY,
            value.coerceIn(MIN_HUB_SWIPE_SPLIT_PERCENT, MAX_HUB_SWIPE_SPLIT_PERCENT),
        )
        .apply()
}

private fun readSetupRemindersSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SHOW_SETUP_REMINDERS_KEY, true)
}

private fun writeSetupRemindersSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SHOW_SETUP_REMINDERS_KEY, value)
        .apply()
}

private fun readReduceMotionSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_REDUCE_MOTION_KEY, false)
}

private fun writeReduceMotionSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_REDUCE_MOTION_KEY, value)
        .apply()
}

private fun readLauncherSoundPresets(context: Context): List<LauncherSoundPreset> {
    val defaults = defaultLauncherSoundPresets()
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(SETTINGS_LAUNCHER_SOUND_PROFILES_KEY, null)
        ?: return defaults

    return runCatching {
        val array = JSONArray(raw)
        sanitizeLauncherSoundPresets(
            defaults.mapIndexed { index, fallback ->
                val item = array.optJSONObject(index) ?: return@mapIndexed fallback
                LauncherSoundPreset(
                    name = item.optString("name", fallback.name),
                    mode = runCatching {
                        SoundProfile.valueOf(item.optString("mode"))
                    }.getOrDefault(fallback.mode),
                    alertVolume = runCatching {
                        LauncherAlertVolumeLevel.valueOf(item.optString("alertVolume"))
                    }.getOrDefault(fallback.alertVolume),
                )
            },
        )
    }.getOrDefault(defaults)
}

private fun writeLauncherSoundPresets(context: Context, presets: List<LauncherSoundPreset>) {
    val array = JSONArray()
    sanitizeLauncherSoundPresets(presets).forEach { preset ->
        array.put(
            JSONObject()
                .put("name", preset.name)
                .put("mode", preset.mode.name)
                .put("alertVolume", preset.alertVolume.name),
        )
    }

    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(SETTINGS_LAUNCHER_SOUND_PROFILES_KEY, array.toString())
        .apply()
}

private fun readPreviewSlotCountSetting(context: Context): Int {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_PREVIEW_SLOT_COUNT_KEY, DEFAULT_PREVIEW_SLOT_COUNT)
        .coerceIn(MIN_PREVIEW_SLOT_COUNT, MAX_PREVIEW_SLOT_COUNT)
}

private fun writePreviewSlotCountSetting(context: Context, value: Int) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(SETTINGS_PREVIEW_SLOT_COUNT_KEY, value.coerceIn(MIN_PREVIEW_SLOT_COUNT, MAX_PREVIEW_SLOT_COUNT))
        .apply()
}

private fun readHomeDrawerRestingRowsSetting(context: Context): Int {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_HOME_DRAWER_RESTING_ROWS_KEY, DEFAULT_HOME_DRAWER_RESTING_ROWS)
        .coerceIn(MIN_HOME_DRAWER_RESTING_ROWS, MAX_HOME_DRAWER_RESTING_ROWS)
}

private fun writeHomeDrawerRestingRowsSetting(context: Context, value: Int) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(
            SETTINGS_HOME_DRAWER_RESTING_ROWS_KEY,
            value.coerceIn(MIN_HOME_DRAWER_RESTING_ROWS, MAX_HOME_DRAWER_RESTING_ROWS),
        )
        .apply()
}

private fun readHomeWidgetIdSetting(context: Context): Int {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_HOME_WIDGET_ID_KEY, AppWidgetManager.INVALID_APPWIDGET_ID)
}

private fun writeHomeWidgetIdSetting(context: Context, value: Int) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(SETTINGS_HOME_WIDGET_ID_KEY, value)
        .apply()
}

private fun readHomeWidgetWidthPercentSetting(context: Context): Int {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_HOME_WIDGET_WIDTH_PERCENT_KEY, DEFAULT_HOME_WIDGET_WIDTH_PERCENT)
        .coerceIn(MIN_HOME_WIDGET_WIDTH_PERCENT, MAX_HOME_WIDGET_WIDTH_PERCENT)
}

private fun writeHomeWidgetWidthPercentSetting(context: Context, value: Int) {
    val steppedValue = (
        value.coerceIn(MIN_HOME_WIDGET_WIDTH_PERCENT, MAX_HOME_WIDGET_WIDTH_PERCENT) /
            HOME_WIDGET_WIDTH_STEP_PERCENT
        ) * HOME_WIDGET_WIDTH_STEP_PERCENT
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(SETTINGS_HOME_WIDGET_WIDTH_PERCENT_KEY, steppedValue)
        .apply()
}

private fun readHomeWidgetHeightDpSetting(context: Context): Int {
    val storedValue = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_HOME_WIDGET_HEIGHT_DP_KEY, HOME_WIDGET_ADAPTIVE_HEIGHT_DP)
    return if (storedValue == HOME_WIDGET_ADAPTIVE_HEIGHT_DP) {
        HOME_WIDGET_ADAPTIVE_HEIGHT_DP
    } else {
        storedValue.coerceIn(
            HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
            HOME_WIDGET_MAX_HEIGHT.value.roundToInt(),
        )
    }
}

private fun writeHomeWidgetHeightDpSetting(context: Context, value: Int) {
    val minHeight = HOME_WIDGET_MIN_HEIGHT.value.roundToInt()
    val maxHeight = HOME_WIDGET_MAX_HEIGHT.value.roundToInt()
    val steppedValue = (
        value.coerceIn(minHeight, maxHeight) / HOME_WIDGET_HEIGHT_STEP_DP
        ) * HOME_WIDGET_HEIGHT_STEP_DP
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(SETTINGS_HOME_WIDGET_HEIGHT_DP_KEY, steppedValue.coerceIn(minHeight, maxHeight))
        .apply()
}

private fun readWidgetPageEnabledSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_WIDGET_PAGE_ENABLED_KEY, false)
}

private fun writeWidgetPageEnabledSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_WIDGET_PAGE_ENABLED_KEY, value)
        .apply()
}

private fun readWidgetPageIdsSetting(context: Context): List<Int> {
    val storedIds = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(SETTINGS_WIDGET_PAGE_IDS_KEY, null)
        .orEmpty()
    return storedIds
        .split(',')
        .mapNotNull(String::toIntOrNull)
        .filter { it != AppWidgetManager.INVALID_APPWIDGET_ID }
        .distinct()
        .take(MAX_WIDGET_PAGE_ITEMS)
}

private fun writeWidgetPageIdsSetting(context: Context, widgetIds: List<Int>) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(
            SETTINGS_WIDGET_PAGE_IDS_KEY,
            widgetIds
                .filter { it != AppWidgetManager.INVALID_APPWIDGET_ID }
                .distinct()
                .take(MAX_WIDGET_PAGE_ITEMS)
                .joinToString(","),
        )
        .apply()
}

private fun readWidgetPageSizesSetting(context: Context): Map<Int, WidgetPageSize> {
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(SETTINGS_WIDGET_PAGE_SIZES_KEY, null)
        ?: return emptyMap()
    return runCatching {
        val array = JSONArray(raw)
        buildMap {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val widgetId = item.optInt("id", AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) continue
                put(
                    widgetId,
                    WidgetPageSize(
                        widthPercent = item
                            .optInt("width", MAX_HOME_WIDGET_WIDTH_PERCENT)
                            .coerceIn(
                                MIN_HOME_WIDGET_WIDTH_PERCENT,
                                MAX_HOME_WIDGET_WIDTH_PERCENT,
                            ),
                        heightDp = item
                            .optInt("height", HOME_WIDGET_MIN_HEIGHT.value.roundToInt())
                            .coerceIn(
                                HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
                                WIDGET_PAGE_STORAGE_SAFETY_HEIGHT_DP,
                            ),
                    ),
                )
            }
        }
    }.getOrDefault(emptyMap())
}

private fun writeWidgetPageSizesSetting(
    context: Context,
    sizes: Map<Int, WidgetPageSize>,
) {
    val array = JSONArray()
    sizes.forEach { (widgetId, size) ->
        array.put(
            JSONObject()
                .put("id", widgetId)
                .put(
                    "width",
                    size.widthPercent.coerceIn(
                        MIN_HOME_WIDGET_WIDTH_PERCENT,
                        MAX_HOME_WIDGET_WIDTH_PERCENT,
                    ),
                )
                .put(
                    "height",
                    size.heightDp.coerceIn(
                        HOME_WIDGET_MIN_HEIGHT.value.roundToInt(),
                        WIDGET_PAGE_STORAGE_SAFETY_HEIGHT_DP,
                    ),
                ),
        )
    }
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(SETTINGS_WIDGET_PAGE_SIZES_KEY, array.toString())
        .apply()
}

private fun readAppLanguageSetting(context: Context): String? {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(SETTINGS_APP_LANGUAGE_KEY, null)
        ?.takeIf { storedKey -> AppLanguage.entries.any { language -> language.key == storedKey } }
}

private fun writeAppLanguageSetting(context: Context, value: String?) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .apply {
            if (value.isNullOrBlank()) {
                remove(SETTINGS_APP_LANGUAGE_KEY)
            } else {
                putString(SETTINGS_APP_LANGUAGE_KEY, value)
            }
        }
        .apply()
}

private fun readDeviceLayoutProfileKeySetting(context: Context): String? {
    val storedKey = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(SETTINGS_DEVICE_LAYOUT_PROFILE_KEY, null)
        ?: return null

    return when (storedKey) {
        DeviceLayoutProfile.COMPACT_KEYBOARD.key,
        "titan_unihertz",
        "blackberry_q25",
        "clicks_communicator",
        "other_compact" -> DeviceLayoutProfile.COMPACT_KEYBOARD.key
        DeviceLayoutProfile.STANDARD.key -> DeviceLayoutProfile.STANDARD.key
        else -> null
    }
}

private fun writeDeviceLayoutProfileKeySetting(context: Context, value: String?) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .apply {
            if (value.isNullOrBlank()) {
                remove(SETTINGS_DEVICE_LAYOUT_PROFILE_KEY)
            } else {
                putString(SETTINGS_DEVICE_LAYOUT_PROFILE_KEY, value)
            }
        }
        .apply()
}

private fun readGuidedSetupConfirmedSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_GUIDED_SETUP_CONFIRMED_KEY, readWalkthroughCompletedSetting(context))
}

private fun writeGuidedSetupConfirmedSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_GUIDED_SETUP_CONFIRMED_KEY, value)
        .apply()
}

private fun readShowFavoritesSectionSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SHOW_FAVORITES_SECTION_KEY, true)
}

private fun writeShowFavoritesSectionSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SHOW_FAVORITES_SECTION_KEY, value)
        .apply()
}

private fun readShowRecentsSectionSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SHOW_RECENTS_SECTION_KEY, true)
}

private fun writeShowRecentsSectionSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SHOW_RECENTS_SECTION_KEY, value)
        .apply()
}

private fun readShowWorkSectionSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SHOW_WORK_SECTION_KEY, true)
}

private fun writeShowWorkSectionSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SHOW_WORK_SECTION_KEY, value)
        .apply()
}

private fun readSortFavoritesAlphabeticallySetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SORT_FAVORITES_ALPHA_KEY, false)
}

private fun writeSortFavoritesAlphabeticallySetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SORT_FAVORITES_ALPHA_KEY, value)
        .apply()
}

private fun readSortAllAlphabeticallySetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SORT_ALL_ALPHA_KEY, true)
}

private fun writeSortAllAlphabeticallySetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SORT_ALL_ALPHA_KEY, value)
        .apply()
}

private fun readSortWorkAlphabeticallySetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SORT_WORK_ALPHA_KEY, true)
}

private fun writeSortWorkAlphabeticallySetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SORT_WORK_ALPHA_KEY, value)
        .apply()
}

private fun readEnableCustomIconsSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_ENABLE_CUSTOM_ICONS_KEY, true)
}

private fun writeEnableCustomIconsSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_ENABLE_CUSTOM_ICONS_KEY, value)
        .apply()
}

private fun installedIconPackSelection(packageName: String): String {
    return "$INSTALLED_ICON_PACK_SELECTION_PREFIX$packageName"
}

private fun bundledIconPackSelection(id: String): String {
    return "$BUNDLED_ICON_PACK_SELECTION_PREFIX$id"
}

private fun bundledIconPackSelectionId(selection: String?): String? {
    return selection
        ?.takeIf { it.startsWith(BUNDLED_ICON_PACK_SELECTION_PREFIX) }
        ?.removePrefix(BUNDLED_ICON_PACK_SELECTION_PREFIX)
        ?.takeIf { it.isNotBlank() }
}

private fun installedIconPackSelectionPackageName(selection: String?): String? {
    return selection
        ?.takeIf { it.startsWith(INSTALLED_ICON_PACK_SELECTION_PREFIX) }
        ?.removePrefix(INSTALLED_ICON_PACK_SELECTION_PREFIX)
        ?.takeIf { it.isNotBlank() }
}

private fun readActiveIconPackPackage(context: Context): String? {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(ACTIVE_ICON_PACK_PACKAGE_KEY, null)
        ?.takeIf { selection ->
            selection == IMPORTED_ICON_PACK_SELECTION ||
                bundledIconPackSelectionId(selection) != null ||
                installedIconPackSelectionPackageName(selection) != null
        }
}

private fun writeActiveIconPackPackage(context: Context, packageName: String?) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .apply {
            if (packageName.isNullOrBlank()) {
                remove(ACTIVE_ICON_PACK_PACKAGE_KEY)
            } else {
                putString(ACTIVE_ICON_PACK_PACKAGE_KEY, packageName)
            }
        }
        .apply()
}

private fun readImportedIconPackLabel(context: Context): String? {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(IMPORTED_ICON_PACK_LABEL_KEY, null)
        ?.trim()
        ?.takeIf { it.isNotBlank() }
}

private fun writeImportedIconPackLabel(context: Context, label: String?) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .apply {
            if (label.isNullOrBlank()) {
                remove(IMPORTED_ICON_PACK_LABEL_KEY)
            } else {
                putString(IMPORTED_ICON_PACK_LABEL_KEY, label.trim())
            }
        }
        .apply()
}

private fun readShowIconRectanglesSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_SHOW_ICON_RECTANGLES_KEY, false)
}

private fun writeShowIconRectanglesSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_SHOW_ICON_RECTANGLES_KEY, value)
        .apply()
}

private fun inferLauncherModePreset(
    isHubEnabled: Boolean,
    classicHubStyleEnabled: Boolean,
    activeIconPackSelection: String?,
    groupHubByApp: Boolean,
    homeDrawerRestingRows: Int,
    showFavoritesSection: Boolean,
    showRecentSection: Boolean,
    showWorkSection: Boolean,
): LauncherModePreset {
    val matchesClassicPreset = isHubEnabled &&
        classicHubStyleEnabled &&
        bundledIconPackSelectionId(activeIconPackSelection) == "blackberry7" &&
        !groupHubByApp &&
        homeDrawerRestingRows == DEFAULT_HOME_DRAWER_RESTING_ROWS &&
        showFavoritesSection &&
        showRecentSection &&
        showWorkSection

    return if (matchesClassicPreset) {
        LauncherModePreset.CLASSIC
    } else {
        LauncherModePreset.MODERN
    }
}

private fun readUse24HourClockSetting(context: Context): Boolean {
    val prefs = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
    return if (prefs.contains(SETTINGS_USE_24_HOUR_CLOCK_KEY)) {
        prefs.getBoolean(SETTINGS_USE_24_HOUR_CLOCK_KEY, DateFormat.is24HourFormat(context))
    } else {
        DateFormat.is24HourFormat(context)
    }
}

private fun writeUse24HourClockSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_USE_24_HOUR_CLOCK_KEY, value)
        .apply()
}

private fun readCalendarPreviewLineCountSetting(context: Context): Int {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_CALENDAR_PREVIEW_LINE_COUNT_KEY, DEFAULT_CALENDAR_PREVIEW_LINE_COUNT)
        .coerceIn(MIN_CALENDAR_PREVIEW_LINE_COUNT, MAX_CALENDAR_PREVIEW_LINE_COUNT)
}

private fun writeCalendarPreviewLineCountSetting(context: Context, value: Int) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(
            SETTINGS_CALENDAR_PREVIEW_LINE_COUNT_KEY,
            value.coerceIn(MIN_CALENDAR_PREVIEW_LINE_COUNT, MAX_CALENDAR_PREVIEW_LINE_COUNT),
        )
        .apply()
}

private fun readLauncherDpiScalePercentSetting(context: Context): Int {
    val stored = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_LAUNCHER_DPI_SCALE_PERCENT_KEY, DEFAULT_LAUNCHER_DPI_SCALE_PERCENT)
    return LAUNCHER_DPI_SCALE_OPTIONS.minByOrNull { option ->
        (option - stored).absoluteValue
    } ?: DEFAULT_LAUNCHER_DPI_SCALE_PERCENT
}

private fun writeLauncherDpiScalePercentSetting(context: Context, value: Int) {
    val normalizedValue = LAUNCHER_DPI_SCALE_OPTIONS.minByOrNull { option ->
        (option - value).absoluteValue
    } ?: DEFAULT_LAUNCHER_DPI_SCALE_PERCENT
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(SETTINGS_LAUNCHER_DPI_SCALE_PERCENT_KEY, normalizedValue)
        .apply()
}

private fun readSystemFontPathSetting(context: Context): String? {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(SETTINGS_SYSTEM_FONT_PATH_KEY, null)
        ?.takeIf { it.isNotBlank() && File(it).canRead() }
}

private fun writeSystemFontPathSetting(context: Context, value: String?) {
    val prefs = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE).edit()
    if (value.isNullOrBlank()) {
        prefs.remove(SETTINGS_SYSTEM_FONT_PATH_KEY)
    } else {
        prefs.putString(SETTINGS_SYSTEM_FONT_PATH_KEY, value)
    }
    prefs.apply()
}

private fun readWallpaperAutoScaleSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_WALLPAPER_AUTO_SCALE_KEY, false)
}

private fun writeWallpaperAutoScaleSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_WALLPAPER_AUTO_SCALE_KEY, value)
        .apply()
}

private fun readForceDigitalToolbeltSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_FORCE_DIGITAL_TOOLBELT_KEY, false)
}

private fun writeForceDigitalToolbeltSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_FORCE_DIGITAL_TOOLBELT_KEY, value)
        .apply()
}

private fun detectSupportedAppLanguage(locale: Locale): AppLanguage {
    return when (locale.language.lowercase(Locale.US)) {
        AppLanguage.FRENCH.key -> AppLanguage.FRENCH
        AppLanguage.GERMAN.key -> AppLanguage.GERMAN
        AppLanguage.DUTCH.key -> AppLanguage.DUTCH
        AppLanguage.ITALIAN.key -> AppLanguage.ITALIAN
        AppLanguage.SPANISH.key -> AppLanguage.SPANISH
        AppLanguage.KOREAN.key -> AppLanguage.KOREAN
        else -> AppLanguage.ENGLISH
    }
}

private fun closeLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Close"
        AppLanguage.FRENCH -> "Fermer"
        AppLanguage.GERMAN -> "Schliessen"
        AppLanguage.DUTCH -> "Sluiten"
        AppLanguage.ITALIAN -> "Chiudi"
        AppLanguage.SPANISH -> "Cerrar"
        AppLanguage.KOREAN -> "닫기"
    }
}

private fun launcherSettingsTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Launcher Settings"
        AppLanguage.FRENCH -> "Parametres du lanceur"
        AppLanguage.GERMAN -> "Launcher-Einstellungen"
        AppLanguage.DUTCH -> "Launcherinstellingen"
        AppLanguage.ITALIAN -> "Impostazioni launcher"
        AppLanguage.SPANISH -> "Ajustes del launcher"
        AppLanguage.KOREAN -> "런처 설정"
    }
}

private fun launcherSettingsCategoriesLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Categories"
        AppLanguage.FRENCH -> "Categories"
        AppLanguage.GERMAN -> "Kategorien"
        AppLanguage.DUTCH -> "Categorieen"
        AppLanguage.ITALIAN -> "Categorie"
        AppLanguage.SPANISH -> "Categorias"
        AppLanguage.KOREAN -> "카테고리"
    }
}

private fun launcherSettingsCustomizeSectionTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Customize"
        AppLanguage.FRENCH -> "Personnalisation"
        AppLanguage.GERMAN -> "Anpassen"
        AppLanguage.DUTCH -> "Aanpassen"
        AppLanguage.ITALIAN -> "Personalizza"
        AppLanguage.SPANISH -> "Personaliza"
        AppLanguage.KOREAN -> "사용자화"
    }
}

private fun launcherSettingsCustomizeSectionSubtitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Tune the launcher layout, visuals, sound behavior, and notification surfaces."
        AppLanguage.FRENCH -> "Ajustez la disposition, le style, le son et les surfaces de notification du lanceur."
        AppLanguage.GERMAN -> "Passen Sie Layout, Optik, Sound-Verhalten und Benachrichtigungsoberflachen an."
        AppLanguage.DUTCH -> "Pas de lay-out, visuals, geluidsgedrag en meldingsoppervlakken van de launcher aan."
        AppLanguage.ITALIAN -> "Regola layout, stile, comportamento audio e superfici notifiche del launcher."
        AppLanguage.SPANISH -> "Ajusta la disposicion, el estilo, el sonido y las superficies de notificaciones del launcher."
        AppLanguage.KOREAN -> "런처 레이아웃, 시각 스타일, 사운드 동작, 알림 화면을 조정하세요."
    }
}

private fun launcherSettingsSystemSectionTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "System & Tools"
        AppLanguage.FRENCH -> "Systeme et outils"
        AppLanguage.GERMAN -> "System und Werkzeuge"
        AppLanguage.DUTCH -> "Systeem en tools"
        AppLanguage.ITALIAN -> "Sistema e strumenti"
        AppLanguage.SPANISH -> "Sistema y herramientas"
        AppLanguage.KOREAN -> "시스템 및 도구"
    }
}

private fun launcherSettingsSystemSectionSubtitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Shortcuts, onboarding, and the device permissions Torchlight depends on."
        AppLanguage.FRENCH -> "Raccourcis, onboarding et permissions dont Torchlight depend."
        AppLanguage.GERMAN -> "Kurzbefehle, Onboarding und die Gerateberechtigungen, die Torchlight benotigt."
        AppLanguage.DUTCH -> "Snelkoppelingen, onboarding en de apparaatmachtigingen waar Torchlight op vertrouwt."
        AppLanguage.ITALIAN -> "Scorciatoie, onboarding e permessi di dispositivo da cui Torchlight dipende."
        AppLanguage.SPANISH -> "Atajos, onboarding y los permisos del dispositivo de los que depende Torchlight."
        AppLanguage.KOREAN -> "단축키, 온보딩, 그리고 Torchlight에 필요한 기기 권한입니다."
    }
}

private fun LauncherSettingsCategory.title(language: AppLanguage): String {
    return when (this) {
        LauncherSettingsCategory.WIDGETS -> when (language) {
            AppLanguage.ENGLISH -> "Home Screen"
            AppLanguage.FRENCH -> "Ecran d'accueil"
            AppLanguage.GERMAN -> "Startbildschirm"
            AppLanguage.DUTCH -> "Startscherm"
            AppLanguage.ITALIAN -> "Schermata Home"
            AppLanguage.SPANISH -> "Pantalla de inicio"
            AppLanguage.KOREAN -> "홈 화면"
        }
        LauncherSettingsCategory.GENERAL -> when (language) {
            AppLanguage.ENGLISH -> "App Drawer"
            AppLanguage.FRENCH -> "Accueil et tiroir d'apps"
            AppLanguage.GERMAN -> "Start und App-Drawer"
            AppLanguage.DUTCH -> "Home en app-lade"
            AppLanguage.ITALIAN -> "Home e cassetto app"
            AppLanguage.SPANISH -> "Inicio y cajon de apps"
            AppLanguage.KOREAN -> "홈 및 앱 서랍"
        }
        LauncherSettingsCategory.DESIGN -> when (language) {
            AppLanguage.ENGLISH -> "Look & Feel"
            AppLanguage.FRENCH -> "Apparence"
            AppLanguage.GERMAN -> "Darstellung"
            AppLanguage.DUTCH -> "Weergave"
            AppLanguage.ITALIAN -> "Aspetto"
            AppLanguage.SPANISH -> "Apariencia"
            AppLanguage.KOREAN -> "모양"
        }
        LauncherSettingsCategory.SOUND -> when (language) {
            AppLanguage.ENGLISH -> "Sound & Alerts"
            AppLanguage.FRENCH -> "Son et alertes"
            AppLanguage.GERMAN -> "Ton und Hinweise"
            AppLanguage.DUTCH -> "Geluid en meldingen"
            AppLanguage.ITALIAN -> "Suono e avvisi"
            AppLanguage.SPANISH -> "Sonido y alertas"
            AppLanguage.KOREAN -> "소리 및 알림"
        }
        LauncherSettingsCategory.NOTIFICATIONS -> when (language) {
            AppLanguage.ENGLISH -> "Notification Hub"
            AppLanguage.FRENCH -> "Hub de notifications"
            AppLanguage.GERMAN -> "Benachrichtigungs-Hub"
            AppLanguage.DUTCH -> "Meldingenhub"
            AppLanguage.ITALIAN -> "Hub notifiche"
            AppLanguage.SPANISH -> "Hub de notificaciones"
            AppLanguage.KOREAN -> "알림 허브"
        }
        LauncherSettingsCategory.KEYBOARD -> when (language) {
            AppLanguage.ENGLISH -> "Keyboard Shortcuts"
            AppLanguage.FRENCH -> "Raccourcis clavier"
            AppLanguage.GERMAN -> "Tastatur-Kurzbefehle"
            AppLanguage.DUTCH -> "Toetsenbordsnelkoppelingen"
            AppLanguage.ITALIAN -> "Scorciatoie tastiera"
            AppLanguage.SPANISH -> "Atajos de teclado"
            AppLanguage.KOREAN -> "키보드 단축키"
        }
        LauncherSettingsCategory.PERMISSIONS -> when (language) {
            AppLanguage.ENGLISH -> "Setup & System"
            AppLanguage.FRENCH -> "Configuration et permissions"
            AppLanguage.GERMAN -> "Einrichtung und Berechtigungen"
            AppLanguage.DUTCH -> "Instellen en machtigingen"
            AppLanguage.ITALIAN -> "Setup e permessi"
            AppLanguage.SPANISH -> "Configuracion y permisos"
            AppLanguage.KOREAN -> "설정 및 권한"
        }
    }
}

private fun LauncherSettingsCategory.railLabel(language: AppLanguage): String {
    if (language != AppLanguage.ENGLISH) return title(language)
    return when (this) {
        LauncherSettingsCategory.WIDGETS -> "Home"
        LauncherSettingsCategory.GENERAL -> "Drawer"
        LauncherSettingsCategory.DESIGN -> "Look"
        LauncherSettingsCategory.NOTIFICATIONS -> "Hub"
        LauncherSettingsCategory.SOUND -> "Sound"
        LauncherSettingsCategory.KEYBOARD -> "Keys"
        LauncherSettingsCategory.PERMISSIONS -> "System"
    }
}

private fun LauncherSettingsCategory.subtitle(language: AppLanguage): String {
    return when (this) {
        LauncherSettingsCategory.WIDGETS -> when (language) {
            AppLanguage.ENGLISH -> "Widget size, placement, and wallpaper"
            AppLanguage.FRENCH -> "Taille du widget, placement et fond d'ecran"
            AppLanguage.GERMAN -> "Widget-Grosse, Platzierung und Hintergrund"
            AppLanguage.DUTCH -> "Widgetgrootte, plaatsing en achtergrond"
            AppLanguage.ITALIAN -> "Dimensioni widget, posizione e sfondo"
            AppLanguage.SPANISH -> "Tamano del widget, posicion y fondo"
            AppLanguage.KOREAN -> "위젯 크기, 배치 및 배경화면"
        }
        LauncherSettingsCategory.GENERAL -> when (language) {
            AppLanguage.ENGLISH -> "Panels, sorting, folders, depth, and motion"
            AppLanguage.FRENCH -> "Sections, tri, mouvement et rangee d'aperçu"
            AppLanguage.GERMAN -> "Bereiche, Sortierung, Bewegung und Vorschauzeile"
            AppLanguage.DUTCH -> "Secties, sortering, beweging en voorbeeldrij"
            AppLanguage.ITALIAN -> "Sezioni, ordinamento, movimento e riga anteprima"
            AppLanguage.SPANISH -> "Secciones, orden, movimiento y fila previa"
            AppLanguage.KOREAN -> "섹션, 정렬, 모션, 미리보기 줄"
        }
        LauncherSettingsCategory.DESIGN -> when (language) {
            AppLanguage.ENGLISH -> "Classic or Modern mode, type, clock, and icons"
            AppLanguage.FRENCH -> "Polices, fond d'ecran, tuiles d'icones et packs d'icones"
            AppLanguage.GERMAN -> "Schriften, Hintergrundverhalten, Icon-Kacheln und Icon-Packs"
            AppLanguage.DUTCH -> "Lettertypen, achtergrondgedrag, icoontegels en icon packs"
            AppLanguage.ITALIAN -> "Font, sfondo, riquadri icone e pacchetti icone"
            AppLanguage.SPANISH -> "Fuentes, fondo, mosaicos de iconos y paquetes de iconos"
            AppLanguage.KOREAN -> "글꼴, 배경화면 동작, 아이콘 타일, 아이콘 팩"
        }
        LauncherSettingsCategory.SOUND -> when (language) {
            AppLanguage.ENGLISH -> "Sound button behavior and silent-mode rules"
            AppLanguage.FRENCH -> "Comportement du bouton son et regles du mode silencieux"
            AppLanguage.GERMAN -> "Sound-Taste und Regeln fur den Lautlosmodus"
            AppLanguage.DUTCH -> "Gedrag van de geluidsknop en stiltemodusregels"
            AppLanguage.ITALIAN -> "Comportamento del pulsante audio e regole silenzioso"
            AppLanguage.SPANISH -> "Comportamiento del boton de sonido y reglas de silencio"
            AppLanguage.KOREAN -> "사운드 버튼 동작과 무음 규칙"
        }
        LauncherSettingsCategory.NOTIFICATIONS -> when (language) {
            AppLanguage.ENGLISH -> "Hub access and grouping"
            AppLanguage.FRENCH -> "Acces au Hub et regroupement"
            AppLanguage.GERMAN -> "Hub-Zugriff und Gruppierung"
            AppLanguage.DUTCH -> "Hub-toegang en groepering"
            AppLanguage.ITALIAN -> "Accesso all'Hub e raggruppamento"
            AppLanguage.SPANISH -> "Acceso al Hub y agrupacion"
            AppLanguage.KOREAN -> "허브 접근 및 그룹화"
        }
        LauncherSettingsCategory.KEYBOARD -> when (language) {
            AppLanguage.ENGLISH -> "Map hold-to-launch keys A to Z"
            AppLanguage.FRENCH -> "Mapper les touches maintenues A a Z"
            AppLanguage.GERMAN -> "Gedruckt halten von A bis Z zuweisen"
            AppLanguage.DUTCH -> "Houd-om-te-starten-toetsen A t/m Z koppelen"
            AppLanguage.ITALIAN -> "Mappa i tasti A-Z da tenere premuti"
            AppLanguage.SPANISH -> "Asigna teclas mantenidas de la A a la Z"
            AppLanguage.KOREAN -> "A-Z 길게 누르기 키 매핑"
        }
        LauncherSettingsCategory.PERMISSIONS -> when (language) {
            AppLanguage.ENGLISH -> "Guided setup, permissions, updates, and recovery"
            AppLanguage.FRENCH -> "Configuration guidee, onboarding et acces"
            AppLanguage.GERMAN -> "Gefuhrte Einrichtung, Onboarding und Zugriff"
            AppLanguage.DUTCH -> "Begeleide setup, onboarding en toegang"
            AppLanguage.ITALIAN -> "Setup guidato, onboarding e accessi"
            AppLanguage.SPANISH -> "Configuracion guiada, onboarding y accesos"
            AppLanguage.KOREAN -> "가이드 설정, 온보딩, 접근 권한"
        }
    }
}

private fun appLanguageSettingsTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "App language"
        AppLanguage.FRENCH -> "Langue de l'app"
        AppLanguage.GERMAN -> "App-Sprache"
        AppLanguage.DUTCH -> "App-taal"
        AppLanguage.ITALIAN -> "Lingua app"
        AppLanguage.SPANISH -> "Idioma de la app"
        AppLanguage.KOREAN -> "앱 언어"
    }
}

private fun appLanguageSettingsSubtitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Choose the language Torchlight uses for setup, the feature tour, and core launcher labels."
        AppLanguage.FRENCH -> "Choisissez la langue utilisee par Torchlight pour la configuration, le tour et les labels principaux."
        AppLanguage.GERMAN -> "Wahlen Sie die Sprache fur Einrichtung, Tour und wichtige Launcher-Labels."
        AppLanguage.DUTCH -> "Kies de taal die Torchlight gebruikt voor setup, de rondleiding en kernlabels."
        AppLanguage.ITALIAN -> "Scegli la lingua usata da Torchlight per setup, tour e label principali."
        AppLanguage.SPANISH -> "Elige el idioma que Torchlight usa para la configuracion, el tour y las etiquetas principales."
        AppLanguage.KOREAN -> "Torchlight가 설정, 기능 안내, 핵심 런처 라벨에 사용할 언어를 선택하세요."
    }
}

private fun guidedSetupSummary(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Walk through notification access, calendar access, sound policy access, app language, device layout, setting Torchlight as your default launcher, then tap Finish Setup. The feature tour starts after you confirm setup is done."
        AppLanguage.FRENCH -> "Passez par l'acces aux notifications, l'acces au calendrier, l'acces a la politique sonore, la langue de l'app, la disposition de l'appareil, le lanceur par defaut, puis touchez Terminer la configuration. Le tour commence apres votre confirmation."
        AppLanguage.GERMAN -> "Gehen Sie Benachrichtigungszugriff, Kalenderzugriff, Sound-Richtlinienzugriff, App-Sprache, Geratelayout und Standard-Launcher durch und tippen Sie dann auf Einrichtung abschliessen. Die Tour startet nach Ihrer Bestatigung."
        AppLanguage.DUTCH -> "Doorloop meldingstoegang, kalendertoegang, geluidsbeleid, app-taal, apparaatlay-out en standaardlauncher en tik daarna op Setup voltooien. De rondleiding start na je bevestiging."
        AppLanguage.ITALIAN -> "Completa accesso notifiche, accesso calendario, accesso criterio audio, lingua app, layout dispositivo e launcher predefinito, poi tocca Completa setup. Il tour parte dopo la conferma."
        AppLanguage.SPANISH -> "Completa acceso a notificaciones, acceso al calendario, politica de sonido, idioma de la app, diseno del dispositivo y launcher predeterminado, y luego pulsa Finalizar configuracion. El tour empieza despues de tu confirmacion."
        AppLanguage.KOREAN -> "알림 접근, 캘린더 접근, 사운드 정책 접근, 앱 언어, 기기 레이아웃, 기본 런처 설정을 완료한 뒤 설정 완료를 누르세요. 기능 안내는 설정 완료를 확인한 뒤 시작됩니다."
    }
}

private fun openGuidedSetupLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Open Guided Setup"
        AppLanguage.FRENCH -> "Ouvrir la configuration guidee"
        AppLanguage.GERMAN -> "Gefuhrte Einrichtung offnen"
        AppLanguage.DUTCH -> "Begeleide setup openen"
        AppLanguage.ITALIAN -> "Apri setup guidato"
        AppLanguage.SPANISH -> "Abrir configuracion guiada"
        AppLanguage.KOREAN -> "가이드 설정 열기"
    }
}

private fun viewWalkthroughAgainLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "View walkthrough again"
        AppLanguage.FRENCH -> "Revoir le tour"
        AppLanguage.GERMAN -> "Tour erneut ansehen"
        AppLanguage.DUTCH -> "Rondleiding opnieuw bekijken"
        AppLanguage.ITALIAN -> "Rivedi il tour"
        AppLanguage.SPANISH -> "Ver el tour otra vez"
        AppLanguage.KOREAN -> "기능 안내 다시 보기"
    }
}

private fun setupDialogTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Finish Torchlight Launcher Setup"
        AppLanguage.FRENCH -> "Terminer la configuration de Torchlight Launcher"
        AppLanguage.GERMAN -> "Torchlight Launcher einrichten"
        AppLanguage.DUTCH -> "Torchlight Launcher instellen"
        AppLanguage.ITALIAN -> "Completa il setup di Torchlight Launcher"
        AppLanguage.SPANISH -> "Termina la configuracion de Torchlight Launcher"
        AppLanguage.KOREAN -> "Torchlight Launcher 설정 마치기"
    }
}

private fun setupDialogSummary(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Complete these 7 steps. Torchlight starts the feature tour in your chosen language after you tap Finish Setup."
        AppLanguage.FRENCH -> "Terminez ces 7 etapes. Torchlight lance le tour dans la langue choisie apres avoir touche Terminer la configuration."
        AppLanguage.GERMAN -> "Schliessen Sie diese 7 Schritte ab. Torchlight startet die Tour in Ihrer gewahlten Sprache, nachdem Sie Einrichtung abschliessen angetippt haben."
        AppLanguage.DUTCH -> "Voltooi deze 7 stappen. Torchlight start de rondleiding in je gekozen taal nadat je op Setup voltooien tikt."
        AppLanguage.ITALIAN -> "Completa questi 7 passaggi. Torchlight avvia il tour nella lingua scelta dopo aver toccato Completa setup."
        AppLanguage.SPANISH -> "Completa estos 7 pasos. Torchlight inicia el tour en el idioma elegido despues de pulsar Finalizar configuracion."
        AppLanguage.KOREAN -> "이 7단계를 완료하세요. 설정 완료를 누르면 선택한 언어로 기능 안내가 시작됩니다."
    }
}

private fun notificationAccessStepTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.KOREAN -> "알림 접근"
        AppLanguage.FRENCH -> "Acces aux notifications"
        AppLanguage.GERMAN -> "Benachrichtigungszugriff"
        AppLanguage.DUTCH -> "Meldingstoegang"
        AppLanguage.ITALIAN -> "Accesso notifiche"
        AppLanguage.SPANISH -> "Acceso a notificaciones"
        else -> "Notification Access"
    }
}

private fun notificationAccessStepDescription(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Needed for notification indicators and quick-open shortcuts."
        AppLanguage.FRENCH -> "Necessaire pour les indicateurs de notification et les raccourcis d'ouverture rapide."
        AppLanguage.GERMAN -> "Wird fur Benachrichtigungsanzeigen und Schnelloffnen-Kurzbefehle benotigt."
        AppLanguage.DUTCH -> "Nodig voor meldingsindicatoren en snelopen-snelkoppelingen."
        AppLanguage.ITALIAN -> "Serve per indicatori notifiche e scorciatoie di apertura rapida."
        AppLanguage.SPANISH -> "Necesario para indicadores de notificacion y atajos de apertura rapida."
        AppLanguage.KOREAN -> "알림 표시와 빠른 열기 단축키에 필요합니다."
    }
}

private fun notificationAccessStepAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Grant Notification Access"
        AppLanguage.FRENCH -> "Accorder l'acces aux notifications"
        AppLanguage.GERMAN -> "Benachrichtigungszugriff gewahren"
        AppLanguage.DUTCH -> "Meldingstoegang geven"
        AppLanguage.ITALIAN -> "Concedi accesso notifiche"
        AppLanguage.SPANISH -> "Conceder acceso a notificaciones"
        AppLanguage.KOREAN -> "알림 접근 허용"
    }
}

private fun calendarAccessStepTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.KOREAN -> "캘린더 접근"
        AppLanguage.FRENCH -> "Acces au calendrier"
        AppLanguage.GERMAN -> "Kalenderzugriff"
        AppLanguage.DUTCH -> "Kalendertoegang"
        AppLanguage.ITALIAN -> "Accesso calendario"
        AppLanguage.SPANISH -> "Acceso al calendario"
        else -> "Calendar Access"
    }
}

private fun calendarAccessStepDescription(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Needed to show upcoming events in the top band."
        AppLanguage.FRENCH -> "Necessaire pour afficher les evenements a venir dans la barre superieure."
        AppLanguage.GERMAN -> "Wird benotigt, um anstehende Termine im oberen Band anzuzeigen."
        AppLanguage.DUTCH -> "Nodig om komende afspraken in de bovenste balk te tonen."
        AppLanguage.ITALIAN -> "Serve per mostrare i prossimi eventi nella barra superiore."
        AppLanguage.SPANISH -> "Necesario para mostrar proximos eventos en la barra superior."
        AppLanguage.KOREAN -> "상단 바에 예정된 일정을 표시하는 데 필요합니다."
    }
}

private fun calendarAccessStepAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Grant Calendar Access"
        AppLanguage.FRENCH -> "Accorder l'acces au calendrier"
        AppLanguage.GERMAN -> "Kalenderzugriff gewahren"
        AppLanguage.DUTCH -> "Kalendertoegang geven"
        AppLanguage.ITALIAN -> "Concedi accesso calendario"
        AppLanguage.SPANISH -> "Conceder acceso al calendario"
        AppLanguage.KOREAN -> "캘린더 접근 허용"
    }
}

private fun soundPolicyStepTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.KOREAN -> "사운드 정책 접근"
        AppLanguage.FRENCH -> "Acces a la politique sonore"
        AppLanguage.GERMAN -> "Zugriff auf Sound-Richtlinie"
        AppLanguage.DUTCH -> "Toegang tot geluidsbeleid"
        AppLanguage.ITALIAN -> "Accesso criterio audio"
        AppLanguage.SPANISH -> "Acceso a politica de sonido"
        else -> "Sound Policy Access"
    }
}

private fun soundPolicyStepDescription(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Needed for the home screen sound button to control Ring, Vibrate, and Silent."
        AppLanguage.FRENCH -> "Necessaire pour que le bouton son de l'accueil controle Sonnerie, Vibreur et Silencieux."
        AppLanguage.GERMAN -> "Wird benotigt, damit die Sound-Taste auf dem Startbildschirm Klingeln, Vibrieren und Lautlos steuert."
        AppLanguage.DUTCH -> "Nodig zodat de geluidsknop op het startscherm Bel, Trillen en Stil kan bedienen."
        AppLanguage.ITALIAN -> "Serve per far controllare al pulsante audio Home Suoneria, Vibrazione e Silenzioso."
        AppLanguage.SPANISH -> "Necesario para que el boton de sonido controle Tono, Vibracion y Silencio."
        AppLanguage.KOREAN -> "홈 화면의 사운드 버튼이 벨소리, 진동, 무음을 제어하는 데 필요합니다."
    }
}

private fun soundPolicyStepAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Grant Sound Policy Access"
        AppLanguage.FRENCH -> "Accorder l'acces a la politique sonore"
        AppLanguage.GERMAN -> "Zugriff auf Sound-Richtlinie gewahren"
        AppLanguage.DUTCH -> "Toegang tot geluidsbeleid geven"
        AppLanguage.ITALIAN -> "Concedi accesso criterio audio"
        AppLanguage.SPANISH -> "Conceder acceso a politica de sonido"
        AppLanguage.KOREAN -> "사운드 정책 접근 허용"
    }
}

private fun appLanguageStepTitle(language: AppLanguage): String = appLanguageSettingsTitle(language)

private fun appLanguageStepDescription(
    language: AppLanguage,
    currentSelection: String,
    isSelected: Boolean,
): String {
    return if (!isSelected) {
        when (language) {
            AppLanguage.ENGLISH -> "Required once. Choose the language Torchlight should use for setup, the feature tour, and core launcher labels."
            AppLanguage.FRENCH -> "Obligatoire une fois. Choisissez la langue de la configuration, du tour et des labels principaux."
            AppLanguage.GERMAN -> "Einmal erforderlich. Wahlen Sie die Sprache fur Einrichtung, Tour und wichtige Labels."
            AppLanguage.DUTCH -> "Een keer verplicht. Kies de taal voor setup, de rondleiding en kernlabels."
            AppLanguage.ITALIAN -> "Richiesto una volta. Scegli la lingua per setup, tour e label principali."
            AppLanguage.SPANISH -> "Obligatorio una vez. Elige el idioma para la configuracion, el tour y las etiquetas principales."
            AppLanguage.KOREAN -> "한 번만 필요합니다. 설정, 기능 안내, 핵심 라벨에 사용할 언어를 선택하세요."
        }
    } else {
        when (language) {
            AppLanguage.ENGLISH -> "Current selection: $currentSelection. You can change this anytime from Appearance settings."
            AppLanguage.FRENCH -> "Selection actuelle : $currentSelection. Vous pouvez la changer plus tard dans Apparence."
            AppLanguage.GERMAN -> "Aktuelle Auswahl: $currentSelection. Sie konnen sie jederzeit in Darstellung andern."
            AppLanguage.DUTCH -> "Huidige keuze: $currentSelection. Je kunt dit later wijzigen in Weergave."
            AppLanguage.ITALIAN -> "Selezione attuale: $currentSelection. Puoi cambiarla in qualsiasi momento da Aspetto."
            AppLanguage.SPANISH -> "Seleccion actual: $currentSelection. Puedes cambiarla despues desde Apariencia."
            AppLanguage.KOREAN -> "현재 선택: $currentSelection. 나중에 모양 설정에서 언제든 바꿀 수 있습니다."
        }
    }
}

private fun chooseAppLanguageAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Choose App Language"
        AppLanguage.FRENCH -> "Choisir la langue"
        AppLanguage.GERMAN -> "App-Sprache wahlen"
        AppLanguage.DUTCH -> "App-taal kiezen"
        AppLanguage.ITALIAN -> "Scegli lingua app"
        AppLanguage.SPANISH -> "Elegir idioma de la app"
        AppLanguage.KOREAN -> "앱 언어 선택"
    }
}

private fun changeAppLanguageAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Change App Language"
        AppLanguage.FRENCH -> "Changer la langue"
        AppLanguage.GERMAN -> "App-Sprache andern"
        AppLanguage.DUTCH -> "App-taal wijzigen"
        AppLanguage.ITALIAN -> "Cambia lingua app"
        AppLanguage.SPANISH -> "Cambiar idioma de la app"
        AppLanguage.KOREAN -> "앱 언어 변경"
    }
}

private fun deviceLayoutStepTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.KOREAN -> "기기 레이아웃"
        AppLanguage.FRENCH -> "Disposition de l'appareil"
        AppLanguage.GERMAN -> "Geratelayout"
        AppLanguage.DUTCH -> "Apparaatlay-out"
        AppLanguage.ITALIAN -> "Layout dispositivo"
        AppLanguage.SPANISH -> "Diseno del dispositivo"
        else -> "Device Layout"
    }
}

private fun deviceLayoutStepDescription(language: AppLanguage, currentSelection: String?): String {
    return if (currentSelection == null) {
        when (language) {
            AppLanguage.ENGLISH -> "Required once. Choose between the compact keyboard layout at 85% DPI or the standard phone layout at 100% DPI."
            AppLanguage.FRENCH -> "Obligatoire une fois. Choisissez entre la disposition clavier compacte a 85 % de DPI ou la disposition telephone standard a 100 %."
            AppLanguage.GERMAN -> "Einmal erforderlich. Wahlen Sie zwischen kompaktem Tastatur-Layout mit 85 % DPI oder Standard-Handy-Layout mit 100 % DPI."
            AppLanguage.DUTCH -> "Een keer verplicht. Kies tussen de compacte toetsenbordlay-out op 85% DPI of de standaard telefoonlay-out op 100% DPI."
            AppLanguage.ITALIAN -> "Richiesto una volta. Scegli tra layout tastiera compatta all'85% DPI o layout telefono standard al 100% DPI."
            AppLanguage.SPANISH -> "Obligatorio una vez. Elige entre el diseno de teclado compacto al 85 % de DPI o el diseno de telefono estandar al 100 %."
            AppLanguage.KOREAN -> "한 번만 필요합니다. 85% DPI의 콤팩트 키보드 레이아웃과 100% DPI의 일반 폰 레이아웃 중에서 선택하세요."
        }
    } else {
        when (language) {
            AppLanguage.ENGLISH -> "Current selection: $currentSelection. You can change this anytime from Appearance settings."
            AppLanguage.FRENCH -> "Selection actuelle : $currentSelection. Vous pouvez la changer a tout moment depuis Apparence."
            AppLanguage.GERMAN -> "Aktuelle Auswahl: $currentSelection. Sie konnen sie jederzeit in Darstellung andern."
            AppLanguage.DUTCH -> "Huidige keuze: $currentSelection. Je kunt dit altijd wijzigen in Weergave."
            AppLanguage.ITALIAN -> "Selezione attuale: $currentSelection. Puoi cambiarla in qualsiasi momento da Aspetto."
            AppLanguage.SPANISH -> "Seleccion actual: $currentSelection. Puedes cambiarla en cualquier momento desde Apariencia."
            AppLanguage.KOREAN -> "현재 선택: $currentSelection. 나중에 모양 설정에서 언제든 변경할 수 있습니다."
        }
    }
}

private fun chooseDeviceLayoutAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Choose Device Layout"
        AppLanguage.FRENCH -> "Choisir la disposition"
        AppLanguage.GERMAN -> "Geratelayout wahlen"
        AppLanguage.DUTCH -> "Apparaatlay-out kiezen"
        AppLanguage.ITALIAN -> "Scegli layout dispositivo"
        AppLanguage.SPANISH -> "Elegir diseno del dispositivo"
        AppLanguage.KOREAN -> "기기 레이아웃 선택"
    }
}

private fun changeDeviceLayoutAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Change Device Layout"
        AppLanguage.FRENCH -> "Changer la disposition"
        AppLanguage.GERMAN -> "Geratelayout andern"
        AppLanguage.DUTCH -> "Apparaatlay-out wijzigen"
        AppLanguage.ITALIAN -> "Cambia layout dispositivo"
        AppLanguage.SPANISH -> "Cambiar diseno del dispositivo"
        AppLanguage.KOREAN -> "기기 레이아웃 변경"
    }
}

private fun defaultLauncherStepTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.KOREAN -> "기본 런처"
        AppLanguage.FRENCH -> "Lanceur par defaut"
        AppLanguage.GERMAN -> "Standard-Launcher"
        AppLanguage.DUTCH -> "Standaardlauncher"
        AppLanguage.ITALIAN -> "Launcher predefinito"
        AppLanguage.SPANISH -> "Launcher predeterminado"
        else -> "Default Launcher"
    }
}

private fun defaultLauncherStepDescription(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Set Torchlight Launcher as your Home app so it opens from the Home button. Then come back here and tap Finish Setup."
        AppLanguage.FRENCH -> "Definissez Torchlight comme app Accueil pour qu'il s'ouvre avec le bouton Home. Revenez ensuite ici et touchez Terminer la configuration."
        AppLanguage.GERMAN -> "Legen Sie Torchlight als Home-App fest, damit es uber die Home-Taste startet. Kehren Sie dann hierher zuruck und tippen Sie auf Einrichtung abschliessen."
        AppLanguage.DUTCH -> "Stel Torchlight in als je Home-app zodat het opent via de Home-knop. Kom daarna hier terug en tik op Setup voltooien."
        AppLanguage.ITALIAN -> "Imposta Torchlight Launcher come app Home cosi si apre dal tasto Home. Poi torna qui e tocca Completa setup."
        AppLanguage.SPANISH -> "Configura Torchlight como app de Inicio para que se abra con el boton Home. Luego vuelve aqui y pulsa Finalizar configuracion."
        AppLanguage.KOREAN -> "Torchlight Launcher를 홈 앱으로 설정해 홈 버튼에서 열리게 하세요. 그런 다음 여기로 돌아와 설정 완료를 누르세요."
    }
}

private fun defaultLauncherStepAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Set Torchlight Launcher Default"
        AppLanguage.FRENCH -> "Definir Torchlight par defaut"
        AppLanguage.GERMAN -> "Torchlight als Standard setzen"
        AppLanguage.DUTCH -> "Torchlight standaard maken"
        AppLanguage.ITALIAN -> "Imposta Torchlight predefinito"
        AppLanguage.SPANISH -> "Poner Torchlight como predeterminado"
        AppLanguage.KOREAN -> "Torchlight를 기본값으로 설정"
    }
}

private fun finishSetupStepTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Finish Setup"
        AppLanguage.FRENCH -> "Terminer la configuration"
        AppLanguage.GERMAN -> "Einrichtung abschliessen"
        AppLanguage.DUTCH -> "Setup voltooien"
        AppLanguage.ITALIAN -> "Completa setup"
        AppLanguage.SPANISH -> "Finalizar configuracion"
        AppLanguage.KOREAN -> "설정 완료"
    }
}

private fun finishSetupStepDescription(language: AppLanguage, isFinished: Boolean): String {
    return if (isFinished) {
        when (language) {
            AppLanguage.ENGLISH -> "Setup is confirmed. Torchlight will stay ready, and you can reopen Guided Setup or the feature tour anytime from Settings."
            AppLanguage.FRENCH -> "La configuration est confirmee. Torchlight est pret et vous pouvez rouvrir la configuration guidee ou le tour depuis Reglages."
            AppLanguage.GERMAN -> "Die Einrichtung ist bestatigt. Torchlight ist bereit und Sie konnen gefuhrte Einrichtung oder Tour jederzeit in den Einstellungen erneut offnen."
            AppLanguage.DUTCH -> "De setup is bevestigd. Torchlight is klaar en je kunt de begeleide setup of rondleiding altijd opnieuw openen vanuit Instellingen."
            AppLanguage.ITALIAN -> "Il setup e confermato. Torchlight e pronto e puoi riaprire setup guidato o tour in qualsiasi momento dalle Impostazioni."
            AppLanguage.SPANISH -> "La configuracion ya esta confirmada. Torchlight queda listo y puedes volver a abrir la configuracion guiada o el tour desde Ajustes."
            AppLanguage.KOREAN -> "설정이 확인되었습니다. Torchlight가 준비되었고 설정에서 가이드 설정이나 기능 안내를 언제든 다시 열 수 있습니다."
        }
    } else {
        when (language) {
            AppLanguage.ENGLISH -> "Required once. After the other setup steps are finished, tap this to confirm that Torchlight is ready and start the feature tour."
            AppLanguage.FRENCH -> "Obligatoire une fois. Quand les autres etapes sont terminees, touchez ceci pour confirmer que Torchlight est pret et lancer le tour."
            AppLanguage.GERMAN -> "Einmal erforderlich. Tippen Sie hier nach den anderen Schritten, um zu bestatigen, dass Torchlight bereit ist und die Tour zu starten."
            AppLanguage.DUTCH -> "Een keer verplicht. Tik hier zodra de andere stappen klaar zijn om te bevestigen dat Torchlight gereed is en de rondleiding te starten."
            AppLanguage.ITALIAN -> "Richiesto una volta. Quando gli altri passaggi sono completi, tocca qui per confermare che Torchlight e pronto e avviare il tour."
            AppLanguage.SPANISH -> "Obligatorio una vez. Cuando los otros pasos terminen, pulsa aqui para confirmar que Torchlight esta listo e iniciar el tour."
            AppLanguage.KOREAN -> "한 번만 필요합니다. 다른 단계가 끝나면 여기를 눌러 Torchlight 준비가 끝났음을 확인하고 기능 안내를 시작하세요."
        }
    }
}

private fun finishSetupStepAction(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Finish Setup"
        AppLanguage.FRENCH -> "Terminer la configuration"
        AppLanguage.GERMAN -> "Einrichtung abschliessen"
        AppLanguage.DUTCH -> "Setup voltooien"
        AppLanguage.ITALIAN -> "Completa setup"
        AppLanguage.SPANISH -> "Finalizar configuracion"
        AppLanguage.KOREAN -> "설정 완료"
    }
}

private fun setupStepHeading(language: AppLanguage, step: Int, title: String): String {
    return when (language) {
        AppLanguage.FRENCH -> "Etape $step : $title"
        AppLanguage.GERMAN -> "Schritt $step: $title"
        AppLanguage.DUTCH -> "Stap $step: $title"
        AppLanguage.ITALIAN -> "Passo $step: $title"
        AppLanguage.SPANISH -> "Paso $step: $title"
        AppLanguage.KOREAN -> "${step}단계: $title"
        else -> "Step $step: $title"
    }
}

private fun setupGrantedLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Granted"
        AppLanguage.FRENCH -> "Accorde"
        AppLanguage.GERMAN -> "Erteilt"
        AppLanguage.DUTCH -> "Toegestaan"
        AppLanguage.ITALIAN -> "Concesso"
        AppLanguage.SPANISH -> "Concedido"
        AppLanguage.KOREAN -> "허용됨"
    }
}

private fun setupSelectedLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Selected"
        AppLanguage.FRENCH -> "Selectionne"
        AppLanguage.GERMAN -> "Ausgewahlt"
        AppLanguage.DUTCH -> "Geselecteerd"
        AppLanguage.ITALIAN -> "Selezionato"
        AppLanguage.SPANISH -> "Seleccionado"
        AppLanguage.KOREAN -> "선택됨"
    }
}

private fun setupDoneLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Done"
        AppLanguage.FRENCH -> "Termine"
        AppLanguage.GERMAN -> "Fertig"
        AppLanguage.DUTCH -> "Klaar"
        AppLanguage.ITALIAN -> "Fatto"
        AppLanguage.SPANISH -> "Hecho"
        AppLanguage.KOREAN -> "완료됨"
    }
}

private fun setupRequiredLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Required"
        AppLanguage.FRENCH -> "Requis"
        AppLanguage.GERMAN -> "Erforderlich"
        AppLanguage.DUTCH -> "Vereist"
        AppLanguage.ITALIAN -> "Richiesto"
        AppLanguage.SPANISH -> "Obligatorio"
        AppLanguage.KOREAN -> "필수"
    }
}

private fun permissionsFirstHint(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Complete Notification Access, Calendar Access, and Sound Policy Access first"
        AppLanguage.FRENCH -> "Terminez d'abord l'acces aux notifications, au calendrier et a la politique sonore"
        AppLanguage.GERMAN -> "Schliessen Sie zuerst Benachrichtigungs-, Kalender- und Sound-Zugriff ab"
        AppLanguage.DUTCH -> "Voltooi eerst meldingstoegang, kalendertoegang en geluidsbeleid"
        AppLanguage.ITALIAN -> "Completa prima accesso notifiche, accesso calendario e criterio audio"
        AppLanguage.SPANISH -> "Completa primero acceso a notificaciones, acceso al calendario y politica de sonido"
        AppLanguage.KOREAN -> "먼저 알림 접근, 캘린더 접근, 사운드 정책 접근을 완료하세요"
    }
}

private fun permissionsAndLanguageHint(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Complete Notification Access, Calendar Access, Sound Policy Access, and App Language first"
        AppLanguage.FRENCH -> "Terminez d'abord l'acces aux notifications, au calendrier, a la politique sonore et la langue de l'app"
        AppLanguage.GERMAN -> "Schliessen Sie zuerst Benachrichtigungszugriff, Kalenderzugriff, Sound-Zugriff und App-Sprache ab"
        AppLanguage.DUTCH -> "Voltooi eerst meldingstoegang, kalendertoegang, geluidsbeleid en app-taal"
        AppLanguage.ITALIAN -> "Completa prima accesso notifiche, accesso calendario, criterio audio e lingua app"
        AppLanguage.SPANISH -> "Completa primero acceso a notificaciones, acceso al calendario, politica de sonido e idioma de la app"
        AppLanguage.KOREAN -> "먼저 알림 접근, 캘린더 접근, 사운드 정책 접근, 앱 언어를 완료하세요"
    }
}

private fun permissionsLanguageAndLayoutHint(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Complete Notification Access, Calendar Access, Sound Policy Access, App Language, and Device Layout first"
        AppLanguage.FRENCH -> "Terminez d'abord l'acces aux notifications, au calendrier, la politique sonore, la langue de l'app et la disposition"
        AppLanguage.GERMAN -> "Schliessen Sie zuerst Benachrichtigungszugriff, Kalenderzugriff, Sound-Zugriff, App-Sprache und Geratelayout ab"
        AppLanguage.DUTCH -> "Voltooi eerst meldingstoegang, kalendertoegang, geluidsbeleid, app-taal en apparaatlay-out"
        AppLanguage.ITALIAN -> "Completa prima accesso notifiche, accesso calendario, criterio audio, lingua app e layout dispositivo"
        AppLanguage.SPANISH -> "Completa primero acceso a notificaciones, acceso al calendario, politica de sonido, idioma de la app y diseno del dispositivo"
        AppLanguage.KOREAN -> "먼저 알림 접근, 캘린더 접근, 사운드 정책 접근, 앱 언어, 기기 레이아웃을 완료하세요"
    }
}

private fun permissionsStepCountHint(language: AppLanguage): String {
    return when (language) {
        AppLanguage.FRENCH -> "Terminez d'abord les etapes 1 a 3"
        AppLanguage.GERMAN -> "Schliessen Sie zuerst Schritt 1 bis 3 ab"
        AppLanguage.DUTCH -> "Voltooi eerst stap 1 t/m 3"
        AppLanguage.ITALIAN -> "Completa prima i passaggi da 1 a 3"
        AppLanguage.SPANISH -> "Completa primero los pasos 1 al 3"
        AppLanguage.KOREAN -> "먼저 1단계부터 3단계까지 완료하세요"
        else -> "Complete steps 1 to 3 first"
    }
}

private fun permissionsAndLanguageStepCountHint(language: AppLanguage): String {
    return when (language) {
        AppLanguage.FRENCH -> "Terminez d'abord les etapes 1 a 4"
        AppLanguage.GERMAN -> "Schliessen Sie zuerst Schritt 1 bis 4 ab"
        AppLanguage.DUTCH -> "Voltooi eerst stap 1 t/m 4"
        AppLanguage.ITALIAN -> "Completa prima i passaggi da 1 a 4"
        AppLanguage.SPANISH -> "Completa primero los pasos 1 al 4"
        AppLanguage.KOREAN -> "먼저 1단계부터 4단계까지 완료하세요"
        else -> "Complete steps 1 to 4 first"
    }
}

private fun stepsOneToFourHint(language: AppLanguage): String {
    return when (language) {
        AppLanguage.FRENCH -> "Terminez d'abord les etapes 1 a 5"
        AppLanguage.GERMAN -> "Schliessen Sie zuerst Schritt 1 bis 5 ab"
        AppLanguage.DUTCH -> "Voltooi eerst stap 1 t/m 5"
        AppLanguage.ITALIAN -> "Completa prima i passaggi da 1 a 5"
        AppLanguage.SPANISH -> "Completa primero los pasos 1 al 5"
        AppLanguage.KOREAN -> "먼저 1단계부터 5단계까지 완료하세요"
        else -> "Complete steps 1 to 5 first"
    }
}

private fun stepsOneToFiveHint(language: AppLanguage): String {
    return when (language) {
        AppLanguage.FRENCH -> "Terminez d'abord les etapes 1 a 6"
        AppLanguage.GERMAN -> "Schliessen Sie zuerst Schritt 1 bis 6 ab"
        AppLanguage.DUTCH -> "Voltooi eerst stap 1 t/m 6"
        AppLanguage.ITALIAN -> "Completa prima i passaggi da 1 a 6"
        AppLanguage.SPANISH -> "Completa primero los pasos 1 al 6"
        AppLanguage.KOREAN -> "먼저 1단계부터 6단계까지 완료하세요"
        else -> "Complete steps 1 to 6 first"
    }
}

private fun walkthroughDialogTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Torchlight Feature Tour"
        AppLanguage.FRENCH -> "Tour des fonctions Torchlight"
        AppLanguage.GERMAN -> "Torchlight-Funktionstour"
        AppLanguage.DUTCH -> "Torchlight-functierondleiding"
        AppLanguage.ITALIAN -> "Tour delle funzioni Torchlight"
        AppLanguage.SPANISH -> "Tour de funciones de Torchlight"
        AppLanguage.KOREAN -> "Torchlight 기능 안내"
    }
}

private fun walkthroughProgressLabel(language: AppLanguage, current: Int, total: Int): String {
    return when (language) {
        AppLanguage.FRENCH -> "Etape $current sur $total"
        AppLanguage.GERMAN -> "Schritt $current von $total"
        AppLanguage.DUTCH -> "Stap $current van $total"
        AppLanguage.ITALIAN -> "Passo $current di $total"
        AppLanguage.SPANISH -> "Paso $current de $total"
        AppLanguage.KOREAN -> "${total}단계 중 ${current}단계"
        else -> "Step $current of $total"
    }
}

private fun walkthroughCloseLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Close tour"
        AppLanguage.FRENCH -> "Fermer le tour"
        AppLanguage.GERMAN -> "Tour schliessen"
        AppLanguage.DUTCH -> "Rondleiding sluiten"
        AppLanguage.ITALIAN -> "Chiudi tour"
        AppLanguage.SPANISH -> "Cerrar tour"
        AppLanguage.KOREAN -> "안내 닫기"
    }
}

private fun walkthroughTryNextLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Try this next"
        AppLanguage.FRENCH -> "Essayez ensuite"
        AppLanguage.GERMAN -> "Probieren Sie als Nächstes"
        AppLanguage.DUTCH -> "Probeer dit hierna"
        AppLanguage.ITALIAN -> "Prova questo dopo"
        AppLanguage.SPANISH -> "Prueba esto despues"
        AppLanguage.KOREAN -> "다음으로 이것을 해보세요"
    }
}

private fun walkthroughBackLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Back"
        AppLanguage.FRENCH -> "Retour"
        AppLanguage.GERMAN -> "Zuruck"
        AppLanguage.DUTCH -> "Terug"
        AppLanguage.ITALIAN -> "Indietro"
        AppLanguage.SPANISH -> "Atras"
        AppLanguage.KOREAN -> "이전"
    }
}

private fun walkthroughNextLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Next"
        AppLanguage.FRENCH -> "Suivant"
        AppLanguage.GERMAN -> "Weiter"
        AppLanguage.DUTCH -> "Volgende"
        AppLanguage.ITALIAN -> "Avanti"
        AppLanguage.SPANISH -> "Siguiente"
        AppLanguage.KOREAN -> "다음"
    }
}

private fun walkthroughDoneLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Done"
        AppLanguage.FRENCH -> "Termine"
        AppLanguage.GERMAN -> "Fertig"
        AppLanguage.DUTCH -> "Klaar"
        AppLanguage.ITALIAN -> "Fine"
        AppLanguage.SPANISH -> "Hecho"
        AppLanguage.KOREAN -> "완료"
    }
}

private fun appLanguagePickerTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Choose App Language"
        AppLanguage.FRENCH -> "Choisir la langue de l'app"
        AppLanguage.GERMAN -> "App-Sprache wahlen"
        AppLanguage.DUTCH -> "App-taal kiezen"
        AppLanguage.ITALIAN -> "Scegli lingua app"
        AppLanguage.SPANISH -> "Elegir idioma de la app"
        AppLanguage.KOREAN -> "앱 언어 선택"
    }
}

private fun appLanguagePickerDescription(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Pick the language Torchlight should use for setup, the feature tour, and core launcher labels."
        AppLanguage.FRENCH -> "Choisissez la langue de la configuration, du tour et des labels principaux de Torchlight."
        AppLanguage.GERMAN -> "Wahlen Sie die Sprache fur Einrichtung, Tour und wichtige Launcher-Labels."
        AppLanguage.DUTCH -> "Kies de taal voor setup, de rondleiding en kernlabels van Torchlight."
        AppLanguage.ITALIAN -> "Scegli la lingua di Torchlight per setup, tour e label principali."
        AppLanguage.SPANISH -> "Elige el idioma de Torchlight para la configuracion, el tour y las etiquetas principales."
        AppLanguage.KOREAN -> "Torchlight가 설정, 기능 안내, 핵심 라벨에 사용할 언어를 선택하세요."
    }
}

private fun deviceLayoutPickerTitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Choose Device Layout"
        AppLanguage.FRENCH -> "Choisir la disposition"
        AppLanguage.GERMAN -> "Geratelayout wahlen"
        AppLanguage.DUTCH -> "Apparaatlay-out kiezen"
        AppLanguage.ITALIAN -> "Scegli layout dispositivo"
        AppLanguage.SPANISH -> "Elegir diseno del dispositivo"
        AppLanguage.KOREAN -> "기기 레이아웃 선택"
    }
}

private fun deviceLayoutPickerDescription(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Choose the launcher scale that matches this phone. The compact keyboard option uses 85% DPI and recommends Titan Unihertz, Classic Q25, Clicks Communicator, and similar devices."
        AppLanguage.FRENCH -> "Choisissez l'echelle du lanceur qui correspond a ce telephone. L'option clavier compact utilise 85 % de DPI et recommande Titan Unihertz, Classic Q25, Clicks Communicator et appareils similaires."
        AppLanguage.GERMAN -> "Wahlen Sie die Launcher-Skalierung fur dieses Telefon. Die kompakte Tastatur-Option nutzt 85 % DPI und empfiehlt Titan Unihertz, Classic Q25, Clicks Communicator und ahnliche Gerate."
        AppLanguage.DUTCH -> "Kies de launcherschaal die bij deze telefoon past. De compacte toetsenbordoptie gebruikt 85% DPI en wordt aanbevolen voor Titan Unihertz, Classic Q25, Clicks Communicator en vergelijkbare apparaten."
        AppLanguage.ITALIAN -> "Scegli la scala del launcher adatta a questo telefono. L'opzione tastiera compatta usa l'85% DPI ed e consigliata per Titan Unihertz, Classic Q25, Clicks Communicator e dispositivi simili."
        AppLanguage.SPANISH -> "Elige la escala del launcher que coincide con este telefono. La opcion de teclado compacto usa 85 % de DPI y se recomienda para Titan Unihertz, Classic Q25, Clicks Communicator y dispositivos similares."
        AppLanguage.KOREAN -> "이 휴대폰에 맞는 런처 배율을 선택하세요. 콤팩트 키보드 옵션은 85% DPI를 사용하며 Titan Unihertz, Classic Q25, Clicks Communicator 같은 기기에 권장됩니다."
    }
}

private fun nextDrawerFolderName(folders: List<DrawerFolderDefinition>): String {
    val existingNames = folders.map { it.name.lowercase(Locale.getDefault()) }.toSet()
    if (!existingNames.contains("folder")) return "Folder"

    var index = 2
    while (true) {
        val candidate = "Folder $index"
        if (!existingNames.contains(candidate.lowercase(Locale.getDefault()))) {
            return candidate
        }
        index += 1
    }
}

private fun buildDefaultDrawerFolders(
    context: Context,
    apps: List<LaunchableApp>,
): List<DrawerFolderDefinition> {
    val defaultSmsPackage = runCatching { Telephony.Sms.getDefaultSmsPackage(context) }.getOrNull()
    val neverFolderPackages = setOfNotNull(defaultSmsPackage, context.packageName)
    val assignedPackages = mutableSetOf<String>()

    fun matchesAny(value: String, keywords: List<String>): Boolean {
        return keywords.any { keyword -> value.contains(keyword) }
    }

    fun matchesApplicationCategory(app: LaunchableApp, category: Int?): Boolean {
        if (category == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            context.packageManager.getApplicationInfo(app.packageName, 0).category == category
        }.getOrDefault(false)
    }

    fun addFolder(
        name: String,
        iconId: String,
        packageKeywords: List<String>,
        labelKeywords: List<String>,
        exactPackages: Set<String> = emptySet(),
        applicationCategory: Int? = null,
    ): DrawerFolderDefinition? {
        val packages = apps
            .asSequence()
            .filterNot { app -> app.packageName in neverFolderPackages }
            .filterNot { app -> app.packageName in assignedPackages }
            .filter { app ->
                val packageName = app.packageName.lowercase(Locale.getDefault())
                val label = app.label.lowercase(Locale.getDefault())
                exactPackages.any { it.equals(app.packageName, ignoreCase = true) } ||
                    matchesApplicationCategory(app, applicationCategory) ||
                    matchesAny(packageName, packageKeywords) ||
                    matchesAny(label, labelKeywords)
            }
            .map { it.packageName }
            .distinct()
            .toList()

        if (packages.size < 2) return null
        assignedPackages += packages
        return DrawerFolderDefinition(
            name = name,
            packageNames = packages,
            iconId = iconId,
        )
    }

    return buildList {
        addFolder(
            name = "Instant Messaging",
            iconId = "im",
            exactPackages = setOf(
                "com.discord",
                "com.whatsapp",
                "org.telegram.messenger",
                "org.thoughtcrime.securesms",
                "com.facebook.orca",
                "com.microsoft.teams",
                "com.Slack",
                "com.google.android.apps.tachyon",
                "com.google.android.apps.meetings",
                "com.viber.voip",
                "jp.naver.line.android",
                "com.tencent.mm",
                "com.skype.raider",
            ),
            packageKeywords = listOf(
                "discord",
                "whatsapp",
                "telegram",
                "signal",
                "messenger",
                "teams",
                "slack",
                "snapchat",
                "imo",
                "imoim",
                "viber",
                "wechat",
                "skype",
                "meetings",
            ),
            labelKeywords = listOf(
                "discord",
                "whatsapp",
                "telegram",
                "signal",
                "messenger",
                "teams",
                "slack",
                "snapchat",
                "imo",
                "meet",
                "viber",
                "line",
                "wechat",
                "skype",
            ),
        )?.let { add(it) }
        addFolder(
            name = "Mail",
            iconId = "messages",
            exactPackages = setOf(
                "com.google.android.gm",
                "com.microsoft.office.outlook",
                "com.yahoo.mobile.client.android.mail",
                "ch.protonmail.android",
                "com.fastmail.app",
                "com.readdle.spark",
                "com.easilydo.mail",
                "com.android.email",
            ),
            packageKeywords = listOf(
                "mail",
                "outlook",
                "protonmail",
                "fastmail",
                "spark",
                "email",
            ),
            labelKeywords = listOf(
                "gmail",
                "mail",
                "outlook",
                "email",
                "inbox",
                "proton",
                "spark",
            ),
        )?.let { add(it) }
        addFolder(
            name = "Social",
            iconId = "social",
            exactPackages = setOf(
                "com.facebook.katana",
                "com.instagram.android",
                "com.reddit.frontpage",
                "com.twitter.android",
                "com.zhiliaoapp.musically",
                "com.tiktok",
                "com.linkedin.android",
                "app.bsky",
                "com.blueskyweb.app",
            ),
            packageKeywords = listOf(
                "facebook",
                "instagram",
                "threads",
                "reddit",
                "twitter",
                "tiktok",
                "linkedin",
                "bluesky",
                "bsky",
                "mastodon",
            ),
            labelKeywords = listOf(
                "facebook",
                "instagram",
                "threads",
                "reddit",
                "twitter",
                "tiktok",
                "linkedin",
                "bluesky",
                "mastodon",
            ),
        )?.let { add(it) }
        addFolder(
            name = "Games",
            iconId = "games",
            packageKeywords = listOf("game", "games", "roblox", "minecraft", "niantic", "pokemon", "steam"),
            labelKeywords = listOf("game", "games", "roblox", "minecraft", "pokemon", "steam"),
            applicationCategory = ApplicationInfo.CATEGORY_GAME,
        )?.let { add(it) }
        addFolder(
            name = "Media",
            iconId = "media",
            exactPackages = setOf(
                "com.spotify.music",
                "com.apple.android.music",
                "com.google.android.youtube",
                "com.google.android.apps.youtube.music",
                "com.google.android.apps.photos",
            ),
            packageKeywords = listOf(
                "music",
                "youtube",
                "video",
                "gallery",
                "photos",
                "podcast",
                "media",
                "netflix",
                "hulu",
                "spotify",
                "twitch",
                "disney",
                "hbomax",
                "vlc",
                "plex",
            ),
            labelKeywords = listOf(
                "music",
                "youtube",
                "video",
                "videos",
                "gallery",
                "photos",
                "podcast",
                "media",
                "netflix",
                "hulu",
                "spotify",
                "twitch",
                "disney",
                "vlc",
                "plex",
            ),
        )?.let { add(it) }
        addFolder(
            name = "Web",
            iconId = "browser",
            exactPackages = setOf(
                "com.android.chrome",
                "org.mozilla.firefox",
                "com.brave.browser",
                "com.opera.browser",
                "com.microsoft.emmx",
                "com.duckduckgo.mobile.android",
            ),
            packageKeywords = listOf("browser", "chrome", "firefox", "opera", "brave", "duckduckgo", "edge", "vivaldi"),
            labelKeywords = listOf("browser", "chrome", "firefox", "opera", "brave", "duckduckgo", "edge", "vivaldi"),
        )?.let { add(it) }
        addFolder(
            name = "Tools",
            iconId = "tools",
            exactPackages = setOf("com.android.settings", "com.android.deskclock", "com.google.android.deskclock"),
            packageKeywords = listOf(
                "settings",
                "calculator",
                "clock",
                "files",
                "documentsui",
                "downloads",
                "scanner",
                "authenticator",
                "password",
                "wallet",
                "memo",
                "notes",
            ),
            labelKeywords = listOf(
                "settings",
                "calculator",
                "clock",
                "files",
                "downloads",
                "scanner",
                "authenticator",
                "password",
                "wallet",
                "memo",
                "notes",
            ),
        )?.let { add(it) }
    }
}

private fun mergeDefaultDrawerFolders(
    currentFolders: List<DrawerFolderDefinition>,
    defaultFolders: List<DrawerFolderDefinition>,
    removedDefaultFolderApps: Set<String> = emptySet(),
): List<DrawerFolderDefinition> {
    if (defaultFolders.isEmpty()) return currentFolders

    val defaultFolderNames = defaultFolders
        .map { it.name.lowercase(Locale.getDefault()) }
        .toSet()
    val defaultPackageTargetByName = defaultFolders
        .flatMap { folder ->
            folder.packageNames.map { packageName ->
                packageName.lowercase(Locale.getDefault()) to folder.name.lowercase(Locale.getDefault())
            }
        }
        .toMap()
    val mergedFolders = currentFolders.toMutableList()
        .map { folder ->
            val normalizedFolderName = folder.name.lowercase(Locale.getDefault())
            if (normalizedFolderName !in defaultFolderNames) {
                folder
            } else {
                folder.copy(
                    packageNames = folder.packageNames.filter { packageName ->
                        val normalizedPackageName = packageName.lowercase(Locale.getDefault())
                        val removalKey = defaultDrawerFolderRemovalKey(normalizedFolderName, normalizedPackageName)
                        removalKey !in removedDefaultFolderApps &&
                            (
                                defaultPackageTargetByName[normalizedPackageName]
                                    ?.let { targetFolderName -> targetFolderName == normalizedFolderName } ?: true
                                )
                    },
                )
            }
        }
        .toMutableList()

    fun packageAssignedOutsideFolder(folderName: String, packageName: String): Boolean {
        return mergedFolders.any { folder ->
            !folder.name.equals(folderName, ignoreCase = true) &&
                folder.packageNames.any { it.equals(packageName, ignoreCase = true) }
        }
    }

    defaultFolders.forEach { defaultFolder ->
        val existingIndex = mergedFolders.indexOfFirst { folder ->
            folder.name.equals(defaultFolder.name, ignoreCase = true)
        }

        if (existingIndex >= 0) {
            val existingFolder = mergedFolders[existingIndex]
            val packages = (
                existingFolder.packageNames +
                    defaultFolder.packageNames.filterNot { packageName ->
                        packageAssignedOutsideFolder(existingFolder.name, packageName) ||
                            defaultDrawerFolderRemovalKey(existingFolder.name, packageName) in removedDefaultFolderApps
                    }
                )
                .distinctBy { it.lowercase(Locale.getDefault()) }

            mergedFolders[existingIndex] = existingFolder.copy(
                packageNames = packages,
                iconId = defaultFolder.iconId,
            )
        } else {
            val assignedPackages = mergedFolders
                .flatMap { it.packageNames }
                .map { it.lowercase(Locale.getDefault()) }
                .toSet()
            val packages = defaultFolder.packageNames
                .filterNot { it.lowercase(Locale.getDefault()) in assignedPackages }
                .filterNot { packageName ->
                    defaultDrawerFolderRemovalKey(defaultFolder.name, packageName) in removedDefaultFolderApps
                }
                .distinctBy { it.lowercase(Locale.getDefault()) }

            if (packages.size >= 2) {
                mergedFolders += defaultFolder.copy(packageNames = packages)
            }
        }
    }

    return mergedFolders
        .filter { it.name.isNotBlank() && it.packageNames.isNotEmpty() }
        .distinctBy { it.name.lowercase(Locale.getDefault()) }
        .sortedBy { it.name.lowercase(Locale.getDefault()) }
}

private fun defaultDrawerFolderRemovalKey(folderName: String, packageName: String): String {
    return "${folderName.trim().lowercase(Locale.getDefault())}|${packageName.trim().lowercase(Locale.getDefault())}"
}

private fun readDefaultDrawerFolderRemovals(context: Context): Set<String> {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getStringSet(DEFAULT_DRAWER_FOLDER_REMOVALS_KEY, emptySet())
        ?.mapNotNull { value -> value.trim().takeIf { it.isNotBlank() } }
        ?.toSet()
        ?: emptySet()
}

private fun writeDefaultDrawerFolderRemovals(context: Context, removals: Set<String>) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(DEFAULT_DRAWER_FOLDER_REMOVALS_KEY, removals)
        .apply()
}

private fun addDefaultDrawerFolderRemoval(context: Context, folderName: String, packageName: String) {
    if (folderName.trim().lowercase(Locale.getDefault()) !in DEFAULT_DRAWER_FOLDER_NAMES) return
    val updated = readDefaultDrawerFolderRemovals(context) +
        defaultDrawerFolderRemovalKey(folderName, packageName)
    writeDefaultDrawerFolderRemovals(context, updated)
}

private fun removeDefaultDrawerFolderRemoval(context: Context, folderName: String, packageName: String) {
    if (folderName.trim().lowercase(Locale.getDefault()) !in DEFAULT_DRAWER_FOLDER_NAMES) return
    val updated = readDefaultDrawerFolderRemovals(context) -
        defaultDrawerFolderRemovalKey(folderName, packageName)
    writeDefaultDrawerFolderRemovals(context, updated)
}

private fun nextDrawerPanelName(panels: List<DrawerPanelDefinition>): String {
    val existingNames = panels.map { it.name.lowercase(Locale.getDefault()) }.toSet()
    if (!existingNames.contains("panel")) return "Panel"

    var index = 2
    while (true) {
        val candidate = "Panel $index"
        if (!existingNames.contains(candidate.lowercase(Locale.getDefault()))) {
            return candidate
        }
        index += 1
    }
}

private fun isReservedDrawerPanelName(name: String): Boolean {
    val normalized = name.trim()
    return TrayCategory.entries.any { category ->
        AppLanguage.entries.any { language ->
            category.label(language).equals(normalized, ignoreCase = true)
        }
    }
}

private fun readDefaultDrawerFoldersSeeded(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(DEFAULT_DRAWER_FOLDERS_SEEDED_KEY, false)
}

private fun writeDefaultDrawerFoldersSeeded(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(DEFAULT_DRAWER_FOLDERS_SEEDED_KEY, value)
        .apply()
}

private fun readDefaultDrawerFoldersMerged(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(DEFAULT_DRAWER_FOLDERS_MERGED_KEY, false)
}

private fun writeDefaultDrawerFoldersMerged(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(DEFAULT_DRAWER_FOLDERS_MERGED_KEY, value)
        .apply()
}

private fun readDrawerFolders(context: Context): List<DrawerFolderDefinition> {
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(DRAWER_FOLDERS_KEY, null)
        ?: return emptyList()

    return runCatching {
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val name = item.optString("name").trim().take(28)
                if (name.isBlank()) continue
                val packageArray = item.optJSONArray("packages") ?: JSONArray()
                val packages = buildList {
                    for (packageIndex in 0 until packageArray.length()) {
                        val packageName = packageArray.optString(packageIndex).orEmpty().trim()
                        if (packageName.isNotBlank() && !contains(packageName)) {
                            add(packageName)
                        }
                    }
                }
                add(
                    DrawerFolderDefinition(
                        name = name,
                        packageNames = packages,
                        iconId = drawerFolderIconOption(item.optString("iconId", DEFAULT_DRAWER_FOLDER_ICON_ID)).id,
                    ),
                )
            }
        }.distinctBy { it.name.lowercase(Locale.getDefault()) }
    }.getOrDefault(emptyList())
}

private fun writeDrawerFolders(context: Context, folders: List<DrawerFolderDefinition>) {
    val array = JSONArray()
    folders
        .filter { it.name.isNotBlank() }
        .distinctBy { it.name.lowercase(Locale.getDefault()) }
        .sortedBy { it.name.lowercase(Locale.getDefault()) }
        .forEach { folder ->
            val packageArray = JSONArray()
            folder.packageNames
                .filter { it.isNotBlank() }
                .distinct()
                .forEach(packageArray::put)

            array.put(
                JSONObject()
                    .put("name", folder.name.trim().take(28))
                    .put("iconId", drawerFolderIconOption(folder.iconId).id)
                    .put("packages", packageArray),
            )
        }

    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(DRAWER_FOLDERS_KEY, array.toString())
        .apply()
}

private fun readDrawerPanels(context: Context): List<DrawerPanelDefinition> {
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(DRAWER_PANELS_KEY, null)
        ?: return emptyList()

    return runCatching {
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val name = item.optString("name").trim().take(20)
                if (name.isBlank()) continue
                val packageArray = item.optJSONArray("packages") ?: JSONArray()
                val packages = buildList {
                    for (packageIndex in 0 until packageArray.length()) {
                        val packageName = packageArray.optString(packageIndex).orEmpty().trim()
                        if (packageName.isNotBlank() && !contains(packageName)) {
                            add(packageName)
                        }
                    }
                }
                add(
                    DrawerPanelDefinition(
                        name = name,
                        packageNames = packages,
                        hidden = item.optBoolean("hidden", false),
                    ),
                )
            }
        }.distinctBy { it.name.lowercase(Locale.getDefault()) }
    }.getOrDefault(emptyList())
}

private fun writeDrawerPanels(context: Context, panels: List<DrawerPanelDefinition>) {
    val array = JSONArray()
    panels
        .filter { it.name.isNotBlank() }
        .distinctBy { it.name.lowercase(Locale.getDefault()) }
        .forEach { panel ->
            val packageArray = JSONArray()
            panel.packageNames
                .filter { it.isNotBlank() }
                .distinct()
                .forEach(packageArray::put)

            array.put(
                JSONObject()
                    .put("name", panel.name.trim().take(20))
                    .put("packages", packageArray)
                    .put("hidden", panel.hidden),
            )
        }

    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(DRAWER_PANELS_KEY, array.toString())
        .apply()
}

private fun readSystemFontOptions(): List<SystemFontOption> {
    val fontExtensions = setOf("ttf", "otf", "ttc", "otc")
    val fontDirs = listOf(
        "/system/fonts",
        "/product/fonts",
        "/system_ext/fonts",
        "/vendor/fonts",
    )

    return fontDirs
        .asSequence()
        .map(::File)
        .filter { it.exists() && it.isDirectory }
        .flatMap { directory ->
            directory.listFiles().orEmpty().asSequence()
        }
        .filter { file ->
            file.isFile &&
                file.canRead() &&
                fontExtensions.contains(file.extension.lowercase(Locale.getDefault()))
        }
        .map { file ->
            SystemFontOption(
                label = readableSystemFontName(file),
                path = file.absolutePath,
            )
        }
        .distinctBy { it.path }
        .sortedWith(compareBy<SystemFontOption> { it.label.lowercase(Locale.getDefault()) }.thenBy { it.path })
        .toList()
}

private fun readableSystemFontName(file: File): String {
    return file.nameWithoutExtension
        .replace(Regex("([a-z])([A-Z])"), "$1 $2")
        .replace('_', ' ')
        .replace('-', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
        .ifBlank { file.nameWithoutExtension }
}

private fun loadSystemFontFamily(path: String): FontFamily? {
    return runCatching {
        val typeface = AndroidTypeface.createFromFile(path)
        FontFamily(typeface)
    }.getOrNull()
}

@Composable
@SuppressLint("MissingPermission")
private fun rememberSystemWallpaperBitmap(
    context: Context,
    enabled: Boolean,
    refreshKey: Int,
): State<Bitmap?> {
    return produceState<Bitmap?>(
        initialValue = null,
        context,
        enabled,
        refreshKey,
    ) {
        if (!enabled) {
            value = null
            return@produceState
        }

        value = withContext(Dispatchers.IO) {
            runCatching {
                val wallpaperManager = WallpaperManager.getInstance(context)
                val displayMetrics = context.resources.displayMetrics
                val targetWidth = displayMetrics.widthPixels.coerceAtLeast(1)
                val targetHeight = displayMetrics.heightPixels.coerceAtLeast(1)
                wallpaperManager.drawable?.toBitmap(width = targetWidth, height = targetHeight)
            }.getOrNull()
        }
    }
}

private fun readKeyboardHoldShortcutsEnabledSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_KEYBOARD_HOLD_SHORTCUTS_ENABLED_KEY, false)
}

private fun writeKeyboardHoldShortcutsEnabledSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_KEYBOARD_HOLD_SHORTCUTS_ENABLED_KEY, value)
        .apply()
}

private fun readWalkthroughCompletedSetting(context: Context): Boolean {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getBoolean(SETTINGS_WALKTHROUGH_COMPLETED_KEY, false)
}

private fun writeWalkthroughCompletedSetting(context: Context, value: Boolean) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(SETTINGS_WALKTHROUGH_COMPLETED_KEY, value)
        .apply()
}

private fun readCustomIconMap(context: Context): Map<String, String> {
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(CUSTOM_ICON_MAP_KEY, null)
        ?: return emptyMap()

    return runCatching {
        val json = JSONObject(raw)
        buildMap {
            json.keys().forEach { pkg ->
                val uri = json.optString(pkg).orEmpty()
                if (pkg.isNotBlank() && uri.isNotBlank()) put(pkg, uri)
            }
        }
    }.getOrDefault(emptyMap())
}

private fun writeCustomIconMap(context: Context, map: Map<String, String>) {
    val json = JSONObject()
    map.forEach { (pkg, uri) ->
        if (pkg.isNotBlank() && uri.isNotBlank()) {
            json.put(pkg, uri)
        }
    }
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(CUSTOM_ICON_MAP_KEY, json.toString())
        .apply()
}

private fun readManualWorkPackages(context: Context): Set<String> {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getStringSet(MANUAL_WORK_PACKAGES_KEY, emptySet())
        .orEmpty()
        .filter { it.isNotBlank() }
        .toSet()
}

private fun writeManualWorkPackages(context: Context, packages: Set<String>) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(MANUAL_WORK_PACKAGES_KEY, packages.filter { it.isNotBlank() }.toSet())
        .apply()
}

private fun readDrawerAppOrder(context: Context): List<String> {
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(DRAWER_APP_ORDER_KEY, null)
        ?: return emptyList()

    return runCatching {
        val json = JSONArray(raw)
        buildList {
            for (index in 0 until json.length()) {
                val packageName = json.optString(index).orEmpty()
                if (packageName.isNotBlank()) add(packageName)
            }
        }.distinct()
    }.getOrDefault(emptyList())
}

private fun writeDrawerAppOrder(context: Context, packages: List<String>) {
    val json = JSONArray()
    packages
        .filter { it.isNotBlank() }
        .distinct()
        .forEach(json::put)

    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(DRAWER_APP_ORDER_KEY, json.toString())
        .apply()
}

private fun readPinnedAppOrder(context: Context, key: String): List<String>? {
    val prefs = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
    if (!prefs.contains(key)) return null

    val raw = prefs.getString(key, null) ?: return emptyList()

    return runCatching {
        val json = JSONArray(raw)
        buildList {
            for (index in 0 until json.length()) {
                val value = json.optString(index).orEmpty()
                if (value.isNotBlank()) add(value)
            }
        }.distinct()
    }.getOrDefault(emptyList())
}

private fun writePinnedAppOrder(context: Context, key: String, values: List<String>) {
    val json = JSONArray()
    values
        .filter { it.isNotBlank() }
        .distinct()
        .forEach(json::put)

    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(key, json.toString())
        .apply()
}

private fun readPinnedAllAppOrder(context: Context): List<String>? {
    return readPinnedAppOrder(context, PINNED_ALL_APP_ORDER_KEY)
        ?: readPinnedAppOrder(context, DRAWER_PINNED_APP_ORDER_KEY)
}

private fun writePinnedAllAppOrder(context: Context, values: List<String>) {
    writePinnedAppOrder(context, PINNED_ALL_APP_ORDER_KEY, values)
}

private fun readPinnedFavoritesAppOrder(context: Context): List<String>? {
    return readPinnedAppOrder(context, PINNED_FAVORITES_APP_ORDER_KEY)
}

private fun writePinnedFavoritesAppOrder(context: Context, values: List<String>) {
    writePinnedAppOrder(context, PINNED_FAVORITES_APP_ORDER_KEY, values)
}

private fun readPinnedRecentAppOrder(context: Context): List<String>? {
    return readPinnedAppOrder(context, PINNED_RECENT_APP_ORDER_KEY)
}

private fun writePinnedRecentAppOrder(context: Context, values: List<String>) {
    writePinnedAppOrder(context, PINNED_RECENT_APP_ORDER_KEY, values)
}

private fun readPinnedWorkAppOrder(context: Context): List<String>? {
    return readPinnedAppOrder(context, PINNED_WORK_APP_ORDER_KEY)
}

private fun writePinnedWorkAppOrder(context: Context, values: List<String>) {
    writePinnedAppOrder(context, PINNED_WORK_APP_ORDER_KEY, values)
}

private fun readKeyboardHoldShortcutMap(context: Context): Map<Char, String> {
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(KEYBOARD_HOLD_SHORTCUTS_MAP_KEY, null)
        ?: return emptyMap()

    return runCatching {
        val json = JSONObject(raw)
        buildMap {
            json.keys().forEach { key ->
                val letter = key.lowercase(Locale.getDefault()).firstOrNull()
                val packageName = json.optString(key).orEmpty()
                if (letter != null && letter in 'a'..'z' && packageName.isNotBlank()) {
                    put(letter, packageName)
                }
            }
        }
    }.getOrDefault(emptyMap())
}

private fun writeKeyboardHoldShortcutMap(context: Context, map: Map<Char, String>) {
    val json = JSONObject()
    map.toSortedMap().forEach { (letter, packageName) ->
        if (letter in 'a'..'z' && packageName.isNotBlank()) {
            json.put(letter.toString(), packageName)
        }
    }
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEYBOARD_HOLD_SHORTCUTS_MAP_KEY, json.toString())
        .apply()
}

private fun drawerPanelIdForName(name: String): String {
    return "panel:custom:${normalizeIconKey(name)}"
}

private fun builtInDrawerPanelSpec(category: TrayCategory, language: AppLanguage): DrawerPanelSpec {
    return DrawerPanelSpec(
        id = when (category) {
            TrayCategory.FAVORITES -> FAVORITES_PANEL_ID
            TrayCategory.ALL -> ALL_PANEL_ID
            TrayCategory.RECENT -> RECENT_PANEL_ID
            TrayCategory.WORK -> WORK_PANEL_ID
        },
        label = category.label(language),
        builtInCategory = category,
    )
}

private fun DrawerPanelDefinition.toDrawerPanelSpec(): DrawerPanelSpec {
    return DrawerPanelSpec(
        id = drawerPanelIdForName(name),
        label = name,
        builtInCategory = null,
        packageNames = packageNames,
    )
}

private fun drawerPanelEmptyMessage(panel: DrawerPanelSpec, language: AppLanguage): String {
    return when (panel.builtInCategory) {
        TrayCategory.FAVORITES -> when (language) {
            AppLanguage.ENGLISH -> "No apps currently set as a favorite"
            AppLanguage.FRENCH -> "Aucune app n'est actuellement en favori"
            AppLanguage.GERMAN -> "Derzeit sind keine Apps als Favorit gesetzt"
            AppLanguage.DUTCH -> "Er zijn nu geen apps als favoriet ingesteld"
            AppLanguage.ITALIAN -> "Nessuna app e attualmente impostata come preferita"
            AppLanguage.SPANISH -> "No hay apps marcadas como favoritas ahora mismo"
            AppLanguage.KOREAN -> "현재 즐겨찾기로 설정된 앱이 없습니다"
        }
        TrayCategory.RECENT -> when (language) {
            AppLanguage.ENGLISH -> "Recent apps will show here"
            AppLanguage.FRENCH -> "Les apps recentes apparaitront ici"
            AppLanguage.GERMAN -> "Zuletzt verwendete Apps werden hier angezeigt"
            AppLanguage.DUTCH -> "Recente apps verschijnen hier"
            AppLanguage.ITALIAN -> "Le app recenti compariranno qui"
            AppLanguage.SPANISH -> "Las apps recientes apareceran aqui"
            AppLanguage.KOREAN -> "최근 앱이 여기에 표시됩니다"
        }
        TrayCategory.WORK -> when (language) {
            AppLanguage.ENGLISH -> "No work apps found"
            AppLanguage.FRENCH -> "Aucune app de travail trouvee"
            AppLanguage.GERMAN -> "Keine Arbeits-Apps gefunden"
            AppLanguage.DUTCH -> "Geen werkapps gevonden"
            AppLanguage.ITALIAN -> "Nessuna app di lavoro trovata"
            AppLanguage.SPANISH -> "No se encontraron apps de trabajo"
            AppLanguage.KOREAN -> "업무 앱을 찾지 못했습니다"
        }
        TrayCategory.ALL -> ""
        null -> when (language) {
            AppLanguage.ENGLISH -> "No apps in this panel yet"
            AppLanguage.FRENCH -> "Aucune app dans ce panneau pour l'instant"
            AppLanguage.GERMAN -> "Noch keine Apps in diesem Bereich"
            AppLanguage.DUTCH -> "Nog geen apps in dit paneel"
            AppLanguage.ITALIAN -> "Nessuna app in questo pannello per ora"
            AppLanguage.SPANISH -> "Todavia no hay apps en este panel"
            AppLanguage.KOREAN -> "이 패널에는 아직 앱이 없습니다"
        }
    }
}

private fun hiddenDrawerSwipeHintLabel(language: AppLanguage): String {
    return when (language) {
        AppLanguage.ENGLISH -> "Swipe up to open"
        AppLanguage.FRENCH -> "Glissez vers le haut pour ouvrir"
        AppLanguage.GERMAN -> "Zum Offnen nach oben wischen"
        AppLanguage.DUTCH -> "Veeg omhoog om te openen"
        AppLanguage.ITALIAN -> "Scorri verso l'alto per aprire"
        AppLanguage.SPANISH -> "Desliza hacia arriba para abrir"
        AppLanguage.KOREAN -> "위로 밀어 열기"
    }
}

private fun TrayCategory.label(language: AppLanguage = AppLanguage.ENGLISH): String {
    return when (this) {
        TrayCategory.FAVORITES -> when (language) {
            AppLanguage.ENGLISH -> "Favorites"
            AppLanguage.FRENCH -> "Favoris"
            AppLanguage.GERMAN -> "Favoriten"
            AppLanguage.DUTCH -> "Favorieten"
            AppLanguage.ITALIAN -> "Preferiti"
            AppLanguage.SPANISH -> "Favoritos"
            AppLanguage.KOREAN -> "즐겨찾기"
        }
        TrayCategory.ALL -> when (language) {
            AppLanguage.ENGLISH -> "All"
            AppLanguage.FRENCH -> "Tout"
            AppLanguage.GERMAN -> "Alle"
            AppLanguage.DUTCH -> "Alles"
            AppLanguage.ITALIAN -> "Tutte"
            AppLanguage.SPANISH -> "Todo"
            AppLanguage.KOREAN -> "전체"
        }
        TrayCategory.RECENT -> when (language) {
            AppLanguage.ENGLISH -> "Recent"
            AppLanguage.FRENCH -> "Recent"
            AppLanguage.GERMAN -> "Zuletzt"
            AppLanguage.DUTCH -> "Recent"
            AppLanguage.ITALIAN -> "Recenti"
            AppLanguage.SPANISH -> "Recientes"
            AppLanguage.KOREAN -> "최근"
        }
        TrayCategory.WORK -> when (language) {
            AppLanguage.ENGLISH -> "Work"
            AppLanguage.FRENCH -> "Travail"
            AppLanguage.GERMAN -> "Arbeit"
            AppLanguage.DUTCH -> "Werk"
            AppLanguage.ITALIAN -> "Lavoro"
            AppLanguage.SPANISH -> "Trabajo"
            AppLanguage.KOREAN -> "업무"
        }
    }
}

private fun orderAppsForDrawer(
    apps: List<LaunchableApp>,
    savedOrder: List<String>,
    defaultLeadingPackages: List<String>,
): List<LaunchableApp> {
    if (apps.isEmpty()) return emptyList()

    val appsByPackage = apps.associateBy { it.packageName }
    val baseOrder = if (savedOrder.isNotEmpty()) savedOrder else defaultLeadingPackages

    val orderedPackages = buildList {
        baseOrder.forEach { packageName ->
            if (appsByPackage.containsKey(packageName) && !contains(packageName)) {
                add(packageName)
            }
        }
        apps.forEach { app ->
            if (!contains(app.packageName)) {
                add(app.packageName)
            }
        }
    }

    return orderedPackages.mapNotNull { appsByPackage[it] }
}

private fun reorderDrawerPackages(
    packages: List<String>,
    movingPackage: String,
    targetPackage: String,
): List<String> {
    if (movingPackage == targetPackage) return packages

    val updated = packages.toMutableList()
    val movingIndex = updated.indexOf(movingPackage)
    val targetIndex = updated.indexOf(targetPackage)
    if (movingIndex < 0 || targetIndex < 0) return packages

    updated.removeAt(movingIndex)
    val adjustedTargetIndex = updated.indexOf(targetPackage).coerceAtLeast(0)
    updated.add(adjustedTargetIndex, movingPackage)
    return updated
}

private fun orderAppsByPinnedKeys(
    apps: List<LaunchableApp>,
    pinnedKeys: List<String>,
    keySelector: (LaunchableApp) -> String,
): List<LaunchableApp> {
    if (apps.isEmpty()) return emptyList()
    if (pinnedKeys.isEmpty()) return apps

    val appsByKey = apps.associateBy(keySelector)
    val pinnedKeySet = pinnedKeys.toSet()

    return buildList {
        pinnedKeys.forEach { key ->
            appsByKey[key]?.let(::add)
        }
        apps.forEach { app ->
            if (!pinnedKeySet.contains(keySelector(app))) {
                add(app)
            }
        }
    }
}

private fun readPinnedNotificationKeys(context: Context): Set<String> {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getStringSet(HUB_PINNED_KEYS, emptySet())
        .orEmpty()
}

private fun writePinnedNotificationKeys(context: Context, keys: Set<String>) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(HUB_PINNED_KEYS, keys)
        .apply()
}

private fun readSnoozedNotifications(context: Context): List<SnoozedNotification> {
    val raw = context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getString(HUB_SNOOZED_ITEMS, null)
        ?: return emptyList()

    return runCatching {
        val array = JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(
                    SnoozedNotification(
                        key = item.optString("key"),
                        packageName = item.optString("packageName"),
                        appName = item.optString("appName"),
                        title = item.optString("title"),
                        text = item.optString("text"),
                        untilAt = item.optLong("untilAt"),
                    ),
                )
            }
        }.filter { it.key.isNotBlank() }
    }.getOrDefault(emptyList())
}

private fun writeSnoozedNotifications(context: Context, items: List<SnoozedNotification>) {
    val array = JSONArray()
    items.forEach { item ->
        array.put(
            JSONObject()
                .put("key", item.key)
                .put("packageName", item.packageName)
                .put("appName", item.appName)
                .put("title", item.title)
                .put("text", item.text)
                .put("untilAt", item.untilAt),
        )
    }

    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(HUB_SNOOZED_ITEMS, array.toString())
        .apply()
}

private fun durationUntilTonight(): Long {
    val now = LocalDateTime.now()
    val tonight = now.with(LocalTime.of(20, 0))
    val target = if (now.isBefore(tonight)) tonight else tonight.plusDays(1)
    val millis = java.time.Duration.between(now, target).toMillis()
    return millis.coerceAtLeast(15 * 60 * 1000L)
}

private fun openAppNotificationSettings(context: Context, packageName: String) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    runCatching { context.startActivity(intent) }
        .onFailure {
            Toast.makeText(context, "App notification settings unavailable", Toast.LENGTH_SHORT).show()
        }
}

private fun openNotificationChannelSettings(context: Context, packageName: String, channelId: String?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !channelId.isNullOrBlank()) {
        val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching { context.startActivity(intent) }
            .onFailure {
                openAppNotificationSettings(context, packageName)
            }
        return
    }

    openAppNotificationSettings(context, packageName)
}

private fun isNotificationAccessGranted(context: Context): Boolean {
    val enabledListeners = Settings.Secure.getString(
        context.contentResolver,
        "enabled_notification_listeners",
    ) ?: return false

    val expected = ComponentName(context, LauncherNotificationListenerService::class.java)

    return enabledListeners.split(':').any { flattened ->
        val component = ComponentName.unflattenFromString(flattened)
        component?.packageName == expected.packageName && component.className == expected.className
    }
}

private fun readAppVersionName(context: Context): String {
    return runCatching {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        packageInfo.versionName ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toString()
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toString()
        }
    }.getOrDefault("Unknown")
}

private fun readAppVersionCode(context: Context): Int {
    return runCatching {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode
        }
    }.getOrDefault(0)
}

private fun formatAppVersionLabel(
    versionName: String,
    versionCode: Int,
): String {
    return if (versionCode > 0) {
        "$versionName (Build $versionCode)"
    } else {
        versionName
    }
}

private fun readLastSeenReleaseNotesVersionCode(context: Context): Int {
    return context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .getInt(SETTINGS_LAST_SEEN_RELEASE_NOTES_VERSION_CODE_KEY, 0)
        .coerceAtLeast(0)
}

private fun writeLastSeenReleaseNotesVersionCode(context: Context, value: Int) {
    context.getSharedPreferences(HUB_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putInt(SETTINGS_LAST_SEEN_RELEASE_NOTES_VERSION_CODE_KEY, value.coerceAtLeast(0))
        .apply()
}

private fun fetchReleaseNotesFromFirebase(
    appVersionCode: Int,
    appVersionName: String,
    onComplete: (Result<ReleaseNotesEntry?>) -> Unit,
) {
    val firestore = FirebaseFirestore.getInstance()
    val collection = firestore.collection("releaseNotes")

    fun completeFromDocument(
        document: DocumentSnapshot,
        allowVersionNameFallback: Boolean,
    ) {
        val parsed = parseReleaseNotesDocument(document, appVersionName)
        if (parsed != null) {
            onComplete(Result.success(parsed))
            return
        }

        if (!allowVersionNameFallback || appVersionName == document.id) {
            onComplete(Result.success(null))
            return
        }

        collection.document(appVersionName)
            .get()
            .addOnSuccessListener { namedDocument ->
                onComplete(Result.success(parseReleaseNotesDocument(namedDocument, appVersionName)))
            }
            .addOnFailureListener { error ->
                FirebaseCrashlytics.getInstance().recordException(error)
                onComplete(Result.failure(error))
            }
    }

    collection.document(appVersionCode.toString())
        .get()
        .addOnSuccessListener { document ->
            completeFromDocument(document, allowVersionNameFallback = true)
        }
        .addOnFailureListener { error ->
            FirebaseCrashlytics.getInstance().recordException(error)
            onComplete(Result.failure(error))
        }
}

private fun parseReleaseNotesDocument(
    document: DocumentSnapshot,
    fallbackVersionName: String,
): ReleaseNotesEntry? {
    if (!document.exists()) return null

    val title = document.getString("title")
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: "What's New"
    val versionName = sequenceOf("versionName", "version", "appVersion")
        .mapNotNull { field ->
            document.getString(field)?.trim()?.takeIf { it.isNotBlank() }
        }
        .firstOrNull()
        ?: fallbackVersionName
    val summary = sequenceOf("summary", "subtitle", "overview")
        .mapNotNull { field ->
            document.getString(field)?.trim()?.takeIf { it.isNotBlank() }
        }
        .firstOrNull()
    val body = extractReleaseNotesBody(document)
    if (body.isBlank()) return null

    val publishedLabel = sequenceOf("publishedLabel", "publishedAtLabel", "dateLabel")
        .mapNotNull { field ->
            document.getString(field)?.trim()?.takeIf { it.isNotBlank() }
        }
        .firstOrNull()
    val versionCode = document.getLong("versionCode")?.toInt()

    return ReleaseNotesEntry(
        versionCode = versionCode,
        versionName = versionName,
        title = title,
        summary = summary,
        body = body,
        publishedLabel = publishedLabel,
    )
}

private fun extractReleaseNotesBody(document: DocumentSnapshot): String {
    val textBody = sequenceOf("body", "notes", "message", "changes")
        .mapNotNull { field ->
            document.getString(field)?.trim()?.takeIf { it.isNotBlank() }
        }
        .firstOrNull()
    if (textBody != null) {
        return textBody
    }

    val listBody = sequenceOf("highlights", "items", "bullets")
        .mapNotNull { field ->
            (document.get(field) as? List<*>)
                ?.mapNotNull { item ->
                    (item as? String)?.trim()?.takeIf { it.isNotBlank() }
                }
                ?.takeIf { it.isNotEmpty() }
        }
        .firstOrNull()

    return listBody
        ?.joinToString(separator = "\n") { item -> "\u2022 $item" }
        .orEmpty()
}

private fun mapReleaseNotesErrorToMessage(error: Throwable): String {
    return when (error) {
        is FirebaseFirestoreException -> when (error.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Release notes are blocked by Firebase rules right now."
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Release notes are unavailable right now. Check your connection and try again."
            else -> error.message ?: "Unable to load release notes right now."
        }
        else -> error.message ?: "Unable to load release notes right now."
    }
}

private fun configureFirebaseDeviceReporting(context: Context) {
    runCatching {
        FirebaseCrashlytics.getInstance().apply {
            setCustomKey("device_make", Build.MANUFACTURER.orEmpty())
            setCustomKey("device_model", Build.MODEL.orEmpty())
            setCustomKey("android_version", Build.VERSION.RELEASE.orEmpty())
            setCustomKey("android_sdk", Build.VERSION.SDK_INT)
            setCustomKey("app_version", readAppVersionName(context))
            setCustomKey("app_package", context.packageName)
        }
    }
}

private fun submitFeedbackToFirebase(
    context: Context,
    email: String,
    category: FeedbackCategory,
    notes: String,
    appVersionName: String,
    onComplete: (Result<Unit>) -> Unit,
) {
    val firestore = FirebaseFirestore.getInstance()

    fun writeFeedback(uid: String) {
        FirebaseInstallations.getInstance().id
            .addOnSuccessListener { installationId ->
                val payload = hashMapOf<String, Any>(
                    "email" to email,
                    "category" to category.key,
                    "categoryLabel" to category.label,
                    "message" to notes, // Keep `message` for strict Firestore rules
                    "notes" to notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "deviceMake" to Build.MANUFACTURER.orEmpty(),
                    "deviceModel" to Build.MODEL.orEmpty(),
                    "androidVersion" to Build.VERSION.RELEASE.orEmpty(),
                    "androidSdk" to Build.VERSION.SDK_INT,
                    "appVersion" to appVersionName,
                    "packageName" to context.packageName,
                    "installationId" to installationId,
                    "uid" to uid,
                )

                firestore.collection("feedback")
                    .add(payload)
                    .addOnSuccessListener {
                        FirebaseAnalytics.getInstance(context).logEvent(
                            "feedback_submitted",
                            Bundle().apply {
                                putString("category", category.key)
                                putString("app_version", appVersionName)
                            },
                        )
                        FirebaseCrashlytics.getInstance().log("Feedback submitted: ${category.key}")
                        onComplete(Result.success(Unit))
                    }
                    .addOnFailureListener { error ->
                        FirebaseCrashlytics.getInstance().recordException(error)
                        onComplete(Result.failure(error))
                    }
            }
            .addOnFailureListener {
                val payload = hashMapOf<String, Any>(
                    "email" to email,
                    "category" to category.key,
                    "categoryLabel" to category.label,
                    "message" to notes, // Keep `message` for strict Firestore rules
                    "notes" to notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "deviceMake" to Build.MANUFACTURER.orEmpty(),
                    "deviceModel" to Build.MODEL.orEmpty(),
                    "androidVersion" to Build.VERSION.RELEASE.orEmpty(),
                    "androidSdk" to Build.VERSION.SDK_INT,
                    "appVersion" to appVersionName,
                    "packageName" to context.packageName,
                    "installationId" to "",
                    "uid" to uid,
                )

                firestore.collection("feedback")
                    .add(payload)
                    .addOnSuccessListener { onComplete(Result.success(Unit)) }
                    .addOnFailureListener { error ->
                        FirebaseCrashlytics.getInstance().recordException(error)
                        onComplete(Result.failure(error))
                    }
            }
    }

    writeFeedback(uid = "")
}

private fun mapFeedbackErrorToMessage(error: Throwable): String {
    return when (error) {
        is FirebaseFirestoreException -> when (error.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Feedback blocked by Firebase rules. Allow create access on the feedback collection."
            else -> error.message ?: "Unable to submit feedback right now"
        }
        else -> error.message ?: "Unable to submit feedback right now"
    }
}

@Composable
private fun CustomIconPickerDialog(
    app: LaunchableApp,
    bundledIconPacks: List<BundledIconPack>,
    installedIconPacks: List<InstalledIconPack>,
    importedIconPack: ImportedIconPack?,
    selectedIconUri: String?,
    onDismiss: () -> Unit,
    onSelectIcon: (String) -> Unit,
    onResetIcon: () -> Unit,
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val iconItems by produceState<List<IconPackPickerIcon>?>(null, bundledIconPacks, installedIconPacks, importedIconPack) {
        value = withContext(Dispatchers.IO) {
            buildIconPackPickerIcons(
                context = context,
                bundledIconPacks = bundledIconPacks,
                installedIconPacks = installedIconPacks,
                importedIconPack = importedIconPack,
            )
        }
    }
    val normalizedQuery = remember(query) { query.trim().lowercase(Locale.getDefault()) }
    val filteredItems = remember(iconItems, normalizedQuery) {
        val items = iconItems.orEmpty()
        if (normalizedQuery.isBlank()) {
            items
        } else {
            items.filter { item ->
                item.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    item.packLabel.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = GLASS_DIALOG_COLOR,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Set Custom Icon",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = app.label,
                            color = Color.White.copy(alpha = 0.66f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!selectedIconUri.isNullOrBlank()) {
                        TextButton(onClick = onResetIcon) {
                            Text("Reset")
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CLASSIC_MUTED_TEXT)
                    },
                    placeholder = {
                        Text("Search icon packs", color = CLASSIC_SECONDARY_TEXT)
                    },
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0A111C).copy(alpha = 0.96f),
                        unfocusedContainerColor = Color(0xFF0A111C).copy(alpha = 0.88f),
                        focusedBorderColor = CLASSIC_ACCENT.copy(alpha = 0.45f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = CLASSIC_ACCENT,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )

                when {
                    iconItems == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Loading icons...", color = Color.White.copy(alpha = 0.72f))
                        }
                    }
                    filteredItems.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("No icons found", color = Color.White.copy(alpha = 0.72f))
                        }
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(72.dp),
                            contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            gridItems(filteredItems, key = { it.key }) { item ->
                                IconPackPickerTile(
                                    item = item,
                                    selected = item.uri == selectedIconUri,
                                    onClick = { onSelectIcon(item.uri) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconPackPickerTile(
    item: IconPackPickerIcon,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bitmap = rememberIconUriBitmap(item.uri)

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = if (selected) CLASSIC_ACCENT.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.10f)),
                )
            }
        }
        Text(
            text = item.label,
            color = Color.White.copy(alpha = 0.80f),
            fontSize = 9.sp,
            lineHeight = 10.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp),
        )
    }
}

@Composable
private fun rememberIconUriBitmap(uriText: String): androidx.compose.ui.graphics.ImageBitmap? {
    val context = LocalContext.current
    val reloadToken = APP_ICON_RELOAD_GENERATION.intValue
    val cacheKey = "picker:$uriText:$reloadToken"
    val cached = remember(cacheKey) { APP_ICON_CACHE.get(cacheKey) }

    return produceState(
        initialValue = cached,
        key1 = cacheKey,
    ) {
        if (value != null) return@produceState
        val loaded = withContext(Dispatchers.IO) {
            loadIconUriBitmap(context, uriText, sizePx = 96, insetPx = 4)
        }
        if (loaded != null) {
            APP_ICON_CACHE.put(cacheKey, loaded)
            value = loaded
        }
    }.value
}

@Composable
private fun AppContextMenuDialog(
    app: LaunchableApp,
    isFavorite: Boolean,
    isMovedToWork: Boolean,
    isPinnedToTop: Boolean,
    allowRearrange: Boolean,
    allowFavorite: Boolean,
    allowHiddenToggle: Boolean,
    allowCustomIcon: Boolean,
    allowUninstall: Boolean,
    allowWorkToggle: Boolean,
    allowPinToTop: Boolean,
    isHidden: Boolean,
    hasCustomIcon: Boolean,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onAppInfo: () -> Unit,
    onRearrange: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onSetCustomIcon: () -> Unit,
    onResetCustomIcon: () -> Unit,
    onToggleWork: () -> Unit,
    onTogglePinToTop: () -> Unit,
    onUninstall: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = app.label) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ActionRow("Open", Icons.Default.OpenInNew, onLaunch)
                ActionRow("App Info", Icons.Default.Info, onAppInfo)
                if (allowRearrange) {
                    ActionRow("Re-arrange", Icons.Default.DragHandle, onRearrange)
                }
                if (app.isWorkProfile) {
                    Text(
                        text = "Work profile app",
                        color = Color.White.copy(alpha = 0.66f),
                        fontSize = 12.sp,
                    )
                }
                if (allowFavorite) {
                    ActionRow(
                        if (isFavorite) "Remove Favorite" else "Add Favorite",
                        if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        onToggleFavorite,
                    )
                }
                if (allowPinToTop) {
                    ActionRow(
                        if (isPinnedToTop) "Unpin from Top" else "Pin to Top",
                        if (isPinnedToTop) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        onTogglePinToTop,
                    )
                }
                if (allowHiddenToggle) {
                    ActionRow(
                        if (isHidden) "Unhide App" else "Hide App",
                        if (isHidden) Icons.Default.Info else Icons.Default.Delete,
                        onToggleHidden,
                    )
                }
                if (allowWorkToggle) {
                    ActionRow(
                        if (isMovedToWork) "Remove from Work" else "Add to Work",
                        Icons.Default.MoreVert,
                        onToggleWork,
                    )
                }
                if (allowCustomIcon) {
                    ActionRow("Set Custom Icon", Icons.Default.Image, onSetCustomIcon)
                    if (hasCustomIcon) {
                        ActionRow("Reset Custom Icon", Icons.Default.Delete, onResetCustomIcon)
                    }
                }
                if (allowUninstall) {
                    ActionRow("Uninstall", Icons.Default.Delete, onUninstall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun ActionRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Text(text = label, color = Color.White, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun rememberCurrentTime() = produceState(initialValue = LocalDateTime.now()) {
    while (true) {
        val now = LocalDateTime.now()
        value = now
        val millisUntilNextMinute =
            ((60 - now.second) * 1_000L - (now.nano / 1_000_000L)).coerceAtLeast(250L)
        delay(millisUntilNextMinute)
    }
}
