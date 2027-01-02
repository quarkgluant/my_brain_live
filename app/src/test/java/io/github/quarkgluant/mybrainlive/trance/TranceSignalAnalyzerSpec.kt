package io.github.quarkgluant.mybrainlive.trance

import io.github.quarkgluant.mybrainlive.bluetooth.EegBands
import io.github.quarkgluant.mybrainlive.bluetooth.EegDeviceType
import io.github.quarkgluant.mybrainlive.bluetooth.EegTelemetry
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.math.pow
import kotlin.math.roundToInt

class TranceSignalAnalyzerSpec : DescribeSpec({

    describe("TranceSignalAnalyzer") {

        describe("computeSpectralEntropy") {
            it("returns 0 when total power is zero") {
                TranceSignalAnalyzer.computeSpectralEntropy(EegBands()) shouldBe 0f
            }

            it("returns ~1.0 for a perfectly uniform power distribution across all 8 bands") {
                val uniform = EegBands(1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000)

                TranceSignalAnalyzer.computeSpectralEntropy(uniform) shouldBe (1.0f plusOrMinus 0.001f)
            }

            it("returns ~0.0 when all power is concentrated in a single band") {
                val singleBand = EegBands(theta = 50_000)

                TranceSignalAnalyzer.computeSpectralEntropy(singleBand) shouldBe (0.0f plusOrMinus 0.001f)
            }
        }

        describe("computeAperiodicSlope") {
            it("recovers the exact exponent beta from a synthetic 1/f^beta power-law spectrum") {
                val centerFreqs = doubleArrayOf(1.625, 5.125, 8.375, 10.875, 14.875, 23.875, 35.375, 45.375)
                val bandWidths = doubleArrayOf(2.25, 3.25, 1.75, 1.75, 3.75, 11.75, 8.75, 8.75)
                val targetBeta = 1.5

                // PSD(f) = 1_000_000 / f^beta => band power = PSD(f) * bandWidth
                val powers = centerFreqs.indices.map { i ->
                    ((1_000_000.0 / centerFreqs[i].pow(targetBeta)) * bandWidths[i]).roundToInt()
                }
                val syntheticBands = EegBands(
                    delta = powers[0],
                    theta = powers[1],
                    lowAlpha = powers[2],
                    highAlpha = powers[3],
                    lowBeta = powers[4],
                    highBeta = powers[5],
                    lowGamma = powers[6],
                    midGamma = powers[7],
                )

                TranceSignalAnalyzer.computeAperiodicSlope(syntheticBands) shouldBe (1.5f plusOrMinus 0.02f)
            }

            it("returns the default fallback slope when fewer than 3 non-zero bands exist") {
                val sparse = EegBands(delta = 500, theta = 300)

                TranceSignalAnalyzer.computeAperiodicSlope(sparse) shouldBe 1.4f
            }
        }

        describe("buildBaseline & TranceBaseline.isCalibrated") {
            it("requires at least 5 calibration samples to consider the baseline calibrated") {
                val fourSamples = List(4) { TranceMetrics(thetaAlphaRatio = 0.8f, frontalLettingGoIndex = 50) }
                val fiveSamples = List(5) { TranceMetrics(thetaAlphaRatio = 0.8f, frontalLettingGoIndex = 60, aperiodicSlope = 1.6f, spectralEntropy = 0.72f) }

                TranceSignalAnalyzer.buildBaseline(emptyList()).isCalibrated.shouldBeFalse()
                TranceSignalAnalyzer.buildBaseline(fourSamples).isCalibrated.shouldBeFalse()

                val calibrated = TranceSignalAnalyzer.buildBaseline(fiveSamples)
                calibrated.isCalibrated.shouldBeTrue()
                calibrated.thetaAlphaRatio shouldBe (0.8f plusOrMinus 0.001f)
                calibrated.frontalLettingGo shouldBe (60f plusOrMinus 0.001f)
                calibrated.aperiodicSlope shouldBe (1.6f plusOrMinus 0.001f)
                calibrated.spectralEntropy shouldBe (0.72f plusOrMinus 0.001f)
            }
        }

        describe("analyze") {
            context("when EEG frequency bands have not arrived yet") {
                it("falls back to eSense meditation and attention scores") {
                    val telemetry = EegTelemetry(
                        deviceType = EegDeviceType.BRAINLINK_LITE,
                        attention = 20,
                        meditation = 80,
                        eegBands = EegBands(),
                    )

                    val metrics = TranceSignalAnalyzer.analyze(
                        telemetry = telemetry,
                        baseline = null,
                        currentBeatFreqHz = 5.0f,
                        audioSupportLevel = 0.8f,
                    )

                    // 80 * 0.7 + (100 - 20) * 0.3 = 56 + 24 = 80
                    metrics.tranceDepthScore shouldBe 80
                    metrics.isTranceZone.shouldBeTrue()
                    metrics.isCrossoverActive.shouldBeFalse()
                    metrics.currentBeatFreqHz shouldBe 5.0f
                    metrics.audioSupportLevel shouldBe 0.8f
                }
            }

            context("when Theta surpasses Alpha with low High-Beta (deep trance / hypnotic state)") {
                it("detects active Theta/Alpha crossover, high letting-go, and trance zone") {
                    val deepTranceTelemetry = EegTelemetry(
                        deviceType = EegDeviceType.BRAINLINK_LITE,
                        eegBands = EegBands(
                            delta = 80_000,
                            theta = 90_000,
                            lowAlpha = 35_000,
                            highAlpha = 25_000,
                            lowBeta = 10_000,
                            highBeta = 3_000,
                            lowGamma = 2_000,
                            midGamma = 1_000,
                        ),
                    )

                    val metrics = TranceSignalAnalyzer.analyze(
                        telemetry = deepTranceTelemetry,
                        baseline = null,
                        currentBeatFreqHz = 4.2f,
                        audioSupportLevel = 1.0f,
                    )

                    metrics.thetaAlphaRatio shouldBe (1.5f plusOrMinus 0.01f)
                    metrics.isCrossoverActive.shouldBeTrue()
                    metrics.frontalLettingGoIndex shouldBeGreaterThan 70
                    metrics.isTranceZone.shouldBeTrue()
                }
            }

            context("when a calibrated baseline exists and Theta/Alpha increases by >= 35%") {
                it("triggers relative crossover even if absolute Theta/Alpha is slightly below 1.0") {
                    val baseline = TranceBaseline(
                        thetaAlphaRatio = 0.60f,
                        frontalLettingGo = 45f,
                        aperiodicSlope = 1.4f,
                        spectralEntropy = 0.80f,
                        sampleCount = 10,
                    )
                    val shiftedTelemetry = EegTelemetry(
                        deviceType = EegDeviceType.MINDWAVE_MOBILE,
                        eegBands = EegBands(
                            delta = 40_000,
                            theta = 45_000,
                            lowAlpha = 25_000,
                            highAlpha = 25_000, // ratio = 0.90 >= 0.60 * 1.35 (0.81)
                            lowBeta = 12_000,
                            highBeta = 6_000,
                            lowGamma = 3_000,
                            midGamma = 1_500,
                        ),
                    )

                    val metrics = TranceSignalAnalyzer.analyze(
                        telemetry = shiftedTelemetry,
                        baseline = baseline,
                        currentBeatFreqHz = 5.5f,
                        audioSupportLevel = 1.0f,
                    )

                    metrics.thetaAlphaRatio shouldBe (0.9f plusOrMinus 0.01f)
                    metrics.isCrossoverActive.shouldBeTrue()
                }
            }

            context("when High-Beta dominates over Theta (analytical alertness / stress)") {
                it("reports no crossover and a low frontal letting-go index") {
                    val stressedTelemetry = EegTelemetry(
                        deviceType = EegDeviceType.MINDWAVE_MOBILE,
                        eegBands = EegBands(
                            delta = 10_000,
                            theta = 5_000,
                            lowAlpha = 20_000,
                            highAlpha = 20_000,
                            lowBeta = 35_000,
                            highBeta = 45_000,
                            lowGamma = 15_000,
                            midGamma = 10_000,
                        ),
                    )

                    val metrics = TranceSignalAnalyzer.analyze(
                        telemetry = stressedTelemetry,
                        baseline = null,
                        currentBeatFreqHz = 10.0f,
                        audioSupportLevel = 1.0f,
                    )

                    metrics.isCrossoverActive.shouldBeFalse()
                    metrics.frontalLettingGoIndex shouldBeLessThan 25
                    metrics.isTranceZone.shouldBeFalse()
                }
            }
        }
    }
})
