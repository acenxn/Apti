package com.acenxn.apti.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun PlayLayout(title: String, back: () -> Unit, backLabel: String = "Back to topic", indicator: @Composable () -> Unit,
               scrollState: ScrollState = rememberScrollState(),
               content: @Composable ColumnScope.() -> Unit) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(250)) }
    Column {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back, modifier = Modifier.semantics { contentDescription = backLabel }) {
                Arrow(back = true)
            }
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { indicator() }
        Column(Modifier.fillMaxWidth().graphicsLayer {
            alpha = .35f + .65f * enter.value
            translationY = 18.dp.toPx() * (1f - enter.value)
        }.verticalScroll(scrollState).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
    }
}

@Composable
fun Prompt(text: String) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), contentColor = Color.White) {
        Box(Modifier.background(violetSky), contentAlignment = Alignment.Center) {
            Sky(Modifier.matchParentSize().graphicsLayer { alpha = .28f }, scenery = false)
            Text(text, Modifier.padding(22.dp), textAlign = TextAlign.Center,
                style = if (text.length < 20) MaterialTheme.typography.headlineLarge
                        else MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
internal fun PlayTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = contentColorFor(color),
    keypad: Boolean = false,
    content: @Composable () -> Unit
) {
    val touch = remember { MutableInteractionSource() }
    val down by touch.collectIsPressedAsState()
    val press = animateFloatAsState(if (down) 1f else 0f,
        if (down) tween(70) else spring(dampingRatio = .56f, stiffness = 630f))
    Surface(onClick = onClick, modifier = modifier.graphicsLayer {
        scaleX = 1f - press.value * if (keypad) .1f else .04f
        scaleY = scaleX
    }, interactionSource = touch,
        shape = RoundedCornerShape(if (keypad) 18.dp else 24.dp),
        color = color, contentColor = contentColor, content = content)
}
