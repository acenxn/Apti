package com.acenxn.apti.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp
import kotlin.math.*

val ice = Color(0xFF97FFDC)
val night = Color(0xFF23144E)
val gold = Color(0xFFFFD363)
val violetSky = Brush.linearGradient(listOf(Color(0xFF382090), Color(0xFF5933D9), Color(0xFF9464FB)))
val deepSky = Brush.verticalGradient(listOf(Color(0xFF15113E), Color(0xFF372692), Color(0xFF7251D5)))

private fun DrawScope.star(x: Float, y: Float, r: Float, color: Color) {
    drawPath(Path().apply {
        moveTo(x, y-r)
        quadraticTo(x+.12f*r, y-.12f*r, x+r, y)
        quadraticTo(x+.12f*r, y+.12f*r, x, y+r)
        quadraticTo(x-.12f*r, y+.12f*r, x-r, y)
        quadraticTo(x-.12f*r, y-.12f*r, x, y-r)
    }, color)
}

@Composable
fun Sky(modifier: Modifier, scenery: Boolean = true) {
    val motion = rememberInfiniteTransition()
    val drift = motion.animateFloat(0f, 1f, infiniteRepeatable(tween(16000, easing = LinearEasing)))
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = drift.value
        repeat(34) { i ->
            val x = ((i * 47 % 101) / 101f + t * (1 + i%2)) % 1f * w
            val y = (i*71 % 97) / 97f * h
            val a = (.43f + .26f*sin(i + t*6.2832f)) * if (x < .55f*w) .35f else 1f
            if (i%5 == 0) star(x, y, 5.dp.toPx(), Color.White.copy(a))
            else drawCircle(Color.White.copy(a), (1+i%2*.5f).dp.toPx(), Offset(x,y))
        }
        if (scenery) {
            repeat(3) { layer ->
                val y = h * (.68f + layer*.09f)
                val path = Path().apply {
                    moveTo(0f,h)
                    lineTo(0f,y)
                    cubicTo(w*.27f,y-.09f*h,w*.33f,y+.24f*h,w*.68f,y)
                    quadraticTo(.89f*w,y-.17f*h,w,y-.08f*h)
                    lineTo(w,h)
                    close()
                }
                drawPath(path, Color(0xFF211560).copy(.17f + .10f*layer))
            }
        }
    }
}

@Composable
fun Planet(modifier: Modifier, happy: Boolean = false) {
    val float = rememberInfiniteTransition()
    val phase = float.animateFloat(0f, 1f, infiniteRepeatable(tween(4300, easing = LinearEasing)))
    val arrival = remember { Animatable(.64f) }
    LaunchedEffect(Unit) { arrival.animateTo(1f, spring(.62f, 260f)) }
    Canvas(modifier.aspectRatio(1f)) {
        val s = size.minDimension/160f
        val t = phase.value*2f*PI.toFloat()
        scale(s*arrival.value, Offset.Zero) {
            translate(0f, 4f*sin(t)) {
                star(24f,40f,11f,gold)
                star(134f,111f,9f,Color.White)
                star(106f,13f,5f,ice)
                val c = Offset(80f,80f)
                rotate(-22f + 3f*sin(t),c) {
                    val ring = Offset(3f,60f)
                    val bounds = Size(154f,47f)
                    drawArc(gold,180f,180f,false,ring,bounds,style=Stroke(8f))
                    drawCircle(Brush.radialGradient(listOf(Color(0xFFC6FFE4),ice,Color(0xFF25D9BB),Color(0xFF1687C0)),
                        Offset(67f,52f),86f),54f,c)
                    drawArc(Color.White.copy(.65f),205f,63f,false,Offset(34f,34f),Size(92f,92f),style=Stroke(3f,cap=StrokeCap.Round))
                    drawArc(Color(0xFFFF915A),0f,180f,false,ring+Offset(0f,4f),bounds,style=Stroke(8f))
                    drawArc(gold,0f,180f,false,ring,bounds,style=Stroke(9f,cap=StrokeCap.Round))
                    drawArc(Color(0xFFFFF1BC),60f,90f,false,ring-Offset(0f,3f),bounds,style=Stroke(2f))
                }
                rotate(-9f+3f*cos(t),c) {
                    for (x in listOf(57f,91f)) {
                        if (happy || phase.value in .63f.. .662f)
                            drawArc(night,190f,160f,false,Offset(x-5f,66f),Size(10f,10f),style=Stroke(4f,cap=StrokeCap.Round))
                        else {
                            drawRoundRect(night, Offset(x-4f,61f),Size(9f,16f),CornerRadius(5f))
                            drawCircle(Color.White,1.7f,Offset(x+1f,65f))
                        }
                        drawOval(Color(0xFFFF9EAE), Offset(x-6f,80f),Size(12f,6f))
                    }
                    drawArc(night,0f,180f,false,Offset(68f,71f),Size(13f,12f),style=Stroke(3.5f,cap=StrokeCap.Round))
                }
                val moon = Offset(80f+68f*cos(t),80f+65f*sin(t))
                drawCircle(Color(0xFFFF829D),7f,moon)
                drawCircle(Color(0xFFFFCFCA),2.5f,moon-Offset(2f,2f))
            }
        }
    }
}

// A finite burst so the last frame is still and never captures touch events.
@Composable
fun Burst(modifier: Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(950, easing = LinearOutSlowInEasing)) }
    Canvas(modifier) {
        val t = progress.value
        if (t >= 1f) return@Canvas
        repeat(24) { i ->
            val angle = i * 2.4f
            val r = size.minDimension * (.18f + t * (.45f + .1f*(i%4)))
            val pos = center + Offset(cos(angle)*r,sin(angle)*r+size.height*.23f*t*t)
            val tint = when(i%3) { 0 -> ice; 1 -> gold; else -> Color(0xFFFF8BAD) }
            rotate(i*27f+340*t,pos) {
                drawRoundRect(tint.copy(1-t*t),pos,Size(5.dp.toPx(),11.dp.toPx()),CornerRadius(3f))
            }
        }
    }
}
