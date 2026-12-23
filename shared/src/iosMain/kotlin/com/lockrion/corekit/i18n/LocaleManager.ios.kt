package com.lockrion.corekit.i18n

import platform.Foundation.NSUserDefaults

actual fun applyAppLocale(language: AppLanguage) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(language.code), forKey = "AppleLanguages")
}
