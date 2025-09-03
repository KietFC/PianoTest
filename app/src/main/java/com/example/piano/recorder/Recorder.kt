package com.example.piano.recorder

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

sealed class EventType { object On: EventType(); object Off: EventType() }

data class NoteEvent(val timestampMs: Long, val frequency: Float, val type: EventType)

class NoteRecorder {
	private val events = mutableListOf<NoteEvent>()
	private var startTime = 0L
	var isRecording: Boolean = false
		private set

	fun start() {
		events.clear()
		startTime = System.currentTimeMillis()
		isRecording = true
	}

	fun stop(): List<NoteEvent> {
		isRecording = false
		return events.toList()
	}

	fun record(freq: Float, on: Boolean) {
		if (!isRecording) return
		val t = System.currentTimeMillis() - startTime
		events += NoteEvent(t, freq, if (on) EventType.On else EventType.Off)
	}

	suspend fun play(events: List<NoteEvent>, on: (Float) -> Unit, off: (Float) -> Unit) {
		withContext(Dispatchers.Default) {
			if (events.isEmpty()) return@withContext
			val start = System.currentTimeMillis()
			var idx = 0
			while (idx < events.size) {
				val now = System.currentTimeMillis() - start
				val e = events[idx]
				if (now >= e.timestampMs) {
					if (e.type is EventType.On) on(e.frequency) else off(e.frequency)
					idx++
				} else {
					delay(2)
				}
			}
		}
	}
} 