package com.lockrion.corekit.tools.notes
import platform.Foundation.NSDate
import platform.UIKit.UIApplication
import platform.UIKit.UIActivityViewController
actual fun noteTimestamp(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()
actual fun shareNoteText(text: String) {
    val root = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    var presenter = root
    while (presenter.presentedViewController != null) presenter = presenter.presentedViewController!!
    val sheet = UIActivityViewController(listOf(text), null)
    sheet.popoverPresentationController?.sourceView = presenter.view
    presenter.presentViewController(sheet, true, null)
}
