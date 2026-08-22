package com.ghostpixel.torchlightlauncher.ui

import kotlin.math.absoluteValue

internal fun isLongHubSwipe(
    progress: Float,
    splitPercent: Int,
): Boolean {
    val splitFraction = splitPercent.coerceIn(0, 100) / 100f
    return progress.coerceIn(0f, 1f) >= splitFraction
}

internal fun shouldApplyUpdatedDrawerRestingProgress(
    currentProgress: Float,
    previousRestingProgress: Float,
    updatedRestingProgress: Float,
    tolerance: Float = 0.04f,
): Boolean {
    val drawerWasAtPreviousRest =
        (currentProgress - previousRestingProgress).absoluteValue <= tolerance
    return drawerWasAtPreviousRest || currentProgress <= updatedRestingProgress + tolerance
}

internal fun isSearchableLauncherApp(hidden: Boolean): Boolean = !hidden

internal fun isPersonalAppIncludedInAllPanel(
    hidden: Boolean,
    isWorkProfile: Boolean,
    manuallyAddedToWork: Boolean,
): Boolean {
    if (hidden || isWorkProfile) return false
    if (manuallyAddedToWork) return true
    return true
}
