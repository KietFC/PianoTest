package com.example.piano.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.sin

enum class Waveform { SINE, SQUARE, SAW, TRIANGLE }

data class ADSR(
	val attackMs: Int = 5,
	val decayMs: Int = 60,
	val sustainLevel: Float = 0.7f,
	val releaseMs: Int = 120
)

data class VoiceState(
	var frequency: Float = 0f,
	var isActive: Boolean = false,
	var gateOn: Boolean = false,
	var phase: Double = 0.0,
	var amplitude: Float = 0f,
	var env: Float = 0f,
	var timeMs: Long = 0L
)

class SynthEngine(
	private val sampleRate: Int = 48000,
	private val maxVoices: Int = 12,
	var waveform: Waveform = Waveform.SINE,
	var adsr: ADSR = ADSR()
) {
	private val voices = Array(maxVoices) { VoiceState() }
	private val scope = CoroutineScope(Dispatchers.Default)
	private var job: Job? = null
	private val bufferSize = AudioTrack.getMinBufferSize(
		sampleRate,
		AudioFormat.CHANNEL_OUT_MONO,
		AudioFormat.ENCODING_PCM_16BIT
	)
	private val track = AudioTrack(
		AudioAttributes.Builder()
			.setUsage(AudioAttributes.USAGE_MEDIA)
			.setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
			.build(),
		AudioFormat.Builder()
			.setEncoding(AudioFormat.ENCODING_PCM_16BIT)
			.setSampleRate(sampleRate)
			.setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
			.build(),
		bufferSize,
		AudioTrack.MODE_STREAM,
		AudioManager.AUDIO_SESSION_ID_GENERATE
	)

	fun start() {
		if (job != null) return
		track.play()
		job = scope.launch {
			val buf = ShortArray(bufferSize)
			val dt = 1.0 / sampleRate
			while (isActive) {
				for (i in buf.indices) {
					var mix = 0.0
					voices.forEach { v ->
						if (!v.isActive) return@forEach
						// envelope progression
						v.timeMs += 1000L / sampleRate
						v.env = nextEnv(v)
						if (v.env <= 0f && !v.gateOn) {
							v.isActive = false
							return@forEach
						}
						val increment = 2 * PI * v.frequency * dt
						v.phase += increment
						val osc = osc(v.phase, waveform)
						mix += (osc * v.env)
					}
					// soft clip
					val sample = (mix * 0.3).coerceIn(-1.0, 1.0)
					buf[i] = (sample * Short.MAX_VALUE).toInt().toShort()
				}
				track.write(buf, 0, buf.size)
			}
		}
	}

	fun stop() {
		job?.cancel()
		job = null
		track.pause()
		track.flush()
	}

	fun dispose() {
		stop()
		scope.cancel()
		track.release()
	}

	fun noteOn(freq: Float) {
		// reuse a free voice or steal the quietest
		val v = voices.firstOrNull { !it.isActive } ?: voices.minBy { it.env }
		v.frequency = freq
		v.isActive = true
		v.gateOn = true
		v.timeMs = 0
	}

	fun noteOff(freq: Float) {
		voices.filter { it.isActive && abs(it.frequency - freq) < 0.01f }
			.forEach { it.gateOn = false; it.timeMs = 0 }
	}

	private fun nextEnv(v: VoiceState): Float {
		val a = adsr.attackMs
		val d = adsr.decayMs
		val s = adsr.sustainLevel
		val r = adsr.releaseMs

		return if (v.gateOn) {
			val t = v.timeMs.toInt()
			when {
				t < a -> (t.toFloat() / a)
				t < a + d -> 1f - (1f - s) * ((t - a).toFloat() / d)
				else -> s
			}
		} else {
			val t = v.timeMs.toInt()
			(v.env * (1f - (t.toFloat() / r))).coerceAtLeast(0f)
		}
	}

	private fun osc(phase: Double, wf: Waveform): Double = when (wf) {
		Waveform.SINE -> sin(phase)
		Waveform.SQUARE -> sign(sin(phase)).toDouble()
		Waveform.SAW -> (phase / PI % 2) - 1
		Waveform.TRIANGLE -> 2.0 * kotlin.math.asin(sin(phase)) / PI
	}
} 