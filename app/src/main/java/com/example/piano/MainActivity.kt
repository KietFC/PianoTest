package com.example.piano

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.piano.audio.SynthEngine
import com.example.piano.audio.Waveform
import com.example.piano.recorder.NoteEvent
import com.example.piano.recorder.NoteRecorder
import com.example.piano.songs.HappyBirthdaySong
import com.example.piano.ui.PianoKeyboard
import com.example.piano.ui.WaveformSelector
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api

class MainActivity : ComponentActivity() {
	private lateinit var synth: SynthEngine

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		synth = SynthEngine()
		synth.start()
		setContent {
			MaterialTheme {
				PianoApp(synth)
			}
		}
	}

	override fun onDestroy() {
		super.onDestroy()
		synth.dispose()
	}
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PianoApp(synth: SynthEngine) {
	var isRecording by remember { mutableStateOf(false) }
	var isPlaying by remember { mutableStateOf(false) }
	var waveform by remember { mutableStateOf(Waveform.SINE) }
	val recorder = remember { NoteRecorder() }
	val scope = rememberCoroutineScope()
	var recorded by remember { mutableStateOf<List<NoteEvent>>(emptyList()) }
	var keyWidth by remember { mutableStateOf(48) }

	Scaffold(
		topBar = {
			CenterAlignedTopAppBar(
				title = { Text("Piano") }
			)
		}
	) { padding ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(padding),
			verticalArrangement = Arrangement.SpaceBetween
		) {
			// Controls row
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.padding(12.dp),
				horizontalArrangement = Arrangement.spacedBy(12.dp),
				verticalAlignment = Alignment.CenterVertically
			) {
				Button(onClick = {
					if (!isRecording) { recorder.start() } else { recorded = recorder.stop() }
					isRecording = !isRecording
				}) { Text(if (isRecording) "Stop REC" else "REC") }

				FilledTonalButton(onClick = {
					if (isPlaying) {
						isPlaying = false
					} else {
						isPlaying = true
						val toPlay = if (recorded.isEmpty()) HappyBirthdaySong.asNoteEvents() else recorded
						scope.launch {
							recorder.play(toPlay, on = { synth.noteOn(it) }, off = { synth.noteOff(it) })
							isPlaying = false
						}
					}
				}) {
					Icon(if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text(if (isPlaying) "Stop" else "Play")
				}

				WaveformSelector(current = waveform.name, onChange = {
					waveform = Waveform.valueOf(it)
					synth.waveform = waveform
				})

				IconButton(onClick = { keyWidth = (keyWidth - 6).coerceAtLeast(28) }) { Icon(Icons.Default.Remove, contentDescription = "Zoom out") }
				IconButton(onClick = { keyWidth = (keyWidth + 6).coerceAtMost(80) }) { Icon(Icons.Default.Add, contentDescription = "Zoom in") }

				Spacer(Modifier.weight(1f))
				Text("Happy Birthday")
			}

			PianoKeyboard(
				modifier = Modifier
					.fillMaxWidth()
					.height(300.dp),
				keyWidthDp = keyWidth,
				onKeyDown = { n ->
					synth.noteOn(n.frequencyHz)
					recorder.record(n.frequencyHz, true)
				},
				onKeyUp = { n ->
					synth.noteOff(n.frequencyHz)
					recorder.record(n.frequencyHz, false)
				}
			)
		}
	}
} 