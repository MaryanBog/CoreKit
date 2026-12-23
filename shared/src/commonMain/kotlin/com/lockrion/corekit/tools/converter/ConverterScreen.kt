package com.lockrion.corekit.tools.converter

import com.lockrion.corekit.ui.theme.ModuleHeader
import com.lockrion.corekit.ui.theme.ModulePanel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lockrion.corekit.hub.readDeskSetting
import com.lockrion.corekit.hub.writeDeskSetting
import kotlin.math.abs
import kotlin.math.round

data class ConversionUnit(val name: String, val factor: Double, val offset: Double = 0.0)
data class ConversionGroup(val en: String, val ru: String, val units: List<ConversionUnit>)
private fun u(name: String, factor: Double, offset: Double = 0.0) = ConversionUnit(name, factor, offset)
val conversionGroups = listOf(
    ConversionGroup("Length", "Длина", listOf(u("mm",0.001),u("cm",0.01),u("m",1.0),u("km",1000.0),u("in",0.0254),u("ft",0.3048),u("mi",1609.344))),
    ConversionGroup("Mass", "Масса", listOf(u("g",0.001),u("kg",1.0),u("t",1000.0),u("oz",0.028349523125),u("lb",0.45359237))),
    ConversionGroup("Area", "Площадь", listOf(u("cm²",0.0001),u("m²",1.0),u("km²",1e6),u("ha",10000.0),u("acre",4046.8564224),u("ft²",0.09290304))),
    ConversionGroup("Volume", "Объём", listOf(u("ml",0.001),u("L",1.0),u("m³",1000.0),u("US gal",3.785411784),u("UK gal",4.54609))),
    ConversionGroup("Temperature", "Температура", listOf(u("°C",1.0,273.15),u("°F",5.0/9.0,255.3722222222222),u("K",1.0))),
    ConversionGroup("Speed", "Скорость", listOf(u("m/s",1.0),u("km/h",1.0/3.6),u("mph",0.44704),u("kn",0.5144444444))),
    ConversionGroup("Time", "Время", listOf(u("s",1.0),u("min",60.0),u("h",3600.0),u("d",86400.0),u("wk",604800.0))),
    ConversionGroup("Pressure", "Давление", listOf(u("Pa",1.0),u("kPa",1000.0),u("bar",100000.0),u("atm",101325.0),u("psi",6894.757293168))),
    ConversionGroup("Energy", "Энергия", listOf(u("J",1.0),u("kJ",1000.0),u("kWh",3600000.0),u("cal",4.184),u("kcal",4184.0))),
    ConversionGroup("Digital data", "Данные", listOf(u("B",1.0),u("KB",1000.0),u("MB",1e6),u("GB",1e9),u("TB",1e12),u("KiB",1024.0),u("MiB",1048576.0),u("GiB",1073741824.0))),
    ConversionGroup("Fuel consumption", "Расход топлива", listOf(u("L/100 km",1.0),u("US mpg",235.214583),u("UK mpg",282.480936))),
    ConversionGroup("Currency", "Валюты", listOf("USD","EUR","PLN","BYN","GBP","JPY","CHF","CAD","UAH","CNY" ).map { u(it,1.0) })
)
fun convertValue(group: Int, from: Int, to: Int, value: Double, rate: Double?): Double? {
    val units = conversionGroups.getOrNull(group)?.units ?: return null
    val a = units.getOrNull(from) ?: return null
    val b = units.getOrNull(to) ?: return null
    if (!value.isFinite()) return null
    val result = when (group) {
        11 -> if (from == to) value else value * (rate?.takeIf { it > 0 && it.isFinite() } ?: return null)
        10 -> { if (value <= 0) return null; val base = if (from == 0) value else a.factor / value; if (to == 0) base else b.factor / base }
        else -> { val base = value * a.factor + a.offset; if (group == 4 && base < -1e-9) return null; (base - b.offset) / b.factor }
    }
    return result.takeIf { it.isFinite() }
}
private fun numberText(n: Double): String = if (abs(n) in 1e-8..1e12 || n == 0.0) (round(n * 1e8) / 1e8).toString().removeSuffix(".0") else n.toString()

@Composable
private fun Choice(value: String, options: List<String>, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) { Text("$value ▾") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { i, text -> DropdownMenuItem(onClick = { open = false; onSelect(i) }) { Text(text) } }
        }
    }
}

@Composable
fun ConverterScreen(russian: Boolean, onBack: () -> Unit, onPreview: (String) -> Unit) {
    fun l(en: String, ru: String) = if (russian) ru else en
    var group by remember { mutableStateOf(readDeskSetting("converterGroup")?.toIntOrNull()?.coerceIn(0,11) ?: 0) }
    val units = conversionGroups[group].units
    var from by remember(group) { mutableStateOf(readDeskSetting("converterFrom$group")?.toIntOrNull()?.coerceIn(units.indices) ?: 0) }
    var to by remember(group) { mutableStateOf(readDeskSetting("converterTo$group")?.toIntOrNull()?.coerceIn(units.indices) ?: 1) }
    var input by remember { mutableStateOf("1") }
    val pair = "$group:$from:$to"
    var rate by remember(pair) { mutableStateOf(readDeskSetting("converterRate$pair").orEmpty()) }
    var favorites by remember { mutableStateOf(readDeskSetting("converterFavorites").orEmpty().split(",").filter { it.isNotBlank() }) }
    val clipboard = LocalClipboardManager.current
    val result = input.replace(',', '.').toDoubleOrNull()?.let { convertValue(group,from,to,it,rate.replace(',', '.').toDoubleOrNull()) }
    val output = result?.let(::numberText) ?: "—"
    LaunchedEffect(group,from,to,rate,favorites,output) {
        writeDeskSetting("converterGroup",group.toString()); writeDeskSetting("converterFrom$group",from.toString()); writeDeskSetting("converterTo$group",to.toString())
        if (group == 11) writeDeskSetting("converterRate$pair",rate)
        writeDeskSetting("converterFavorites",favorites.joinToString(","))
        onPreview("${units[from].name} → ${units[to].name}: $output")
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModuleHeader(l("Converter","Конвертер"), russian, onBack)
        Choice(l(conversionGroups[group].en,conversionGroups[group].ru),conversionGroups.map { l(it.en,it.ru) },{ group=it })
        ModulePanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(l("FROM", "ИЗ"), Modifier.weight(1f), color = MaterialTheme.colors.primary)
                Choice(units[from].name, units.map { it.name }, { from = it }, Modifier.weight(2f))
            }
            Text(input, fontSize = 32.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = { val old=from; val oldRate=rate.replace(',', '.').toDoubleOrNull(); from=to; to=old; if(group==11 && oldRate!=null && oldRate>0 && oldRate.isFinite()) writeDeskSetting("converterRate$group:$from:$to",(1.0/oldRate).toString()) }) { Text("⇅", fontSize = 24.sp) }
        }
        ModulePanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(l("TO", "В"), Modifier.weight(1f), color = MaterialTheme.colors.primary)
                Choice(units[to].name, units.map { it.name }, { to = it }, Modifier.weight(2f))
            }
            Text(output, fontSize = 32.sp, color = MaterialTheme.colors.primary)
        }
        if(group==11 && from!=to) {
            OutlinedTextField(rate,{ rate=it },label={ Text("1 ${units[from].name} = ? ${units[to].name}") },singleLine=true,modifier=Modifier.fillMaxWidth())
            Text(l("Manual rate — not a live quote","Ручной курс — не текущая котировка"))
        }
        Row { TextButton(enabled=result!=null,onClick={ clipboard.setText(AnnotatedString(output)) }) { Text(l("Copy","Копировать")) }; TextButton(onClick={ favorites=if(pair in favorites) favorites-pair else favorites+pair }) { Text(if(pair in favorites) "★" else "☆") } }
        for (keys in listOf(listOf("7","8","9"), listOf("4","5","6"), listOf("1","2","3"), listOf(".","0","⌫"), listOf("±","C"))) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                keys.forEach { key ->
                    OutlinedButton(onClick = {
                        input = when (key) {
                            "C" -> "0"
                            "⌫" -> input.dropLast(1).let { if (it.isEmpty() || it == "-") "0" else it }
                            "±" -> if (input.startsWith("-")) input.drop(1) else "-$input"
                            "." -> if ('.' in input) input else "$input."
                            else -> if (input == "0") key else (input + key).take(24)
                        }
                    }, modifier = Modifier.weight(1f).height(48.dp)) { Text(key, fontSize = 20.sp) }
                }
            }
        }
        Text(l("Favorites","Избранное"), color = MaterialTheme.colors.primary)
        if (favorites.isEmpty()) Text(l("No favorites yet", "Нет избранного"), color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f))
        favorites.forEach { saved ->
            val p=saved.split(':').mapNotNull { it.toIntOrNull() }; val g=p.getOrNull(0); val a=p.getOrNull(1); val b=p.getOrNull(2)
            if(g!=null && a!=null && b!=null && g in conversionGroups.indices && a in conversionGroups[g].units.indices && b in conversionGroups[g].units.indices) {
                Row(verticalAlignment=Alignment.CenterVertically) { TextButton(onClick={ writeDeskSetting("converterFrom$g",a.toString()); writeDeskSetting("converterTo$g",b.toString()); if(group==g){from=a;to=b}else group=g }) { Text("${l(conversionGroups[g].en,conversionGroups[g].ru)}: ${conversionGroups[g].units[a].name} → ${conversionGroups[g].units[b].name}") }; TextButton(onClick={favorites=favorites-saved}) { Text("×") } }
            }
        }
    }
}
