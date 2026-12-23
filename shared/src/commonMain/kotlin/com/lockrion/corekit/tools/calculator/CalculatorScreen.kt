package com.lockrion.corekit.tools.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

    fun updateExpression(next: String) {
        expression = next
        previewResult = if (next.isBlank()) "0" else CalculatorEngine.evaluate(next)
    }

    fun onKeyTap(key: String) {
        val operators = setOf("+", "−", "×", "÷")
        when (key) {
            "C" -> {
                expression = ""
                previewResult = "0"
            }
            "⌫" -> {
                if (expression.isNotEmpty()) {
                    updateExpression(expression.dropLast(1))
                }
            }
            "±" -> { if (expression.isNotBlank()) updateExpression("−($expression)") }
            "sin", "cos", "tan", "ln", "log" -> updateExpression(expression + key + "(")
            "x²" -> {
                if (expression.isNotEmpty() && expression.last().toString() !in operators) {
                    updateExpression(expression + "²")
                }
            }
            "( )" -> {
                val open = expression.count { it == '(' }
                val close = expression.count { it == ')' }
                val last = expression.lastOrNull()
                val bracket = if (open > close && last != null && (last.isDigit() || last == ')' || last == '²' || last == 'π')) {
                    ")"
                } else {
                    "("
                }
                updateExpression(expression + bracket)
            }
            "=" -> {
                if (expression.isNotBlank()) {
                    val finalRes = CalculatorEngine.evaluate(expression, preview = false)
                    if (finalRes != "Error") {
                        onAddHistory(CalcHistoryItem(expression = expression, result = finalRes))
                        expression = finalRes
                        previewResult = finalRes
                    } else {
                        previewResult = "Error"
                    }
                }
            }
            else -> {
                if (key in operators) {
                    if (expression.isEmpty() && key != "−") return
                    val last = expression.lastOrNull()?.toString()
                    if (last in operators) {
                        updateExpression(expression.dropLast(1) + key)
                        return
                    }
                }
                updateExpression(expression + key)
            }
        }
    }

    val keypad = (if (mode == 1) listOf(listOf("sin", "cos", "tan", "^"), listOf("√", "x²", "ln", "log"), listOf("π", "±", "( )", "00")) else listOf(listOf("±", "( )", "00", "√"))) + listOf(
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
                    TextButton(onClick = { mode = index }) { Text(name, color = if (mode == index) accent else CoreKitColors.TextSecondary) }
                }
            }
            if (mode == 2) {
                Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(price, { price = it }, label = { Text(label("Original price", "Исходная цена")) }, singleLine = true)
                    OutlinedTextField(discount, { discount = it }, label = { Text(label("Discount %", "Скидка %")) }, singleLine = true)
                    val p = price.replace(',', '.').toDoubleOrNull()
                    val d = discount.replace(',', '.').toDoubleOrNull()
                    if (p != null && d != null && p.isFinite() && p >= 0 && d in 0.0..100.0) {
                        val saved = p * (d / 100)
                        val total = CalculatorEngine.format(p - saved)
                        Text(label("Final price", "Итоговая цена") + ": " + total, color = accent, fontSize = 24.sp)
                        Text(label("Savings", "Экономия") + ": " + CalculatorEngine.format(saved))
                        TextButton(onClick = { clipboard.setText(AnnotatedString(total)) }) { Text(label("Copy", "Копировать")) }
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
            color = if (previewResult == "Error") Color(0xFFFF5252) else CoreKitColors.TextPrimary,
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
