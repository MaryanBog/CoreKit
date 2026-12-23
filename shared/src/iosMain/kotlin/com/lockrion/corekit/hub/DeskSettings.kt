package com.lockrion.corekit.hub

import platform.Foundation.NSUserDefaults
actual fun readDeskSetting(key: String): String? = NSUserDefaults.standardUserDefaults.stringForKey("corekit_desk_$key")
actual fun writeDeskSetting(key: String, value: String) { NSUserDefaults.standardUserDefaults.setObject(value, forKey = "corekit_desk_$key") }
