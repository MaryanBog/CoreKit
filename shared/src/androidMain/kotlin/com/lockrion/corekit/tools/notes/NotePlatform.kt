package com.lockrion.corekit.tools.notes
import android.content.Intent
import com.lockrion.corekit.tools.clock.AndroidAppContextHolder
actual fun noteTimestamp(): Long = System.currentTimeMillis()
actual fun shareNoteText(text: String) {
    val context = AndroidAppContextHolder.appContext ?: return
    val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
    context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
