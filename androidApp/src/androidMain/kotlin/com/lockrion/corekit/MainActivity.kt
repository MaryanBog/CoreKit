package com.lockrion.corekit

import App
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.appcompat.app.AppCompatActivity
import com.lockrion.corekit.tools.clock.AndroidAppContextHolder
import java.lang.ref.WeakReference

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidAppContextHolder.appContext = applicationContext
        AndroidAppContextHolder.currentActivity = WeakReference(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            Box(Modifier.fillMaxSize().background(Color(0xFF080B0E)).safeDrawingPadding()) {
                App()
            }
        }
    }
}
