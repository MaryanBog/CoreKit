package com.lockrion.corekit.tools.scanner

import com.lockrion.corekit.ui.theme.ModuleHeader
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable expect fun ScannerContent(russian: Boolean)

@Composable fun ScannerScreen(russian: Boolean, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModuleHeader(if (russian) "Сканер документов" else "Document Scanner", russian, onBack)
        ScannerContent(russian)
    }
}
