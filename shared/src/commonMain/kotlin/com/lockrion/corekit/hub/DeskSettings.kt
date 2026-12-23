package com.lockrion.corekit.hub

expect fun readDeskSetting(key: String): String?
expect fun writeDeskSetting(key: String, value: String)
