package com.lockrion.corekit.tools.password

import androidx.compose.runtime.Composable
import platform.posix.arc4random_uniform

internal actual fun secureIndex(bound: Int): Int = arc4random_uniform(bound.toUInt()).toInt()
@Composable internal actual fun PasswordPrivacy() { /* iOS has no equivalent to FLAG_SECURE. */ }
