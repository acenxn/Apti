package com.acenxn.apti.ui.practice.engines

import androidx.compose.foundation.layout.*
import com.acenxn.apti.ui.components.PlayTile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.acenxn.apti.domain.model.KeypadQuestion

@Composable
fun KeypadSprint(config: KeypadQuestion, submitWrong: (() -> Unit)? = null,
                 checkPrefix: Boolean = true, onSolved: () -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    val feedback = LocalHapticFeedback.current
    val invalid = submitWrong == null && config.acceptedAnswers.none {
        it.startsWith(input) || (!checkPrefix && input.length < it.length)
    }
    val rows = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"),
        listOf(if (config.allowDecimal) "." else "C", "0", "⌫"))
    fun press(key: String) {
        val next = when (key) {
            "C" -> ""
            "⌫" -> input.dropLast(1)
            "±" -> if (input.startsWith("-")) input.drop(1) else "-$input"
            "." -> if ('.' in input) input else if (input.isEmpty() || input == "-") input + "0." else "$input."
            else -> if (input.count(Char::isDigit) < config.maxDigits) input + key else input
        }
        input = next
        if (next in config.acceptedAnswers) onSolved()
        else feedback.performHapticFeedback(HapticFeedbackType.KeyboardTap)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(input.ifEmpty { "?" }, style = MaterialTheme.typography.headlineLarge,
            color = if (invalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        Text(if (invalid) "Check your digits" else "Correct answers submit automatically",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    val action = when (key) { "C" -> "Clear"; "⌫" -> "Delete digit"; else -> null }
                    PlayTile(onClick = { press(key) }, keypad = true,
                        color = if (action == null) MaterialTheme.colorScheme.surfaceContainer
                            else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f).heightIn(min = 58.dp).semantics {
                            if (action != null) contentDescription = action
                        }) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(key, style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }
        }
        if (submitWrong != null) {
            Button(onClick = submitWrong, enabled = input.isNotEmpty()) { Text("Submit answer") }
        }
        Row {
            if (config.allowNegative) TextButton(onClick = { press("±") }) { Text("±") }
            if (config.allowDecimal) TextButton(onClick = { press("C") }) { Text("Clear") }
        }
    }
}
