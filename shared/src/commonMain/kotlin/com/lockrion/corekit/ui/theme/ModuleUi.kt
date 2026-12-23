package com.lockrion.corekit.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ModuleHeader(title: String, russian: Boolean, onBack: () -> Unit) {
    val accent = MaterialTheme.colors.primary
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = onBack, shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(backgroundColor = CoreKitColors.CardSurface, contentColor = accent),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
            Text(if (russian) "← СТОЛ" else "← DESK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Text(title.uppercase(), Modifier.weight(1f), color = accent, fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, textAlign = TextAlign.End)
    }
}

@Composable
fun ModulePanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), color = CoreKitColors.CardSurface,
        shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colors.primary.copy(alpha = 0.4f))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}
