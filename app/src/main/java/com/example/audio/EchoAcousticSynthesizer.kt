package com.example.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Physical-acoustic Monument Valley-inspired sound synthesizer (44.1kHz mono float waveforms,
 * subsequently positioned in stereo and routed through StereoChamberReverb).
 *
 * Uses modal resonator partial ratios (marimba bars, struck crystal glass, slate stone, obsidian gong)
 * and bandpass-filtered noise impulses instead of generic electronic sine beeps.
 */
internal object EchoAcousticSynthesizer {

    // World 1: Warm D Dorian Pentatonic (D4, E4, F4, A4, C5, D5, E5, A5)
    private val world1Scale = doubleArrayOf(
        293.66, 329.63, 349.23, 440.00, 523.25, 587.33, 659.25, 880.00
    )

    // World 2: Translucent E Lydian Pentatonic (E4, F#4, G#4, B4, D#5, E5, F#5, B5)
    private val world2Scale = doubleArrayOf(
        329.63, 369.99, 415.30, 493.88, 622.25, 659.25, 739.99, 987.77
    )

    private val stepMotifPattern = intArrayOf(0, 2, 3, 1, 4, 3, 2, 5)

    private fun scaleForWorld(worldId: Int): DoubleArray =
        if (worldId == 2) world2Scale else world1Scale

    /**
     * Tactile slate-stone footstep + warm wooden/stone marimba body tuned to the active world scale.
     * Each step shifts subtly in pitch & transient texture so movement feels alive and musical.
     */
    fun synthesizeStep(worldId: Int, phraseIndex: Int): FloatArray {
        val scale = scaleForWorld(worldId)
        val noteIdx = stepMotifPattern[phraseIndex.floorMod(stepMotifPattern.size)]
        val rng = FastAudioRng(0x11A7 + phraseIndex * 7919 + worldId * 131)
        val detune = 1.0 + (rng.nextFloatSigned() * 0.0065)
        // Lower octave for grounded architectural warmth
        val bodyFreq = scale[noteIdx] * 0.5 * detune

        val tapFilter = BiquadBandPass(
            centerHz = 1280f + rng.nextFloatSigned() * 220f,
            q = 2.1f
        )
        val bodyLowPass = OnePoleLowPass(2600f)

        return synth(durationSec = 0.24) { t, _ ->
            // 1. Crisp slate-tile contact transient (first ~16ms)
            val noiseEnv = exp(-t * 175.0)
            val stoneTap = tapFilter.process(rng.nextFloatSigned()) * noiseEnv * 0.62

            // 2. Muted stone/marimba resonant bar (1.0x + 3.93x marimba overtone)
            val attack = 1.0 - exp(-t * 460.0)
            val fundEnv = attack * exp(-t * 15.5)
            val bar2Env = attack * exp(-t * 58.0)
            val harmonicBody = (
                sin(2.0 * PI * bodyFreq * t) * 0.78 * fundEnv +
                    sin(2.0 * PI * (bodyFreq * 3.93) * t) * 0.16 * bar2Env +
                    sin(2.0 * PI * (bodyFreq * 2.0) * t) * 0.12 * attack * exp(-t * 28.0)
                ) * 0.34

            // 3. Soft sub-stone thump for physical weight
            val subThump = sin(2.0 * PI * 96.0 * t) * exp(-t * 52.0) * 0.16

            bodyLowPass.process((stoneTap + harmonicBody + subThump).toFloat()).toDouble()
        }
    }

    /**
     * Delicate hollow ladder rung knock — brighter pitch lift climbing up, softer downward knock climbing down.
     */
    fun synthesizeClimb(isUp: Boolean, worldId: Int, phraseIndex: Int): FloatArray {
        val scale = scaleForWorld(worldId)
        val baseNote = if (isUp) {
            scale[(3 + (phraseIndex % 4)).coerceAtMost(scale.lastIndex)]
        } else {
            scale[(2 - (phraseIndex % 3)).coerceAtLeast(0)]
        }
        val rng = FastAudioRng(0x39B1 + phraseIndex * 3571 + if (isUp) 17 else 53)
        val rungFilter = BiquadBandPass(if (isUp) 2150f else 1550f, 3.2f)

        return synth(durationSec = 0.18) { t, _ ->
            val env1 = exp(-t * 145.0)
            val knock1 = rungFilter.process(rng.nextFloatSigned()) * env1 * 0.45

            // Secondary subtle grip/step double-tap 16ms later
            val t2 = t - 0.016
            val body = if (t2 >= 0.0) {
                val att = 1.0 - exp(-t2 * 520.0)
                val kalimba = (
                    sin(2.0 * PI * baseNote * t2) * exp(-t2 * 22.0) * 0.65 +
                        sin(2.0 * PI * (baseNote * 2.92) * t2) * exp(-t2 * 64.0) * 0.18
                    ) * att * 0.24
                kalimba
            } else {
                0.0
            }
            knock1 + body
        }
    }

    /**
     * Resonant Obsidian Shadow awakening (when recording hits K steps and the Shadow materializes).
     * Deep bowed-glass fifth swell + hollow obsidian stone chime.
     */
    fun synthesizeShadowSpawn(worldId: Int): FloatArray {
        val root = if (worldId == 2) 164.81 else 146.83 // E3 or D3
        val fifth = root * 1.4983
        val ninth = root * 2.2449
        val rng = FastAudioRng(0x7051 + worldId * 97)
        val stoneFilter = BiquadBandPass(740f, 2.8f)

        return synth(durationSec = 1.15) { t, dur ->
            val p = t / dur
            // Soft hollow obsidian stone impact right at onset
            val stoneImpulse = stoneFilter.process(rng.nextFloatSigned()) * exp(-t * 95.0) * 0.35
            val stoneRing = (
                sin(2.0 * PI * root * t) * exp(-t * 7.5) * 0.35 +
                    sin(2.0 * PI * (root * 2.756) * t) * exp(-t * 16.0) * 0.14
                ) * (1.0 - exp(-t * 280.0))

            // Bowed translucent glass fifth swell
            val swellEnv = (1.0 - exp(-t * 7.5)) * exp(-t * 2.3) * (1.0 - p * 0.25)
            val vibrato = 1.0 + 0.0025 * sin(2.0 * PI * 3.8 * t)
            val glassChord = (
                sin(2.0 * PI * root * vibrato * t) * 0.42 +
                    sin(2.0 * PI * fifth * (1.0 - 0.002 * sin(2.0 * PI * 2.9 * t)) * t) * 0.34 +
                    sin(2.0 * PI * ninth * t) * 0.16 * exp(-t * 1.4)
                ) * swellEnv * 0.32

            stoneImpulse + stoneRing * 0.42 + glassChord
        }
    }

    /**
     * Natural air-rush drop followed by a heavy, tactile stone slab landing thud and subtle slate ring.
     */
    fun synthesizeDrop(worldId: Int): FloatArray {
        val pink = PinkNoiseGenerator(0x8831 + worldId * 41)
        val airFilter = BiquadBandPass(980f, 1.35f)
        val landDustFilter = BiquadBandPass(860f, 1.9f)
        val landTone = if (worldId == 2) 164.81 else 146.83
        var phaseSub = 0.0

        return synth(durationSec = 0.44) { t, dur ->
            val p = t / dur
            // Phase 1: Soft falling air whoosh (0..0.24s)
            val airEnv = if (t < 0.24) {
                val ap = t / 0.24
                sin(PI * ap) * 0.38
            } else {
                0.0
            }
            if ((t * AUDIO_SAMPLE_RATE).toInt() % 32 == 0) {
                airFilter.configure((1050.0 - 680.0 * p.coerceAtMost(0.6) / 0.6).toFloat(), 1.4f)
            }
            val airRush = airFilter.process(pink.nextSample()) * airEnv

            // Phase 2: Grounded stone landing impact at t = 0.21s
            val lt = t - 0.21
            val landing = if (lt >= 0.0) {
                val subFreq = 132.0 * exp(-lt * 16.0) + 56.0
                phaseSub += 2.0 * PI * subFreq / AUDIO_SAMPLE_RATE
                val subBody = sin(phaseSub) * exp(-lt * 22.0) * 0.56
                val slateCrush = landDustFilter.process(pink.nextSample()) * exp(-lt * 72.0) * 0.65
                val stoneResonance = (
                    sin(2.0 * PI * landTone * lt) * 0.22 * exp(-lt * 14.0) +
                        sin(2.0 * PI * (landTone * 2.756) * lt) * 0.08 * exp(-lt * 32.0)
                    ) * (1.0 - exp(-lt * 420.0))
                subBody + slateCrush + stoneResonance
            } else {
                0.0
            }

            airRush + landing
        }
    }

    /**
     * Recessed stone pressure plate click answered by a shimmering struck crystal bell.
     */
    fun synthesizePlate(worldId: Int): FloatArray {
        val bellBase = if (worldId == 2) 493.88 else 440.00 // B4 or A4
        val bellFifth = bellBase * 1.4983
        val rng = FastAudioRng(0x5529 + worldId * 89)
        val latchFilter = BiquadBandPass(1100f, 2.4f)

        return synth(durationSec = 0.96) { t, _ ->
            // Mechanical stone-plate latch (double crisp click 12ms apart)
            val click1 = latchFilter.process(rng.nextFloatSigned()) * exp(-t * 210.0) * 0.52
            val click2 = if (t >= 0.012) {
                val t2 = t - 0.012
                sin(2.0 * PI * 185.0 * t2) * exp(-t2 * 85.0) * 0.24
            } else {
                0.0
            }

            // Struck crystal singing-bell (inharmonic glass modes 1.0, 2.756, 5.404)
            val bt = t - 0.018
            val crystalBell = if (bt >= 0.0) {
                val att = 1.0 - exp(-bt * 420.0)
                val shimmer = 1.0 + 0.09 * sin(2.0 * PI * 3.4 * bt)
                val mainVoice = (
                    sin(2.0 * PI * bellBase * bt) * exp(-bt * 3.1) * 0.62 +
                        sin(2.0 * PI * (bellBase * 2.756) * bt) * exp(-bt * 8.2) * 0.24 +
                        sin(2.0 * PI * (bellBase * 5.404) * bt) * exp(-bt * 18.0) * 0.09
                    ) * shimmer
                val upperFifth = (
                    sin(2.0 * PI * bellFifth * bt) * exp(-bt * 4.2) * 0.36 +
                        sin(2.0 * PI * (bellFifth * 2.756) * bt) * exp(-bt * 12.0) * 0.11
                    )
                (mainVoice + upperFifth) * att * 0.34
            } else {
                0.0
            }

            click1 + click2 + crystalBell
        }
    }

    /**
     * Phase 1 of Quantum Portal Warp (0.21s): Vacuum implosion / air-suction dissolve at the entry portal.
     * Non-melodic reverse-envelope bandpass air suction + sub-pressure drop that cuts cleanly
     * into a brief vacuum silence pocket before materialization.
     */
    fun synthesizeTeleportOut(worldId: Int): FloatArray {
        val pink = PinkNoiseGenerator(0x99F3 + worldId * 19)
        val airSuction = BiquadBandPass(1450f, 1.9f)
        val dustImplode = BiquadBandPass(2600f, 3.4f)
        var subPhase = 0.0

        return synth(durationSec = 0.21) { t, dur ->
            val p = (t / dur).coerceIn(0.0, 1.0)
            // Reverse suction envelope: builds pressure smoothly toward the portal core, then snaps shut
            val attack = 1.0 - exp(-t * 42.0)
            val snapCut = if (p > 0.91) ((1.0 - p) / 0.09).coerceIn(0.0, 1.0) else 1.0
            val reverseSwell = (0.18 + 0.82 * p * p) * attack * snapCut

            if ((t * AUDIO_SAMPLE_RATE).toInt() % 24 == 0) {
                // Air collapses inward from high-mid to tight low vacuum
                val airFreq = (1480.0 * exp(-p * 1.75) + 180.0).toFloat()
                airSuction.configure(airFreq, 2.0f)
                val dustFreq = (2800.0 * exp(-p * 1.15) + 650.0).toFloat()
                dustImplode.configure(dustFreq, 3.6f)
            }

            val noise = pink.nextSample()
            val suctionAir = airSuction.process(noise) * reverseSwell * 0.95
            val fineDust = dustImplode.process(noise) * reverseSwell * 0.22

            // Deep sub-pressure implosion dropping 175 Hz -> 60 Hz
            val subFreq = 175.0 * exp(-p * 1.08) + 2.0
            subPhase += 2.0 * PI * subFreq / AUDIO_SAMPLE_RATE
            val subDrop = sin(subPhase) * reverseSwell * 0.44

            suctionAir + fineDust + subDrop
        }
    }

    /**
     * Phase 2 of Quantum Portal Warp (0.24s): Hollow spatial pressure-release pop at the exit portal.
     * Crisp vacuum-seal air expansion + subtle dark stone-glass settle (no ascending RPG chimes).
     */
    fun synthesizeTeleportIn(worldId: Int): FloatArray {
        val pink = PinkNoiseGenerator(0x74C1 + worldId * 31)
        val sealPopFilter = BiquadBandPass(1650f, 2.3f)
        val airBurstFilter = BiquadBandPass(540f, 1.5f)
        val stoneBase = if (worldId == 2) 164.81 else 146.83 // Low E3 / D3 architectural body
        var popPhase = 0.0

        return synth(durationSec = 0.24) { t, dur ->
            val p = (t / dur).coerceIn(0.0, 1.0)
            // Hollow vacuum-release pop: quick resonant expansion 74 Hz -> 146 Hz over first ~45ms
            val popFreq = 74.0 + 74.0 * (1.0 - exp(-t * 48.0))
            popPhase += 2.0 * PI * popFreq / AUDIO_SAMPLE_RATE
            val popEnv = (1.0 - exp(-t * 420.0)) * exp(-t * 21.0)
            val hollowPop = sin(popPhase) * popEnv * 0.58

            // Crisp micro-seal air release transient (~12ms)
            val noise = pink.nextSample()
            val microSeal = sealPopFilter.process(noise) * exp(-t * 210.0) * 0.52
            val softAirOut = airBurstFilter.process(noise) * (1.0 - exp(-t * 180.0)) * exp(-t * 24.0) * 0.36

            // Very restrained dark stone-glass architectural settle so it belongs to the Monument Noir space
            val settleEnv = (1.0 - exp(-t * 260.0)) * exp(-t * 13.5) * (1.0 - p * 0.15)
            val stoneSettle = (
                sin(2.0 * PI * stoneBase * t) * 0.22 +
                    sin(2.0 * PI * (stoneBase * 2.756) * t) * 0.06 * exp(-t * 24.0)
                ) * settleEnv

            hollowPop + microSeal + softAirOut + stoneSettle
        }
    }

    /**
     * Cinematic Time Paradox: delicate glass fracture shards + deep dissonant obsidian gong.
     * Dramatic and haunting without harsh electronic buzzing.
     */
    fun synthesizeParadox(): FloatArray {
        val rng = FastAudioRng(0x6D04A1)
        val shardFilter = BiquadBandPass(3100f, 3.8f)
        val shardFreqs = doubleArrayOf(2480.0, 3190.0, 1890.0, 3760.0, 2740.0)
        val shardOnsets = doubleArrayOf(0.0, 0.014, 0.031, 0.052, 0.078)

        return synth(durationSec = 1.18) { t, _ ->
            // Initial glass snap impulse
            val snap = shardFilter.process(rng.nextFloatSigned()) * exp(-t * 120.0) * 0.48

            // Staggered crystalline fracture pings
            var shards = 0.0
            for (i in shardFreqs.indices) {
                val st = t - shardOnsets[i]
                if (st >= 0.0) {
                    val f = shardFreqs[i]
                    shards += (
                        sin(2.0 * PI * f * st) * exp(-st * 24.0) * 0.55 +
                            sin(2.0 * PI * (f * 1.414) * st) * exp(-st * 38.0) * 0.28
                        ) * (1.0 - exp(-st * 700.0)) * 0.14
                }
            }

            // Deep dark obsidian gong + minor-second glass groan (A2 + Bb2 dark tension)
            val gt = t - 0.012
            val gong = if (gt >= 0.0) {
                val att = 1.0 - exp(-gt * 95.0)
                val env = att * exp(-gt * 2.45)
                val pitchSag = 1.0 - 0.045 * (1.0 - exp(-gt * 2.5))
                val f1 = 110.0 * pitchSag
                val f2 = 116.54 * pitchSag // eerie minor-second beat
                val f3 = 231.0 * pitchSag  // inharmonic dark bronze-stone mode
                (
                    sin(2.0 * PI * f1 * gt) * 0.48 +
                        sin(2.0 * PI * f2 * gt) * 0.36 +
                        sin(2.0 * PI * f3 * gt) * 0.22 * exp(-gt * 3.8) +
                        sin(2.0 * PI * (f1 * 3.42) * gt) * 0.11 * exp(-gt * 7.5)
                    ) * env * 0.42
            } else {
                0.0
            }

            snap + shards + gong
        }
    }

    /**
     * Abyss Fall: hollow stone-chasm wind sweeping downward + a lonely fading distant crystal tone.
     */
    fun synthesizeAbyss(): FloatArray {
        val pink = PinkNoiseGenerator(0x41B99E)
        val chasmFilter = BiquadBandPass(640f, 2.2f)
        var chimePhase = 0.0

        return synth(durationSec = 1.12) { t, dur ->
            val p = t / dur
            if ((t * AUDIO_SAMPLE_RATE).toInt() % 48 == 0) {
                val windFreq = (660.0 * exp(-p * 1.55) + 120.0).toFloat()
                chasmFilter.configure(windFreq, 2.3f)
            }
            val windEnv = (1.0 - exp(-t * 14.0)) * (1.0 - p) * exp(-t * 1.35)
            val wind = chasmFilter.process(pink.nextSample()) * windEnv * 0.92

            // Distant melancholic descending crystal breath
            val noteFreq = 392.0 * exp(-p * 0.52)
            chimePhase += 2.0 * PI * noteFreq / AUDIO_SAMPLE_RATE
            val chimeEnv = (1.0 - exp(-t * 18.0)) * exp(-t * 3.1)
            val distantTone = (
                sin(chimePhase) * 0.65 +
                    sin(chimePhase * 2.756) * 0.14 * exp(-t * 5.0)
                ) * chimeEnv * 0.22

            wind + distantTone
        }
    }

    /**
     * Lush Monument Valley-inspired Victory Ascension:
     * Staggered warm marimba + struck crystal bells forming a radiant Major-9th resolution.
     */
    fun synthesizeVictory(worldId: Int): FloatArray {
        // World 1 resolves D Dorian -> bright D Major 9; World 2 resolves -> radiant E Major 9
        val notes = if (worldId == 2) {
            doubleArrayOf(329.63, 415.30, 493.88, 622.25, 739.99, 987.77)
        } else {
            doubleArrayOf(293.66, 369.99, 440.00, 554.37, 659.25, 880.00)
        }
        val onsets = doubleArrayOf(0.0, 0.095, 0.185, 0.290, 0.405, 0.545)

        return synth(durationSec = 1.65) { t, _ ->
            var sum = 0.0
            for (i in notes.indices) {
                val onset = onsets[i]
                if (t >= onset) {
                    val nt = t - onset
                    val f = notes[i]
                    val att = 1.0 - exp(-nt * 360.0)
                    val decayRate = if (i == notes.lastIndex) 2.05 else 2.85
                    val env = att * exp(-nt * decayRate)

                    // Blend warm marimba body + crystal bell upper shimmer
                    val marimba = sin(2.0 * PI * f * nt) * 0.72 +
                        sin(2.0 * PI * (f * 3.93) * nt) * 0.10 * exp(-nt * 22.0)
                    val crystal = sin(2.0 * PI * (f * 2.0) * nt) * 0.22 * exp(-nt * 4.5) +
                        sin(2.0 * PI * (f * 2.756) * nt) * 0.11 * exp(-nt * 9.5)

                    val weight = if (i == notes.lastIndex) 0.25 else 0.19
                    sum += (marimba + crystal) * env * weight
                }
            }
            sum
        }
    }

    /**
     * Gentle tactile ceramic/pebble UI click — crisp, quiet, never jarring.
     */
    fun synthesizeUiClick(): FloatArray {
        val rng = FastAudioRng(0x2241C)
        val filter = BiquadBandPass(1750f, 2.8f)

        return synth(durationSec = 0.065) { t, _ ->
            val tap = filter.process(rng.nextFloatSigned()) * exp(-t * 230.0) * 0.42
            val ceramicBody = sin(2.0 * PI * 680.0 * t) * (1.0 - exp(-t * 600.0)) * exp(-t * 62.0) * 0.20
            tap + ceramicBody
        }
    }

    /**
     * Soft muted downward glass interval for Undo (feels like gently rewinding one step).
     */
    fun synthesizeUndo(worldId: Int): FloatArray {
        val f1 = if (worldId == 2) 659.25 else 587.33
        val f2 = if (worldId == 2) 493.88 else 440.00
        return synth(durationSec = 0.18) { t, _ ->
            val n1 = sin(2.0 * PI * f1 * t) * (1.0 - exp(-t * 480.0)) * exp(-t * 32.0) * 0.18
            val t2 = t - 0.045
            val n2 = if (t2 >= 0.0) {
                (sin(2.0 * PI * f2 * t2) * 0.8 + sin(2.0 * PI * (f2 * 2.756) * t2) * 0.12 * exp(-t2 * 40.0)) *
                    (1.0 - exp(-t2 * 420.0)) * exp(-t2 * 20.0) * 0.22
            } else {
                0.0
            }
            n1 + n2
        }
    }

    /**
     * Clean stone-breath sweep for Restarting a level.
     */
    fun synthesizeRestart(worldId: Int): FloatArray {
        val pink = PinkNoiseGenerator(0x91E4 + worldId)
        val brush = BiquadBandPass(1100f, 1.8f)
        val root = if (worldId == 2) 329.63 else 293.66

        return synth(durationSec = 0.26) { t, dur ->
            val p = t / dur
            val air = brush.process(pink.nextSample()) * sin(PI * p) * 0.34
            val chime = (
                sin(2.0 * PI * root * t) * 0.55 +
                    sin(2.0 * PI * (root * 1.4983) * t) * 0.35
                ) * (1.0 - exp(-t * 280.0)) * exp(-t * 14.0) * 0.20
            air + chime
        }
    }

    private inline fun synth(
        durationSec: Double,
        generator: (t: Double, dur: Double) -> Double
    ): FloatArray {
        val count = (AUDIO_SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        val invSr = 1.0 / AUDIO_SAMPLE_RATE.toDouble()
        for (i in 0 until count) {
            val t = i * invSr
            out[i] = generator(t, durationSec).toFloat().coerceIn(-1.2f, 1.2f)
        }
        return out
    }

    private fun Int.floorMod(mod: Int): Int {
        val r = this % mod
        return if (r < 0) r + mod else r
    }
}
