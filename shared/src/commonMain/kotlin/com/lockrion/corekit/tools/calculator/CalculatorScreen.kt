package com.lockrion.corekit.tools.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.lockrion.corekit.ui.theme.CoreKitColors
import corekit.shared.generated.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterialApi::class, ExperimentalResourceApi::class)
@Composable
fun CalculatorScreen(
    history: List<CalcHistoryItem>,
    onAddHistory: (CalcHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
    russian: Boolean = false
) {
    val accent = CoreKitColors.EmeraldPrimary
    val clipboard = LocalClipboardManager.current

    var mode by remember { mutableStateOf(0) }
    var price by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf("") }
    fun label(en: String, ru: String) = if (russian) ru else en
    var expression by remember { mutableStateOf("") }
    var previewResult by remember { mutableStateOf("0") }
    var copiedNotice by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(copiedNotice) {
        if (copiedNotice) {
            delay(1500L)
            copiedNotice = false
        }
    }

    fun onKeyTap(key: String) {
        val state = CalculatorInput(expression, previewResult)
        val item = state.tap(key)
        expression = state.expression
        previewResult = state.previewResult
        item?.let(onAddHistory)
    }

    val keypad = (if (mode == 1) listOf(listOf("sin", "cos", "tan", "^"), listOf("√", "x²", "ln", "log"), listOf("π", "±", "( )", "00")) else listOf(listOf("±", "( )", "x²", "√"))) + listOf(
        listOf("C", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("00", "0", ".", "=")
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CoreKitColors.BgCharcoal)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = if (isLandscape) 6.dp else 10.dp)
        ) {
            // Верхняя панель
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    color = CoreKitColors.CardSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = if (isLandscape) 6.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(Res.string.btn_back_desk),
                            color = CoreKitColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Text(
                    text = stringResource(Res.string.tool_calc_title),
                    color = accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )

                Surface(
                    onClick = { showHistoryDialog = true },
                    color = CoreKitColors.CardSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CoreKitColors.BorderMuted)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = if (isLandscape) 6.dp else 8.dp)) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "History",
                            tint = accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(label("Basic", "Обычный"), label("Scientific", "Научный"), label("Discount", "Скидки")).forEachIndexed { index, name ->
                    Surface(onClick = { mode = index }, modifier = Modifier.weight(1f).padding(horizontal = 3.dp), color = if (mode == index) accent else CoreKitColors.CardSurface, shape = RoundedCornerShape(10.dp)) { Text(name, modifier = Modifier.padding(vertical = 10.dp), textAlign = TextAlign.Center, color = if (mode == index) CoreKitColors.BgCharcoal else accent, fontSize = 12.sp) }
                }
            }
            if (mode == 2) {
                val (p, d, saved, total) = calculateDiscount(price, discount)
                val fieldColors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = CoreKitColors.TextPrimary, cursorColor = accent,
                    focusedBorderColor = accent, focusedLabelColor = accent,
                    unfocusedBorderColor = CoreKitColors.BorderMuted,
                    unfocusedLabelColor = CoreKitColors.TextSecondary
                )
                Column(Modifier.fillMaxWidth().weight(1f).imePadding().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CoreKitColors.CardSurface).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(price, { price = it }, modifier = Modifier.fillMaxWidth(),
                            label = { Text(label("Original price", "Исходная цена")) }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = fieldColors,
                            isError = price.isNotBlank() && p == null)
                        OutlinedTextField(discount, { discount = it }, modifier = Modifier.fillMaxWidth(),
                            label = { Text(label("Discount (%)", "Скидка (%)")) }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = fieldColors,
                            isError = discount.isNotBlank() && d == null)
                        listOf(listOf(5, 10, 20, 25), listOf(30, 40, 50, 75)).forEach { presets ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                presets.forEach { value ->
                                    val selected = d == value.toDouble()
                                    Surface(onClick = { discount = value.toString() }, modifier = Modifier.weight(1f),
                                        color = if (selected) accent else CoreKitColors.CardHeaderBg,
                                        shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))) {
                                        Text("$value%", modifier = Modifier.padding(vertical = 12.dp), textAlign = TextAlign.Center,
                                            color = if (selected) CoreKitColors.BgCharcoal else accent, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CoreKitColors.CardSurface).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(label("FINAL PRICE", "ИТОГОВАЯ ЦЕНА"), color = CoreKitColors.TextSecondary, fontSize = 12.sp)
                        Text(total ?: "—", color = accent, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        Divider(color = CoreKitColors.BorderMuted)
                        listOf(label("Original price", "Исходная цена") to (p?.let { CalculatorEngine.format(it) } ?: "—"),
                            label("Discount", "Скидка") to (d?.let { CalculatorEngine.format(it) + "%" } ?: "—"),
                            label("You save", "Экономия") to (saved?.let { CalculatorEngine.format(it) } ?: "—")).forEachIndexed { index, item ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.first, color = if (index == 2) accent else CoreKitColors.TextSecondary)
                                Text(item.second, color = if (index == 2) accent else CoreKitColors.TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { price = ""; discount = ""; copiedNotice = false }, modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, accent)) { Text(label("Reset", "Сброс"), color = accent) }
                        Button(onClick = { total?.let { clipboard.setText(AnnotatedString(it)); copiedNotice = true } },
                            enabled = total != null, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(backgroundColor = accent, contentColor = CoreKitColors.BgCharcoal)) {
                            Text(if (copiedNotice) label("Copied", "Скопировано") else label("Copy", "Копировать"))
                        }
                    }
                }
            } else if (isLandscape) {
                // Горизонтальный режим: слева дисплей, справа высокая клавиатура
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CalcDisplayBox(
                        expression = expression,
                        previewResult = previewResult,
                        copiedNotice = copiedNotice,
                        accent = accent,
                        isCompact = true,
                        modifier = Modifier
                            .weight(0.38f)
                            .fillMaxHeight(),
                        onCopy = {
                            if (previewResult != "Error") {
                                clipboard.setText(AnnotatedString(previewResult))
                                copiedNotice = true
                            }
                        }
                    )

                    CalcKeypadGrid(
                        keypad = keypad,
                        accent = accent,
                        isCompact = true,
                        modifier = Modifier
                            .weight(0.62f)
                            .fillMaxHeight(),
                        onKeyTap = ::onKeyTap
                    )
                }
            } else {
                // Портретный режим: сверху дисплей, снизу клавиатура
                CalcDisplayBox(
                    expression = expression,
                    previewResult = previewResult,
                    copiedNotice = copiedNotice,
                    accent = accent,
                    isCompact = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.32f),
                    onCopy = {
                        if (previewResult != "Error") {
                            clipboard.setText(AnnotatedString(previewResult))
                            copiedNotice = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                CalcKeypadGrid(
                    keypad = keypad,
                    accent = accent,
                    isCompact = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.68f),
                    onKeyTap = ::onKeyTap
                )
            }
        }
    }

    if (showHistoryDialog) {
        Dialog(onDismissRequest = { showHistoryDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CoreKitColors.CardSurface)
                    .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.calc_history_title),
                        color = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                    if (history.isNotEmpty()) {
                        Text(
                            text = stringResource(Res.string.calc_clear_history),
                            color = Color(0xFFFF6E6E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onClearHistory() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.calc_no_history),
                            color = CoreKitColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(history) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CoreKitColors.CardHeaderBg)
                                    .clickable {
                                        expression = item.result
                                        previewResult = item.result
                                        showHistoryDialog = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.expression,
                                    color = CoreKitColors.TextSecondary,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "= ${item.result}",
                                    color = accent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun CalcDisplayBox(
    expression: String,
    previewResult: String,
    copiedNotice: Boolean,
    accent: Color,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
    onCopy: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CoreKitColors.CardHeaderBg)
            .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .clickable(onClick = onCopy)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (copiedNotice) {
            Text(
                text = stringResource(Res.string.calc_copied),
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
        }
        TextButton(onClick = onCopy, modifier = Modifier.height(32.dp)) { Text(stringResource(Res.string.core_copy_result), color = accent, fontSize = 11.sp) }
        Text(
            text = expression.ifEmpty { "0" },
            color = CoreKitColors.TextSecondary,
            fontSize = if (isCompact) 18.sp else 22.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "= $previewResult",
            color = if (previewResult == "Error") Color(0xFFFF5252) else accent,
            fontSize = if (isCompact) 30.sp else 38.sp,
            fontWeight = FontWeight.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CalcKeypadGrid(
    keypad: List<List<String>>,
    accent: Color,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
    onKeyTap: (String) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
    ) {
        keypad.forEachIndexed { rowIdx, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (rowIdx == 0 && !isCompact) 0.82f else 1f),
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
            ) {
                row.forEach { key ->
                    val isEqual = key == "="
                    val isScientific = key in setOf("√", "x²", "( )", "π")
                    val isOperator = key in setOf("÷", "×", "−", "+", "%")
                    val isClear = key == "C" || key == "⌫"

                    val bgColor = when {
                        isEqual -> accent
                        isScientific -> CoreKitColors.CardHeaderBg
                        isOperator -> accent.copy(alpha = 0.14f)
                        isClear -> Color(0xFF1A1518)
                        else -> CoreKitColors.CardSurface
                    }
                    val textColor = when {
                        isEqual -> CoreKitColors.BgCharcoal
                        isScientific -> CoreKitColors.MintAccent
                        isOperator -> accent
                        isClear -> Color(0xFFFF6E6E)
                        else -> CoreKitColors.TextPrimary
                    }
                    val borderColor = when {
                        isEqual -> accent
                        isScientific -> CoreKitColors.MintAccent.copy(alpha = 0.35f)
                        isOperator -> accent.copy(alpha = 0.5f)
                        else -> CoreKitColors.BorderMuted
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                            .clickable { onKeyTap(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            color = textColor,
                            fontSize = when {
                                isCompact && isScientific -> 14.sp
                                isCompact -> 17.sp
                                isScientific -> 16.sp
                                else -> 20.sp
                            },
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
