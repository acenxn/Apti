package com.acenxn.apti.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun TopicMark(id: String) {
    val (symbol, ink) = when (id) {
        "speed" -> "x²" to Color(0xFF3659D9)
        "percent" -> "%" to Color(0xFF087954)
        "profit" -> "↗" to Color(0xFFAD4E11)
        "ratio" -> "a:b" to Color(0xFF7844C6)
        "work" -> "1/t" to Color(0xFF087388)
        "averages" -> "Σ" to Color(0xFFC03061)
        "motion" -> "v" to Color(0xFF275CA2)
        else -> "+" to MaterialTheme.colorScheme.primary
    }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val color = if (isDark) lerp(ink, Color.White, 0.58f) else ink
    Box(Modifier.size(46.dp).background(color.copy(alpha = 0.12f), RoundedCornerShape(15.dp))
        .clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Text(symbol, color = color, style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black, maxLines = 1)
    }
}

@Composable
fun Arrow(back: Boolean = false) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(20.dp)) {
        rotate(if (back) 180f else 0f) {
            val u = size.width / 20
            fun segment(x: Float, y: Float) =
                drawLine(color, Offset(x * u, y * u), Offset(17 * u, 10 * u), 2 * u, StrokeCap.Round)
            segment(3f, 10f)
            segment(11f, 4f)
            segment(11f, 16f)
        }
    }
}

@Composable
fun Stopwatch(modifier: Modifier) {
    Canvas(modifier) {
        val s = size.minDimension / 120
        val mint = Color(0xFF69F4D5)
        val navy = Color(0xFF122D90)
        val c = Offset(60*s, 66*s)
        drawCircle(Color.White.copy(alpha = .09f), 59*s)
        rotate(14f, c) {
            drawRoundRect(mint, Offset(49*s, 5*s), Size(22*s, 10*s), CornerRadius(4*s))
            drawRect(mint, Offset(56*s, 14*s), Size(8*s, 9*s))
            rotate(45f, c) {
                drawRoundRect(Color.White, Offset(53*s, 14*s), Size(14*s, 10*s), CornerRadius(3*s))
            }
            drawCircle(navy, 46*s, c + Offset(1*s, 5*s))
            drawCircle(Color.White, 46*s, c)
            drawCircle(Color(0xFFDEE9FF), 39*s, c)
            drawArc(mint, -90f, 115f, true, Offset(21*s, 27*s), Size(78*s, 78*s))
            repeat(12) {
                rotate(it * 30f, c) {
                    drawLine(navy, Offset(60*s, 32*s), Offset(60*s, 36*s), 2*s, StrokeCap.Round)
                }
            }
            drawLine(navy, c, Offset(79*s, 46*s), 5*s, StrokeCap.Round)
            drawCircle(navy, 6*s, c)
        }
    }
}
