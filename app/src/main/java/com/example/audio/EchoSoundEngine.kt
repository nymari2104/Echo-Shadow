package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 44.1kHz Stereo Acoustic Audio Engine for Echo Shadow.
 *
 * Architecture:
 * - Single continuous low-latency AudioTrack (MODE_STREAM, 44.1kHz Stereo 16-bit PCM).
 * - 16-voice polyphonic stereo voice pool with equal-power L/R panning & per-voice reverb send.
 * - Real-time StereoChamberReverb (Freeverb-style stone hall) shared by SFX and distant ambience.
 * - Generative World-adaptive minimalist ambient bed (World 1 D Dorian <-> World 2 E Lydian).
 * - Warm tanh soft limiter and smooth foreground/background lifecycle fade & suspend.
 */
class EchoSoundEngine {

    private class ActiveVoice {
        var samples: FloatArray = EMPTY_WAVE
        var cursor: Int = 0
        var delaySamples: Int = 0
        var gainL: Float = 0f
        var gainR: Float = 0f
        var reverbSend: Float = 0.4f
        var active: Boolean = false
        var age: Long = 0L
    }

    private val voiceLock = Any()
    private val voices = Array(MAX_VOICES) { ActiveVoice() }
    private var voiceSequence: Long = 0L

    private val ambientBed = EchoAmbientBed()
    private val reverb = StereoChamberReverb()

    @Volatile
    var isSfxEnabled: Boolean = true

    @Volatile
    var isAmbientEnabled: Boolean = true
        set(value) {
            field = value
            ambientBed.setEnabled(value)
        }

    @Volatile
    private var currentWorldId: Int = 1

    @Volatile
    private var appInForeground: Boolean = true

    private val isReleased = AtomicBoolean(false)
    private val wakeLock = Object()

    // Musical step phrasing counter (cycles smoothly through the world's pentatonic motif)
    @Volatile
    private var stepPhraseCounter: Int = 0

    // Pre-synthesized zero-latency acoustic caches (lazily built off the UI thread)
    private val uiClickWave: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeUiClick() }
    private val paradoxWave: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeParadox() }
    private val abyssWave: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeAbyss() }

    private val stepWavesW1: Array<FloatArray> by lazy {
        Array(8) { idx -> EchoAcousticSynthesizer.synthesizeStep(worldId = 1, phraseIndex = idx) }
    }
    private val stepWavesW2: Array<FloatArray> by lazy {
        Array(8) { idx -> EchoAcousticSynthesizer.synthesizeStep(worldId = 2, phraseIndex = idx) }
    }
    private val climbUpW1: Array<FloatArray> by lazy {
        Array(4) { idx -> EchoAcousticSynthesizer.synthesizeClimb(isUp = true, worldId = 1, phraseIndex = idx) }
    }
    private val climbDownW1: Array<FloatArray> by lazy {
        Array(4) { idx -> EchoAcousticSynthesizer.synthesizeClimb(isUp = false, worldId = 1, phraseIndex = idx) }
    }
    private val climbUpW2: Array<FloatArray> by lazy {
        Array(4) { idx -> EchoAcousticSynthesizer.synthesizeClimb(isUp = true, worldId = 2, phraseIndex = idx) }
    }
    private val climbDownW2: Array<FloatArray> by lazy {
        Array(4) { idx -> EchoAcousticSynthesizer.synthesizeClimb(isUp = false, worldId = 2, phraseIndex = idx) }
    }

    private val shadowSpawnW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeShadowSpawn(1) }
    private val shadowSpawnW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeShadowSpawn(2) }
    private val dropW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeDrop(1) }
    private val dropW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeDrop(2) }
    private val plateW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizePlate(1) }
    private val plateW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizePlate(2) }
    private val teleportOutW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeTeleportOut(1) }
    private val teleportOutW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeTeleportOut(2) }
    private val teleportInW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeTeleportIn(1) }
    private val teleportInW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeTeleportIn(2) }
    private val victoryW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeVictory(1) }
    private val victoryW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeVictory(2) }
    private val undoW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeUndo(1) }
    private val undoW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeUndo(2) }
    private val restartW1: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeRestart(1) }
    private val restartW2: FloatArray by lazy { EchoAcousticSynthesizer.synthesizeRestart(2) }

    private var audioThread: Thread? = null

    init {
        ambientBed.setWorld(1)
        ambientBed.setEnabled(true)
        startAudioThread()
    }

    fun setWorld(worldId: Int) {
        val safeWorld = if (worldId == 2) 2 else 1
        if (currentWorldId != safeWorld) {
            currentWorldId = safeWorld
            ambientBed.setWorld(safeWorld)
        }
    }

    fun resetPhrase() {
        stepPhraseCounter = 0
    }

    fun setAppForeground(inForeground: Boolean) {
        appInForeground = inForeground
        if (inForeground) {
            synchronized(wakeLock) { wakeLock.notifyAll() }
        }
    }

    fun playUiClick() {
        triggerSfx(uiClickWave, pan = 0f, gain = 0.58f, reverbSend = 0.24f)
    }

    fun playStep(pan: Float = 0f, worldId: Int = currentWorldId) {
        val idx = stepPhraseCounter++ and 7
        val bank = if (worldId == 2) stepWavesW2 else stepWavesW1
        triggerSfx(bank[idx], pan = pan, gain = 0.88f, reverbSend = 0.44f)
    }

    fun playClimb(isUp: Boolean, pan: Float = 0f, worldId: Int = currentWorldId) {
        val idx = stepPhraseCounter++ and 3
        val bank = when {
            worldId == 2 && isUp -> climbUpW2
            worldId == 2 -> climbDownW2
            isUp -> climbUpW1
            else -> climbDownW1
        }
        triggerSfx(bank[idx], pan = pan, gain = 0.82f, reverbSend = 0.42f)
    }

    fun playShadowSpawn(pan: Float = 0f, worldId: Int = currentWorldId) {
        val wave = if (worldId == 2) shadowSpawnW2 else shadowSpawnW1
        triggerSfx(wave, pan = pan * 0.5f, gain = 0.84f, reverbSend = 0.68f)
    }

    fun playDrop(pan: Float = 0f, worldId: Int = currentWorldId) {
        val wave = if (worldId == 2) dropW2 else dropW1
        triggerSfx(wave, pan = pan, gain = 0.92f, reverbSend = 0.50f)
    }

    fun playPlate(pan: Float = 0f, worldId: Int = currentWorldId) {
        val wave = if (worldId == 2) plateW2 else plateW1
        triggerSfx(wave, pan = pan, gain = 0.90f, reverbSend = 0.66f)
    }

    fun playTeleport(
        entryPan: Float = 0f,
        exitPan: Float = entryPan,
        worldId: Int = currentWorldId
    ) {
        val outWave = if (worldId == 2) teleportOutW2 else teleportOutW1
        val inWave = if (worldId == 2) teleportInW2 else teleportInW1
        // Phase 1: Vacuum implosion at entry portal (0.00s..0.21s)
        triggerSfx(outWave, pan = entryPan, gain = 0.90f, reverbSend = 0.36f, delaySamples = 0)
        // ~28ms vacuum silence pocket -> Phase 2: Hollow spatial pop at exit portal (0.238s..0.478s)
        triggerSfx(
            inWave,
            pan = exitPan,
            gain = 0.92f,
            reverbSend = 0.54f,
            delaySamples = TELEPORT_PHASE_GAP_SAMPLES
        )
    }

    fun playParadox(pan: Float = 0f) {
        triggerSfx(paradoxWave, pan = pan * 0.4f, gain = 0.95f, reverbSend = 0.72f)
    }

    fun playAbyss(pan: Float = 0f) {
        triggerSfx(abyssWave, pan = pan * 0.5f, gain = 0.90f, reverbSend = 0.64f)
    }

    fun playVictory(worldId: Int = currentWorldId) {
        val wave = if (worldId == 2) victoryW2 else victoryW1
        triggerSfx(wave, pan = 0f, gain = 0.94f, reverbSend = 0.74f)
    }

    fun playUndo(worldId: Int = currentWorldId) {
        val wave = if (worldId == 2) undoW2 else undoW1
        triggerSfx(wave, pan = -0.12f, gain = 0.68f, reverbSend = 0.48f)
    }

    fun playRestart(worldId: Int = currentWorldId) {
        stepPhraseCounter = 0
        val wave = if (worldId == 2) restartW2 else restartW1
        triggerSfx(wave, pan = 0f, gain = 0.72f, reverbSend = 0.52f)
    }

    fun release() {
        if (isReleased.compareAndSet(false, true)) {
            appInForeground = false
            synchronized(wakeLock) { wakeLock.notifyAll() }
            audioThread?.interrupt()
            audioThread = null
        }
    }

    private fun triggerSfx(
        wave: FloatArray,
        pan: Float,
        gain: Float,
        reverbSend: Float,
        delaySamples: Int = 0
    ) {
        if (!isSfxEnabled || !appInForeground || isReleased.get()) return
        val clampedPan = pan.coerceIn(-0.85f, 0.85f)
        val angle = (clampedPan + 1f) * 0.25f * PI.toFloat()
        val gainL = cos(angle.toDouble()).toFloat() * gain
        val gainR = sin(angle.toDouble()).toFloat() * gain

        synchronized(voiceLock) {
            var slot: ActiveVoice? = null
            var oldest = voices[0]
            for (voice in voices) {
                if (!voice.active) {
                    slot = voice
                    break
                }
                if (voice.age < oldest.age) {
                    oldest = voice
                }
            }
            val target = slot ?: oldest
            target.samples = wave
            target.cursor = 0
            target.delaySamples = delaySamples.coerceAtLeast(0)
            target.gainL = gainL
            target.gainR = gainR
            target.reverbSend = reverbSend
            target.age = ++voiceSequence
            target.active = true
        }
    }

    private fun startAudioThread() {
        audioThread = thread(start = true, isDaemon = true, name = "EchoAcousticAudio") {
            runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO) }

            // Warm up primary cached sounds quietly so first tap is instant
            runCatching {
                uiClickWave
                stepWavesW1
                plateW1
            }

            var track: AudioTrack? = null
            val framesPerBlock = 512
            val pcmBlock = ShortArray(framesPerBlock * 2)
            val dryBufL = FloatArray(framesPerBlock)
            val dryBufR = FloatArray(framesPerBlock)
            val sendBufL = FloatArray(framesPerBlock)
            val sendBufR = FloatArray(framesPerBlock)
            val ambStereo = FloatArray(2)
            val revStereo = FloatArray(2)

            var fgGain = 0f
            val fgRampStep = 1f / (AUDIO_SAMPLE_RATE * 0.14f) // 140ms click-free fade

            try {
                while (!isReleased.get()) {
                    // Suspend streaming cleanly when backgrounded & faded out
                    if (!appInForeground && fgGain <= 0.0005f) {
                        track?.let { activeTrack ->
                            runCatching {
                                activeTrack.pause()
                                activeTrack.flush()
                            }
                        }
                        reverb.clear()
                        clearActiveVoices()
                        ambientBed.resetFade()
                        synchronized(wakeLock) {
                            while (!appInForeground && !isReleased.get()) {
                                wakeLock.wait(250L)
                            }
                        }
                        if (isReleased.get()) break
                    }

                    // Ensure AudioTrack is created & playing
                    if (track == null) {
                        track = createStereoStreamTrack()
                        if (track == null) {
                            // Headless/unit test environment without Android AudioTrack hardware
                            Thread.sleep(200L)
                            continue
                        }
                        runCatching { track.play() }
                    } else if (track.playState != AudioTrack.PLAYSTATE_PLAYING && appInForeground) {
                        runCatching { track.play() }
                    }

                    dryBufL.fill(0f)
                    dryBufR.fill(0f)
                    sendBufL.fill(0f)
                    sendBufR.fill(0f)

                    // Single lock acquisition per 512-frame block (~11.6ms)
                    synchronized(voiceLock) {
                        for (v in voices) {
                            if (!v.active) continue
                            var startFrame = 0
                            if (v.delaySamples > 0) {
                                if (v.delaySamples >= framesPerBlock) {
                                    v.delaySamples -= framesPerBlock
                                    continue
                                } else {
                                    startFrame = v.delaySamples
                                    v.delaySamples = 0
                                }
                            }
                            val wave = v.samples
                            var cursor = v.cursor
                            val gL = v.gainL
                            val gR = v.gainR
                            val rSend = v.reverbSend
                            val remaining = wave.size - cursor
                            val availableFrames = framesPerBlock - startFrame
                            val count = minOf(availableFrames, remaining)
                            for (i in 0 until count) {
                                val frame = startFrame + i
                                val s = wave[cursor + i]
                                val l = s * gL
                                val r = s * gR
                                dryBufL[frame] += l
                                dryBufR[frame] += r
                                sendBufL[frame] += l * rSend
                                sendBufR[frame] += r * rSend
                            }
                            cursor += count
                            v.cursor = cursor
                            if (cursor >= wave.size) {
                                v.active = false
                            }
                        }
                    }

                    // Add generative ambient bed, run Stereo Stone-Chamber Reverb & soft-limit
                    for (frame in 0 until framesPerBlock) {
                        val fgTarget = if (appInForeground) 1f else 0f
                        if (fgGain < fgTarget) {
                            fgGain = (fgGain + fgRampStep).coerceAtMost(fgTarget)
                        } else if (fgGain > fgTarget) {
                            fgGain = (fgGain - fgRampStep).coerceAtLeast(fgTarget)
                        }

                        var dryL = dryBufL[frame]
                        var dryR = dryBufR[frame]
                        var sendL = sendBufL[frame]
                        var sendR = sendBufR[frame]

                        if (ambientBed.nextSample(ambStereo)) {
                            dryL += ambStereo[0]
                            dryR += ambStereo[1]
                            sendL += ambStereo[0] * 0.28f
                            sendR += ambStereo[1] * 0.28f
                        }

                        reverb.processSample(sendL, sendR, revStereo)

                        val outL = softLimitSample((dryL + revStereo[0] * 0.62f) * fgGain)
                        val outR = softLimitSample((dryR + revStereo[1] * 0.62f) * fgGain)

                        pcmBlock[frame * 2] = (outL * 32760f).toInt().coerceIn(-32767, 32767).toShort()
                        pcmBlock[frame * 2 + 1] = (outR * 32760f).toInt().coerceIn(-32767, 32767).toShort()
                    }

                    val written = runCatching {
                        track.write(pcmBlock, 0, pcmBlock.size, AudioTrack.WRITE_BLOCKING)
                    }.getOrDefault(-1)

                    if (written < 0) {
                        runCatching { track.release() }
                        track = null
                        Thread.sleep(60L)
                    }
                }
            } catch (_: InterruptedException) {
                // Clean exit on release
            } finally {
                track?.let { activeTrack ->
                    runCatching {
                        activeTrack.stop()
                        activeTrack.release()
                    }
                }
            }
        }
    }

    private fun clearActiveVoices() {
        synchronized(voiceLock) {
            for (v in voices) {
                v.active = false
            }
        }
    }

    private fun createStereoStreamTrack(): AudioTrack? {
        return runCatching {
            val minBuf = AudioTrack.getMinBufferSize(
                AUDIO_SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return null
            val bufferSize = maxOf(minBuf, 4096 * 2)
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(AUDIO_SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull()
    }

    companion object {
        private const val MAX_VOICES = 16
        // 0.21s dissolve + 28ms vacuum silence gap before exit-portal pop
        private const val TELEPORT_PHASE_GAP_SAMPLES = (AUDIO_SAMPLE_RATE * 0.238).toInt()
        private val EMPTY_WAVE = FloatArray(0)
    }
}
