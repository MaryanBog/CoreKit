package com.lockrion.corekit.hub

import com.lockrion.corekit.tools.clock.AndroidAppContextHolder
private fun prefs() = AndroidAppContextHolder.appContext?.getSharedPreferences("corekit_desk", 0)
actual fun readDeskSetting(key: String): String? = prefs()?.getString(key, null)
actual fun writeDeskSetting(key: String, value: String) { prefs()?.edit()?.putString(key, value)?.apply() }
