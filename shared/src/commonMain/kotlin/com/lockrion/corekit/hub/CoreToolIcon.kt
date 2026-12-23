package com.lockrion.corekit.hub

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

/** Shared, resolution-independent line icons. No platform fonts or extra dependencies. */
@Composable
internal fun CoreToolIcon(id: CoreToolId, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val unit = minOf(size.width, size.height) / 24f
        val origin = Offset((size.width - 24f * unit) / 2f, (size.height - 24f * unit) / 2f)
        fun point(x: Float, y: Float) = origin + Offset(x * unit, y * unit)
        val stroke = Stroke(width = 1.65f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(x: Float, y: Float, a: Float, b: Float) = drawLine(color, point(x,y), point(a,b), stroke.width, StrokeCap.Round)
        fun rect(x: Float, y: Float, a: Float, b: Float) = drawRect(color, point(x,y), Size((a-x)*unit,(b-y)*unit), style = stroke)
        fun circle(x: Float, y: Float, r: Float) = drawCircle(color, r*unit, point(x,y), style = stroke)
        fun dot(x: Float, y: Float) = drawCircle(color, 1.1f*unit, point(x,y))
        fun poly(vararg xy: Float) {
            val path = Path()
            val first = point(xy[0], xy[1]); path.moveTo(first.x, first.y)
            for (i in 2 until xy.size step 2) { val p = point(xy[i], xy[i+1]); path.lineTo(p.x,p.y) }
            drawPath(path, color, style = stroke)
        }
        when (id) {
            CoreToolId.CALCULATOR -> { rect(5f, 2f, 19f, 22f); rect(8f, 5f, 16f, 9f); for (x in listOf(8f, 12f, 16f)) for (y in listOf(13f, 17f)) dot(x,y) }
            CoreToolId.CLOCK -> { circle(12f,12f,9f); line(12f,6f,12f,12f); line(12f,12f,16f,14f) }
            CoreToolId.NOTES -> { rect(5f,3f,20f,21f); for (y in listOf(7f,12f,17f)) { line(3f,y,7f,y); line(10f,y,16f,y) } }
            CoreToolId.CALENDAR -> { rect(3f,5f,21f,21f); line(3f,10f,21f,10f); line(8f,2f,8f,7f); line(16f,2f,16f,7f); for (x in listOf(8f,12f,16f)) for (y in listOf(14f,18f)) dot(x,y) }
            CoreToolId.CONVERTER -> { poly(3f,7f,21f,7f,16f,2f); line(21f,7f,16f,12f); poly(21f,17f,3f,17f,8f,12f); line(3f,17f,8f,22f) }
            CoreToolId.QR -> { for ((x,y) in listOf(3f to 3f, 15f to 3f, 3f to 15f)) { rect(x,y,x+6f,y+6f); dot(x+3f,y+3f) }; poly(15f,15f,15f,21f,21f,21f); poly(18f,15f,21f,15f,21f,18f); dot(18f,18f) }
            CoreToolId.PASSWORD -> { rect(4f,10f,20f,21f); poly(8f,10f,8f,5f,10f,3f,14f,3f,16f,5f,16f,10f); circle(12f,15f,1.5f); line(12f,16.5f,12f,18f) }
            CoreToolId.RECORDER -> { rect(9f,2f,15f,14f); poly(5f,10f,5f,14f,8f,18f,16f,18f,19f,14f,19f,10f); line(12f,18f,12f,22f); line(8f,22f,16f,22f) }
            CoreToolId.FLASHLIGHT -> { poly(8f,21f,8f,11f,5f,7f,5f,3f,19f,3f,19f,7f,16f,11f,16f,21f,8f,21f); line(5f,7f,19f,7f); dot(12f,15f) }
            CoreToolId.MEASUREMENT -> { poly(3f,16f,16f,3f,21f,8f,8f,21f,3f,16f); line(7f,12f,10f,15f); line(11f,8f,14f,11f); line(15f,4f,18f,7f) }
            CoreToolId.SCANNER -> { poly(3f,8f,3f,3f,8f,3f); poly(16f,3f,21f,3f,21f,8f); poly(21f,16f,21f,21f,16f,21f); poly(8f,21f,3f,21f,3f,16f); rect(8f,6f,16f,18f); line(2f,12f,22f,12f) }
            CoreToolId.RANDOMIZER -> { rect(3f,3f,21f,21f); for ((x,y) in listOf(7f to 7f,17f to 7f,12f to 12f,7f to 17f,17f to 17f)) dot(x,y) }
        }
    }
}
