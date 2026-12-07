package com.example.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

internal const val AUDIO_SAMPLE_RATE = 44100

/**
 * Lightweight deterministic xorshift32 PRNG for zero-allocation real-time audio noise.
 */
internal class FastAudioRng(seed: Int = 0x5EED1234) {
    private var state: Int = if (seed == 0) 0x13579BDF else seed

    fun nextFloatSigned(): Float {
        var x = state
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        state = x
        return (x.toFloat() / Int.MAX_VALUE.toFloat()).coerceIn(-1f, 1f)
    }

    fun nextFloat01(): Float = (nextFloatSigned() + 1f) * 0.5f
}

/**
 * 3-stage Voss-style smoothed pink noise generator for natural breath, wind, and stone air.
 */
internal class PinkNoiseGenerator(seed: Int = 0x4A7C91B3) {
    private val rng = FastAudioRng(seed)
    private var b0 = 0f
    private var b1 = 0f
    private var b2 = 0f

    fun nextSample(): Float {
        val white = rng.nextFloatSigned()
        b0 = 0.99765f * b0 + white * 0.0990460f
        b1 = 0.96300f * b1 + white * 0.2965164f
        b2 = 0.57000f * b2 + white * 1.0526913f
        return (b0 + b1 + b2 + white * 0.1848f) * 0.22f
    }
}

/**
 * Simple one-pole low-pass filter for warm acoustic tone shaping.
 */
internal class OnePoleLowPass(cutoffHz: Float, sampleRate: Int = AUDIO_SAMPLE_RATE) {
    private var z1 = 0f
    private var alpha = computeAlpha(cutoffHz, sampleRate)

    fun setCutoff(cutoffHz: Float, sampleRate: Int = AUDIO_SAMPLE_RATE) {
        alpha = computeAlpha(cutoffHz, sampleRate)
    }

    fun process(input: Float): Float {
        z1 += alpha * (input - z1)
        if (z1 in -1e-20f..1e-20f) z1 = 0f
        return z1
    }

    fun reset() {
        z1 = 0f
    }

    private fun computeAlpha(cutoffHz: Float, sr: Int): Float {
        val fc = cutoffHz.coerceIn(20f, sr * 0.45f)
        val rc = 1.0 / (2.0 * PI * fc)
        val dt = 1.0 / sr.toDouble()
        return (dt / (rc + dt)).toFloat()
    }
}

/**
 * Constant-skirt biquad band-pass filter used for stone contact taps, wind sweeps, and glass shards.
 */
internal class BiquadBandPass(
    centerHz: Float,
    q: Float,
    private val sampleRate: Int = AUDIO_SAMPLE_RATE
) {
    private var b0 = 0f
    private var b1 = 0f
    private var b2 = 0f
    private var a1 = 0f
    private var a2 = 0f

    private var x1 = 0f
    private var x2 = 0f
    private var y1 = 0f
    private var y2 = 0f

    init {
        configure(centerHz, q)
    }

    fun configure(centerHz: Float, q: Float) {
        val fc = centerHz.coerceIn(40f, sampleRate * 0.44f).toDouble()
        val safeQ = q.coerceIn(0.35f, 24f).toDouble()
        val w0 = 2.0 * PI * fc / sampleRate.toDouble()
        val cosW0 = cos(w0)
        val alpha = sin(w0) / (2.0 * safeQ)

        val a0 = 1.0 + alpha
        b0 = (alpha / a0).toFloat()
        b1 = 0f
        b2 = (-alpha / a0).toFloat()
        a1 = (-2.0 * cosW0 / a0).toFloat()
        a2 = ((1.0 - alpha) / a0).toFloat()
    }

    fun process(x0: Float): Float {
        val y0 = b0 * x0 + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x0
        y2 = y1
        y1 = if (y0 in -1e-20f..1e-20f) 0f else y0
        return y1
    }
}

/**
 * Low-pass damped comb filter (Freeverb building block) for warm stone-hall reverberation.
 */
private class DampedCombFilter(delaySamples: Int) {
    private val buffer = FloatArray(delaySamples)
    private var index = 0
    private var filterStore = 0f

    fun process(input: Float, feedback: Float, damp: Float): Float {
        val output = buffer[index]
        filterStore = output * (1f - damp) + filterStore * damp
        if (filterStore in -1e-20f..1e-20f) filterStore = 0f
        buffer[index] = input + filterStore * feedback
        index++
        if (index >= buffer.size) index = 0
        return output
    }

    fun clear() {
        buffer.fill(0f)
        filterStore = 0f
        index = 0
    }
}

/**
 * Schroeder all-pass diffuser for silky, non-metallic reverberation tails.
 */
private class AllPassDiffuser(delaySamples: Int, private val gain: Float = 0.5f) {
    private val buffer = FloatArray(delaySamples)
    private var index = 0

    fun process(input: Float): Float {
        val bufOut = buffer[index]
        val output = -input + bufOut
        buffer[index] = input + bufOut * gain
        index++
        if (index >= buffer.size) index = 0
        return output
    }

    fun clear() {
        buffer.fill(0f)
        index = 0
    }
}

/**
 * Lush Stereo Stone-Chamber Reverb (Freeverb topology: 4 damped combs + 2 all-pass diffusers
 * per channel with +23-sample L/R stereo decorrelation and gentle high-frequency damping).
 */
internal class StereoChamberReverb {
    private val combsL = arrayOf(
        DampedCombFilter(1422),
        DampedCombFilter(1491),
        DampedCombFilter(1557),
        DampedCombFilter(1617)
    )
    private val combsR = arrayOf(
        DampedCombFilter(1422 + 23),
        DampedCombFilter(1491 + 23),
        DampedCombFilter(1557 + 23),
        DampedCombFilter(1617 + 23)
    )

    private val allPassL = arrayOf(
        AllPassDiffuser(556),
        AllPassDiffuser(441)
    )
    private val allPassR = arrayOf(
        AllPassDiffuser(556 + 23),
        AllPassDiffuser(441 + 23)
    )

    private val wetToneL = OnePoleLowPass(5400f)
    private val wetToneR = OnePoleLowPass(5400f)

    private val feedback = 0.805f
    private val damp = 0.36f
    private val inputGain = 0.20f

    fun processSample(inL: Float, inR: Float, outStereo: FloatArray) {
        val xL = (inL * 0.85f + inR * 0.15f) * inputGain
        val xR = (inR * 0.85f + inL * 0.15f) * inputGain

        var accL = 0f
        var accR = 0f
        for (i in combsL.indices) {
            accL += combsL[i].process(xL, feedback, damp)
            accR += combsR[i].process(xR, feedback, damp)
        }

        for (i in allPassL.indices) {
            accL = allPassL[i].process(accL)
            accR = allPassR[i].process(accR)
        }

        outStereo[0] = wetToneL.process(accL)
        outStereo[1] = wetToneR.process(accR)
    }

    fun clear() {
        combsL.forEach { it.clear() }
        combsR.forEach { it.clear() }
        allPassL.forEach { it.clear() }
        allPassR.forEach { it.clear() }
        wetToneL.reset()
        wetToneR.reset()
    }
}

/**
 * Warm analog-style soft limiter using hyperbolic tangent so layered chimes never hard-clip.
 */
internal fun softLimitSample(sample: Float): Float {
    val driven = sample * 1.05f
    return tanh(driven.toDouble()).toFloat()
}
