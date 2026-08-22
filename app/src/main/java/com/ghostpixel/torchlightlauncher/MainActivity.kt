package com.ghostpixel.torchlightlauncher

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.content.Intent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ghostpixel.torchlightlauncher.ui.LauncherRoot
import com.ghostpixel.torchlightlauncher.ui.LauncherViewModel

class MainActivity : ComponentActivity() {
    private var homeResetToken by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            val launcherViewModel: LauncherViewModel = viewModel()

            MaterialTheme(
                colorScheme = darkColorScheme(),
            ) {
                LauncherRoot(
                    viewModel = launcherViewModel,
                    homeResetToken = homeResetToken,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.isHomeLauncherIntent()) {
            homeResetToken += 1
        }
    }

}

private fun Intent?.isHomeLauncherIntent(): Boolean {
    if (this?.action != Intent.ACTION_MAIN) return false
    val categories = categories.orEmpty()
    return categories.contains(Intent.CATEGORY_HOME) || categories.contains(Intent.CATEGORY_LAUNCHER)
}
