package com.example.piano.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material3.ExperimentalMaterial3Api

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun WaveformSelector(current: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
	var expanded by remember { mutableStateOf(false) }
	ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = modifier) {
		TextField(
			value = current,
			onValueChange = {},
			readOnly = true,
			label = { Text("Instrument") },
			trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }
		)
		ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
			listOf("SINE", "SQUARE", "SAW", "TRIANGLE").forEach { item ->
				DropdownMenuItem(text = { Text(item) }, onClick = { onChange(item); expanded = false })
			}
		}
	}
} 