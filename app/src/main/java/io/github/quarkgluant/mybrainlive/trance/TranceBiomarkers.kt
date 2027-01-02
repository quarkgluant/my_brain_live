package io.github.quarkgluant.mybrainlive.trance

import io.github.quarkgluant.mybrainlive.bluetooth.EegBands
import io.github.quarkgluant.mybrainlive.bluetooth.EegTelemetry
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min

/**
 * Protocoles scientifiques de biofeedback en boucle fermée pour l'hypnose et la transe.
 */
enum class TranceProtocol(
    val title: String,
    val shortTitle: String,
    val scientificBasis: String,
    val description: String,
    val startBeatHz: Float,
    val targetBeatHz: Float,
    val defaultCarrierHz: Float,
    val usesShamanicDrum: Boolean,
    val usesAutoFadeOut: Boolean,
) {
    ALPHA_THETA_CROSSOVER(
        title = "Hypnose Alpha → Theta",
        shortTitle = "Alpha/Theta",
        scientificBasis = "Gruzelier (2009, 2014) & Jensen (2016, 2018)",
        description = "Protocole yeux fermés récompensant le croisement Theta > Alpha et le lâcher-prise frontal (FP1/FPz) par nappes harmoniques douces.",
        startBeatHz = 10.0f,
        targetBeatHz = 5.5f,
        defaultCarrierHz = 160.0f,
        usesShamanicDrum = false,
        usesAutoFadeOut = false,
    ),
    SOMBRUN_SOUND_LOOPS(
        title = "Boucles Sonores (TCAI)",
        shortTitle = "Boucles TCAI",
        scientificBasis = "Sombrun (2015–2024), Hove (2016), Gordon (2026)",
        description = "Binaural basse porteuse (100–200 Hz, battement < 10 Hz) + tambour chamanique synthétisé 4–4,5 Hz s'adaptant à votre EEG en temps réel.",
        startBeatHz = 9.0f,
        targetBeatHz = 4.2f,
        defaultCarrierHz = 136.1f,
        usesShamanicDrum = true,
        usesAutoFadeOut = false,
    ),
    AUTO_INDUCTION(
        title = "Auto-Induction (Estompage)",
        shortTitle = "Auto-Induction",
        scientificBasis = "Méthode TCAI — Sombrun & Univ. de Liège",
        description = "Amorçage par boucles sonores puis estompage progressif dès que votre EEG stabilise l'état, afin d'entraîner la bascule autonome sans son.",
        startBeatHz = 8.5f,
        targetBeatHz = 4.3f,
        defaultCarrierHz = 144.0f,
        usesShamanicDrum = true,
        usesAutoFadeOut = true,
    ),
}

/**
 * Phases structurées d'une séance guidée de Transe / Auto-Hypnose.
 */
enum class TranceSessionPhase(
    val title: String,
    val subtitle: String,
) {
    IDLE("Prêt", "Installez-vous confortablement avec un casque stéréo."),
    CALIBRATION("1. Calibration", "Repos yeux fermés — mesure de votre ligne de base personnelle."),
    INDUCTION("2. Descente / Induction", "Entraînement progressif Alpha → Theta synchronisé sur votre EEG."),
    EXPLORATION("3. Plateau / Transe", "Exploration de l'état modifié — double-tapez la zone pour marquer une bascule."),
    RE_EMERGENCE("4. Ré-émergence", "Remontée douce vers 12–14 Hz pour un retour ancré et lucide."),
    COMPLETED("Séance terminée", "Notez votre inducteur et vos ressentis pour enrichir votre signature EEG."),
}

/**
 * Ligne de base personnelle mesurée pendant la phase de calibration (60 s).
 */
data class TranceBaseline(
    val thetaAlphaRatio: Float = 0.75f,
    val frontalLettingGo: Float = 50f,
    val aperiodicSlope: Float = 1.4f,
    val spectralEntropy: Float = 0.78f,
    val sampleCount: Int = 0,
) {
    val isCalibrated: Boolean
        get() = sampleCount >= 5
}

/**
 * Instantané des biomarqueurs scientifiques de transe / hypnose calculés en temps réel.
 */
data class TranceMetrics(
    val thetaAlphaRatio: Float = 0f,
    val isCrossoverActive: Boolean = false,
    val frontalLettingGoIndex: Int = 0,
    val aperiodicSlope: Float = 0f,
    val spectralEntropy: Float = 0f,
    val relativeThetaPercent: Float = 0f,
    val relativeAlphaPercent: Float = 0f,
    val relativeHighBetaPercent: Float = 0f,
    val tranceDepthScore: Int = 0,
    val isTranceZone: Boolean = false,
    val currentBeatFreqHz: Float = 8.0f,
    val audioSupportLevel: Float = 1.0f,
    val timestamp: Long = System.currentTimeMillis(),
)

/**
 * Marqueur horodaté posé pendant la séance (instant de bascule, inducteur, etc.).
 */
data class TranceMarker(
    val elapsedSeconds: Int,
    val phase: TranceSessionPhase,
    val label: String,
    val depthScore: Int,
    val thetaAlphaRatio: Float,
    val aperiodicSlope: Float,
    val timestamp: Long = System.currentTimeMillis(),
)

/**
 * Entrée de journal phénoménologique & signature EEG de fin de séance.
 */
data class TranceJournalEntry(
    val id: Long = System.currentTimeMillis(),
    val timestamp: Long = System.currentTimeMillis(),
    val protocol: TranceProtocol,
    val durationSeconds: Int,
    val peakDepthScore: Int,
    val avgDepthScore: Int,
    val crossoverCount: Int,
    val avgThetaAlphaRatio: Float,
    val avgAperiodicSlope: Float,
    val avgSpectralEntropy: Float,
    val inducerNote: String,
    val phenomenologyTags: List<String>,
    val markers: List<TranceMarker>,
)

/**
 * Gestion pure de l'historique glissant des 5 dernières sessions de transe enregistrées automatiquement.
 */
object TranceSessionHistory {
    const val MAX_SAVED_SESSIONS = 5

    /**
     * Ajoute une nouvelle session en tête de liste et conserve au maximum [maxSessions] sessions.
     */
    fun appendAndTrim(
        existing: List<TranceJournalEntry>,
        newEntry: TranceJournalEntry,
        maxSessions: Int = MAX_SAVED_SESSIONS,
    ): List<TranceJournalEntry> {
        val withoutSameId = existing.filterNot { it.id == newEntry.id }
        return (listOf(newEntry) + withoutSameId).take(maxSessions.coerceAtLeast(1))
    }

    /**
     * Enrichit sur place la session auto-enregistrée [targetEntryId] (évite les doublons lorsque
     * l'utilisateur complète son journal après la fin de séance), ou insère une nouvelle entrée sinon.
     */
    fun upsertAndTrim(
        existing: List<TranceJournalEntry>,
        entry: TranceJournalEntry,
        targetEntryId: Long?,
        maxSessions: Int = MAX_SAVED_SESSIONS,
    ): List<TranceJournalEntry> {
        if (targetEntryId != null && existing.any { it.id == targetEntryId }) {
            return existing.map { current ->
                if (current.id == targetEntryId) {
                    current.copy(
                        inducerNote = entry.inducerNote,
                        phenomenologyTags = entry.phenomenologyTags,
                        markers = if (entry.markers.isNotEmpty()) entry.markers else current.markers,
                    )
                } else {
                    current
                }
            }.take(maxSessions.coerceAtLeast(1))
        }
        return appendAndTrim(existing, entry, maxSessions)
    }
}

object PhenomenologyCatalog {
    val TAGS = listOf(
        "Absorption profonde",
        "Distorsion du temps",
        "Imagerie spontanée",
        "Lâcher-prise corporel",
        "Mouvement involontaire",
        "Son / Protolangage",
        "Détachement environnement",
        "Calme lucide",
    )
}

/**
 * Analyseur temps réel des biomarqueurs EEG de transe et d'hypnose :
 * - Ratio Theta / Alpha & détection du Crossover (Gruzelier 2009 / Jensen 2016)
 * - Indice de Lâcher-Prise Frontal Theta / HighBeta (désactivation analytique)
 * - Pente apériodique 1/f par régression log-log sur le spectre (Oswald, Jerbi, Sombrun et al., 2025)
 * - Entropie spectrale de Shannon normalisée (0..1)
 */
object TranceSignalAnalyzer {

    // Fréquences centrales (Hz) des 8 bandes FFT NeuroSky / BrainLink
    private val BAND_CENTER_FREQS_HZ = doubleArrayOf(
        1.625,  // Delta (0.5 - 2.75 Hz)
        5.125,  // Theta (3.5 - 6.75 Hz)
        8.375,  // Low Alpha (7.5 - 9.25 Hz)
        10.875, // High Alpha (10 - 11.75 Hz)
        14.875, // Low Beta (13 - 16.75 Hz)
        23.875, // High Beta (18 - 29.75 Hz)
        35.375, // Low Gamma (31 - 39.75 Hz)
        45.375, // Mid Gamma (41 - 49.75 Hz)
    )

    // Largeurs de bande (Hz) pour estimer la densité spectrale de puissance (PSD = Puissance / Δf)
    private val BAND_WIDTHS_HZ = doubleArrayOf(
        2.25,
        3.25,
        1.75,
        1.75,
        3.75,
        11.75,
        8.75,
        8.75,
    )

    fun analyze(
        telemetry: EegTelemetry,
        baseline: TranceBaseline?,
        currentBeatFreqHz: Float,
        audioSupportLevel: Float,
    ): TranceMetrics {
        val bands = telemetry.eegBands
        val totalPower = bands.totalPower.toDouble()

        if (totalPower <= 0.0) {
            // Repli cohérent basé sur eSense si les bandes brutes ne sont pas encore arrivées
            val fallbackDepth = ((telemetry.meditation * 0.7f) + ((100 - telemetry.attention) * 0.3f))
                .toInt()
                .coerceIn(0, 100)
            return TranceMetrics(
                thetaAlphaRatio = 0f,
                isCrossoverActive = false,
                frontalLettingGoIndex = telemetry.meditation.coerceIn(0, 100),
                aperiodicSlope = baseline?.aperiodicSlope ?: 1.4f,
                spectralEntropy = baseline?.spectralEntropy ?: 0.75f,
                tranceDepthScore = fallbackDepth,
                isTranceZone = fallbackDepth >= 60,
                currentBeatFreqHz = currentBeatFreqHz,
                audioSupportLevel = audioSupportLevel,
                timestamp = telemetry.timestamp,
            )
        }

        val theta = bands.theta.toDouble().coerceAtLeast(1.0)
        val alpha = (bands.lowAlpha + bands.highAlpha).toDouble().coerceAtLeast(1.0)
        val highBeta = bands.highBeta.toDouble().coerceAtLeast(1.0)

        // 1. Ratio Theta / Alpha (Crossover Gruzelier : bascule quand Theta >= Alpha)
        val thetaAlphaRatio = (theta / alpha).toFloat().coerceIn(0f, 5f)
        val baseRatio = if (baseline != null && baseline.isCalibrated) baseline.thetaAlphaRatio else 0.75f
        val isCrossover = thetaAlphaRatio >= 1.0f || (baseline?.isCalibrated == true && thetaAlphaRatio >= baseRatio * 1.35f)

        // 2. Indice de Lâcher-Prise Frontal : log10(Theta / HighBeta) normalisé sur 0..100
        // High Beta élevé = contrôle analytique / rumination / tension musculaire frontale
        val lettingGoLog = log10(theta / highBeta) // typiquement entre -0.5 et +2.0
        val frontalLettingGo = (((lettingGoLog + 0.3) / 2.0) * 100.0).toInt().coerceIn(0, 100)

        // 3. Pente apériodique 1/f (exposant spectral β de P(f) ~ 1/f^β)
        val aperiodicSlope = computeAperiodicSlope(bands)

        // 4. Entropie spectrale normalisée de Shannon (0..1)
        val spectralEntropy = computeSpectralEntropy(bands)

        // Pourcentages relatifs
        val relTheta = ((bands.theta.toDouble() / totalPower) * 100.0).toFloat()
        val relAlpha = (((bands.lowAlpha + bands.highAlpha).toDouble() / totalPower) * 100.0).toFloat()
        val relHighBeta = ((bands.highBeta.toDouble() / totalPower) * 100.0).toFloat()

        // 5. Score composite de Profondeur Transe / Hypnose (0..100)
        // - Progression Theta/Alpha & Crossover (35%)
        val ratioNorm = ((thetaAlphaRatio / max(0.5f, baseRatio * 1.4f)) * 100f).coerceIn(0f, 100f)

        // - Lâcher-prise frontal (baisse du High Beta / montée Theta) (30%)
        val lettingGoScore = frontalLettingGo.toFloat()

        // - Décalage apériodique 1/f & entropie par rapport à la baseline (20%)
        //   En TCAI/hypnose, la dynamique apériodique 1/f et l'entropie s'écartent nettement du repos (Oswald 2025)
        val complexityShiftScore = if (baseline != null && baseline.isCalibrated) {
            val slopeDelta = kotlin.math.abs(aperiodicSlope - baseline.aperiodicSlope)
            val entropyDelta = kotlin.math.abs(spectralEntropy - baseline.spectralEntropy)
            (((slopeDelta / 0.65f) * 65f) + ((entropyDelta / 0.18f) * 35f)).coerceIn(0f, 100f)
        } else {
            // Sans baseline calibrée, valorise une pente équilibrée et une entropie modérée
            ((1f - min(1f, kotlin.math.abs(aperiodicSlope - 1.55f) / 1.5f)) * 75f).coerceIn(15f, 85f)
        }

        // - Présence d'ondes lentes Theta (15%)
        val slowWaveScore = ((relTheta / 32f) * 100f).coerceIn(0f, 100f)

        val compositeDepth = (
            ratioNorm * 0.35f +
                lettingGoScore * 0.30f +
                complexityShiftScore * 0.20f +
                slowWaveScore * 0.15f
            ).toInt().coerceIn(0, 100)

        return TranceMetrics(
            thetaAlphaRatio = thetaAlphaRatio,
            isCrossoverActive = isCrossover,
            frontalLettingGoIndex = frontalLettingGo,
            aperiodicSlope = aperiodicSlope,
            spectralEntropy = spectralEntropy,
            relativeThetaPercent = relTheta,
            relativeAlphaPercent = relAlpha,
            relativeHighBetaPercent = relHighBeta,
            tranceDepthScore = compositeDepth,
            isTranceZone = compositeDepth >= 60 || (isCrossover && frontalLettingGo >= 55),
            currentBeatFreqHz = currentBeatFreqHz,
            audioSupportLevel = audioSupportLevel,
            timestamp = telemetry.timestamp,
        )
    }

    /**
     * Régression linéaire moindres carrés en log10-log10 sur la densité spectrale (PSD)
     * des 8 bandes FFT : P(f) ∝ 1 / f^β  =>  log10(P) = -β * log10(f) + c.
     * Retourne β (positif pour un spectre 1/f classique, typiquement 0.8 à 2.5).
     */
    fun computeAperiodicSlope(bands: EegBands): Float {
        val rawPowers = doubleArrayOf(
            bands.delta.toDouble(),
            bands.theta.toDouble(),
            bands.lowAlpha.toDouble(),
            bands.highAlpha.toDouble(),
            bands.lowBeta.toDouble(),
            bands.highBeta.toDouble(),
            bands.lowGamma.toDouble(),
            bands.midGamma.toDouble(),
        )

        var sumX = 0.0
        var sumY = 0.0
        var sumXY = 0.0
        var sumX2 = 0.0
        var n = 0

        for (i in rawPowers.indices) {
            val power = rawPowers[i]
            if (power > 0.0) {
                val psd = power / BAND_WIDTHS_HZ[i]
                val x = log10(BAND_CENTER_FREQS_HZ[i])
                val y = log10(psd.coerceAtLeast(1e-6))
                sumX += x
                sumY += y
                sumXY += x * y
                sumX2 += x * x
                n++
            }
        }

        if (n < 3) return 1.4f
        val denom = (n * sumX2) - (sumX * sumX)
        if (kotlin.math.abs(denom) < 1e-9) return 1.4f

        val slope = ((n * sumXY) - (sumX * sumY)) / denom
        // β = -slope
        return (-slope).toFloat().coerceIn(0.1f, 4.0f)
    }

    /**
     * Entropie spectrale normalisée de Shannon sur les 8 bandes EEG (0.0 à 1.0).
     */
    fun computeSpectralEntropy(bands: EegBands): Float {
        val powers = doubleArrayOf(
            bands.delta.toDouble(),
            bands.theta.toDouble(),
            bands.lowAlpha.toDouble(),
            bands.highAlpha.toDouble(),
            bands.lowBeta.toDouble(),
            bands.highBeta.toDouble(),
            bands.lowGamma.toDouble(),
            bands.midGamma.toDouble(),
        )
        val total = powers.sum()
        if (total <= 0.0) return 0f

        var h = 0.0
        for (p in powers) {
            if (p > 0.0) {
                val prob = p / total
                h -= prob * ln(prob)
            }
        }
        val maxH = ln(powers.size.toDouble())
        return (h / maxH).toFloat().coerceIn(0f, 1f)
    }

    /**
     * Calcule la baseline moyenne à partir d'une liste d'échantillons de calibration.
     */
    fun buildBaseline(samples: List<TranceMetrics>): TranceBaseline {
        if (samples.isEmpty()) return TranceBaseline()
        return TranceBaseline(
            thetaAlphaRatio = samples.map { it.thetaAlphaRatio }.average().toFloat(),
            frontalLettingGo = samples.map { it.frontalLettingGoIndex }.average().toFloat(),
            aperiodicSlope = samples.map { it.aperiodicSlope }.average().toFloat(),
            spectralEntropy = samples.map { it.spectralEntropy }.average().toFloat(),
            sampleCount = samples.size,
        )
    }
}
