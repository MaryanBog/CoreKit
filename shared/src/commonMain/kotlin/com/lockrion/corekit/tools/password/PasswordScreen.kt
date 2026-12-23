package com.lockrion.corekit.tools.password

import com.lockrion.corekit.ui.theme.ModuleHeader
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lockrion.corekit.hub.readDeskSetting
import com.lockrion.corekit.hub.writeDeskSetting
import kotlin.math.roundToInt

@Composable internal expect fun PasswordPrivacy()

@Composable
fun PasswordScreen(russian: Boolean, onBack: () -> Unit) {
    PasswordPrivacy()
    fun l(en: String, ru: String) = if (russian) ru else en
    var length by remember { mutableStateOf(readDeskSetting("passwordLength")?.toIntOrNull()?.coerceIn(8,64) ?: 16) }
    var enabled by remember { mutableStateOf(readDeskSetting("passwordTypes")?.takeIf { it.length == 4 && it.all { c -> c == '0' || c == '1' } && '1' in it }?.map { it == '1' } ?: List(4) { true }) }
    var exclude by remember { mutableStateOf(readDeskSetting("passwordExclude") == "true") }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    LaunchedEffect(length, enabled, exclude) {
        writeDeskSetting("passwordLength", length.toString())
        writeDeskSetting("passwordTypes", enabled.joinToString("") { if (it) "1" else "0" })
        writeDeskSetting("passwordExclude", exclude.toString())
        password = ""; visible = false; failed = false
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModuleHeader(l("Password generator", "Генератор паролей"), russian, onBack)
        ModulePanel {
            Text(l("GENERATED PASSWORD", "СГЕНЕРИРОВАННЫЙ ПАРОЛЬ"), color = MaterialTheme.colors.primary)
            Text(if (password.isEmpty()) "—" else if (visible) password else "•".repeat(password.length), modifier = Modifier.fillMaxWidth(), fontSize = 24.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = MaterialTheme.colors.primary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(enabled = password.isNotEmpty(), onClick = { visible = !visible }) { Text(if (visible) l("Hide", "Скрыть") else l("Show", "Показать")) }
                TextButton(enabled = password.isNotEmpty(), onClick = { clipboard.setText(AnnotatedString(password)) }) { Text(l("Copy", "Копировать")) }
                TextButton(enabled = password.isNotEmpty(), onClick = { password = ""; visible = false }) { Text(l("Clear", "Очистить")) }
            }
            if (password.isNotEmpty()) {
                val pool = enabled.zip(listOf(26,26,10,24)).sumOf { (on, n) -> if (on) n else 0 }
                val estimate = length * kotlin.math.log2((pool - if (exclude) 6 else 0).coerceAtLeast(2).toDouble())
                Text(l("Estimated strength", "Оценка стойкости"))
                LinearProgressIndicator(progress = (estimate / 100).toFloat().coerceIn(0f,1f), modifier = Modifier.fillMaxWidth())
                Text(l("Copied passwords may remain in the system clipboard.", "Пароли могут оставаться в буфере обмена."), style = MaterialTheme.typography.caption)
            }
        }
        ModulePanel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(l("Length", "Длина")); Text("$length", color = MaterialTheme.colors.primary, fontSize = 22.sp) }
        Slider(value = length.toFloat(), onValueChange = { length = it.roundToInt() }, valueRange = 8f..64f, steps = 0)
        val labels = listOf(l("Uppercase", "Заглавные"), l("Lowercase", "Строчные"), l("Numbers", "Цифры"), l("Symbols", "Спецсимволы"))
        labels.forEachIndexed { i, label ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f))
                Switch(checked = enabled[i], onCheckedChange = { checked -> enabled = enabled.mapIndexed { j, old -> if (i == j) checked else old } }, enabled = !enabled[i] || enabled.count { it } > 1)
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(l("Exclude similar characters", "Исключить похожие символы"), Modifier.weight(1f)); Switch(exclude, { exclude = it })
        }
        }
        Button(onClick = {
            password = ""; visible = false
            val result = runCatching { generatePassword(length, enabled, exclude) }
            failed = result.isFailure; password = result.getOrDefault("")
        }, modifier = Modifier.fillMaxWidth()) { Text(l("Generate", "Сгенерировать")) }
        if (failed) Text(l("Secure generator unavailable", "Безопасный генератор недоступен"), color = MaterialTheme.colors.error)
        Text(l("Passwords are not saved by COREKIT.", "COREKIT не сохраняет пароли."))
    }
}
