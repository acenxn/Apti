package com.acenxn.apti.ui.visual

import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.*
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import kotlin.math.*

internal fun Board.shape(p: Picture.Shape) {
    fun square(x: Float, y: Float, length: Float, tint: Color, rows: Int = p.side) {
        val step = length/p.side
        repeat(p.side) { col -> repeat(rows) { row ->
            rect(x+col*step,y+row*step,step-1,step-1,tint,2f)
        } }
    }
    when (p.kind) {
        Geometry.SQUARE -> {
            val d = 146f/p.side
            repeat(p.side) { row ->
                val t = (a*p.side-row).coerceIn(0f,1f)
                repeat(p.side) { col ->
                    rect(87+col*d,29+row*d,d-2,d-2,if (row==0 && b>.5f) gold else ice.copy(t),3f)
                }
            }
            label("${p.side*p.side}",47f,99f,ice,24f)
            if (b>.3f) label(if(reveal) p.side else "?",160f,12f,gold)
        }
        Geometry.CUBE -> {
            // Build the block one horizontal layer at a time, keeping the unit grid visible.
            val d = 113f/p.side
            val dx = 45f/p.side
            fun face(x: Float, y: Float, tint: Color, top: Boolean) {
                val path = Path().apply {
                    moveTo(x,y)
                    lineTo(x+dx,y-dx)
                    if (top) {
                        lineTo(x+dx+d,y-dx)
                        lineTo(x+d,y)
                    } else {
                        lineTo(x+dx,y-dx+d)
                        lineTo(x,y+d)
                    }
                    close()
                }
                canvas.drawPath(path,tint)
                canvas.drawPath(path,night,style=Stroke(1.25f))
            }
            repeat(p.side) { layer ->
                val t = if(layer==0) a else (b*(p.side-1)-layer+1).coerceIn(0f,1f)
                if(t>0) {
                    val y = 178f - d*(layer+1) - 9*(1-t)
                    repeat(p.side) { col ->
                        rect(80+col*d,y,d-1,d-1,sky.copy(t),1f)
                        face(193+col*dx,y-col*dx,gold.copy(t),false)
                        repeat(p.side) { row -> face(80+col*d+row*dx,y-row*dx,ice.copy(t),true) }
                    }
                }
            }
            label(p.side,136f,190f)
            label(p.side,250f,149f)
            if (move==1) label("× ${p.side}",46f,109f,gold)
        }
        Geometry.FACES -> {
            val points = listOf(1 to 1, 1 to 0, 0 to 1, 2 to 1, 3 to 1, 1 to 2)
            points.forEachIndexed { i, (x,y) ->
                val t = if(i==0) a else (b*5-i+1).coerceIn(0f,1f)
                if (t>0f) square(108+(x-1)*52*t,74+(y-1)*52*t,50f,if(i==0) ice else gold.copy(t))
            }
            label("${p.side}²",47f,44f,ice)
        }
        Geometry.RECTANGLE -> {
            val w = 228f
            val h = w*p.height/p.side
            square(46f,41f,w,sky.copy(.3f+.65f*a),p.height)
            val triangle = Path().apply {
                moveTo(46f,41f)
                lineTo(46+w,41+h)
                lineTo(46f,41+h)
                close()
            }
            canvas.drawPath(triangle,gold.copy(b*.88f))
            if (b>0) line(46f,41f,46+w*b,41+h*b,night,3f)
            label(p.side,160f,21f)
            label(p.height,24f,41+h/2)
        }
        Geometry.TRIANGLE -> {
            val base = 157f
            rect(220f,25f,44f,151f,sky)
            rect(220f,base,44f,19f,gold)
            line(36f,176f,290f,176f)
            dot(88f,base,6f,ice)
            line(88f,163f,88f,174f,ice,4f)
            line(88f,base,220f,base,ice)
            line(88f,base,88f+132*a,base-132*a,ice,3f)
            label("45°",143f,134f,gold,15f)
            label("${p.side} m",155f,183f)
            label("${p.height} m",287f,164f,gold,15f)
            if (a>.8f) label("${p.side} m",241f,93f,night,15f,40f)
            if (b>0f) line(272f,26f,272f,26+150*b,ice,4f)
        }
    }
}

internal fun Board.pairs(p: Picture.Pairs) {
    val step = min(40f,153f/p.count)
    val left = 160-step*p.count/2
    repeat(p.count) { i ->
        val pos = left+step*(i+.5f)
        label('A'+i,pos,15f,ice,16f)
        label('A'+i,left-17,31+step*(i+.5f),ice,16f)
        repeat(p.count) { j ->
            val x = left+step*i
            val y = 31+step*j
            val t = if (j==0) a else (b*p.count-j+1).coerceIn(0f,1f)
            val tint = when {
                i==j -> coral
                i<j && !p.ordered -> glass
                i>j -> ice
                else -> gold
            }
            rect(x,y,step-2,step-2,if (i==j) glass else tint.copy(tint.alpha*t),4f)
            if (i==j) label("×",x+step/2,y+step/2,coral,16f)
            else if (t>.7f && (i>j || p.ordered))
                label("${'A'+j}${'A'+i}",x+step/2-1,y+step/2-1,night,14f,step-4)
        }
    }
}

internal fun Board.chance(p: Picture.Chance) {
    val d = 250f/p.hits
    repeat(p.total) { i ->
        val col = i%p.hits
        val row = i/p.hits
        val x = 35+(col+.5f)*d
        val y = 33f + 123f*row/(p.total/p.hits-1)
        val t = if (row==0) b else 0f
        dot(x, y-10*t, 14f, if (row==0) gold else sky.copy(1-.7f*b))
        dot(x-4,y-5-10*t,3f,Color.White.copy(.6f))
        if(row==0) label("★",x,y-10*t,night,14f)
        if (row==p.total/p.hits-1) line(x-d*.3f,184f,x-d*.3f+d*.6f*a,184f,ice,4f)
    }
}

internal fun Board.sequence(p: Picture.Sequence) {
    repeat(5) { i ->
        val x = 36f+62*i
        val wrong = p.odd && i==2
        val value = p.start+p.step*i
        val y = if(wrong) 94f+51*b else 94f
        if (i>0) {
            val t = if(i==1) a else (b*3-i+2).coerceIn(0f,1f)
            if (t>0) {
                arrow(x-59,65f,x-59+56*t,65f,ice)
                label(if(firstKnown) "+${p.step}" else "+?",x-31,41f,ice,16f)
            }
        }
        val hide = i==4 && !p.odd && (!reveal || b<.9f)
        chip(if (hide) "?" else if(wrong) value+1 else value,x,y,
            if (wrong && b>.5f) coral else if (i==4 && !p.odd) gold else sky,50f)
        if (wrong && b>.85f) chip(value,x,94f,ice,50f)
    }
}
