package com.ghostpixel.torchlightlauncher.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherBehaviorTest {
    @Test
    fun defaultSwipeSplitUsesShortActionBefore35Percent() {
        assertFalse(isLongHubSwipe(progress = 0.349f, splitPercent = 35))
        assertTrue(isLongHubSwipe(progress = 0.35f, splitPercent = 35))
        assertTrue(isLongHubSwipe(progress = 1f, splitPercent = 35))
    }

    @Test
    fun drawerAtOldRestFollowsUpdatedZeroRowSetting() {
        assertTrue(
            shouldApplyUpdatedDrawerRestingProgress(
                currentProgress = 0.22f,
                previousRestingProgress = 0.22f,
                updatedRestingProgress = 0f,
            ),
        )
    }

    @Test
    fun expandedDrawerDoesNotCollapseWhenRestingRowsChange() {
        assertFalse(
            shouldApplyUpdatedDrawerRestingProgress(
                currentProgress = 1f,
                previousRestingProgress = 0.22f,
                updatedRestingProgress = 0f,
            ),
        )
    }

    @Test
    fun hiddenAppsAreNeverSearchable() {
        assertFalse(isSearchableLauncherApp(hidden = true))
        assertTrue(isSearchableLauncherApp(hidden = false))
    }

    @Test
    fun manuallyAddingPersonalAppToWorkKeepsItInAll() {
        assertTrue(
            isPersonalAppIncludedInAllPanel(
                hidden = false,
                isWorkProfile = false,
                manuallyAddedToWork = true,
            ),
        )
    }
}
