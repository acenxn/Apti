package com.acenxn.apti.ui.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.Focus

@Composable
fun Welcome(current: Focus?, choose: (Focus) -> Unit) {
    var focus by rememberSaveable { mutableStateOf(current ?: Focus.BASICS) }
    val feedback = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(28.dp)).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("APTI", color = mint, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(10.dp))
                    Text("Build your\nmath skills", style = MaterialTheme.typography.headlineSmall, color = androidx.compose.ui.graphics.Color.White)
                }
                com.acenxn.apti.ui.components.Planet(Modifier.fillMaxWidth(.43f))
            }
            Text("Where should we start?", Modifier.padding(top = 8.dp), style = MaterialTheme.typography.headlineSmall)
            Text("Pick what feels hardest. You can change your path anytime.", color = colors.onSurfaceVariant)
            Focus.entries.forEach { option ->
                val selected = focus == option
                val shape = RoundedCornerShape(22.dp)
                Row(Modifier.fillMaxWidth().background(colors.surfaceContainer, shape)
                    .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
                    .selectable(selected, role = Role.RadioButton) {
                        feedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        focus = option
                    }.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Badge(option.symbol, selected)
                    Column(Modifier.weight(1f)) {
                        Text(option.title, style = MaterialTheme.typography.titleMedium)
                        Text(option.description, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    }
                    RadioButton(selected, onClick = null)
                }
            }
        }
        Button({ choose(focus) }, Modifier.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 56.dp)) {
            Text(if (current == null) "Build my path" else "Save my path", style = MaterialTheme.typography.titleMedium)
        }
    }
}
