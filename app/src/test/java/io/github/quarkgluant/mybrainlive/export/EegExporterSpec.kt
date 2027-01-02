package io.github.quarkgluant.mybrainlive.export

import io.github.quarkgluant.mybrainlive.bluetooth.EegBands
import io.github.quarkgluant.mybrainlive.bluetooth.EegDeviceType
import io.github.quarkgluant.mybrainlive.bluetooth.EegTelemetry
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.ByteArrayOutputStream

class EegExporterSpec : DescribeSpec({

    val sampleTelemetry = listOf(
        EegTelemetry(
            deviceType = EegDeviceType.BRAINLINK_LITE,
            signalQuality = 0,
            attention = 64,
            meditation = 82,
            rawWave = -125,
            eegBands = EegBands(
                delta = 50_000,
                theta = 42_000,
                lowAlpha = 18_000,
                highAlpha = 14_000,
                lowBeta = 9_000,
                highBeta = 4_500,
                lowGamma = 2_100,
                midGamma = 950,
            ),
            timestamp = 1_767_225_600_000L, // 2026-01-01T00:00:00.000Z
        ),
        EegTelemetry(
            deviceType = EegDeviceType.MINDWAVE_MOBILE,
            signalQuality = 26,
            attention = 45,
            meditation = 71,
            rawWave = 210,
            eegBands = EegBands(
                delta = 30_000,
                theta = 38_000,
                lowAlpha = 20_000,
                highAlpha = 15_000,
                lowBeta = 8_000,
                highBeta = 3_200,
                lowGamma = 1_500,
                midGamma = 600,
            ),
            timestamp = 1_767_225_601_000L,
        ),
    )

    describe("EegExporter") {

        describe("CSV export and import round-trip") {
            it("writes header and rows and parses them back identically") {
                val out = ByteArrayOutputStream()
                EegExporter.writeCsvToStream(out, sampleTelemetry)
                val csv = out.toString(Charsets.UTF_8.name())

                csv shouldContain "Timestamp_UTC,DeviceType,SignalQuality,Attention,Meditation"

                val parsed = EegExporter.parseCsvOrHdf5Session(csv)
                parsed shouldHaveSize 2

                parsed[0].deviceType shouldBe EegDeviceType.BRAINLINK_LITE
                parsed[0].signalQuality shouldBe 0
                parsed[0].attention shouldBe 64
                parsed[0].meditation shouldBe 82
                parsed[0].rawWave shouldBe -125
                parsed[0].eegBands shouldBe sampleTelemetry[0].eegBands
                parsed[0].timestamp shouldBe sampleTelemetry[0].timestamp

                parsed[1].deviceType shouldBe EegDeviceType.MINDWAVE_MOBILE
                parsed[1].rawWave shouldBe 210
                parsed[1].eegBands shouldBe sampleTelemetry[1].eegBands
            }
        }

        describe("HDF5 export and import round-trip") {
            it("starts with the 8-byte HDF5 magic signature and re-imports all samples") {
                val out = ByteArrayOutputStream()
                EegExporter.writeHdf5ToStream(out, sampleTelemetry)
                val bytes = out.toByteArray()

                val expectedMagic = byteArrayOf(
                    0x89.toByte(),
                    'H'.code.toByte(),
                    'D'.code.toByte(),
                    'F'.code.toByte(),
                    0x0D,
                    0x0A,
                    0x1A,
                    0x0A,
                )
                bytes.copyOfRange(0, 8) shouldBe expectedMagic

                val parsed = EegExporter.parseCsvOrHdf5Session(bytes.toString(Charsets.UTF_8))
                parsed shouldHaveSize 2
                parsed[0].deviceType shouldBe EegDeviceType.BRAINLINK_LITE
                parsed[0].eegBands shouldBe sampleTelemetry[0].eegBands
                parsed[1].meditation shouldBe 71
            }
        }

        describe("JSON export") {
            it("writes MyBrainLive metadata, sampleCount, and band values") {
                val out = ByteArrayOutputStream()
                EegExporter.writeJsonToStream(out, sampleTelemetry)
                val json = out.toString(Charsets.UTF_8.name())

                json shouldContain "\"application\": \"MyBrainLive\""
                json shouldContain "\"sampleCount\": 2"
                json shouldContain "\"deviceType\": \"BRAINLINK_LITE\""
                json shouldContain "\"theta\": 42000"
                json shouldContain "\"rawWave\": -125"
            }
        }
    }
})
