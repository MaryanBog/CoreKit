import kotlin.time.TimeSource
import com.lockrion.corekit.tools.clock.*
import com.lockrion.corekit.hub.readDeskSetting
import com.lockrion.corekit.hub.writeDeskSetting
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.runtime.*
import com.lockrion.corekit.hub.CoreToolId
import com.lockrion.corekit.hub.HubLivePreviewState
import com.lockrion.corekit.hub.HubScreen
import com.lockrion.corekit.hub.defaultCoreTools
import com.lockrion.corekit.i18n.AppLanguage
import com.lockrion.corekit.i18n.applyAppLocale
import com.lockrion.corekit.tools.calculator.CalcHistoryItem
import com.lockrion.corekit.tools.calculator.CalculatorScreen
import com.lockrion.corekit.tools.calendar.CalendarEvent
import com.lockrion.corekit.tools.calendar.CalendarScreen
import com.lockrion.corekit.tools.calendar.getMonthGridInfo
import com.lockrion.corekit.tools.clock.ClockScreen
import com.lockrion.corekit.tools.clock.ClockToolState
import com.lockrion.corekit.tools.clock.formatTimerSeconds
import com.lockrion.corekit.tools.notes.loadNotes
import com.lockrion.corekit.tools.notes.saveNotes
import com.lockrion.corekit.tools.notes.CoreNote
import com.lockrion.corekit.tools.notes.NotesScreen
import com.lockrion.corekit.ui.theme.CoreKitColors
import corekit.shared.generated.resources.Res
import corekit.shared.generated.resources.clock_hub_alarm_prefix
import corekit.shared.generated.resources.clock_hub_timer_prefix
import corekit.shared.generated.resources.preview_note_title
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalResourceApi::class)
@Composable
fun App() {
    val colors = darkColors(
        primary = CoreKitColors.EmeraldPrimary,
        background = CoreKitColors.BgCharcoal,
        surface = CoreKitColors.CardSurface
    )

    var currentLanguage by remember { mutableStateOf((AppLanguage.values().firstOrNull { it.name == readDeskSetting("language") } ?: AppLanguage.EN).also { applyAppLocale(it) }) }
    var compact by remember { mutableStateOf(readDeskSetting("compact") == "true") }
    var tools by remember { mutableStateOf(defaultCoreTools().let { defaults ->
        val saved = readDeskSetting("order").orEmpty().split(",")
        val hidden = readDeskSetting("hidden").orEmpty().split(",")
        defaults.sortedBy { saved.indexOf(it.id.name).let { n -> if (n < 0) Int.MAX_VALUE else n } }.map { it.copy(isVisible = it.id.name !in hidden) }
    }) }
    var liveState by remember { mutableStateOf(HubLivePreviewState(lastCalcExpression = "", lastCalcResult = "0")) }
    var activeTool by remember { mutableStateOf<CoreToolId?>(null) }
    var calcHistory by remember { mutableStateOf<List<CalcHistoryItem>>(readDeskSetting("calcHistory").orEmpty().lineSequence().mapNotNull { line -> val parts = line.split("\t", limit = 2); if (parts.size == 2) CalcHistoryItem(parts[0], parts[1]) else null }.take(30).toList()) }
    var clockState by remember { mutableStateOf(ClockToolState(alarms = loadClockAlarms(), timerTotalSec = readDeskSetting("clockDuration")?.toIntOrNull()?.coerceIn(1, 359999) ?: 300, timerRemainingSec = readDeskSetting("clockDuration")?.toIntOrNull()?.coerceIn(1, 359999) ?: 300)) }
    var notes by remember { mutableStateOf<List<CoreNote>>(loadNotes()) }
    var calendarEvents by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }

    LaunchedEffect(calcHistory) {
        writeDeskSetting("calcHistory", calcHistory.joinToString("\n") { it.expression + "\t" + it.result })
        liveState = liveState.copy(lastCalcExpression = calcHistory.firstOrNull()?.expression.orEmpty(), lastCalcResult = calcHistory.firstOrNull()?.result ?: "0")
    }

    LaunchedEffect(currentLanguage, compact, tools) {
        writeDeskSetting("language", currentLanguage.name)
        writeDeskSetting("compact", compact.toString())
        writeDeskSetting("order", tools.joinToString(",") { it.id.name })
        writeDeskSetting("hidden", tools.filterNot { it.isVisible }.joinToString(",") { it.id.name })
    }

    LaunchedEffect(clockState.alarms, clockState.timerTotalSec) {
        writeDeskSetting("clockDuration", clockState.timerTotalSec.toString())
    }
    LaunchedEffect(Unit) {
        while (true) {
            val stored = loadClockAlarms()
            if (stored != clockState.alarms) clockState = clockState.copy(alarms = stored)
            delay(1000L)
        }
    }
    LaunchedEffect(clockState.isTimerRunning) {
        if (clockState.isTimerRunning) {
            val initial = clockState.timerRemainingSec
            val mark = TimeSource.Monotonic.markNow()
            while (clockState.isTimerRunning) {
                val next = (initial - mark.elapsedNow().inWholeSeconds).coerceAtLeast(0).toInt()
                clockState = clockState.copy(timerRemainingSec = next, isTimerRunning = next > 0)
                if (next == 0) break
                delay(100L)
            }
        }
    }
    LaunchedEffect(clockState.isStopwatchRunning) {
        if (clockState.isStopwatchRunning) {
            val initial = clockState.stopwatchElapsedMs
            val mark = TimeSource.Monotonic.markNow()
            while (clockState.isStopwatchRunning) {
                clockState = clockState.copy(stopwatchElapsedMs = initial + mark.elapsedNow().inWholeMilliseconds)
                delay(30L)
            }
        }
    }

    key(currentLanguage) {
        val timerPrefix = stringResource(Res.string.clock_hub_timer_prefix)
        val alarmPrefix = stringResource(Res.string.clock_hub_alarm_prefix)
        val defaultNoteTitle = stringResource(Res.string.preview_note_title)

        val activeAlarm = clockState.alarms.filter { it.isEnabled }.minByOrNull { nextAlarmDelay(it) }
        val hubClockStatus = when {
            clockState.isTimerRunning -> "$timerPrefix ${formatTimerSeconds(clockState.timerRemainingSec)}"
            activeAlarm != null -> "$alarmPrefix ${activeAlarm.formattedTime()}"
            else -> null
        }

        val topNote = notes.sortedWith(compareByDescending<CoreNote> { it.isPinned }.thenByDescending { it.updatedAt }).firstOrNull()
        val noteTitlePreview = topNote?.let { it.title.ifBlank { defaultNoteTitle } }
        val noteSnippetPreview = topNote?.previewSnippet()

        val todayKey = remember { getMonthGridInfo(0, 0).todayKey }
        val upcomingEvent = remember(calendarEvents, todayKey) {
            calendarEvents
                .filter { it.dateKey >= todayKey }
                .sortedWith(compareBy({ it.dateKey }, { it.time }))
                .firstOrNull()
        }
        val nextEventPreview = upcomingEvent?.let { "${it.time} ${it.title}" }

        MaterialTheme(colors = colors) {
            when (activeTool) {
                CoreToolId.CALCULATOR -> {
                    CalculatorScreen(
                        history = calcHistory,
                        russian = currentLanguage == AppLanguage.RU,
                        onAddHistory = { item ->
                            calcHistory = listOf(item) + calcHistory.take(29)
                            liveState = liveState.copy(
                                lastCalcExpression = item.expression,
                                lastCalcResult = item.result
                            )
                        },
                        onClearHistory = { calcHistory = emptyList() },
                        onBack = { activeTool = null }
                    )
                }

                CoreToolId.CLOCK -> {
                    ClockScreen(
                        state = clockState,
                        onUpdateState = { updated ->
                            if (updated.alarms != clockState.alarms) saveClockAlarms(updated.alarms)
                            if (updated.isTimerRunning != clockState.isTimerRunning) {
                                if (updated.isTimerRunning) scheduleTimer(updated.timerRemainingSec) else cancelTimer()
                            }
                            clockState = updated
                        },
                        onBack = { activeTool = null }
                    )
                }

                CoreToolId.NOTES -> {
                    NotesScreen(
                        notes = notes,
                        onSaveNote = { saved ->
                            val exists = notes.any { it.id == saved.id }
                            notes = if (exists) {
                                notes.map { if (it.id == saved.id) saved else it }
                            } else {
                                listOf(saved) + notes
                            }
                            saveNotes(notes)
                        },
                        onDeleteNote = { id ->
                            notes = notes.filterNot { it.id == id }
                            saveNotes(notes)
                        },
                        onBack = { activeTool = null }
                    )
                }

                CoreToolId.CALENDAR -> {
                    CalendarScreen(
                        events = calendarEvents,
                        onAddEvent = { ev -> calendarEvents = calendarEvents + ev },
                        onDeleteEvent = { id -> calendarEvents = calendarEvents.filterNot { it.id == id } },
                        onBack = { activeTool = null }
                    )
                }

                else -> {
                    HubScreen(
                        tools = tools,
                        liveState = liveState.copy(
                            activeTimer = hubClockStatus,
                            lastNoteTitle = noteTitlePreview,
                            lastNoteSnippet = noteSnippetPreview,
                            nextEvent = nextEventPreview
                        ),
                        currentLanguage = currentLanguage,
                        compact = compact,
                        onCompactChanged = { compact = it },
                        onToggleLanguage = {
                            val next = if (currentLanguage == AppLanguage.EN) AppLanguage.RU else AppLanguage.EN
                            applyAppLocale(next)
                            currentLanguage = next
                        },
                        onToolsReordered = { tools = it },
                        onToggleVisibility = { id ->
                            tools = tools.map { tool ->
                                if (tool.id == id) tool.copy(isVisible = !tool.isVisible) else tool
                            }
                        },
                        onOpenTool = { id ->
                            activeTool = id
                        }
                    )
                }
            }
        }
    }
}
