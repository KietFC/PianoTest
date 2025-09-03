package com.example.piano.model

import kotlin.math.pow

enum class Accidental { NATURAL, SHARP }

data class PianoNote(
	val name: String, // e.g. C, C#, D
	val octave: Int,
	val midi: Int,
	val frequencyHz: Float
)

object NoteUtils {
	// A4 = 440Hz, MIDI 69
	fun midiToFrequency(midi: Int): Float {
		return (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()
	}

	fun buildPianoRange(fromMidi: Int = 21, toMidi: Int = 108): List<PianoNote> {
		val names = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
		return (fromMidi..toMidi).map { midi ->
			val octave = (midi / 12) - 1
			val name = names[midi % 12]
			PianoNote(name = name, octave = octave, midi = midi, frequencyHz = midiToFrequency(midi))
		}
	}

	fun isBlackKey(name: String): Boolean = name.contains('#')
} 