package com.acenxn.apti.ui.visual

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.*
import com.acenxn.apti.ui.components.*
import com.acenxn.apti.ui.home.Badge
import com.acenxn.apti.ui.home.LinkCard
import kotlinx.coroutines.delay

@Composable
internal fun VisualEntry(progress: Map<String,LessonProgress>, open: () -> Unit) {
    val done = VisualLibrary.all.count { progress[it.id]?.steps == 2 }
    PlayTile(open, Modifier.fillMaxWidth(), color = ice, contentColor = night) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).background(night,RoundedCornerShape(16.dp)),contentAlignment = Alignment.Center) {
                Text("▶",color = gold,style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.weight(1f)) {
                Text("Visual shortcuts", style = MaterialTheme.typography.titleMedium)
                Text("4 operations  ·  35 aptitude topics",style = MaterialTheme.typography.bodySmall)
            }
            if(done>0) Text("$done/${VisualLibrary.all.size}",style = MaterialTheme.typography.labelLarge)
            else Arrow()
        }
    }
}

@Composable
internal fun VisualScreen(progress: Map<String,LessonProgress>, save: (VisualLesson,Int)->Unit, exit: ()->Unit) {
    var aptitude by rememberSaveable { mutableStateOf(false) }
    var group by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val courseScroll = rememberLazyListState()
    val topicScroll = rememberLazyListState()
    val lessonScroll = key(group) { rememberLazyListState() }
    val current = VisualLibrary.all.find { it.id == selectedId }
    val family = Family.entries.find { it.name==group }
    val op = Operation.entries.find { it.name==group }
    fun back() {
        when {
            selectedId!=null -> selectedId=null
            group!=null -> group=null
            else -> exit()
        }
    }
    BackHandler { back() }
    if (current!=null) {
        key(current.id) {
            VisualGame(current, { save(current,it) }, ::back)
        }
        return
    }
    val list = if(aptitude) VisualLibrary.aptitude else VisualLibrary.speed
    val available = list.filter { if (aptitude) it.topic?.family==family else it.technique?.operation==op }
    val cards = if (group==null) list else available
    val done = cards.count { progress[it.id]?.steps == 2 }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(::back, Modifier.semantics { contentDescription = "Back" }) { Arrow(true) }
            Text(op?.title ?: family?.title ?: "Visual shortcuts",Modifier.weight(1f),style = MaterialTheme.typography.titleLarge)
            Text("$done/${cards.size}", style = MaterialTheme.typography.titleMedium)
        }
        LinearProgressIndicator({ done.toFloat()/cards.size }, Modifier.fillMaxWidth().height(7.dp))
        if (group==null) {
            Row(Modifier.padding(top=14.dp),horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (isAptitude in listOf(false,true)) {
                    val active = aptitude == isAptitude
                    val colors = MaterialTheme.colorScheme
                    PlayTile({ aptitude=isAptitude }, Modifier.weight(1f).heightIn(min=52.dp).semantics { selected = active },
                        color = if (active) colors.primary else colors.surfaceContainer) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (isAptitude) "Aptitude" else "Speed math",style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
        val state = when { group!=null -> lessonScroll; aptitude -> topicScroll; else -> courseScroll }
        key(group, aptitude) {
            LazyColumn(Modifier.fillMaxSize(), state, contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (group==null) {
                    val groups = if(aptitude) Family.entries.map { Triple(it.name,it.title,it.icon) }
                        else Operation.entries.map { Triple(it.name,it.title,it.sign) }
                    itemsIndexed(groups) { i, (id, title, sign) ->
                        val members = list.filter { (it.topic?.family?.name ?: it.technique?.operation?.name) == id }
                        val passed = members.count { progress[it.id]?.steps==2 }
                        val palette = listOf(ice, gold, sky, coral, Color(0xFFD3B9FF),Color(0xFFFFCE9B))
                        PlayTile({ group = id }, color = palette[i], contentColor = night) {
                            Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(Modifier.size(54.dp).background(Color.White.copy(.52f),RoundedCornerShape(20.dp)),
                                    contentAlignment = Alignment.Center) {
                                    Text(sign,style = MaterialTheme.typography.headlineMedium)
                                }
                                Column(Modifier.weight(1f),verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(title,style = MaterialTheme.typography.titleLarge)
                                    val preview = if(aptitude) "games" else members.first().round(0).question
                                    Text(if(aptitude) "$passed/${members.size} $preview" else "$passed/${members.size}   ·   $preview",style = MaterialTheme.typography.bodyMedium)
                                }
                                Arrow()
                            }
                        }
                    }
                } else {
                    items(cards, key={it.id}) { lesson ->
                        val completed = progress[lesson.id]?.steps == 2
                        val example = remember(lesson) { lesson.round(0).question }
                        LinkCard(lesson.title,example, { Badge(if(completed) "✓" else lesson.symbol,completed) }) {
                            selectedId=lesson.id
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualGame(lesson: VisualLesson, save: (Int)->Unit, back: ()->Unit) {
    var roundIndex by rememberSaveable { mutableIntStateOf(0) }
    var move by rememberSaveable { mutableIntStateOf(0) }
    var solved by rememberSaveable { mutableStateOf(false) }
    var replay by remember { mutableIntStateOf(0) }
    val demo = roundIndex == 0
    val round = remember(lesson,roundIndex) { lesson.round(roundIndex) }
    val cue = if(move==0) round.first else round.last
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val choices = remember(round,move) { cue.options(lesson.id.hashCode() + roundIndex*7 + move) }
    val complete = solved && move==1
    var wrong by rememberSaveable(roundIndex,move) { mutableStateOf<Int?>(null) }
    var showing by remember(roundIndex,move,replay) { mutableStateOf(false) }
    LaunchedEffect(roundIndex,move,replay) {
        delay(1660)
        showing = true
    }
    fun reset(index: Int, next: Int=0) {
        roundIndex=index
        move=next
        solved=false
        wrong=null
        replay++
    }
    PlayLayout(lesson.title, back, "Back to visual shortcuts", indicator = {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { position ->
                val current = move + if(demo) 0 else 2
                Spacer(Modifier.weight(1f).height(7.dp).background(when {
                    position < current || (position==current && solved) -> colors.primary
                    position == current -> Color(0xFFEC9A38)
                    else -> colors.outlineVariant
                },RoundedCornerShape(4.dp)))
            }
        }
    }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
            Text(if (demo) "Watch" else if(complete) "✓" else "Your turn",
                Modifier.weight(1f),style = MaterialTheme.typography.titleLarge,color=colors.primary)
            Text("${move+1} / 2",style = MaterialTheme.typography.titleMedium)
            TextButton({ replay++ }) { Text("↻  Replay") }
        }
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(deepSky)) {
            Sky(Modifier.matchParentSize().graphicsLayer { alpha=.36f },false)
            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp,vertical=12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(round.question, Modifier.padding(vertical=6.dp),style = if(round.question.length>16)
                    MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center, color = Color.White)
                MotionBoard(round,move,replay,Modifier.widthIn(max=430.dp).fillMaxWidth(), demo || solved)
            }
            if (complete) Burst(Modifier.matchParentSize())
        }
        if(move==1) {
            Text(round.first.calculation+" = "+round.first.display(round.first.value),
                color=colors.onSurfaceVariant,style=MaterialTheme.typography.titleMedium)
        }
        val exposed = solved || (demo && showing)
        Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(22.dp),
            color=if (solved) ice else colors.primaryContainer,contentColor=if (solved) night else colors.onPrimaryContainer) {
            Text(cue.calculation+" = "+if(exposed) cue.display(cue.value) else "?",
                Modifier.padding(horizontal=10.dp,vertical=15.dp),style=MaterialTheme.typography.headlineSmall,
                textAlign=TextAlign.Center)
        }
        if (!demo && !solved) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (option in choices) {
                    val error = option==wrong
                    val shake = remember { Animatable(0f) }
                    LaunchedEffect(error,replay) {
                        if(error) shake.animateTo(0f,keyframes {
                            durationMillis=350
                            -9f at 55
                            8f at 125
                            -4f at 205
                        })
                    }
                    PlayTile({
                        if(!solved) {
                            if(option==cue.value) {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                solved=true
                                if(move==1) save(2)
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.Reject)
                                wrong=option
                                replay++
                            }
                        }
                    }, Modifier.weight(1f).heightIn(min=72.dp).graphicsLayer { translationX=shake.value },
                        color=if(error) colors.errorContainer else colors.surfaceContainer) {
                        Box(contentAlignment=Alignment.Center) {
                            Text(cue.display(option),Modifier.padding(5.dp),textAlign=TextAlign.Center,
                                style=MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        } else {
            Button({
                if(move==0) reset(roundIndex,1)
                else {
                    if(demo) save(1)
                    reset(roundIndex+1)
                }
            },Modifier.fillMaxWidth().heightIn(min=58.dp)) {
                Text(when {
                    move==0 -> "Next move  →"
                    demo -> "Your turn  →"
                    else -> "Play again"
                }, style=MaterialTheme.typography.titleLarge)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceEvenly) {
            if(move==1) TextButton({ reset(roundIndex) }) { Text("←  Step 1") }
            if(!demo) TextButton({ reset(0) }) { Text("Watch again") }
            if(complete) TextButton(back) { Text("Done") }
        }
    }
}
