package com.lockrion.corekit.tools.randomizer

import com.lockrion.corekit.ui.theme.ModuleHeader
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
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
import kotlin.random.Random

@Composable
fun RandomizerScreen(russian: Boolean, onBack: () -> Unit) {
    fun l(en: String, ru: String) = if (russian) ru else en
    var mode by remember { mutableStateOf(0) }
    var minimum by remember { mutableStateOf("1") }
    var maximum by remember { mutableStateOf("100") }
    var count by remember { mutableStateOf("1") }
    var unique by remember { mutableStateOf(false) }
    var sides by remember { mutableStateOf(6) }
    var list by remember { mutableStateOf(readDeskSetting("randomizerList") ?: "") }
    var result by remember { mutableStateOf("") }
    var animating by remember { mutableStateOf(false) }
    var animation by remember { mutableStateOf(true) }
    var frame by remember { mutableStateOf(0) }
    var rollsShown by remember { mutableStateOf(emptyList<Int>()) }
    var error by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val labels = listOf(l("Numbers", "Числа"), l("Coin", "Монета"), l("Dice", "Кубики"), l("List", "Список"))
    val amount = count.toIntOrNull()?.takeIf { it in 1..100 }
    val entries = list.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    fun generate(shuffle: Boolean = false) {
        error = false
        result = ""
        rollsShown = emptyList()
        when (mode) {
            0 -> {
                val a = minimum.toIntOrNull(); val b = maximum.toIntOrNull()
                if (a == null || b == null || a > b || amount == null) { error = true; return }
                val span = b.toLong() - a.toLong() + 1
                if (unique && amount.toLong() > span) { error = true; return }
                val selected = mutableSetOf<Long>()
                val values = List(amount) {
                    var n = Random.nextLong(a.toLong(), b.toLong() + 1)
                    if (unique) { while (!selected.add(n)) n = Random.nextLong(a.toLong(), b.toLong() + 1) }
                    n
                }
                result = values.joinToString(", ")
            }
            1 -> result = if (Random.nextBoolean()) l("Heads", "Орёл") else l("Tails", "Решка")
            2 -> {
                if (amount == null) { error = true; return }
                val rolls = List(amount) { Random.nextInt(1, sides + 1) }
                rollsShown = rolls
                result = rolls.joinToString(", ") + "\n" + l("Total", "Сумма") + ": " + rolls.sum()
            }
            3 -> {
                if (entries.isEmpty() || (!shuffle && (amount == null || (unique && amount > entries.size)))) { error = true; return }
                result = if (shuffle) entries.shuffled().joinToString("\n") else if (unique) entries.shuffled().take(amount!!).joinToString("\n") else List(amount!!) { entries.random() }.joinToString("\n")
            }
        }
    }
    LaunchedEffect(animating) { if (animating) { repeat(10) { frame = it; delay(65) }; generate(); animating = false } }
    val accent = MaterialTheme.colors.primary
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModuleHeader(l("Randomizer", "Случайный выбор"), russian, onBack)
        TabRow(selectedTabIndex = mode, backgroundColor = MaterialTheme.colors.surface, contentColor = MaterialTheme.colors.primary) { labels.forEachIndexed { i, label -> Tab(selected = mode == i, onClick = { mode = i; animating = false; result = ""; rollsShown = emptyList(); error = false }, text = { Text(label, fontSize = 12.sp) }) } }
        ModulePanel {
            Text(l("RESULT", "РЕЗУЛЬТАТ"), Modifier.align(Alignment.CenterHorizontally), color = accent)
            if (mode == 1 || mode == 2) Canvas(Modifier.fillMaxWidth().height(128.dp)) {
                if (mode == 1) {
                    val r = size.minDimension*.44f
                    drawCircle(accent.copy(alpha=.22f),r)
                    drawCircle(accent,r,style=androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
                    drawCircle(accent.copy(alpha=.6f),r*.83f,style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                    if ((animating && frame%2==0) || (!animating && result==l("Heads","Орёл"))) drawCircle(accent,r*.35f) else { drawLine(accent,center-Offset(r*.4f,0f),center+Offset(r*.4f,0f),5.dp.toPx()); drawLine(accent,center-Offset(0f,r*.4f),center+Offset(0f,r*.4f),5.dp.toPx()) }
                } else if (sides == 6) {
                    val values = if(animating) listOf(frame%6+1) else rollsShown.take(4).ifEmpty { listOf(6) }
                    val d = minOf(size.height*.75f,size.width/(values.size+0.4f))
                    values.forEachIndexed { i,n -> val origin=Offset((size.width-d*values.size)/2+i*d,(size.height-d)/2); drawRoundRect(accent,origin+Offset(3f,3f),Size(d-6,d-6),CornerRadius(d*.13f)); val dots=when(n){1->listOf(4);2->listOf(0,8);3->listOf(0,4,8);4->listOf(0,2,6,8);5->listOf(0,2,4,6,8);else->listOf(0,2,3,5,6,8)}; dots.forEach { k -> drawCircle(androidx.compose.ui.graphics.Color(0xFF201329),d*.065f,origin+Offset(d*(.25f+.25f*(k%3)),d*(.25f+.25f*(k/3)))) } }
                }
            }
            Text(if(animating) "…" else result.ifBlank { "—" }, Modifier.fillMaxWidth(), fontSize=if(result.length>40) 20.sp else 34.sp, color=accent, textAlign=TextAlign.Center)
            if(result.isNotEmpty() && !animating) TextButton(onClick={clipboard.setText(AnnotatedString(result))},modifier=Modifier.align(Alignment.CenterHorizontally)){Text(l("Copy result","Копировать результат"))}
        }
        ModulePanel {
        if (mode == 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(minimum, { minimum = it }, label = { Text(l("Minimum", "Минимум")) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(maximum, { maximum = it }, label = { Text(l("Maximum", "Максимум")) }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        if (mode == 2) {
            listOf(listOf(4,6,8,10), listOf(12,20,100)).forEach { group ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    group.forEach { n -> OutlinedButton(onClick = { sides = n }, modifier = Modifier.weight(1f)) { Text(if (sides == n) "✓ D$n" else "D$n", fontSize = 12.sp) } }
                }
            }
        }
        if (mode == 3) {
            OutlinedTextField(list, { list = it; writeDeskSetting("randomizerList", it) }, label = { Text(l("One option per line", "Один вариант на строку")) }, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp))
        }
        if (mode != 1) OutlinedTextField(count, { count = it }, label = { Text(l("Count (1–100)", "Количество (1–100)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (mode == 0 || mode == 3) Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(unique, { unique = it }); Text(l("No repeats in result", "Без повторений в результате")) }
        if(mode==1 || mode==2) Row(verticalAlignment=Alignment.CenterVertically) { Text(l("Animation","Анимация"),Modifier.weight(1f)); Switch(animation,{animation=it}) }
        }
        Button(onClick = { if(animation && (mode==1 || mode==2)) animating=true else generate() }, enabled=!animating, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(when (mode) { 1 -> l("Flip coin", "Подбросить монету"); 2 -> l("Roll dice", "Бросить кубики"); else -> l("Generate", "Сгенерировать") }) }
        if (mode == 3) OutlinedButton(onClick = { generate(true) }, modifier = Modifier.fillMaxWidth()) { Text(l("Shuffle list", "Перемешать список")) }
        if (error) Text(l("Check input and result count", "Проверьте ввод и количество результатов"), color = MaterialTheme.colors.error)
    }
}
