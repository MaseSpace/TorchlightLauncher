package com.ghostpixel.torchlightlauncher.performance

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import java.util.Locale
import java.util.concurrent.atomic.AtomicReference

private const val DRAWER_PERF_TAG = "DrawerPerf"
private const val DRAWER_FRAME_BUDGET_MS = 16.6f

internal data class DrawerPerformanceState(
    val phase: String = "hidden",
    val panelId: String = "unknown",
    val isScrollable: Boolean = false,
    val isVisible: Boolean = false,
    val progress: Float = 0f,
)

internal object DrawerFrameMetricsMonitor {
    private val currentState = AtomicReference(DrawerPerformanceState())

    fun updateState(
        phase: String,
        panelId: String,
        isScrollable: Boolean,
        isVisible: Boolean,
        progress: Float,
    ) {
        currentState.set(
            DrawerPerformanceState(
                phase = phase,
                panelId = panelId,
                isScrollable = isScrollable,
                isVisible = isVisible,
                progress = progress.coerceIn(0f, 1f),
            ),
        )
    }

    fun clearState() {
        currentState.set(DrawerPerformanceState())
    }

    fun install(window: Window): Window.OnFrameMetricsAvailableListener? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return null

        val listener = Window.OnFrameMetricsAvailableListener { _, frameMetrics, _ ->
            val snapshot = currentState.get()
            if (!snapshot.isVisible) return@OnFrameMetricsAvailableListener
            if (snapshot.phase == "idle" || snapshot.phase == "expanded" || snapshot.phase == "hidden") {
                return@OnFrameMetricsAvailableListener
            }

            val totalMs = frameMetrics.getMetric(FrameMetrics.TOTAL_DURATION).nsToMs()
            if (totalMs < DRAWER_FRAME_BUDGET_MS) return@OnFrameMetricsAvailableListener

            val inputMs = frameMetrics.getMetric(FrameMetrics.INPUT_HANDLING_DURATION).nsToMs()
            val animationMs = frameMetrics.getMetric(FrameMetrics.ANIMATION_DURATION).nsToMs()
            val layoutMs = frameMetrics.getMetric(FrameMetrics.LAYOUT_MEASURE_DURATION).nsToMs()
            val drawMs = frameMetrics.getMetric(FrameMetrics.DRAW_DURATION).nsToMs()
            val syncMs = frameMetrics.getMetric(FrameMetrics.SYNC_DURATION).nsToMs()
            val commandMs = frameMetrics.getMetric(FrameMetrics.COMMAND_ISSUE_DURATION).nsToMs()
            val swapMs = frameMetrics.getMetric(FrameMetrics.SWAP_BUFFERS_DURATION).nsToMs()

            Log.w(
                DRAWER_PERF_TAG,
                String.format(
                    Locale.US,
                    "phase=%s panel=%s scrollable=%s progress=%.2f total=%.1f input=%.1f anim=%.1f layout=%.1f draw=%.1f sync=%.1f cmd=%.1f swap=%.1f",
                    snapshot.phase,
                    snapshot.panelId,
                    snapshot.isScrollable,
                    snapshot.progress,
                    totalMs,
                    inputMs,
                    animationMs,
                    layoutMs,
                    drawMs,
                    syncMs,
                    commandMs,
                    swapMs,
                ),
            )
        }

        window.addOnFrameMetricsAvailableListener(listener, Handler(Looper.getMainLooper()))
        return listener
    }

    fun uninstall(
        window: Window,
        listener: Window.OnFrameMetricsAvailableListener?,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || listener == null) return
        runCatching { window.removeOnFrameMetricsAvailableListener(listener) }
    }
}

@Composable
internal fun ReportDrawerPerformanceState(
    phase: String,
    panelId: String,
    isScrollable: Boolean,
    isVisible: Boolean,
    progress: Float,
) {
    SideEffect {
        DrawerFrameMetricsMonitor.updateState(
            phase = phase,
            panelId = panelId,
            isScrollable = isScrollable,
            isVisible = isVisible,
            progress = progress,
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            DrawerFrameMetricsMonitor.clearState()
        }
    }
}

private fun Long.nsToMs(): Float = this / 1_000_000f
