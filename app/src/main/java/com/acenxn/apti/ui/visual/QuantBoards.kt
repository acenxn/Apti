package com.acenxn.apti.ui.visual

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import kotlin.math.*

internal fun Board.mean(p: Picture.Mean) {
    val shift = 42*b
    val h = listOf(54+shift,96f,138-shift)
    h.forEachIndexed { i, height ->
        val x = 68f+92*i
        rect(x-29,173-height,58f,height,if (i==1) ice else sky,10f)
        label(p.centre+(i-1)*p.gap*(1-b).roundToInt(),x,151f,night,20f)
    }
    line(18f,77f,302f,77f,Color.White.copy(.75f))
    if (b<1) {
        val x = 252-184*b
        rect(x-29,35-26*sin(PI.toFloat()*b),58f,42f,gold.copy(a),9f)
        label(p.gap,x,56-26*sin(PI.toFloat()*b),night.copy(a))
        arrow(222f,26f,94f,26f,gold)
    }
}

internal fun Board.ages(p: Picture.Ages) {
    val unit = 220f/(p.old+p.years)
    for (i in 0..1) {
        val age = if (i==0) p.young else p.old
        val t = if (i==0) a else b
        val y = 45f+86*i
        label(if (i==0) "A" else "B",27f,y+16)
        rect(54f,y,age*unit,32f,sky)
        label(age,54+age*unit/2,y+16,night)
        rect(54+age*unit,y,p.years*unit*t,32f,ice)
        if (t>.7f) label("+${p.years}",54+(age+p.years*.5f)*unit,y+16,night,15f)
    }
    val x = 54+(p.young+p.years)*unit
    if (b>.7f) {
        line(x,100f,274f,100f,gold,3f)
        label("+${p.old-p.young}",(x+274)/2,86f,gold,15f)
    }
}

internal fun Board.tank(p: Picture.Tank) {
    val pipe = p.right<0
    val left = if (pipe) "+${p.left} L" else "${p.capacity} ÷ ${p.capacity/p.left}"
    val right = if (pipe) "−${-p.right} L" else "${p.capacity} ÷ ${p.capacity/p.right}"
    chip(left,75f,24f,ice,89f)
    chip(right,245f,24f,if(pipe) coral else gold,89f)
    if (pipe) {
        arrow(75f,50f,75f,75f,ice)
        arrow(245f,75f,245f,50f,coral)
    } else {
        label("A = ${p.left}",75f,62f,ice)
        label("B = ${p.right}",245f,62f,gold)
    }
    val rate = p.left+p.right
    val periods = p.capacity/rate
    val w = 272f/periods
    rect(22f,84f,276f,66f,glass,12f)
    repeat(periods) { i ->
        val t = if(i==0) a else (b*(periods-1)+1-i).coerceIn(0f,1f)
        val h = if (pipe) 58f else 58f*p.left/rate
        rect(24+w*i,146-h*t,w-2,h*t,ice,4f)
        if (!pipe) rect(24+w*i,146-58*t,w-2,(58-h)*t,gold,4f)
        if (t>.8f && firstKnown && w>23) label(rate,23+w*(i+.5f),117f,night,16f)
    }
    label(if (pipe) "${p.capacity} L" else "${p.capacity}",160f,177f,Color.White,21f)
}

internal fun Board.interest(p: Picture.Steps) {
    repeat(3) { i ->
        val x = 60f+100*i
        val growth = if (i==0) 0f else a*34
        val extra = if(i==2) (if(p.compound) 37.4f else 34f)*b else 0f
        rect(x-39,104f,78f,52f,sky,8f)
        label(p.base,x,130f,night)
        if(i>0) {
            rect(x-39,104-growth,78f,growth,ice)
            if (a>.7f && firstKnown) label("+${p.increase}",x,87f,night,16f)
        }
        if(i==2) {
            rect(x-39,104-growth-extra,78f,extra,gold)
            if(b>.75f) label("+${p.increase + if (p.compound) p.increase/10 else 0}",x,52f,night,16f)
        }
        label("$i y",x,176f)
    }
    if(move==1) label("10% × ${if(p.compound) p.base+p.increase else p.base}",160f,15f,gold)
}

internal fun Board.route(p: Picture.Route) {
    fun car(x: Float, y: Float, w: Float, color: Color) {
        rect(x,y-25,w,24f,color,8f)
        val windows = max(2,(w/14).toInt())
        repeat(windows) { i -> rect(x+3+i*(w-3)/windows,y-21,(w-3)/windows-4,10f,night,2f) }
        dot(x+8,y,5f,night)
        dot(x+w-8,y,5f,night)
    }
    when (p.kind) {
        Vehicle.TRAIN -> {
            // The front starts at the platform. The rear must travel both lengths.
            val x = 14+96*a+48*b
            line(12f,100f,309f,100f,sky,4f)
            rect(110f,110f,48f,24f,sky)
            label("${p.second} m",134f,122f,night,15f)
            car(x,95f,47f,ice)
            car(x+48,95f,48f,ice)
            label("${p.first} m",x+48,52f,ice)
            line(14f,154f,110f,154f,ice,4f)
            line(110f,154f,158f,154f,gold,4f)
            dot(14+96*a+48*b,154f,6f,Color.White)
            label("${p.speed} m/s",160f,182f)
        }
        Vehicle.RACE -> {
            for (i in 0..1) {
                val y = 64f+64*i
                val x = 42+236*a*if(i==0) 1f else p.second.toFloat()/p.first
                label(if(i==0) "A" else "B",17f,y)
                line(42f,y,278f,y,glass,10f)
                line(42f,y,x,y,if(i==0) ice else sky,7f)
                dot(x,y,11f,if(i==0) ice else sky)
                if(i==1) line(x,155f,x+(278-x)*b,155f,gold,4f)
            }
            line(278f,43f,278f,160f,Color.White)
            label("100 m",160f,25f)
        }
        Vehicle.BUS -> {
            chip("${18*p.speed/5} km/h",74f,34f,sky,120f)
            arrow(147f,34f,177f,34f)
            if (a>.7f) chip(if(firstKnown) "${p.speed} m/s" else "? m/s",246f,34f,ice,110f)
            line(20f,130f,300f,130f,Color.White,4f)
            repeat(p.second+1) { i -> line(20+28f*i,140f,20+28f*i,146f,sky) }
            car(20+226*b,122f,54f,gold)
            label("${p.second} s",160f,174f)
        }
        Vehicle.BOAT -> {
            val x = 55+210*b
            arrow(32f,32f,32+240*a,32f,ice)
            arrow(272f,61f,272-240*a*p.second/p.speed,61f,coral)
            label("${p.speed}",16f,31f,ice)
            label("${p.second}",289f,60f,coral)
            repeat(10) { i ->
                val wx = (i*35f+35-35*b)%350-15
                line(wx,139f,wx+15,139f,sky,4f)
            }
            rect(x-32,119f,64f,15f,gold,8f)
            line(x-7,117f,x-7,74f,ice,3f)
            canvas.drawPath(Path().apply { moveTo(x-2,75f); lineTo(x+25,113f); lineTo(x-2,113f); close() },ice)
            label("${p.first} km",160f,175f)
        }
    }
}

internal fun Board.blend(p: Picture.Blend) {
    chip("${p.low}%",65f,30f,ice,86f)
    chip("${p.high}%",255f,30f,sky,86f)
    arrow(229f,53f,229f-132*a,53f+89*a,gold)
    if (b>0) arrow(91f,53f,91f+132*b,53f+89*b,ice)
    chip("${p.goal}%",160f,96f,Color.White,78f)
    val low = p.high-p.goal
    val high = p.goal-p.low
    if (a>.85f) chip(if(firstKnown) low else "?",65f,166f,gold)
    if (b>.85f) {
        chip(high,255f,166f,ice)
        label("∶",160f,166f)
    }
}

internal fun Board.week(p: Picture.Week) {
    val remaining = p.days%7
    repeat(7) { i ->
        val x = 40+i*40f
        label(weekdays[i],x,22f,Color.White,14f)
        repeat(3) { row ->
            val y = 54+row*47f
            rect(x-17,y-17,34f,34f,glass)
            label(7*row+i,x,y,if(row==2 && i==remaining) gold else Color.White,16f)
            if(row<2) {
                val t = (2*a-row).coerceIn(0f,1f)
                line(x-17,y,x-17+34*((7*t-i).coerceIn(0f,1f)),y,coral,3f)
            }
        }
    }
    if (a>.8f) {
        val x = 40+40*remaining*b
        dot(x,148f,18f,ice)
        label(14+(remaining*b).roundToInt(),x,148f,night)
        label("↑",x,179f,ice)
    }
}

internal fun Board.clock(p: Picture.Clock) {
    val c = Offset(160f,100f)
    dot(160f,100f,94f,glass)
    fun point(degrees: Float, r: Float): Offset {
        val angle = (degrees-90)*PI.toFloat()/180
        return c+Offset(cos(angle)*r,sin(angle)*r)
    }
    repeat(12) { i ->
        val pos = point(30f*i,80f)
        label(if(i==0) 12 else i,pos.x,pos.y,size=15f)
    }
    val hours = p.hour*30+15*a
    if (b>0) canvas.drawArc(gold,hours-90,(180-hours)*b,false,
        Offset(122f,62f),Size(76f,76f),style=Stroke(7f,cap=StrokeCap.Round))
    canvas.drawLine(ice,c,point(hours,50f),7f,StrokeCap.Round)
    canvas.drawLine(sky,c,point(180*a,67f),4f,StrokeCap.Round)
    dot(160f,100f,6f,Color.White)
    label("× ½",30f,94f,ice)
    label("30′",290f,94f,sky)
}
