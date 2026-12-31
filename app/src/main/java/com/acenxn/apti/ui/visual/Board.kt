package com.acenxn.apti.ui.visual

import android.graphics.Paint
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.*
import com.acenxn.apti.R
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import kotlin.math.*

/** All boards use a 320 x 200 stage. Only the draw phase reads the animation clock. */
@Composable
internal fun MotionBoard(round: VisualRound, move: Int, replay: Int, modifier: Modifier = Modifier,
                         reveal: Boolean = true) {
    val resources = LocalResources.current
    val paint = remember(resources) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = resources.getFont(R.font.nunito800)
            textAlign = Paint.Align.CENTER
        }
    }
    val phase = remember(round) { Animatable(move.toFloat()) }
    LaunchedEffect(move, replay, round) {
        phase.snapTo(move.toFloat())
        phase.animateTo(move + 1f, tween(1470, 240, easing = FastOutSlowInEasing))
    }
    val cue = if (move == 0) round.first else round.last
    Canvas(modifier.aspectRatio(1.6f).semantics {
        contentDescription = round.question + ". " + cue.calculation +
            if (reveal) " = ${cue.display(cue.value)}" else " = ?"
    }) {
        scale(size.width / 320f, Offset.Zero) {
            val stage = Board(this, paint, phase.value, reveal, move)
            with(stage) {
                when (val p = round.picture) {
                    is Picture.Transfer -> transfer(p)
                    is Picture.Jumps -> jumps(p)
                    is Picture.Rows -> rewrite(p)
                    is Picture.Factors -> factors(p)
                    is Picture.Groups -> groups(p)
                    is Picture.Split -> split(p)
                    is Picture.Parts -> parts(p)
                    is Picture.Mean -> mean(p)
                    is Picture.Ages -> ages(p)
                    is Picture.Route -> route(p)
                    is Picture.Tank -> tank(p)
                    is Picture.Steps -> interest(p)
                    is Picture.Week -> week(p)
                    is Picture.Clock -> clock(p)
                    is Picture.Shape -> shape(p)
                    is Picture.Pairs -> pairs(p)
                    is Picture.Blend -> blend(p)
                    is Picture.Chance -> chance(p)
                    is Picture.Sequence -> sequence(p)
                }
            }
        }
    }
}

internal val coral = Color(0xFFFF9FAF)
internal val sky = Color(0xFF91D9FF)
internal val glass = Color.White.copy(.14f)

internal class Board(val canvas: DrawScope, private val ink: Paint, phase: Float, val reveal: Boolean, val move: Int) {
    val a = phase.coerceIn(0f,1f)
    val b = (phase - 1).coerceIn(0f,1f)
    val firstKnown get() = move > 0 || reveal
    fun label(value: Any, x: Float, y: Float, tint: Color = Color.White, size: Float = 18f, width: Float = 300f) {
        val text = value.toString()
        ink.color = tint.toArgb()
        ink.textSize = size
        val measured = ink.measureText(text)
        if (measured > width) ink.textSize *= width / measured
        canvas.drawContext.canvas.nativeCanvas.drawText(text, x, y-(ink.descent()+ink.ascent())/2, ink)
    }
    fun line(x: Float, y: Float, x2: Float, y2: Float, color: Color = Color.White, w: Float = 2f) =
        canvas.drawLine(color, Offset(x,y), Offset(x2,y2), w, StrokeCap.Round)
    fun dot(x: Float, y: Float, r: Float, tint: Color) = canvas.drawCircle(tint, r, Offset(x,y))
    fun rect(x: Float, y: Float, w: Float, h: Float, tint: Color, r: Float = 6f) {
        if (w>0 && h>0) canvas.drawRoundRect(tint, Offset(x,y), Size(w,h), CornerRadius(minOf(r,w/2,h/2)))
    }
    fun chip(value: Any, x: Float, y: Float, tint: Color, width: Float = 62f) {
        rect(x-width/2,y-18,width,36f,tint,12f)
        label(value,x,y,night,19f,width-6)
    }
    fun arrow(x: Float, y: Float, x2: Float, y2: Float, tint: Color = ice) {
        line(x,y,x2,y2,tint,3f)
        val angle = atan2(y2-y,x2-x)
        for (shift in listOf(-.6f,.6f)) line(x2,y2,x2-8*cos(angle+shift),y2-8*sin(angle+shift),tint,3f)
    }
}

internal fun Board.transfer(p: Picture.Transfer) {
    fun slot(i: Int, tray: Int) = Offset(30f+28*(i%5)+148*tray, 66f+31*(i/5))
    val missing = 10-p.left
    val keep = p.right-missing
    repeat(2) { tray ->
        rect(14f+148*tray,48f,144f,67f,glass,14f)
        repeat(10) { i ->
            val pos = slot(i,tray)
            dot(pos.x,pos.y,10f,night.copy(.62f))
        }
    }
    fun bead(pos: Offset, tint: Color) {
        dot(pos.x,pos.y+2,10f,night.copy(.3f))
        dot(pos.x,pos.y,10f,tint)
        dot(pos.x-3,pos.y-3,3f,Color.White.copy(.55f))
    }
    repeat(p.left) { bead(slot(it,0),ice) }
    repeat(keep) { bead(slot(it,1),gold) }
    repeat(missing) { i ->
        val from = slot(p.right-i-1,1)
        val to = slot(p.left+i,0)
        val t = (a*1.4f-i*.4f/missing).coerceIn(0f,1f)
        bead(from+(to-from)*t-Offset(0f, sin(PI.toFloat()*t)*41),gold)
    }
    label("${p.left} + $missing = 10",160f,17f,gold,16f)
    val moved = (missing*a).roundToInt()
    chip(p.left + moved,86f + 26*b,146f,ice)
    label("+",160f,146f)
    chip(if (firstKnown || moved < missing) p.right-moved else "?",234f - 26*b,146f,gold)
    if (b > 0) line(96f,176f,96f+128*b,176f,ice,4f)
}

internal fun Board.jumps(p: Picture.Jumps) {
    // Separate the short correction from the main jump, even at a scale of hundreds.
    val ordered = listOf(p.start,p.via,p.end).sorted()
    fun at(n: Int) = 44f + ordered.indexOf(n)*116f
    val left = at(p.start)
    val mid = at(p.via)
    val end = at(p.end)
    line(14f,106f,306f,106f,Color.White.copy(.4f))
    fun hop(x: Float, to: Float, amount: Int, t: Float, top: Boolean, tint: Color) {
        val height = if (top) -62f else 59f
        fun y(k: Float) = 106f+sin(k*PI.toFloat())*height
        val path = Path().apply {
            moveTo(x,106f)
            repeat(40) { i ->
                val k = (i+1)*t/40
                lineTo(x+(to-x)*k,y(k))
            }
        }
        canvas.drawPath(path,tint,style = Stroke(4f,cap=StrokeCap.Round))
        dot(x+(to-x)*t,y(t),7f,tint)
        label(if (amount>0) "+$amount" else "−${-amount}",(x+to)/2,if(top) 22f else 184f,tint)
    }
    hop(left,mid,p.via-p.start,a,true,ice)
    if (move == 1) hop(mid,end,p.end-p.via,b,false,gold)
    chip(p.start,left,106f,sky)
    chip(if (firstKnown && a>.85f) p.via else "?",mid,106f,ice)
    if (move == 1) chip(if (reveal && b>.85f || p.gap) p.end else "?",end,106f,gold)
}

internal fun Board.rewrite(p: Picture.Rows) {
    fun row(text: String, y: Float, t: Float, color: Color) {
        if (t<=0f) return
        val tokens = text.trim().split(Regex(" +"))
        val weights = tokens.map { max(1f, it.length*.65f+.55f) }
        val unit = min(52f,288f/weights.sum())
        var x = (320 - weights.sum()*unit)/2
        tokens.forEachIndexed { i, token ->
            val w = weights[i]*unit
            val local = (t*1.4f-.4f*i/tokens.size).coerceIn(0f,1f)
            val cy = y - 35*(1-local)
            val cx = 160+(x+w/2-160)*local
            val op = token in listOf("×","÷","+","−","→","=", "≠")
            if (!op) rect(cx-w/2+2,cy-18,w-4,36f,color.copy(local),10f)
            label(token,cx,cy,if (op) Color.White.copy(local) else night.copy(local),20f,w-7)
            x += w
        }
    }
    row(p.initial,33f,1f,sky)
    arrow(160f,58f,160f,74f)
    row(p.middle,100f,a,ice)
    if (move==1) {
        arrow(160f,126f,160f,142f,gold)
        row(p.final,168f,b,gold)
    }
}

internal fun Board.split(p: Picture.Split) {
    chip(p.total,160f,24f,sky)
    val share = p.total/p.groups
    repeat(p.groups) { i ->
        val x = 85f + 150*i
        line(160f,44f,160+(x-160)*a,44f+26*a,ice,3f)
        if (a>.6f) chip(if(firstKnown) share else "?",x,88f,ice)
        if (move==1) repeat(p.perGroup) { j ->
            val next = x + (j-(p.perGroup-1)*.5f)*48
            line(x,107f,x+(next-x)*b,107+35*b,gold,3f)
            if (b>.7f) chip(if(reveal) share/p.perGroup else "?",next,163f,gold,44f)
        }
    }
}

internal fun Board.parts(p: Picture.Parts) {
    val w = 280f/max(p.count,p.take)
    label(p.whole,20+w*p.count/2,27f,ice,22f)
    rect(20f,56f,w*p.count-2,55f,sky.copy(.25f))
    repeat(max(p.count,p.take)) { i ->
        val tint = when {
            i >= p.count -> gold.copy(b)
            p.extra<0 && i>=p.take -> coral.copy(1f-.75f*b)
            i<p.take -> lerp(ice,gold,b)
            else -> ice.copy(1f-.7f*b)
        }
        val y = if (i<p.take) 56+20*b else 56f
        rect(20+w*i,y,w-2*a,55f,tint,7*a)
        if (i<p.count && a>.8f && w>33) label(if (p.extra!=0) "20%" else if(p.count==4) "25%" else if (i<p.take) "A" else "B",20+w*(i+.5f),y+27,night,15f,w-3)
    }
    val end = 20+w*p.take-2
    line(20f,144f,end,144f,gold,3f)
    line(20f,136f,20f,144f,gold,3f)
    line(end,136f,end,144f,gold,3f)
    label(if(p.extra==0) p.label else if(p.extra>0) "120%" else "80%",max(42f,(20+end)/2),171f,gold,20f)
}

// Two aligned bars show the common unit. Repeating them reaches the first shared endpoint.
internal fun Board.factors(p: Picture.Factors) {
    val w = 43f
    for (row in 0..1) {
        val count = 2+row
        val y = 54f+72*row
        val tint = if(row==0) ice else gold
        label(count*p.size,15f,y+17,tint)
        val repeats = if(p.commonMultiple) 6/count else 1
        repeat(repeats) { copy ->
            val t = if(copy==0) 1f else (b*(repeats-1)-copy+1).coerceIn(0f,1f)
            repeat(count) { i ->
                val x = 34f+(copy*count+i)*w
                rect(x,y,w-1-3*a,34f,tint.copy(t),5f)
                if(a>.7f && firstKnown && t>.8f) label(p.size,x+20,y+17,night)
            }
        }
    }
    if (p.commonMultiple) {
        line(292f,34f,292f,167f,Color.White.copy(b),3f)
        label(if(move==1 && reveal) 6*p.size else "?",284f,18f)
    } else {
        val width = 4+39*b
        rect(33f,43f,width,129f,Color.White.copy(.16f*b))
        line(34f,32f,34+w*b,32f,Color.White,3f)
        label(if (move==1 && reveal) p.size else "?",54f,14f)
        label(if(firstKnown) "2 × ${p.size} = ${2*p.size}" else "2 × ?",238f,71f,ice)
        label(if(firstKnown) "3 × ${p.size} = ${3*p.size}" else "3 × ?",238f,143f,gold)
    }
}

internal fun Board.groups(p: Picture.Groups) {
    val n = p.number
    when(p.multiplier) {
        4 -> {
            chip(n,160f,23f,sky)
            repeat(2) { i ->
                val x=160 + (i*2-1)*70*a
                chip(n,x,80f,ice)
                if (move==1) chip(n,x,80+70*b,gold)
            }
            if (a>.75f) label("× 2",160f,82f,ice)
            if (move==1) label("× 2",160f,151f,gold)
        }
        5,11 -> {
            val halve = p.multiplier==5
            label("$n × 10",160f,22f,ice,22f)
            repeat(10) { i ->
                val t=(a*10-i).coerceIn(0f,1f)
                val x=48f+56*(i%5)
                val y=66f+(i/5)*52
                if (t>.1f) chip(n,x,y,if(i<5) ice else sky,48f)
            }
            if(halve && move==1) {
                line(22f,118f,22+276*b,118f,coral,5f)
                label("÷ 2",160f,167f,gold)
            } else if(!halve && move==1) {
                label("+",115f,169f,gold)
                chip(n,160f,169f,gold,48f)
            }
        }
        25 -> {
            repeat(4) { i ->
                val x=160+(i-1.5f)*(68-17*a)
                chip(25,x,53f,ice,48f)
            }
            line(60f,80f,60f+200*a,80f,ice,4f)
            label("4 × 25 = 100",160f,105f,ice)
            chip(n,57f,157f,sky)
            arrow(94f,157f,132f,157f)
            label("÷ 4",114f,135f,sky,15f)
            chip(if(firstKnown) n/4 else "?",171f,157f,gold)
            if(move==1) label("× 100",256f,157f,gold)
        }
    }
}
