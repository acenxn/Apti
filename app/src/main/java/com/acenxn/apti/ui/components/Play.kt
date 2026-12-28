package com.acenxn.apti.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun PlayLayout(title: String, back: () -> Unit, backLabel: String = "Back to topic", indicator: @Composable () -> Unit,
               content: @Composable ColumnScope.() -> Unit) {
    Column {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back, modifier = Modifier.semantics { contentDescription = backLabel }) {
                Arrow(back = true)
            }
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { indicator() }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
    }
}

@Composable
fun Prompt(text: String) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        color = Color(0xFF2847BD), contentColor = Color.White) {
        Text(text, Modifier.padding(24.dp), textAlign = TextAlign.Center,
            style = if (text.length < 20) MaterialTheme.typography.headlineLarge
                    else MaterialTheme.typography.titleLarge)
    }
}
