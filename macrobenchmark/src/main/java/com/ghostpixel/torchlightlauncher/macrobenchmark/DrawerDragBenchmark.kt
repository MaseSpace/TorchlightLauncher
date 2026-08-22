package com.ghostpixel.torchlightlauncher.macrobenchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.roundToInt

@RunWith(AndroidJUnit4::class)
class DrawerDragBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun dragDrawerOpenAndClose() {
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            iterations = 8,
            startupMode = StartupMode.WARM,
            compilationMode = CompilationMode.None(),
            setupBlock = {
                device.pressHome()
                device.executeShellCommand("am start -W -n $TARGET_PACKAGE/.MainActivity")
                device.waitForIdle()
            },
        ) {
            val centerX = device.displayWidth / 2
            val closedY = (device.displayHeight * 0.93f).roundToInt()
            val openedY = (device.displayHeight * 0.56f).roundToInt()

            device.swipe(centerX, closedY, centerX, openedY, 40)
            device.waitForIdle()
            device.swipe(centerX, openedY, centerX, closedY, 40)
            device.waitForIdle()
        }
    }

    private companion object {
        const val TARGET_PACKAGE = "com.ghostpixel.torchlightlauncher"
    }
}
