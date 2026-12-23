package com.lockrion.corekit.tools.password

import android.app.Activity
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import java.security.SecureRandom

private val secureRandom = SecureRandom()
internal actual fun secureIndex(bound: Int): Int = secureRandom.nextInt(bound)

@Composable
internal actual fun PasswordPrivacy() {
    val context = LocalContext.current
    DisposableEffect(context) {
        var current = context
        while (current is ContextWrapper && current !is Activity) current = current.baseContext
        val window = (current as? Activity)?.window
        val flag = WindowManager.LayoutParams.FLAG_SECURE
        val alreadySecure = window?.attributes?.flags?.and(flag) == flag
        window?.addFlags(flag)
        onDispose { if (!alreadySecure) window?.clearFlags(flag) }
    }
}
