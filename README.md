# Piano (Android, Kotlin + Jetpack Compose)

A simple polyphonic piano with multi-touch keyboard, built-in synthesizer, recording/playback and a demo song (Happy Birthday).

## Build

- Requirements: Android Studio Jellyfish or newer; JDK 17
- Open the folder and let Gradle sync
- Run the `app` configuration on a device (minSdk 24)

## Features

- Multi-touch keyboard (scrollable), white/black keys
- Polyphonic synth (Sine/Square/Saw/Triangle) with basic ADSR
- Record and play your performance
- Play the built-in Happy Birthday if no recording
- Zoom controls to change key width

## Controls

- REC: start/stop recording
- Play: plays your recording; if empty, plays the demo
- Instrument: choose waveform
- +/-: zoom keys

## Structure

- `app/src/main/java/com/example/piano/audio` – synth engine
- `app/src/main/java/com/example/piano/ui` – Compose UI components
- `app/src/main/java/com/example/piano/model` – note mapping utilities
- `app/src/main/java/com/example/piano/recorder` – note event recorder
- `app/src/main/java/com/example/piano/songs` – demo song

## Notes

- This is a CPU-based synthesizer via `AudioTrack`. Latency depends on device.
- For production, consider Oboe/AAudio and more advanced touch handling. 