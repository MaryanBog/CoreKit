package com.lockrion.corekit.hub

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.IconButton
import androidx.compose.material.TextButton
import androidx.compose.material.RadioButton
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.AlertDialog
import androidx.compose.material.Divider
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.Switch
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed as rowItemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.lockrion.corekit.i18n.AppLanguage
import com.lockrion.corekit.platform.getRealDateTimeInfo
import com.lockrion.corekit.ui.theme.CoreKitColors
import corekit.shared.generated.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@OptIn(ExperimentalResourceApi::class)
@Composable
fun HubScreen(
    tools: List<CoreToolCard>,
    liveState: HubLivePreviewState,
    currentLanguage: AppLanguage,
    compact: Boolean,
    onRestored: () -> Unit,
    onCompactChanged: (Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onToolsReordered: (List<CoreToolCard>) -> Unit,
    onToggleVisibility: (CoreToolId) -> Unit,
    onOpenTool: (CoreToolId) -> Unit
) {
    var settings by remember { mutableStateOf(false) }
    val ru = currentLanguage == AppLanguage.RU
    fun label(en: String, russian: String) = if (ru) russian else en
    var dateTime by remember(currentLanguage) { mutableStateOf(getRealDateTimeInfo()) }
    LaunchedEffect(currentLanguage) {
        while (true) { dateTime = getRealDateTimeInfo(); delay(1000L) }
    }
    val preview = liveState.copy(currentTime = dateTime.timeHHmm,
        currentSeconds = dateTime.secondsSS, dayNumber = dateTime.dayNumber,
        monthAndWeekday = dateTime.monthAndWeekday)
    val visible = tools.filter { it.isVisible }
    val latestTools by rememberUpdatedState(tools)
    var confirmReset by remember { mutableStateOf(false) }
    if (confirmReset) AlertDialog(onDismissRequest = { confirmReset = false }, title = { Text(label("Reset workspace?", "Восстановить рабочий стол?")) }, text = { Text(label("Tool data will be kept.", "Данные инструментов сохранятся.")) }, confirmButton = { TextButton(onClick = { onToolsReordered(defaultCoreTools()); onCompactChanged(false); confirmReset = false }) { Text(label("Reset", "Восстановить")) } }, dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(label("Cancel", "Отмена")) } })
    val latestReorder by rememberUpdatedState(onToolsReordered)
    Box(Modifier.fillMaxSize().background(CoreKitColors.BgCharcoal)) {
        DarkHexagonBackground(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (settings) label("SETTINGS", "НАСТРОЙКИ") else "COREKIT", fontSize = 24.sp,
                    fontWeight = FontWeight.Black, letterSpacing = if (settings) 0.sp else 3.sp, color = CoreKitColors.TextPrimary)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { settings = !settings }) {
                    Icon(if (settings) Icons.Default.ArrowBack else Icons.Default.Settings,
                        contentDescription = if (settings) label("Back", "Назад") else label("Settings", "Настройки"),
                        tint = CoreKitColors.EmeraldPrimary)
                }
            }
            if (settings) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(label("Language", "Язык"), color = CoreKitColors.TextPrimary)
                    Row { AppLanguage.values().forEach { lang ->
                        TextButton(onClick = { if (lang != currentLanguage) onToggleLanguage() }) {
                            Text(lang.label, color = if (lang == currentLanguage) CoreKitColors.EmeraldPrimary else CoreKitColors.TextSecondary)
                        }
                    } }
                    Divider(color = CoreKitColors.BorderMuted)
                    Text(label("Desk layout", "Вид рабочего стола"), color = CoreKitColors.TextPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !compact, onClick = { onCompactChanged(false) }); Text(label("Normal", "Обычный"), color = CoreKitColors.TextPrimary)
                        RadioButton(selected = compact, onClick = { onCompactChanged(true) }); Text(label("Compact", "Компактный"), color = CoreKitColors.TextPrimary)
                    }
                    Divider(color = CoreKitColors.BorderMuted)
                    Text(label("Manage tools", "Управление модулями"), color = CoreKitColors.EmeraldPrimary)
                    tools.forEach { tool ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            CoreToolIcon(tool.id, tool.accentColor, Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(tool.titleRes), Modifier.weight(1f), color = CoreKitColors.TextPrimary)
                            Switch(colors = SwitchDefaults.colors(checkedThumbColor = CoreKitColors.EmeraldPrimary), checked = tool.isVisible, onCheckedChange = { onToggleVisibility(tool.id) })
                        }
                    }
                    TextButton(onClick = { confirmReset = true }) {
                        Text(label("Reset workspace", "Восстановить рабочий стол"))
                    }
                    Divider(color = CoreKitColors.BorderMuted)
                    BackupSettings(ru, onRestored)
                    Divider(color = CoreKitColors.BorderMuted)
                    Text(label("About COREKIT", "О COREKIT"), color = CoreKitColors.EmeraldPrimary)
                    Text(label("${releasedCoreToolIds.size} offline tools • Version 1.0.1", "${releasedCoreToolIds.size} автономных инструментов • Версия 1.0.1"), color = CoreKitColors.TextSecondary)
                }
            } else if (visible.isEmpty()) {
                Text(stringResource(Res.string.all_cards_hidden), color = CoreKitColors.TextSecondary)
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(visible, key = { _, tool -> tool.id.name }) { _, tool ->
                        var offset by remember { mutableStateOf(Offset.Zero) }
                        var dragging by remember { mutableStateOf(false) }
                        Column(Modifier.fillMaxWidth().height(if (compact) 88.dp else 180.dp)
                            .zIndex(if (dragging) 10f else 0f)
                            .graphicsLayer { translationX = offset.x; translationY = offset.y }
                            .clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(tool.accentColor.copy(alpha = 0.18f), CoreKitColors.CardSurface, CoreKitColors.CardSurface)))
                            .border(1.dp, tool.accentColor, RoundedCornerShape(16.dp))
                            .pointerInput(tool.id, compact) {
                                detectDragGesturesAfterLongPress(onDragStart = { dragging = true; offset = Offset.Zero },
                                    onDragCancel = { dragging = false; offset = Offset.Zero },
                                    onDragEnd = {
                                        val all = latestTools.toMutableList()
                                        val shown = all.filter { it.isVisible }
                                        val from = shown.indexOfFirst { it.id == tool.id }
                                        val dx = (offset.x / (size.width + 12.dp.toPx())).roundToInt()
                                        val dy = (offset.y / (size.height + 12.dp.toPx())).roundToInt()
                                        if (from >= 0) {
                                            val to = (from + dx + 2 * dy).coerceIn(0, shown.lastIndex)
                                            if (to != from) {
                                                val a = all.indexOfFirst { it.id == tool.id }
                                                val b = all.indexOfFirst { it.id == shown[to].id }
                                                all.add(b, all.removeAt(a)); latestReorder(all)
                                            }
                                        }
                                        dragging = false; offset = Offset.Zero
                                    }, onDrag = { change, amount -> change.consume(); offset += amount })
                            }.clickable { onOpenTool(tool.id) }.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            if (!compact) {
                                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    LivePreviewContent(tool, preview, false)
                                }
                            }
                            CoreToolIcon(tool.id, tool.accentColor, Modifier.size(if (compact) 30.dp else 28.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(tool.titleRes), color = CoreKitColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun LivePreviewContent(
    tool: CoreToolCard,
    liveState: HubLivePreviewState,
    isCompact: Boolean
) {
    when (tool.id) {
        CoreToolId.RANDOMIZER -> Text(stringResource(Res.string.tool_randomizer_sub), color = tool.accentColor, textAlign = TextAlign.Center)
        CoreToolId.SCANNER -> Text(stringResource(Res.string.tool_scanner_sub), color = tool.accentColor, textAlign = TextAlign.Center)
        CoreToolId.MEASUREMENT -> Text(stringResource(Res.string.tool_measurement_sub), color = tool.accentColor, textAlign = TextAlign.Center)
        CoreToolId.FLASHLIGHT -> Text(stringResource(Res.string.tool_flashlight_sub), color = tool.accentColor, textAlign = TextAlign.Center)
        CoreToolId.RECORDER -> Text(stringResource(Res.string.tool_recorder_sub), color = tool.accentColor, textAlign = TextAlign.Center)
        CoreToolId.PASSWORD -> Text("••••••••", color = tool.accentColor, textAlign = TextAlign.Center)
        CoreToolId.QR -> Text(stringResource(Res.string.tool_qr_sub), color = tool.accentColor, textAlign = TextAlign.Center)
        CoreToolId.CONVERTER -> Text(liveState.converterPreview, color = tool.accentColor, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        CoreToolId.CLOCK -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = liveState.currentTime,
                        color = CoreKitColors.TextPrimary,
                        fontSize = if (isCompact) 24.sp else 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = liveState.currentSeconds,
                        color = tool.accentColor,
                        fontSize = if (isCompact) 12.sp else 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                Text(
                    text = liveState.activeTimer ?: stringResource(Res.string.local_time),
                    color = CoreKitColors.TextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
            }
        }

        CoreToolId.CALENDAR -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = liveState.dayNumber,
                    color = CoreKitColors.TextPrimary,
                    fontSize = if (isCompact) 26.sp else 30.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = if (isCompact) 26.sp else 30.sp
                )
                Text(
                    text = liveState.monthAndWeekday,
                    color = tool.accentColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = liveState.nextEvent ?: stringResource(Res.string.preview_no_events),
                    color = CoreKitColors.TextSecondary,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        CoreToolId.CALCULATOR -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = liveState.lastCalcExpression,
                    color = CoreKitColors.TextSecondary,
                    fontSize = if (isCompact) 11.sp else 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "= ${liveState.lastCalcResult}",
                    color = tool.accentColor,
                    fontSize = if (isCompact) 20.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        CoreToolId.NOTES -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = liveState.lastNoteTitle ?: stringResource(Res.string.preview_note_title),
                    color = tool.accentColor,
                    fontSize = if (isCompact) 11.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = liveState.lastNoteSnippet ?: stringResource(Res.string.preview_note_snippet),
                    color = Color(0xFFCBD5E1),
                    fontSize = if (isCompact) 10.sp else 11.sp,
                    lineHeight = if (isCompact) 12.sp else 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DarkHexagonBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = 34.dp.toPx()
        val hexHeight = sqrt(3f) * radius
        val horizStep = 1.5f * radius

        val cols = (size.width / horizStep).toInt() + 2
        val rows = (size.height / hexHeight).toInt() + 2

        val path = Path()
        for (col in 0..cols) {
            val centerX = col * horizStep
            val yOffset = if (col % 2 == 1) hexHeight / 2f else 0f

            for (row in 0..rows) {
                val centerY = row * hexHeight + yOffset
                path.reset()
                for (i in 0 until 6) {
                    val angleRad = (60.0 * i) * PI / 180.0
                    val x = centerX + radius * cos(angleRad).toFloat()
                    val y = centerY + radius * sin(angleRad).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = CoreKitColors.HexStroke,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}
