package com.example.piano.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.piano.model.NoteUtils
import com.example.piano.model.PianoNote

@Composable
fun PianoKeyboard(
	modifier: Modifier = Modifier,
	keyWidthDp: Int = 48,
	startMidi: Int = 48,
	endMidi: Int = 84,
	onKeyDown: (PianoNote) -> Unit,
	onKeyUp: (PianoNote) -> Unit
) {
	val notes = remember(startMidi, endMidi) { NoteUtils.buildPianoRange(startMidi, endMidi) }
	val whiteNotes = notes.filter { !NoteUtils.isBlackKey(it.name) }
	val blackNotes = notes.filter { NoteUtils.isBlackKey(it.name) }

	Box(modifier = modifier) {
		Row(
			modifier = Modifier
				.fillMaxSize()
				.horizontalScroll(remember { ScrollState(0) }),
			horizontalArrangement = Arrangement.spacedBy(2.dp)
		) {
			whiteNotes.forEach { note ->
				KeyWhite(note, keyWidthDp, onKeyDown, onKeyUp)
			}
		}

		// black keys overlay
		Row(
			modifier = Modifier
				.fillMaxSize()
				.padding(start = (keyWidthDp / 2).dp)
		) {
			var skipNext by remember { mutableStateOf(false) }
			whiteNotes.forEachIndexed { idx, white ->
				val next = whiteNotes.getOrNull(idx + 1)
				val between = blackNotes.firstOrNull { it.midi > white.midi && (next == null || it.midi < next.midi) }
				val hasBlack = between != null && !white.name.startsWith("E") && !white.name.startsWith("B")
				Box(Modifier.width(keyWidthDp.dp)) {
					if (hasBlack && between != null) {
						KeyBlack(between, keyWidthDp, onKeyDown, onKeyUp, Modifier.align(Alignment.TopCenter))
					}
				}
			}
		}
	}
}

@Composable
private fun KeyWhite(
	note: PianoNote,
	keyWidthDp: Int,
	onKeyDown: (PianoNote) -> Unit,
	onKeyUp: (PianoNote) -> Unit
) {
	var pressed by remember { mutableStateOf(false) }
	Surface(
		modifier = Modifier
			.width(keyWidthDp.dp)
			.fillMaxHeight()
			.pointerInput(note) {
				awaitPointerEventScope {
					while (true) {
						val event = awaitPointerEvent(pass = PointerEventPass.Initial)
						when (event.type) {
							PointerEventType.Press -> { pressed = true; onKeyDown(note) }
							PointerEventType.Release, PointerEventType.Exit -> { pressed = false; onKeyUp(note) }
							else -> {}
						}
					}
				}
			},
		color = if (pressed) Color(0xFFE0E0E0) else Color.White,
		contentColor = Color.Black,
		shape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp),
		onClick = {}
	) {
		Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
			Text(text = "${note.name}${note.octave}", style = MaterialTheme.typography.labelSmall, color = Color.Black, modifier = Modifier.padding(6.dp))
		}
	}
}

@Composable
private fun KeyBlack(
	note: PianoNote,
	keyWidthDp: Int,
	onKeyDown: (PianoNote) -> Unit,
	onKeyUp: (PianoNote) -> Unit,
	modifier: Modifier = Modifier
) {
	var pressed by remember { mutableStateOf(false) }
	Box(
		modifier = modifier
			.width((keyWidthDp * 0.6f).dp)
			.height(160.dp)
			.clip(RoundedCornerShape(6.dp))
			.background(if (pressed) Color(0xFF222222) else Color.Black)
			.pointerInput(note) {
				awaitPointerEventScope {
					while (true) {
						val event = awaitPointerEvent(pass = PointerEventPass.Initial)
						when (event.type) {
							PointerEventType.Press -> { pressed = true; onKeyDown(note) }
							PointerEventType.Release, PointerEventType.Exit -> { pressed = false; onKeyUp(note) }
							else -> {}
						}
					}
				}
			}
	)
} 