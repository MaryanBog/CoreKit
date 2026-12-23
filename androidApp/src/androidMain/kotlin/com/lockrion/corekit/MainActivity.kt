package com.lockrion.corekit

import App
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.lockrion.corekit.tools.clock.AndroidAppContextHolder
import java.lang.ref.WeakReference

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidAppContextHolder.appContext = applicationContext
        AndroidAppContextHolder.currentActivity = WeakReference(this)
        setContent {
            App()
        }
    }
}
