package com.lockrion.corekit.tools.flashlight

import com.lockrion.corekit.ui.theme.ModuleHeader
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable expect fun FlashlightContent(russian: Boolean)

@Composable fun FlashlightScreen(russian: Boolean, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModuleHeader(if (russian) "Фонарик" else "Flashlight", russian, onBack)
        FlashlightContent(russian)
    }
}
