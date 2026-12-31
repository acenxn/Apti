package com.acenxn.apti.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

internal val mint = Color(0xFF83F6D5)
internal val indigo = Color(0xFF222365)
internal val gradient = com.acenxn.apti.ui.components.violetSky

@Composable
internal fun MathCards(symbol: String, modifier: Modifier) {
    val spin = remember { Animatable(0f) }
    LaunchedEffect(symbol) {
        spin.snapTo(0f)
        spin.animateTo(1f, spring(dampingRatio = .64f, stiffness = 155f))
    }
    BoxWithConstraints(modifier.aspectRatio(1f).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        val unit = maxWidth / 100
        Canvas(Modifier.fillMaxSize()) {
            val u = size.width / 100
            rotate(-28f) {
                drawOval(Color.White.copy(alpha = .38f), Offset(0f, 23*u), Size(100*u, 54*u), style = Stroke(u))
            }
            drawCircle(mint, 3*u, Offset(86*u, 18*u))
            drawCircle(Color.White, 2*u, Offset(8*u, 77*u))
            fun star(x: Float, y: Float, r: Float) {
                repeat(2) { rotate(90f*it, Offset(x*u,y*u)) {
                    drawLine(Color(0xFFFFDB7E), Offset((x-r)*u,y*u), Offset((x+r)*u,y*u), 2.4f*u, StrokeCap.Round)
                } }
            }
            star(19f, 19f, 5f)
            star(81f, 85f, 4f)
        }
        @Composable fun tile(value: String, dx: Int, dy: Int, angle: Float, color: Color, width: Int) {
            Box(Modifier.offset(unit*dx, unit*dy).rotate(angle*spin.value)
                .size(unit*width).background(color, RoundedCornerShape(26)), contentAlignment = Alignment.Center) {
                Text(value, fontWeight = FontWeight.Black, color = indigo,
                    fontSize = (unit.value*width*.57f).sp, maxLines = 1)
            }
        }
        tile("×", -24, -6, -20f, Color(0xFFFFC66A), 39)
        tile("−", 14, -19, 15f, Color.White, 40)
        tile(symbol, 6, 15, -9f, mint, 48)
    }
}

@Composable
internal fun Badge(symbol: String, selected: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val tint = when (symbol) {
        "✓", "+", "÷" -> Color(0xFF9AF6D9)
        "−", "×" -> Color(0xFFFFD7A1)
        "%" -> Color(0xFFFFC8DC)
        else -> colors.primaryContainer
    }
    val shape = when (symbol) {
        "✓", "÷" -> RoundedCornerShape(50)
        "−", "×" -> RoundedCornerShape(18.dp, 8.dp, 18.dp, 8.dp)
        else -> RoundedCornerShape(16.dp)
    }
    Box(Modifier.size(46.dp).background(if (selected) colors.primary else tint,
        shape).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Text(symbol, style = MaterialTheme.typography.headlineSmall, color = when {
            selected -> colors.onPrimary
            tint == colors.primaryContainer -> colors.onPrimaryContainer
            else -> indigo
        })
    }
}

internal enum class Tab { Home, Learn, Train, Progress }

@Composable
internal fun TabIcon(tab: Tab) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(24.dp)) {
        val u = size.width / 24
        val stroke = Stroke(2*u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(vararg p: Int) {
            val path = Path()
            path.moveTo(p[0]*u,p[1]*u)
            for (i in 2 until p.size step 2) path.lineTo(p[i]*u,p[i+1]*u)
            drawPath(path, color, style = stroke)
        }
        when (tab) {
            Tab.Home -> line(3,10,12,3,21,10,21,21,15,21,15,14,9,14,9,21,3,21,3,10)
            Tab.Learn -> {
                line(12,6,8,4,2,4,2,18,8,18,12,20,16,18,22,18,22,4,16,4,12,6,12,20)
            }
            Tab.Train -> line(14,2,4,14,11,14,10,22,20,10,13,10,14,2)
            Tab.Progress -> {
                line(4,20,4,15)
                line(12,20,12,10)
                line(20,20,20,4)
            }
        }
    }
}
