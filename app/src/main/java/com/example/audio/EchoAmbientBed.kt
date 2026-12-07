package com.example.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Real-time generative minimalist stereo ambient soundscape for Echo Shadow.
 *
 * Smoothly crossfades (~2 seconds) between:
 * - World 1: Warm, meditative D Dorian glass-stone pad + soft nocturnal air + sparse crystal glints.
 * - World 2: Translucent E Lydian quantum shimmer + wider stereo drift + luminous upper chimes.
 *
 * Zero external audio assets required; runs sample-by-sample inside the 44.1kHz stereo mixer.
 */
internal class EchoAmbientBed {

    // World 1: D Dorian translucent glass chord (D2, A2, D3, F3, A3, E4)
    private val w1Freqs = doubleArrayOf(73.42, 110.00, 146.83, 174.61, 220.00, 329.63)
    private val w1Gains = floatArrayOf(0.24f, 0.22f, 0.18f, 0.14f, 0.12f, 0.08f)
    private val w1LfoRates = doubleArrayOf(0.055, 0.071, 0.089, 0.063, 0.107, 0.082)

    // World 2: E Lydian ethereal shimmer (E2, B2, E3, G#3, D#4, F#4)
    private val w2Freqs = doubleArrayOf(82.41, 123.47, 164.81, 207.65, 311.13, 369.99)
    private val w2Gains = floatArrayOf(0.20f, 0.20f, 0.18f, 0.15f, 0.12f, 0.11f)
    private val w2LfoRates = doubleArrayOf(0.061, 0.083, 0.097, 0.074, 0.118, 0.093)

    // Distant crystal glint pools
    private val w1GlintNotes = doubleArrayOf(587.33, 659.25, 880.00, 1046.50, 1174.66)
    private val w2GlintNotes = doubleArrayOf(659.25, 739.99, 987.77, 1244.51, 1479.98)

    private val phases1L = DoubleArray(w1Freqs.size)
    private val phases1R = DoubleArray(w1Freqs.size)
    private val phases2L = DoubleArray(w2Freqs.size)
    private val phases2R = DoubleArray(w2Freqs.size)
    private val lfoPhases = DoubleArray(w1Freqs.size) { it * 1.13 }

    private val airNoiseL = PinkNoiseGenerator(0x19C2A7)
    private val airNoiseR = PinkNoiseGenerator(0x7B3E19)
    private val airFilterL = OnePoleLowPass(320f)
    private val airFilterR = OnePoleLowPass(340f)
    private val padWarmthL = OnePoleLowPass(1350f)
    private val padWarmthR = OnePoleLowPass(1350f)

    private val rng = FastAudioRng(0x31415926)

    // Sparse distant crystalline glint voice
    private var glintCountdownSamples: Int = AUDIO_SAMPLE_RATE * 3
    private var glintActive = false
    private var glintTimeSec = 0.0
    private var glintFreq = 880.0
    private var glintPan = 0f
    private var glintAmp = 0f

    // Smooth crossfade state: 0f = World 1, 1f = World 2
    @Volatile
    private var targetWorldBlend: Float = 0f
    private var currentWorldBlend: Float = 0f

    // Smooth enable/disable envelope (~1.2s gentle fade-in, ~0.25s fade-out)
    @Volatile
    private var targetEnabled: Boolean = true
    private var currentGain: Float = 0f

    private val invSr = 1.0 / AUDIO_SAMPLE_RATE.toDouble()
    private val twoPi = 2.0 * PI
    private val worldSlewPerSample = 1f / (AUDIO_SAMPLE_RATE * 2.0f) // 2.0s crossfade
    private val fadeInPerSample = 1f / (AUDIO_SAMPLE_RATE * 1.25f)
    private val fadeOutPerSample = 1f / (AUDIO_SAMPLE_RATE * 0.28f)

    fun setWorld(worldId: Int) {
        targetWorldBlend = if (worldId == 2) 1f else 0f
    }

    fun setEnabled(enabled: Boolean) {
        targetEnabled = enabled
    }

    fun resetFade() {
        currentGain = 0f
    }

    /**
     * Generates one stereo sample pair into outStereo[0] (L) and outStereo[1] (R).
     * Returns true if audible energy was written.
     */
    fun nextSample(outStereo: FloatArray): Boolean {
        val goalGain = if (targetEnabled) 1f else 0f
        if (currentGain < goalGain) {
            currentGain = (currentGain + fadeInPerSample).coerceAtMost(goalGain)
        } else if (currentGain > goalGain) {
            currentGain = (currentGain - fadeOutPerSample).coerceAtLeast(goalGain)
        }

        if (currentGain <= 0.0001f) {
            outStereo[0] = 0f
            outStereo[1] = 0f
            return false
        }

        // Smooth World 1 <-> World 2 crossfade
        val wbTarget = targetWorldBlend
        if (currentWorldBlend < wbTarget) {
            currentWorldBlend = (currentWorldBlend + worldSlewPerSample).coerceAtMost(wbTarget)
        } else if (currentWorldBlend > wbTarget) {
            currentWorldBlend = (currentWorldBlend - worldSlewPerSample).coerceAtLeast(wbTarget)
        }

        val w2Mix = currentWorldBlend
        val w1Mix = 1f - w2Mix

        var padL = 0.0
        var padR = 0.0

        for (i in w1Freqs.indices) {
            lfoPhases[i] += twoPi * (w1LfoRates[i] * w1Mix + w2LfoRates[i] * w2Mix) * invSr
            if (lfoPhases[i] > twoPi) lfoPhases[i] -= twoPi
            val breath = 0.62 + 0.38 * sin(lfoPhases[i])
            val stereoBreathR = 0.62 + 0.38 * sin(lfoPhases[i] + 0.85)

            // Subtle micro-detune between L and R gives wide, organic Monument Valley depth
            val detuneR = 1.0 + 0.0014 * (if (i % 2 == 0) 1.0 else -1.0)

            if (w1Mix > 0.001f) {
                val f1 = w1Freqs[i]
                phases1L[i] += twoPi * f1 * invSr
                phases1R[i] += twoPi * f1 * detuneR * invSr
                if (phases1L[i] > twoPi) phases1L[i] -= twoPi
                if (phases1R[i] > twoPi) phases1R[i] -= twoPi

                val g1 = w1Gains[i] * w1Mix
                padL += (sin(phases1L[i]) * 0.88 + sin(phases1L[i] * 2.0) * 0.08) * breath * g1
                padR += (sin(phases1R[i]) * 0.88 + sin(phases1R[i] * 2.0) * 0.08) * stereoBreathR * g1
            }

            if (w2Mix > 0.001f) {
                val f2 = w2Freqs[i]
                phases2L[i] += twoPi * f2 * invSr
                phases2R[i] += twoPi * f2 * (1.0 + 0.0019 * (if (i % 2 == 0) 1.0 else -1.0)) * invSr
                if (phases2L[i] > twoPi) phases2L[i] -= twoPi
                if (phases2R[i] > twoPi) phases2R[i] -= twoPi

                val g2 = w2Gains[i] * w2Mix
                padL += (sin(phases2L[i]) * 0.82 + sin(phases2L[i] * 2.0) * 0.14) * breath * g2
                padR += (sin(phases2R[i]) * 0.82 + sin(phases2R[i] * 2.0) * 0.14) * stereoBreathR * g2
            }
        }

        // Whisper-soft nocturnal stone chamber air floor
        val airL = airFilterL.process(airNoiseL.nextSample()) * 0.032f
        val airR = airFilterR.process(airNoiseR.nextSample()) * 0.032f

        // Sparse contemplative distant crystal glint (every 4.2 - 7.8 seconds)
        var glintL = 0f
        var glintR = 0f
        glintCountdownSamples--
        if (glintCountdownSamples <= 0) {
            val pool = if (w2Mix > 0.5f) w2GlintNotes else w1GlintNotes
            val pick = (rng.nextFloat01() * pool.size).toInt().coerceIn(0, pool.lastIndex)
            glintFreq = pool[pick]
            glintPan = rng.nextFloatSigned() * 0.72f
            glintAmp = 0.032f + rng.nextFloat01() * 0.018f
            glintTimeSec = 0.0
            glintActive = true
            glintCountdownSamples = (AUDIO_SAMPLE_RATE * (4.2f + rng.nextFloat01() * 3.6f)).toInt()
        }

        if (glintActive) {
            glintTimeSec += invSr
            val t = glintTimeSec
            val env = (1.0 - exp(-t * 28.0)) * exp(-t * 1.45)
            if (t > 3.2 || env < 0.0005) {
                glintActive = false
            } else {
                val sample = (
                    sin(twoPi * glintFreq * t) * 0.78 +
                        sin(twoPi * (glintFreq * 2.756) * t) * 0.16 * exp(-t * 3.5)
                    ) * env * glintAmp
                val panAngle = (glintPan + 1f) * 0.25f * PI.toFloat()
                glintL = (sample * cos(panAngle.toDouble())).toFloat()
                glintR = (sample * sin(panAngle.toDouble())).toFloat()
            }
        }

        val warmL = padWarmthL.process(padL.toFloat()) * 0.145f
        val warmR = padWarmthR.process(padR.toFloat()) * 0.145f

        val master = currentGain
        outStereo[0] = (warmL + airL + glintL) * master
        outStereo[1] = (warmR + airR + glintR) * master
        return true
    }
}
