package com.lockrion.corekit.i18n

import java.util.Locale

actual fun applyAppLocale(language: AppLanguage) {
    val locale = Locale(language.code)
    Locale.setDefault(locale)
}
