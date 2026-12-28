package com.saish.nirva.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.saish.nirva.ui.theme.Accent

enum class Mark { Forest, Wildlife, Adventure, Explore, Nature, Send, Copy, Share, Offline }

@Composable
fun NirvaMark(mark: Mark, modifier: Modifier, color: Color = Accent) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, Offset.Zero) {
            val stroke = Stroke(1.45f, cap = StrokeCap.Round)
            fun line(x: Float, y: Float, endX: Float, endY: Float) =
                drawLine(color, Offset(x, y), Offset(endX, endY), stroke.width, StrokeCap.Round)
            fun curve(path: Path.() -> Unit) = drawPath(Path().apply(path), color, style = stroke)
            when (mark) {
                Mark.Forest -> {
                    for ((x, top) in listOf(4f to 11f, 8f to 7f, 12f to 3f, 16f to 8f, 20f to 11f)) {
                        val width = (22f - top) * .18f
                        line(x, top, x, 22f)
                        for (level in listOf(top, top + 4f)) {
                            line(x, level, x - width, level + 5f)
                            line(x, level, x + width, level + 5f)
                        }
                    }
                }
                Mark.Send -> { line(12f, 19f, 12f, 5f); line(12f, 5f, 6f, 11f); line(12f, 5f, 18f, 11f) }
                Mark.Adventure -> for (y in listOf(6f, 12f, 18f)) curve {
                    moveTo(2f, y); cubicTo(6f, y + 5f, 8f, y - 5f, 12f, y)
                    cubicTo(16f, y + 5f, 18f, y - 5f, 22f, y)
                }
                Mark.Wildlife -> {
                    for ((x,y) in listOf(4f to 10f, 9f to 6f, 15f to 6f, 20f to 10f))
                        drawCircle(color, 1.8f, Offset(x,y), style = stroke)
                    curve {
                        moveTo(7f, 15f); quadraticTo(12f, 5f, 17f, 15f)
                        cubicTo(23f, 23f, 14f, 20f, 12f, 19f)
                        cubicTo(8f, 21f, 2f, 22f, 7f, 15f); close()
                    }
                }
                Mark.Explore -> {
                    curve { moveTo(12f, 22f); cubicTo(-8f, 1f, 32f, -6f, 17f, 16f); close() }
                    drawCircle(color, 2.3f, Offset(12f, 9f), style = stroke)
                }
                Mark.Nature -> {
                    curve { moveTo(5f, 18f); cubicTo(0f, 6f, 13f, 6f, 21f, 3f)
                        cubicTo(20f, 15f, 16f, 23f, 5f, 18f); close() }
                    line(3f, 22f, 15f, 10f)
                }
                Mark.Copy -> {
                    curve { moveTo(8f, 8f); lineTo(20f, 8f); lineTo(20f, 21f); lineTo(8f, 21f); close() }
                    curve { moveTo(15f, 4f); lineTo(4f, 4f); lineTo(4f, 17f) }
                }
                Mark.Share -> {
                    line(7f,11f,16f,6f); line(7f,13f,16f,18f)
                    for ((x,y) in listOf(5f to 12f, 18f to 5f, 18f to 19f))
                        drawCircle(color, 2.5f, Offset(x,y), style = stroke)
                }
                Mark.Offline -> {
                    line(3f, 3f, 21f, 21f)
                    curve { moveTo(2f, 9f); quadraticTo(4f, 7f, 6f, 7f)
                        moveTo(10f, 6f); quadraticTo(17f, 5f, 22f, 9f)
                        moveTo(6f, 13f); quadraticTo(9f, 11f, 11f, 11f) }
                    drawCircle(color, 1.7f, Offset(12f, 17f))
                }
            }
        }
    }
}
