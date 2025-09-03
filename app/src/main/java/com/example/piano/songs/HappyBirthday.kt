package com.example.piano.songs

import com.example.piano.model.NoteUtils
import com.example.piano.recorder.EventType
import com.example.piano.recorder.NoteEvent

object HappyBirthdaySong {
	// MIDI for key of C
	private val sequence: List<Pair<Int, Long>> = listOf(
		60 to 400, 60 to 200, 62 to 600, 60 to 600, 65 to 600, 64 to 1200,
		60 to 400, 60 to 200, 62 to 600, 60 to 600, 67 to 600, 65 to 1200,
		60 to 400, 60 to 200, 72 to 600, 69 to 600, 65 to 600, 64 to 600, 62 to 1200,
		70 to 400, 70 to 200, 69 to 600, 65 to 600, 67 to 600, 65 to 1200
	)

	fun asNoteEvents(): List<NoteEvent> {
		var time = 0L
		val events = mutableListOf<NoteEvent>()
		sequence.forEach { (midi, dur) ->
			val f = NoteUtils.midiToFrequency(midi)
			events += NoteEvent(time, f, EventType.On)
			time += dur
			events += NoteEvent(time, f, EventType.Off)
			time += 40 // small gap
		}
		return events
	}
} 