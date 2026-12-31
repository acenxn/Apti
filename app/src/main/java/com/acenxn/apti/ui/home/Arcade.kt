package com.acenxn.apti.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.*
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import kotlin.math.*

private fun DrawScope.medalStar(c: Offset, r: Float, color: Color) {
    val star = Path()
    repeat(10) {
        val a = it * PI.toFloat()/5 - PI.toFloat()/2
        val d = if (it%2 == 0) r else r*.57f
        val pt = c + Offset(d*cos(a), d*sin(a))
        if (it == 0) star.moveTo(pt.x,pt.y) else star.lineTo(pt.x,pt.y)
    }
    star.close()
    drawPath(star, color)
    drawPath(star, color, style = Stroke(r*.15f, join = StrokeJoin.Round))
}

@Composable
private fun Prize(cup: Boolean, modifier: Modifier) {
    val wave = rememberInfiniteTransition()
    val angle = wave.animateFloat(-1f,1f,infiniteRepeatable(tween(1800), RepeatMode.Reverse))
    Canvas(modifier) {
        val u = size.minDimension/90f
        scale(u, Offset.Zero) {
            translate(0f,angle.value*3f) {
                val c = Offset(45f,45f)
                drawCircle(Color.White.copy(.18f),38f,c)
                rotate(if (cup) 9f else 16f + angle.value*7f, c) {
                    if (cup) {
                        drawRoundRect(gold, Offset(10f,20f), Size(70f,28f), CornerRadius(14f), style = Stroke(6f))
                        drawRoundRect(gold, Offset(40f,44f), Size(10f,24f), CornerRadius(5f))
                        drawRoundRect(Color(0xFFFF9C30),Offset(26f,61f),Size(38f,9f),CornerRadius(4f))
                        drawRoundRect(night,Offset(22f,67f),Size(46f,10f),CornerRadius(4f))
                        drawPath(Path().apply {
                            moveTo(19f,17f); lineTo(71f,17f)
                            cubicTo(68f,74f,22f,74f,19f,17f)
                        }, Brush.linearGradient(listOf(Color(0xFFFFFA91),Color(0xFFFFB535)), Offset(20f,35f), Offset(57f,56f)))
                        drawLine(Color(0xFFFFF3A4),Offset(20f,17f),Offset(70f,17f),6f,StrokeCap.Round)
                        medalStar(Offset(45f,35f),11f,Color(0xFF9E4909))
                    } else {
                        repeat(3) { i ->
                            drawLine(listOf(ice,Color(0xFFA996FF),Color.White)[i],
                                Offset(-9f+i*14f,70f+i*6f),Offset(44f,39f+i*6f),7f,StrokeCap.Round)
                        }
                        medalStar(c + Offset(0f,4f),31f,Color(0xFFFF902C))
                        medalStar(c,31f,gold)
                        for (x in listOf(39f,51f)) drawLine(night,Offset(x,40f),Offset(x,46f),4f,StrokeCap.Round)
                        drawArc(night,0f,180f,false,Offset(42f,46f),Size(6f,6f),style=Stroke(2f))
                    }
                }
                medalStar(Offset(14f,8f),5f,Color.White)
                medalStar(Offset(83f,57f),5f,Color.White)
            }
        }
    }
}

@Composable
internal fun Games(best: Int, open: (Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(IntrinsicSize.Max)) {
        for (exam in listOf(false,true)) {
            val palette = if (exam) listOf(Color(0xFFFFC5CF),Color(0xFFFFADA0))
                else listOf(Color(0xFF9EF2F2),Color(0xFF79D6EA))
            PlayTile(onClick = { open(exam) }, modifier = Modifier.weight(1f).fillMaxHeight(),
                contentColor = night) {
                Column(Modifier.background(Brush.linearGradient(palette)).padding(14.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Prize(exam, Modifier.size(77.dp).align(Alignment.CenterEnd))
                        Canvas(Modifier.size(29.dp)) {
                            drawCircle(night)
                            val r = size.width
                            drawPath(Path().apply {
                                moveTo(.41f*r,.31f*r); lineTo(.7f*r,.5f*r); lineTo(.41f*r,.69f*r)
                            }, Color.White)
                        }
                    }
                    Text(if (exam) "Placement run" else "Star Dash", style = MaterialTheme.typography.titleMedium)
                    Text(if (exam) "6 topics · 6 min" else if (best>0) "Best · $best pts" else "60 s · Yes or no",
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
internal fun Arcade(bank: ContentBank, open: (String) -> Unit) {
    val labels = listOf("Keypad sprint", "Match pairs", "Step builder", "Speed duel")
    val symbols = listOf("123","⇄","?", "≷")
    val palette = listOf(Color(0xFFD4C6FF), ice, Color(0xFFFFDDA3), Color(0xFFFFC3DA))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Engine.entries.chunked(2).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                group.forEach { engine ->
                    val i = engine.ordinal
                    PlayTile({ open(bank.practice.filter { it.engine == engine }.random().id) },
                        Modifier.weight(1f), color = palette[i], contentColor = night) {
                        Column(Modifier.padding(14.dp)) {
                            Text(symbols[i], style = MaterialTheme.typography.headlineSmall)
                            Text(labels[i], style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PathMeter(count: Int, total: Int, focus: Focus, change: () -> Unit) {
    val fill by animateFloatAsState(count.toFloat()/total)
    Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator({ fill }, Modifier.size(62.dp), strokeWidth = 6.dp,
                    trackColor = MaterialTheme.colorScheme.primary.copy(.14f))
                Text("$count/$total", style = MaterialTheme.typography.titleMedium)
            }
            Column(Modifier.weight(1f)) {
                Text("Your path", style = MaterialTheme.typography.titleLarge)
                Text(focus.title + " first  ·  $count of $total complete", style = MaterialTheme.typography.bodyMedium)
                TextButton(change, contentPadding = PaddingValues(0.dp)) { Text("Change focus") }
            }
        }
    }
}

@Composable
internal fun PersonalBests(days: Int, points: Int) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (streak in listOf(true, false)) {
            Surface(Modifier.weight(1f).fillMaxHeight(), RoundedCornerShape(24.dp),
                if (streak) Color(0xFFFFE4AB) else Color(0xFFC8F4FF), night) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Prize(streak, Modifier.size(48.dp))
                    Text(if (streak) "Best streak" else "Star Dash best", style = MaterialTheme.typography.labelLarge)
                    Text(if (!streak) "$points pts" else if (days == 1) "1 day" else "$days days",
                        style = MaterialTheme.typography.headlineSmall)
                }
            }
        }
    }
}
