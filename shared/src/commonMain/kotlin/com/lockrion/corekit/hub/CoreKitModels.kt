package com.lockrion.corekit.hub

import androidx.compose.ui.graphics.Color
import com.lockrion.corekit.ui.theme.CoreKitColors
import corekit.shared.generated.resources.*
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource

enum class CoreToolId {
    CALCULATOR,
    CLOCK,
    NOTES,
    CALENDAR,
    CONVERTER,
    QR,
    PASSWORD,
    RECORDER,
    FLASHLIGHT,
    MEASUREMENT,
    SCANNER,
    RANDOMIZER
}

@OptIn(ExperimentalResourceApi::class)
data class CoreToolCard(
    val id: CoreToolId,
    val titleRes: StringResource,
    val subtitleRes: StringResource,
    val accentColor: Color,
    val isVisible: Boolean = true
)

data class HubLivePreviewState(
    val converterPreview: String = "cm → m",
    val currentTime: String = "16:00",
    val currentSeconds: String = "00",
    val activeTimer: String? = null,
    val dayNumber: String = "23",
    val monthAndWeekday: String = "ДЕКАБРЬ • СР",
    val nextEvent: String? = null,
    val lastNoteTitle: String? = null,
    val lastNoteSnippet: String? = null,
    val lastCalcExpression: String = "128 × 4",
    val lastCalcResult: String = "512"
)

// Release allowlist: enable additional modules here after verification.
internal val releasedCoreToolIds = setOf(
    CoreToolId.CALCULATOR,
    CoreToolId.CLOCK,
    CoreToolId.NOTES,
    CoreToolId.CALENDAR
)

@OptIn(ExperimentalResourceApi::class)
fun defaultCoreTools(): List<CoreToolCard> = listOf(
    CoreToolCard(
        id = CoreToolId.CALCULATOR,
        titleRes = Res.string.tool_calc_title,
        subtitleRes = Res.string.tool_calc_sub,
        accentColor = CoreKitColors.EmeraldPrimary
    ),
    CoreToolCard(
        id = CoreToolId.CLOCK,
        titleRes = Res.string.tool_clock_title,
        subtitleRes = Res.string.tool_clock_sub,
        accentColor = CoreKitColors.MintAccent
    ),
    CoreToolCard(
        id = CoreToolId.NOTES,
        titleRes = Res.string.tool_notes_title,
        subtitleRes = Res.string.tool_notes_sub,
        accentColor = CoreKitColors.LimeAccent
    ),
    CoreToolCard(
        id = CoreToolId.CALENDAR,
        titleRes = Res.string.tool_calendar_title,
        subtitleRes = Res.string.tool_calendar_sub,
        accentColor = CoreKitColors.AmberAccent
    ),
    CoreToolCard(CoreToolId.CONVERTER, Res.string.tool_converter_title, Res.string.tool_converter_sub, Color(0xFF54A8FF)),
    CoreToolCard(CoreToolId.QR, Res.string.tool_qr_title, Res.string.tool_qr_sub, Color(0xFFB39DFF)),
    CoreToolCard(CoreToolId.PASSWORD, Res.string.tool_password_title, Res.string.tool_password_sub, Color(0xFFE89D55)),
    CoreToolCard(CoreToolId.RECORDER, Res.string.tool_recorder_title, Res.string.tool_recorder_sub, Color(0xFFF47786)),
    CoreToolCard(CoreToolId.FLASHLIGHT, Res.string.tool_flashlight_title, Res.string.tool_flashlight_sub, Color(0xFFFFD65A)),
    CoreToolCard(CoreToolId.MEASUREMENT, Res.string.tool_measurement_title, Res.string.tool_measurement_sub, Color(0xFF81C7FF)),
    CoreToolCard(CoreToolId.SCANNER, Res.string.tool_scanner_title, Res.string.tool_scanner_sub, Color(0xFF78D9B0)),
    CoreToolCard(CoreToolId.RANDOMIZER, Res.string.tool_randomizer_title, Res.string.tool_randomizer_sub, Color(0xFFD99AF5))
).filter { it.id in releasedCoreToolIds }
