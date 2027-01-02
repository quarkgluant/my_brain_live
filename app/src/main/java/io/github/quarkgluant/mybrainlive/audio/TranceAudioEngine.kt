package io.github.quarkgluant.mybrainlive.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Moteur de synthèse audio STÉRÉO temps réel en boucle fermée pour l'Hypnose & la Transe Cognitive (TCAI).
 *
 * Génère en direct (sans fichiers audio externes) :
 * 1. Battements binauraux stéréo (porteuse 100–200 Hz, battement dynamique < 10 Hz — cf. Sombrun).
 * 2. Tambour chamanique organique synthétisé (~4–4,5 Hz / 240–270 BPM — cf. Hove 2016, Gordon 2026).
 * 3. Nappes harmoniques Alpha (tiède) et Theta (profonde) mixées par l'EEG (cf. Gruzelier 2009, Jensen 2016).
 * 4. Texture douce de bruit rose filtré (favorise le découplage perceptif / auditory gating).
 * 5. Micro-carillon non intrusif lors du franchissement Crossover Theta > Alpha.
 * 6. Estompage adaptatif (Auto-Induction TCAI) lorsque l'état modifié se stabilise.
 */
object TranceAudioEngine {

    private const val SAMPLE_RATE = 44100
    private const val TWO_PI = 2.0 * PI

    @Volatile
    private var isRunning = false

    // Paramètres cibles mis à jour dynamiquement par la boucle fermée EEG
    @Volatile
    private var targetCarrierHz = 136.1

    @Volatile
    private var targetBeatHz = 8.0

    @Volatile
    private var targetDrumEnabled = true

    @Volatile
    private var targetDrumLevel = 0.55

    @Volatile
    private var targetBinauralLevel = 0.45

    @Volatile
    private var targetAlphaPadLevel = 0.35

    @Volatile
    private var targetThetaPadLevel = 0.25

    @Volatile
    private var targetPinkNoiseLevel = 0.08

    @Volatile
    private var targetSupportGain = 1.0 // 1.0 = soutien plein, -> 0.05 en Auto-Induction

    @Volatile
    private var targetMasterVolume = 0.75

    // Déclencheur non bloquant pour le micro-carillon de Crossover
    @Volatile
    private var pendingCrossoverChime = false

    @Volatile
    private var pendingReEmergenceChime = false

    private var audioThread: Thread? = null

    fun isActive(): Boolean = isRunning

    @Synchronized
    fun start(
        carrierHz: Float,
        initialBeatHz: Float,
        drumEnabled: Boolean,
        masterVolume: Float = 0.75f,
    ) {
        targetCarrierHz = carrierHz.toDouble().coerceIn(100.0, 220.0)
        targetBeatHz = initialBeatHz.toDouble().coerceIn(2.0, 16.0)
        targetDrumEnabled = drumEnabled
        targetMasterVolume = masterVolume.toDouble().coerceIn(0.0, 1.0)
        targetSupportGain = 1.0

        if (isRunning) return
        isRunning = true

        // Arrêter le son continu classique s'il tourne pour éviter tout chevauchement
        if (MeditationTonePlayer.isContinuousActive()) {
            MeditationTonePlayer.stopContinuousTone()
        }

        audioThread = Thread {
            runSynthesisLoop()
        }.apply {
            name = "TranceAudioEngineThread"
            isDaemon = true
            start()
        }
    }

    @Synchronized
    fun stop() {
        isRunning = false
        audioThread = null
    }

    fun updateClosedLoopParams(
        carrierHz: Float,
        beatHz: Float,
        drumEnabled: Boolean,
        drumLevel: Float,
        binauralLevel: Float,
        alphaPadLevel: Float,
        thetaPadLevel: Float,
        pinkNoiseLevel: Float,
        supportGain: Float,
        masterVolume: Float,
    ) {
        targetCarrierHz = carrierHz.toDouble().coerceIn(100.0, 220.0)
        targetBeatHz = beatHz.toDouble().coerceIn(2.0, 16.0)
        targetDrumEnabled = drumEnabled
        targetDrumLevel = drumLevel.toDouble().coerceIn(0.0, 1.0)
        targetBinauralLevel = binauralLevel.toDouble().coerceIn(0.0, 1.0)
        targetAlphaPadLevel = alphaPadLevel.toDouble().coerceIn(0.0, 1.0)
        targetThetaPadLevel = thetaPadLevel.toDouble().coerceIn(0.0, 1.0)
        targetPinkNoiseLevel = pinkNoiseLevel.toDouble().coerceIn(0.0, 0.35)
        targetSupportGain = supportGain.toDouble().coerceIn(0.0, 1.0)
        targetMasterVolume = masterVolume.toDouble().coerceIn(0.0, 1.0)
    }

    fun triggerCrossoverChime() {
        if (isRunning) {
            pendingCrossoverChime = true
        }
    }

    fun triggerReEmergenceChime() {
        if (isRunning) {
            pendingReEmergenceChime = true
        }
    }

    private fun runSynthesisLoop() {
        var track: AudioTrack? = null
        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val bufferSize = maxOf(minBuffer, 8192)

            track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .build(),
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM,
                )
            }

            track.play()

            val framesPerChunk = 1024
            val stereoBuffer = ShortArray(framesPerChunk * 2)

            // États lissés (portamento sans clic)
            var curCarrier = targetCarrierHz
            var curBeat = targetBeatHz
            var curDrumLevel = targetDrumLevel
            var curBinauralLevel = targetBinauralLevel
            var curAlphaPad = targetAlphaPadLevel
            var curThetaPad = targetThetaPadLevel
            var curPinkLevel = targetPinkNoiseLevel
            var curSupportGain = targetSupportGain
            var curMasterVol = targetMasterVolume
            var fadeInGain = 0.0

            // Phases des oscillateurs
            var phaseBinL = 0.0
            var phaseBinR = 0.0
            var phaseAlpha1 = 0.0
            var phaseAlpha2 = 0.0
            var phaseTheta1 = 0.0
            var phaseTheta2 = 0.0
            var phaseLfo = 0.0

            // Synthèse tambour chamanique organique
            var samplesSinceLastHit = 0
            var drumAgeSec = 10.0 // inactif au départ
            var drumBodyPhase = 0.0
            var drumOverPhase = 0.0
            var drumBeatCounter = 0
            var drumAccent = 1.0

            // Micro-carillon doux (Crossover / Ré-émergence)
            var chimeAgeSec = 10.0
            var chimeBaseFreq = 288.0
            var chimeGain = 0.14

            // Filtre bruit rose (Paul Kellet)
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var b3 = 0.0
            var b4 = 0.0
            var b5 = 0.0
            var b6 = 0.0

            val dt = 1.0 / SAMPLE_RATE

            while (isRunning) {
                // Lissage par bloc
                val smooth = 0.04
                curCarrier += (targetCarrierHz - curCarrier) * smooth
                curBeat += (targetBeatHz - curBeat) * smooth
                curDrumLevel += ((if (targetDrumEnabled) targetDrumLevel else 0.0) - curDrumLevel) * smooth
                curBinauralLevel += (targetBinauralLevel - curBinauralLevel) * smooth
                curAlphaPad += (targetAlphaPadLevel - curAlphaPad) * smooth
                curThetaPad += (targetThetaPadLevel - curThetaPad) * smooth
                curPinkLevel += (targetPinkNoiseLevel - curPinkLevel) * smooth
                curSupportGain += (targetSupportGain - curSupportGain) * 0.015
                curMasterVol += (targetMasterVolume - curMasterVol) * smooth

                if (pendingCrossoverChime) {
                    pendingCrossoverChime = false
                    chimeAgeSec = 0.0
                    chimeBaseFreq = 256.0 // Do grave doux et apaisant
                    chimeGain = 0.14
                } else if (pendingReEmergenceChime) {
                    pendingReEmergenceChime = false
                    chimeAgeSec = 0.0
                    chimeBaseFreq = 432.0 // Harmonique claire de retour
                    chimeGain = 0.22
                }

                // Fréquences binaurales gauche / droite
                val freqBinL = curCarrier - (curBeat * 0.5)
                val freqBinR = curCarrier + (curBeat * 0.5)
                val incBinL = TWO_PI * freqBinL * dt
                val incBinR = TWO_PI * freqBinR * dt

                // Nappes harmoniques Alpha (216 Hz + quinte 324 Hz) et Theta (108 Hz + 162 Hz)
                val incAlpha1 = TWO_PI * 216.0 * dt
                val incAlpha2 = TWO_PI * 324.0 * dt
                val incTheta1 = TWO_PI * 108.0 * dt
                val incTheta2 = TWO_PI * 162.0 * dt
                val incLfo = TWO_PI * 0.14 * dt // respiration lente ~7 s

                // Cadence du tambour chamanique (plafonnée entre 3.5 Hz et 6.0 Hz pour rester naturelle)
                val drumRateHz = curBeat.coerceIn(3.5, 6.0)
                val samplesPerHit = (SAMPLE_RATE / drumRateHz).toInt().coerceAtLeast(1)

                for (i in 0 until framesPerChunk) {
                    if (fadeInGain < 1.0) {
                        fadeInGain = (fadeInGain + 0.00004).coerceAtMost(1.0)
                    }

                    // 1. Battements binauraux stéréo (100–200 Hz porteuse, <10 Hz battement)
                    phaseBinL += incBinL
                    if (phaseBinL >= TWO_PI) phaseBinL -= TWO_PI
                    phaseBinR += incBinR
                    if (phaseBinR >= TWO_PI) phaseBinR -= TWO_PI

                    val binL = sin(phaseBinL) * curBinauralLevel
                    val binR = sin(phaseBinR) * curBinauralLevel

                    // 2. Nappes harmoniques Alpha & Theta (respiration subtile LFO)
                    phaseAlpha1 += incAlpha1
                    if (phaseAlpha1 >= TWO_PI) phaseAlpha1 -= TWO_PI
                    phaseAlpha2 += incAlpha2
                    if (phaseAlpha2 >= TWO_PI) phaseAlpha2 -= TWO_PI

                    phaseTheta1 += incTheta1
                    if (phaseTheta1 >= TWO_PI) phaseTheta1 -= TWO_PI
                    phaseTheta2 += incTheta2
                    if (phaseTheta2 >= TWO_PI) phaseTheta2 -= TWO_PI

                    phaseLfo += incLfo
                    if (phaseLfo >= TWO_PI) phaseLfo -= TWO_PI
                    val lfoMod = 0.85 + 0.15 * sin(phaseLfo)

                    val alphaSampleL = (sin(phaseAlpha1) * 0.65 + sin(phaseAlpha2) * 0.35) * curAlphaPad * 0.45 * lfoMod
                    val alphaSampleR = (sin(phaseAlpha1 + 0.25) * 0.65 + sin(phaseAlpha2 - 0.15) * 0.35) * curAlphaPad * 0.45 * lfoMod

                    val thetaSampleL = (sin(phaseTheta1) * 0.72 + sin(phaseTheta2) * 0.28) * curThetaPad * 0.55 * (1.7 - lfoMod)
                    val thetaSampleR = (sin(phaseTheta1 - 0.2) * 0.72 + sin(phaseTheta2 + 0.2) * 0.28) * curThetaPad * 0.55 * (1.7 - lfoMod)

                    // 3. Tambour chamanique organique synthétisé (peau + résonance de fût + micro-accent)
                    var drumL = 0.0
                    var drumR = 0.0
                    if (curDrumLevel > 0.005) {
                        samplesSinceLastHit++
                        if (samplesSinceLastHit >= samplesPerHit) {
                            samplesSinceLastHit = 0
                            drumAgeSec = 0.0
                            drumBodyPhase = 0.0
                            drumOverPhase = 0.0
                            drumBeatCounter = (drumBeatCounter + 1) % 4
                            // Léger accent organique sur le temps 1 + micro-variation humaine
                            val baseAccent = if (drumBeatCounter == 0) 1.0 else 0.82
                            drumAccent = baseAccent * (0.95 + Random.nextDouble() * 0.08)
                        }

                        if (drumAgeSec < 0.32) {
                            // Descente de hauteur de membrane : 96 Hz -> 54 Hz
                            val pitchSweepHz = 54.0 + 42.0 * exp(-drumAgeSec * 28.0)
                            drumBodyPhase += TWO_PI * pitchSweepHz * dt
                            drumOverPhase += TWO_PI * (pitchSweepHz * 1.58) * dt

                            val attackEnv = if (drumAgeSec < 0.004) drumAgeSec / 0.004 else 1.0
                            val bodyEnv = exp(-drumAgeSec * 11.5)
                            val overEnv = exp(-drumAgeSec * 22.0)

                            // Transitoire de frappe douce sur la peau (bruit court < 15 ms)
                            val skinTap = if (drumAgeSec < 0.015) {
                                (Random.nextDouble() * 2.0 - 1.0) * exp(-drumAgeSec * 220.0) * 0.22
                            } else {
                                0.0
                            }

                            val rawDrum = (
                                sin(drumBodyPhase) * 0.78 * bodyEnv +
                                    sin(drumOverPhase) * 0.22 * overEnv +
                                    skinTap
                                ) * attackEnv * drumAccent * curDrumLevel * 0.75

                            // Légère spatialisation stéréo alternée
                            val pan = if (drumBeatCounter % 2 == 0) 0.48 else 0.52
                            drumL = rawDrum * (1.0 - pan) * 2.0
                            drumR = rawDrum * pan * 2.0
                            drumAgeSec += dt
                        }
                    }

                    // 4. Bruit rose doux (favorise le découplage perceptif)
                    var pinkSample = 0.0
                    if (curPinkLevel > 0.002) {
                        val white = Random.nextDouble() * 2.0 - 1.0
                        b0 = 0.99886 * b0 + white * 0.0555179
                        b1 = 0.99332 * b1 + white * 0.0750759
                        b2 = 0.96900 * b2 + white * 0.1538520
                        b3 = 0.86650 * b3 + white * 0.3104856
                        b4 = 0.55000 * b4 + white * 0.5329522
                        b5 = -0.7616 * b5 - white * 0.0168980
                        pinkSample = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.045 * curPinkLevel
                        b6 = white * 0.115926
                    }

                    // 5. Micro-carillon doux de Crossover (n'interrompt pas l'absorption)
                    var chimeSample = 0.0
                    if (chimeAgeSec < 2.8) {
                        val att = if (chimeAgeSec < 0.12) chimeAgeSec / 0.12 else 1.0
                        val dec = exp(-chimeAgeSec * 1.45)
                        chimeSample = (
                            sin(TWO_PI * chimeBaseFreq * chimeAgeSec) * 0.7 +
                                sin(TWO_PI * (chimeBaseFreq * 1.5) * chimeAgeSec) * 0.3
                            ) * att * dec * chimeGain
                        chimeAgeSec += dt
                    }

                    // Mixage final stéréo (le supportGain contrôle l'estompage Auto-Induction)
                    val totalGain = fadeInGain * curMasterVol * 0.70
                    val mixL = ((binL + alphaSampleL + thetaSampleL + drumL + pinkSample) * curSupportGain + chimeSample) * totalGain
                    val mixR = ((binR + alphaSampleR + thetaSampleR + drumR + pinkSample) * curSupportGain + chimeSample) * totalGain

                    // Soft clipping doux (tanh approx) pour éviter toute saturation
                    val clampedL = (mixL / (1.0 + kotlin.math.abs(mixL) * 0.25)).coerceIn(-0.98, 0.98)
                    val clampedR = (mixR / (1.0 + kotlin.math.abs(mixR) * 0.25)).coerceIn(-0.98, 0.98)

                    stereoBuffer[i * 2] = (clampedL * Short.MAX_VALUE).toInt().toShort()
                    stereoBuffer[i * 2 + 1] = (clampedR * Short.MAX_VALUE).toInt().toShort()
                }

                track.write(stereoBuffer, 0, stereoBuffer.size)
            }
        } catch (_: Exception) {
            isRunning = false
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
                // Ignore cleanup error
            }
            isRunning = false
        }
    }
}
